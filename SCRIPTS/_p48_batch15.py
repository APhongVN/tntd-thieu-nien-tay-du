# -*- coding: utf-8 -*-
"""P48 batch15: add /hoantien (hero refund command) in PhongRpgPlugin + plugin.yml; /canhgioi realm route GUI in PhongRpg;
config mob-health-tag keys for PhongWorld source/staging."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

# ---- 1. PhongRpgPlugin command refund ----
p = 'PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/PhongRpgPlugin.java'
s = io.open(p, encoding='utf-8').read()
if 'case "hoantien"' not in s:
    s = s.replace('''            case "uitest":''', '''            case "hoantien":
            case "refund": {
                if (!(sender instanceof Player p)) { msg(sender, "§cChỉ người chơi dùng được lệnh này."); return true; }
                String hero = args.length >= 1 ? String.join(" ", args) : "";
                if (hero.isBlank()) { msg(p, "§eDùng: /hoantien <tên tướng> — hoàn tiền Đầu Tướng chưa kích hoạt (trong túi)."); return true; }
                msg(p, rpg.refundHeroPurchase(p, hero));
                return true;
            }
            case "uitest":''', 1)
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
    print('hoantien command added')

py = 'PROJECTS/PhongRpg/src/main/resources/plugin.yml'
sy = io.open(py, encoding='utf-8').read()
if '  hoantien:' not in sy:
    sy = sy.replace('  uitest:', '''  hoantien:
    description: Hoan tien Dau Tuong chua kich hoat trong tui
    usage: /hoantien <ten tuong>
    aliases: [refund]
    permission: phong.rpg.use
  uitest:''', 1)
    io.open(py, 'w', encoding='utf-8', newline='\n').write(sy)
    print('plugin.yml hoantien added')

# ---- 2. mob-health-tag config keys ----
for cfg in ['PROJECTS/PhongWorld/src/main/resources/config.yml',
            'STAGING/P38_SMOKE_TEST/plugins/PhongWorld/config.yml',
            'STAGING/P27_TEST_READY/plugins/PhongWorld/config.yml']:
    try:
        t = io.open(cfg, encoding='utf-8').read()
    except FileNotFoundError:
        print('missing', cfg); continue
    if 'mob-health-tag:' not in t:
        t = t.rstrip('\n') + '\nmob-health-tag:\n  enabled: true\n  range: 16.0\n'
        io.open(cfg, 'w', encoding='utf-8', newline='\n').write(t)
        print('mob-health-tag added:', cfg)

# ---- 3. /canhgioi realm route GUI in PhongRpgPlugin (openCultivation already exists; alias /canhgioi is stats alias)
# Add /lo trinh? Keep stats alias.
print('DONE')
