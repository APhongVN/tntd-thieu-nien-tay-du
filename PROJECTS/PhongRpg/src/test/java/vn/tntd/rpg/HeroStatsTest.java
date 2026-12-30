package vn.tntd.rpg;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** Đồng bộ chỉ số 10 tướng HeroCatalog.Stats với SSOT content/heroes/tntd_heroes.yml + thanh 5 ô. */
class HeroStatsTest {

    private static String ssot() throws Exception {
        Path base = Path.of("").toAbsolutePath();
        for (int i = 0; i < 6 && base != null; i++) {
            Path p = base.resolve("content/heroes/tntd_heroes.yml");
            if (Files.isRegularFile(p)) return Files.readString(p, StandardCharsets.UTF_8);
            base = base.getParent();
        }
        fail("không tìm thấy content/heroes/tntd_heroes.yml");
        return "";
    }

    @Test
    void tenHeroesStatsMatchSsot() throws Exception {
        String yml = ssot();
        int checked = 0;
        for (String hero : HeroCatalog.HEROES) {
            HeroCatalog.Stats s = HeroCatalog.statsOf(hero);
            assertNotNull(s);
            assertTrue(s.atk >= 1 && s.atk <= 5);
            assertTrue(s.def >= 1 && s.def <= 5);
            assertTrue(s.cc >= 1 && s.cc <= 5);
            assertTrue(s.mob >= 1 && s.mob <= 5);
            assertTrue(s.diff >= 1 && s.diff <= 5);
            String needle = "name: \"" + hero + "\"";
            int idx = yml.indexOf(needle);
            assertTrue(idx >= 0, "SSOT có tướng " + hero);
            int statsIdx = yml.indexOf("stats: {", idx);
            assertTrue(statsIdx > idx, "SSOT có stats cho " + hero);
            String line = yml.substring(statsIdx, yml.indexOf('}', statsIdx) + 1);
            line = line.substring(line.indexOf('{'));
            String expected = "{atk: " + s.atk + ", def: " + s.def + ", cc: " + s.cc
                    + ", mob: " + s.mob + ", diff: " + s.diff + "}";
            assertEquals(expected, line.trim(), "lệch SSOT cho " + hero);
            checked++;
        }
        assertEquals(30, checked);
    }

    @Test
    void statBarsAndRolesAreNonBlank() {
        assertEquals("§a■■■■■", HeroCatalog.statBar(5));
        assertEquals("§a■§8□□□□", HeroCatalog.statBar(1));
        assertEquals("§8□□□□□", HeroCatalog.statBar(0));
        assertEquals("§a■■■■■", HeroCatalog.statBar(99), "kẹp trần 5");
        assertTrue(HeroCatalog.skillLabel("TNTD_TonNgoKhong_KimCoBong").equals("Kim Cô Bổng"));
        int labeled = 0;
        for (String h : HeroCatalog.HEROES) {
            for (String id : HeroCatalog.skillsOf(h)) {
                if (!HeroCatalog.skillLabel(id).isEmpty()) labeled++;
            }
        }
        assertEquals(120, labeled, "có đủ nhãn tiếng Việt cho 120 chiêu");
        assertEquals(5, HeroCatalog.statLines("Tôn Ngộ Không").size());
        for (String h : HeroCatalog.HEROES) {
            assertFalse(HeroCatalog.roleOf(h).equals("Chưa rõ"), "có vai trò cho " + h);
            assertTrue(HeroCatalog.skillsOf(h) != null && HeroCatalog.skillsOf(h).length == 4);
        }
    }

    @Test
    void guiLayoutIs54WithSafeConfirmSeparation() {
        assertEquals(54, RpgGui.SIZE);
        assertEquals(21, RpgGui.HERO_SLOTS.length);
        java.util.Set<Integer> set = new java.util.HashSet<>();
        for (int s : RpgGui.HERO_SLOTS) {
            assertTrue(s >= 10 && s < 35, "ô tướng trong vùng nội dung trang 21 ô: " + s);
            assertTrue(set.add(s), "ô tướng không trùng: " + s);
            // không đè lên viền kính đen (hàng 0, cột 0/8, hàng 5) hay thanh điều hướng đáy
            assertFalse(java.util.Set.of(0,8,9,17,18,26,27,35,36,44).contains(s), "ô tướng không đè viền kính: " + s);
            assertFalse(s >= 45, "ô tướng không đè hàng điều hướng đáy: " + s);
        }
        assertFalse(set.contains(RpgGui.SHOP_SLOT), "nút shop không đè ô tướng");
        assertFalse(set.contains(RpgGui.TIP_SLOT), "nút mẹo không đè ô tướng");
        assertFalse(set.contains(RpgGui.FILTER_SLOT), "nút lọc không đè ô tướng");
        assertTrue(Math.abs(RpgGui.CONFIRM_SLOT - RpgGui.CANCEL_SLOT) >= 2, "Hủy cách Xác nhận >= 2 ô");
        assertTrue(RpgGui.CLOSE_SLOT == 53);
    }
}
