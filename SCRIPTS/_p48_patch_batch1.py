# -*- coding: utf-8 -*-
"""P48 code fixes batch 1: unified [TNTD] prefix, sidebar, chat spam message, RankGui 15-in-1, HUD, NPC name, SkillGui duplicate button."""
import io, sys, re
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

def rw(path, fn, label):
    try:
        s = io.open(path, encoding='utf-8').read()
    except Exception as e:
        print('ERR', path, e); return
    s2 = fn(s)
    if s2 != s:
        io.open(path, 'w', encoding='utf-8', newline='\n').write(s2)
        print('PATCHED', label)
    else:
        print('NOCHANGE', label)

# ---------- 1. Unified prefix: §8[§bTNTD§8] §f (grey brackets) ----------
prefix_files = [
 'PROJECTS/PhongCore/core-api/src/main/java/vn/aphongvn/phong/api/ChatFormatter.java',
 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/MessageServiceImpl.java',
 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java',
 'PROJECTS/PhongBoss/src/main/java/vn/tntd/boss/PhongBossPlugin.java',
 'PROJECTS/PhongBot/src/main/java/vn/tntd/bot/PhongBotPlugin.java',
 'PROJECTS/PhongBot/src/main/java/vn/tntd/bot/helper/BotHelper.java',
 'PROJECTS/PhongBot/src/main/java/vn/tntd/bot/PhongBotEngine.java',
 'PROJECTS/PhongCraft/src/main/java/vn/tntd/craft/PhongCraftPlugin.java',
 'PROJECTS/PhongEconomy/src/main/java/vn/tntd/economy/PhongEconomyPlugin.java',
 'PROJECTS/PhongNpc/src/main/java/vn/tntd/npc/PhongNpcPlugin.java',
 'PROJECTS/PhongOps/src/main/java/vn/tntd/ops/PhongOpsPlugin.java',
 'PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/PhongRpgPlugin.java',
 'PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/RpgService.java',
 'PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/PhongSkillsPlugin.java',
 'PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/SkillService.java',
 'PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/VfxService.java',
 'PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/ComboHudTask.java',
 'PROJECTS/PhongWorld/src/main/java/vn/tntd/world/PhongWorldPlugin.java',
 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/gui/SettingsGui.java',
 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/NotifyService.java',
 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/gui/NicknameGui.java',
]
def fix_prefix(s):
    s = s.replace('\\u00A7a[\\u00A7bTNTD\\u00A7a] \\u00A7f', '\\u00A78[\\u00A7bTNTD\\u00A78] \\u00A7f')
    s = s.replace('§a[§bTNTD§a] §f', '§8[§bTNTD§8] §f')
    s = s.replace('§a[§bTNTD§a] §e', '§8[§bTNTD§8] §e')
    s = s.replace('§6[TNTD] §f', '§8[§bTNTD§8] §f')
    s = s.replace('§b[TNTD] §f', '§8[§bTNTD§8] §f')
    s = s.replace('§a[§bBotHelper-TNTD§a] §f', '§8[§bBotHelper-TNTD§8] §f')
    s = s.replace('§bBotHelper-TNTD§a', '§bBotHelper-TNTD§8')
    return s
for f in prefix_files:
    rw(f, fix_prefix, 'prefix ' + f)

# PhongCore PREFIX constant + join/quit
def fix_core_prefix(s):
    s = s.replace('public static final String PREFIX = "[TNTD] ";', 'public static final String PREFIX = "§8[§bTNTD§8] §f";')
    s = s.replace('Component.text(PREFIX + BRAND + " - " + AUTHOR', 'Component.text(PREFIX + BRAND + " §7- §f" + AUTHOR')
    s = s.replace('e.joinMessage(TextStyle.plainStyle(Component.text("§8[§bTNTD§8] §f" + p.getName() + " §7đã tham gia máy chủ.")));',
                  'e.joinMessage(TextStyle.plainStyle(Component.text("§8[§bTNTD§8] §a" + p.getName() + " §fđã tham gia máy chủ.")));')
    return s
rw('PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java', fix_core_prefix, 'PhongCore PREFIX')

# messages_vi.yml (source + runtime staging)
for p in ['PROJECTS/PhongCore/core/src/main/resources/messages_vi.yml',
          'STAGING/P38_SMOKE_TEST/plugins/PhongCore/messages_vi.yml',
          'STAGING/P27_TEST_READY/plugins/PhongCore/messages_vi.yml']:
    def fix_msg(s):
        s = s.replace('prefix: "\\u00A7a[\\u00A7bTNTD\\u00A7a] \\u00A7f"', 'prefix: "\\u00A78[\\u00A7bTNTD\\u00A78] \\u00A7f"')
        s = s.replace('prefix: "§a[§bTNTD§a] §f"', 'prefix: "§8[§bTNTD§8] §f"')
        return s
    rw(p, fix_msg, 'messages ' + p)

# ---------- 2. Chat spam message wording ----------
def fix_spam(s):
    return s.replace('§c✕ Bạn đã gửi lặp câu này quá 3 lần — tin nhắn bị ẩn!',
                    '§c✕ Bạn đã nhắn lặp lại tin nhắn này quá nhiều lần - vui lòng thử lại sau!')
rw('PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java', fix_spam, 'chat spam msg')

# ---------- 3. Sidebar: titles bold, date line, online colors, card x/21 ----------
def fix_sidebar_core(s):
    old = '''                out.add(TextStyle.bold("§e▸ §b" + TextStyle.smallCapsVi("PLAYER")));
                out.add("§9│ §f" + TextStyle.smallCapsVi("Tên") + ": §a" + p.getName());
                out.add("§9│ §f" + TextStyle.smallCapsVi("Tướng") + ": " + styledSidebarHero(hero));
                out.add("§9│ §f" + TextStyle.smallCapsVi("Cảnh giới") + ": " + rHex + TextStyle.bold(RankCatalog.realmName(rank)));
                out.add("§9│ §f" + TextStyle.smallCapsVi("Linh Thạch") + ": §6" + balanceOf(p));
                out.add("§9│ §f" + TextStyle.smallCapsVi("Tộc") + ": §d" + raceOf(p));
                out.add("§9│ §f" + TextStyle.smallCapsVi("Thẻ bài") + ": §e" + cardCountOf(p) + "§f/§e20");
                out.add("§9│ §f" + TextStyle.smallCapsVi("Gia tộc") + ": §b" + clanOf(p));
                return out;'''
    new = '''                out.add(TextStyle.bold("§e▸ §b" + TextStyle.smallCapsVi("PLAYER")));
                out.add("§9│ §f" + TextStyle.smallCapsVi("Tên") + ": §a" + p.getName());
                out.add("§9│ §f" + TextStyle.smallCapsVi("Tướng") + ": " + styledSidebarHero(hero));
                out.add("§9│ §f" + TextStyle.smallCapsVi("Cảnh giới") + ": " + rHex + TextStyle.bold(RankCatalog.realmName(rank)));
                out.add("§9│ §f" + TextStyle.smallCapsVi("Linh Thạch") + ": §6" + balanceOf(p));
                out.add("§9│ §f" + TextStyle.smallCapsVi("Tộc") + ": §d" + raceOf(p));
                out.add("§9│ §f" + TextStyle.smallCapsVi("Thẻ bài") + ": §e" + cardCountOf(p) + "§8/§e21");
                out.add("§9│ §f" + TextStyle.smallCapsVi("Tông môn") + ": §b" + clanOf(p));
                return out;'''
    if old not in s: print('sidebar player block NOT FOUND')
    s = s.replace(old, new)
    old2 = '''                out.add(TextStyle.bold("§e▸ §b" + TextStyle.smallCapsVi("SERVER")));
                out.add("§9│ §f" + TextStyle.smallCapsVi("Giờ thực") + ": §d" + nowStr);
                out.add("§9│ §f" + TextStyle.smallCapsVi("Online") + ": §a" + Bukkit.getOnlinePlayers().size() + "§f/§a" + maxPlayers());
                return out;'''
    new2 = '''                String dateStr = java.time.LocalDate.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"))
                        .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                out.add(TextStyle.bold("§e▸ §b" + TextStyle.smallCapsVi("SERVER")));
                out.add("§9│ §f" + TextStyle.smallCapsVi("Ngày") + ": §a" + dateStr);
                out.add("§9│ §f" + TextStyle.smallCapsVi("Giờ thực") + ": §d" + nowStr);
                out.add("§9│ §f" + TextStyle.smallCapsVi("Online") + ": §a" + Bukkit.getOnlinePlayers().size() + "§8/§7" + maxPlayers());
                return out;'''
    if old2 not in s: print('sidebar server block NOT FOUND')
    s = s.replace(old2, new2)
    return s
rw('PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java', fix_sidebar_core, 'sidebar content')

# SidebarServiceImpl: max lines 12 allowed exactly (8+4=12); ensure header/footer bold preserved is adapter fix.
# Allow slight increase HARD_MAX_LINES 12 -> 13 (safety)
def fix_sidebar_max(s):
    return s.replace('private static final int HARD_MAX_LINES = 12;', 'private static final int HARD_MAX_LINES = 13;')
rw('PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/SidebarServiceImpl.java', fix_sidebar_max, 'sidebar max lines')

# ---------- 4. SkillGui: duplicate "Về Đại Sảnh" button (BACK_SLOT=45 vs BaseScreen SLOT_LOBBY=48) ----------
def fix_skillgui(s):
    old = '''        // P47 (M5-01): đã bỏ 2 cuốn sách ghi chú tham khảo — chỉ giữ 4 kỹ năng và thông tin tướng
        base.buttonNoDebounce(menu, BACK_SLOT, icon(Material.COMPASS, "§6Về Đại Sảnh",
                List.of("§7Mở /tntd — Đại Sảnh Menu 54 ô")), player -> {
            player.closeInventory();
            player.performCommand("tntd");
        });
        base.setCloseAt(menu, CLOSE_SLOT);'''
    new = '''        // P48 (M5-01): chỉ 1 nút "Về Đại Sảnh" duy nhất (BaseScreen SLOT_LOBBY 48); bỏ nút trùng ở ô 45
        base.setCloseAt(menu, CLOSE_SLOT);'''
    if old not in s: print('skillgui block NOT FOUND')
    return s.replace(old, new)
rw('PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/SkillGui.java', fix_skillgui, 'SkillGui duplicate back btn')

# SkillGui lore: weapon text "về ô 5" -> trả về ô cầm trước đó
def fix_skillgui_slot_text(s):
    return s.replace('"  §fSau khi bấm phím kỹ năng, tự động chuyển về ô §e5"',
                     '"  §fSau khi bấm phím kỹ năng, tự động quay về ô vũ khí đang cầm trước đó"')
rw('PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/SkillGui.java', fix_skillgui_slot_text, 'SkillGui slot text')

# ComboCastListener: return to previous slot (previousSlot from event)
def fix_combo_return(s):
    old = '''            // Tự động nhảy về ô vũ khí cờ (mặc định ô 5 = index 4, nếu ô 4 đang bị gán skill thì chọn ô trống kế tiếp)
            int returnSlot = 4;
            int[] custom = null;
            try {
                if (plugin.core() != null && plugin.core().settingsService() != null) {
                    custom = plugin.core().settingsService().settings().get(p.getUniqueId()).skillHotbar;
                }
            } catch (Throwable ignored) { }
            if (custom != null) {
                for (int c : custom) {
                    if (c == returnSlot) { returnSlot = e.getPreviousSlot(); break; }
                }
            }'''
    new = '''            // P48 (M3-07/M5-02): tự động quay về ĐÚNG ô người chơi đang cầm trước khi bấm phím chiêu
            // (không cố định ô 5). event.getPreviousSlot() là ô đang cầm ngay trước khi đổi sang ô chiêu.
            int returnSlot = e.getPreviousSlot();'''
    if old not in s: print('combo return block NOT FOUND')
    return s.replace(old, new)
rw('PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/ComboCastListener.java', fix_combo_return, 'combo return previous slot')

# NpcService TextDisplay: only name (remove ✦ / title line)
def fix_npc_display(s):
    old = '''                String displayStr = "§6✦ §f" + d.name + (d.title == null || d.title.isBlank() ? "" : "\\n" + d.title);'''
    new = '''                // P48 (M1-13): chỉ hiện tên NPC phía trên đầu (không kèm danh hiệu/lệnh)
                String displayStr = "§e" + (d.name == null || d.name.isBlank() ? d.id : d.name);'''
    if old not in s: print('npc display line NOT FOUND')
    return s.replace(old, new)
rw('PROJECTS/PhongNpc/src/main/java/vn/tntd/npc/NpcService.java', fix_npc_display, 'Npc TextDisplay name only')
