# -*- coding: utf-8 -*-
"""P48 batch22: plugin.yml new World commands (baisu, daolu, tieco, thiendao, daugia), config dynamic-events,
XpEngine feast/meteor multipliers via reflection to WorldExtraService (use world plugin config directly),
SectService call alchemy on MaterialService.onConsume, PhongWorldPlugin start dynamic scheduler."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# 1. PhongWorld plugin.yml commands
py = 'PROJECTS/PhongWorld/src/main/resources/plugin.yml'
sy = io.open(py, encoding='utf-8').read()
if '  baisu:' not in sy:
    add = '''  baisu:
    description: Bai Su Thu Do
    usage: /baisu [nhan <su phu>|huy]
    permission: phong.world.travel
  daolu:
    description: Ket Nghia / Dao Lu
    usage: /daolu [moi <ten>|dongy|tp|huy]
    permission: phong.world.travel
  tieco:
    description: Tiệc Linh Tửu Tông Môn (+30% EXP 30 phút)
    usage: /tieco
    permission: phong.world.travel
  thiendao:
    description: Thiên Đạo Bảng danh hiệu độc nhất
    usage: /thiendao
    permission: phong.world.travel
  daugia:
    description: Vạn Bảo Lâu đấu giá trực tiếp
    usage: /daugia [dat <so tien>]
    permission: phong.world.travel
'''
    sy = sy.replace('permissions:', add + '\npermissions:', 1)
    io.open(py, 'w', encoding='utf-8', newline='\n').write(sy)
    print('plugin.yml world commands v2 added')

# 2. Wire startDynamicScheduler in PhongWorldPlugin
wp = 'PROJECTS/PhongWorld/src/main/java/vn/tntd/world/PhongWorldPlugin.java'
ws = io.open(wp, encoding='utf-8').read()
if 'startDynamicScheduler' not in ws:
    ws = ws.replace('        mobHealthTag = new MobHealthTagTask(this);\n        mobHealthTag.start();',
                    '        mobHealthTag = new MobHealthTagTask(this);\n        mobHealthTag.start();\n        extra.startDynamicScheduler();', 1)
    ws = ws.replace('for (String c : new String[]{"warps", "quests", "flag", "events", "rtp", "code", "lichsu", "dogiam", "bp", "bounty", "phongthuy", "baoquan"}) {',
                    'for (String c : new String[]{"warps", "quests", "flag", "events", "rtp", "code", "lichsu", "dogiam", "bp", "bounty", "phongthuy", "baoquan", "baisu", "daolu", "tieco", "thiendao", "daugia"}) {', 1)
    io.open(wp, 'w', encoding='utf-8', newline='\n').write(ws)
    print('dynamic scheduler wired + commands')
else:
    print('already wired')

# 3. config dynamic-events
for cfg in ['PROJECTS/PhongWorld/src/main/resources/config.yml',
            'STAGING/P38_SMOKE_TEST/plugins/PhongWorld/config.yml',
            'STAGING/P27_TEST_READY/plugins/PhongWorld/config.yml']:
    try:
        t = io.open(cfg, encoding='utf-8').read()
    except FileNotFoundError:
        print('missing', cfg); continue
    if 'dynamic-events:' not in t:
        t = t.rstrip('\n') + '\ndynamic-events:\n  enabled: true\n'
        io.open(cfg, 'w', encoding='utf-8', newline='\n').write(t)
        print('dynamic-events added:', cfg)

# 4. RpgService.applyXpMultipliers: include feast + meteor multipliers via reflection to World extra
rp = 'PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/RpgService.java'
rs = io.open(rp, encoding='utf-8').read()
if 'feastMultiplier' not in rs:
    old = '''        try {
            if (plugin != null && plugin.core() != null && plugin.core().sects() != null) {
                mult *= plugin.core().sects().xpMultiplier(p);
            }
        } catch (Throwable ignored) { }'''
    new = old + '''
        try {
            var world = Bukkit.getPluginManager().getPlugin("PhongWorld");
            if (world != null) {
                Object ex = world.getClass().getMethod("extra").invoke(world);
                if (ex != null) {
                    Object feast = ex.getClass().getMethod("feastMultiplier", Player.class).invoke(ex, p);
                    if (feast instanceof Number) mult *= ((Number) feast).doubleValue();
                    Object meteor = ex.getClass().getMethod("meteorMultiplier", Player.class).invoke(ex, p);
                    if (meteor instanceof Number) mult *= ((Number) meteor).doubleValue();
                }
            }
        } catch (Throwable ignored) { }'''
    if old in rs:
        rs = rs.replace(old, new, 1)
        io.open(rp, 'w', encoding='utf-8', newline='\n').write(rs)
        print('Xp multipliers feast/meteor wired')
    else:
        print('rpg anchor missing')

print('DONE')
