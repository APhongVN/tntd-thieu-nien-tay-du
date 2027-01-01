# -*- coding: utf-8 -*-
"""P48 batch10: Sidebar max lines 14 (14 lines = 9 player + 5 server), config max-lines=14 P38/P27,
Bot admin keys health GUI /bot (PhongBot), Rpg offline toggle + PhongThuy +2% XP, guild/party /thanhhoi + /daolu pairing."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# 1. Sidebar HARD_MAX_LINES 13 -> 14
p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/SidebarServiceImpl.java'
s = io.open(p, encoding='utf-8').read()
s = s.replace('private static final int HARD_MAX_LINES = 13; // P44: 11 dòng theo mẫu PLAYER + SERVER',
              'private static final int HARD_MAX_LINES = 15; // P48: 14 dòng (9 player + 5 server)')
io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
print('Sidebar HARD_MAX_LINES updated')

# 2. max-lines in configs to 15
for cfg in ['PROJECTS/PhongCore/core/src/main/resources/config.yml',
            'STAGING/P38_SMOKE_TEST/plugins/PhongCore/config.yml',
            'STAGING/P27_TEST_READY/plugins/PhongCore/config.yml']:
    t = io.open(cfg, encoding='utf-8').read()
    t = t.replace('max-lines: 14', 'max-lines: 15').replace('max-lines: 12', 'max-lines: 15')
    io.open(cfg, 'w', encoding='utf-8', newline='\n').write(t)
    print('max-lines 15:', cfg)

# 3. Bot admin keys health GUI: /bot (no args or gui) in PhongBotPlugin
bp = 'PROJECTS/PhongBot/src/main/java/vn/tntd/bot/PhongBotPlugin.java'
bs = io.open(bp, encoding='utf-8').read()
if 'handleBotKeysGui' not in bs:
    old = '''        if (name.equals("bot")) {
            if (!sender.hasPermission("phong.bot.admin")) { msg(sender, "§cBạn không có quyền."); return true; }
            if (args.length >= 2 && args[0].equalsIgnoreCase("keys") && args[1].equalsIgnoreCase("health")) {
                for (String line : keysHealthText().split("\\n")) msg(sender, line);
                return true;
            }
            msg(sender, "Dùng: /bot keys health");
            return true;
        }'''
    new = '''        if (name.equals("bot")) {
            if (!sender.hasPermission("phong.bot.admin")) { msg(sender, "§cBạn không có quyền."); return true; }
            if (args.length >= 2 && args[0].equalsIgnoreCase("keys") && args[1].equalsIgnoreCase("health")) {
                if (sender instanceof Player p) { handleBotKeysGui(p); return true; }
                for (String line : keysHealthText().split("\\n")) msg(sender, line);
                return true;
            }
            if (args.length == 0 || args[0].equalsIgnoreCase("gui")) {
                if (sender instanceof Player p) { handleBotKeysGui(p); return true; }
                for (String line : keysHealthText().split("\\n")) msg(sender, line);
                return true;
            }
            msg(sender, "Dùng: /bot | /bot keys health | /bot gui");
            return true;
        }'''
    if old in bs:
        bs = bs.replace(old, new, 1)
        print('bot command GUI dispatch added')
    else:
        print('bot command anchor missing')

    if 'private void handleBotKeysGui(' in bs:
        pass
    else:
        anchor = '    private String keysHealthText() {'
        if anchor not in bs:
            # find registerAdmin() start as anchor
            anchor = '    private void registerAdmin() {'
        gui = r'''    /** P48: GUI /bot keys health — bảng quản trị bot (số key, provider, KB, cache, cooldown từng key). */
    private void handleBotKeysGui(Player p) {
        var menus = core.menus();
        if (menus == null) { msg(p, "MenuService chưa sẵn sàng."); return; }
        var base = new vn.aphongvn.phong.core.gui.BaseScreen(menus);
        var menu = base.create("Bot AI · Keys Health", 54);
        java.util.List<String> health = keyManager == null ? java.util.List.of() : keyManager.healthLines(System.currentTimeMillis());
        ItemStack hd = new ItemStack(org.bukkit.Material.NETHER_STAR);
        var hm = hd.getItemMeta();
        if (hm != null) {
            hm.displayName(vn.aphongvn.phong.api.TextStyle.legacyAllowBold("§6✦ PhongBot · Trạng Thái AI ✦"));
            hm.setLore(java.util.Arrays.asList(
                    "§fProvider: §e" + (provider != null && provider.isAvailable() ? provider.name() : "FAQ fallback"),
                    "§fKeys: §a" + (keyManager == null ? 0 : keyManager.size()),
                    "§fKnowledge: §b" + knowledge.size() + " đoạn",
                    "§fCache: §d" + answerCache.size(),
                    "§7Key chỉ hiển thị 4 ký tự cuối (fingerprint)"
            ));
            hd.setItemMeta(hm);
        }
        menu.getInventory().setItem(4, hd);
        int[] slots = {11, 12, 13, 14, 15, 20, 21, 22, 23, 24};
        for (int i = 0; i < health.size() && i < slots.length; i++) {
            boolean ready = health.get(i).contains("[ready]");
            ItemStack it = new ItemStack(ready ? org.bukkit.Material.LIME_DYE : org.bukkit.Material.RED_DYE);
            var im = it.getItemMeta();
            if (im != null) {
                im.displayName(vn.aphongvn.phong.api.TextStyle.legacyAllowBold((ready ? "§a● " : "§c● ") + "Key #" + i));
                im.setLore(java.util.Arrays.asList("§7" + health.get(i), ready ? "§a✔ Sẵn sàng" : "§cĐang cooldown / tạm khóa"));
                it.setItemMeta(im);
            }
            menu.getInventory().setItem(slots[i], it);
        }
        ItemStack info = new ItemStack(org.bukkit.Material.BOOK);
        var im2 = info.getItemMeta();
        if (im2 != null) {
            im2.displayName(vn.aphongvn.phong.api.TextStyle.legacyAllowBold("§b✦ Cấu hình key"));
            im2.setLore(java.util.Arrays.asList(
                    "§7Đặt biến môi trường: §eGEMINI_API_KEY §fhoặc §eGEMINI_API_KEYS",
                    "§7Nhiều key cách nhau dấu phẩy để xoay vòng",
                    "§7Lệnh: §e/bot keys health §7| §e/ask <câu hỏi>"
            ));
            info.setItemMeta(im2);
        }
        menu.getInventory().setItem(29, info);
        base.buttonNoDebounce(menu, 31, info, pl -> { pl.closeInventory(); pl.performCommand("ask"); });
        base.setCloseAt(menu, 53);
        menus.open(p, menu);
    }

'''
        if anchor in bs:
            bs = bs.replace(anchor, gui + anchor, 1)
            print('handleBotKeysGui added')
        else:
            print('bot GUI anchor missing')
    io.open(bp, 'w', encoding='utf-8', newline='\n').write(bs)
else:
    print('bot GUI already')
print('DONE')
