package vn.tntd.craft;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnhanceMathTest {

    @Test
    void enhanceCostFormula() {
        assertEquals(100, EnhanceMath.cost(0));
        assertEquals(400, EnhanceMath.cost(1));
        assertEquals(900, EnhanceMath.cost(2));
        assertEquals(16900, EnhanceMath.cost(12));
    }

    @Test
    void successChanceRules() {
        assertEquals(100.0, EnhanceMath.successChance(0, 0));
        assertEquals(100.0, EnhanceMath.successChance(0, 5));
        assertEquals(93.0, EnhanceMath.successChance(1, 0));
        assertEquals(86.0, EnhanceMath.successChance(2, 0));
        assertEquals(20.0, EnhanceMath.successChance(12, 0)); // 100-84=16 -> clamp 20
        assertEquals(28.0, EnhanceMath.successChance(12, 1)); // max(20,16)+8=28
        assertEquals(95.0, EnhanceMath.successChance(12, 10)); // clamp 95
    }

    @Test
    void failureDropOnlyFrom7Up() {
        assertEquals(0, EnhanceMath.levelAfterFailure(0));
        assertEquals(6, EnhanceMath.levelAfterFailure(6));
        assertEquals(6, EnhanceMath.levelAfterFailure(7));
        assertEquals(8, EnhanceMath.levelAfterFailure(9));
        assertEquals(6, EnhanceMath.levelAfterFailure(7));
    }

    @Test
    void weaponBonusTwoPercentPerLevel() {
        assertEquals(0.0, EnhanceMath.weaponBonusPercent(0));
        assertEquals(2.0, EnhanceMath.weaponBonusPercent(1));
        assertEquals(24.0, EnhanceMath.weaponBonusPercent(12));
        assertEquals(0.04, EnhanceMath.weaponBonusFraction(2), 1e-9);
        assertTrue(EnhanceMath.canEnhanceFurther(11));
        assertFalse(EnhanceMath.canEnhanceFurther(12));
    }

    @Test
    void has27MaterialsWithUniqueIds() {
        assertEquals(27, CraftItems.MATERIALS.length);
        java.util.Set<String> ids = new java.util.HashSet<>();
        for (String[] m : CraftItems.MATERIALS) {
            assertTrue(ids.add(m[0]), "dup " + m[0]);
            assertFalse(m[1].isEmpty());
        }
        assertTrue(CraftItems.isMaterialId("ChanKinhTanPhien"));
        assertFalse(CraftItems.isMaterialId("NotAThing"));
    }
}
