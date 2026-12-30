package vn.tntd.craft;

/**
 * Pity cường hóa +7..+12 và Bùa Hộ Khí — IDEA-0643, 0644.
 * - Mỗi lần thất bại tăng bộ đếm pity (tntd:enh_pity); khi chạm ngưỡng sẽ đảm bảo thành công lần sau.
 * - Thành công thì reset pity về 0.
 * - Bùa Hộ Khí: tiêu hao khi thất bại để không bị tụt cấp (>= +7).
 */
public final class EnhancePityLogic {

    private EnhancePityLogic() {}

    public static final int PITY_THRESHOLD_LOW = 12;   // dưới +7: 12 lần thất bại liên tiếp → chắc chắn thành công
    public static final int PITY_THRESHOLD_HIGH = 25;  // từ +7 trở lên: 25 lần thất bại → chắc chắn thành công
    public static final int CONFIRM_FROM_LEVEL = 7;    // cần xác nhận modal khi >= +7

    public static int thresholdFor(int level) {
        return level >= EnhanceMath.DROP_FROM_LEVEL ? PITY_THRESHOLD_HIGH : PITY_THRESHOLD_LOW;
    }

    /** Tỉ lệ thành công thực tế có tính pity (đạt ngưỡng → 100%). */
    public static double effectiveChance(int level, int fails, int pity) {
        if (pity >= thresholdFor(level)) return 100.0;
        return EnhanceMath.successChance(level, fails);
    }

    /** Pity sau lần cường hóa: thành công → 0, thất bại → +1. */
    public static int nextPity(int pity, boolean success) {
        if (success) return 0;
        return Math.min(999, Math.max(0, pity) + 1);
    }

    /** Bùa Hộ Khí có bảo vệ được không: chỉ từ +7 trở lên và có bùa. */
    public static boolean wardProtects(int level, boolean hasWard) {
        return hasWard && level >= EnhanceMath.DROP_FROM_LEVEL;
    }

    /** Cấp sau thất bại có tính Bùa Hộ Khí. */
    public static int levelAfterFailure(int level, boolean hasWard) {
        if (wardProtects(level, hasWard)) return level;
        return EnhanceMath.levelAfterFailure(level);
    }

    /** Có cần hiện màn hình xác nhận trước khi cường hóa không (>= +7 — IDEA-0644). */
    public static boolean needsConfirm(int level) {
        return level >= CONFIRM_FROM_LEVEL;
    }
}
