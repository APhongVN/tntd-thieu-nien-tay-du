# -*- coding: utf-8 -*-
import io, sys, re
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
s = io.open('PROJECTS/PhongNpc/src/main/java/vn/tntd/npc/NpcService.java', encoding='utf-8', errors='replace').read()
i = s.find('public void loadDefs')
print(s[i:i+2600])
p = io.open('PROJECTS/PhongNpc/src/main/java/vn/tntd/npc/PhongNpcPlugin.java', encoding='utf-8', errors='replace').read()
j = p.find('public boolean onCommand')
print('--- onCommand ---')
print(p[j:j+1800])
print('--- BotKeyManager methods ---')
import glob
for f in glob.glob('PROJECTS/PhongBot/src/main/java/vn/tntd/bot/*.java'):
    if 'Key' in f:
        t = io.open(f, encoding='utf-8', errors='replace').read()
        print(f.split('\\')[-1], [l.strip() for l in t.splitlines() if 'public ' in l][:15])
