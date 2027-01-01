# -*- coding: utf-8 -*-
import io, sys, os, glob
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
print('=== CultivationService ===')
for f in glob.glob('PROJECTS/PhongCore/core-api/src/main/java/vn/aphongvn/phong/api/CultivationService.java'):
    print(io.open(f, encoding='utf-8').read()[:1800])
print('=== PhongWorld plugin.yml ===')
print(io.open('PROJECTS/PhongWorld/src/main/resources/plugin.yml', encoding='utf-8').read()[:1200])
print('=== BossPlugin admin ===')
b = io.open('PROJECTS/PhongBoss/src/main/java/vn/tntd/boss/PhongBossPlugin.java', encoding='utf-8').read()
i = b.find('registerAdmin')
print(b[i:i+1800] if i >= 0 else b[:1500])
print('=== ESGUI in repo ===')
for root, dirs, files in os.walk('PROJECTS'):
    if 'EconomyShopGUI' in root or any('Shop' in x and x.endswith('.yml') for x in files):
        for x in files:
            if x.endswith('.yml'):
                print(os.path.join(root, x))
for root, dirs, files in os.walk('STAGING'):
    if 'EconomyShopGUI' in root:
        continue
print('=== lint_ui_text cfg scan ===')
l = io.open('SCRIPTS/lint_ui_text.py', encoding='utf-8', errors='replace').read()
for line in l.splitlines():
    if 'cfg_bold' in line or 'config' in line or 'sections' in line:
        print(line[:160])
