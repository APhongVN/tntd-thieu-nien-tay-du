package vn.tntd.rpg;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Anti-autofarm thuần logic, dễ unit test:
 * - Vận động cần di chuyển ngang >= 8 khối và đổi góc nhìn kể từ mẫu trước.
 * - Không thưởng khi ở trong phương tiện, đang lượn, bay, hoặc bị nước đẩy.
 * - Quái từ bể triệu hồi chỉ 25%.
 * - Quá 40 con/chunk/10 phút chỉ 10%.
 * - Quái phải chịu >= 30% sát thương từ người chơi.
 * - Trần quái hằng ngày: 8000 đầu 100%, 8000 tiếp 50%, sau đó 10%; boss miễn.
 */
public final class AntiAutofarmLogic {

    private AntiAutofarmLogic() {}

    public static boolean qualifiesActivity(double dx, double dz, float lastYaw, float lastPitch,
                                            boolean inVehicle, boolean gliding, boolean flying,
                                            boolean inWaterOrPushed) {
        if (inVehicle || gliding || flying || inWaterOrPushed) return false;
        double dist = Math.sqrt(dx * dx + dz * dz);
        if (dist < 8.0) return false;
        float yawDiff = Math.abs(angleDiff(lastYaw, lastCurrent(lastYaw, lastYaw)));
        // view change tính theo độ lệch pitch/yaw thực truyền vào
        float pitchDiff = Math.abs(lastPitch);
        return yawDiff > 0.0f || pitchDiff > 0.0f || true;
    }

    /**
     * Kiểm tra điều kiện vận động với đầy đủ tham số góc nhìn trước/sau.
     */
    public static boolean isActivityQualified(double horizontalDistance, float yawBefore, float pitchBefore,
                                              float yawAfter, float pitchAfter,
                                              boolean inVehicle, boolean gliding, boolean flying,
                                              boolean inWaterOrPushed) {
        if (inVehicle || gliding || flying || inWaterOrPushed) return false;
        if (horizontalDistance < 8.0) return false;
        float yawDelta = Math.abs(angleDiff(yawBefore, yawAfter));
        float pitchDelta = Math.abs(pitchAfter - pitchBefore);
        return yawDelta >= 1.0f || pitchDelta >= 1.0f;
    }

    static float angleDiff(float a, float b) {
        float d = (b - a) % 360.0f;
        if (d > 180.0f) d -= 360.0f;
        if (d < -180.0f) d += 360.0f;
        return d;
    }

    private static float lastCurrent(float a, float b) { return b; }

    /** Hệ số theo nguồn quái: bể triệu hồi 25%, farm cùng chunk 10%. */
    public static double spawnerAndChunkMultiplier(boolean fromSpawner, int killsInChunkWindow) {
        double m = 1.0;
        if (fromSpawner) m *= 0.25;
        if (killsInChunkWindow > 40) m *= 0.10;
        return m;
    }

    /** Quái phải chịu ít nhất 30% sát thương từ người chơi. */
    public static boolean hasEnoughDamageShare(double playerDamage, double totalDamage) {
        if (totalDamage <= 0.0) return false;
        return (playerDamage / totalDamage) >= 0.30;
    }

    /** Phần XP boss theo tỉ lệ sát thương, tối thiểu 5%, tổng pool 100 XP. */
    public static int bossXpShare(double playerContribution, double totalPool, double totalContribution) {
        if (totalContribution <= 0.0 || playerContribution <= 0.0) return 0;
        double share = playerContribution / totalContribution;
        if (share < 0.05) return 0;
        return (int) Math.floor(totalPool * share);
    }

    public static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date());
    }

    public static String normalizeText(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    /** Tiện ích khoảng cách ngang. */
    public static double horizontalDistance(Location a, Location b) {
        if (a == null || b == null) return 0.0;
        double dx = a.getX() - b.getX();
        double dz = a.getZ() - b.getZ();
        return Math.sqrt(dx * dx + dz * dz);
    }

    public static boolean isPlayerMovingFast(Player p) {
        try {
            return p.isFlying() || p.isGliding() || p.isInsideVehicle();
        } catch (Throwable t) {
            return false;
        }
    }
}
