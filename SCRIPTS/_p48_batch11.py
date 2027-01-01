# -*- coding: utf-8 -*-
"""P48 batch11: Sidebar server section: replace Online line with TPS (final notes: remove ONLINE: 1/50)."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java'
s = io.open(p, encoding='utf-8').read()
old = '                out.add("§9│ §f" + TextStyle.smallCapsVi("Online") + ": §a" + Bukkit.getOnlinePlayers().size() + "§8/§7" + maxPlayers());'
new = '                double tps = Math.min(20.0, Bukkit.getTPS()[0]);\n                out.add("§9│ §f" + TextStyle.smallCapsVi("TPS") + ": " + (tps >= 18.0 ? "§a" : "§c") + String.format(Locale.ROOT, "%.1f", tps));'
if old in s:
    s = s.replace(old, new, 1)
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
    print('sidebar server section: Online -> TPS')
else:
    print('anchor missing')
