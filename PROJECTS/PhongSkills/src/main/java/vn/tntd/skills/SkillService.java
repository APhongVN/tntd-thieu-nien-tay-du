package vn.tntd.skills;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Tameable;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import vn.aphongvn.phong.api.PlatformAdapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Điều phối thi triển chiêu Gate C:
 * - Đặc tả riêng cho từng chiêu (SkillSpecs): CD, Mana, tầm, bán kính, hệ hình ảnh, trạng thái.
 * - Kiểm tra thứ tự: tướng → bậc mở khóa → vùng an toàn → hồi chiêu → Mana → tiêu Mana & CD → VFX 5 tầng.
 * - CHỐNG FRIENDLY-FIRE: sát thương/khống chế CHỈ áp lên quái (Enemy/boss), tuyệt đối không đánh người chơi khác.
 * - Tuyệt kỹ có telegraph 0.6–0.9s trước khi gây sát thương (21_ §1.4).
 * - Một đường sát thương duy nhất; MythicMobs chỉ gọi thêm hiệu ứng (không nhân đôi damage).
 */
public final class SkillService {

    private final PhongSkillsPlugin plugin;
    private final PlatformAdapter adapter;
    private final Map<UUID, long[]> cooldowns = new HashMap<>();
    /** Hồ sơ chống hồi máu vô hạn (Dao Trì Kim Mẫu / hồi máu theo % HP). */
    private final Map<UUID, double[]> healBudget = new java.util.concurrent.ConcurrentHashMap<>();
    /** Hồ sơ chống lặp khống chế liên tục trên cùng một mục tiêu (CC cap). */
    private final Map<UUID, Map<UUID, Long>> ccLastApplied = new java.util.concurrent.ConcurrentHashMap<>();
    private final Map<UUID, Map<UUID, Integer>> ccCount = new java.util.concurrent.ConcurrentHashMap<>();
    private final Map<UUID, Map<UUID, Long>> ccWindowStart = new java.util.concurrent.ConcurrentHashMap<>();
    /** Các lượt thi triển nhiều đợt (channel/multi-hit) đang chạy để tránh chồng chéo cùng chiêu. */
    private final Map<UUID, Map<String, Integer>> activeChannels = new java.util.concurrent.ConcurrentHashMap<>();

    public SkillService(PhongSkillsPlugin plugin, PlatformAdapter adapter) {
        this.plugin = plugin;
        this.adapter = adapter;
    }

    public long cooldownRemainingMs(Player p, int slotOneBased) {
        long[] cds = cooldowns.get(p.getUniqueId());
        if (cds == null) return 0L;
        int idx = SkillMath.slotIndex(slotOneBased);
        long left = cds[idx] - System.currentTimeMillis();
        return Math.max(0L, left);
    }

    public long cooldownTotalMs(Player p, int slotOneBased) {
        double mult = plugin.passives().cooldownMultiplier(p);
        SkillSpecs.Spec spec = currentSpec(p, slotOneBased);
        double sec = spec != null ? spec.cooldownSec : cooldownSecondsFromConfig(slotOneBased);
        return (long) (sec * 1000L * mult);
    }

    private SkillSpecs.Spec currentSpec(Player p, int slotOneBased) {
        try {
            String hero = plugin.rpg().get(p).hero;
            SkillSpecs.Spec spec = SkillSpecs.byHeroSlot(hero, slotOneBased);
            if (spec != null) return spec;
        } catch (Throwable ignored) { }
        return null;
    }

    /** Đọc cooldown từ config (fallback khi chưa có spec). */
    private double cooldownSecondsFromConfig(int slotOneBased) {
        int idx = SkillMath.slotIndex(slotOneBased);
        try {
            java.util.List<Double> list = plugin.getConfig().getDoubleList("damage.cooldown-seconds");
            if (list != null && list.size() >= 4) return Math.max(0.0, list.get(idx));
        } catch (Throwable ignored) { }
        return SkillMath.cooldownSeconds(slotOneBased);
    }

    private int unlockRankFromConfig(int slotOneBased) {
        int idx = SkillMath.slotIndex(slotOneBased);
        try {
            java.util.List<Integer> list = plugin.getConfig().getIntegerList("damage.unlock-rank");
            if (list != null && list.size() >= 4) return list.get(idx);
        } catch (Throwable ignored) { }
        return SkillMath.UNLOCK_RANK[idx];
    }

    public double percentFromConfig(int slotOneBased) {
        int idx = SkillMath.slotIndex(slotOneBased);
        try {
            java.util.List<Double> list = plugin.getConfig().getDoubleList("damage.percent");
            if (list != null && list.size() >= 4) return list.get(idx);
        } catch (Throwable ignored) { }
        return SkillMath.PERCENT[idx];
    }

    public double floorFromConfig(int slotOneBased) {
        int idx = SkillMath.slotIndex(slotOneBased);
        try {
            java.util.List<Double> list = plugin.getConfig().getDoubleList("damage.floor");
            if (list != null && list.size() >= 4) return list.get(idx);
        } catch (Throwable ignored) { }
        return SkillMath.FLOOR[idx];
    }

    /**
     * Thi triển chiêu thứ slot (1..4) của người chơi. Trả về chuỗi thông báo (rỗng nếu không có).
     */
    public String cast(Player p, int slotOneBased) {
        int slot = Math.max(1, Math.min(4, slotOneBased));
        int rank = plugin.rpg().get(p).rank;
        String hero = plugin.rpg().get(p).hero;
        SkillCatalog.Skill skill = SkillCatalog.skillAt(hero, slot);
        if (skill == null) {
            return "§cBạn chưa chọn tướng hoặc tướng chưa có bộ chiêu.";
        }
        SkillSpecs.Spec spec = SkillSpecs.byHeroSlot(hero, slot);
        if (spec == null) {
            return "§cChiêu chưa có đặc tả dữ liệu.";
        }
        // 5.4: sau khi mua & chọn tướng, cả 4 kỹ năng tự động có mặt (không khóa theo bậc).
        if (isInSafeZone(p)) {
            adapter.playSound(p, "ENTITY_VILLAGER_NO", 1f, 1f);
            return "§cKhông thể dùng kỹ năng trong vùng an toàn — hãy ra Đảo/Cõi chiến đấu.";
        }
        long left = cooldownRemainingMs(p, slot);
        if (left > 0) {
            adapter.playSound(p, "ENTITY_VILLAGER_NO", 1f, 1f);
            return "§c" + SkillSpecs.cooldownMessage(spec.label, left);
        }
        // Kiểm tra & tiêu Mana (hỗ trợ pháp sư có kỹ năng hoán HP↔Mana: nếu thiếu Mana mà kỹ năng có hpToManaPct thì tự chuyển)
        if (plugin.mana() != null && spec.mana > 0) {
            double curMana = plugin.mana().current(p);
            if (!plugin.mana().has(p, spec.mana)) {
                if (spec.hpToManaPct > 0 && curMana + plugin.maxHealth(p) * spec.hpToManaPct >= spec.mana) {
                    double need = spec.mana - curMana;
                    double hpNeed = Math.min(plugin.maxHealth(p) * spec.hpToManaPct, p.getHealth() - 2.0);
                    if (hpNeed > 0) {
                        p.setHealth(Math.max(1.0, p.getHealth() - Math.min(need, hpNeed)));
                        plugin.mana().restore(p, need);
                    }
                } else {
                    adapter.playSound(p, "ENTITY_VILLAGER_NO", 1f, 1f);
                    return "§c" + SkillSpecs.manaShortMessage(spec.mana, curMana);
                }
            }
            if (!plugin.mana().spend(p, spec.mana)) {
                adapter.playSound(p, "ENTITY_VILLAGER_NO", 1f, 1f);
                return "§c" + SkillSpecs.manaShortMessage(spec.mana, plugin.mana().current(p));
            }
        }
        long[] cds = cooldowns.computeIfAbsent(p.getUniqueId(), k -> new long[4]);
        long totalMs = cooldownTotalMs(p, slot);
        cds[SkillMath.slotIndex(slot)] = System.currentTimeMillis() + totalMs;
        // P44: Hiển thị hồi chiêu kiểu khiên bị rìu phá trực tiếp lên icon Linh Bài!
        try {
            org.bukkit.inventory.ItemStack skillItem = p.getInventory().getItem(SkillMath.slotIndex(slot));
            if (skillItem != null && !skillItem.getType().isAir()) {
                p.setCooldown(skillItem.getType(), (int) Math.max(1L, totalMs / 50L));
            }
        } catch (Throwable ignored) { }
        // P44: Thông báo thi triển chiêu qua tellraw (Adventure Component)
        try {
            p.sendMessage(vn.aphongvn.phong.api.TextStyle.legacy(
                    "§8[§bTNTD§8] §f✦ Đã thi triển §e" + spec.label + " §8(§b-" + spec.mana + " Mana §8· §c" + Math.round(totalMs / 1000.0) + "s hồi§8)"));
        } catch (Throwable ignored) { }
        notifyGuardExempt(p);

        Location origin = p.getLocation().clone();
        Vector dir0 = p.getLocation().getDirection();
        dir0.setY(0);
        if (dir0.lengthSquared() < 0.001) dir0 = new Vector(0, 0, 1);
        final Vector dir = dir0.normalize();

        // Xác định tâm nổ: mục tiêu quái gần nhất trong tầm, nếu không có thì điểm trước mặt
        LivingEntity primary = (spec.range > 0) ? findPrimaryMonster(p, origin, dir, spec.range) : null;
        Location impactLoc = primary != null ? primary.getLocation().clone()
                : origin.clone().add(dir.clone().multiply(Math.min(Math.max(spec.range, 0), 6.0)));
        if (spec.heal || "buff".equals(spec.type)) {
            impactLoc = origin.clone();
        }

        // Telegraph Ult (Đấu Chiến Thắng Phật 0.8s, các Ult khác 0.6–0.9s) rồi mới hiệu lực
        if (spec.telegraphTicks > 0) {
            plugin.vfx().playTelegraph(p, spec, impactLoc);
            final Location telegraphedLoc = impactLoc.clone();
            final LivingEntity savedPrimary = primary;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (!p.isOnline()) return;
                applyUtilityEffects(p, hero, spec, rank);
                resolveOffensiveCast(p, hero, spec, rank, origin, telegraphedLoc, savedPrimary, dir);
            }, spec.telegraphTicks);
            return String.format(Locale.ROOT, "§d✦ %s §7— Tuyệt kỹ báo trước %.1fs · Mana -%d · hồi %.0fs",
                    spec.label, spec.telegraphTicks / 20.0, spec.mana, cooldownTotalMs(p, slot) / 1000.0);
        }
        applyUtilityEffects(p, hero, spec, rank);
        return resolveOffensiveCast(p, hero, spec, rank, origin, impactLoc, primary, dir);
    }

    /** Bán kính hiệu lực theo bậc cho chiêu có mở rộng (Đấu Chiến Thắng Phật tối đa 20m). */
    public static double effectiveRadius(SkillSpecs.Spec spec, int rank) {
        double r = spec.radius > 0 ? spec.radius : 3.0;
        if (spec.radiusPerRank > 0) {
            r = Math.min(spec.maxRadius > 0 ? spec.maxRadius : 20.0, r + Math.max(0, rank - 1) * spec.radiusPerRank);
        } else if ("hundred_fists".equals(spec.shape)) {
            r = Math.min(20.0, 9.0 + Math.max(0, rank - 1) * 0.5);
        }
        return r;
    }

    /** Phần sát thương/khống chế/5-tầng VFX (chạy ngay hoặc sau telegraph). */
    private String resolveOffensiveCast(Player p, String hero, SkillSpecs.Spec spec, int rank,
                                        Location origin, Location impactLoc, LivingEntity primary, Vector dir) {
        double range = spec.range > 0 ? spec.range : plugin.getConfig().getDouble("damage.range", 6.0);
        double radius = effectiveRadius(spec, rank);
        int maxTargets = Math.max(1, spec.maxTargets);
        List<LivingEntity> targets = new ArrayList<>();
        boolean hasDamage = spec.dmgMult > 0.0;
        if (hasDamage) {
            if ("single".equals(spec.type) || "dot".equals(spec.type)) {
                if (primary != null && isHostileMonster(primary, p)) targets.add(primary);
                if (maxTargets > 1) {
                    for (LivingEntity le : findHostileMonsters(p, impactLoc, radius, maxTargets)) {
                        if (targets.size() >= maxTargets) break;
                        if (!targets.contains(le)) targets.add(le);
                    }
                }
            } else {
                Location center = ("aoe".equals(spec.type) && range > 0 && primary != null)
                        ? primary.getLocation().clone() : impactLoc;
                targets.addAll(findHostileMonsters(p, center, radius, maxTargets));
            }
        }
        double rankBonus = SkillMath.rankBonus(rank);
        double weaponBonus = plugin.craftBonus(p);
        double totalDamage = 0.0;
        double shownNumber = 0.0;
        boolean anyCrit = false;

        // Chiêu kéo (pull) và khiêu khích (taunt) trước đòn
        if (spec.pull || spec.tauntSec > 0) {
            for (LivingEntity le : targets) {
                if (le == null || le.isDead() || !isHostileMonster(le, p)) continue;
                try {
                    if (spec.pull) {
                        Vector pull = p.getLocation().toVector().subtract(le.getLocation().toVector());
                        pull.setY(0);
                        if (pull.lengthSquared() > 0.01) le.setVelocity(pull.normalize().multiply(Math.min(1.2, 0.35 + rank * 0.03)).setY(0.15));
                    }
                    if (spec.tauntSec > 0) {
                        le.setMetadata("phong_taunt_target", new org.bukkit.metadata.FixedMetadataValue(plugin, p.getUniqueId().toString()));
                        le.setMetadata("phong_taunt_until", new org.bukkit.metadata.FixedMetadataValue(plugin, System.currentTimeMillis() + (long) (spec.tauntSec * 1000)));
                    }
                } catch (Throwable ignored) { }
            }
        }

        int hits = Math.max(1, Math.min(16, spec.hits));
        if (hits > 1 || spec.hitIntervalTicks > 0) {
            // Kênh/liên kích có kiểm soát: tối đa 1 ticker mỗi chiêu, tối đa 16 nhịp, tối đa maxTargets mục tiêu
            final int totalHits = hits;
            final int interval = Math.max(2, spec.hitIntervalTicks);
            final Location snapCenter = impactLoc.clone();
            for (LivingEntity t : targets) {
                if (t instanceof org.bukkit.entity.LivingEntity) {
                    t.setMetadata("phong_last_hit_caster", new org.bukkit.metadata.FixedMetadataValue(plugin, p.getUniqueId().toString()));
                }
            }
            final List<UUID> initialTargets = new ArrayList<>();
            for (LivingEntity t : targets) initialTargets.add(t.getUniqueId());
            double[] acc = new double[]{0.0, 0.0};
            boolean[] critFlag = new boolean[]{false};
            for (int h = 0; h < totalHits; h++) {
                final int hitIdx = h;
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    if (!p.isOnline()) return;
                    List<LivingEntity> wave = new ArrayList<>();
                    for (UUID tid : initialTargets) {
                        Entity e = Bukkit.getEntity(tid);
                        if (e instanceof LivingEntity le && !le.isDead() && isHostileMonster(le, p)
                                && le.getLocation().distanceSquared(p.getLocation()) <= (radius + 12.0) * (radius + 12.0)) {
                            wave.add(le);
                        }
                    }
                    // Đấu Chiến Thắng Phật Ult quét diện rộng liên tục: gom thêm mục tiêu mới vào vùng bán kính động
                    if ("hundred_fists".equals(spec.shape) && !spec.heal && radius > 0) {
                        for (LivingEntity le : findHostileMonsters(p, snapCenter, radius, maxTargets)) {
                            if (!wave.contains(le)) wave.add(le);
                        }
                        if (wave.size() > maxTargets) wave = new ArrayList<>(wave.subList(0, maxTargets));
                    }
                    double waveDmg = dealWaveDamage(p, spec, rank, rankBonus, weaponBonus, wave, dir, hitIdx == 0);
                    acc[0] += waveDmg;
                    if (waveDmg > 0) {
                        acc[1] = Math.max(acc[1], waveDmg);
                    }
                    if (hitIdx == totalHits - 1) {
                        try { if (plugin.core().combatHud() != null) plugin.core().combatHud().markCombat(p, acc[0]); } catch (Throwable ignored) { }
                        Location fxLoc = wave.isEmpty() ? snapCenter : wave.get(0).getLocation();
                        plugin.vfx().playSkill5Layers(p, spec, fxLoc, acc[1], applyHealOnAllies(p, hero, spec), spec.statusText,
                                true, spec.dotSeconds > 0);
                        plugin.vfx().showPhapTuong(p, hero);
                        plugin.tryMythicCast(p, spec.id);
                    }
                }, (long) h * interval);
            }
            return String.format(Locale.ROOT,
                    "§a✦ %s §7— %d nhịp liên kích · bán kính %.1fm · Mana -%d · hồi %.0fs",
                    spec.label, totalHits, radius, spec.mana, cooldownTotalMs(p, spec.slot) / 1000.0);
        }

        for (LivingEntity target : targets) {
            if (target.equals(p) || target.isDead()) continue;
            if (!isHostileMonster(target, p)) continue; // chống friendly-fire tuyệt đối
            double dmg = calcDamage(p, spec, rank, rankBonus, weaponBonus, target, 1.0);
            if (!Double.isFinite(dmg) || dmg <= 0.0) continue;
            boolean crit = spec.ult || weaponBonus >= 0.10 || (rank >= 5 && target.getHealth() <= plugin.maxHealth(target) * 0.25);
            if (crit) anyCrit = true;
            target.damage(dmg, p);
            totalDamage += dmg;
            shownNumber = Math.max(shownNumber, dmg);
            plugin.recordTarget(p, target);
            applyStatusOnMonster(p, spec, target, dir);
        }
        if (spec.tauntSec > 0) {
            // Khiêu khích: gây sát thương nhẹ cho toàn bộ quái trong bán kính để kéo aggro
            if (spec.dmgMult <= 0) {
                for (LivingEntity le : findHostileMonsters(p, p.getLocation(), Math.max(6, spec.radius), maxTargets)) {
                    try {
                        le.setMetadata("phong_taunt_target", new org.bukkit.metadata.FixedMetadataValue(plugin, p.getUniqueId().toString()));
                        le.setMetadata("phong_taunt_until", new org.bukkit.metadata.FixedMetadataValue(plugin, System.currentTimeMillis() + (long) (spec.tauntSec * 1000)));
                    } catch (Throwable ignored) { }
                }
            }
        }
        if (totalDamage > 0.0) {
            try { if (plugin.core().combatHud() != null) plugin.core().combatHud().markCombat(p, totalDamage); }
            catch (Throwable ignored) { }
        }
        double healShown = applyHealOnAllies(p, hero, spec);
        // VFX 5 tầng (L1..L5) + số sát thương bay + nhãn trạng thái
        Location fxLoc = (primary != null || !targets.isEmpty()) ? impactLoc : origin;
        if (!targets.isEmpty() && targets.get(0) != null) fxLoc = targets.get(0).getLocation();
        plugin.vfx().playSkill5Layers(p, spec, fxLoc, shownNumber, healShown, spec.statusText,
                anyCrit, spec.dotSeconds > 0);
        plugin.vfx().showPhapTuong(p, hero);
        plugin.tryMythicCast(p, spec.id);
        if (spec.dmgMult <= 0.0 && !spec.heal && ("buff".equals(spec.type) || "heal".equals(spec.type))) {
            if (plugin.hud() != null) plugin.hud().flashMessage(p, "§a✦ " + spec.label + " §7— " + spec.statusText, 1300L);
        }
        double totalBonus = SkillMath.totalBonus(rankBonus, weaponBonus);
        return String.format(Locale.ROOT,
                "§a✦ %s §7— %d mục tiêu · thưởng +%.0f%% · Mana -%d · hồi %.0fs",
                spec.label, targets.size(), totalBonus * 100.0, spec.mana, cooldownTotalMs(p, spec.slot) / 1000.0);
    }

    /** Sát thương một đòn chuẩn theo đặc tả (đồng thời chống boss cap, PvP modifier). */
    private double calcDamage(Player p, SkillSpecs.Spec spec, int rank, double rankBonus, double weaponBonus,
                              LivingEntity target, double mult) {
        boolean isBoss = plugin.isBoss(target);
        double maxHp = plugin.maxHealth(target);
        double basePct = percentFromConfig(spec.slot) * Math.max(0.0, spec.dmgMult);
        double floor = floorFromConfig(spec.slot) * Math.max(0.25, spec.dmgMult);
        double base = Math.max(floor, maxHp * basePct) * mult;
        // Vai trò: Tank / Support dùng hệ số khác nhau để không tạo 1 công thức chung
        String role = vn.tntd.rpg.HeroCatalog.roleCodeOf(spec.hero);
        if ("TANK".equals(role)) base *= 0.90;
        else if ("SUPPORT".equals(role)) base *= 0.95;
        else if ("DPS".equals(role)) base *= 1.05;
        // Tăng trưởng theo bậc (level): +3% mỗi bậc trên 1
        double levelScale = 1.0 + Math.max(0, rank - 1) * 0.03;
        double maxBonus = plugin.getConfig().getDouble("damage.max-bonus", SkillMath.MAX_BONUS);
        double totalBonus = Math.min(maxBonus, Math.max(0.0, rankBonus) + Math.max(0.0, weaponBonus));
            double dmg = base * levelScale * (1.0 + totalBonus);
        if (isBoss) {
            double bossCap = plugin.getConfig().getDouble("damage.boss-hit-cap", SkillMath.BOSS_HIT_CAP);
            dmg = Math.min(dmg, maxHp * bossCap);
        }
        if (target instanceof Player victim) {
            int ra = rank;
            int rb = 1;
            try { rb = plugin.rpg().get(victim).rank; } catch (Throwable ignored) { }
            dmg = SkillMath.applyPvp(dmg, ra, rb);
        }
        return dmg;
    }

    /** Gây sát thương 1 đợt cho danh sách mục tiêu (dùng cho liên kích/kênh), trả tổng sát thương. */
    private double dealWaveDamage(Player p, SkillSpecs.Spec spec, int rank, double rankBonus, double weaponBonus,
                                  List<LivingEntity> targets, Vector dir, boolean applyStatus) {
        double total = 0.0;
        // Mỗi nhịp của liên kích có hệ số chia để tổng DPS không phá vỡ cân bằng
        double perHitMult = spec.hits > 1 ? Math.max(0.22, 1.0 / Math.sqrt(spec.hits)) : 1.0;
        if ("hundred_fists".equals(spec.shape)) perHitMult = 0.62; // Ult bùng nổ cao nhất (12 nhịp)
        for (LivingEntity target : targets) {
            if (target == null || target.isDead() || !isHostileMonster(target, p)) continue;
            double dmg = calcDamage(p, spec, rank, rankBonus, weaponBonus, target, perHitMult);
            if (!Double.isFinite(dmg) || dmg <= 0.0) continue;
            target.damage(dmg, p);
            total += dmg;
            plugin.recordTarget(p, target);
            if (applyStatus) applyStatusOnMonster(p, spec, target, dir);
        }
        return total;
    }

    // ===================== CHỌN MỤC TIÊU / CHỐNG FRIENDLY-FIRE =====================

    /** Chống friendly-fire: sát thương chỉ áp lên quái/boss, không bao giờ lên Player khác (trừ vùng PvP hợp lệ). */
    public boolean isHostileMonster(LivingEntity le, Player caster) {
        if (le == null || le.equals(caster) || le.isDead()) return false;
        if (le instanceof Player other) {
            // PvP: chỉ hợp lệ khi đang ở thế giới world (không phải hub an toàn), không cùng tổ đội/đồng minh,
            // và chênh lệch bậc <= 2 (luật PhongRpg). Mặc định an toàn: không đánh người chơi.
            try {
                var wg = Bukkit.getPluginManager().getPlugin("WorldGuard");
                if (caster.getWorld() != null && "world_hub".equals(caster.getWorld().getName())) return false;
                if (caster.getScoreboardTags().contains("pvp_enabled") && other.getScoreboardTags().contains("pvp_enabled")) {
                    int ra = plugin.rpg().get(caster).rank;
                    int rb = plugin.rpg().get(other).rank;
                    if (Math.abs(ra - rb) <= 2 && other.getGameMode() == org.bukkit.GameMode.SURVIVAL) return true;
                }
            } catch (Throwable ignored) { }
            return false;
        }
        if (le instanceof ArmorStand) return false;
        String tn = le.getType().name();
        if (tn.contains("DISPLAY") || tn.equals("ITEM") || tn.equals("EXPERIENCE_ORB") || tn.equals("VILLAGER")
                || tn.equals("WANDERING_TRADER")) return false;
        if (le.hasMetadata("phong_npc") || le.hasMetadata("phong_illusion")) return false;
        if (le.hasMetadata("phong_boss") || le.getScoreboardTags().contains("PhongBoss")) return true;
        if (le instanceof Tameable t && t.getOwner() != null) return false; // thú cưng của người chơi
        if (le instanceof Projectile) return false;
        // Paper 1.16.5 compile classpath lacks Enemy interface? Use Boss/Monster/Slime interfaces + name fallback
        if (le instanceof org.bukkit.entity.Monster) return true;
        if (le instanceof org.bukkit.entity.Slime) return true;
        if (le instanceof org.bukkit.entity.Ghast) return true;
        if (le instanceof org.bukkit.entity.EnderDragon) return true;
        if (le instanceof org.bukkit.entity.Wither) return true;
        if (le instanceof org.bukkit.entity.Phantom) return true;
        if (le instanceof org.bukkit.entity.MagmaCube) return true;
        if (le instanceof org.bukkit.entity.Shulker) return true;
        if (le instanceof org.bukkit.entity.Guardian) return true;
        if (le instanceof org.bukkit.entity.Hoglin) return true;
        if (le instanceof org.bukkit.entity.Zoglin) return true;
        if (le instanceof org.bukkit.entity.Piglin) return true;
        if (le instanceof org.bukkit.entity.PiglinBrute) return true;
        if (le instanceof org.bukkit.entity.Ravager) return true;
        if (le instanceof org.bukkit.entity.Vex) return true;
        if (le instanceof org.bukkit.entity.Evoker) return true;
        if (le instanceof org.bukkit.entity.Vindicator) return true;
        if (le instanceof org.bukkit.entity.Pillager) return true;
        if (le instanceof org.bukkit.entity.WitherSkeleton) return true;
        if (le instanceof org.bukkit.entity.Stray) return true;
        if (le instanceof org.bukkit.entity.Husk) return true;
        if (le instanceof org.bukkit.entity.Drowned) return true;
        return false;
    }

    private LivingEntity findPrimaryMonster(Player p, Location origin, Vector dir, double range) {
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;
        double r2 = range * range;
        for (Entity e : p.getWorld().getNearbyEntities(origin, range, range + 2, range)) {
            if (!(e instanceof LivingEntity le) || !isHostileMonster(le, p)) continue;
            Location tl = le.getLocation();
            double d2 = tl.distanceSquared(origin);
            if (d2 > r2) continue;
            Vector to = tl.toVector().subtract(origin.toVector());
            to.setY(0);
            double dot = to.lengthSquared() < 0.01 ? 1.0 : to.normalize().dot(dir);
            if (dot < -0.15) continue; // ưu tiên phía trước người chơi (trừ khi quá gần)
            double score = d2 * (1.55 - Math.max(-0.2, Math.min(1.0, dot)));
            if (score < bestScore) { bestScore = score; best = le; }
        }
        return best;
    }

    private List<LivingEntity> findHostileMonsters(Player p, Location center, double radius, int maxTargets) {
        List<LivingEntity> out = new ArrayList<>();
        if (center == null || center.getWorld() == null) return out;
        double r2 = radius * radius;
        for (Entity e : center.getWorld().getNearbyEntities(center, radius, Math.max(3.0, radius * 0.75), radius)) {
            if (!(e instanceof LivingEntity le) || !isHostileMonster(le, p)) continue;
            try {
                double dx = le.getLocation().getX() - center.getX();
                double dz = le.getLocation().getZ() - center.getZ();
                if (dx * dx + dz * dz <= r2) out.add(le);
            } catch (Throwable ignored) { }
            if (out.size() >= maxTargets) break;
        }
        return out;
    }

    private List<Player> findNearbyAllies(Player caster, double radius, int maxAllies) {
        List<Player> out = new ArrayList<>();
        if (radius <= 0) { out.add(caster); return out; }
        double r2 = radius * radius;
        for (Player pl : caster.getWorld().getPlayers()) {
            if (pl.isDead() || !pl.isOnline()) continue;
            if (pl.getGameMode() == org.bukkit.GameMode.SPECTATOR) continue;
            try {
                if (pl.equals(caster) || pl.getLocation().distanceSquared(caster.getLocation()) <= r2) out.add(pl);
            } catch (Throwable ignored) { }
            if (out.size() >= maxAllies) break;
        }
        if (out.isEmpty()) out.add(caster);
        return out;
    }

    private boolean isInSafeZone(Player p) {
        try {
            // Thành trì Đại Sảnh world_hub là vùng an toàn: không thi triển chiêu gây sát thương.
            return p.getWorld() != null && "world_hub".equals(p.getWorld().getName());
        } catch (Throwable ignored) { }
        return false;
    }

    // ===================== TRẠNG THÁI TRÊN QUÁI =====================

    private void applyStatusOnMonster(Player caster, SkillSpecs.Spec spec, LivingEntity target, Vector dir) {
        if (target == null || target.isDead()) return;
        String shape = spec.shape == null ? "" : spec.shape;
        try {
            // Đẩy lùi nhẹ với chiêu chém / đấm / đập đất
            if ("slash".equals(shape) || "punch_flurry".equals(shape) || "earthquake".equals(shape)
                    || "hex_shockwave".equals(shape) || "palm_mountain".equals(shape)
                    || "hound_bite".equals(shape) || "hound_pounce".equals(shape)) {
                Vector push = target.getLocation().toVector().subtract(caster.getLocation().toVector());
                push.setY(0);
                if (push.lengthSquared() > 0.01) push.normalize();
                push.setY(0.28);
                double power = "punch_flurry".equals(shape) ? 0.9 : "palm_mountain".equals(shape) ? 0.45 : 0.5;
                target.setVelocity(push.multiply(power));
            }
            // Hệ lửa: thiêu trực tiếp
            if (shape.contains("fire") || shape.contains("flame") || shape.contains("lava") || shape.contains("meteor")
                    || shape.contains("burn")) {
                int ticks = "lava_erupt".equals(shape) ? 60 : "fire_sea".equals(shape) || "fire_storm".equals(shape) ? 80 : 40;
                target.setFireTicks(Math.max(target.getFireTicks(), ticks));
            }
            // Khống chế / làm chậm / choáng theo từng dạng chiêu
            switch (shape) {
                case "earthquake": effect(target, "SLOW", 40, 0); break;
                case "golden_ring": effect(target, "SLOW", 60, 1); effect(target, "WEAKNESS", 60, 0); break;
                case "palm_mountain":
                    effect(target, "SLOW", 36, 4); effect(target, "JUMP", 36, 128); effect(target, "SLOW_DIGGING", 36, 2); break;
                case "hex_shockwave": effect(target, "SLOW", 20, 4); effect(target, "SLOW_DIGGING", 20, 2); break;
                case "roar":
                    effect(target, "SLOW", 80, 0); effect(target, "WEAKNESS", 80, 0);
                    if (dir != null) {
                        Vector pull = caster.getLocation().toVector().subtract(target.getLocation().toVector());
                        pull.setY(0);
                        if (pull.lengthSquared() > 0.01) target.setVelocity(pull.normalize().multiply(0.55).setY(0.2));
                    }
                    break;
                case "bone_fan": effect(target, "SLOW", 40, 0); break;
                case "miasma": effect(target, "WEAKNESS", 80, 1); effect(target, "SLOW", 40, 0); break;
                case "meteor_rain": effect(target, "SLOW", 30, 1); break;
                case "buddha_statues":
                case "buddha_light":
                    effect(target, "WEAKNESS", 100, 1); effect(target, "SLOW", 60, 0); break;
                case "burn_mark": effect(target, "WEAKNESS", 100, 0); break;
                case "hound_bite": effect(target, "SLOW", 30, 1); break;
                case "hound_pounce": effect(target, "WEAKNESS", 60, 1); effect(target, "SLOW", 40, 2); break;
                case "hound_whirlwind": effect(target, "WEAKNESS", 60, 0); break;
                case "celestial_hound": effect(target, "WEAKNESS", 100, 1); break;
                case "gold_body":
                case "shield_orb":
                case "kasaya": break;
                default: break;
            }
            // Khống chế theo đặc tả dữ liệu có CC cap (chống lặp liên tục trên cùng mục tiêu)
            if (spec.ccSec > 0) {
                boolean allowed = allowCc(caster, target, spec, System.currentTimeMillis());
                if (allowed) {
                    int ccTicks = (int) Math.max(10, Math.round(spec.ccSec * 20));
                    effect(target, "SLOW", ccTicks + 20, 6);
                    effect(target, "SLOW_DIGGING", ccTicks + 20, 4);
                    effect(target, "JUMP", ccTicks + 20, 128);
                    effect(target, "WEAKNESS", ccTicks + 20, 1);
                    if (spec.pull) {
                        Vector pull = caster.getLocation().toVector().subtract(target.getLocation().toVector());
                        pull.setY(0);
                        if (pull.lengthSquared() > 0.01) target.setVelocity(pull.normalize().multiply(0.6).setY(0.25));
                    }
                    // Đánh dấu mục tiêu đang bị khống chế để HUD / báo cáo nhìn thấy
                    plugin.vfx().floatingText(caster, target.getLocation(), "§e⛓ Choáng " + String.format(Locale.ROOT, "%.1fs", spec.ccSec));
                }
            }
            // DOT theo đặc tả (Thiêu Đốt Huyết Mạch, Hút Hồn, Thiên Hỏa Luyện Đan, Đại Hỏa Thiêu Thiên, Ấn hỏa mới)
            if (spec.dotSeconds > 0 && spec.dotPercentPerSec > 0) {
                scheduleDot(caster, spec, target);
            }
            // Hồi máu khi Hút Hồn (50% sát thương thành HP)
            if ("soul_chain".equals(shape)) {
                double max = plugin.maxHealth(caster);
                caster.setHealth(Math.min(max, caster.getHealth() + max * 0.05));
            }
        } catch (Throwable ignored) { }
    }

    private void scheduleDot(Player caster, SkillSpecs.Spec spec, LivingEntity target) {
        final UUID targetId = target.getUniqueId();
        final double pct = spec.dotPercentPerSec;
        final int seconds = Math.max(1, spec.dotSeconds);
        for (int sec = 1; sec <= seconds; sec++) {
            final int tick = sec;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (!caster.isOnline()) return;
                Entity e = Bukkit.getEntity(targetId);
                if (!(e instanceof LivingEntity le) || le.isDead() || !isHostileMonster(le, caster)) return;
                double maxHp = plugin.maxHealth(le);
                double dmg = Math.max(1.0, maxHp * (pct / 100.0));
                if (plugin.isBoss(le)) dmg = Math.min(dmg, maxHp * plugin.getConfig().getDouble("damage.boss-hit-cap", 0.015) * 0.5);
                if (!Double.isFinite(dmg) || dmg <= 0) return;
                le.damage(dmg, caster);
                plugin.recordTarget(caster, le);
                plugin.vfx().floatingText(caster, le.getLocation(), "§5-" + String.format(Locale.ROOT, "%.1f", dmg) + " DOT");
                if (spec.dotSeconds > 0 && ("soul_chain".equals(spec.shape) || "burn_mark".equals(spec.shape))) {
                    double max = plugin.maxHealth(caster);
                    caster.setHealth(Math.min(max, caster.getHealth() + max * 0.025));
                }
            }, sec * 20L);
        }
    }

    private static void effect(LivingEntity target, String typeName, int ticks, int amp) {
        try {
            PotionEffectType t = PotionEffectType.getByName(typeName);
            if (t != null) target.addPotionEffect(new PotionEffect(t, Math.max(1, ticks), Math.max(0, amp), true, true));
        } catch (Throwable ignored) { }
    }

    // ===================== BUFF / HỒI MÁU / DI CHUYỂN =====================

    private void applyUtilityEffects(Player p, String hero, SkillSpecs.Spec spec, int rank) {
        if (p == null || spec == null) return;
        String shape = spec.shape == null ? "" : spec.shape;
        double maxHp = plugin.maxHealth(p);
        try {
            // Chiêu vận động/di chuyển cho 19 tướng mới (lướt theo hướng nhìn)
            if (spec.dash && shape != null && !shape.equals("cloud") && !shape.equals("dash_back")) {
                Vector dashDir = p.getLocation().getDirection();
                dashDir.setY(0);
                if (dashDir.lengthSquared() > 0.001) {
                    dashDir.normalize();
                    double dist = Math.max(4.0, Math.min(8.0, spec.range > 0 ? spec.range : 6.0));
                    Location dest = p.getLocation().clone().add(dashDir.multiply(dist));
                    try {
                        if (dest.getBlock().isPassable() && dest.clone().add(0, 1, 0).getBlock().isPassable()) {
                            dest.setYaw(p.getLocation().getYaw());
                            dest.setPitch(p.getLocation().getPitch());
                            p.teleport(dest);
                        }
                    } catch (Throwable ignored) { }
                }
            }
            // ===== Hiệu ứng dữ liệu mở rộng cho 19 tướng mới (khiên, DR, hồi HP/Mana, hoán HP↔Mana, tốc) =====
            if (spec.healPct > 0 || spec.shieldPct > 0 || spec.drPct > 0 || spec.manaRestorePct > 0
                    || spec.hpToManaPct > 0 || spec.manaToHpPct > 0 || spec.speedPct > 0 || spec.cleanse) {
                double radius = Math.max(6, spec.radius > 0 ? spec.radius : spec.range > 0 ? spec.range : 8);
                if (spec.hpToManaPct > 0 || spec.manaToHpPct > 0) {
                    // Dao Trì Kim Mẫu: hoán HP → Mana rồi Mana → HP đồng đội, giới hạn an toàn tránh tự sát
                    double hpPool = Math.max(0, p.getHealth() - 2.0);
                    double manaGain = hpPool * spec.hpToManaPct;
                    if (manaGain > 0) {
                        p.setHealth(Math.max(1.0, p.getHealth() - hpPool * spec.hpToManaPct));
                        if (plugin.mana() != null) plugin.mana().restore(p, manaGain);
                    }
                    double manaToHp = Math.min(plugin.mana() == null ? 0 : plugin.mana().current(p), maxHp * spec.manaToHpPct);
                    if (manaToHp > 0) {
                        int allies = 0;
                        List<Player> team = findNearbyAllies(p, radius, 8);
                        for (Player ally : team) {
                            if (tryHealCapped(ally, manaToHp / Math.max(1, team.size())) > 0) allies++;
                        }
                        if (allies > 0 && plugin.mana() != null) plugin.mana().spend(p, (int) Math.min(manaToHp, plugin.mana().current(p)));
                    }
                }
                for (Player ally : findNearbyAllies(p, spec.healPct > 0 || spec.shieldPct > 0 || spec.drPct > 0 ? radius : 0, 10)) {
                    if (spec.healPct > 0) tryHealCapped(ally, maxHp * spec.healPct);
                    if (spec.cleanse) cleanse(ally);
                    if (spec.shieldPct > 0) effect(ally, "ABSORPTION", (int) Math.max(60, Math.round(spec.buffSec * 20 > 0 ? spec.buffSec * 20 : 120)), 3);
                    if (spec.drPct > 0) effect(ally, "DAMAGE_RESISTANCE", (int) Math.max(80, Math.round((spec.buffSec > 0 ? spec.buffSec : 5) * 20)), 1);
                    if (spec.speedPct > 0) effect(ally, "SPEED", (int) Math.max(60, Math.round((spec.buffSec > 0 ? spec.buffSec : 4) * 20)), 1);
                    if (spec.manaRestorePct > 0 && plugin.mana() != null && !ally.equals(p)) {
                        plugin.mana().restore(ally, plugin.mana().maxMana(ally) * spec.manaRestorePct);
                    }
                }
                if (spec.manaRestorePct > 0 && plugin.mana() != null) {
                    plugin.mana().restore(p, plugin.mana().maxMana(p) * spec.manaRestorePct);
                }
            }
            // ===== Các chiêu gốc =====
            switch (shape) {
                case "cloud": {
                    // Cân Đẩu Vân: lao 6m theo hướng nhìn an toàn + tốc +25% 3s
                    Vector dir = p.getLocation().getDirection();
                    dir.setY(0);
                    if (dir.lengthSquared() > 0.001) {
                        dir.normalize();
                        Location dest = p.getLocation().clone().add(dir.multiply(6.0));
                        // Chỉ dịch chuyển nếu điểm đến không nằm trong khối đặc
                        try {
                            if (dest.getBlock().isPassable() && dest.clone().add(0, 1, 0).getBlock().isPassable()) {
                                dest.setYaw(p.getLocation().getYaw());
                                dest.setPitch(p.getLocation().getPitch());
                                p.teleport(dest);
                            }
                        } catch (Throwable ignored) { }
                    }
                    effect(p, "SPEED", 60, 1);
                    effect(p, "JUMP", 60, 0);
                    break;
                }
                case "dash_back": {
                    Vector back = p.getLocation().getDirection();
                    back.setY(0);
                    if (back.lengthSquared() > 0.001) {
                        back.normalize().multiply(-4.0);
                        Location dest = p.getLocation().clone().add(back);
                        try {
                            if (dest.getBlock().isPassable() && dest.clone().add(0, 1, 0).getBlock().isPassable()) {
                                dest.setYaw(p.getLocation().getYaw());
                                dest.setPitch(p.getLocation().getPitch());
                                p.teleport(dest);
                            }
                        } catch (Throwable ignored) { }
                    }
                    effect(p, "SPEED", 80, 1);
                    break;
                }
                case "heal_aura": {
                    // Ăn No Hồi Sức: hồi dần 18% HP trong 3s, giảm 15% sát thương nhận
                    for (int i = 1; i <= 3; i++) {
                        final int step = i;
                        Bukkit.getScheduler().runTaskLater(plugin, () -> {
                            if (!p.isOnline()) return;
                            double max = plugin.maxHealth(p);
                            p.setHealth(Math.min(max, p.getHealth() + max * 0.06));
                            if (step == 3) effect(p, "DAMAGE_RESISTANCE", 60, 0);
                        }, i * 20L);
                    }
                    break;
                }
                case "shield_orb": {
                    effect(p, "ABSORPTION", 100, 2);
                    effect(p, "DAMAGE_RESISTANCE", 100, 0);
                    // Hồi 1% Mana mỗi giây trong 5s
                    for (int i = 1; i <= 5; i++) {
                        Bukkit.getScheduler().runTaskLater(plugin, () -> {
                            if (p.isOnline() && plugin.mana() != null) plugin.mana().restore(p, plugin.mana().maxMana(p) * 0.01);
                        }, i * 20L);
                    }
                    break;
                }
                case "gold_body": {
                    effect(p, "DAMAGE_RESISTANCE", 80, 3); // -40%+ gần -45%
                    effect(p, "FIRE_RESISTANCE", 80, 0);
                    break;
                }
                case "giant_transform": {
                    effect(p, "INCREASE_DAMAGE", 120, 0);
                    effect(p, "DAMAGE_RESISTANCE", 120, 1);
                    effect(p, "FIRE_RESISTANCE", 120, 0);
                    break;
                }
                case "clone": {
                    effect(p, "SPEED", 100, 1);
                    spawnIllusions(p, 2, 5);
                    break;
                }
                case "kasaya": {
                    for (Player ally : findNearbyAllies(p, Math.max(8, spec.radius > 0 ? spec.radius : 11), 6)) {
                        effect(ally, "ABSORPTION", 100, 3); // ~12 HP + resistance
                        effect(ally, "DAMAGE_RESISTANCE", 100, 1);
                        effect(ally, "FIRE_RESISTANCE", 100, 0);
                    }
                    break;
                }
                case "melody":
                case "healing_script": {
                    healNearestAlly(p, shape.equals("melody") ? 0.20 : 0.22, Math.max(6, spec.range));
                    break;
                }
                case "celestial_col": {
                    for (Player ally : findNearbyAllies(p, Math.max(8, spec.radius), 10)) {
                        healPlayer(ally, 0.35);
                        cleanse(ally);
                        effect(ally, "ABSORPTION", 80, 2);
                        effect(ally, "DAMAGE_RESISTANCE", 60, 1);
                    }
                    break;
                }
                case "buddha_light": {
                    for (Player ally : findNearbyAllies(p, Math.max(8, spec.radius), 10)) {
                        healPlayer(ally, 0.30);
                        cleanse(ally);
                    }
                    break;
                }
                case "buddha_statues": {
                    for (Player ally : findNearbyAllies(p, Math.max(10, spec.radius), 10)) {
                        healPlayer(ally, 0.20);
                        cleanse(ally);
                    }
                    break;
                }
                default:
                    break;
            }
        } catch (Throwable ignored) { }
    }

    /** Heal đồng đội trong vùng cho các chiêu AoE hồi máu (Phù Dung, Hoa Vũ) — trả về số HP lớn nhất đã hồi để hiện số bay. */
    private double applyHealOnAllies(Player p, String hero, SkillSpecs.Spec spec) {
        double maxHealed = 0;
        try {
            String shape = spec.shape == null ? "" : spec.shape;
            if ("petal".equals(shape)) {
                for (Player ally : findNearbyAllies(p, Math.max(4, spec.radius), 6)) {
                    maxHealed = Math.max(maxHealed, healPlayer(ally, 0.02));
                }
            } else if ("flower_ring".equals(shape)) {
                for (Player ally : findNearbyAllies(p, Math.max(6, spec.radius), 6)) {
                    effect(ally, "DAMAGE_RESISTANCE", 60, 0);
                    maxHealed = Math.max(maxHealed, healPlayer(ally, 0.02));
                }
            } else if ("halo".equals(shape)) {
                maxHealed = Math.max(maxHealed, healPlayer(p, 0.03));
            }
        } catch (Throwable ignored) { }
        return maxHealed;
    }

    private void healNearestAlly(Player p, double pct, double radius) {
        Player best = p;
        double bestD = Double.MAX_VALUE;
        for (Player pl : findNearbyAllies(p, radius, 8)) {
            if (pl.equals(p)) continue;
            double d = pl.getLocation().distanceSquared(p.getLocation());
            if (d < bestD) { bestD = d; best = pl; }
        }
        double healed = healPlayer(best, pct);
        cleanse(best);
        if (healed > 0 && !best.equals(p)) {
            plugin.vfx().floatingText(p, best.getLocation(), "§a+" + String.format(Locale.ROOT, "%.0f", healed) + " HP");
        }
    }

    private double healPlayer(Player target, double pct) {
        if (target == null || !target.isOnline() || target.isDead()) return 0;
        double max = plugin.maxHealth(target);
        return tryHealCapped(target, max * pct);
    }

    /** Hồi máu có giới hạn chống hồi vô hạn: tối đa 25% HP tối đa mỗi 10 giây cho mỗi người chơi. */
    private double tryHealCapped(Player target, double amount) {
        if (target == null || !target.isOnline() || target.isDead() || amount <= 0) return 0;
        long now = System.currentTimeMillis();
        double max = plugin.maxHealth(target);
        double[] budget = healBudget.computeIfAbsent(target.getUniqueId(), k -> new double[]{now, 0.0});
        if (now - budget[0] >= 10_000L) {
            budget[0] = now;
            budget[1] = 0.0;
        }
        double cap = max * 0.25;
        double allowed = Math.max(0.0, cap - budget[1]);
        if (allowed <= 0.01) {
            // Vẫn cho hồi tối thiểu 1 HP nếu chưa kẹc máu tối đa và đang nguy kịch (tránh khóa cứng sinh tồn)
            if (target.getHealth() > max * 0.15) return 0;
            allowed = Math.max(0.0, Math.min(amount, 1.0));
        }
        double before = target.getHealth();
        double after = Math.min(max, before + Math.min(amount, allowed));
        if (after <= before) return 0;
        target.setHealth(after);
        double healed = after - before;
        budget[1] += healed;
        return healed;
    }

    private static void cleanse(Player target) {
        if (target == null) return;
        try {
            target.setFireTicks(0);
            for (String name : new String[]{"POISON", "WITHER", "SLOW", "WEAKNESS", "SLOW_DIGGING", "BLINDNESS", "CONFUSION"}) {
                PotionEffectType t = PotionEffectType.getByName(name);
                if (t != null) target.removePotionEffect(t);
            }
        } catch (Throwable ignored) { }
    }

    private void spawnIllusions(Player p, int count, int seconds) {
        try {
            for (int i = 0; i < count; i++) {
                Location loc = p.getLocation().clone().add((i == 0 ? 1.2 : -1.2), 0, 0.6);
                ArmorStand stand = p.getWorld().spawn(loc, ArmorStand.class);
                stand.setVisible(false);
                stand.setGravity(false);
                stand.setMarker(true);
                stand.addScoreboardTag("PhongIllusion");
                stand.setMetadata("phong_illusion", new org.bukkit.metadata.FixedMetadataValue(plugin, p.getUniqueId().toString()));
                // Hiện ảo ảnh bằng ItemDisplay mờ bên cạnh
                plugin.vfx().floatingText(p, loc.add(0, 1.0, 0), "§dPhân Thân Ảo Ảnh");
                Bukkit.getScheduler().runTaskLater(plugin, () -> { try { stand.remove(); } catch (Throwable ignored) { } }, seconds * 20L);
            }
        } catch (Throwable ignored) { }
    }

    /** Báo PhongGuard miễn trừ di chuyển kỹ năng (metadata phong_skill_move) — không tắt kiểm tra GrimAC. */
    private void notifyGuardExempt(Player p) {
        try {
            var guard = Bukkit.getPluginManager().getPlugin("PhongGuard");
            if (guard != null) guard.getClass().getMethod("exemptSkillMovement", Player.class).invoke(guard, p);
        } catch (Throwable ignored) { }
    }

    public void clearPlayer(UUID uuid) {
        cooldowns.remove(uuid);
        healBudget.remove(uuid);
        ccLastApplied.remove(uuid);
        ccCount.remove(uuid);
        ccWindowStart.remove(uuid);
        activeChannels.remove(uuid);
    }

    /** Kiểm tra giới hạn khống chế lặp (CC cap) trên một mục tiêu — trả true nếu được phép khống chế. */
    public boolean allowCc(Player caster, LivingEntity target, SkillSpecs.Spec spec, long now) {
        if (spec.ccSec <= 0 || target == null || caster == null) return false;
        UUID cid = caster.getUniqueId();
        UUID tid = target.getUniqueId();
        Map<UUID, Long> lastMap = ccLastApplied.computeIfAbsent(cid, k -> new java.util.concurrent.ConcurrentHashMap<>());
        Map<UUID, Integer> cntMap = ccCount.computeIfAbsent(cid, k -> new java.util.concurrent.ConcurrentHashMap<>());
        Map<UUID, Long> winMap = ccWindowStart.computeIfAbsent(cid, k -> new java.util.concurrent.ConcurrentHashMap<>());
        int windowSec = spec.ccCapWindowSec > 0 ? spec.ccCapWindowSec : 4;
        long windowMs = windowSec * 1000L;
        Long prev = lastMap.get(tid);
        if (prev != null && now - prev < windowMs) {
            // Đã khống chế mục tiêu này trong cửa sổ: không cộng dồn liên tục
            return false;
        }
        Long win0 = winMap.get(tid);
        if (win0 == null || now - win0 > windowMs * 2) {
            winMap.put(tid, now);
            cntMap.put(tid, 1);
        } else {
            cntMap.merge(tid, 1, Integer::sum);
            if (cntMap.getOrDefault(tid, 0) > 3) return false;
        }
        lastMap.put(tid, now);
        return true;
    }
}
