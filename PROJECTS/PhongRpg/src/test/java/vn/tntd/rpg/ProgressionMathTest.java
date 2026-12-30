package vn.tntd.rpg;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProgressionMathTest {

    @Test
    void stepMapping() {
        assertEquals(1, ProgressionMath.stepOf(1, 1));
        assertEquals(9, ProgressionMath.stepOf(1, 9));
        assertEquals(10, ProgressionMath.stepOf(2, 1));
        assertEquals(135, ProgressionMath.stepOf(15, 9));
        assertEquals(1, ProgressionMath.rankOfStep(1));
        assertEquals(2, ProgressionMath.rankOfStep(10));
        assertEquals(15, ProgressionMath.rankOfStep(135));
        assertEquals(9, ProgressionMath.stageOfStep(135));
        // Bước vượt trần 135 được kẹp về 135
        assertEquals(9, ProgressionMath.stageOfStep(136));
    }

    @Test
    void xpFormulaMatchesFloor80TimesPower() {
        assertEquals(80L, ProgressionMath.xpRequiredForStep(1));
        assertEquals((long) Math.floor(80.0 * Math.pow(2, 1.5)), ProgressionMath.xpRequiredForStep(2));
        assertEquals((long) Math.floor(80.0 * Math.pow(81, 1.5)), ProgressionMath.xpRequiredForStep(81));
        assertTrue(ProgressionMath.xpRequiredForStep(109) > ProgressionMath.xpRequiredForStep(108) * 5L,
                "Khai Thiên 1 phải khó hơn nhiều so với Hư Vương 9");
    }

    @Test
    void totalXpScalesAcross15Ranks() {
        long total = ProgressionMath.totalXpToStep(136);
        assertTrue(total > 40_000_000L, "total=" + total);
        long[] pos = ProgressionMath.positionForTotalXp(0L);
        assertEquals(1L, pos[0]);
    }

    @Test
    void breakthroughOdds() {
        assertEquals(90, ProgressionMath.breakthroughChance(1, 0));
        assertEquals(87, ProgressionMath.breakthroughChance(2, 0));
        assertTrue(ProgressionMath.breakthroughChance(13, 0) < ProgressionMath.breakthroughChance(8, 0));
        assertEquals(95, ProgressionMath.breakthroughChance(14, 10)); // capped 95
    }

    @Test
    void breakthroughCostAndPenalty() {
        assertEquals(500L, ProgressionMath.breakthroughCost(1));
        assertEquals(2000L, ProgressionMath.breakthroughCost(2));
        assertEquals(32000L, ProgressionMath.breakthroughCost(8));
        assertTrue(ProgressionMath.breakthroughCost(13) >= 500L * 13 * 13);
        assertEquals(Math.round(ProgressionMath.xpRequiredForStep(9) * 0.10),
                ProgressionMath.failPenaltyXp(9));
    }

    @Test
    void dailyMobLimits() {
        // 8000 đầu: 100%
        assertEquals(3, ProgressionMath.applyDailyCap(3, 0));
        // 1 XP còn 100% + 2 XP 50% => 1 + 1 = 2
        assertEquals(2, ProgressionMath.applyDailyCap(3, 7999));
        // 2 XP còn 100% + 2 XP 50% => 2 + 1 = 3
        assertEquals(3, ProgressionMath.applyDailyCap(4, 7998));
        // vùng 50%
        assertEquals(1, ProgressionMath.applyDailyCap(3, 8000)); // 3 * 0.5 = 1.5 -> 1
        // vùng 10%
        assertEquals(0, ProgressionMath.applyDailyCap(3, 16000)); // 3 * 0.1 = 0.3 -> 0
        assertEquals(1, ProgressionMath.applyDailyCap(15, 16000)); // 15 * 0.1 = 1.5 -> 1
        // cắt ngang mốc: 2 XP còn 100% + 2 XP 50% => 2 + 1 = 3
        assertEquals(3, ProgressionMath.applyDailyCap(4, 7998));
        assertEquals(1.0, ProgressionMath.dailyMobMultiplier(0));
        assertEquals(0.5, ProgressionMath.dailyMobMultiplier(8000));
        assertEquals(0.1, ProgressionMath.dailyMobMultiplier(16000));
    }

    @Test
    void antiautofarmRules() {
        // Bể triệu hồi 25%
        double spawner = AntiAutofarmLogic.spawnerAndChunkMultiplier(true, 0);
        assertEquals(0.25, spawner, 1e-9);
        // Farm cùng chunk > 40 kills -> 10%
        double chunk = AntiAutofarmLogic.spawnerAndChunkMultiplier(false, 41);
        assertEquals(0.10, chunk, 1e-9);
        // Tổ hợp
        assertEquals(0.025, AntiAutofarmLogic.spawnerAndChunkMultiplier(true, 50), 1e-9);
        // Sát thương tối thiểu 30%
        assertFalse(AntiAutofarmLogic.hasEnoughDamageShare(29, 100));
        assertTrue(AntiAutofarmLogic.hasEnoughDamageShare(30, 100));
        // Vận động: cần >= 8 khối và đổi góc nhìn, không bay/lượt/nước
        assertTrue(AntiAutofarmLogic.isActivityQualified(8.0, 0, 0, 5, 0, false, false, false, false));
        assertFalse(AntiAutofarmLogic.isActivityQualified(7.9, 0, 0, 5, 0, false, false, false, false));
        assertFalse(AntiAutofarmLogic.isActivityQualified(10.0, 0, 0, 0, 0, false, false, false, false));
        assertFalse(AntiAutofarmLogic.isActivityQualified(10.0, 0, 0, 10, 5, true, false, false, false));
        assertFalse(AntiAutofarmLogic.isActivityQualified(10.0, 0, 0, 10, 5, false, true, false, false));
        assertFalse(AntiAutofarmLogic.isActivityQualified(10.0, 0, 0, 10, 5, false, false, true, false));
        assertFalse(AntiAutofarmLogic.isActivityQualified(10.0, 0, 0, 10, 5, false, false, false, true));
    }

    @Test
    void bossPoolShareMinimum5Percent() {
        assertEquals(0, AntiAutofarmLogic.bossXpShare(4, 100, 100));
        assertEquals(5, AntiAutofarmLogic.bossXpShare(5, 100, 100));
        assertEquals(50, AntiAutofarmLogic.bossXpShare(50, 100, 100));
    }

    @Test
    void heroCatalogHas10HeroesAnd40Skills() {
        assertEquals(30, HeroCatalog.HEROES.size());
        int total = 0;
        for (String h : HeroCatalog.HEROES) {
            String[] skills = HeroCatalog.skillsOf(h);
            assertTrue(skills != null && skills.length == 4, "hero " + h);
            total += skills.length;
        }
        assertEquals(120, total);
        // migration names
        assertEquals("Hàng Ma", HeroCatalog.normalizeHero("Hằng Ma"));
        assertEquals("Lục Nhĩ Mĩ Hầu", HeroCatalog.normalizeHero("Lục Nhĩ"));
    }
}
