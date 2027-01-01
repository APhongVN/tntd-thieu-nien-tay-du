package vn.tntd.bot;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import vn.aphongvn.phong.api.AdminRegistry;
import vn.aphongvn.phong.api.PlatformAdapter;
import vn.aphongvn.phong.core.PhongCore;
import vn.tntd.bot.helper.BotHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * PhongBot 1.0.0 — AI quản trị + Discord (phụ thuộc PhongCore).
 * Chặng 7.4: lõi AI hoàn toàn async qua PhongBotEngine (0 blocking get/join trên main thread),
 * nối GeminiKeyManager (xoay key + backoff 429, /bot keys health chỉ fingerprint 4 ký tự),
 * RequestCoalescer, AnswerCache LRU 500 TTL 6h, KnowledgeIndex BM25, AiCircuitBreaker,
 * ResponseVerifier, OutputSafetyFilter, ActionSchemaValidator/DryRun (ConfirmGui), ai_audit_log SQL,
 * NotificationSink (DiscordSrvSink/NoopNotificationSink thay JDA reflection), ChatLoopGuard.
 */
public final class PhongBotPlugin extends JavaPlugin {

    private static final String PREFIX = "§8[§bTNTD§8] §f";

    private PhongCore core;
    private PlatformAdapter adapter;
    private ActionRegistry registry;
    private AiProvider provider;
    private FaqProvider faq;
    private ConfirmGui confirmGui;
    private NotificationSink sink;
    private PhongBotEngine engine;
    private KnowledgeIndex knowledge;
    private GeminiKeyManager keyManager;
    private AnswerCache answerCache;
    private ChatLoopGuard loopGuard;
    private BotHelper helper;
    private PlayerSupportService support;

    private final Map<UUID, long[]> rateWindow = new ConcurrentHashMap<>();
    private final Map<UUID, AtomicInteger> dailyQuota = new ConcurrentHashMap<>();
    private final Map<UUID, String> quotaDay = new ConcurrentHashMap<>();
    private final Map<String, LinkCode> linkCodes = new ConcurrentHashMap<>();
    private final Map<Long, UUID> discordLinks = new ConcurrentHashMap<>();

    /** Ngày theo múi giờ UTC+7 (Việt Nam) — dùng reset dailyQuota lúc 00:00. */
    public static String dayKeyUtc7() {
        return java.time.LocalDate.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh")).toString();
    }

    /** Xoá quota khi sang ngày mới UTC+7 (IDEA-0064..0066). */
    public boolean resetQuotaIfNewDay(UUID user) {
        String today = dayKeyUtc7();
        String prev = quotaDay.put(user, today);
        if (prev == null || !prev.equals(today)) {
            dailyQuota.put(user, new AtomicInteger(0));
            return prev != null;
        }
        return false;
    }

    /** Kiểm tra + tăng quota ngày; gọi sau khi đã check rate limit phút. */
    public boolean consumeDailyQuota(UUID user) {
        resetQuotaIfNewDay(user);
        int dailyCap = getConfig().getInt("security.daily-quota-per-user", 200);
        int used = dailyQuota.computeIfAbsent(user, k -> new AtomicInteger()).incrementAndGet();
        return used <= dailyCap;
    }

    /** Cầu dao AI (giữ cho tương thích kiểm thử cũ) — engine có cầu dao riêng cùng ngưỡng. */
    public boolean isAiCircuitOpen() {
        return engine != null ? engine.isCircuitOpen(System.currentTimeMillis()) : false;
    }

    public void recordAiSuccess() { if (engine != null) engine.recordAiSuccess(); }

    public void recordAiFailure() { if (engine != null) engine.recordAiFailure(System.currentTimeMillis()); }

    /** Kiểm tra quyền duyệt ConfirmGui (IDEA-0135). */
    public static boolean canApproveConfirm(Player p) {
        return p != null && p.hasPermission("phong.bot.admin");
    }

    public static final class LinkCode {
        public final UUID player;
        public final String code;
        public final long expiresAt;
        public LinkCode(UUID player, String code, long expiresAt) {
            this.player = player; this.code = code; this.expiresAt = expiresAt;
        }
    }

    public PhongCore core() { return core; }
    public ActionRegistry registry() { return registry; }
    public AiProvider provider() { return provider; }
    public FaqProvider faq() { return faq; }
    public PhongBotEngine engine() { return engine; }
    public KnowledgeIndex knowledge() { return knowledge; }
    public NotificationSink notificationSink() { return sink; }
    public ChatLoopGuard loopGuard() { return loopGuard; }
    public BotHelper helper() { return helper; }

    public void msg(CommandSender sender, String text) {
        if (sender == null) return;
        if (core != null && core.messages() != null) core.messages().sendRaw(sender, PREFIX + text);
        else if (sender instanceof Player p) adapter.sendMessage(p, net.kyori.adventure.text.Component.text(PREFIX + text));
    }

    @Override
    public void onEnable() {
        core = PhongCore.get();
        if (core == null) {
            getLogger().severe("Thiếu PhongCore — PhongBot không thể khởi động!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        saveDefaultConfig();
        adapter = core.adapter();
        registry = new ActionRegistry();
        loopGuard = new ChatLoopGuard();
        faq = buildFaq();
        answerCache = new AnswerCache(
                getConfig().getInt("ai.cache-max-entries", AnswerCache.DEFAULT_MAX),
                getConfig().getLong("ai.cache-ttl-hours", 6L) * 3600_000L);

        // KnowledgeIndex BM25 từ DOCUMENTATION/kb_generated.jsonl (nếu có; cấu hình đường dẫn)
        knowledge = new KnowledgeIndex();
        try {
            String kbPath = getConfig().getString("ai.kb-path", "DOCUMENTATION/kb_generated.jsonl");
            java.io.File kbFile = new java.io.File(kbPath);
            if (!kbFile.isAbsolute()) {
                kbFile = new java.io.File(Bukkit.getWorldContainer(), kbPath);
            }
            if (!kbFile.isFile()) {
                kbFile = new java.io.File("C:/Users/ASUS/Desktop/TNTD_WORKSPACE/DOCUMENTATION/kb_generated.jsonl");
            }
            int loaded = knowledge.loadFromJsonl(kbFile);
            getLogger().info("KnowledgeIndex BM25: " + loaded + " đoạn từ " + kbFile.getName());
        } catch (Throwable t) {
            vn.aphongvn.phong.api.Diag.warn("PhongBot.kbPath", t);
        }

        keyManager = buildKeyManager();
        provider = buildProvider();

        // NotificationSink: DiscordSRV nếu có, ngược lại Noop (0 stacktrace, không JDA reflection)
        NotificationSink dsv = new DiscordSrvSink();
        sink = getConfig().getBoolean("discord.enabled", false) && dsv.isAvailable() ? dsv : new NoopNotificationSink();

        engine = new PhongBotEngine(keyManager, getConfig().getString("ai.model", "gemini-2.5-flash"),
                getConfig().getString("ai.system-prompt", ""),
                getConfig().getInt("ai.max-output-chars", 500),
                getConfig().getInt("ai.timeout-seconds", 12),
                faq, knowledge, answerCache,
                (actor, action, latency, model, tokensIn, tokensOut, redacted) ->
                        core.database().insertAiAudit(actor, action, latency, model, tokensIn, tokensOut, redacted, System.currentTimeMillis()),
                getConfig().getInt("ai.worker-threads", 3),
                getConfig().getInt("ai.queue-capacity", PhongBotEngine.DEFAULT_QUEUE),
                getConfig().getString("ai.endpoint", GeminiProvider.DEFAULT_ENDPOINT));

        confirmGui = new ConfirmGui(this, core);
        helper = new BotHelper(faq, List.of("menu", "stats", "boss", "craft", "shop", "ah", "mail", "quests", "enhance", "enchants", "auraskills"),
                this::liveServerData);

        var askCmd = getCommand("ask");
        if (askCmd != null) askCmd.setExecutor(this);
        var linkCmd = getCommand("link");
        if (linkCmd != null) linkCmd.setExecutor(this);
        support = new PlayerSupportService(this);
        getServer().getPluginManager().registerEvents(support, this);
        support.start();
        registerAdmin();

        getLogger().info("PhongBot 1.0.0 bật — AI=" + (provider != null && provider.isAvailable() ? provider.name() : "FAQ fallback")
                + ", keys=" + keyManager.size() + ", action=" + registry.ids().size()
                + ", KB=" + knowledge.size() + ", sink=" + sink.name() + ".");
    }

    @Override
    public void onDisable() {
        if (support != null) support.stop();
        if (engine != null) engine.shutdown();
        if (sink != null) sink.close();
        getLogger().info("PhongBot 1.0.0 tắt.");
    }

    /** Nhận cảnh báo từ PhongOps (gọi qua reflection) — phát cho staff, ghi log và gửi DiscordSink nếu có. */
    public void notifyOpsAlert(String text) {
        if (text == null || text.isBlank()) return;
        getLogger().warning(text.startsWith("[PhongOps]") ? text : "[PhongOps] " + text);
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.hasPermission("phong.admin") || p.isOp()) {
                p.sendMessage(PREFIX + "§c" + text);
            }
        }
        try { if (sink != null && sink.isAvailable()) sink.send("admin", "[TNTD] " + ChatLoopGuard.plainForDiscord(text)); }
        catch (Throwable t) { vn.aphongvn.phong.api.Diag.warn("PhongBot.notifyOpsAlert", t); }
    }

    private GeminiKeyManager buildKeyManager() {
        List<String> keys = new ArrayList<>();
        // Key chính từ biến môi trường
        String env = getConfig().getString("ai.api-key-env", "GEMINI_API_KEY");
        String first = System.getenv(env);
        if (first != null && first.trim().length() >= 20) keys.add(first.trim());
        // Nhiều key tùy chọn (xoay vòng/backoff 429): ai.api-keys-env (dạng "KEY1,KEY2")
        String multiEnv = getConfig().getString("ai.api-keys-env", "GEMINI_API_KEYS");
        String multi = System.getenv(multiEnv);
        if (multi != null && !multi.isBlank()) {
            for (String k : multi.split(",")) if (k.trim().length() >= 20 && !keys.contains(k.trim())) keys.add(k.trim());
        }
        return new GeminiKeyManager(keys);
    }

    private FaqProvider buildFaq() {
        List<FaqProvider.Entry> list = new ArrayList<>();
        List<Map<?, ?>> raw = getConfig().getMapList("faq");
        for (Map<?, ?> m : raw) {
            List<String> keys = new ArrayList<>();
            Object k = m.get("keys");
            if (k instanceof List<?> kl) for (Object o : kl) keys.add(String.valueOf(o));
            String ans = String.valueOf(m.get("answer"));
            list.add(new FaqProvider.Entry(keys, ans));
        }
        String def = getConfig().getString("faq-default-answer", "Xin lỗi, mình chưa hiểu. Dùng /help để xem các lệnh.");
        return new FaqProvider(list, def);
    }

    private AiProvider buildProvider() {
        String provName = getConfig().getString("ai.provider", "gemini");
        if ("none".equalsIgnoreCase(provName) || "faq".equalsIgnoreCase(provName)) return null;
        String key = keyManager == null ? null : keyManager.nextUsable(System.currentTimeMillis());
        if (key == null || key.isBlank()) return null;
        String model = getConfig().getString("ai.model", "gemini-2.5-flash");
        String endpoint = getConfig().getString("ai.endpoint", GeminiProvider.DEFAULT_ENDPOINT);
        int timeout = getConfig().getInt("ai.timeout-seconds", 12);
        return new GeminiProvider(key, model, endpoint, timeout);
    }

    /** P48: GUI /bot keys health — bảng quản trị bot (số key, provider, KB, cache, cooldown từng key). */
    private void handleBotKeysGui(Player p) {
        var menus = core.menus();
        if (menus == null) { msg(p, "MenuService chưa sẵn sàng."); return; }
        var base = new vn.aphongvn.phong.core.gui.BaseScreen(menus);
        var menu = base.create("Bot AI · Keys Health", 54);
        java.util.List<String> health = keyManager == null ? java.util.List.of() : keyManager.healthLines(System.currentTimeMillis());
        ItemStack hd = new ItemStack(org.bukkit.Material.NETHER_STAR);
        var hm = hd.getItemMeta();
        if (hm != null) {
            hm.displayName(vn.aphongvn.phong.api.TextStyle.legacyAllowBold("§6✦ PhongBot · Trạng Thái AI ✦"));
            hm.setLore(java.util.Arrays.asList(
                    "§fProvider: §e" + (provider != null && provider.isAvailable() ? provider.name() : "FAQ fallback"),
                    "§fKeys: §a" + (keyManager == null ? 0 : keyManager.size()),
                    "§fKnowledge: §b" + knowledge.size() + " đoạn",
                    "§fCache: §d" + answerCache.size(),
                    "§7Key chỉ hiển thị 4 ký tự cuối (fingerprint)"
            ));
            hd.setItemMeta(hm);
        }
        menu.getInventory().setItem(4, hd);
        int[] slots = {11, 12, 13, 14, 15, 20, 21, 22, 23, 24};
        for (int i = 0; i < health.size() && i < slots.length; i++) {
            boolean ready = health.get(i).contains("[ready]");
            ItemStack it = new ItemStack(ready ? org.bukkit.Material.LIME_DYE : org.bukkit.Material.RED_DYE);
            var im = it.getItemMeta();
            if (im != null) {
                im.displayName(vn.aphongvn.phong.api.TextStyle.legacyAllowBold((ready ? "§a● " : "§c● ") + "Key #" + i));
                im.setLore(java.util.Arrays.asList("§7" + health.get(i), ready ? "§a✔ Sẵn sàng" : "§cĐang cooldown / tạm khóa"));
                it.setItemMeta(im);
            }
            menu.getInventory().setItem(slots[i], it);
        }
        ItemStack info = new ItemStack(org.bukkit.Material.BOOK);
        var im2 = info.getItemMeta();
        if (im2 != null) {
            im2.displayName(vn.aphongvn.phong.api.TextStyle.legacyAllowBold("§b✦ Cấu hình key"));
            im2.setLore(java.util.Arrays.asList(
                    "§7Đặt biến môi trường: §eGEMINI_API_KEY §fhoặc §eGEMINI_API_KEYS",
                    "§7Nhiều key cách nhau dấu phẩy để xoay vòng",
                    "§7Lệnh: §e/bot keys health §7| §e/ask <câu hỏi>"
            ));
            info.setItemMeta(im2);
        }
        menu.getInventory().setItem(29, info);
        base.buttonNoDebounce(menu, 31, info, pl -> { pl.closeInventory(); pl.performCommand("ask"); });
        base.setCloseAt(menu, 53);
        menus.open(p, menu);
    }

    private void registerAdmin() {
        AdminRegistry admin = core.admin();
        if (admin == null) return;
        admin.registerPage(new AdminRegistry.AdminPage() {
            @Override public String id() { return "bot"; }
            @Override public int order() { return 40; }
            @Override public String title() { return "PhongBot"; }
            @Override public List<String> lines() {
                List<String> out = new ArrayList<>();
                out.add("AI provider: " + (provider != null && provider.isAvailable() ? provider.name() : "FAQ fallback (thiếu API key)"));
                out.add("Keys: " + keyManager.size() + " | KB: " + knowledge.size() + " đoạn | Cache: " + answerCache.size());
                out.add("Action cho phép: " + String.join(", ", registry.ids()));
                out.add("Chờ owner xác nhận: " + registry.pendingConfirms().size());
                out.add("Notification sink: " + sink.name() + " | LoopGuard dropped(bot=" + loopGuard.droppedBotCount() + ", rate=" + loopGuard.droppedRateCount() + ")");
                out.add("Theo dõi tiến trình: " + (support == null ? "chưa bật" : "đang bật (3 gợi ý/10 phút, cooldown 5 phút/chủ đề)"));
                out.add("Lệnh: /ask [câu hỏi], /link, /bot keys health | /phongadmin bot confirm <owner>");
                return out;
            }
        });
        admin.registerSubcommand("bot", args -> {
            if (args.length >= 2 && args[1].equalsIgnoreCase("confirm")) {
                if (args.length >= 3 && Bukkit.getPlayerExact(args[2]) != null) {
                    confirmGui.open(Bukkit.getPlayerExact(args[2]), registry);
                    return "Đã mở bảng duyệt.";
                }
                return "Dùng: /phongadmin bot confirm <owner>";
            }
            if (args.length >= 3 && args[1].equalsIgnoreCase("keys") && args[2].equalsIgnoreCase("health")) {
                return keysHealthText();
            }
            return "Dùng: /phongadmin bot confirm <owner> | keys health";
        });
    }

    /** Health key Gemini — chỉ fingerprint 4 ký tự cuối, không bao giờ lộ raw key. */
    public String keysHealthText() {
        long now = System.currentTimeMillis();
        StringBuilder sb = new StringBuilder("§6Gemini keys (§f" + keyManager.size() + "§6):");
        for (String line : keyManager.healthLines(now)) sb.append("\n§7- ").append(line);
        sb.append("\n§7Circuit: ").append(isAiCircuitOpen() ? "§cMỞ (chờ hồi)" : "§aĐÓNG")
                .append("§7 | Cache: §f").append(answerCache.size()).append("§7 | KB: §f").append(knowledge.size());
        String lastErr = engine == null ? "" : engine.lastError();
        if (!lastErr.isEmpty()) sb.append("§7 | Lỗi gần nhất: §c").append(lastErr);
        return sb.toString();
    }

    // ===================== PERMISSION / RATE LIMIT =====================

    private boolean hasPermission(String identity, String perm) {
        if (identity == null) return false;
        if (identity.startsWith("console")) return true;
        Player p = Bukkit.getPlayerExact(identity);
        return p != null && p.hasPermission(perm);
    }

    private boolean checkRateLimit(UUID user) {
        int perMin = getConfig().getInt("security.rate-limit-per-minute-per-user", 5);
        long now = System.currentTimeMillis();
        long[] w = rateWindow.computeIfAbsent(user, k -> new long[]{now, 0});
        if (now - w[0] > 60_000L) { w[0] = now; w[1] = 0; }
        if (w[1] >= perMin) return false;
        w[1]++;
        return consumeDailyQuota(user);
    }

    // ===================== BOTHELPER — DỮ LIỆU THỰC SERVER =====================

    /** Dữ liệu server thực (không phụ thuộc người hỏi) cho BotHelper. */
    private String liveServerData(String topic) {
        if (topic == null) return null;
        switch (topic) {
            case "status": {
                double tps = Bukkit.getTPS()[0];
                double mspt = Bukkit.getAverageTickTime();
                int online = Bukkit.getOnlinePlayers().size();
                return "Online: §f" + online + " §7người · TPS: §f" + String.format(java.util.Locale.ROOT, "%.2f", tps)
                        + " §7· MSPT: §f" + String.format(java.util.Locale.ROOT, "%.1f", mspt)
                        + " ms §7· Thế giới chính: §f" + (Bukkit.getWorlds().isEmpty() ? "?" : Bukkit.getWorlds().get(0).getName());
            }
            case "boss": {
                var boss = Bukkit.getPluginManager().getPlugin("PhongBoss");
                if (boss == null || !boss.isEnabled()) return "PhongBoss chưa bật — chưa có lịch boss thực.";
                int hour = 20, min = 0;
                try {
                    var cfg = boss.getClass().getMethod("getConfig").invoke(boss);
                    hour = (Integer) cfg.getClass().getMethod("getInt", String.class, int.class).invoke(cfg, "schedule.hour", 20);
                    min = (Integer) cfg.getClass().getMethod("getInt", String.class, int.class).invoke(cfg, "schedule.minute", 0);
                } catch (Throwable ignored) { }
                return "PhongBoss đang bật — lịch boss hằng tuần lúc §f" + String.format("%02d:%02d", hour, min)
                        + " §7(giờ máy chủ) · xem chi tiết tại §f/boss§7.";
            }
            case "worlds": {
                StringBuilder sb = new StringBuilder("Thế giới đang nạp: §f");
                boolean first = true;
                for (var w : Bukkit.getWorlds()) {
                    if (!first) sb.append("§7, §f");
                    sb.append(w.getName()).append(" §8(").append(w.getEnvironment().name().toLowerCase()).append(")");
                    first = false;
                }
                sb.append("§7 · 5 cõi Tây Du tại /warps.");
                return sb.toString();
            }
            case "ops": {
                try {
                    var ops = Bukkit.getPluginManager().getPlugin("PhongOps");
                    if (ops == null || !ops.isEnabled()) return "PhongOps chưa bật — không có dữ liệu audit thật.";
                    Object rep = ops.getClass().getMethod("auditReport").invoke(ops);
                    String s = String.valueOf(rep).replace("\n", " · ");
                    // Gọn: chỉ trả phần tổng quan cho người chơi, không lộ hướng dẫn nội bộ
                    int cut = s.indexOf("§7Tổng:");
                    return cut > 0 ? s.substring(cut) : s;
                } catch (Throwable ignored) { return null; }
            }
            default:
                return null;
        }
    }

    /** Dữ liệu người chơi thực (đọc từ PhongRpg/PhongEconomy/PhongWorld nếu có). */
    private String livePlayerData(String requesterName, String topic) {
        Player p = Bukkit.getPlayerExact(requesterName);
        if (p == null) return null;
        try {
            if ("position".equals(topic)) {
                var loc = p.getLocation();
                return "Bạn đang ở §f" + p.getWorld().getName() + " §7tại §f(" + loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ() + ")§7.";
            }
            if ("player".equals(topic)) {
                StringBuilder sb = new StringBuilder("Hồ sơ thực của §f" + p.getName() + "§7: ");
                var rpgPlugin = Bukkit.getPluginManager().getPlugin("PhongRpg");
                if (rpgPlugin != null && rpgPlugin.isEnabled()) {
                    Object rpg = rpgPlugin.getClass().getMethod("rpg").invoke(rpgPlugin);
                    Object prof = rpg.getClass().getMethod("get", Player.class).invoke(rpg, p);
                    Object hero = prof.getClass().getField("hero").get(prof);
                    Object rank = prof.getClass().getField("rank").get(prof);
                    Object stage = prof.getClass().getField("stage").get(prof);
                    String h = hero == null ? "" : String.valueOf(hero);
                    sb.append("tướng §f").append(h.isEmpty() ? "chưa chọn" : h)
                      .append(" §7· bậc §f").append(rank).append(" §7tầng §f").append(stage);
                }
                var coreP = core;
                if (coreP != null && coreP.database() != null) {
                    String nick = coreP.database().get(p.getUniqueId(), "nickname");
                    if (nick != null && !nick.isBlank()) sb.append(" §7· biệt danh §f").append(nick);
                }
                sb.append(" §7· thế giới §f").append(p.getWorld().getName());
                return sb.toString();
            }
        } catch (Throwable ignored) { }
        return null;
    }

    // ===================== XỬ LÝ CÂU HỎI (ASYNC THUẦN) =====================

    /**
     * Hỏi bất đồng bộ: trả CompletableFuture ngay (không blocking). Main-thread chỉ gọi askAsync và gắn callback.
     */
    public CompletableFuture<String> askAsync(final String requesterName, String question) {
        if (question == null || question.trim().isEmpty()) {
            return CompletableFuture.completedFuture("Dùng: /ask <câu hỏi>");
        }
        Player p = Bukkit.getPlayerExact(requesterName);
        UUID uid = p != null ? p.getUniqueId() : UUID.nameUUIDFromBytes(requesterName.getBytes());
        if (!checkRateLimit(uid)) {
            int perMin = getConfig().getInt("security.rate-limit-per-minute-per-user", 5);
            return CompletableFuture.completedFuture("§cBạn hỏi quá nhanh (tối đa " + perMin + " câu/phút). Thử lại sau.");
        }
        if (registry.isPromptInjectionAttempt(question)) {
            getLogger().warning("[Audit] Từ chối prompt-injection từ " + requesterName + ": " + PhongBotEngine.maskSecrets(question));
            return CompletableFuture.completedFuture("§cMình không thể thực hiện yêu cầu đó. Chỉ hỗ trợ câu hỏi thông tin và hành động đã được duyệt.");
        }
        String q = question.trim();
        if (q.startsWith("action ")) {
            String rest = q.substring("action ".length()).trim();
            String[] parts = rest.split("\\s+", 2);
            String id = parts[0];
            String args = parts.length > 1 ? parts[1] : "";
            ActionRegistry.Action a = registry.authorize(id, requesterName, this::hasPermission);
            if (a == null) {
                getLogger().warning("[Audit] Từ chối action " + id + " cho " + requesterName);
                return CompletableFuture.completedFuture("§cBạn không có quyền hoặc hành động không hợp lệ: " + id);
            }
            return CompletableFuture.completedFuture(runAction(a, p, args));
        }
        // BotHelper: ưu tiên dữ liệu thực server/người chơi (phân biệt rõ với FAQ tĩnh)
        String liveTopic = BotHelper.liveTopicOf(q);
        if ("player".equals(liveTopic) || "position".equals(liveTopic)) {
            String live = livePlayerData(requesterName, liveTopic);
            if (live != null) return CompletableFuture.completedFuture(BotHelper.LIVE_TAG + live);
        }
        if (helper != null) {
            String live = helper.answerLive(q);
            if (live != null) return CompletableFuture.completedFuture(live);
        }
        // AI/FAQ async — KHÔNG block main thread
        final PhongBotEngine eng = engine;
        if (eng == null) return CompletableFuture.completedFuture(BotHelper.FAQ_TAG + faq.answer(PhongBotEngine.maskSecrets(q)));
        boolean aiActive = provider != null && provider.isAvailable() && keyManager != null && keyManager.hasUsable(System.currentTimeMillis());
        return eng.askAsync(requesterName, q).thenApply(ans -> aiActive ? ans : BotHelper.FAQ_TAG + ans);
    }

    /** Đồng bộ tương thích cho code cũ (CLI/Discord worker ngoài main thread) — KHÔNG gọi trên main thread. */
    public String handleQuestion(String requesterName, String question) {
        if (Bukkit.isPrimaryThread()) {
            // Trên main thread tuyệt đối không chờ: trả lời FAQ ngay và chạy nền để làm ấm cache
            askAsync(requesterName, question);
            String q = question == null ? "" : question.trim();
            if (q.isEmpty()) return "Dùng: /ask <câu hỏi>";
            if (registry != null && registry.isPromptInjectionAttempt(question)) {
                return "§cMình không thể thực hiện yêu cầu đó. Chỉ hỗ trợ câu hỏi thông tin và hành động đã được duyệt.";
            }
            if (q.startsWith("action ")) {
                Player p = Bukkit.getPlayerExact(requesterName);
                String rest = q.substring("action ".length()).trim();
                String[] parts = rest.split("\\s+", 2);
                ActionRegistry.Action a = registry.authorize(parts[0], requesterName, this::hasPermission);
                if (a == null) return "§cBạn không có quyền hoặc hành động không hợp lệ: " + parts[0];
                return runAction(a, p, parts.length > 1 ? parts[1] : "");
            }
            String liveTopic = BotHelper.liveTopicOf(q);
            if ("player".equals(liveTopic) || "position".equals(liveTopic)) {
                String live = livePlayerData(requesterName, liveTopic);
                if (live != null) return BotHelper.LIVE_TAG + live;
            }
            if (helper != null) {
                String live = helper.answerLive(q);
                if (live != null) return live;
            }
            return BotHelper.FAQ_TAG + faq.answer(PhongBotEngine.maskSecrets(q));
        }
        try {
            return askAsync(requesterName, question).get(15, java.util.concurrent.TimeUnit.SECONDS);
        } catch (Throwable t) {
            return faq.answer(PhongBotEngine.maskSecrets(question == null ? "" : question));
        }
    }

    private String runAction(ActionRegistry.Action a, Player requester, String args) {
        switch (a.id) {
            case "read.online":
                return "§7Online (" + Bukkit.getOnlinePlayers().size() + "): §f"
                        + String.join(", ", Bukkit.getOnlinePlayers().stream().map(Player::getName).toList());
            case "read.tps":
                return "§7TPS: §f" + String.format("%.2f", Bukkit.getTPS()[0])
                        + " §7MSPT: §f" + String.format("%.2f", Bukkit.getAverageTickTime());
            case "read.boss_schedule":
                return "§7Boss: 20:00 Thứ 2/4/6/7/CN — gõ /boss để xem chi tiết.";
            case "read.own_profile": {
                if (requester == null) return "§7Chỉ người chơi mới xem hồ sơ riêng.";
                return "§7Hồ sơ " + requester.getName() + ": bậc " + pluginRpgRank(requester)
                        + ", tướng " + pluginRpgHero(requester);
            }
            case "notify.announcement":
                if (args.isBlank()) return "§cCần nội dung thông báo.";
                core.broadcast("§e" + PhongBotEngine.maskSecrets(args));
                getLogger().info("[Audit] announcement bởi " + (requester == null ? "console" : requester.getName()));
                return "§aĐã gửi thông báo.";
            case "notify.remind_event":
                if (args.isBlank()) return "§cCần nội dung nhắc nhở.";
                core.broadcast("§6[NHẮC] §f" + PhongBotEngine.maskSecrets(args));
                return "§aĐã gửi nhắc sự kiện.";
            case "confirm.mute":
            case "confirm.kick":
            case "confirm.start_backup":
            case "confirm.spawn_boss": {
                String token = registry.requestConfirm(a, requester == null ? "console" : requester.getName(), PhongBotEngine.maskSecrets(args));
                if (requester != null && requester.hasPermission("phong.bot.admin")) {
                    confirmGui.open(requester, registry);
                }
                String preview = ActionSchemaValidator.dryRunPreview(a, args, Map.of());
                return "§eĐã tạo yêu cầu xác nhận (mã §f" + token + "§e). §8" + preview
                        + " §7Owner mở §f/phongadmin bot confirm <owner>§7 để duyệt.";
            }
            default:
                return "§cHành động không được hỗ trợ: " + a.id;
        }
    }

    private String pluginRpgRank(Player p) {
        try {
            var rpg = Bukkit.getPluginManager().getPlugin("PhongRpg");
            if (rpg != null) {
                Object prof = rpg.getClass().getMethod("rpg").invoke(rpg);
                Object r = prof.getClass().getMethod("get", Player.class).invoke(prof, p);
                return String.valueOf(r.getClass().getField("rank").get(r));
            }
        } catch (Throwable t) { vn.aphongvn.phong.api.Diag.debug("PhongBot.rpgRank", t); }
        return "?";
    }

    private String pluginRpgHero(Player p) {
        try {
            var rpg = Bukkit.getPluginManager().getPlugin("PhongRpg");
            if (rpg != null) {
                Object prof = rpg.getClass().getMethod("rpg").invoke(rpg);
                Object r = prof.getClass().getMethod("get", Player.class).invoke(prof, p);
                Object h = r.getClass().getField("hero").get(r);
                return h == null || String.valueOf(h).isEmpty() ? "chưa chọn" : String.valueOf(h);
            }
        } catch (Throwable t) { vn.aphongvn.phong.api.Diag.debug("PhongBot.rpgHero", t); }
        return "?";
    }

    /** Thực thi khi owner bấm duyệt trong ConfirmGui. */
    public String executeConfirmed(Player owner, ActionRegistry.PendingConfirm pc) {
        if (owner == null || !owner.hasPermission("phong.bot.admin")) return "§cKhông có quyền duyệt.";
        switch (pc.actionId) {
            case "confirm.mute": {
                Player t = Bukkit.getPlayerExact(pc.args.trim());
                if (t == null) return "§cKhông thấy người chơi: " + pc.args;
                t.sendMessage("§c[TNTD] Bạn đã bị cấm chat bởi quản trị viên.");
                try { t.setMetadata("phong_muted", new org.bukkit.metadata.FixedMetadataValue(this, true)); }
                catch (Throwable e) { vn.aphongvn.phong.api.Diag.warn("PhongBot.mute", e); }
                return "§aĐã mute " + t.getName() + ".";
            }
            case "confirm.kick": {
                Player t = Bukkit.getPlayerExact(pc.args.trim());
                if (t == null) return "§cKhông thấy người chơi: " + pc.args;
                t.kickPlayer("§c[TNTD] Bạn đã bị kick bởi quản trị viên.");
                return "§aĐã kick " + t.getName() + ".";
            }
            case "confirm.start_backup": {
                try {
                    var ops = Bukkit.getPluginManager().getPlugin("PhongOps");
                    if (ops != null) {
                        ops.getClass().getMethod("runBackupNow").invoke(ops);
                        return "§aĐã yêu cầu PhongOps sao lưu.";
                    }
                } catch (Throwable t) { vn.aphongvn.phong.api.Diag.warn("PhongBot.backup", t); }
                return "§cPhongOps chưa cài.";
            }
            case "confirm.spawn_boss": {
                try {
                    var boss = Bukkit.getPluginManager().getPlugin("PhongBoss");
                    if (boss != null) {
                        Object b = boss.getClass().getMethod("boss").invoke(boss);
                        String id = pc.args.trim().isEmpty() ? "HonTheMaVuong" : pc.args.trim();
                        Object res = b.getClass().getMethod("spawn", String.class, boolean.class).invoke(b, id, false);
                        return "§a" + res;
                    }
                } catch (Throwable t) {
                    return "§cLỗi spawn boss: " + t.getMessage();
                }
                return "§cPhongBoss chưa cài.";
            }
            default:
                return "§cHành động xác nhận không hợp lệ.";
        }
    }

    // ===================== LỆNH =====================

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        String name = cmd.getName().toLowerCase();
        if (name.equals("ask") || name.equals("hoi")) {
            String who = sender.getName();
            String q = args.length == 0 ? "" : String.join(" ", args);
            if (q.isBlank()) {
                if (sender instanceof Player p) {
                    new AskGui(core.menus()).open(p);
                } else {
                    msg(sender, "Dùng: /ask <câu hỏi>");
                }
                return true;
            }
            // Gọi async, khi xong quay lại main thread gửi tin (gửi chat thread-safe ở Bukkit)
            askAsync(who, q).thenAccept(ans -> core.messages().sendRaw(sender, BotHelper.decorate(ans)));
            return true;
        }
        if (name.equals("bot")) {
            if (!sender.hasPermission("phong.bot.admin")) { msg(sender, "§cBạn không có quyền."); return true; }
            if (args.length >= 2 && args[0].equalsIgnoreCase("keys") && args[1].equalsIgnoreCase("health")) {
                if (sender instanceof Player p) { handleBotKeysGui(p); return true; }
                for (String line : keysHealthText().split("\n")) msg(sender, line);
                return true;
            }
            if (args.length == 0 || args[0].equalsIgnoreCase("gui")) {
                if (sender instanceof Player p) { handleBotKeysGui(p); return true; }
                for (String line : keysHealthText().split("\n")) msg(sender, line);
                return true;
            }
            msg(sender, "Dùng: /bot | /bot keys health | /bot gui");
            return true;
        }
        if (name.equals("link") || name.equals("lienket")) {
            if (!(sender instanceof Player p)) {
                msg(sender, "§cChỉ người chơi dùng được /link.");
                return true;
            }
            if (!isAuthMeAuthenticated(p)) {
                msg(sender, "§cBạn cần đăng nhập AuthMe trước khi lấy mã liên kết.");
                return true;
            }
            String code = String.format("%06d", new java.security.SecureRandom().nextInt(1_000_000));
            int ttl = getConfig().getInt("security.link-code-ttl-minutes", 10);
            linkCodes.put(code, new LinkCode(p.getUniqueId(), code, System.currentTimeMillis() + ttl * 60_000L));
            msg(sender, "§aMã liên kết Discord (dùng 1 lần, hết hạn sau " + ttl + " phút): §e" + code);
            return true;
        }
        return false;
    }

    private boolean isAuthMeAuthenticated(Player p) {
        boolean provider = Bukkit.getPluginManager().getPlugin("AuthMe") != null;
        Boolean apiResult = null;
        try {
            if (provider) {
                Class<?> api = Class.forName("fr.xephi.authme.api.v3.AuthMeApi");
                Object inst = api.getMethod("getInstance").invoke(null);
                Object ok = api.getMethod("isAuthenticated", Player.class).invoke(inst, p);
                apiResult = Boolean.TRUE.equals(ok);
            }
        } catch (Throwable t) {
            vn.aphongvn.phong.api.Diag.debug("PhongBot.authme", t);
        }
        return AuthGateDecision.authenticated(true, provider, apiResult);
    }

    /** Xác thực mã liên kết Discord (gọi từ lớp Discord/HTTP nếu có). */
    public UUID consumeLinkCode(String code, long discordUserId) {
        LinkCode lc = linkCodes.remove(code);
        if (lc == null) return null;
        if (lc.expiresAt < System.currentTimeMillis()) return null;
        discordLinks.put(discordUserId, lc.player);
        return lc.player;
    }
}
