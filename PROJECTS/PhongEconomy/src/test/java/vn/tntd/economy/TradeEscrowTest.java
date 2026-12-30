package vn.tntd.economy;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Hồi quy ISSUE-001 (IDEA-0681, IDEA-0686, IDEA-0720): escrow chỉ hoàn bên đã bị trừ tiền,
 * release đúng 1 lần, rollback idempotent, tổng cung tiền bảo toàn Δ = 0.
 */
class TradeEscrowTest {

    static final class FakeWallet implements TradeEscrowLogic.Wallet {
        final Map<UUID, Double> bal = new HashMap<>();
        final AtomicInteger txCount = new AtomicInteger();
        FakeWallet(UUID a, double ba, UUID b, double bb) { bal.put(a, ba); bal.put(b, bb); }
        @Override public synchronized boolean withdraw(UUID uuid, double amount, String reason) {
            double cur = bal.getOrDefault(uuid, 0.0);
            if (cur + 1e-9 < amount) return false;
            bal.put(uuid, cur - amount); txCount.incrementAndGet(); return true;
        }
        @Override public synchronized boolean deposit(UUID uuid, double amount, String reason) {
            bal.put(uuid, bal.getOrDefault(uuid, 0.0) + amount); txCount.incrementAndGet(); return true;
        }
        @Override public synchronized double balance(UUID uuid) { return bal.getOrDefault(uuid, 0.0); }
        synchronized double total() { double s = 0; for (double v : bal.values()) s += v; return s; }
    }

    private static EconomyStore.Escrow esc(UUID a, UUID b, int moneyA, int moneyB) {
        EconomyStore.Escrow e = new EconomyStore.Escrow();
        e.tradeId = "trade-test-1"; e.a = a; e.b = b; e.moneyA = moneyA; e.moneyB = moneyB;
        return e;
    }

    @Test
    void debitBInsufficientRefundsOnlyDebitedA() {
        UUID a = UUID.randomUUID(), b = UUID.randomUUID();
        FakeWallet w = new FakeWallet(a, 100, b, 0);
        EconomyStore.Escrow e = esc(a, b, 100, 500);
        assertTrue(TradeEscrowLogic.debit(e, true, w), "A đủ tiền → trừ A");
        assertFalse(TradeEscrowLogic.debit(e, false, w), "B không đủ tiền → không trừ");
        TradeEscrowLogic.rollback(e, w);
        assertEquals(100.0, w.balance(a), "A phải được hoàn đúng 100");
        assertEquals(0.0, w.balance(b), "B chưa từng bị trừ, không được cộng");
        assertEquals(100.0, w.total(), "Tổng cung tiền Δ = 0");
    }

    @Test
    void rollbackIsIdempotentAndNeverRefundsUnDebitedSide() {
        UUID a = UUID.randomUUID(), b = UUID.randomUUID();
        FakeWallet w = new FakeWallet(a, 50, b, 0);
        EconomyStore.Escrow e = esc(a, b, 50, 999);
        assertTrue(TradeEscrowLogic.debit(e, true, w));
        TradeEscrowLogic.rollback(e, w);
        TradeEscrowLogic.rollback(e, w);
        TradeEscrowLogic.rollback(e, w);
        assertEquals(50.0, w.balance(a));
        assertEquals(0.0, w.balance(b), "B chưa bị trừ không bao giờ được cộng");
        assertEquals(50.0, w.total());
        assertEquals("REFUNDED", e.state);
        assertFalse(TradeEscrowLogic.debit(e, true, w), "Sau hoàn tác không debit lại được");
    }

    @Test
    void releaseOnlyOnceAndNotFromOpenState() {
        UUID a = UUID.randomUUID(), b = UUID.randomUUID();
        FakeWallet w = new FakeWallet(a, 100, b, 40);
        EconomyStore.Escrow e = esc(a, b, 100, 40);
        assertFalse(TradeEscrowLogic.release(e, w), "OPEN không thể release");
        assertTrue(TradeEscrowLogic.debit(e, true, w));
        assertFalse(TradeEscrowLogic.release(e, w), "DEBITED_A chưa đủ 2 bên không thể release");
        assertTrue(TradeEscrowLogic.debit(e, false, w));
        assertEquals("LOCKED", e.state);
        assertTrue(TradeEscrowLogic.release(e, w));
        assertEquals("COMMITTED", e.state);
        assertEquals(40.0, w.balance(a), "A nhận tiền B");
        assertEquals(100.0, w.balance(b), "B nhận tiền A");
        assertEquals(140.0, w.total(), "Tổng cung tiền giữ nguyên Δ = 0");
        assertFalse(TradeEscrowLogic.release(e, w), "Release lần 2 phải bị từ chối");
        assertFalse(TradeEscrowLogic.rollback(e, w), "COMMITTED không được rollback");
        assertEquals(140.0, w.total());
    }

    @Test
    void recoverAlwaysRollsBackUncommittedEscrow() {
        UUID a = UUID.randomUUID(), b = UUID.randomUUID();
        FakeWallet w = new FakeWallet(a, 100, b, 100);
        EconomyStore.Escrow e = esc(a, b, 70, 30);
        assertTrue(TradeEscrowLogic.debit(e, true, w));
        e.state = "DEBITED_A"; // giả lập crash trước khi trừ B
        assertTrue(TradeEscrowLogic.recover(e, w));
        assertEquals(100.0, w.balance(a));
        assertEquals(100.0, w.balance(b));
        assertEquals(200.0, w.total(), "Recovery Δ = 0");
    }

    @Test
    void zeroMoneySideStillAllowsOtherSideToDebitAndRelease() {
        // Hồi quy: A góp 0 tiền, B góp 60 tiền → giao dịch phải thành công (không bị chặn vì debitedA=false)
        UUID a = UUID.randomUUID(), b = UUID.randomUUID();
        FakeWallet w = new FakeWallet(a, 0, b, 100);
        EconomyStore.Escrow e = esc(a, b, 0, 60);
        assertTrue(TradeEscrowLogic.debit(e, true, w), "A góp 0 tiền vẫn phải đánh dấu debitedA");
        assertTrue(TradeEscrowLogic.debit(e, false, w), "B phải được trừ 60");
        assertEquals("LOCKED", e.state);
        assertTrue(TradeEscrowLogic.release(e, w));
        assertEquals(60.0, w.balance(a), "A nhận 60 từ B");
        assertEquals(40.0, w.balance(b));
        assertEquals(100.0, w.total());
    }

    @Test
    void concurrentRollbackReleaseRacePreservesTotalSupply() throws Exception {
        // IDEA-0720: 200 lần chạy song song rollback + release trên cùng escrow → chỉ 1 kết quả, Δ = 0
        for (int iter = 0; iter < 200; iter++) {
            UUID a = UUID.randomUUID(), b = UUID.randomUUID();
            FakeWallet w = new FakeWallet(a, 100, b, 100);
            EconomyStore.Escrow e = esc(a, b, 60, 60);
            assertTrue(TradeEscrowLogic.debit(e, true, w));
            assertTrue(TradeEscrowLogic.debit(e, false, w));
            CountDownLatch go = new CountDownLatch(1);
            ExecutorService pool = Executors.newFixedThreadPool(4);
            var f1 = pool.submit(() -> { try { go.await(); } catch (InterruptedException ignored) {} TradeEscrowLogic.rollback(e, w); });
            var f2 = pool.submit(() -> { try { go.await(); } catch (InterruptedException ignored) {} TradeEscrowLogic.release(e, w); });
            var f3 = pool.submit(() -> { try { go.await(); } catch (InterruptedException ignored) {} TradeEscrowLogic.rollback(e, w); });
            var f4 = pool.submit(() -> { try { go.await(); } catch (InterruptedException ignored) {} TradeEscrowLogic.release(e, w); });
            go.countDown();
            f1.get(5, TimeUnit.SECONDS); f2.get(5, TimeUnit.SECONDS); f3.get(5, TimeUnit.SECONDS); f4.get(5, TimeUnit.SECONDS);
            pool.shutdown();
            assertEquals(200.0, w.total(), "Δ tổng cung tiền phải = 0 ở vòng " + iter);
        }
    }

}
