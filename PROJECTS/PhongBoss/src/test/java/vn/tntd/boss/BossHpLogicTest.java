package vn.tntd.boss;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy ISSUE-018: cap thuộc tính, scale damage, tỉ lệ HP sau chốt. */
class BossHpLogicTest {

    @Test
    void attrCapIsSafe() {
        assertEquals(1000.0, BossMath.attrCap());
        assertTrue(BossMath.attrCap() <= 1024.0);
    }

    @Test
    void damageScaleClampsAndHandlesVirtualHpAboveCap() {
        double s = BossMath.damageScale(5000, 1000);
        assertEquals(0.2, s, 1e-9, "5000 HP ảo / 1000 attr = 0.2");
        assertEquals(1.0, BossMath.damageScale(500, 1000), "maxHp < attr → kẹp 1.0");
        assertEquals(1.0, BossMath.damageScale(0, 1000), "chia 0 an toàn");
    }

    @Test
    void hpRatioAfterFixStaysIn5To100Percent() {
        assertEquals(0.5, BossMath.hpRatioAfterFix(2500, 5000, 5000), 1e-9);
        assertEquals(0.05, BossMath.hpRatioAfterFix(10, 5000, 5000), 1e-9, "kẹp dưới 5%");
        assertEquals(1.0, BossMath.hpRatioAfterFix(9000, 5000, 5000), 1e-9, "kẹp trên 100%");
    }
}
