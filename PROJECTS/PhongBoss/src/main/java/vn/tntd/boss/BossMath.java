package vn.tntd.boss;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Toán boss thuần để unit test: scaling HP, pha 70/35%, chia thưởng, pity. */
public final class BossMath {

    private BossMath() {}

    /** HP = base * (1 + 0.6 * (players - 1)). */
    public static double scaledHp(double baseHp, int players) {
        int p = Math.max(1, players);
        return baseHp * (1.0 + 0.6 * (p - 1));
    }

    /** Pha hiện tại: 1 (>70%), 2 (35–70%), 3 (<=35%). */
    public static int phaseOf(double hpPercent) {
        if (hpPercent <= 35.0) return 3;
        if (hpPercent <= 70.0) return 2;
        return 1;
    }

    /** Tỉ lệ chia thưởng cho từng người đóng góp >= 5%. Trả về map uuid->share (tổng 1). */
    public static List<double[]> shares(List<UUID> ids, List<Double> contributions, double minShare) {
        double total = 0;
        for (double c : contributions) total += Math.max(0.0, c);
        List<double[]> out = new ArrayList<>();
        if (total <= 0.0) return out;
        double kept = 0;
        for (int i = 0; i < ids.size(); i++) {
            double share = Math.max(0.0, contributions.get(i)) / total;
            if (share >= minShare) {
                out.add(new double[]{i, share});
                kept += share;
            }
        }
        // Chuẩn hóa lại phần cho những người đủ điều kiện
        if (kept > 0) for (double[] e : out) e[1] = e[1] / kept;
        return out;
    }

    /** Money share từ pool (min..max) chia theo tỉ lệ (phần còn lại không mất). */
    public static int moneyShare(int pool, double share) {
        if (pool <= 0 || share <= 0) return 0;
        return (int) Math.floor(pool * share);
    }

    public static int xpShare(int pool, double share, int minimum) {
        int v = (int) Math.floor(pool * share);
        return Math.max(minimum, v);
    }

    /** Pity Chân Kinh Tàn Phiến: 5% mỗi lần, chắc chắn ở lần thứ 20. */
    public static boolean rollChanKinh(double roll01, int killsSinceLast, int chancePercent, int pity) {
        if (killsSinceLast + 1 >= pity) return true;
        return roll01 < (chancePercent / 100.0);
    }

    public static boolean eligible(double share, double minShare) {
        return share >= minShare;
    }

    /** Trần thuộc tính thật của Minecraft (1.21 mặc định 1024; chốt 1000 cho an toàn — ISSUE-018). */
    public static double attrCap() { return 1000.0; }

    /** Hệ số scale damage = attrMax / maxHp ảo; kẹp trong (0, 1]. */
    public static double damageScale(double virtualMaxHp, double attrMax) {
        if (virtualMaxHp <= 0 || attrMax <= 0) return 1.0;
        return Math.max(0.0001, Math.min(1.0, attrMax / virtualMaxHp));
    }

    /** Tỉ lệ HP hiện tại sau khi chốt HP theo số người chơi, kẹp 5%..100%. */
    public static double hpRatioAfterFix(double currentVirtual, double oldMax, double newMax) {
        if (oldMax <= 0 || newMax <= 0) return 1.0;
        double r = currentVirtual / oldMax;
        return Math.max(0.05, Math.min(1.0, r));
    }

    private static double safeDmg(Double value) {
        return value == null || !Double.isFinite(value) ? 0.0 : Math.max(0.0, value);
    }

    /** Sát thương telegraph mặt đất của boss: % máu tối đa mục tiêu (có trần và không âm). */
    public static double telegraphDamage(double targetMaxHp, double percent, double capPercent) {
        double max = Math.max(1.0, Double.isFinite(targetMaxHp) ? targetMaxHp : 20.0);
        double pct = Math.max(0.0, Math.min(1.0, Double.isFinite(percent) ? percent : 0.12));
        double cap = Math.max(0.01, Math.min(1.0, Double.isFinite(capPercent) ? capPercent : 0.35));
        return Math.max(1.0, Math.min(max * cap, max * pct));
    }

    /** Bán kính vùng đỏ telegraph theo pha: pha 1 = 5m, pha 2 = 6m, pha 3 = 7.5m (kẹp 2..12). */
    public static double telegraphRadius(int phase, double baseRadius) {
        double base = Double.isFinite(baseRadius) && baseRadius > 0 ? baseRadius : 5.0;
        int p = Math.max(1, Math.min(3, phase));
        double mult = p == 1 ? 1.0 : p == 2 ? 1.2 : 1.5;
        return Math.max(2.0, Math.min(12.0, base * mult));
    }

    /** Top N sát thương từ map uuid->damage (giảm dần), trả về mảng [uuid, name, damage]. */
    public static List<String[]> topDamage(java.util.Map<UUID, Double> damage, int limit,
                                           java.util.function.Function<UUID, String> nameOf) {
        List<String[]> out = new ArrayList<>();
        if (damage == null) return out;
        List<java.util.Map.Entry<UUID, Double>> list = new ArrayList<>(damage.entrySet());
        list.sort((a, b) -> Double.compare(safeDmg(b.getValue()), safeDmg(a.getValue())));
        for (java.util.Map.Entry<UUID, Double> en : list) {
            if (out.size() >= Math.max(1, limit)) break;
            double v = safeDmg(en.getValue());
            String nm = nameOf == null ? en.getKey().toString() : nameOf.apply(en.getKey());
            out.add(new String[]{en.getKey().toString(), nm == null ? "?" : nm, String.valueOf(v)});
        }
        return out;
    }
}
