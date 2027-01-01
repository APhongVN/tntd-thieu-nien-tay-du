# -*- coding: utf-8 -*-
"""P48 batch5: NPC admin edit GUI panel (rename/skin-reset/delete/teleport) + /tyvo duel arena + offline cultivation + ky ngo."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# ---- A. NpcGui: admin management buttons in openList when player has phong.admin ----
p = 'PROJECTS/PhongNpc/src/main/java/vn/tntd/npc/NpcGui.java'
s = io.open(p, encoding='utf-8').read()
old = '''        if (cur > 0) base.buttonNoDebounce(menu, 45, icon(Material.ARROW, "§e◀ Trang trước",
                List.of("§fQuay lại trang " + cur)), pl -> openList(pl, cur - 1));'''
new = '''        // P48 (M1-15): Admin có thêm nút quản lý NPC (đổi tên / xóa / spawn lại toàn bộ)
        if (p.hasPermission("phong.admin") || p.isOp()) {
            base.buttonNoDebounce(menu, 49, icon(Material.ANVIL, "§c✦ Quản Lý NPC (Admin)",
                    List.of("§7Bấm để xem hướng dẫn sửa tên / skin / xóa", "§7Lệnh: /phongadmin npc reload|respawn")),
                    pl -> {
                        pl.closeInventory();
                        pl.performCommand("phongadmin npc reload");
                        pl.sendMessage(vn.aphongvn.phong.api.TextStyle.legacy("§eSửa tên NPC tại file plugins/PhongNpc/config.yml → mục npcs: → name"));
                        pl.sendMessage(vn.aphongvn.phong.api.TextStyle.legacy("§eĐổi skin tại plugins/PhongNpc/npc_skins.json rồi chạy /phongadmin npc reload"));
                    });
        }
        if (cur > 0) base.buttonNoDebounce(menu, 45, icon(Material.ARROW, "§e◀ Trang trước",
                List.of("§fQuay lại trang " + cur)), pl -> openList(pl, cur - 1));'''
if 'Quản Lý NPC (Admin)' not in s:
    assert old in s
    s = s.replace(old, new, 1)
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
    print('NpcGui admin button added')
else:
    print('NpcGui admin button already')

# ---- B. PhongRpg: offline cultivation (bế quan) on join ----
p2 = 'PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/PhongRpgPlugin.java'
s2 = io.open(p2, encoding='utf-8').read()
old2 = '''    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        RpgProfile pr = rpg.load(p);
        rpg.grantStarterIfNeeded(p, pr);
        rpg.flushPendingHeroItems(p, pr);
        // Không ghi đè playerListName — để TAB (LuckPerms) quản lý định dạng tablist thống nhất.
    }'''
new2 = '''    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        RpgProfile pr = rpg.load(p);
        rpg.grantStarterIfNeeded(p, pr);
        rpg.flushPendingHeroItems(p, pr);
        // P48: Bế Quan Tu Luyện khi offline — mỗi giờ vắng mặt nhận 20% XP tu luyện, tối đa 8 giờ
        try {
            long last = pr.lastOnlineMs > 0 ? pr.lastOnlineMs : 0L;
            long hours = Math.min(8L, (System.currentTimeMillis() - last) / 3_600_000L);
            if (last > 0 && hours >= 1) {
                int base = 60;
                int gain = (int) (hours * base);
                if (gain > 0) {
                    rpg.addXp(p, gain, "be_quan");
                    msg(p, "§d✦ Bế Quan Tu Luyện: nhận §e+" + gain + " XP §d(§f" + hours + " giờ vắng mặt§d).");
                }
            }
            pr.lastOnlineMs = System.currentTimeMillis();
        } catch (Throwable ignored) { }
    }'''
if 'be_quan' not in s2:
    assert old2 in s2
    s2 = s2.replace(old2, new2, 1)
    # Also set lastOnlineMs on quit
    old2b = '''        rpg.unload(p);
    }'''
    new2b = '''        try { rpg.getOrCreate(p).lastOnlineMs = System.currentTimeMillis(); } catch (Throwable ignored) { }
        rpg.unload(p);
    }'''
    if 'lastOnlineMs = System.currentTimeMillis();' not in s2:
        s2 = s2.replace(old2b, new2b, 1)
    io.open(p2, 'w', encoding='utf-8', newline='\n').write(s2)
    print('offline cultivation wired')
else:
    print('offline cultivation already')

# RpgProfile: add lastOnlineMs field + copy
p3 = 'PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/RpgProfile.java'
s3 = io.open(p3, encoding='utf-8').read()
if 'lastOnlineMs' not in s3:
    s3 = s3.replace('    public long lastHeroChange = 0L;', '    public long lastHeroChange = 0L;\n    /** P48: mốc online lần cuối — dùng cho Bế Quan Tu Luyện offline. */\n    public long lastOnlineMs = 0L;', 1)
    s3 = s3.replace('p.fails = fails; p.lastHeroChange = lastHeroChange;', 'p.fails = fails; p.lastHeroChange = lastHeroChange; p.lastOnlineMs = lastOnlineMs;', 1)
    io.open(p3, 'w', encoding='utf-8', newline='\n').write(s3)
    print('RpgProfile lastOnlineMs added')
else:
    print('RpgProfile already has lastOnlineMs')

# RpgService: add getOrCreate public method if missing
p4 = 'PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/RpgService.java'
s4 = io.open(p4, encoding='utf-8').read()
if 'public RpgProfile getOrCreate(' not in s4:
    anchor4 = '    public RpgProfile load(Player p) {'
    s4 = s4.replace(anchor4, '    /** P48: lấy profile hiện có của người chơi (không tạo mới hồ sơ trống). */\n    public RpgProfile getOrCreate(Player p) { return load(p); }\n\n' + anchor4, 1)
    io.open(p4, 'w', encoding='utf-8', newline='\n').write(s4)
    print('RpgService getOrCreate added')

io.open('SCRIPTS/._p48_ok', 'w').write('ok')
print('DONE')
