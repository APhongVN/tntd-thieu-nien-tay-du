# -*- coding: utf-8 -*-
"""P48 batch6d: /donateshop GUI + plugin.yml + handler in PhongCore."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java'
s = io.open(p, encoding='utf-8').read()
if 'handleDonateShop' not in s:
    # dispatch in onCommand
    old = '            case "donate":\n            case "napcode":\n            case "napthe": return handleDonate(sender, args);'
    new = old + '\n            case "donateshop": return handleDonateShop(sender);'
    if old in s:
        s = s.replace(old, new, 1)
        print('dispatch added')
    else:
        print('dispatch anchor missing')
    anchor = '    private boolean handleNickname(CommandSender sender, String[] args) {'
    method = '''    /** P48: /donateshop — cửa hàng Linh Thạch Thượng Cổ đổi vật phẩm quý bằng LTTC. */
    private boolean handleDonateShop(CommandSender sender) {
        if (!(sender instanceof Player p)) { msg(sender, "§cChỉ người chơi dùng được /donateshop."); return true; }
        var menus = menus();
        if (menus == null) { msg(sender, "§cMenuService chưa sẵn sàng."); return true; }
        var base = new vn.aphongvn.phong.core.gui.BaseScreen(menus);
        var menu = base.create("Cửa Hàng Donate · LTTC", 54);
        String[][] offers = {
                {"§b§lTúi Linh Thạch Nhỏ", "§750 LTTC", "§720", "§a50 LTTC"},
                {"§e§lTúi Linh Thạch Lớn", "§f200 LTTC", "§780", "§a200 LTTC"},
                {"§d§lRương Đan Dược Cao Cấp", "§f150 LTTC", "§7150", "§d3 Đan ngẫu nhiên"},
                {"§6§lThẻ Tướng Hiếm", "§f500 LTTC", "§7500", "§63 Thẻ Tướng ngẫu nhiên"},
                {"§c§lThú Cưỡi Hỏa Kỳ Lân", "§f800 LTTC", "§7800", "§cThú cưỡi vĩnh viễn"}
        };
        int[] slots = {19, 21, 23, 25, 31};
        for (int i = 0; i < offers.length && i < slots.length; i++) {
            final String name = offers[i][0];
            final long cost = Long.parseLong(offers[i][2].replace("§7", "").replace("§a", "").replace("§6", "").replace("§d", "").replace("§c", "").replace("§f", ""));
            ItemStack icon = new ItemStack(i == 0 || i == 1 ? Material.EMERALD : (i == 2 ? Material.EXPERIENCE_BOTTLE : (i == 3 ? Material.NAME_TAG : Material.SADDLE)));
            var meta = icon.getItemMeta();
            if (meta != null) {
                meta.displayName(TextStyle.legacyAllowBold(name));
                meta.setLore(java.util.Arrays.asList("§7Giá: §6" + cost + " LTTC", "§7" + offers[i][3], "", "§e▸ Bấm để mua"));
                icon.setItemMeta(meta);
            }
            base.buttonNoDebounce(menu, slots[i], icon, pl -> {
                if (lttcOf(pl) < cost) { pl.closeInventory(); msg(pl, "§cKhông đủ Linh Thạch Thượng Cổ (cần §e" + cost + " LTTC§c)."); return; }
                addLttc(pl, -cost);
                // trao quà đơn giản: Linh Thạch cho túi; các gói khác cộng item
                if (name.contains("Linh Thạch")) {
                    long gems = name.contains("Lớn") ? 20000L : 8000L;
                    if (economy() != null) economy().deposit(pl.getUniqueId(), gems, "donateshop");
                    msg(pl, "§aĐã mua " + name + " §7— nhận §e" + gems + " Linh Thạch.");
                } else if (name.contains("Rương")) {
                    try { Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "chetao give " + pl.getName()); } catch (Throwable ignored) { }
                    msg(pl, "§aĐã mua " + name + " §7— kiểm tra túi đồ.");
                } else if (name.contains("Thẻ Tướng")) {
                    try { Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "thebai give " + pl.getName() + " 3"); } catch (Throwable ignored) { }
                    msg(pl, "§aĐã mua " + name + " §7— nhận 3 lượt Thẻ Bài.");
                }
                msg(pl, "§7Số dư LTTC còn lại: §6" + lttcOf(pl));
            });
        }
        // Thông tin số dư
        ItemStack info = new ItemStack(Material.GOLD_INGOT);
        var im = info.getItemMeta();
        if (im != null) {
            im.displayName(TextStyle.legacyAllowBold("§6✦ Ví Linh Thạch Thượng Cổ ✦"));
            im.setLore(java.util.Arrays.asList("§fSố dư: §6" + lttcOf(p) + " LTTC", "§7Nạp mã: §e/donate <mã>", "§71đ = 2 LTTC"));
            info.setItemMeta(im);
        }
        menu.getInventory().setItem(13, info);
        base.setCloseAt(menu, 53);
        menus.open(p, menu);
        return true;
    }

'''
    if anchor in s and 'private boolean handleDonateShop(' not in s:
        s = s.replace(anchor, method + anchor, 1)
        print('handleDonateShop added')
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
else:
    print('handleDonateShop already')

# plugin.yml
py = 'PROJECTS/PhongCore/core/src/main/resources/plugin.yml'
sy = io.open(py, encoding='utf-8').read()
if '  donateshop:' not in sy:
    sy = sy.replace('  tongmon:', '''  donateshop:
    description: Cửa hàng đổi Linh Thạch Thượng Cổ (LTTC)
    usage: /donateshop
    aliases: [shopdonate, cuahangdonate]
    permission: phong.info
  tongmon:''', 1)
    io.open(py, 'w', encoding='utf-8', newline='\n').write(sy)
    print('plugin.yml donateshop added')
else:
    print('plugin.yml already')
print('DONE')
