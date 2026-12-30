package vn.aphongvn.phong.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Hồi quy ISSUE-003 / IDEA-0682:
 * - ledger append-only (UPDATE/DELETE bị SQLite trigger chặn)
 * - refundOnce idempotent, kể cả khi nhiều luồng gọi đồng thời 5 lần.
 */
class LedgerAppendOnlyTest {

    @Test
    void updateAndDeleteLedgerAreRejectedByTrigger(@TempDir Path dir) throws Exception {
        Database db = new Database(dir.toFile(), Logger.getLogger("LedgerAppendOnlyTest"));
        UUID u = UUID.randomUUID();
        db.loadAsync(u, "Ledger").get(5, TimeUnit.SECONDS);
        db.insertLedger("tx-1", u, -10, "quest", System.currentTimeMillis());
        db.runSync(() -> {}); // đảm bảo writer đã xử lý insert
        final boolean[] updateBlocked = new boolean[1];
        final boolean[] deleteBlocked = new boolean[1];
        db.runSync(() -> {
            try (var ps = db.rawConnection().prepareStatement("UPDATE ledger SET delta=999 WHERE tx_id='tx-1'")) {
                ps.executeUpdate();
            } catch (Exception e) { updateBlocked[0] = true; }
            try (var ps = db.rawConnection().prepareStatement("DELETE FROM ledger WHERE tx_id='tx-1'")) {
                ps.executeUpdate();
            } catch (Exception e) { deleteBlocked[0] = true; }
        });
        assertTrue(updateBlocked[0], "UPDATE ledger phải bị trigger chặn");
        assertTrue(deleteBlocked[0], "DELETE ledger phải bị trigger chặn");
        String[] row = db.ledgerEntrySync("tx-1");
        assertNotNull(row, "Bản ghi vẫn còn nguyên");
        assertEquals("-10.0", row[2], "Delta không bị đổi");
        db.shutdown();
    }

    @Test
    void refundOnceCalledFiveTimesOnlyAppliesOnce(@TempDir Path dir) throws Exception {
        Database db = new Database(dir.toFile(), Logger.getLogger("RefundOnceTest"));
        UUID u = UUID.randomUUID();
        db.loadAsync(u, "Refund").get(5, TimeUnit.SECONDS);
        String reason = "rollback_tx-orig-9";
        int success = 0;
        for (int i = 0; i < 5; i++) {
            boolean ins = db.refundOnce("rb-" + i, u, 50, reason, System.currentTimeMillis() + i);
            if (ins) success++;
        }
        assertEquals(1, success, "Chỉ bản ghi refundOnce đầu tiên được ghi");
        db.shutdown();
    }

    @Test
    void refundOnceConcurrentThreadsOnlyOneWins(@TempDir Path dir) throws Exception {
        Database db = new Database(dir.toFile(), Logger.getLogger("RefundOnceConcurrent"));
        UUID u = UUID.randomUUID();
        db.loadAsync(u, "RefundC").get(5, TimeUnit.SECONDS);
        String reason = "rollback_tx-race";
        int threads = 8;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch go = new CountDownLatch(1);
        AtomicInteger wins = new AtomicInteger();
        for (int i = 0; i < threads; i++) {
            final int idx = i;
            pool.submit(() -> {
                try { go.await(); } catch (InterruptedException ignored) {}
                if (db.refundOnce("rb-race-" + idx, u, 25, reason, System.currentTimeMillis())) wins.incrementAndGet();
            });
        }
        go.countDown();
        pool.shutdown();
        assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS));
        assertEquals(1, wins.get(), "Chỉ đúng 1 luồng ghi được bút toán refundOnce");
        db.shutdown();
    }
}
