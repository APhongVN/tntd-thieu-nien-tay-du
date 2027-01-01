# -*- coding: utf-8 -*-
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
b = 'STAGING/P38_SMOKE_TEST/plugins/EconomyShopGUI/shops/'
import os
for f in os.listdir(b):
    print('SHOP:', f)
print(io.open(b + 'Food.yml', encoding='utf-8', errors='replace').read()[:1500] if os.path.exists(b + 'Food.yml') else 'no Food.yml')
c = io.open('PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/CoreMenu.java', encoding='utf-8').read()
print('--- CoreMenu body excerpt ---')
print(c[2500:7000])
