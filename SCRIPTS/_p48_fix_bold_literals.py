# -*- coding: utf-8 -*-
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/RankPerksHandler.java'
s = io.open(p, encoding='utf-8').read()
# ArchRulesTest cấm literal §l trong file ngoài allowlist → thay bằng TextStyle.bold(...)
s = s.replace('plugin.adapter().sendTitle(p, "§6§l" + c.styleName(), "§eThẻ Thần Phẩm xuất hiện!", 10, 60, 15);',
              'plugin.adapter().sendTitle(p, "§6" + TextStyle.bold(c.styleName()), "§eThẻ Thần Phẩm xuất hiện!", 10, 60, 15);')
s = s.replace('Bukkit.broadcast(TextStyle.legacyAllowBold("§8[§bTNTD§8] §e✦ " + p.getName() + " §fvừa quay ra §6§l" + c.styleName() + " §f— chúc mừng toàn server!"));',
              'Bukkit.broadcast(TextStyle.legacyAllowBold("§8[§bTNTD§8] §e✦ " + p.getName() + " §fvừa quay ra §6" + TextStyle.bold(c.styleName()) + " §f— chúc mừng toàn server!"));')
s = s.replace('plugin.adapter().sendTitle(p, "§d§l" + c.styleName(), "§fThẻ Bảo Phẩm!", 8, 45, 12);',
              'plugin.adapter().sendTitle(p, "§d" + TextStyle.bold(c.styleName()), "§fThẻ Bảo Phẩm!", 8, 45, 12);')
s = s.replace('Bukkit.broadcast(TextStyle.legacyAllowBold("§8[§bTNTD§8] §d✦ " + p.getName() + " §fvừa quay ra §d§l" + c.styleName() + "§f!"));',
              'Bukkit.broadcast(TextStyle.legacyAllowBold("§8[§bTNTD§8] §d✦ " + p.getName() + " §fvừa quay ra §d" + TextStyle.bold(c.styleName()) + "§f!"));')
if '§l' in s:
    # find remaining
    for i, line in enumerate(s.splitlines(), 1):
        if '§l' in line and 'stripBold' not in line:
            print('STILL §l at', i, ':', line.strip()[:160])
io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
print('bold literals fixed')
