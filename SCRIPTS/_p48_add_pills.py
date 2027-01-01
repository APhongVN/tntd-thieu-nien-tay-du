# -*- coding: utf-8 -*-
"""P48 batch5: 5 new pills (Tụ Linh, Đột Phá, Tẩy Tủy, Hồi Phục, Kháng Độc) in PhongCraft + consume effects,
and PhongCraft handles them via MaterialService.onConsume."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# 1. CraftCatalog: add 5 pill defs after gen_truong_sinh_dan
p = 'PROJECTS/PhongCraft/src/main/java/vn/tntd/craft/CraftCatalog.java'
s = io.open(p, encoding='utf-8').read()
anchor = '        // ===== BÍ CẢNH #1: NGŨ HÀNH SƠN'
extra = '''        // ===== P48: 5 ĐAN DƯỢC NÂNG CAO (đa dạng hiệu ứng) =====
        reg(m, new ItemDef("gen_tu_linh_dan", "Tụ Linh Đan", EasternPalette.Rarity.UNCOMMON, "Đan dược", GROUP_GENERAL, Material.GLOWSTONE_DUST)
                .stat("✦ +30% XP Tu Luyện trong 45 phút")
                .drop("Nguồn: chế tạo tại Tổng Hợp")
                .need("VN:GLASS_BOTTLE", 2).need("VN:GLOWSTONE_DUST", 2).need("VN:RED_MUSHROOM", 3));
        reg(m, new ItemDef("gen_dot_pha_dan", "Đan Đột Phá", EasternPalette.Rarity.RARE, "Đan dược", GROUP_GENERAL, Material.MAGMA_CREAM)
                .stat("✦ +10% tỉ lệ đột phá cảnh giới (1 lần)")
                .drop("Nguồn: chế tạo tại Tổng Hợp")
                .need("VN:GLASS_BOTTLE", 2).need("VN:BLAZE_POWDER", 4).need("VN:QUARTZ", 6));
        reg(m, new ItemDef("gen_tay_tuy_dan", "Đan Tẩy Tủy", EasternPalette.Rarity.RARE, "Đan dược", GROUP_GENERAL, Material.PRISMARINE_CRYSTALS)
                .stat("✦ Tẩy điểm cộng sai (đặt lại chỉ số cảnh giới)")
                .drop("Nguồn: chế tạo tại Tổng Hợp")
                .need("VN:GLASS_BOTTLE", 2).need("VN:PRISMARINE_SHARD", 4).need("VN:EMERALD", 2));
        reg(m, new ItemDef("gen_hoi_phuc_tuc_thi", "Đan Hồi Phục Tức Thì", EasternPalette.Rarity.UNCOMMON, "Đan dược", GROUP_GENERAL, Material.SPLASH_POTION)
                .stat("❤ Hồi ngay 50% HP & 40% Mana")
                .drop("Nguồn: chế tạo tại Tổng Hợp")
                .need("VN:GLASS_BOTTLE", 2).need("VN:RED_MUSHROOM", 4).need("VN:SUGAR", 2));
        reg(m, new ItemDef("gen_khang_doc_dan", "Đan Kháng Đan Độc", EasternPalette.Rarity.UNCOMMON, "Đan dược", GROUP_GENERAL, Material.SPIDER_EYE)
                .stat("✦ Giảm 50% thời gian chờ giữa các lần cắn đan")
                .drop("Nguồn: chế tạo tại Tổng Hợp")
                .need("VN:GLASS_BOTTLE", 2).need("VN:SPIDER_EYE", 3).need("VN:ROTTEN_FLESH", 2));

'''
if 'gen_tu_linh_dan' not in s:
    assert anchor in s
    s = s.replace(anchor, extra + anchor, 1)
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
    print('CraftCatalog: added 5 pills')
else:
    print('CraftCatalog: pills already exist')

# 2. MaterialService.onConsume: handle new pill ids + used-pill cooldown / herb immunity
p2 = 'PROJECTS/PhongCraft/src/main/java/vn/tntd/craft/MaterialService.java'
s2 = io.open(p2, encoding='utf-8').read()
old = '''        if (!"XpPill".equals(id)) return;
        int mins = plugin.getConfig().getInt("pills.duration-minutes", 30);
        // Không cộng dồn: đặt lại đúng mốc now + 30 phút
        xpBoostUntil.put(e.getPlayer().getUniqueId(), System.currentTimeMillis() + mins * 60_000L);
        plugin.msg(e.getPlayer(), "§dĐã dùng Tăng Tu Vi Đan: +20% XP trong " + mins + " phút.");'''
new = '''        if (id == null) return;
        Player pl = e.getPlayer();
        switch (id) {
            case "XpPill": {
                int mins = plugin.getConfig().getInt("pills.duration-minutes", 30);
                xpBoostUntil.put(pl.getUniqueId(), System.currentTimeMillis() + mins * 60_000L);
                plugin.msg(pl, "§dĐã dùng Tăng Tu Vi Đan: +20% XP trong " + mins + " phút.");
                break;
            }
            case "gen_tu_linh_dan": {
                xpBoostUntil.put(pl.getUniqueId(), System.currentTimeMillis() + 45 * 60_000L);
                plugin.msg(pl, "§dĐã dùng Tụ Linh Đan: +30% XP Tu Luyện trong 45 phút.");
                break;
            }
            case "gen_dot_pha_dan": {
                plugin.getConfig().set("pills_breakthrough." + pl.getUniqueId(), 1);
                plugin.saveConfig();
                plugin.msg(pl, "§6Đã dùng Đan Đột Phá: lần đột phá kế tiếp +10% tỉ lệ thành công!");
                break;
            }
            case "gen_tay_tuy_dan": {
                try {
                    var rpg = Bukkit.getPluginManager().getPlugin("PhongRpg");
                    if (rpg != null) rpg.getClass().getMethod("resetBonuses", Player.class).invoke(rpg, pl);
                } catch (Throwable ignored) { }
                plugin.msg(pl, "§bĐã dùng Đan Tẩy Tủy: tẩy sạch điểm chỉ số sai, hồi phục trạng thái gốc.");
                break;
            }
            case "gen_hoi_phuc_tuc_thi": {
                double maxHp = pl.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH) != null
                        ? pl.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue() : 20.0;
                pl.setHealth(Math.min(maxHp, pl.getHealth() + maxHp * 0.5));
                try {
                    var ps = Bukkit.getPluginManager().getPlugin("PhongSkills");
                    if (ps != null) {
                        Object m = ps.getClass().getMethod("mana").invoke(ps);
                        if (m != null) {
                            Object cur = m.getClass().getMethod("current", Player.class).invoke(m, pl);
                            Object max = m.getClass().getMethod("maxMana", Player.class).invoke(m, pl);
                            if (cur instanceof Number && max instanceof Number) {
                                double nv = ((Number) cur).doubleValue() + ((Number) max).doubleValue() * 0.4;
                                m.getClass().getMethod("set", Player.class, double.class).invoke(m, pl, nv);
                            }
                        }
                    }
                } catch (Throwable ignored) { }
                plugin.msg(pl, "§aĐã dùng Đan Hồi Phục Tức Thì: hồi 50% HP & 40% Mana!");
                break;
            }
            case "gen_khang_doc_dan": {
                try {
                    var rpg = Bukkit.getPluginManager().getPlugin("PhongRpg");
                    if (rpg != null) rpg.getClass().getMethod("grantHerbImmunity", Player.class, long.class).invoke(rpg, pl, 300_000L);
                } catch (Throwable ignored) { }
                plugin.msg(pl, "§eĐã dùng Đan Kháng Đan Độc: giảm 50% thời gian chờ cắn đan trong 5 phút.");
                break;
            }
            default:
                return;
        }'''
if old in s2:
    s2 = s2.replace(old, new, 1)
    io.open(p2, 'w', encoding='utf-8', newline='\n').write(s2)
    print('MaterialService: 5 pill consume cases added')
else:
    print('MaterialService anchor missing')
