# -*- coding: utf-8 -*-
import io, sys, os, json, glob
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

print('=== pack font tntd_rank_badges ===')
for p in glob.glob('RESOURCEPACKS/tntd_pack/assets/tntd/font/*'):
    print(p, os.path.getsize(p))
f = 'RESOURCEPACKS/tntd_pack/assets/tntd/font/tntd_rank_badges.json'
if os.path.exists(f):
    print(io.open(f, encoding='utf-8').read()[:1800])

print('=== Bot FAQ config keys ===')
b = io.open('STAGING/P38_SMOKE_TEST/plugins/PhongBot/config.yml', encoding='utf-8', errors='replace').read()
print(len(b)); print(b[:2000])

print('=== Bot liveServerData ===')
pb = io.open('PROJECTS/PhongBot/src/main/java/vn/tntd/bot/PhongBotPlugin.java', encoding='utf-8', errors='replace').read()
i = pb.find('liveServerData')
print(pb[i:i+2600] if i>=0 else 'none')

print('=== AuthMe spawn config ===')
for p in ['STAGING/P38_SMOKE_TEST/plugins/AuthMe/config.yml', 'STAGING/P27_TEST_READY/plugins/AuthMe/config.yml']:
    if os.path.exists(p):
        t = io.open(p, encoding='utf-8', errors='replace').read()
        for line in t.splitlines():
            if 'spawn' in line.lower() or 'teleportUnAuthed' in line:
                print(p, '::', line.strip())

print('=== Multiverse worlds.yml ===')
for p in glob.glob('STAGING/P38_SMOKE_TEST/plugins/Multiverse-Core/worlds.yml'):
    print(io.open(p, encoding='utf-8', errors='replace').read()[:1500])
