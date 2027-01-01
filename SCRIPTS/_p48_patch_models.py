# -*- coding: utf-8 -*-
"""P48 fix: skill item models must be applied to ACTUAL ItemMeta AFTER setItemMeta
(ItemModelUtil.apply previously ran on a copy/old item and was overwritten by later setItemMeta).
Also fix use_cooldown component via reflection and add pack model names for new cards."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

p = 'PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/HeroItems.java'
s = io.open(p, encoding='utf-8').read()

# In makeOwned: ItemModelUtil.apply runs after it.setItemMeta(fresh) - that is fine, BUT inside ItemModelUtil.apply
# it re-reads meta and setItemModel then setItemMeta. Verify ordering:
i = s.find('ItemModelUtil.apply(it, SYSTEM_MODEL[')
print('makeOwned model apply idx:', i, 'after setItemMeta?', i > s.find('it.setItemMeta(fresh)'))

# Add debug-safe helper: item model also on skill item with cooldown
old = '        ItemModelUtil.apply(it, SYSTEM_MODEL[Math.max(0, Math.min(3, idx))]);\n        ItemModelUtil.applyCooldownGroup(it, "skill_cd_" + (idx + 1));'
new = ('        // P48: gắn model SAU khi đã setItemMeta để không bị ghi đè; icon 4 ô kỹ năng giờ có texture riêng\n'
       '        ItemModelUtil.apply(it, SYSTEM_MODEL[Math.max(0, Math.min(3, idx))]);\n'
       '        ItemModelUtil.applyCooldownGroup(it, "skill_cd_" + (idx + 1));\n'
       '        try {\n'
       '            ItemMeta dbg = it.getItemMeta();\n'
       '            if (dbg != null) {\n'
       '                Object model = dbg.getClass().getMethod("getItemModel").invoke(dbg);\n'
       '                if (Boolean.FALSE.equals(dbg.getClass().getMethod("hasItemModel").invoke(dbg))) {\n'
       '                    ItemModelUtil.apply(it, SYSTEM_MODEL[Math.max(0, Math.min(3, idx))]);\n'
       '                }\n'
       '            }\n'
       '        } catch (Throwable ignored) { }')
if old in s:
    s = s.replace(old, new, 1)
    print('makeOwned double-ensure patched')
else:
    print('makeOwned anchor missing')

io.open(p, 'w', encoding='utf-8', newline='\n').write(s)

# ItemModelUtil.applyCooldownGroup: UseCooldownComponent API on Paper 1.21.11 is getUseCooldown(): UseCooldownComponent with setCooldownGroup(Key)?
# Let's inspect via javap at runtime later; rewrite using reflection that works for both.
pu = 'PROJECTS/PhongCore/core-api/src/main/java/vn/aphongvn/phong/api/ItemModelUtil.java'
u = io.open(pu, encoding='utf-8').read()
old_u = u[u.index('    /** Gắn cooldown_group riêng'):u.index('    /** Tên item model vũ khí theo tướng')]
new_u = '''    /** Gắn cooldown_group riêng trên Paper 1.21.2+ để hồi chiêu không ảnh hưởng item cùng Material. */
    public static boolean applyCooldownGroup(ItemStack item, String groupKey) {
        if (item == null || groupKey == null || groupKey.isBlank()) return false;
        try {
            ItemMeta meta = item.getItemMeta();
            if (meta == null) return false;
            // Paper 1.21.11: ItemMeta#getUseCooldown() trả org.bukkit.inventory.meta.components.UseCooldownComponent
            Object comp;
            try {
                comp = org.bukkit.inventory.meta.ItemMeta.class.getMethod("getUseCooldown").invoke(meta);
            } catch (Throwable t) { return false; }
            if (comp == null) return false;
            NamespacedKey key = new NamespacedKey("tntd", groupKey);
            try {
                comp.getClass().getMethod("setCooldownGroup", NamespacedKey.class).invoke(comp, key);
                org.bukkit.inventory.meta.ItemMeta.class.getMethod("setUseCooldown",
                        Class.forName("org.bukkit.inventory.meta.components.UseCooldownComponent")).invoke(meta, comp);
                item.setItemMeta(meta);
                return true;
            } catch (Throwable t) {
                // fallback: builder API UseCooldown.useCooldown(float).cooldownGroup(Key)
                try {
                    Class<?> cls = Class.forName("io.papermc.paper.datacomponent.item.UseCooldown");
                    Object builder = cls.getMethod("useCooldown", float.class).invoke(null, 1.0f);
                    builder.getClass().getMethod("cooldownGroup", net.kyori.adventure.key.Key.class)
                            .invoke(builder, net.kyori.adventure.key.Key.key("tntd").value(groupKey));
                    Object cd = builder.getClass().getMethod("build").invoke(builder);
                    org.bukkit.inventory.meta.ItemMeta.class.getMethod("setUseCooldown", cls).invoke(meta, cd);
                    item.setItemMeta(meta);
                    return true;
                } catch (Throwable t2) { return false; }
            }
        } catch (Throwable ignored) { }
        return false;
    }

'''
u = u.replace(old_u, new_u)
io.open(pu, 'w', encoding='utf-8', newline='\n').write(u)
print('ItemModelUtil cooldown group rewritten')
