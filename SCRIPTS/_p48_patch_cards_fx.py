# -*- coding: utf-8 -*-
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/RankPerksHandler.java'
s = io.open(p, encoding='utf-8').read()
old = '''        plugin.adapter().playSound(p, "ENTITY_PLAYER_LEVELUP", 1.0f, 1.3f);
        plugin.msg(p, (useFree ? "§a(Miễn phí) " : "§e(Trả phí) ") + "§fThẻ " + c.styleName() + "§f: " + rewardMsg);'''
new = '''        plugin.adapter().playSound(p, "ENTITY_PLAYER_LEVELUP", 1.0f, 1.3f);
        // P48: hiệu ứng âm thanh + title riêng theo phẩm chất thẻ và thông báo toàn server cho thẻ xịn
        String rarU = c.rarity == null ? "PHAM" : c.rarity.toUpperCase(Locale.ROOT);
        try {
            if ("THAN".equals(rarU)) {
                plugin.adapter().playSound(p, "UI_TOAST_CHALLENGE_COMPLETE", 1.0f, 1.0f);
                plugin.adapter().sendTitle(p, "§6§l" + c.styleName(), "§eThẻ Thần Phẩm xuất hiện!", 10, 60, 15);
                Bukkit.broadcast(TextStyle.legacyAllowBold("§8[§bTNTD§8] §e✦ " + p.getName() + " §fvừa quay ra §6§l" + c.styleName() + " §f— chúc mừng toàn server!"));
            } else if ("BAO".equals(rarU)) {
                plugin.adapter().playSound(p, "ENTITY_ENDER_DRAGON_GROWL", 0.8f, 1.4f);
                plugin.adapter().sendTitle(p, "§d§l" + c.styleName(), "§fThẻ Bảo Phẩm!", 8, 45, 12);
                Bukkit.broadcast(TextStyle.legacyAllowBold("§8[§bTNTD§8] §d✦ " + p.getName() + " §fvừa quay ra §d§l" + c.styleName() + "§f!"));
            } else if ("TUYET".equals(rarU)) {
                plugin.adapter().playSound(p, "ENTITY_PLAYER_LEVELUP", 1.0f, 1.5f);
                plugin.adapter().sendTitle(p, "§b" + c.styleName(), "§7Thẻ Tuyệt Phẩm", 6, 35, 10);
            }
        } catch (Throwable ignored3) { }
        plugin.msg(p, (useFree ? "§a(Miễn phí) " : "§e(Trả phí) ") + "§fThẻ " + c.styleName() + "§f: " + rewardMsg);'''
if old not in s:
    print('ANCHOR NOT FOUND')
else:
    s = s.replace(old, new, 1)
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
    print('PATCHED draw effects')
