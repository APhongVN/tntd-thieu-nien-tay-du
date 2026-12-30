package vn.tntd.craft;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy IDEA-0643, IDEA-0644: pity cộng dần & reset khi thành công, Bùa Hộ Khí, xác nhận >= +7. */
class EnhancePityLogicTest {

    @Test
    void pityIncrementsOnFailResetsOnSuccess() {
        int p = 0;
        for (int i = 0; i < 5; i++) p = EnhancePityLogic.nextPity(p, false);
        assertEquals(5, p);
        assertEquals(0, EnhancePityLogic.nextPity(p, true), "thành công reset pity về 0");
    }

    @Test
    void pityReachesThresholdGivesGuaranteedChance() {
        int level = 3; // dưới +7 → ngưỡng 12
        assertEquals(12, EnhancePityLogic.thresholdFor(level));
        double base = EnhanceMath.successChance(level, 0);
        assertEquals(base, EnhancePityLogic.effectiveChance(level, 0, 0), 1e-9);
        assertEquals(100.0, EnhancePityLogic.effectiveChance(level, 0, 12), 1e-9, "đạt ngưỡng → chắc chắn thành công");
        // từ +7 → ngưỡng 25
        assertEquals(25, EnhancePityLogic.thresholdFor(7));
        assertEquals(100.0, EnhancePityLogic.effectiveChance(7, 0, 25), 1e-9);
        assertTrue(EnhancePityLogic.effectiveChance(7, 0, 24) < 100.0);
    }

    @Test
    void wardProtectsHighLevelFromDropOnly() {
        assertTrue(EnhancePityLogic.wardProtects(8, true));
        assertFalse(EnhancePityLogic.wardProtects(8, false));
        assertFalse(EnhancePityLogic.wardProtects(5, true), "dưới +7 không tụt nên không cần bùa");
        assertEquals(8, EnhancePityLogic.levelAfterFailure(8, true), "có bùa giữ nguyên cấp");
        assertEquals(7, EnhancePityLogic.levelAfterFailure(8, false), "không bùa tụt 1 cấp");
        assertEquals(5, EnhancePityLogic.levelAfterFailure(5, false), "dưới +7 giữ nguyên");
    }

    @Test
    void confirmRequiredFromPlus7() {
        assertFalse(EnhancePityLogic.needsConfirm(6));
        assertTrue(EnhancePityLogic.needsConfirm(7));
        assertTrue(EnhancePityLogic.needsConfirm(12));
    }
}
