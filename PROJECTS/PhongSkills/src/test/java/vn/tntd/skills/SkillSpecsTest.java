package vn.tntd.skills;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Gate C — kiểm tra 40/40 chiêu có đặc tả 5-tầng, Mana, combo 3 nhịp, telegraph Ult 0.6–0.9s,
 * và đồng bộ số liệu với SSOT PROJECTS/content/heroes/tntd_heroes.yml.
 */
class SkillSpecsTest {

    private static String ssotYaml() throws Exception {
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
    void all40SkillsHaveFullSpecAndVfxShape() {
        assertEquals(120, SkillSpecs.totalSpecs(), "phải có đủ 30 tướng × 4 chiêu");
        Set<String> ids = new HashSet<>();
        Set<String> shapes = new HashSet<>();
        for (String hero : SkillCatalog.HERO_ORDER) {
            SkillSpecs.Spec[] arr = SkillSpecs.ofHero(hero);
            assertNotNull(arr, hero);
            assertEquals(4, arr.length, hero);
            for (int i = 0; i < 4; i++) {
                SkillSpecs.Spec s = arr[i];
                SkillCatalog.Skill cat = SkillCatalog.skillAt(hero, i + 1);
                assertNotNull(cat);
                assertEquals(cat.id, s.id, "ID khớp SkillCatalog cho " + hero + " slot " + (i + 1));
                assertEquals(cat.label, s.label, "nhãn khớp SkillCatalog cho " + s.id);
                assertEquals(i + 1, s.slot);
                assertEquals(hero, s.hero);
                assertTrue(ids.add(s.id), "trùng ID " + s.id);
                assertNotNull(s.shape);
                assertFalse(s.shape.isBlank(), "mọi chiêu phải có hình Lớp 2: " + s.id);
                shapes.add(s.shape);
                assertNotNull(s.castSound);
                assertNotNull(s.impactSound);
                assertNotNull(s.description);
                assertTrue(s.description.length() >= 8, "mô tả tiếng Việt rõ cho " + s.id);
                assertTrue(s.cooldownSec >= 4 && s.cooldownSec <= 48, "CD hợp lý cho " + s.id);
                assertTrue(s.mana >= 8 && s.mana <= 80, "Mana hợp lý cho " + s.id );
                assertTrue(s.aftermathTicks >= 10 && s.aftermathTicks <= 80, "dư chấn 10–80 tick cho " + s.id);
                assertTrue(s.dmgMult >= 0 && s.dmgMult <= 3.0);
                assertEquals(1, s.unlockRank, "5.4: 4 chiêu tự mở ngay khi chọn tướng: " + s.id);
                if (s.ult) {
                    assertTrue(s.telegraphTicks >= SkillSpecs.ULT_TELEGRAPH_MIN_TICKS,
                            "Ult phải có telegraph ≥ 0.6s: " + s.id);
                    assertTrue(s.telegraphTicks <= SkillSpecs.ULT_TELEGRAPH_MAX_TICKS,
                            "Ult telegraph ≤ 0.9s: " + s.id);
                } else {
                    assertEquals(0, s.telegraphTicks, "chiêu thường không cần telegraph: " + s.id);
                }
            }
        }
        assertEquals(120, ids.size());
        assertTrue(shapes.size() >= 100, "mỗi chiêu có hình dạng riêng (không dùng 1 hình chung): " + shapes.size());
        // 4 combo khớp 4 slot
        assertEquals("RRR", SkillSpecs.comboOf(1));
        assertEquals("RLR", SkillSpecs.comboOf(2));
        assertEquals("RLL", SkillSpecs.comboOf(3));
        assertEquals("RRL", SkillSpecs.comboOf(4));
        assertEquals("Chuột Phải → Chuột Trái → Chuột Trái", SkillSpecs.comboWordsOf(3));
    }

    @Test
    void specsMatchSsotContentYml() throws Exception {
        String yml = ssotYaml();
        List<HeroBalanceMath.HeroDef> heroes = HeroBalanceMath.parse(yml);
        assertEquals(30, heroes.size());
        int checked = 0;
        for (HeroBalanceMath.HeroDef h : heroes) {
            SkillSpecs.Spec[] arr = SkillSpecs.ofHero(h.name);
            assertNotNull(arr, "tướng SSOT " + h.name);
            for (int i = 0; i < h.skills.size(); i++) {
                HeroBalanceMath.SkillDef sd = h.skills.get(i);
                SkillSpecs.Spec s = arr[i];
                assertEquals(sd.id, s.id, h.name + " #" + (i + 1));
                assertEquals(sd.cd, s.cooldownSec, "CD lệch SSOT: " + s.id);
                assertEquals(sd.mana, s.mana, "Mana lệch SSOT: " + s.id);
                assertEquals(sd.dmg, s.dmgMult, 1e-9, "dmg lệch SSOT: " + s.id);
                assertTrue(s.description != null && !s.description.isBlank());
                checked++;
            }
        }
        assertEquals(120, checked);
    }

    @Test
    void manaRulesAndFormatting() {
        assertEquals(80.0, SkillSpecs.maxManaFor(1), 1e-9);
        assertEquals(104.0, SkillSpecs.maxManaFor(4), 1e-9);
        assertEquals(4.0, SkillSpecs.manaRegenPerSec(1), 1e-9);
        assertEquals(5.5, SkillSpecs.manaRegenPerSec(4), 1e-9);
        assertEquals(100.0, SkillSpecs.regenMana(40, 100, 15, 4.0), 1e-9, "kẹp trần");
        assertEquals(40.0, SkillSpecs.regenMana(40, 100, 0, 4.0), 1e-9);
        assertEquals(40.0, SkillSpecs.regenMana(40, 100, Double.NaN, 4.0), 1e-9);
        assertEquals(80.0, SkillSpecs.regenMana(200, 80, 1, 4.0), 1e-9, "kẹp trần max");
        double[] ok = SkillSpecs.spendMana(30, 80, 10);
        assertEquals(1.0, ok[0]); assertEquals(20.0, ok[1], 1e-9);
        double[] shortMana = SkillSpecs.spendMana(9, 80, 10);
        assertEquals(0.0, shortMana[0]); assertEquals(9.0, shortMana[1], 1e-9, "không âm khi thiếu");
        assertEquals(14.0, SkillSpecs.manaOnMeleeHit(10, 80), 1e-9);
        assertEquals(80.0, SkillSpecs.manaOnMeleeHit(78, 80), 1e-9);
        assertTrue(SkillSpecs.manaShortMessage(30, 12.9).contains("cần 30, hiện 12"));
        assertTrue(SkillSpecs.cooldownMessage("Kim Cô Bổng", 2400).contains("2.4s"));
        String hud = SkillSpecs.hudIdleLine("Tôn Ngộ Không", "RR", 1200, 120, 120, 45, 80);
        String hudPlain = hud.replaceAll("§.", "");
        assertTrue(hudPlain.contains("Combo: Chuột Phải → Chuột Phải → ?"), hudPlain);
        assertTrue(hudPlain.contains("❤ 120/120"), hudPlain);
        assertTrue(hudPlain.contains("✦ 45/80"), hudPlain);
        assertTrue(hudPlain.contains("(1.2s)"), hudPlain);
        assertTrue(SkillSpecs.hudCastLine("Kim Cô Bổng", 1, 10).contains("KÍCH HOẠT"));
        assertFalse(SkillSpecs.hudCastLine("Kim Cô Bổng", 1, 10).contains("P-P-P"));
    }

    @Test
    void comboWindowDebounceAndPureAdvance() {
        assertEquals(1500L, SkillSpecs.COMBO_WINDOW_MS);
        assertEquals(180L, SkillSpecs.COMBO_DEBOUNCE_MS);
        // Đủ chuỗi 3 nhịp → slot; giữa chừng 0
        Object[] r1 = SkillSpecs.applyKey("", 0L, 1000L, 'R', false, 0L, false, 0L);
        assertEquals("R", r1[0]);
        // Debounce 180ms chặn cùng phím trong <180ms
        Object[] deb = SkillSpecs.applyKey("R", 1000L, 1100L, 'R', false, 1000L, false, 0L);
        assertEquals("R", deb[0], "bị debounce 180ms không nối thêm R");
        assertEquals(0, deb[1]);
        // Sau 180ms → nối
        Object[] r2 = SkillSpecs.applyKey("R", 1000L, 1200L, 'R', false, 1000L, false, 0L);
        assertEquals("RR", r2[0]);
        Object[] r3 = SkillSpecs.applyKey("RR", 1200L, 1400L, 'R', false, 1200L, false, 0L);
        assertEquals("RRR", r3[0]);
        assertEquals(1, r3[1]);
        // Quá 1.5s → reset
        Object[] late = SkillSpecs.applyKey("RR", 1000L, 3000L, 'L', false, 0L, false, 0L);
        assertEquals("L", late[0], "quá 1.5s phải bắt đầu chuỗi mới");
        assertEquals(0, late[1]);
    }
}
