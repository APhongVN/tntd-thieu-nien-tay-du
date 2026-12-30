package vn.tntd.skills;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SkillMathTest {

    @Test
    void formulaMatchesSpec() {
        // slot 1: p=4%, floor=3
        assertEquals(4.0, SkillMath.rawDamage(1, 100, 0.0), 1e-9);
        assertEquals(3.0, SkillMath.rawDamage(1, 50, 0.0), 1e-9); // 50*4%=2 < floor 3
        // slot 4: p=15%, floor=12
        assertEquals(15.0, SkillMath.rawDamage(4, 100, 0.0), 1e-9);
        assertEquals(12.0, SkillMath.rawDamage(4, 50, 0.0), 1e-9);
        // với bonus: max(floor, hp*p) * (1 + bonus)
        assertEquals(17.25, SkillMath.rawDamage(4, 100, 0.15), 1e-9);
        assertEquals(13.8, SkillMath.rawDamage(4, 50, 0.15), 1e-9);
    }

    @Test
    void bonusCappedAt40Percent() {
        assertEquals(0.40, SkillMath.totalBonus(0.10, 0.50), 1e-9);
        assertEquals(0.30, SkillMath.totalBonus(0.10, 0.20), 1e-9);
        assertEquals(0.16, SkillMath.rankBonus(9), 1e-9); // 8 bậc trên 1 * 2%
    }

    @Test
    void bossHitCappedAt1_5PercentMaxHp() {
        // boss 10000 HP: raw 15% = 1500 -> phải kẹp còn 150
        double raw = SkillMath.rawDamage(4, 10000, 0.0);
        assertEquals(1500.0, raw, 1e-9);
        assertEquals(150.0, SkillMath.applyBossCap(raw, 10000), 1e-9);
        // đòn nhỏ dưới trần giữ nguyên
        assertEquals(12.0, SkillMath.applyBossCap(12.0, 10000), 1e-9);
    }

    @Test
    void pvpMultiplierAndRankGap() {
        assertEquals(6.0, SkillMath.applyPvp(15.0, 5, 4), 1e-9);
        assertEquals(6.0, SkillMath.applyPvp(15.0, 5, 3), 1e-9); // chênh đúng 2
        assertEquals(0.0, SkillMath.applyPvp(15.0, 5, 2), 1e-9); // chênh 3 -> chặn
    }

    @Test
    void unlockRanksAndCooldowns() {
        assertTrue(SkillMath.isUnlocked(1, 1));
        assertFalse(SkillMath.isUnlocked(2, 1));
        assertTrue(SkillMath.isUnlocked(2, 2));
        assertFalse(SkillMath.isUnlocked(3, 3));
        assertTrue(SkillMath.isUnlocked(3, 4));
        assertFalse(SkillMath.isUnlocked(4, 5));
        assertTrue(SkillMath.isUnlocked(4, 6));
        assertEquals(5, SkillMath.cooldownSeconds(1));
        assertEquals(10, SkillMath.cooldownSeconds(2));
        assertEquals(18, SkillMath.cooldownSeconds(3));
        assertEquals(60, SkillMath.cooldownSeconds(4));
    }

    @Test
    void catalogHas10Heroes40UniqueSkillsAndWeaponsInOrder() {
        assertEquals(30, SkillCatalog.HERO_ORDER.length);
        assertEquals(30, SkillCatalog.WEAPON_ORDER.length);
        assertEquals("Gậy Như Ý", SkillCatalog.WEAPON_ORDER[0]);
        assertEquals("Tích Trượng", SkillCatalog.WEAPON_ORDER[9]);
        assertEquals("Tích Trượng Minh Châu", SkillCatalog.WEAPON_ORDER[28]);
        assertEquals(120, SkillCatalog.totalSkills());
        java.util.Set<String> ids = new java.util.HashSet<>();
        for (String hero : SkillCatalog.HERO_ORDER) {
            SkillCatalog.Skill[] arr = SkillCatalog.skillsOf(hero);
            assertEquals(4, arr.length, hero);
            for (SkillCatalog.Skill s : arr) {
                assertTrue(s.id.startsWith("TNTD_"));
                assertTrue(ids.add(s.id), "duplicate " + s.id);
            }
        }
        assertEquals(120, ids.size());
    }

    @Test
    void finalDamageCombinesBossAndPvp() {
        // vs boss 1000 hp slot 4, bonus 0.4 -> raw 15%*1.4=21% => cap 1.5% = 15
        assertEquals(15.0, SkillMath.finalDamage(4, 1000, 0.0, 0.40, true, false, 3, 3), 1e-9);
        // vs player 100 hp slot 4 bonus 0 -> 15 * 0.4 = 6
        assertEquals(6.0, SkillMath.finalDamage(4, 100, 0.0, 0.0, false, true, 3, 3), 1e-9);
        // vs player chênh bậc 5 -> 0
        assertEquals(0.0, SkillMath.finalDamage(4, 100, 0.0, 0.0, false, true, 7, 1), 1e-9);
    }
}
