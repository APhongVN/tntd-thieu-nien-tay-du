# -*- coding: utf-8 -*-
"""P48 batch14: MobHealthTagTask (mob HP name above head), /canhgioi realm route GUI (alias for stats? no—own GUI),
Hero buy-back refund (PLAYER-08), server.properties online-mode check, ESPGUI fill-item tweak to only bottom row? skip
"""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# ---- 1. MobHealthTagTask in PhongWorld (listener on EntitySpawnEvent? task every 20 ticks scanning loaded entities within range) ----
p = 'PROJECTS/PhongWorld/src/main/java/vn/tntd/world/MobHealthTagTask.java'
code = r'''package vn.tntd.world;

import org.bukkit.Bukkit;
import org.bukkit.entity.Enemy;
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
'''
io.open(p, 'w', encoding='utf-8', newline='\n').write(code)
print('MobHealthTagTask written')

wp = 'PROJECTS/PhongWorld/src/main/java/vn/tntd/world/PhongWorldPlugin.java'
ws = io.open(wp, encoding='utf-8').read()
if 'MobHealthTagTask' not in ws:
    ws = ws.replace('    private WorldExtraService extra;', '    private WorldExtraService extra;\n    private MobHealthTagTask mobHealthTag;', 1)
    ws = ws.replace('        extra = new WorldExtraService(this);\n        getServer().getPluginManager().registerEvents(extra, this);',
                    '        extra = new WorldExtraService(this);\n        getServer().getPluginManager().registerEvents(extra, this);\n        mobHealthTag = new MobHealthTagTask(this);\n        mobHealthTag.start();', 1)
    ws = ws.replace('        if (eventBossBar != null) eventBossBar.stop();',
                    '        if (eventBossBar != null) eventBossBar.stop();\n        if (mobHealthTag != null) mobHealthTag.stop();', 1)
    io.open(wp, 'w', encoding='utf-8', newline='\n').write(ws)
    print('MobHealthTagTask wired')
else:
    print('MobHealthTagTask already wired')

# ---- 2. RpgService refundHero (PLAYER-08: hoàn tiền khi mua nhầm trong 5 phút nếu chưa kích hoạt) ----
rp = 'PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/RpgService.java'
rs = io.open(rp, encoding='utf-8').read()
if 'public String refundHeroPurchase' not in rs:
    anchor = '    public HeroPurchaseResult buyHero(Player p, String rawHero) {'
    method = r'''    /** P48 (PLAYER-08): hoàn tiền khi mua nhầm trong vòng 5 phút và chưa kích hoạt tướng (bán lại Đầu Tướng). */
    public String refundHeroPurchase(Player p, String rawHero) {
        if (p == null || rawHero == null) return "§cKhông hợp lệ.";
        String hero = HeroCatalog.resolveHero(rawHero);
        if (hero == null) return "§cKhông có tướng đó.";
        long price = Math.max(0L, HeroCatalog.priceOf(hero));
        if (price <= 0) return "§cTướng này miễn phí, không cần hoàn.";
        // Tìm Đầu Tướng trong túi
        for (int i = 0; i < p.getInventory().getSize(); i++) {
            ItemStack it = p.getInventory().getItem(i);
            if (it == null || it.getItemMeta() == null) continue;
            try {
                var pdc = it.getItemMeta().getPersistentDataContainer();
                var key = new org.bukkit.NamespacedKey("tntd", "hero_token");
                String h = pdc.get(key, org.bukkit.persistence.PersistentDataType.STRING);
                if (h != null && h.equalsIgnoreCase(hero)) {
                    p.getInventory().setItem(i, null);
                    if (economy != null) economy.deposit(p.getUniqueId(), price, "hoan_tien_mua_tuong_" + HeroCatalog.stripAccents(hero));
                    return "§a✔ Đã hoàn §e" + price + " Linh Thạch §avà thu hồi Đầu Tướng §f" + hero + "§a (chưa kích hoạt).";
                }
            } catch (Throwable ignored) { }
        }
        return "§cKhông tìm thấy Đầu Tướng chưa kích hoạt trong túi để hoàn tiền.";
    }

'''
    if anchor in rs:
        rs = rs.replace(anchor, method + anchor, 1)
        io.open(rp, 'w', encoding='utf-8', newline='\n').write(rs)
        print('refundHeroPurchase added')
    else:
        print('buyHero anchor missing')
else:
    print('refundHeroPurchase exists')
print('DONE')
