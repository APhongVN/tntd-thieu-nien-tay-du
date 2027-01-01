# -*- coding: utf-8 -*-
import io, sys, os, re
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

print('=== server.properties online-mode (P38/P27/P28) ===')
for p in ['STAGING/P38_SMOKE_TEST/server.properties', 'STAGING/P27_TEST_READY/server.properties', 'RELEASES/P28_STAGING_READY/server.properties']:
    if os.path.exists(p):
        t = io.open(p, encoding='utf-8', errors='ignore').read()
        m = re.search(r'online-mode=.*', t)
        rp = re.search(r'require-resource-pack=.*', t)
        print(p, m.group(0) if m else 'none', rp.group(0) if rp else 'none')

print('=== shops item counts ===')
for f in os.listdir('STAGING/P38_SMOKE_TEST/plugins/EconomyShopGUI/shops'):
    t = io.open('STAGING/P38_SMOKE_TEST/plugins/EconomyShopGUI/shops/' + f, encoding='utf-8', errors='ignore').read()
    print(f, 'buy_count=', len(re.findall(r'^\s+buy:', t, re.M)), 'materials=', len(re.findall(r'^\s+material:', t, re.M)))

print('=== SettingsGui ===')
s = io.open('PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/gui/SettingsGui.java', encoding='utf-8', errors='replace').read()
print(len(s)); print(s[:3500])

print('=== SettingsService ===')
ss = io.open('PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/gui/SettingsService.java', encoding='utf-8', errors='replace').read()
print(len(ss)); print(ss[:2400])
