package vn.tntd.economy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.aphongvn.phong.core.Database;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

/** Chặng 7.2 — hộp thư SQL `mailbox`: thêm, chờ, claim nguyên tử 1 lần, nhận tất cả giới hạn ô trống, nạp lại bền. */
class MailServiceSqlTest {

    private static Database open(Path dir) throws Exception {
        Database db = new Database(dir.toFile(), Logger.getLogger("MailSqlTest"));
        assertTrue(db.isConnectionOk());
        db.loadAsync(UUID.randomUUID(), "T").get(5, TimeUnit.SECONDS);
        return db;
    }

    @Test
    void mailInsertPendingClaimAtomicAndReload(@TempDir Path dir) throws Exception {
        Database db = open(dir);
        UUID alice = UUID.randomUUID();
        db.insertMail("m1", alice, "Tiêu đề", "", 500, 10, "Thưởng", 1000L, 9_999_999L);
        db.insertMail("m2", alice, "Vật phẩm", "v2:AAAA", 0, 0, "Quà", 1001L, 9_999_999L);
        List<String[]> pending = db.pendingMail(alice);
        assertEquals(2, pending.size());
        assertEquals(2, db.countPendingMail(alice));
        assertEquals("m1", pending.get(0)[0]);
        assertEquals("500", pending.get(0)[3]);
        assertEquals("10", pending.get(0)[4]);

        // Claim nguyên tử đúng 1 lần
        assertTrue(db.claimMailAtomic("m1"));
        assertFalse(db.claimMailAtomic("m1"), "lần 2 phải false");
        assertEquals(1, db.countPendingMail(alice));
        assertNotNull(db.pendingMailById(alice, "m2"));
        assertNull(db.pendingMailById(alice, "m1"), "m1 đã nhận rồi");

        // Hoàn claim (khi trao quà thất bại) đưa thư về lại hàng chờ
        assertTrue(db.unclaimMail("m1"));
        assertEquals(2, db.countPendingMail(alice));

        // Nạp lại từ đĩa: dữ liệu SQL bền qua đóng/mở DB
        db.shutdown();
        Database db2 = open(dir);
        assertEquals(2, db2.countPendingMail(alice));
        assertTrue(db2.claimMailAtomic("m2"));
        assertEquals(1, db2.countPendingMail(alice));
        db2.shutdown();
    }

    @Test
    void concurrentClaimOnlyOneWinner(@TempDir Path dir) throws Exception {
        Database db = open(dir);
        UUID bob = UUID.randomUUID();
        db.insertMail("race-1", bob, "Đua", "", 100, 0, "test", 1L, 9_999_999L);
        int threads = 12;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch go = new CountDownLatch(1);
        AtomicInteger winners = new AtomicInteger();
        var futs = new java.util.ArrayList<java.util.concurrent.Future<?>>();
        for (int i = 0; i < threads; i++) {
            futs.add(pool.submit(() -> {
                try { go.await(); } catch (InterruptedException ignored) {}
                if (db.claimMailAtomic("race-1")) winners.incrementAndGet();
            }));
        }
        go.countDown();
        for (var f : futs) f.get(10, TimeUnit.SECONDS);
        pool.shutdown();
        assertEquals(1, winners.get(), "12 luồng đua nhận 1 thư → chỉ 1 thắng");
        assertEquals(0, db.countPendingMail(bob));
        db.shutdown();
    }

    @Test
    void meritSqlBalancesIsolation(@TempDir Path dir) throws Exception {
        Database db = open(dir);
        UUID u = UUID.randomUUID();
        MeritStore ms = new MeritStore(db);
        assertEquals(0L, ms.get(u));
        assertEquals(100L, ms.add(u, 100));
        assertEquals(CurrencyRules.MAX_MERIT, ms.add(u, Long.MAX_VALUE));
        ms.clearCache();
        assertEquals(CurrencyRules.MAX_MERIT, db.getBalanceSql(u, "CD"), "số dư CĐ lưu trong bảng balances");
        // Công Đức không đổi số dư LT (bảng LT tách biệt)
        assertEquals(0L, db.getBalanceSql(u, "LT"));
        ms.spend(u, 1_000_000_000L);
        assertTrue(ms.get(u) < CurrencyRules.MAX_MERIT);
        // Không chuyển nhượng được: CurrencyRules chặn mọi kênh
        assertFalse(CurrencyRules.canTransfer(CurrencyRules.Currency.CONG_DUC));
        assertFalse(CurrencyRules.canTrade(CurrencyRules.Currency.CONG_DUC));
        assertFalse(CurrencyRules.canPay(CurrencyRules.Currency.CONG_DUC));
        assertFalse(CurrencyRules.canListMarket(CurrencyRules.Currency.CONG_DUC));
        assertTrue(CurrencyRules.canPay(CurrencyRules.Currency.LINH_THACH));
        assertTrue(CurrencyRules.isMeritText("công đức"));
        assertTrue(CurrencyRules.isMeritText("CĐ"));
        assertTrue(CurrencyRules.isMeritText("cd"));
        assertFalse(CurrencyRules.isMeritText("1000"));
        db.shutdown();
    }
}
