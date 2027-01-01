# -*- coding: utf-8 -*-
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/gui/NicknameGui.java'
s = io.open(p, encoding='utf-8').read()
if 'lastOwnedTag' not in s:
    old = '''        base.buttonNoDebounce(menu, UNEQUIP_TAG_SLOT, icon(Material.LEAD, "§eGỡ Biệt Hiệu Đang Đeo",
                List.of("§8 · §fẨn hậu tố sau tên (không mất sở hữu)",
                        "§e▸ Bấm để gỡ")), player -> {
            ns.equipTag(player.getUniqueId(), "");
            plugin.msg(player, "§aĐã gỡ biệt hiệu hiển thị sau tên.");
            open(player);
        });'''
    new = '''        String activeTag = ns.activeTagId(p.getUniqueId());
        boolean wearing = activeTag != null && !activeTag.isEmpty();
        base.buttonNoDebounce(menu, UNEQUIP_TAG_SLOT, icon(wearing ? Material.RED_DYE : Material.LIME_DYE,
                wearing ? "§eTắt Biệt Hiệu Đang Đeo" : "§aBật Lại Biệt Hiệu Đã Chọn",
                List.of("§8 · §fBật/tắt hậu tố sau tên (không mất sở hữu)",
                        "§8 · §fTrạng thái: " + (wearing ? "§aĐANG BẬT" : "§cĐANG TẮT"),
                        wearing ? "§e▸ Bấm để tắt" : "§e▸ Bấm để bật")), player -> {
            String cur = ns.activeTagId(player.getUniqueId());
            if (cur != null && !cur.isEmpty()) {
                ns.equipTag(player.getUniqueId(), "");
                plugin.msg(player, "§aĐã tắt biệt hiệu hiển thị sau tên.");
            } else {
                String last = ns.lastOwnedTag(player.getUniqueId());
                if (last == null || last.isEmpty()) {
                    plugin.msg(player, "§cBạn chưa sở hữu biệt hiệu nào — hãy mua trước.");
                } else {
                    ns.equipTag(player.getUniqueId(), last);
                    plugin.msg(player, "§aĐã bật lại biệt hiệu đang sở hữu.");
                }
            }
            open(player);
        });'''
    assert old in s, 'anchor missing'
    s = s.replace(old, new, 1)
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
    print('NicknameGui toggle patched (size ok)')
else:
    print('already patched')
