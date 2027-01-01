# -*- coding: utf-8 -*-
import io, sys, os, glob
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

print('=== NPC world lines ===')
s = io.open('STAGING/P38_SMOKE_TEST/plugins/PhongNpc/config.yml', encoding='utf-8').read()
import re
for m in re.finditer(r'- id: (\S+)\n(?:.*\n){0,20}?    world: "([^"]+)"', s):
    print(m.group(1), m.group(2))
print('=== RpgGui openHeroShop ===')
r = io.open('PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/RpgGui.java', encoding='utf-8').read()
i = r.find('public void openHeroShop(Player p)')
print(r[i:i+4200])
print('=== SettingsGui / RpgPlaceholders ===')
rp = io.open('PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/RpgPlaceholders.java', encoding='utf-8').read()
print(rp[:1200])
print('=== Pack item model files ===')
for f in sorted(glob.glob('RESOURCEPACKS/tntd_pack/assets/tntd/items/*.json'))[:40]:
    print(f.split('\\')[-1])
