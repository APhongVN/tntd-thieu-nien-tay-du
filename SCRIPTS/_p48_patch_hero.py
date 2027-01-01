# -*- coding: utf-8 -*-
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

def patch(path, old, new, count=1):
    s = io.open(path, encoding='utf-8').read()
    if old not in s:
        print('NOT FOUND in', path, '::', old[:70].replace('\n', '\\n'))
        return False
    s = s.replace(old, new, count)
    io.open(path, 'w', encoding='utf-8', newline='\n').write(s)
    print('PATCHED', path)
    return True

# 1. RpgGui hero skull: use public PlayerProfile interface + SkullMeta.class (not meta.getClass())
p = 'PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/RpgGui.java'
old = '''            String tex = cachedHeroTextures.get(hero);
            if (tex == null || tex.isEmpty()) return;
            java.util.UUID id = java.util.UUID.nameUUIDFromBytes(("tntd_hero_" + hero).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            Object profile;
            try {
                profile = Bukkit.class.getMethod("createProfile", java.util.UUID.class, String.class)
                        .invoke(null, id, "TNTDHero");
            } catch (Throwable t1) {
                profile = Bukkit.getServer().getClass().getMethod("createProfile", java.util.UUID.class, String.class)
                        .invoke(Bukkit.getServer(), id, "TNTDHero");
            }
            Class<?> ppCls = Class.forName("com.destroystokyo.paper.profile.ProfileProperty");
            Object prop = ppCls.getConstructor(String.class, String.class).newInstance("textures", tex);
            profile.getClass().getMethod("setProperty", ppCls).invoke(profile, prop);
            sm.getClass().getMethod("setPlayerProfile", Class.forName("com.destroystokyo.paper.profile.PlayerProfile"))
                    .invoke(sm, profile);'''
new = '''            String tex = cachedHeroTextures.get(hero);
            if (tex == null || tex.isEmpty()) return;
            java.util.UUID id = java.util.UUID.nameUUIDFromBytes(("tntd_hero_" + hero).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            // P48: dùng interface công khai (PlayerProfile/SkullMeta) — lớp CraftMetaSkull không public
            // nên reflection Method.invoke trên meta.getClass() bị IllegalAccessException trên Java 25.
            Class<?> profileCls = Class.forName("com.destroystokyo.paper.profile.PlayerProfile");
            Object profile = Bukkit.class.getMethod("createProfile", java.util.UUID.class, String.class)
                    .invoke(null, id, "TNTDHero");
            Class<?> propCls = Class.forName("com.destroystokyo.paper.profile.ProfileProperty");
            Object prop = propCls.getConstructor(String.class, String.class).newInstance("textures", tex);
            profileCls.getMethod("setProperty", propCls).invoke(profile, prop);
            org.bukkit.inventory.meta.SkullMeta.class.getMethod("setPlayerProfile", profileCls)
                    .invoke(sm, profile);'''
patch(p, old, new)

# 2. HeroItems: hero token + skill lore + weapon material (banner) + hide flags + lore cleanup
p = 'PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/HeroItems.java'
# starter flag weapon -> BANNER material + hidden flags + lore simpler
old = '''    public ItemStack makeStarterFlagWeapon(Player owner) {
        ItemStack it = new ItemStack(Material.GOLDEN_SWORD);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.legacyAllowBold(TextStyle.gradientHex("✦ Thương Thiên Chiến Kỳ ✦", "#FDE68A", "#F97316", true)));
            List<String> lore = List.of(
                    LoreComposer.ornateSection("Thương Thiên Chiến Kỳ", "§6", "§e", 32),
                    "§7Chiến kỳ khai thiên, dẫn lối hành giả bước vào Tây Du.",
                    "",
                    LoreComposer.section("Chỉ Số", "§8", "§6", 32),
                    "  §c⚔ Sát Thương: §f12 §c(+6 Dọn Quái)",
                    "  §c⚔ Công Kích [PvE]: §a+12%",
                    "  §c❤ Máu Tối Đa: §a+20",
                    "",
                    LoreComposer.section("Cẩm Thuật", "§8", "§b", 32),
                    "  §e⚡ Kích Hoạt: §fĐánh Thường §7(Tăng 5% ST mỗi đòn, tối đa 5 lớp)",
                    "  §e⚡ Bị Động: §fThương Thiên Hộ Thể §7(+2 Giáp khi cầm tay)",
                    "",
                    LoreComposer.section("Ô Ngọc", "§8", "§d", 32),
                    "  §8◈ §7Ô Ngọc [ATK] Trống",
                    "  §8◈ §7Ô Ngọc [ATK] Trống",
                    "  §8◈ §7Ô Ngọc [DEF] Trống",
                    "  §8◈ §7Ô Ngọc [CRIT] Trống",
                    "",
                    "§6✦ Phẩm Chất: §ePhàm Khí §8· §fKhởi Đầu",
                    "§8✦ TNTD ✦"
            );
            LoreComposer.apply(meta, lore);
            meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "flag_weapon"), PersistentDataType.STRING, "starter");
            meta.setUnbreakable(true);
            it.setItemMeta(meta);
        }
        ItemModelUtil.apply(it, "flag_weapon_default");
        return it;
    }'''
new = '''    public ItemStack makeStarterFlagWeapon(Player owner) {
        // P48: vũ khí là BANNER (người chơi yêu cầu), tên là tên vũ khí (không gọi "Cờ"),
        // ẩn hiệu ứng banner khi cầm tay bằng HIDE_ADDITIONAL_TOOLTIP + unbreakable.
        ItemStack it = new ItemStack(Material.BANNER);
        try {
            org.bukkit.block.banner.Pattern p0 = new org.bukkit.block.banner.Pattern(
                    org.bukkit.DyeColor.RED, org.bukkit.block.banner.PatternType.BASE);
            org.bukkit.block.banner.Pattern p1 = new org.bukkit.block.banner.Pattern(
                    org.bukkit.DyeColor.YELLOW, org.bukkit.block.banner.PatternType.STRIPE_MIDDLE);
            org.bukkit.block.banner.Pattern p2 = new org.bukkit.block.banner.Pattern(
                    org.bukkit.DyeColor.ORANGE, org.bukkit.block.banner.PatternType.CROSS);
            var bmeta = (org.bukkit.inventory.meta.BannerMeta) it.getItemMeta();
            if (bmeta != null) {
                bmeta.addPattern(p0); bmeta.addPattern(p1); bmeta.addPattern(p2);
                it.setItemMeta(bmeta);
            }
        } catch (Throwable ignored) { }
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.displayName(TextStyle.legacyAllowBold(TextStyle.gradientHex("✦ Thương Thiên Thần Đao ✦", "#FDE68A", "#F97316", true)));
            List<String> lore = List.of(
                    LoreComposer.ornateSection("Thương Thiên Thần Đao", "§6", "§e", 32),
                    "§7Thần đao khai thiên, dẫn lối hành giả bước vào Tây Du.",
                    "",
                    LoreComposer.section("Chỉ Số", "§8", "§6", 32),
                    "§c⚔ Sát Thương: §f12 §8· §aDọn Quái +6",
                    "§c⚔ PvE: §a+12% §8· §c❤ Máu: §a+20",
                    "",
                    LoreComposer.section("Cẩm Thuật", "§8", "§b", 32),
                    "§e⚡ Kích Hoạt: §fĐánh Thường §7(Tăng 5% ST mỗi đòn, tối đa 5 lớp)",
                    "§e⚡ Bị Động: §fThương Thiên Hộ Thể §7(+2 Giáp khi cầm tay)",
                    "",
                    LoreComposer.section("Ô Ngọc", "§8", "§d", 32),
                    "§8◈ §fÔ Ngọc [ATK] [Trống]",
                    "§8◈ §fÔ Ngọc [ATK] [Trống]",
                    "§8◈ §fÔ Ngọc [DEF] [Trống]",
                    "§8◈ §fÔ Ngọc [CRIT] [Trống]",
                    "",
                    "§8Cường Hóa: §e+0§8/§e12"
            );
            LoreComposer.apply(meta, lore);
            meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "flag_weapon"), PersistentDataType.STRING, "starter");
            meta.setUnbreakable(true);
            // Ẩn mọi dòng thuộc tính vanilla + hiệu ứng banner trên vũ khí khi cầm tay
            try {
                org.bukkit.inventory.meta.ItemMeta.class
                        .getMethod("addItemFlags", org.bukkit.inventory.ItemFlag[].class)
                        .invoke(meta, (Object) new org.bukkit.inventory.ItemFlag[]{
                                org.bukkit.inventory.ItemFlag.HIDE_ATTRIBUTES,
                                org.bukkit.inventory.ItemFlag.HIDE_UNBREAKABLE,
                                org.bukkit.inventory.ItemFlag.HIDE_ENCHANTS,
                                org.bukkit.inventory.ItemFlag.HIDE_ADDITIONAL_TOOLTIP,
                                org.bukkit.inventory.ItemFlag.HIDE_POTION_EFFECTS
                        });
            } catch (Throwable ignored) { }
            it.setItemMeta(meta);
        }
        ItemModelUtil.apply(it, "flag_weapon_default");
        return it;
    }'''
patch(p, old, new)
