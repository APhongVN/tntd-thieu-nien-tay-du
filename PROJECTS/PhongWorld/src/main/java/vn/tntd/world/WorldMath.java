package vn.tntd.world;

/** Toán cổng cõi thuần để unit test. */
public final class WorldMath {
    private WorldMath() {}

    public static boolean canEnter(int minRank, int playerRank) {
        return playerRank >= minRank;
    }

    public static int nearestRealmIndex(double x, double z, double[] xs, double[] zs, double maxDist) {
        int best = -1;
        double bestD = Double.MAX_VALUE;
        for (int i = 0; i < xs.length; i++) {
            double dx = x - xs[i], dz = z - zs[i];
            double d = Math.sqrt(dx * dx + dz * dz);
            if (d < bestD) { bestD = d; best = i; }
        }
        if (best >= 0 && bestD <= maxDist) return best;
        return -1;
    }

    public static boolean isStill(double dx, double dy, double dz, double tolerance) {
        return Math.sqrt(dx * dx + dy * dy + dz * dz) <= tolerance;
    }

    public static int clampRespawnSeconds(int min, int max, long randomValue) {
        int lo = Math.max(60, min);
        int hi = Math.max(lo, max);
        long span = (long) hi - lo + 1;
        return lo + (int) Math.floorMod(randomValue, span);
    }
}
