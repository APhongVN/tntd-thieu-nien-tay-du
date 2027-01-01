# -*- coding: utf-8 -*-
"""P48 batch24: SectService hourlyTick top set Thien Dao Bang title via reflection to PhongWorld extra.setUniqueTitle."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/SectService.java'
s = io.open(p, encoding='utf-8').read()
old = '''                    if (!top.isEmpty()) {
                        Bukkit.broadcast(TextStyle.legacy("§8[§bTNTD§8] §6✦ TÔNG MÔN ĐỆ NHẤT TUẦN NÀY: §b" + top
                                + " §f— §e" + lingLi(top) + " Linh Lực!"));
                    }'''
new = '''                    if (!top.isEmpty()) {
                        Bukkit.broadcast(TextStyle.legacy("§8[§bTNTD§8] §6✦ TÔNG MÔN ĐỆ NHẤT TUẦN NÀY: §b" + top
                                + " §f— §e" + lingLi(top) + " Linh Lực!"));
                        try {
                            var world = Bukkit.getPluginManager().getPlugin("PhongWorld");
                            if (world != null) {
                                Object ex = world.getClass().getMethod("extra").invoke(world);
                                if (ex != null) ex.getClass().getMethod("setUniqueTitle", String.class, String.class)
                                        .invoke(ex, "Thiên Hạ Đệ Nhất Tông", ownerName(top));
                            }
                        } catch (Throwable ignored) { }
                    }'''
if old in s and 'setUniqueTitle' not in s:
    s = s.replace(old, new, 1)
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
    print('top sect -> unique title wired')
else:
    print('already or anchor missing')
