# -*- coding: utf-8 -*-
import io
p = 'PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/HeroItems.java'
s = io.open(p, encoding='utf-8').read()

s = s.replace('ItemStack it = new ItemStack(Material.BANNER);',
              'Material bannerMat = Material.matchMaterial("BANNER");\n'
              '        if (bannerMat == null) bannerMat = Material.matchMaterial("WHITE_BANNER");\n'
              '        ItemStack it = new ItemStack(bannerMat == null ? Material.GOLDEN_SWORD : bannerMat);')

s = s.replace('''            org.bukkit.block.banner.Pattern p0 = new org.bukkit.block.banner.Pattern(
                    org.bukkit.DyeColor.RED, org.bukkit.block.banner.PatternType.BASE);''',
'''            org.bukkit.block.banner.PatternType baseType;
            try { baseType = org.bukkit.block.banner.PatternType.valueOf("BASE"); }
            catch (Throwable t) { baseType = org.bukkit.block.banner.PatternType.STRIPE_BOTTOM; }
            org.bukkit.block.banner.Pattern p0 = new org.bukkit.block.banner.Pattern(
                    org.bukkit.DyeColor.RED, baseType);''')

old = '''            try {
                org.bukkit.inventory.meta.ItemMeta.class
                        .getMethod("addItemFlags", org.bukkit.inventory.ItemFlag[].class)
                        .invoke(meta, (Object) new org.bukkit.inventory.ItemFlag[]{
                                org.bukkit.inventory.ItemFlag.HIDE_ATTRIBUTES,
                                org.bukkit.inventory.ItemFlag.HIDE_UNBREAKABLE,
                                org.bukkit.inventory.ItemFlag.HIDE_ENCHANTS,
                                org.bukkit.inventory.ItemFlag.HIDE_ADDITIONAL_TOOLTIP,
                                org.bukkit.inventory.ItemFlag.HIDE_POTION_EFFECTS
                        });
            } catch (Throwable ignored) { }'''
new = '''            try {
                // P48: ẩn mọi dòng thuộc tính vanilla + hiệu ứng banner khi cầm tay (reflection an toàn 1.16-1.21)
                Class<?> flagCls = Class.forName("org.bukkit.inventory.ItemFlag");
                java.util.List<Object> flags = new java.util.ArrayList<>();
                for (String fn : new String[]{"HIDE_ATTRIBUTES", "HIDE_UNBREAKABLE", "HIDE_ENCHANTS", "HIDE_ADDITIONAL_TOOLTIP", "HIDE_POTION_EFFECTS"}) {
                    try { flags.add(flagCls.getField(fn).get(null)); } catch (Throwable ignored2) { }
                }
                if (!flags.isEmpty()) {
                    Object arr = java.lang.reflect.Array.newInstance(flagCls, flags.size());
                    for (int fi = 0; fi < flags.size(); fi++) java.lang.reflect.Array.set(arr, fi, flags.get(fi));
                    org.bukkit.inventory.meta.ItemMeta.class.getMethod("addItemFlags", arr.getClass()).invoke(meta, arr);
                }
            } catch (Throwable ignored) { }'''
assert old in s
s = s.replace(old, new)
io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
print('patched')
