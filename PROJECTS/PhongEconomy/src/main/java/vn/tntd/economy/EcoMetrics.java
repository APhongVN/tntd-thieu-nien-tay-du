package vn.tntd.economy;

/** Luật cấu trúc chỉ số kinh tế (Gini, tổng cung M1, faucet/sink) — IDEA-0695, 0696, 0707. */
public final class EcoMetrics {

    private EcoMetrics() {}

    /** Tính chỉ số Gini (0 = bình đẳng, 1 = tập trung tối đa) từ danh sách số dư. */
    public static double gini(long[] balances) {
        if (balances == null || balances.length == 0) return 0.0;
        int n = balances.length;
        long[] sorted = balances.clone();
        java.util.Arrays.sort(sorted);
        long sum = 0;
        double weighted = 0;
        for (int i = 0; i < n; i++) {
            long v = Math.max(0L, sorted[i]);
            sum += v;
            weighted += (2.0 * (i + 1) - n - 1) * v;
        }
        if (sum <= 0) return 0.0;
        double g = weighted / (n * (double) sum);
        return Math.max(0.0, Math.min(1.0, g));
    }

    /** Tổng cung tiền M1 = tổng số dư ví (LT). */
    public static long totalSupply(long[] balances) {
        long s = 0;
        if (balances == null) return 0;
        for (long b : balances) s = CurrencyFormat.addExact(s, Math.max(0L, b));
        return s;
    }

    /** Ròng faucet - sink trong ngày. */
    public static long netFlow(long faucet, long sink) {
        return CurrencyFormat.subtractExact(faucet, sink);
    }

    /** Ngưỡng cảnh báo lạm phát: Gini > 0.65 hoặc netFlow > 0 với M1 tăng > 20% (tùy chính sách). */
    public static boolean inflationWarning(double gini, double m1GrowthPct) {
        return gini > 0.65 || m1GrowthPct > 20.0;
    }
}
