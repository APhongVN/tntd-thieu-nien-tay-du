# -*- coding: utf-8 -*-
"""P48 M3-02: rename 6 heroes per owner request, keep backwards-compatible normalizeHero aliases,
and update hero_skins.json keys (add new key, keep old key)."""
import io, os, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

RENAMES = [
    ("Nhị Lang Thần Dương Tiễn", "Dương Tiễn"),
    ("Quan Thế Âm Bồ Tát", "Quan Âm Bồ Tát"),
    ("Địa Tạng Vương Bồ Tát", "Địa Tạng Bồ Tát"),
    ("Thác Tháp Lý Thiên Vương", "Thác Tháp Thiên Vương"),
    ("Bạch Long Mã Tiểu Bạch", "Bạch Long"),
    ("Trấn Nguyên Tử Đại Tiên", "Trấn Nguyên Đại Tiên"),
]

targets = []
for root in ['PROJECTS/PhongRpg', 'PROJECTS/PhongSkills', 'PROJECTS/content', 'PROJECTS/PhongCore']:
    if not os.path.isdir(root): continue
    for dp, dn, fn in os.walk(root):
        if '/build' in dp.replace('\\','/') or '.gradle' in dp: continue
        for f in fn:
            if f.endswith(('.java', '.yml', '.json', '.txt')):
                targets.append(os.path.join(dp, f))

changed = []
for p in targets:
    try:
        s = io.open(p, encoding='utf-8').read()
    except Exception:
        continue
    s2 = s
    for old, new in RENAMES:
        s2 = s2.replace(old, new)
    if s2 != s:
        io.open(p, 'w', encoding='utf-8', newline='\n').write(s2)
        changed.append(p)
        print('RENAMED in', p)

# Normalize aliases in HeroCatalog: map old names -> new names (profile compatibility)
hc = 'PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/HeroCatalog.java'
s = io.open(hc, encoding='utf-8').read()
if 'OLD_ALIASES' not in s:
    anchor = '        if (t.equalsIgnoreCase("Hằng Ma")'
    assert anchor in s
    alias_code = ('        // P48: tương thích tên cũ trước khi đổi tên hiển thị\n'
                  '        switch (t) {\n'
                  '            case "Nhị Lang Thần Dương Tiễn": return "Dương Tiễn";\n'
                  '            case "Quan Thế Âm Bồ Tát": return "Quan Âm Bồ Tát";\n'
                  '            case "Địa Tạng Vương Bồ Tát": return "Địa Tạng Bồ Tát";\n'
                  '            case "Thác Tháp Lý Thiên Vương": return "Thác Tháp Thiên Vương";\n'
                  '            case "Bạch Long Mã Tiểu Bạch": return "Bạch Long";\n'
                  '            case "Trấn Nguyên Tử Đại Tiên": return "Trấn Nguyên Đại Tiên";\n'
                  '            default: break;\n'
                  '        }\n')
    s = s.replace(anchor, alias_code + anchor, 1)
    io.open(hc, 'w', encoding='utf-8', newline='\n').write(s)
    print('Added old-name aliases to HeroCatalog.normalizeHero')

# Update hero_skins.json in staging: add new keys pointing to same value (keep old keys for safety)
import json
for p in ['STAGING/P38_SMOKE_TEST/plugins/PhongRpg/hero_skins.json',
          'STAGING/P27_TEST_READY/plugins/PhongRpg/hero_skins.json']:
    if not os.path.isfile(p): continue
    d = json.load(io.open(p, encoding='utf-8'))
    for old, new in RENAMES:
        if old in d and new not in d:
            d[new] = d[old]
    io.open(p, 'w', encoding='utf-8', newline='\n').write(json.dumps(d, ensure_ascii=False, indent=1))
    print('updated skins keys:', p, len(d))

# Also update staging configs / plugin resources if any contain old names (e.g. Rpg configs)
for p in ['STAGING/P38_SMOKE_TEST/plugins/PhongRpg/config.yml',
          'STAGING/P27_TEST_READY/plugins/PhongRpg/config.yml',
          'STAGING/P38_SMOKE_TEST/plugins/PhongSkills/config.yml',
          'STAGING/P27_TEST_READY/plugins/PhongSkills/config.yml']:
    if not os.path.isfile(p): continue
    s = io.open(p, encoding='utf-8', errors='replace').read()
    s2 = s
    for old, new in RENAMES:
        s2 = s2.replace(old, new)
    if s2 != s:
        io.open(p, 'w', encoding='utf-8', newline='\n').write(s2)
        print('updated config:', p)
print('DONE', len(changed), 'files renamed')
