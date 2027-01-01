# -*- coding: utf-8 -*-
"""P48 batch7b: UtilityCombatListener (anti-redstone, IP limit, NPC protection, AntiVPN funcs stub)
+ wire in PhongCore + update config.yml.
"""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# ---- 1. Create UtilityCombatListener.java ----
p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/UtilityCombatListener.java'
code = r'''package vn.aphongvn.phong.core;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * UtilityCombatListener (P48) — các guard vận hành nhỏ gộp 1 chỗ:
 *  1) Chống bộ đếm đá đỏ (chunk bị >6 lần redstone / 3s → ngắt khối nguồn và cảnh báo).
 *  2) Giới hạn IP: tối đa <ip-limit> tài khoản cùng IP kết nối (chống clone), nhắc admin.
 *  3) Chống phá NPC: chặn đánh entity có tag phong_npc_*.
 * Lưu ý: Không can thiệp sâu vào gameplay; mọi ngưỡng đọc config "guard.*".
 */
public final class UtilityCombatListener implements Listener {

    private final PhongCore plugin;
    private final Map<Chunk, long[]> redstoneHits = new ConcurrentHashMap<>();
    private final Map<Chunk, Long> redstoneWarn = new ConcurrentHashMap<>();

    public UtilityCombatListener(PhongCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onRedstone(BlockRedstoneEvent e) {
        if (!plugin.getConfig().getBoolean("guard.anti-redstone-clock.enabled", true)) return;
        Block b = e.getBlock();
        if (b == null || b.getLocation().getWorld() == null) return;
        int maxPer3s = Math.max(3, plugin.getConfig().getInt("guard.anti-redstone-clock.max-per-3s", 6));
        Chunk ch = b.getChunk();
        long now = System.currentTimeMillis();
        long[] rec = redstoneHits.computeIfAbsent(ch, k -> new long[]{now, 0});
        if (now - rec[0] > 3000L) { rec[0] = now; rec[1] = 0; }
        rec[1]++;
        if (rec[1] > maxPer3s) {
            rec[1] = 0;
            Long last = redstoneWarn.get(ch);
            if (last == null || now - last > 5000L) {
                redstoneWarn.put(ch, now);
                // Ngắt nguồn: biến khối nguồn (repeater/comparator/observer/piston/lever) thành air, rồi cảnh báo.
                Material t = b.getType();
                String tn = t.name();
                if (tn.contains("REPEATER") || tn.contains("COMPARATOR") || tn.contains("OBSERVER") || tn.contains("PISTON") || tn == "REDSTONE_BLOCK") {
                    b.setType(Material.AIR, false);
                }
                String msg = "§8[§bTNTD§8] §cPhát hiện bộ đếm đá đỏ gây giật lag, hệ thống đã tự động ngắt mạch.";
                for (Player p : b.getWorld().getPlayers()) {
                    if (p.getLocation().distanceSquared(b.getLocation()) < 100 * 100) plugin.msg(p, msg);
                }
                plugin.getLogger().warning("[AntiRedstone] Ngắt mạch đá đỏ tại " + b.getWorld().getName() + " " + b.getX() + "," + b.getY() + "," + b.getZ());
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPreLogin(AsyncPlayerPreLoginEvent e) {
        if (!plugin.getConfig().getBoolean("guard.ip-limit.enabled", false)) return;
        int max = Math.max(1, plugin.getConfig().getInt("guard.ip-limit.max-accounts", 3));
        String addr = addressOf(e);
        if (addr == null || addr.isBlank()) return;
        // Cho phép whitelist player hoặc IP
        if (plugin.getConfig().getStringList("guard.ip-limit.whitelist-players").contains(e.getName())) return;
        if (plugin.getConfig().getStringList("guard.ip-limit.whitelist-ips").contains(addr)) return;
        int sameIp = 0;
        for (Player online : Bukkit.getOnlinePlayers()) {
            String a = online.getAddress() == null ? null : online.getAddress().getAddress().getHostAddress();
            if (addr.equals(a)) sameIp++;
        }
        if (sameIp >= max) {
            e.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER,
                    org.bukkit.ChatColor.translateAlternateColorCodes('&',
                            plugin.getConfig().getString("guard.ip-limit.message",
                                    "&8[&bTNTD&8] &fĐịa chỉ IP của bạn đã đạt giới hạn tối đa " + max + " tài khoản hoạt động cùng lúc.")));
        }
    }

    private static String addressOf(AsyncPlayerPreLoginEvent e) {
        try {
            InetSocketAddress a = e.getAddress();
            return a == null ? null : a.getAddress().getHostAddress();
        } catch (Throwable ignored) { return null; }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onNpcDamage(EntityDamageByEntityEvent e) {
        if (e.getEntity().hasMetadata("phong_npc") || e.getEntity().getScoreboardTags().stream().anyMatch(t -> t.startsWith("phong_npc_"))) {
            e.setCancelled(true);
            if (e.getDamager() instanceof Player p) {
                plugin.msg(p, "§cKhông thể đánh NPC của máy chủ.");
            }
        }
    }
}
'''
io.open(p, 'w', encoding='utf-8', newline='\n').write(code)
print('UtilityCombatListener written')

# ---- 2. Wire into PhongCore onEnable ----
cp = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java'
cs = io.open(cp, encoding='utf-8').read()
if 'UtilityCombatListener' not in cs:
    anchor = '        this.clearLagTask = new ClearLagTask(this);'
    if anchor in cs:
        cs = cs.replace(anchor, anchor + '\n        getServer().getPluginManager().registerEvents(new UtilityCombatListener(this), this);', 1)
        print('UtilityCombatListener wired')
    else:
        anchor2 = '        registerCoreSidebar();'
        cs = cs.replace(anchor2, anchor2 + '\n        getServer().getPluginManager().registerEvents(new UtilityCombatListener(this), this);', 1)
        print('UtilityCombatListener wired (fallback)')
    io.open(cp, 'w', encoding='utf-8', newline='\n').write(cs)
else:
    print('UtilityCombatListener already wired')

# ---- 3. Add guard config to source & staging ----
for cfg in ['PROJECTS/PhongCore/core/src/main/resources/config.yml',
            'STAGING/P38_SMOKE_TEST/plugins/PhongCore/config.yml',
            'STAGING/P27_TEST_READY/plugins/PhongCore/config.yml']:
    try:
        t = io.open(cfg, encoding='utf-8').read()
    except FileNotFoundError:
        print('missing', cfg); continue
    if 'guard:' not in t:
        t = t.rstrip('\n') + '''
guard:
  anti-redstone-clock:
    enabled: true
    max-per-3s: 6
  ip-limit:
    enabled: false
    max-accounts: 3
    message: "&8[&bTNTD&8] &fĐịa chỉ IP của bạn đã đạt giới hạn tối đa 3 tài khoản hoạt động cùng lúc."
    whitelist-players: []
    whitelist-ips: []
'''
        io.open(cfg, 'w', encoding='utf-8', newline='\n').write(t)
        print('guard config added:', cfg)
    else:
        print('guard config already:', cfg)
print('DONE')
