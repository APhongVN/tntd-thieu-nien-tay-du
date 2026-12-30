package vn.tntd.craft;

/**
 * Toán cường hóa +0..+12 thuần để unit test:
 * cost(L) = 100*(L+1)^2
 * success = min(95, max(20, 100 - 7*L) + 8*fails)%, trừ L=0 là 100%.
 * Mỗi cấp +2% weapon bonus. Thất bại từ +7 trở lên tụt 1 cấp; không bao giờ phá hủy.
 */
public final class EnhanceMath {

    private EnhanceMath() {}

    public static final int MAX_LEVEL = 12;
    public static final int DROP_FROM_LEVEL = 7;

    public static int cost(int level) {
        int l = Math.max(0, Math.min(MAX_LEVEL, level));
        return 100 * (l + 1) * (l + 1);
    }

    public static double successChance(int level, int fails) {
        int l = Math.max(0, Math.min(MAX_LEVEL, level));
        if (l == 0) return 100.0;
        // success = min(95, max(20, 100 - 7*L) + 8*fails)%
        int base = Math.max(20, 100 - 7 * l);
        int total = Math.min(95, base + 8 * Math.max(0, fails));
        return total;
    }

    /** Cấp mới sau khi thất bại: từ +7 trở lên tụt 1 cấp, dưới +7 giữ nguyên, không phá hủy. */
    public static int levelAfterFailure(int level) {
        int l = Math.max(0, Math.min(MAX_LEVEL, level));
        if (l >= DROP_FROM_LEVEL) return l - 1;
        return l;
    }

    /** % weapon bonus của vũ khí theo cấp cường hóa (mỗi cấp +2%). */
    public static double weaponBonusPercent(int level) {
        int l = Math.max(0, Math.min(MAX_LEVEL, level));
        return l * 2.0;
    }

    /** Bonus dạng frac cho PhongSkills (0.02 mỗi cấp). */
    public static double weaponBonusFraction(int level) {
        return weaponBonusPercent(level) / 100.0;
    }

    public static boolean canEnhanceFurther(int level) {
        return level < MAX_LEVEL;
    }
}
