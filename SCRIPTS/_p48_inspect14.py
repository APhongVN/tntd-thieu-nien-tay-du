# -*- coding: utf-8 -*-
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
g = io.open('PROJECTS/PhongNpc/src/main/java/vn/tntd/npc/NpcGui.java', encoding='utf-8').read()
print(len(g)); print(g[:4200])
b = io.open('PROJECTS/PhongBot/src/main/java/vn/tntd/bot/PhongBotPlugin.java', encoding='utf-8').read()
i = b.find('private String keysHealthText')
print('--- keysHealthText ---'); print(b[i:i+900])
print('--- bot menus ---')
print('menus' in b, 'core.menus()' in b)
