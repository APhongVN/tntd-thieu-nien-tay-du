package vn.tntd.economy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.aphongvn.phong.core.Database;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Chặng 7 — reconcile sync + kẹp số dư âm lịch sử: sau syncBalancesFromLedger, reconcile phải OK 0 lệch
 * (trừ các ví chỉ tồn tại trong balances); test bổ sung cho EcoReconcileTest.
 */
class EcoReconcileSyncTest {

    private static Database open(Path dir) throws Exception {
        Database db = new Database(dir.toFile(), Logger.getLogger("EcoReconcileSyncTest"));
        assertTrue(db.isConnectionOk());
        db.loadAsync(UUID.randomUUID(), "T").get(5, TimeUnit.SECONDS);
        return db;
    }

    @Test
    void syncBalancesFromLedgerClampsNegativeAndMakesReconcileOk(@TempDir Path dir) throws Exception {
        Database db = open(dir);
        UUID a = UUID.randomUUID(), b = UUID.randomUUID(), c = UUID.randomUUID();
        db.insertLedger("s1", a, 500, "quest", 10L);
        db.insertLedger("s2", b, -82, "legacy_negative", 20L);
        db.insertLedger("s3", c, -1000, "legacy_negative", 30L);
        Thread.sleep(200);

        // Trước sync: lệch
        List<String> before = EcoMetricsJob.reconcile(db);
        assertTrue(before.get(before.size() - 1).contains("LỆCH") || before.get(before.size() - 1).contains("TỔNG LỆCH") || before.get(0).startsWith("OK"),
                "trạng thái trước sync: " + before);

        int synced = EcoMetricsJob.syncBalancesFromLedger(db);
        assertEquals(3, synced);
        Thread.sleep(200);
        assertEquals(500L, db.getBalanceSql(a, "LT"));
        assertEquals(0L, db.getBalanceSql(b, "LT"), "net âm kẹp về 0 (không có số dư âm)");
        assertEquals(0L, db.getBalanceSql(c, "LT"));

        List<String> after = EcoMetricsJob.reconcile(db);
        assertTrue(after.get(0).startsWith("OK"), "sau sync phải OK 0 lệch: " + after);
        db.shutdown();
    }
}
