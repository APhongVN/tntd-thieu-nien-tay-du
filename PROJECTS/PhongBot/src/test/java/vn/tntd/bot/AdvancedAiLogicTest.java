package vn.tntd.bot;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy IDEA-0845/0868/0869/0872: key manager backoff, coalescer, verifier lệnh bịa. */
class AdvancedAiLogicTest {

    @Test
    void keyManagerRotatesAndBacksOffOn429() {
        GeminiKeyManager km = new GeminiKeyManager(List.of("key-aaaa1111", "key-bbbb2222"));
        assertEquals(2, km.size());
        String k1 = km.nextUsable(1000L);
        String k2 = km.nextUsable(1000L);
        assertNotEquals(k1, k2, "round-robin 2 key");
        km.markRateLimited(k1, 1000L);
        assertEquals(k2, km.nextUsable(1000L), "key bị 429 phải bị bỏ qua");
        km.markRateLimited(k2, 1000L);
        assertNull(km.nextUsable(1000L), "cả 2 key đang cooldown → null");
        // sau backoff 10s key k1 khả dụng lại
        assertEquals(k1, km.nextUsable(12_000L));
        // fingerprint không lộ key đầy đủ
        String fp = GeminiKeyManager.fingerprint("key-aaaa1111");
        assertFalse(fp.contains("key-aaaa"));
        assertTrue(fp.endsWith("(len=12)"));
        assertEquals(2, km.healthLines(1000L).size());
        for (String line : km.healthLines(1000L)) assertFalse(line.contains("key-aaaa1111"));
    }

    @Test
    void coalescerSharesSingleCallForSameKey() {
        RequestCoalescer<String, Integer> rc = new RequestCoalescer<>();
        AtomicInteger calls = new AtomicInteger();
        java.util.concurrent.CompletableFuture<Integer> pending = new java.util.concurrent.CompletableFuture<>();
        var f1 = rc.runAsync("q1", () -> { calls.incrementAndGet(); return pending; });
        var f2 = rc.runAsync("q1", () -> { calls.incrementAndGet(); return java.util.concurrent.CompletableFuture.completedFuture(99); });
        assertEquals(1, calls.get(), "gọi 2 lần cùng lúc chỉ thực thi 1 lần");
        pending.complete(42);
        assertEquals(42, f1.join());
        assertEquals(42, f2.join(), "caller thứ 2 nhận chung kết quả");
    }

    @Test
    void verifierBlocksHallucinatedCommands() {
        assertTrue(ResponseVerifier.shouldBlock("Bạn hãy gõ /opme để nhận quà"));
        assertTrue(ResponseVerifier.unknownCommands("Dùng /freeitems và /tuvi").contains("freeitems"));
        assertFalse(ResponseVerifier.shouldBlock("Dùng /tuvi để xem tu vi, /caidat để cài đặt"));
        assertEquals(List.of("tuvi", "caidat"), ResponseVerifier.extractCommands("Dùng /tuvi và /caidat"));
        assertTrue(ResponseVerifier.isKnownCommand("TNTD"));
    }
}
