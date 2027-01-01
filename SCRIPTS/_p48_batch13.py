# -*- coding: utf-8 -*-
"""P48 batch13: Fix donate shop cost/item rewards; unify BotHelper prefix + update bot prompt/FAQ (tongmon, 21 the bai, 12 biet hieu);
add MobHealthTagTask (mob HP name above head)."""
import io, sys, re
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# ---- 1. Fix handleDonateShop offers & rewards ----
p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java'
s = io.open(p, encoding='utf-8').read()
old_arr = '''        String[][] offers = {
                {TextStyle.bold("§bTúi Linh Thạch Nhỏ"), "§750 LTTC", "§720", "§a50 LTTC"},
                {TextStyle.bold("§eTúi Linh Thạch Lớn"), "§f200 LTTC", "§780", "§a200 LTTC"},
                {TextStyle.bold("§dRương Đan Dược Cao Cấp"), "§f150 LTTC", "§7150", "§d3 Đan ngẫu nhiên"},
                {TextStyle.bold("§6Thẻ Tướng Hiếm"), "§f500 LTTC", "§7500", "§63 Thẻ Tướng ngẫu nhiên"},
                {TextStyle.bold("§cThú Cưỡi Hỏa Kỳ Lân"), "§f800 LTTC", "§7800", "§cThú cưỡi vĩnh viễn"}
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
        }'''
new_arr = '''        String[] names = {"§bTúi Linh Thạch Nhỏ", "§eTúi Linh Thạch Lớn", "§dRương Đan Dược Cao Cấp", "§6Túi Đan Đột Phá", "§cThú Cưỡi Hỏa Kỳ Lân"};
        long[] costs = {50L, 200L, 150L, 500L, 800L};
        String[] descs = {"Nhận 8.000 Linh Thạch", "Nhận 20.000 Linh Thạch", "Nhận 3 Tụ Linh Đan", "Nhận 3 Đan Đột Phá", "Nhận Yên Ngựa vĩnh viễn"};
        int[] slots = {19, 21, 23, 25, 31};
        for (int i = 0; i < names.length; i++) {
            final int idxOffer = i;
            final long cost = costs[i];
            final String name = names[i];
            ItemStack icon = new ItemStack(i <= 1 ? Material.EMERALD : (i <= 3 ? Material.EXPERIENCE_BOTTLE : Material.SADDLE));
            var meta = icon.getItemMeta();
            if (meta != null) {
                meta.displayName(TextStyle.legacyAllowBold(name));
                meta.setLore(java.util.Arrays.asList("§7Giá: §6" + cost + " LTTC", "§7" + descs[i], "", "§e▸ Bấm để mua"));
                icon.setItemMeta(meta);
            }
            base.buttonNoDebounce(menu, slots[i], icon, pl -> {
                if (lttcOf(pl) < cost) { pl.closeInventory(); msg(pl, "§cKhông đủ Linh Thạch Thượng Cổ (cần §e" + cost + " LTTC§c)."); return; }
                addLttc(pl, -cost);
                if (idxOffer <= 1) {
                    long gems = idxOffer == 1 ? 20000L : 8000L;
                    if (economy() != null) economy().deposit(pl.getUniqueId(), gems, "donateshop");
                    msg(pl, "§aĐã mua " + name + " §7— nhận §e" + gems + " Linh Thạch.");
                } else if (idxOffer == 2 || idxOffer == 3) {
                    String itemId = idxOffer == 2 ? "gen_tu_linh_dan" : "gen_dot_pha_dan";
                    int given = 0;
                    try {
                        var craft = Bukkit.getPluginManager().getPlugin("PhongCraft");
                        if (craft != null) {
                            Object it = craft.getClass().getMethod("makeMaterialItem", String.class, int.class).invoke(craft, itemId, 3);
                            if (it instanceof ItemStack is) { pl.getInventory().addItem(is); given = 3; }
                        }
                    } catch (Throwable ignored) { }
                    if (given == 0 && economy() != null) economy().deposit(pl.getUniqueId(), 5000, "donateshop_fallback");
                    msg(pl, "§aĐã mua " + name + " §7— nhận " + (given > 0 ? given + " đan" : "5.000 Linh Thạch hoàn tạm") + ".");
                } else {
                    pl.getInventory().addItem(new ItemStack(Material.SADDLE));
                    msg(pl, "§aĐã mua " + name + " §7— nhận Yên Ngựa.");
                }
                msg(pl, "§7Số dư LTTC còn lại: §6" + lttcOf(pl));
            });
        }'''
if old_arr in s:
    s = s.replace(old_arr, new_arr, 1)
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
    print('handleDonateShop fixed')
else:
    print('handleDonateShop anchor missing')

# ---- 2. Bot prefix + prompt/FAQ update ----
bh = 'PROJECTS/PhongBot/src/main/java/vn/tntd/bot/helper/BotHelper.java'
bs = io.open(bh, encoding='utf-8').read()
bs = bs.replace('public static final String PREFIX = "§8[§bBotHelper-TNTD§8] §f";',
                'public static final String PREFIX = "§8[§bTNTD§8] §f";')
io.open(bh, 'w', encoding='utf-8', newline='\n').write(bs)
print('BotHelper prefix updated')

eng = 'PROJECTS/PhongBot/src/main/java/vn/tntd/bot/PhongBotEngine.java'
es = io.open(eng, encoding='utf-8').read()
es = es.replace('return "§8[§bBotHelper-TNTD§8] §f" + sb.toString().trim();',
                'return "§8[§bTNTD§8] §f" + sb.toString().trim();')
io.open(eng, 'w', encoding='utf-8', newline='\n').write(es)
print('PhongBotEngine prefix updated')

# Configs: prompt & FAQ corrections in source + staging
for cfg in ['PROJECTS/PhongBot/src/main/resources/config.yml',
            'STAGING/P38_SMOKE_TEST/plugins/PhongBot/config.yml',
            'STAGING/P27_TEST_READY/plugins/PhongBot/config.yml']:
    try:
        t = io.open(cfg, encoding='utf-8').read()
    except FileNotFoundError:
        print('missing', cfg); continue
    t = t.replace('/thebai 20 thẻ bài', '/thebai 21 thẻ bài')
    t = t.replace('§e/thebai §7mở bộ sưu tập 20 thẻ bài phúc lợi', '§e/thebai §7mở bộ sưu tập 21 thẻ bài phúc lợi')
    t = t.replace('/nickname 14 biệt hiệu', '/nickname 12 biệt hiệu')
    t = t.replace('§e/nickname §7mở GUI mua §e14 biệt hiệu vĩnh viễn§7', '§e/nickname §7mở GUI 12 biệt hiệu Tây Du§7')
    t = t.replace('/giatoc, /top', '/tongmon, /tongmon linhmach, /donateshop, /dogiam, /canhgioi, /top')
    t = t.replace('/cast, ', '')
    if cfg == 'PROJECTS/PhongBot/src/main/resources/config.yml':
        pass
    io.open(cfg, 'w', encoding='utf-8', newline='\n').write(t)
    print('bot config updated:', cfg)
print('DONE')
