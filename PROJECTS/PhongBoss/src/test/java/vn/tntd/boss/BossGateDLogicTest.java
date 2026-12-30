package vn.tntd.boss;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.aphongvn.phong.core.Database;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Gate D — hồi quy logic Telegraph + First-Kill SQLite v10 + Top DPS (không cần MythicMobs/BetterModel runtime).
 */
class BossGateDLogicTest {

    @Test
    void telegraphDamageNeverExceedsCapAndNeverNegative() {
        assertEquals(12.0, BossMath.telegraphDamage(100, 0.12, 0.35), 1e-9);
        assertEquals(35.0, BossMath.telegraphDamage(100, 0.90, 0.35), 1e-9, "kẹp trần 35%");
        assertEquals(1.0, BossMath.telegraphDamage(10, -1, 0.35), 1e-9, "percent âm → tối thiểu 1");
        assertTrue(Double.isFinite(BossMath.telegraphDamage(Double.NaN, Double.NaN, Double.NaN)));
        assertEquals(12.0, BossMath.telegraphRadius(3, 8.0), 1e-9, "pha 3 ×1.5");
        assertEquals(12.0, BossMath.telegraphRadius(3, 40.0), 1e-9, "kẹp trần 12m");
    }

    @Test
    void topDamageSortsDescendingAndFiltersInvalid() {
        UUID a = UUID.randomUUID(), b = UUID.randomUUID(), c = UUID.randomUUID();
        java.util.Map<UUID, Double> dmg = new java.util.LinkedHashMap<>();
        dmg.put(a, 120.0);
        dmg.put(b, 900.0);
        dmg.put(c, Double.NaN);
        List<String[]> top = BossMath.topDamage(dmg, 3, u -> "p-" + u.toString().substring(0, 4));
        assertEquals(3, top.size());
        assertEquals("900.0", top.get(0)[2], "sắp xếp giảm dần");
        assertEquals("120.0", top.get(1)[2]);
        assertEquals("0.0", top.get(2)[2], "NaN coi như 0");
    }

    @Test
    void firstKillAndTopDpsPersistInSqlV10(@TempDir Path dir) throws Exception {
        Database db = new Database(dir.toFile(), Logger.getLogger("BossGateDSql"));
        try {
            assertEquals(10, Database.SCHEMA_VERSION, "schema v10 thêm boss_first_kill + boss_top_dps");
            UUID u1 = UUID.randomUUID();
            UUID u2 = UUID.randomUUID();
            // First-Kill chỉ ghi 1 lần
            assertTrue(db.recordFirstKill("HonTheMaVuong", u1, "A_PhongVN", 1_700_000_000_000L, "sp-1"));
            assertFalse(db.recordFirstKill("HonTheMaVuong", u2, "NguoiKhac", 1_700_000_100_000L, "sp-2"),
                    "First-Kill bất biến một lần duy nhất");
            Map<String, String[]> fk = db.firstKills();
            assertEquals(1, fk.size());
            assertEquals(u1.toString(), fk.get("HonTheMaVuong")[1]);
            assertEquals("A_PhongVN", fk.get("HonTheMaVuong")[2]);

            // Top DPS ghi đè theo boss
            db.saveBossTopDps("HonTheMaVuong", "sp-1", List.of(
                    new String[]{u2.toString(), "Top1", "800"},
                    new String[]{u1.toString(), "Top2", "400"}), 1_700_000_500_000L);
            db.runSync(() -> { });
            Map<String, List<String[]>> top = db.bossTopDps();
            assertEquals(2, top.get("HonTheMaVuong").size());
            assertEquals("Top1", top.get("HonTheMaVuong").get(0)[1]);
            assertEquals("800.0", top.get("HonTheMaVuong").get(0)[2]);
            // Ghi lần 2 thay thế hoàn toàn (không cộng dồn)
            db.saveBossTopDps("HonTheMaVuong", "sp-2", java.util.Collections.singletonList(new String[]{u1.toString(), "Only", "999"}), 1_700_000_600_000L);
            db.runSync(() -> { });
            Map<String, List<String[]>> top2 = db.bossTopDps();
            assertEquals(1, top2.get("HonTheMaVuong").size(), "top DPS thay thế, không cộng dồn");
            assertEquals("Only", top2.get("HonTheMaVuong").get(0)[1]);
        } finally {
            db.shutdown();
        }
    }

    @Test
    void bossGuiHasAtLeastFiveSlotsAnd54Layout() {
        assertEquals(54, BossGui.SIZE);
        assertTrue(BossGui.BOSS_SLOTS.length >= 5, "5+ boss theo Gate D");
        java.util.Set<Integer> set = new java.util.HashSet<>();
        for (int s : BossGui.BOSS_SLOTS) {
            assertTrue(s >= 9 && s < 45, "ô nội dung 9..44: " + s);
            assertTrue(set.add(s), "không trùng ô: " + s);
        }
        assertEquals(53, BossGui.CLOSE_SLOT);
        assertEquals(48, BossGui.BACK_SLOT);
    }
}
