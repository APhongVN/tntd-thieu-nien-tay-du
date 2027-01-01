package vn.tntd.world;

import org.bukkit.Bukkit;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import vn.aphongvn.phong.api.TextStyle;

/**
 * MobHealthTagTask (P48) — hiển thị thanh máu + tên trên đầu quái (≤ 16 khối quanh người chơi, mỗi 15 tick).
 * Tránh ghi đè NPC (phong_npc) và Boss (phong_boss / đã có tên riêng).
 */
public final class MobHealthTagTask {

    private final PhongWorldPlugin plugin;
    private BukkitTask task;

    public MobHealthTagTask(PhongWorldPlugin plugin) { this.plugin = plugin; }

    public void start() {
        if (!plugin.getConfig().getBoolean("mob-health-tag.enabled", true)) return;
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 60L, 15L);
    }

    public void stop() { if (task != null) task.cancel(); }

    private void tick() {
        try {
            double range = plugin.getConfig().getDouble("mob-health-tag.range", 16.0);
            double rangeSq = range * range;
            for (Player p : Bukkit.getOnlinePlayers()) {
                for (org.bukkit.entity.Entity e : p.getNearbyEntities(range, range, range)) {
                    if (!(e instanceof LivingEntity le)) continue;
                    if (le instanceof Player) continue;
                    if (le.hasMetadata("phong_npc") || le.hasMetadata("NPC") || le.hasMetadata("phong_boss")) continue;
                    if (le.getScoreboardTags().contains("PhongNpc") || le.getScoreboardTags().contains("phong_npc_deco")) continue;
                    if (!(le instanceof org.bukkit.entity.Monster) && !(le instanceof org.bukkit.entity.Animals)) continue;
                    double max = 20.0;
                    double cur = Math.max(0.0, le.getHealth());
                    try {
                        var attr = le.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH);
                        if (attr != null) max = Math.max(1.0, attr.getValue());
                    } catch (Throwable ignored) { }
                    if (le.getLocation().distanceSquared(p.getLocation()) > rangeSq) continue;
                    int bars = Math.max(0, Math.min(10, (int) Math.round(cur / max * 10.0)));
                    StringBuilder bar = new StringBuilder();
                    for (int i = 0; i < 10; i++) bar.append(i < bars ? "§c❤" : "§8❤");
                    String name = (le.getCustomName() != null && !le.getCustomName().isBlank()) ? le.getCustomName() : prettyType(le);
                    le.setCustomName(name + " §7[" + bar + "§7] §f" + Math.round(cur) + "§8/§7" + Math.round(max));
                    if (!le.isCustomNameVisible()) le.setCustomNameVisible(true);
                }
            }
        } catch (Throwable ignored) { }
    }

    private static String prettyType(LivingEntity le) {
        String n = le.getType().name().replace('_', ' ').toLowerCase(java.util.Locale.ROOT);
        if (n.isEmpty()) return "§7Quái";
        return "§e" + Character.toUpperCase(n.charAt(0)) + n.substring(1);
    }
}
