# -*- coding: utf-8 -*-
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

def rw(path, fn, label):
    s = io.open(path, encoding='utf-8').read()
    s2 = fn(s)
    if s2 == s:
        print('NOCHANGE', label)
    else:
        io.open(path, 'w', encoding='utf-8', newline='\n').write(s2)
        print('PATCHED', label)

# 1. RpgPlaceholders: bac_pixel placeholder for TAB
def fix_ph(s):
    old = 'case "bac_ten": return HeroCatalog.rankName(pr.rank);'
    new = ('case "bac_ten": return HeroCatalog.rankName(pr.rank);\n'
           '            case "bac_pixel": {\n'
           '                int r = Math.max(1, Math.min(15, pr.rank));\n'
           '                if (r >= 1 && r <= 9) return String.valueOf((char) (0xE110 + (r - 1)));\n'
           '                String[] stars = {"\\u2739", "\\u2738", "\\u2737", "\\u2736", "\\u2735", "\\u273A"};\n'
           '                return stars[Math.max(0, Math.min(5, r - 10))];\n'
           '            }')
    assert old in s, 'placeholders anchor missing'
    return s.replace(old, new, 1)
rw('PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/RpgPlaceholders.java', fix_ph, 'bac_pixel placeholder')

# 2. RankGui: all 15 realms in one GUI
def fix_rg(s):
    old = '''        int curPage = page == 0 ? 0 : 1;

        MenuService.Menu menu = base.create(curPage == 0 ? "Hạng Thành Viên · 15 Cảnh Giới (1/2)" : "Hạng Thành Viên · 15 Cảnh Giới (2/2)", SIZE);'''
    new = '''        // P48 (M6-03): hiển thị ĐỦ 15 cảnh giới trong 1 GUI duy nhất (không phân trang)
        MenuService.Menu menu = base.create("Hạng Thành Viên · 15 Cảnh Giới", SIZE);'''
    assert old in s, 'rankgui title anchor'
    s = s.replace(old, new, 1)
    old2 = '''        // Mỗi trang hiển thị 8 cảnh giới ở 2 hàng giữa (28..34 + 37..43); cộng thêm 1 ô tổng quan
        int startRealm = curPage * 8;
        int[] slots = {28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43};
        for (int k = 0; k < 8; k++) {
            int i = startRealm + k;'''
    new2 = '''        // P48: 15 cảnh giới xếp 2 hàng giữa (18..25 = 8 ô, 28..34 = 7 ô)
        int startRealm = 0;
        int[] slots = {18, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34};
        for (int k = 0; k < 15; k++) {
            int i = startRealm + k;'''
    assert old2 in s, 'rankgui slots anchor'
    s = s.replace(old2, new2, 1)
    old3 = '''        if (curPage > 0) {
            base.buttonNoDebounce(menu, PREV_SLOT, icon(Material.ARROW, "§e◀ Bậc 1 - 8", List.of()), player -> open(player, 0));
        } else {
            base.buttonNoDebounce(menu, NEXT_SLOT, icon(Material.ARROW, "§eBậc 9 - 15 ▶",
                    List.of("§fBấm để xem các cảnh giới cao hơn")), player -> open(player, 1));
        }
'''
    assert old3 in s, 'rankgui page buttons anchor'
    s = s.replace(old3, '', 1)
    # journey item overlapped slots? Previously at 40 (row 4 col 4) - now free since only up to 34 used in rows 2-3.
    return s
rw('PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/gui/RankGui.java', fix_rg, 'RankGui 15 in one page')

# 3. NPC name style: remove ✦ and keep name + optional title line? P48 M1-13 said only name like "Hướng dẫn nhập môn" (title), not command.
# Already patched to "§e" + name. Also NpcService has openDialogue still OK.
# 4. NpcGui: add management actions (rename, skin, delete) for admin via /npc list GUI.
# We'll add buttons in NpcGui.openList later if time permits.

# 5. PlayerSupportService reminder prefix unified
def fix_sup(s):
    return s.replace('"§b[TNTD] §f" + tip', '"§8[§bTNTD§8] §f" + tip')
rw('PROJECTS/PhongBot/src/main/java/vn/tntd/bot/PlayerSupportService.java', fix_sup, 'PlayerSupport reminder prefix')

# 6. RankPerksHandler thongbao prefix
def fix_rp(s):
    return s.replace('Bukkit.broadcast(TextStyle.legacyAllowBold("§a[§bTNTD§a] §e" + clean));',
                     'Bukkit.broadcast(TextStyle.legacyAllowBold("§8[§bTNTD§8] §e" + clean));')
rw('PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/RankPerksHandler.java', fix_rp, 'thongbao prefix')

# 7. PhongCore.msg fallback prefix
def fix_pc(s):
    return s.replace('to.sendMessage(TextStyle.plainStyle(Component.text("§a[§bTNTD§a] " + text)));',
                     'to.sendMessage(TextStyle.plainStyle(Component.text(PREFIX + text)));')
rw('PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java', fix_pc, 'msg fallback prefix')

# 8. NicknameGui: toggle button instead of remove-only
def fix_ng(s):
    old = '''        base.buttonNoDebounce(menu, UNEQUIP_TAG_SLOT, icon(Material.LEAD, "§eGỡ Biệt Hiệu Đang Đeo",
                List.of("§8 · §fẨn hậu tố sau tên (không mất sở hữu)",
                        "§e▸ Bấm để gỡ")), player -> {
            ns.equipTag(player.getUniqueId(), "");
            plugin.msg(player, "§aĐã gỡ biệt hiệu hiển thị sau tên.");
            open(player);
        });'''
    new = '''        String activeTag = ns.activeTagId(player.getUniqueId());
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
    assert old in s, 'nickname toggle anchor'
    return s.replace(old, new, 1)
rw('PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/gui/NicknameGui.java', fix_ng, 'NicknameGui toggle')

# 9. NicknameService: add lastOwnedTag helper
def fix_ns(s):
    old = '''    public String activeTagSuffix(UUID id) {'''
    new = '''    /** P48: biệt hiệu sở hữu gần nhất (để bật lại nhanh khi đang tắt). */
    public String lastOwnedTag(UUID id) {
        java.util.List<String> owned = ownedTags(id);
        return owned.isEmpty() ? "" : owned.get(owned.size() - 1);
    }

    public String activeTagSuffix(UUID id) {'''
    if 'lastOwnedTag' in s:
        return s
    assert old in s, 'nickname service anchor'
    return s.replace(old, new, 1)
rw('PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/NicknameService.java', fix_ns, 'NicknameService lastOwnedTag')
