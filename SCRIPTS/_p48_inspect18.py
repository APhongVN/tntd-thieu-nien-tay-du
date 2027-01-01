# -*- coding: utf-8 -*-
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

print('=== Bot liveServerData definition ===')
pb = io.open('PROJECTS/PhongBot/src/main/java/vn/tntd/bot/PhongBotPlugin.java', encoding='utf-8').read()
i = pb.find('private String liveServerData')
if i < 0:
    i = pb.find('liveServerData(String')
print(pb[i:i+2600] if i>=0 else 'not found')

print('=== Bot config FAQ tail ===')
b = io.open('STAGING/P38_SMOKE_TEST/plugins/PhongBot/config.yml', encoding='utf-8').read()
print(b[2000:5688])

print('=== Pack items skill/flag ===')
import glob
for f in sorted(glob.glob('RESOURCEPACKS/tntd_pack/assets/tntd/items/*.json')):
    n = f.split('\\')[-1]
    if any(k in n for k in ['skill','flag','gen_','realm','race','boss']):
        print(n)
