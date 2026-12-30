package vn.tntd.npc;

/**
 * NpcFacingLogic — tính hướng (yaw/pitch) NPC quay theo người chơi hoặc về tâm gốc.
 * Tách thuần để test không cần server.
 */
public final class NpcFacingLogic {

    private NpcFacingLogic() {}

    /** Yaw (độ) để NPC tại (nx, nz) quay về phía (tx, tz); quy ước Minecraft: 0° = +Z, 90° = -X. */
    public static float yawToward(double nx, double nz, double tx, double tz) {
        double dx = tx - nx;
        double dz = tz - nz;
        if (dx == 0.0 && dz == 0.0) return 0f;
        return (float) Math.toDegrees(Math.atan2(-dx, dz));
    }

    /** Pitch (độ, âm = nhìn xuống) từ đầu NPC (ny + eyeOffset) tới mắt người chơi (py), giới hạn ±maxPitch. */
    public static float pitchToward(double nx, double ny, double nz, double px, double py, double pz, double maxPitch) {
        double dx = px - nx;
        double dz = pz - nz;
        double horiz = Math.sqrt(dx * dx + dz * dz);
        if (horiz < 0.01) return 0f;
        double pitch = -Math.toDegrees(Math.atan2(py - (ny + 1.6), horiz));
        if (pitch > maxPitch) pitch = maxPitch;
        if (pitch < -maxPitch) pitch = -maxPitch;
        return (float) pitch;
    }

    /** Tìm người chơi gần nhất trong bán kính; trả index hoặc -1. */
    public static int nearestWithin(double nx, double nz, double[] px, double[] pz, double radius) {
        int best = -1;
        double bestD2 = radius * radius;
        for (int i = 0; i < px.length; i++) {
            double dx = px[i] - nx;
            double dz = pz[i] - nz;
            double d2 = dx * dx + dz * dz;
            if (d2 <= bestD2) { bestD2 = d2; best = i; }
        }
        return best;
    }

    /** Tâm cõi gần nhất cho NPC (world_hub → tâm 0,0; đảo → tâm đảo trong bán kính 120); trả null nếu không thuộc đảo nào. */
    public static double[] anchorCenter(String worldName, double x, double z) {
        if ("world_hub".equals(worldName)) return new double[]{0.0, 0.0};
        double[][] centers = {{-600, -600}, {600, -600}, {-600, 600}, {600, 600}, {0, -1400}};
        double best = 1e18;
        double[] found = null;
        for (double[] c : centers) {
            double d = Math.hypot(x - c[0], z - c[1]);
            if (d < best && d < 120) { best = d; found = c; }
        }
        return found;
    }
}
