package vn.tntd.skills;

import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitTask;
import vn.aphongvn.phong.api.PlatformAdapter;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Nội tại 10 tướng (mọi giá trị đọc từ config):
 * Tôn Ngộ Không 10% né; Trư Bát Giới +4 máu tối đa; Thái Thượng Lão Quân -10% hồi chiêu;
 * Dương Ngọc Hoàn hồi 1 máu đồng minh gần mỗi 5 s; Phi Thiên miễn sát thương rơi;
 * Hàng Ma +10% sát thương lên undead; Như Lai -10% sát thương nhận;
 * Bạch Cốt Phu Nhân 5% hút máu; Lục Nhĩ Mĩ Hầu +15% tốc độ 3 s sau khi bị đánh;
 * Đường Tam Tạng +10% XP cho đồng minh gần, không bao giờ cho chính mình.
 */
public final class PassiveService implements Listener {

    private final PhongSkillsPlugin plugin;
    private final PlatformAdapter adapter;
    private final ConcurrentHashMap<UUID, Long> speedBuffUntil = new ConcurrentHashMap<>();
    private BukkitTask healTask;

    public PassiveService(PhongSkillsPlugin plugin, PlatformAdapter adapter) {
        this.plugin = plugin;
        this.adapter = adapter;
    }

    public void start() {
        int interval = Math.max(20, plugin.getConfig().getInt("passives.duong-ngoc-hoan.heal-interval-seconds", 5) * 20);
        healTask = Bukkit.getScheduler().runTaskTimer(plugin, this::tickDuongNgocHoan, interval, interval);
    }

    public void stop() {
        if (healTask != null) healTask.cancel();
        speedBuffUntil.clear();
    }

    private String heroOf(Player p) {
        try {
            return plugin.rpg().get(p).hero;
        } catch (Throwable t) {
            return "";
        }
    }

    // ===================== A. SÁT THƯƠNG GÂY RA (tấn công) =====================

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onAttack(EntityDamageByEntityEvent e) {
        Player attacker = resolvePlayer(e.getDamager());
        if (attacker == null) return;
        String hero = heroOf(attacker);
        if (hero.equals("Hàng Ma") && isUndead(e.getEntity())) {
            double bonus = plugin.getConfig().getDouble("passives.hang-ma.undead-bonus", 0.10);
            e.setDamage(e.getDamage() * (1.0 + bonus));
        }
        if (hero.equals("Hạo Thiên Khuyển") && e.getEntity() instanceof org.bukkit.entity.Monster) {
            double bonus = plugin.getConfig().getDouble("passives.hao-thien-khuyen.monster-bonus", 0.08);
            e.setDamage(e.getDamage() * (1.0 + bonus));
        }
        try {
            if (plugin.core() != null && plugin.core().sects() != null) {
                if (e.getEntity() instanceof org.bukkit.entity.Player) {
                    e.setDamage(e.getDamage() * plugin.core().sects().pvpDamageMultiplier(attacker));
                } else if (e.getEntity() instanceof org.bukkit.entity.Monster || e.getEntity() instanceof org.bukkit.entity.Boss) {
                    e.setDamage(e.getDamage() * plugin.core().sects().bossDamageMultiplier(attacker));
                }
            }
        } catch (Throwable ignored) { }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onAttackLifesteal(EntityDamageByEntityEvent e) {
        Player attacker = resolvePlayer(e.getDamager());
        if (attacker == null) return;
        if (!heroOf(attacker).equals("Bạch Cốt Phu Nhân")) return;
        double ratio = plugin.getConfig().getDouble("passives.bach-cot-phu-nhan.lifesteal", 0.05);
        double heal = e.getFinalDamage() * ratio;
        healPlayer(attacker, heal);
    }

    // ===================== B. NHẬN SÁT THƯƠNG =====================

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamaged(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        String hero = heroOf(p);

        // Phi Thiên: miễn sát thương rơi
        if (e.getCause() == EntityDamageEvent.DamageCause.FALL && hero.equals("Phi Thiên")) {
            e.setCancelled(true);
            return;
        }
        // Như Lai: -10% sát thương nhận
        if (hero.equals("Như Lai") && !e.isCancelled()) {
            double reduction = plugin.getConfig().getDouble("passives.nhu-lai.damage-reduction", 0.10);
            e.setDamage(e.getDamage() * (1.0 - reduction));
        }
        // Tôn Ngộ Không: 10% né (hủy đòn)
        if (hero.equals("Tôn Ngộ Không")) {
            double dodge = plugin.getConfig().getDouble("passives.ton-ngo-khong.dodge", 0.10);
            if (Math.random() < dodge) {
                e.setCancelled(true);
                adapter.sendMessage(p, vn.aphongvn.phong.api.TextStyle.legacy("§b✦ Né đòn!"));
                return;
            }
        }
        // Lục Nhĩ Mĩ Hầu: +15% tốc độ 3 s sau khi bị đánh
        if (hero.equals("Lục Nhĩ Mĩ Hầu")) {
            double bonus = plugin.getConfig().getDouble("passives.luc-nhi-mi-hau.speed-buff", 0.15);
            int seconds = plugin.getConfig().getInt("passives.luc-nhi-mi-hau.speed-duration-seconds", 3);
            applySpeedBuff(p, bonus, seconds * 20L);
        }
    }

    private void applySpeedBuff(Player p, double bonus, long ticks) {
        try {
            adapter.setKeyedAttributeModifier(p, "movement_speed", "skill_speed_buff", bonus, 2);
            speedBuffUntil.put(p.getUniqueId(), System.currentTimeMillis() + ticks * 50L);
            try {
                var guard = Bukkit.getPluginManager().getPlugin("PhongGuard");
                if (guard != null) guard.getClass().getMethod("exemptSkillMovement", Player.class).invoke(guard, p);
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongSkills/src/main/java/vn/tntd/skills/PassiveService.java", ignored); }
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (!p.isOnline()) return;
                Long until = speedBuffUntil.get(p.getUniqueId());
                if (until != null && until <= System.currentTimeMillis()) {
                    adapter.removeKeyedAttributeModifier(p, "movement_speed", "skill_speed_buff");
                    speedBuffUntil.remove(p.getUniqueId());
                }
            }, ticks);
        } catch (Throwable t) {
            plugin.getLogger().warning("speed buff lỗi: " + t);
        }
    }

    // ===================== C. THUỘC TÍNH THEO TƯỚNG =====================

    public void applyHeroAttributes(Player p, String hero) {
        // Trư Bát Giới: +4 máu tối đa via keyed modifier
        adapter.removeKeyedAttributeModifier(p, "max_health", "hero_tru_hp");
        if ("Trư Bát Giới".equals(hero)) {
            double bonus = plugin.getConfig().getDouble("passives.tru-bat-gioi.max-health", 4.0);
            adapter.setKeyedAttributeModifier(p, "max_health", "hero_tru_hp", bonus, 0);
        }
    }

    public void clearHeroAttributes(Player p) {
        adapter.removeKeyedAttributeModifier(p, "max_health", "hero_tru_hp");
        adapter.removeKeyedAttributeModifier(p, "movement_speed", "skill_speed_buff");
        speedBuffUntil.remove(p.getUniqueId());
    }

    /** Thái Thượng Lão Quân: giảm 10% hồi chiêu (trả về hệ số nhân hồi chiêu). */
    public double cooldownMultiplier(Player p) {
        if (heroOf(p).equals("Thái Thượng Lão Quân")) {
            double red = plugin.getConfig().getDouble("passives.thai-thuong-lao-quan.cooldown-reduction", 0.10);
            return 1.0 - Math.min(0.9, red);
        }
        return 1.0;
    }

    /** Đường Tam Tạng: đồng minh gần (không phải chính mình) nhận +10% XP. */
    public double allyXpBonusFor(Player receiver) {
        double radius = plugin.getConfig().getDouble("passives.duong-tam-tang.radius", 10.0);
        double bonus = plugin.getConfig().getDouble("passives.duong-tam-tang.ally-xp-bonus", 0.10);
        Player support = null;
        for (Player other : receiver.getWorld().getPlayers()) {
            if (other.equals(receiver)) continue;
            if (!heroOf(other).equals("Đường Tam Tạng")) continue;
            try {
                if (other.getLocation().distanceSquared(receiver.getLocation()) <= radius * radius) {
                    support = other;
                    break;
                }
            } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongSkills/src/main/java/vn/tntd/skills/PassiveService.java", ignored); }
        }
        return support == null ? 0.0 : bonus;
    }

    // ===================== D. DƯƠNG NGỌC HOÀN =====================

    private void tickDuongNgocHoan() {
        double heal = plugin.getConfig().getDouble("passives.duong-ngoc-hoan.heal-nearby", 1.0);
        double radius = plugin.getConfig().getDouble("passives.duong-ngoc-hoan.radius", 8.0);
        for (Player caster : Bukkit.getOnlinePlayers()) {
            if (!"Dương Ngọc Hoàn".equals(heroOf(caster))) continue;
            for (Player ally : caster.getWorld().getPlayers()) {
                try {
                    if (ally.getLocation().distanceSquared(caster.getLocation()) <= radius * radius) {
                        if (ally.getHealth() < maxHealth(ally)) {
                            healPlayer(ally, heal);
                        }
                    }
                } catch (Throwable ignored) { vn.aphongvn.phong.api.Diag.debug("PhongSkills/src/main/java/vn/tntd/skills/PassiveService.java", ignored); }
            }
        }
    }

    private void healPlayer(Player p, double amount) {
        if (amount <= 0 || p.isDead()) return;
        double max = maxHealth(p);
        double next = Math.min(max, p.getHealth() + amount);
        // Không gây EntityRegainHealthEvent để tránh đệ quy/sát thương
        p.setHealth(Math.max(0.0, next));
    }

    private static double maxHealth(LivingEntity e) {
        return Compat.maxHealth(e);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        clearHeroAttributes(e.getPlayer());
    }

    private static boolean isUndead(org.bukkit.entity.Entity e) {
        if (e instanceof org.bukkit.entity.Zombie || e instanceof org.bukkit.entity.Skeleton
                || e instanceof org.bukkit.entity.Wither || e instanceof org.bukkit.entity.WitherSkeleton
                || e instanceof org.bukkit.entity.ZombieVillager || e instanceof org.bukkit.entity.Drowned
                || e instanceof org.bukkit.entity.Phantom || e instanceof org.bukkit.entity.Husk
                || e instanceof org.bukkit.entity.Stray || e instanceof org.bukkit.entity.SkeletonHorse
                || e instanceof org.bukkit.entity.ZombieHorse) {
            return true;
        }
        try {
            return e.getType().name().contains("ZOMBIE") || e.getType().name().contains("SKELETON")
                    || e.getType().name().contains("WITHER") || e.getType().name().contains("PHANTOM");
        } catch (Throwable t) {
            return false;
        }
    }

    private static Player resolvePlayer(org.bukkit.entity.Entity e) {
        if (e instanceof Player p) return p;
        if (e instanceof org.bukkit.entity.Projectile pr && pr.getShooter() instanceof Player p) return p;
        return null;
    }
}
