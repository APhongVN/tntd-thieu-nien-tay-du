package vn.tntd.bot;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiFunction;

/**
 * PhongBotEngine — lõi xử lý câu hỏi AI HOÀN TOÀN ASYNC (Chặng 7.4, IDEA-0064, 0845, 0847, 0848, 0860, 0868, 0869).
 * - KHÔNG bao giờ chặn main thread bằng get()/join(): trả CompletableFuture ngay lập tức.
 * - Executor có biên: 2–4 luồng (cấu hình `ai.worker-threads`, mặc định 3), hàng đợi tối đa 20 → quá tải trả FAQ ngay.
 * - Coalescer gộp câu hỏi trùng, AnswerCache LRU 500 TTL 6h, KnowledgeIndex BM25 làm ngữ cảnh,
 *   GeminiKeyManager xoay key + backoff 429, circuit breaker, ResponseVerifier chặn lệnh bịa,
 *   OutputSafetyFilter (AiSafetyLogic.childSafe) và ghi `ai_audit_log` qua callback.
 * Có thể test thuần không cần Bukkit (mock HTTP server).
 */
public final class PhongBotEngine {

    public static final int DEFAULT_QUEUE = 20;

    public interface AuditSink {
        void record(String actor, String action, long latencyMs, String model, int tokensIn, int tokensOut, String redacted);
    }

    private final GeminiKeyManager keyManager;
    private final String model;
    private final String systemPrompt;
    private final int maxOutputChars;
    private final int timeoutSec;
    private final String endpoint;
    private final FaqProvider faq;
    private final KnowledgeIndex kb;
    private final AnswerCache cache;
    private final AuditSink audit;
    private final RequestCoalescer<String, String> coalescer = new RequestCoalescer<>();
    private final ThreadPoolExecutor executor;
    private final AtomicInteger aiFailStreak = new AtomicInteger();
    private volatile long circuitOpenUntil = 0L;
    private volatile String lastError = "";
    private volatile BiFunction<String, String, String> httpCaller; // (key, combinedPrompt) -> response text

    public PhongBotEngine(GeminiKeyManager keyManager, String model, String systemPrompt, int maxOutputChars,
                          int timeoutSec, FaqProvider faq, KnowledgeIndex kb, AnswerCache cache,
                          AuditSink audit, int workerThreads, int queueCapacity) {
        this(keyManager, model, systemPrompt, maxOutputChars, timeoutSec, faq, kb, cache, audit,
                workerThreads, queueCapacity, GeminiProvider.DEFAULT_ENDPOINT);
    }

    public PhongBotEngine(GeminiKeyManager keyManager, String model, String systemPrompt, int maxOutputChars,
                          int timeoutSec, FaqProvider faq, KnowledgeIndex kb, AnswerCache cache,
                          AuditSink audit, int workerThreads, int queueCapacity, String endpoint) {
        this.keyManager = keyManager == null ? new GeminiKeyManager(List.of()) : keyManager;
        this.model = model == null ? "gemini-2.5-flash" : model;
        this.systemPrompt = systemPrompt == null ? "" : systemPrompt;
        this.maxOutputChars = Math.max(50, maxOutputChars);
        this.timeoutSec = Math.max(1, timeoutSec);
        this.endpoint = endpoint == null || endpoint.isBlank() ? GeminiProvider.DEFAULT_ENDPOINT : endpoint;
        this.faq = faq == null ? new FaqProvider(List.of(), "Mình chưa hiểu câu hỏi. Thử /tntd hoặc /help.") : faq;
        this.kb = kb;
        this.cache = cache == null ? new AnswerCache() : cache;
        this.audit = audit;
        int threads = Math.max(2, Math.min(4, workerThreads));
        int queue = Math.max(1, Math.min(64, queueCapacity));
        ThreadFactory tf = r -> {
            Thread t = new Thread(r, "PhongBot-AI-" + THREAD_SEQ.incrementAndGet());
            t.setDaemon(true);
            return t;
        };
        this.executor = new ThreadPoolExecutor(Math.max(2, threads), threads, 60L, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(queue), tf, new ThreadPoolExecutor.AbortPolicy());
    }

    private static final AtomicInteger THREAD_SEQ = new AtomicInteger();

    public ThreadPoolExecutor executor() { return executor; }
    public AnswerCache cache() { return cache; }
    public KnowledgeIndex kb() { return kb; }
    public GeminiKeyManager keys() { return keyManager; }

    /** Cho phép test tiêm HTTP mock: hàm nhận (apiKey, promptText) trả văn bản hoặc ném lỗi (429 nếu message chứa "429"). */
    public void setHttpCaller(BiFunction<String, String, String> caller) {
        this.httpCaller = caller;
    }

    public boolean isCircuitOpen(long nowMs) { return nowMs < circuitOpenUntil; }

    /** Lỗi gần nhất (đã che bí mật) để /bot keys health chẩn đoán được vì sao AI rơi về FAQ. */
    public String lastError() { return lastError; }

    /** Rút gọn lỗi HTTP/IO thành mã ngắn an toàn (chỉ tên lớp + mã HTTP, không lộ key/URL/nội dung). */
    private static String classifyError(Throwable t) {
        if (t == null) return "unknown";
        String msg = t.getMessage() == null ? "" : t.getMessage();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("HTTP\\s+(\\d{3})").matcher(msg);
        if (m.find()) return "HTTP_" + m.group(1);
        String n = t.getClass().getSimpleName();
        if (msg.contains("RESOURCE_EXHAUSTED") || msg.contains("429")) return "HTTP_429";
        if (msg.contains("timeout") || msg.contains("timed out")) return n + "_TIMEOUT";
        return n;
    }

    public void recordAiSuccess() { aiFailStreak.set(0); circuitOpenUntil = 0L; }

    public void recordAiFailure(long nowMs) {
        if (aiFailStreak.incrementAndGet() >= 3) {
            circuitOpenUntil = nowMs + 60_000L;
            aiFailStreak.set(0);
        }
    }

    /** Hỏi AI bất đồng bộ — luôn trả future ngay (không chặn). Nếu không có key/circuit mở/quá tải → FAQ ngay lập tức. */
    public CompletableFuture<String> askAsync(final String actor, final String rawQuestion) {
        final long startMs = System.currentTimeMillis();
        final String safeQuestion = maskSecrets(rawQuestion == null ? "" : rawQuestion.trim());
        if (safeQuestion.isEmpty()) {
            return CompletableFuture.completedFuture("Dùng: /ask <câu hỏi về Thiếu Niên Tây Du>");
        }
        // P46: Bộ lọc chủ đề máy chủ — từ chối lịch sự câu hỏi ngoài lề trước khi gọi Gemini
        if (!isServerTopic(safeQuestion)) {
            String polite = "§a[Dữ liệu thực server] §fMình là trợ lý riêng của máy chủ §6Thiếu Niên Tây Du§f.\n"
                    + "§eBạn hãy hỏi chuyện liên quan game (tướng, kỹ năng, tu vi, phù chú, chế tạo, 5 cõi, boss, chợ, lệnh) nhé!";
            return CompletableFuture.completedFuture(polite);
        }
        final String cacheKey = AiSafetyLogic.normalizeQuestionKey(safeQuestion);
        String cached = cache.get(cacheKey, startMs);
        if (cached != null) return CompletableFuture.completedFuture(cached);

        // Không có key khả dụng hoặc circuit đang mở → FAQ (không chiếm worker)
        if (keyManager.size() == 0 || !keyManager.hasUsable(startMs) || isCircuitOpen(startMs)) {
            String fb = faqOrKbFallback(safeQuestion);
            audit(actor, "hoi_faq", startMs, "faq", safeQuestion);
            return CompletableFuture.completedFuture(fb);
        }

        try {
            return coalescer.runAsync(cacheKey, () -> {
                CompletableFuture<String> promise = new CompletableFuture<>();
                try {
                    executor.execute(() -> {
                        try {
                            String ans = doAsk(safeQuestion, startMs);
                            ans = postProcess(ans, safeQuestion);
                            cache.put(cacheKey, ans, System.currentTimeMillis());
                            audit(actor, "hoi", startMs, model, safeQuestion);
                            promise.complete(ans);
                        } catch (Throwable t) {
                            recordAiFailure(System.currentTimeMillis());
                            lastError = classifyError(t);
                            String fb = faqOrKbFallback(safeQuestion);
                            audit(actor, "hoi_fallback", startMs, model, safeQuestion);
                            promise.complete(fb);
                        }
                    });
                } catch (RejectedExecutionException overloaded) {
                    String fb = faqOrKbFallback(safeQuestion);
                    audit(actor, "hoi_overload", startMs, "faq", safeQuestion);
                    promise.complete(fb);
                }
                return promise;
            });
        } catch (Throwable t) {
            return CompletableFuture.completedFuture(faqOrKbFallback(safeQuestion));
        }
    }

    /** Gọi HTTP thật tới Gemini với xoay key + backoff 429 (chạy trên worker thread). */
    private String doAsk(String safeQuestion, long startMs) throws Exception {
        String context = kb == null ? "" : kb.contextFor(safeQuestion, 3, 600);
        String trimmed = AiSafetyLogic.trimContext(safeQuestion, 1000);
        String combined = context.isEmpty() ? trimmed : ("Ngữ cảnh tài liệu (chỉ để tham khảo):\n" + context + "\n\nCâu hỏi: " + trimmed);
        int attempts = Math.max(1, Math.min(3, keyManager.size()));
        for (int i = 0; i < attempts; i++) {
            long now = System.currentTimeMillis();
            String key = keyManager.nextUsable(now);
            if (key == null) break;
            try {
                String text;
                BiFunction<String, String, String> caller = this.httpCaller;
                if (caller != null) {
                    text = caller.apply(key, combined);
                } else {
                    GeminiProvider gp = new GeminiProvider(key, model, endpoint, timeoutSec);
                    text = gp.ask(systemPrompt, combined);
                }
                if (text != null && !text.isBlank()) {
                    keyManager.markSuccess(key);
                    recordAiSuccess();
                    lastError = "";
                    return text;
                }
                throw new IllegalStateException("EMPTY_RESPONSE");
            } catch (Exception e) {
                String msg = e.getMessage() == null ? "" : e.getMessage();
                lastError = classifyError(e);
                if (msg.contains("429") || msg.contains("RESOURCE_EXHAUSTED") || msg.contains("rate")) {
                    keyManager.markRateLimited(key, System.currentTimeMillis());
                    continue; // xoay sang key kế tiếp ngay
                }
                throw e;
            }
        }
        throw new IllegalStateException("NO_USABLE_KEY_OR_ALL_FAILED");
    }

    /** Kiểm tra câu hỏi có thực sự liên quan máy chủ Minecraft Thiếu Niên Tây Du không. */
    public static boolean isServerTopic(String raw) {
        if (raw == null || raw.isBlank()) return false;
        String q = java.text.Normalizer.normalize(raw.toLowerCase(java.util.Locale.ROOT), java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replace('đ', 'd');
        String[] kws = {
                "tntd", "tay du", "server", "may chu", "minecraft", "tuong", "hero", "heroshop",
                "chieu", "ky nang", "skill", "mana", "hoi chieu", "tu vi", "xp", "dot pha", "dotpha",
                "canh gioi", "hoa than", "huyet canh", "tien canh", "than canh", "pham nhan", "luyen khi", "than du", "dao nguyen", "sang the", "khai thien", "de ton", "nhap thanh", "thanh vuong",
                "truc co", "kim dan", "nguyen anh", "rank", "toc", "race", "biet danh", "nickname",
                "phu chu", "enchant", "sach", "gkitz", "veinminer", "tinker", "ce", "segui",
                "che tao", "chetao", "cuong hoa", "enhance", "co", "vu khi", "nguyen lieu",
                "nhiem vu", "nhiemvu", "quest", "su kien", "event", "boss", "coi", "hoa qua son",
                "long cung", "dia phu", "thien dinh", "tay thien", "warp", "rtp", "sinh ton",
                "linh thach", "cong duc", "shop", "ah", "dau gia", "trade", "pay", "worth", "mail",
                "lock", "kho", "the bai", "gia toc", "giatoc", "fly", "heal", "feed", "kit",
                "hoso", "profile", "settings", "la ban", "npc", "lenh", "huong dan", "help", "menu", "tntd",
                "bao loi", "report", "discord", "link", "xin chao", "chao", "hello", "hi", "alo",
                "cach choi", "tan thu", "bat dau", "dang nhap", "login", "register", "map", "pack",
                "resource", "ping", "tps", "lag", "anti", "gian lan", "admin", "helper", "tntd"
        };
        for (String k : kws) {
            if (q.contains(k)) return true;
        }
        return false;
    }

    /** Hậu xử lý: gỡ markdown (** * __ ` #), lọc an toàn, bọc khoảng trắng trên/dưới, chặn lệnh bịa. */
    public String postProcess(String ans, String question) {
        if (ans == null || ans.isBlank()) return faqOrKbFallback(question);
        String out = ans.replace("**", "").replace("__", "").replace("`", "")
                .replaceAll("(?m)^#{1,6}\\s*", "")
                .replaceAll("(?<!\\S)\\*(?!\\s)([^*]+)\\*(?!\\S)", "$1")
                .replaceAll("(?m)^\\s*[-─━═]{3,}\\s*$", "")
                .trim();
        out = AiSafetyLogic.childSafe(out);
        out = maskSecrets(out);
        // P47: gọn 2–5 dòng, tự ngắt dòng dài thành từng đoạn dễ đọc, có màu legacy
        int maxChars = Math.min(420, Math.max(160, maxOutputChars / 2));
        if (out.length() > maxChars) out = out.substring(0, maxChars).trim();
        if (ResponseVerifier.shouldBlock(out)) {
            return faqOrKbFallback(question);
        }
        StringBuilder sb = new StringBuilder();
        String[] rawLines = out.split("\\n", -1);
        for (int li = 0; li < rawLines.length; li++) {
            String line = rawLines[li].trim();
            if (line.isEmpty()) {
                if (sb.length() > 0 && sb.charAt(sb.length() - 1) != '\n') sb.append('\n');
                continue;
            }
            boolean hasColor = line.indexOf('\u00A7') >= 0;
            String wrapped = wrapColoredLine(line, 46);
            if (li > 0 && sb.length() > 0) sb.append('\n');
            sb.append(hasColor ? wrapped : ("§f" + wrapped));
        }
        return "§a[§bBotHelper-TNTD§a] §f" + sb.toString().trim();
    }

    /** Ngắt dòng dài ≤ maxChars, giữ nguyên mã màu § đang mở. */
    private static String wrapColoredLine(String line, int maxChars) {
        if (line.length() <= maxChars) return line;
        StringBuilder out = new StringBuilder();
        String active = "";
        int vis = 0;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\u00A7' && i + 1 < line.length()) {
                char k = line.charAt(i + 1);
                if ((k == 'x' || k == 'X') && i + 13 < line.length()) {
                    active = line.substring(i, i + 14);
                    out.append(active);
                    i += 13;
                } else {
                    if ("0123456789abcdef".indexOf(Character.toLowerCase(k)) >= 0) active = line.substring(i, i + 2);
                    out.append(c).append(k);
                    i++;
                }
                continue;
            }
            if (c == '\n') { vis = 0; out.append(c); continue; }
            if (vis >= maxChars && c == ' ') { out.append('\n').append(active); vis = 0; continue; }
            out.append(c);
            vis++;
        }
        return out.toString();
    }

    private String faqOrKbFallback(String question) {
        boolean matched = faq.matches(question);
        String f = faq.answer(question);
        if (matched && f != null && !f.isBlank() && !f.equals("fallback")) return f;
        if (kb != null && kb.size() > 0) {
            List<KnowledgeIndex.Doc> docs = kb.search(question, 1);
            if (!docs.isEmpty()) return docs.get(0).text;
        }
        return f == null || f.isBlank() ? "Mình chưa hiểu câu hỏi. Thử /tntd hoặc /help." : f;
    }

    private void audit(String actor, String action, long startMs, String usedModel, String question) {
        if (audit == null) return;
        try {
            long latency = System.currentTimeMillis() - startMs;
            String redacted = AiSafetyLogic.redact(question);
            if (redacted.length() > 200) redacted = redacted.substring(0, 200);
            audit.record(actor == null ? "?" : actor, action, latency, usedModel,
                    AiSafetyLogic.estimateTokens(question), 0, redacted);
        } catch (Throwable t) {
            vn.aphongvn.phong.api.Diag.warn("PhongBotEngine.audit", t);
        }
    }

    public static String maskSecrets(String s) {
        if (s == null) return "";
        String out = s.replaceAll("(?i)\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b", "***IP***");
        out = out.replaceAll("(?i)(password|mat khau|matkhau)\\s*[:=]\\s*\\S+", "$1=***");
        return out;
    }

    public void shutdown() {
        try { executor.shutdownNow(); } catch (Throwable t) { vn.aphongvn.phong.api.Diag.warn("PhongBotEngine.shutdown", t); }
    }
}
