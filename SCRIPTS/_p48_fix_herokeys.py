# -*- coding: utf-8 -*-
import io
p = 'PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/RpgService.java'
s = io.open(p, encoding='utf-8').read()
s = s.replace('var key = new org.bukkit.NamespacedKey("tntd", "hero_token");', 'var key = new org.bukkit.NamespacedKey(plugin, "hero_token");')
io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
print('key fixed')
