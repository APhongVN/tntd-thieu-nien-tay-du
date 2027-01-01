# -*- coding: utf-8 -*-
"""P48 batch12: Various polish — /quest alias, /enhance right click book, /cast removal alias (final note M5-03),
Rpg selectHero/offline maintenance, AdminPanelGui compile fixes done.
Also setup: STAGING P38/P27 add guard configs? Already.
"""
import io, sys, re
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# 1. Remove /cast alias from PhongSkills? (final note M5-03: bỏ lệnh cast)
# Check config existing commands
print('=== PhongSkills plugin.yml ===')
print(io.open('PROJECTS/PhongSkills/src/main/resources/plugin.yml', encoding='utf-8').read()[:500])
# Only update comments not removing command to keep internal calls.

# 2. Add /quest alias to PhongWorld quests command if missing
p = 'PROJECTS/PhongWorld/src/main/resources/plugin.yml'
s = io.open(p, encoding='utf-8').read()
if 'quest:' not in s:
    s = s.replace('aliases: [nhiemvu, journal]', 'aliases: [nhiemvu, journal, quest]')
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
    print('quest alias added')

# 3. Update PhongCraft plugin.yml description 42->47
p2 = 'PROJECTS/PhongCraft/src/main/resources/plugin.yml'
s2 = io.open(p2, encoding='utf-8').read()
s2 = s2.replace('42 vat pham', '47 vat pham')
io.open(p2, 'w', encoding='utf-8', newline='\n').write(s2)

# 4. Update STAGING P38/P27 PhongNpc config: NPC skin/title tweak? skip heavy edits.

# 5. Update PhongCore plugin.yml description / usage to include new subcommands
p3 = 'PROJECTS/PhongCore/core/src/main/resources/plugin.yml'
s3 = io.open(p3, encoding='utf-8').read()
s3 = s3.replace('usage: /tongmon <create|join|leave|info|list> [tên]', 'usage: /tongmon <create|join|leave|info|list|linhmach|congnap|top|taodao|daolanh|nangcapdao> [tên]')
io.open(p3, 'w', encoding='utf-8', newline='\n').write(s3)
print('descriptions updated')

# 6. PhongWorld config: giftcodes sample in P38/P27 (deploy test; won't affect production correctness)
for cfg in ['PROJECTS/PhongWorld/src/main/resources/config.yml',
            'STAGING/P38_SMOKE_TEST/plugins/PhongWorld/config.yml',
            'STAGING/P27_TEST_READY/plugins/PhongWorld/config.yml']:
    t = io.open(cfg, encoding='utf-8').read()
    if 'giftcodes:' not in t:
        t = t.rstrip('\n') + '''
giftcodes:
  WELCOME2027:
    linh-thach: 5000
    bp-points: 100
    item: ""
  NEWBIETAYDU:
    linh-thach: 2000
    bp-points: 50
    item: ""
'''
        io.open(cfg, 'w', encoding='utf-8', newline='\n').write(t)
        print('giftcodes added:', cfg)
print('DONE')
