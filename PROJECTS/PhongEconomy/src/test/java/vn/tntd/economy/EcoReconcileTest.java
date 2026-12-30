package vn.tntd.economy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.aphongvn.phong.core.Database;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

/** Chặng 7.2 — EcoMetricsJob: metrics ngày (M1/faucet/sink/Gini/top10) + reconcile balances ↔ ledger. */
class EcoReconcileTest {

    private static Database open(Path dir) throws Exception {
        Database db = new Database(dir.toFile(), Logger.getLogger("EcoReconcileTest"));
        assertTrue(db.isConnectionOk());
        db.loadAsync(UUID.randomUUID(), "T").get(5, TimeUnit.SECONDS);
        return db;
    }

    private static void ledger(Database db, String tx, UUID u, double delta, String reason, long time) {
        db.insertLedger(tx, u, delta, reason, time);
    }

    @Test
    void dailyMetricsComputeFaucetSinkGiniTop10(@TempDir Path dir) throws Exception {
        Database db = open(dir);
        UUID a = UUID.randomUUID(), b = UUID.randomUUID(), c = UUID.randomUUID();
        long dayStart = 1000L, dayEnd = 2000L;
        ledger(db, "t1", a, 1000, "quest", 1100L);
        ledger(db, "t2", b, 3000, "boss", 1200L);
        ledger(db, "t3", c, 6000, "quest", 1300L);
        ledger(db, "t4", a, -500, "craft", 1400L);
        db.runSync(() -> {});
        // Đợi writer ghi hết
        Thread.sleep(200);
        EcoMetricsJob.DayMetrics m = EcoMetricsJob.compute(EcoMetricsJob.allLedgerRows(db), dayStart, dayEnd);
        assertEquals(10000L, m.faucet, "faucet = 1000+3000+6000");
        assertEquals(500L, m.sink, "sink = 500");
        assertEquals(9500L, m.m1, "M1 = 500+3000+6000");
        assertTrue(m.gini > 0.3 && m.gini <= 1.0, "gini=" + m.gini);
        assertTrue(m.top10Share > 0.5 && m.top10Share <= 1.0, "top10=" + m.top10Share);

        EcoMetricsJob.runDaily(db, "2026-12-25", dayStart, dayEnd);
        String[] stored = EcoMetricsJob.storedMetrics(db, "2026-12-25");
        assertNotNull(stored, "đã ghi eco_daily_metrics");
        assertEquals("9500", stored[1]);
        assertEquals("10000", stored[2]);
        assertEquals("500", stored[3]);
        assertTrue(Double.parseDouble(stored[4]) > 0.3);
        db.shutdown();
    }

    @Test
    void reconcileDetectsMismatchAndPassesWhenAligned(@TempDir Path dir) throws Exception {
        Database db = open(dir);
        UUID a = UUID.randomUUID(), b = UUID.randomUUID();
        ledger(db, "r1", a, 500, "quest", 100L);
        ledger(db, "r2", b, 200, "quest", 200L);
        db.upsertBalance(a, "LT", 500L, 100L);
        db.upsertBalance(b, "LT", 200L, 200L);
        Thread.sleep(250);
        List<String> ok = EcoMetricsJob.reconcile(db);
        assertTrue(ok.get(0).startsWith("OK"), "khớp: " + ok);

        db.upsertBalance(b, "LT", 999L, 300L);
        Thread.sleep(250);
        List<String> bad = EcoMetricsJob.reconcile(db);
        boolean found = false;
        for (String line : bad) if (line.contains("LỆCH") && line.contains(b.toString())) found = true;
        assertTrue(found, "phải phát hiện lệch: " + bad);
        db.shutdown();
    }

    @Test
    void top10SharePure() {
        assertEquals(0.0, EcoMetricsJob.top10Share(new long[0]));
        assertEquals(0.0, EcoMetricsJob.top10Share(new long[]{0, 0, 0}));
        double s = EcoMetricsJob.top10Share(new long[]{1, 1, 1, 1, 1, 1, 1, 1, 1, 91});
        assertEquals(0.91, s, 1e-6, "10% giàu nhất (1/10 ví) chiếm 91%");
    }
}
