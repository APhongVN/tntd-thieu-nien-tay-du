# -*- coding: utf-8 -*-
import io, sys, os, re, glob
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

print('=== cast command ===')
for f in glob.glob('PROJECTS/*/src/main/resources/plugin.yml') + glob.glob('PROJECTS/PhongCore/core/src/main/resources/plugin.yml'):
    t = io.open(f, encoding='utf-8', errors='replace').read()
    if 'cast' in t:
        for l in t.splitlines():
            if 'cast' in l: print(f, '::', l.strip())

print('=== mob health name tag existing ===')
for f in glob.glob('PROJECTS/**/*.java', recursive=True):
    t = io.open(f, encoding='utf-8', errors='replace').read()
    if 'setCustomNameVisible(true)' in t and ('health' in t.lower() or 'mau' in t.lower()):
        print(f)

print('=== thongbao handler ===')
r = io.open('PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/RankPerksHandler.java', encoding='utf-8', errors='replace').read()
i = r.find('handleThongBao')
print(r[i:i+1500])

print('=== RealmWorldService teleport ===')
w = io.open('PROJECTS/PhongWorld/src/main/java/vn/tntd/world/RealmWorldService.java', encoding='utf-8', errors='replace').read()
print(len(w))
for m in re.finditer(r'strikeLightning|END_ROD|teleport|3 giây|3000|cooldown', w):
    pass
i = w.find('strikeLightning')
print(w[max(0,i-900):i+900] if i >= 0 else 'no lightning in RealmWorldService')

print('=== MiniMOTD main.conf ===')
for p in ['STAGING/P38_SMOKE_TEST/plugins/MiniMOTD/main.conf', 'STAGING/P27_TEST_READY/plugins/MiniMOTD/main.conf']:
    if os.path.exists(p):
        t = io.open(p, encoding='utf-8', errors='replace').read()
        print(p, len(t)); print(t[:1200])

print('=== BetterModel config ===')
for p in glob.glob('STAGING/P38_SMOKE_TEST/plugins/BetterModel/*.yml'):
    t = io.open(p, encoding='utf-8', errors='replace').read()
    print(p, 'pack:', [l.strip() for l in t.splitlines() if 'pack' in l][:10])
