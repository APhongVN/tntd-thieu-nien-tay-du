# -*- coding: utf-8 -*-
import io, sys, os
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
base = 'STAGING/P38_SMOKE_TEST/plugins/EconomyShopGUI/'
for f in os.listdir(base):
    print('F:', f)
cfg = io.open(base + 'config.yml', encoding='utf-8', errors='replace').read()
i = cfg.find('sections')
print('--- cfg sections ---')
print(cfg[max(0, i-200):i+1800] if i >= 0 else cfg[:1500])
print('--- BossGui head ---')
b = io.open('PROJECTS/PhongBoss/src/main/java/vn/tntd/boss/BossGui.java', encoding='utf-8').read()
print(len(b))
print(b[:2200])
print('--- handleAdmin ---')
c = io.open('PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java', encoding='utf-8').read()
j = c.find('private boolean handleAdmin(')
print(c[j:j+2000])
