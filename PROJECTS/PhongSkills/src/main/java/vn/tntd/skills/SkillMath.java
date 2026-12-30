package vn.tntd.skills;

/**
 * Toàn bộ toán kỹ năng thuần (không phụ thuộc Bukkit) để unit test:
 * DAMAGE = max(floor, targetMaxHp * p) * (1 + bonus)
 * - slots 1-4: p = 0.04, 0.06, 0.08, 0.15; floor = 3, 5, 7, 12
 * - cooldown 5, 10, 18, 60 s; unlock rank 1, 2, 4, 6
 * - bonus (rank bonus + weapon bonus) tối đa 40%
 * - chống boss: 1 đòn tối đa 1.5% máu tối đa
 * - PvP: x0.4 và áp luật chênh bậc <= 2
 */
public final class SkillMath {

    private SkillMath() {}

    public static final double[] PERCENT = {0.04, 0.06, 0.08, 0.15};
    public static final double[] FLOOR = {3.0, 5.0, 7.0, 12.0};
    public static final int[] COOLDOWN_SECONDS = {5, 10, 18, 60};
    public static final int[] UNLOCK_RANK = {1, 2, 4, 6};
    public static final double MAX_BONUS = 0.40;
    public static final double BOSS_HIT_CAP = 0.015;
    public static final double PVP_MULTIPLIER = 0.4;
    public static final int PVP_MAX_RANK_DIFF = 2;

    public static int slotIndex(int oneBased) {
        return Math.max(0, Math.min(3, oneBased - 1));
    }

    public static boolean isUnlocked(int slotOneBased, int playerRank) {
        int idx = slotIndex(slotOneBased) + 1;
        return playerRank >= UNLOCK_RANK[idx - 1];
    }

    public static int cooldownSeconds(int slotOneBased) {
        return COOLDOWN_SECONDS[slotIndex(slotOneBased)];
    }

    /** Tỉ lệ bonus tổng = rankBonus + weaponBonus, kẹp trần 40%. */
    public static double totalBonus(double rankBonus, double weaponBonus) {
        double b = Math.max(0.0, rankBonus) + Math.max(0.0, weaponBonus);
        return Math.min(MAX_BONUS, b);
    }

    /** Sát thương gốc trước khi áp trần boss / PvP. */
    public static double rawDamage(int slotOneBased, double targetMaxHp, double totalBonus) {
        int i = slotIndex(slotOneBased);
        double base = Math.max(FLOOR[i], targetMaxHp * PERCENT[i]);
        return base * (1.0 + totalBonus);
    }

    /** Áp đòn đánh vào boss: một hit không quá 1.5% máu tối đa của boss. */
    public static double applyBossCap(double rawDamage, double bossMaxHp) {
        return Math.min(rawDamage, bossMaxHp * BOSS_HIT_CAP);
    }

    /** Áp PvP: x0.4 và trả về 0 nếu chênh bậc > 2. */
    public static double applyPvp(double rawDamage, int attackerRank, int victimRank) {
        if (Math.abs(attackerRank - victimRank) > PVP_MAX_RANK_DIFF) return 0.0;
        return rawDamage * PVP_MULTIPLIER;
    }

    /** Hệ số rank bonus từ bậc tu vi của người chơi (2% mỗi bậc trên 1). */
    public static double rankBonus(int rank) {
        return Math.max(0, rank - 1) * 0.02;
    }

    /** Sát thương cuối cùng cho một mục tiêu (hostile/boss/player). */
    public static double finalDamage(int slotOneBased, double targetMaxHp, double rankBonus, double weaponBonus,
                                     boolean boss, boolean playerTarget, int attackerRank, int victimRank) {
        double bonus = totalBonus(rankBonus, weaponBonus);
        double dmg = rawDamage(slotOneBased, targetMaxHp, bonus);
        if (boss) dmg = applyBossCap(dmg, targetMaxHp);
        if (playerTarget) dmg = applyPvp(dmg, attackerRank, victimRank);
        return dmg;
    }
}
