# -*- coding: utf-8 -*-
import io
p = 'PROJECTS/PhongCraft/src/main/java/vn/tntd/craft/MaterialService.java'
s = io.open(p, encoding='utf-8').read()
s = s.replace('''            if (core != null && core.sects() != null && core.sects().sectOf(p) != null && !core.sects().sectOf(p).isBlank()) {
                String idTxt = String.valueOf(e.getItem().getItemMeta() != null && e.getItem().getItemMeta().getPersistentDataContainer() != null ? e.getItem().getItemMeta().getPersistentDataContainer().get(new NamespacedKey(plugin, "phong_item_id"), PersistentDataType.STRING) : "");
                if (idTxt.startsWith("gen_") || idTxt.contains("_dan")) core.sects().addAlchemyPoint(p, 50L);
            }''', '''            org.bukkit.entity.Player pl2 = e.getPlayer();
            if (core != null && core.sects() != null && core.sects().sectOf(pl2) != null && !core.sects().sectOf(pl2).isBlank()) {
                String idTxt = String.valueOf(it.getItemMeta() != null && it.getItemMeta().getPersistentDataContainer() != null ? it.getItemMeta().getPersistentDataContainer().get(new NamespacedKey(plugin, "phong_item_id"), org.bukkit.persistence.PersistentDataType.STRING) : "");
                if (idTxt.startsWith("gen_") || idTxt.contains("_dan")) core.sects().addAlchemyPoint(pl2, 50L);
            }''')
io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
print('fixed')
