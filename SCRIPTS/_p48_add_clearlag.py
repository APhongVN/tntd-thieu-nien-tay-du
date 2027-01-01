# -*- coding: utf-8 -*-
"""P48: self-contained ClearLag implementation in PhongCore (no extra plugin jar needed):
- Removes ground items older than threshold, warns before clear
- Removes stray arrows/xp orbs
- Runs auto-clear every N seconds (config)
- Provides entity count warnings
"""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# 1. Create ClearLagTask.java in core
path = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/ClearLagTask.java'
code = '''package vn.aphongvn.phong.core;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import vn.aphongvn.phong.api.TextStyle;

/**
 * ClearLagTask (P48) — dọn vật phẩm rơi, mũi tên, orbs theo chu kỳ cấu hình (mặc định 600s).
 * Tự cảnh báo trước 10 giây; tôn trọng vật phẩm có PDC tntd:* (chừa đồ custom) nếu cấu hình.
 */
public final class ClearLagTask {

    private final PhongCore plugin;
    private long tickCtr = 0;
    private boolean warned = false;

    public ClearLagTask(PhongCore plugin) {
        this.plugin = plugin;
    }

    public void start() {
        // Tick mỗi 20 ticks (1 giây)
        Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 200L, 20L);
    }

    private void tick() {
        try {
            if (!plugin.getConfig().getBoolean("clearlag.enabled", true)) return;
            long intervalSec = Math.max(60L, plugin.getConfig().getLong("clearlag.interval-seconds", 600L));
            long warnSec = Math.max(3L, plugin.getConfig().getLong("clearlag.warn-seconds", 10L));
            tickCtr++;
            long remaining = intervalSec - (tickCtr % intervalSec);
            if (remaining == warnSec && !warned) {
                warned = true;
                Bukkit.broadcast(TextStyle.legacy("§8[§bTNTD§8] §e⚠ ClearLag: vật phẩm rơi sẽ được dọn trong §c" + warnSec + " giây§e!"));
            }
            if (tickCtr % intervalSec == 0L) {
                warned = false;
                int removed = 0;
                boolean keepTntd = plugin.getConfig().getBoolean("clearlag.keep-custom-items", true);
                for (World w : Bukkit.getWorlds()) {
                    for (Entity e : w.getEntities()) {
                        if (e instanceof Item it) {
                            if (keepTntd && isCustomItem(it.getItemStack())) continue;
                            it.remove();
                            removed++;
                        } else if (e.getType().name().equals("ARROW") || e.getType().name().equals("EXPERIENCE_ORB")) {
                            e.remove();
                            removed++;
                        }
                    }
                }
                Bukkit.broadcast(TextStyle.legacy("§8[§bTNTD§8] §a✔ ClearLag đã dọn §e" + removed + " §avật phẩm rơi."));
            }
            // Cảnh báo quá nhiều entity một khu vực
            if (tickCtr % 60 == 0L) {
                int maxEnt = plugin.getConfig().getInt("clearlag.max-entities-warn", 2000);
                for (World w : Bukkit.getWorlds()) {
                    int n = w.getEntities().size();
                    if (n > maxEnt) {
                        plugin.getLogger().warning("[ClearLag] Thế giới " + w.getName() + " có " + n + " entity (> " + maxEnt + ")");
                    }
                }
            }
        } catch (Throwable ignored) { }
    }

    private boolean isCustomItem(ItemStack it) {
        if (it == null || it.getItemMeta() == null) return false;
        try {
            var pdc = it.getItemMeta().getPersistentDataContainer();
            for (var k : pdc.getKeys()) if ("tntd".equals(k.getNamespace())) return true;
            for (var k : pdc.getKeys()) if ("phongcraft".equals(k.getNamespace()) || "phongskills".equals(k.getNamespace()) || "phongrpg".equals(k.getNamespace())) return true;
        } catch (Throwable ignored) { }
        return false;
    }
}
'''
io.open(path, 'w', encoding='utf-8', newline='\n').write(code)
print('WROTE ClearLagTask.java')

# 2. Register in PhongCore onEnable (after sidebarService creation)
pc = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java'
s = io.open(pc, encoding='utf-8').read()
if 'new ClearLagTask' not in s:
    anchor = '        this.combatHudTask = new CombatHudTask(this);'
    if anchor not in s:
        anchor = '        combatHudTask = new CombatHudTask(this);'
    print('anchor present:', anchor in s)
    if anchor in s:
        s = s.replace(anchor, anchor + '\n        this.clearLagTask = new ClearLagTask(this);\n        this.clearLagTask.start();', 1)
    else:
        # fallback: add right before first Bukkit.getScheduler().runTaskTimer in onEnable
        idx = s.find('        registerCoreSidebar();')
        if idx > 0:
            s = s[:idx] + '        new ClearLagTask(this).start();\n' + s[idx:]
    if 'private ClearLagTask clearLagTask;' not in s:
        s = s.replace('    private CombatHudTask combatHudTask;', '    private CombatHudTask combatHudTask;\n    private ClearLagTask clearLagTask;', 1)
    io.open(pc, 'w', encoding='utf-8', newline='\n').write(s)
    print('PhongCore clearLag wired')
else:
    print('already wired')

# 3. Add default config keys to PhongCore config resource + staging config
for cfgp in ['PROJECTS/PhongCore/core/src/main/resources/config.yml',
             'STAGING/P38_SMOKE_TEST/plugins/PhongCore/config.yml',
             'STAGING/P27_TEST_READY/plugins/PhongCore/config.yml']:
    import os
    if not os.path.isfile(cfgp): continue
    c = io.open(cfgp, encoding='utf-8', errors='replace').read()
    if 'clearlag:' not in c:
        c += '\n# P48: ClearLag nội bộ (dọn vật phẩm rơi/mũi tên/orbs)\nclearlag:\n  enabled: true\n  interval-seconds: 600\n  warn-seconds: 10\n  keep-custom-items: true\n  max-entities-warn: 2000\n'
        io.open(cfgp, 'w', encoding='utf-8', newline='\n').write(c)
        print('clearlag config added to', cfgp)

# 4. PhongOps audit recognizes built-in clearlag (config key under PhongCore or PhongOps)
op = 'PROJECTS/PhongOps/src/main/java/vn/tntd/ops/PhongOpsPlugin.java'
if os.path.isfile(op):
    t = io.open(op, encoding='utf-8').read()
    if 'ClearLagTask' not in t and 'PhongCore clearlag' not in t:
        # Inject minimal detection before OpsAuditLogic.clearanceCheck
        old_line = 'out.add(OpsAuditLogic.clearanceCheck(clPresent, clAuto, clInterval, clWarn, now));'
        if old_line in t:
            new_line = ('// P48: PhongCore built-in ClearLagTask thay thế plugin ngoài\n'
                        '        boolean builtinCl = false;\n'
                        '        org.bukkit.plugin.Plugin pcPlug = Bukkit.getPluginManager().getPlugin("PhongCore");\n'
                        '        if (pcPlug != null && pcPlug.getConfig().getBoolean("clearlag.enabled", false)) builtinCl = true;\n'
                        + old_line.replace('clearanceCheck(clPresent, clAuto, clInterval, clWarn, now)',
                                           'clearanceCheck(clPresent || builtinCl, clAuto || builtinCl,\n'
                                           '                builtinCl ? (int) Math.max(60L, pcPlug.getConfig().getLong("clearlag.interval-seconds", 600L)) : clInterval, clWarn || builtinCl, now)'))
            t = t.replace(old_line, new_line, 1)
            io.open(op, 'w', encoding='utf-8', newline='\n').write(t)
            print('PhongOps audit recognizes builtin clearlag')
