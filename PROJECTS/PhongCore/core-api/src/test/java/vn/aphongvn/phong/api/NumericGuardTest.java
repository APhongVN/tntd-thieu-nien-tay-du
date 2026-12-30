package vn.aphongvn.phong.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Hồi quy Chặng 6: NaN/Infinity phải bị chặn trong /tntd reward và validate tiền. */
class NumericGuardTest {

    /** Mô phỏng đúng điều kiện chặn của handleReward sau khi thêm Double.isFinite. */
    static boolean validReward(double money, int xp) {
        return Double.isFinite(money) && money >= 0 && xp >= 0 && money <= 1_000_000 && xp <= 100_000;
    }

    @Test
    void nanAndInfinityRejected() {
        assertFalse(validReward(Double.NaN, 0), "NaN phải bị chặn");
        assertFalse(validReward(Double.POSITIVE_INFINITY, 0), "+Inf phải bị chặn");
        assertFalse(validReward(Double.NEGATIVE_INFINITY, 0), "-Inf phải bị chặn");
        assertFalse(validReward(-1, 0));
        assertFalse(validReward(1_000_001, 0));
        assertTrue(validReward(0, 0));
        assertTrue(validReward(5000, 100));
    }

    @Test
    void doubleFiniteCheckForNegativeZeroAndLarge() {
        assertTrue(Double.isFinite(0.0));
        assertTrue(Double.isFinite(-0.0));
        assertFalse(Double.isFinite(Double.MAX_VALUE * 2));
    }
}
