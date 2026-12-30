package vn.tntd.bot;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Chặng 7.4 — PhongBot runtime:
 *  - HTTP treo không chặn main thread (askAsync trả ngay), fallback FAQ khi lỗi/timeout.
 *  - Xoay key #1 → #2 khi key #1 bị 429.
 *  - Coalescer: 10 câu hỏi trùng đồng thời → 1 lần gọi AI.
 *  - AnswerCache LRU + TTL, KnowledgeIndex BM25, ChatLoopGuard, ActionSchemaValidator, OutputSafetyFilter.
 */
class BotRuntimeTest {

    private static FaqProvider faq() {
        return new FaqProvider(List.of(new FaqProvider.Entry(List.of("tu vi", "xp"), "FAQ-xp")), "FAQ-fallback");
    }

    @Test
    void hangingHttpNeverBlocksCallerAndFallsBackToFaq() {
        GeminiKeyManager km = new GeminiKeyManager(List.of("key-1111aaaa"));
        PhongBotEngine engine = new PhongBotEngine(km, "gemini-2.5-flash", "sys", 500, 3, faq(), null,
                new AnswerCache(), null, 2, 20);
        engine.setHttpCaller((key, prompt) -> {
            try { Thread.sleep(600); } catch (InterruptedException ignored) {}
            throw new IllegalStateException("timeout");
        });
        long t0 = System.currentTimeMillis();
        CompletableFuture<String> fut = engine.askAsync("Tester", "tu vi cua toi sao roi?");
        long elapsed = System.currentTimeMillis() - t0;
        assertTrue(elapsed < 100, "askAsync phải trả ngay không chờ HTTP (thực tế " + elapsed + "ms)");
        String ans = fut.orTimeout(5, TimeUnit.SECONDS).join();
        assertEquals("FAQ-xp", ans, "lỗi HTTP → fallback FAQ");
        engine.shutdown();
    }

    @Test
    void keyRotationOn429UsesSecondKey() {
        GeminiKeyManager km = new GeminiKeyManager(List.of("key-aaaa1111", "key-bbbb2222"));
        PhongBotEngine engine = new PhongBotEngine(km, "gemini-2.5-flash", "sys", 500, 3, faq(), null,
                new AnswerCache(), null, 2, 20);
        AtomicInteger firstCalls = new AtomicInteger();
        AtomicInteger secondCalls = new AtomicInteger();
        engine.setHttpCaller((key, prompt) -> {
            if (key.equals("key-aaaa1111")) {
                firstCalls.incrementAndGet();
                throw new IllegalStateException("Gemini HTTP 429");
            }
            secondCalls.incrementAndGet();
            return "Trả lời từ key #2 về tu vi";
        });
        String ans = engine.askAsync("Tester", "tu vi cua toi the nao").orTimeout(5, TimeUnit.SECONDS).join();
        assertTrue(ans.contains("key #2"), "phải xoay sang key #2: " + ans);
        assertTrue(secondCalls.get() >= 1);
        assertTrue(firstCalls.get() >= 1);
        // Key #1 bị 429 → health hiện cooldown, không lộ raw key
        String health = String.join("\n", km.healthLines(System.currentTimeMillis()));
        assertFalse(health.contains("key-aaaa1111"), "không lộ raw key");
        assertTrue(health.contains("cooldown"), "key 429 vào cooldown: " + health);
        engine.shutdown();
    }

    @Test
    void coalescerTenConcurrentIdenticalQuestionsCallMockOnce() throws Exception {
        GeminiKeyManager km = new GeminiKeyManager(List.of("key-cccc3333"));
        PhongBotEngine engine = new PhongBotEngine(km, "gemini-2.5-flash", "sys", 500, 3, faq(), null,
                new AnswerCache(), null, 4, 20);
        AtomicInteger calls = new AtomicInteger();
        engine.setHttpCaller((key, prompt) -> {
            calls.incrementAndGet();
            try { Thread.sleep(250); } catch (InterruptedException ignored) {}
            return "Câu trả lời chung cho /menu";
        });
        CountDownLatch go = new CountDownLatch(1);
        List<CompletableFuture<String>> futs = new java.util.ArrayList<>();
        for (int i = 0; i < 10; i++) {
            futs.add(engine.askAsync("User" + i, "Menu o dau  vay?").thenApply(ans -> {
                try { go.await(); } catch (InterruptedException ignored) {}
                return ans;
            }));
        }
        // Chờ tất cả đăng ký coalescer trước khi mở khóa
        Thread.sleep(50);
        go.countDown();
        for (CompletableFuture<String> f : futs) assertTrue(f.orTimeout(5, TimeUnit.SECONDS).join().contains("Câu trả lời chung cho /menu"));
        assertEquals(1, calls.get(), "10 câu trùng đồng thời → chỉ 1 lần gọi AI");
        engine.shutdown();
    }

    @Test
    void answerCacheLruAndTtl() {
        AnswerCache c = new AnswerCache(3, 1000L);
        c.put("a", "1", 0L);
        c.put("b", "2", 0L);
        c.put("c", "3", 0L);
        assertEquals("1", c.get("a", 500L), "truy cập a → mới nhất");
        c.put("d", "4", 500L); // loại b (ít dùng nhất)
        assertNull(c.get("b", 600L), "b bị đẩy khỏi LRU size 3");
        assertEquals("1", c.get("a", 600L));
        assertNull(c.get("a", 2000L), "quá TTL 1000ms → null");
        c.put("x", "y", 5000L);
        assertNotNull(c.get("x", 5999L), "trước hết hạn còn dùng");
        assertNull(c.get("x", 6001L), "sau TTL → null");
    }

    @Test
    void knowledgeIndexBm25FindsRelevantDoc() {
        KnowledgeIndex kb = new KnowledgeIndex();
        kb.addDoc(new KnowledgeIndex.Doc("glossary", "Tu vi tang theo bac, dot pha khi day thanh cong."));
        kb.addDoc(new KnowledgeIndex.Doc("economy", "Linh Thach dung mua ban cho, hop thu nhan do."));
        kb.addDoc(new KnowledgeIndex.Doc("craft", "Cong thuc che tao dung nguyen lieu, cuong hoa vu khi."));
        List<KnowledgeIndex.Doc> res = kb.search("che tao cuong hoa nguyen lieu", 2);
        assertFalse(res.isEmpty());
        assertEquals("craft", res.get(0).source, "tài liệu chế tạo phải đứng đầu");
        assertEquals("", kb.contextFor("xyzzy quux", 2, 100));
        String ctx = kb.contextFor("linh thach", 1, 1000);
        assertTrue(ctx.contains("economy"));
    }

    @Test
    void loopGuardSchemaValidatorAndSafetyFilter() {
        ChatLoopGuard g = new ChatLoopGuard();
        assertTrue(g.shouldIgnoreMessage(true, "xin chao"), "author.isBot → bỏ qua");
        assertTrue(g.shouldIgnoreMessage(false, "[TNTD] thông báo"), "tiền tố [TNTD] → bỏ qua");
        assertTrue(g.shouldIgnoreMessage(false, "[BotHelper-TNTD] xin chào"), "tiền tố BotHelper → bỏ qua");
        assertTrue(g.shouldIgnoreMessage(false, "[BotAdmin-TNTD] done"), "tiền tố BotAdmin → bỏ qua");
        assertFalse(g.shouldIgnoreMessage(false, "tu vi cua toi the nao"));
        long t = 1000L;
        for (int i = 0; i < 4; i++) assertTrue(g.allowSend("global", t + i), "4 tin đầu được phép");
        assertFalse(g.allowSend("global", t + 10), "tin thứ 5/phút bị chặn");
        assertTrue(g.allowSend("other", t + 10), "kênh khác có hạn mức riêng");
        assertTrue(g.allowSend("global", t + 61_000L), "sang phút mới mở lại");

        ActionRegistry reg = new ActionRegistry();
        assertTrue(ActionSchemaValidator.validate("{\"action\":\"read.online\",\"args\":\"\"}", reg).valid);
        assertFalse(ActionSchemaValidator.validate("{\"action\":\"op\",\"args\":\"me\"}", reg).valid, "action cấm bị từ chối");
        assertFalse(ActionSchemaValidator.validate("không phải json", reg).valid);
        assertFalse(ActionSchemaValidator.validate("{\"action\":\"khong.ton_tai\"}", reg).valid);
        assertTrue(ActionSchemaValidator.confirmActions(reg).contains("confirm.kick"));

        assertEquals("***IP***", OutputSafetyFilter.sanitize("ip la 192.168.1.5 nhe").replaceAll(".*(\\*\\*\\*IP\\*\\*\\*).*", "$1"));
        assertFalse(OutputSafetyFilter.stripDangerousFormatting("§l<click:/op>x").contains("§l"));
        assertFalse(OutputSafetyFilter.stripDangerousFormatting("§l<click:/op>x").contains("<click"));
        assertTrue(ResponseVerifier.shouldBlock("Dùng /khong_co_lệnh_nay đi"));
        assertFalse(ResponseVerifier.shouldBlock("Dùng /menu hoặc /chontuong"));
    }
}
