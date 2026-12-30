package vn.tntd.rpg;

/**
 * Công thức tiến trình tu vi (P47: 15 bậc x 9 tầng = 135 vị trí).
 * Step i = (rank-1)*9 + stage, từ 1 đến 135.
 * Từ Khai Thiên (bậc 13) trở lên tu luyện khó hơn rất nhiều so với 9 bậc trước.
 */
public final class ProgressionMath {

    public static final int RANKS = 15;
    public static final int STAGES_PER_RANK = 9;
    public static final int MAX_STEP = RANKS * STAGES_PER_RANK;

    private ProgressionMath() {}

    /** Số bước hiện tại (1..135). */
    public static int stepOf(int rank, int stage) {
        int r = Math.max(1, Math.min(RANKS, rank));
        int s = Math.max(1, Math.min(STAGES_PER_RANK, stage));
        return (r - 1) * STAGES_PER_RANK + s;
    }

    public static int rankOfStep(int step) {
        int s = Math.max(1, Math.min(MAX_STEP, step));
        return (s - 1) / STAGES_PER_RANK + 1;
    }

    public static int stageOfStep(int step) {
        int s = Math.max(1, Math.min(MAX_STEP, step));
        return (s - 1) % STAGES_PER_RANK + 1;
    }

    /** Hệ số khó dần theo cảnh giới: từ 11 trở đi tăng mạnh, Khai Thiên-Đạo Nguyên trở lên cực khó. */
    public static double difficultyMultiplier(int step) {
        int rank = rankOfStep(step);
        if (rank >= 15) return 150.0;
        if (rank >= 14) return 60.0;
        if (rank >= 13) return 25.0;
        if (rank >= 12) return 4.0;
        if (rank >= 11) return 2.0;
        return 1.0;
    }

    /** XP cần để đi từ bước i tới i+1: floor(80 * i^1.5) * difficultyMultiplier(i). */
    public static long xpRequiredForStep(int step) {
        int i = Math.max(1, Math.min(MAX_STEP, step));
        double base = Math.floor(80.0 * Math.pow(i, 1.5));
        return (long) Math.floor(base * difficultyMultiplier(i));
    }

    /** Tổng XP từ bước 1 đến targetStep. */
    public static long totalXpToStep(int targetStep) {
        long sum = 0;
        for (int i = 1; i < Math.min(targetStep, MAX_STEP + 1); i++) {
            sum += xpRequiredForStep(i);
        }
        return sum;
    }

    /** Tỉ lệ thành công đột phá từ bậc b (1..14): giảm dần, bậc cao khó hơn. */
    public static int breakthroughChance(int rank, int previousFails) {
        int b = Math.max(1, Math.min(RANKS - 1, rank));
        int extra = b >= 13 ? (b - 12) * 5 : 0;
        int base = 90 - 3 * (b - 1) - extra + 10 * Math.max(0, previousFails);
        return Math.max(5, Math.min(95, base));
    }

    /** Chi phí đột phá từ bậc b (1..14): 500 * b^2 (bậc 13+ x2). */
    public static long breakthroughCost(int rank) {
        int b = Math.max(1, Math.min(RANKS - 1, rank));
        long cost = 500L * b * b;
        if (b >= 13) cost *= 2L;
        return cost;
    }

    /** XP bị trừ khi đột phá thất bại: 10% yêu cầu tầng hiện tại. */
    public static long failPenaltyXp(int step) {
        return Math.round(xpRequiredForStep(step) * 0.10);
    }

    /**
     * Quy đổi tổng XP thành vị trí {rank, stage, xpTrongTang} cho admin/migration.
     * Tự vượt bậc khi XP vượt qua yêu cầu tầng 9 (không cần gọi /dotpha); kẹp trần ở Sáng Thế 9/9.
     */
    public static long[] positionForTotalXp(long totalXp) {
        long total = Math.max(0L, totalXp);
        int rank = 1, stage = 1;
        long remaining = total;
        while (true) {
            int step = stepOf(rank, stage);
            long req = xpRequiredForStep(step);
            if (step >= MAX_STEP) {
                return new long[]{RANKS, STAGES_PER_RANK, Math.min(remaining, req)};
            }
            if (remaining < req) break;
            remaining -= req;
            if (stage == STAGES_PER_RANK) {
                rank++;
                stage = 1;
            } else {
                stage++;
            }
        }
        int finalStep = stepOf(rank, stage);
        long req = xpRequiredForStep(finalStep);
        return new long[]{rank, stage, Math.min(remaining, req)};
    }

    /**
     * Hệ số trần XP hằng ngày cho quái: 8000 đầu = 100%, 8000 tiếp = 50%, sau đó 10%.
     */
    public static double dailyMobMultiplier(long alreadyEarnedToday) {
        if (alreadyEarnedToday < 8000L) return 1.0;
        if (alreadyEarnedToday < 16000L) return 0.5;
        return 0.1;
    }

    /** Tính XP thực tế nhận được từ một nguồn (không boss) sau trần hằng ngày. */
    public static int applyDailyCap(int baseXp, long alreadyEarnedToday) {
        if (baseXp <= 0) return 0;
        long remaining = baseXp;
        double total = 0;
        long pos = alreadyEarnedToday;
        while (remaining > 0) {
            long take;
            double mult;
            if (pos < 8000L) {
                take = Math.min(remaining, 8000L - pos);
                mult = 1.0;
            } else if (pos < 16000L) {
                take = Math.min(remaining, 16000L - pos);
                mult = 0.5;
            } else {
                take = remaining;
                mult = 0.1;
            }
            total += take * mult;
            remaining -= take;
            pos += take;
        }
        return (int) Math.floor(total);
    }
}
