# -*- coding: utf-8 -*-
"""P48 config fixes: resource pack required, MOTD 2 alternating + 50 slots, TAB ping/badge."""
import io, os, re

def rw(path, fn):
    if not os.path.isfile(path):
        print('MISSING', path); return
    t = io.open(path, encoding='utf-8', errors='replace').read()
    t2 = fn(t)
    if t2 != t:
        io.open(path, 'w', encoding='utf-8', newline='\n').write(t2)
        print('PATCHED', path)
    else:
        print('NOCHANGE', path)

# ---- 1. server.properties: require-resource-pack=true ----
def patch_props(t):
    t = t.lstrip('\ufeff')
    t = re.sub(r'(?m)^require-resource-pack=.*$', 'require-resource-pack=true', t)
    t = re.sub(r'(?m)^resource-pack-prompt=.*$', 'resource-pack-prompt={"text":"Cài gói tài nguyên Thiếu Niên Tây Du để vào máy chủ"}', t)
    # remove trailing corrupted line
    t = '\n'.join(l for l in t.splitlines() if not l.strip().startswith('\\#Minecraft'))
    return t
for p in [r'STAGING\P38_SMOKE_TEST\server.properties', r'STAGING\P27_TEST_READY\server.properties']:
    rw(p, patch_props)

# ---- 2. MiniMOTD: 2 alternating MOTDs, max players 50, blink stars, 26.x ----
motd_conf = '''# MiniMOTD Main Configuration — P48
motds=[
    {
        line1="<color:#FACC15><bold>✦</bold></color> <b><color:#FDE68A>ᴛʜɪếᴜ ɴɪêɴ ᴛâʏ ᴅᴜ</color></b> <color:#FACC15><bold>✦</bold></color> <dark_gray>[<white>1.8.x - 26.x</white>]</dark_gray> <dark_gray>-</dark_gray> <color:#22C55E><online_players></color><gray>/</gray><color:#94A3B8><max_players></color>"
        line2="<color:#4ADE80>ʀᴘɢ</color> <dark_gray>•</dark_gray> <color:#38BDF8><b>ꜱᴜʀᴠɪᴠᴀʟ</b></color> <dark_gray>•</dark_gray> <color:#C084FC>ᴅᴇxᴘʟᴏʀᴇ</color> <dark_gray>┃</dark_gray> <white>ᴀᴅᴍɪɴ:</white> <color:#FACC15>ᴀ_ᴘʜᴏɴɢᴠɴ</color>"
        icon=tntd
    },
    {
        line1="<color:#FACC15><bold>✧</bold></color> <b><color:#FDE68A>ᴛʜɪếᴜ ɴɪêɴ ᴛâʏ ᴅᴜ</color></b> <color:#FACC15><bold>✧</bold></color> <dark_gray>[<white>1.8.x - 26.x</white>]</dark_gray> <dark_gray>-</dark_gray> <color:#22C55E><online_players></color><gray>/</gray><color:#94A3B8><max_players></color>"
        line2="<color:#4ADE80>ʀᴘɢ</color> <dark_gray>•</dark_gray> <color:#38BDF8><b>ꜱᴜʀᴠɪᴠᴀʟ</b></color> <dark_gray>•</dark_gray> <color:#C084FC>ᴅᴇxᴘʟᴏʀᴇ</color> <dark_gray>┃</dark_gray> <white>ᴀᴅᴍɪɴ:</white> <color:#FACC15>ᴀ_ᴘʜᴏɴɢᴠɴ</color>"
        icon=tntd
    },
    {
        line1="<color:#FACC15><bold>✦</bold></color> <b><color:#FDE68A>ᴛʜɪếᴜ ɴɪêɴ ᴛâʏ ᴅᴜ</color></b> <color:#FACC15><bold>✦</bold></color> <dark_gray>[<white>1.8.x - 26.x</white>]</dark_gray> <dark_gray>-</dark_gray> <color:#22C55E><online_players></color><gray>/</gray><color:#94A3B8><max_players></color>"
        line2="<color:#FDE68A>✦</color> <color:#4ADE80>ʀᴘɢ</color> <dark_gray>•</dark_gray> <color:#38BDF8><b>ꜱᴜʀᴠɪᴠᴀʟ</b></color> <dark_gray>•</dark_gray> <color:#C084FC>ᴅᴇxᴘʟᴏʀᴇ</color> <dark_gray>┃</dark_gray> <white>ᴀᴅᴍɪɴ:</white> <color:#FACC15>ᴀ_ᴘʜᴏɴɢᴠɴ</color>"
        icon=tntd
    },
    {
        line1="<color:#FACC15><bold>✧</bold></color> <b><color:#FDE68A>ᴛʜɪếᴜ ɴɪêɴ ᴛâʏ ᴅᴜ</color></b> <color:#FACC15><bold>✧</bold></color> <dark_gray>[<white>1.8.x - 26.x</white>]</dark_gray> <dark_gray>-</dark_gray> <color:#22C55E><online_players></color><gray>/</gray><color:#94A3B8><max_players></color>"
        line2="<color:#FDE68A>✧</color> <color:#4ADE80>ʀᴘɢ</color> <dark_gray>•</dark_gray> <color:#38BDF8><b>ꜱᴜʀᴠɪᴠᴀʟ</b></color> <dark_gray>•</dark_gray> <color:#C084FC>ᴅᴇxᴘʟᴏʀᴇ</color> <dark_gray>┃</dark_gray> <white>ᴀᴅᴍɪɴ:</white> <color:#FACC15>ᴀ_ᴘʜᴏɴɢᴠɴ</color>"
        icon=tntd
    }
]
motd-enabled=true
icon-enabled=true
player-count-settings {
    max-players-enabled=false
    max-players=50
    disable-player-list-hover=false
    hide-player-count=false
    fake-players {
        fake-players-enabled=false
        fake-players="0"
    }
    just-x-more-settings {
        just-x-more-enabled=false
        x-value=0
    }
    allow-exceeding-maximum=false
    servers=[]
}
'''
for p in [r'STAGING\P38_SMOKE_TEST\plugins\MiniMOTD\main.conf', r'STAGING\P27_TEST_READY\plugins\MiniMOTD\main.conf']:
    if os.path.isdir(os.path.dirname(p)):
        io.open(p, 'w', encoding='utf-8', newline='\n').write(motd_conf)
        print('WROTE MOTD', p)

# ---- 3. TAB: player list ping number only, no Ping label; badges for all ranks ----
def patch_tab_config(t):
    # playerlist-objective fancy-value only ms, no word Ping
    t = re.sub(r'(?m)^(\s*)fancy-value: "&7Ping: &a%ping%ms"', r'\1fancy-value: "&a%ping%ms"', t)
    # header/footer: remove Ping text (show online + tps + gio)
    t = t.replace('&7Người chơi: &a%online% &8| &7Ping: &b%ping%ms &8| &7TPS: &a%tps%',
                  '&aNgười chơi: &f%online% &8| &aTPS: &f%tps% &8| &aGiờ: &f%server_time_HH:mm:ss%')
    return t
for p in [r'STAGING\P38_SMOKE_TEST\plugins\TAB\config.yml', r'STAGING\P27_TEST_READY\plugins\TAB\config.yml']:
    rw(p, patch_tab_config)

groups = '''owner:
  tabprefix: "<font:tntd:tntd_rank_badges>\ue101</font> <white>"
  tagprefix: "<font:tntd:tntd_rank_badges>\ue101</font> <white>"
  customtabname: "%player%"
  tabsuffix: " <gray>%ping%ms"
  tagsuffix: ""
admin:
  tabprefix: "<font:tntd:tntd_rank_badges>\ue100</font> <white>"
  tagprefix: "<font:tntd:tntd_rank_badges>\ue100</font> <white>"
  customtabname: "%player%"
  tabsuffix: " <gray>%ping%ms"
  tagsuffix: ""
moderator:
  tabprefix: "<font:tntd:tntd_rank_badges>\ue103</font> <white>"
  tagprefix: "<font:tntd:tntd_rank_badges>\ue103</font> <white>"
  customtabname: "%player%"
  tabsuffix: " <gray>%ping%ms"
  tagsuffix: ""
helper:
  tabprefix: "<font:tntd:tntd_rank_badges>\ue104</font> <white>"
  tagprefix: "<font:tntd:tntd_rank_badges>\ue104</font> <white>"
  customtabname: "%player%"
  tabsuffix: " <gray>%ping%ms"
  tagsuffix: ""
player:
  tabprefix: "%tntd_bac_pixel% %tntd_bac_ten% <white>%player%"
  tagprefix: "%tntd_bac_pixel% %tntd_bac_ten% <white>%player%"
  customtabname: "%player%"
  tabsuffix: " <gray>%ping%ms"
  tagsuffix: ""
default:
  tabprefix: "%tntd_bac_pixel% %tntd_bac_ten% <white>%player%"
  tagprefix: "%tntd_bac_pixel% %tntd_bac_ten% <white>%player%"
  customtabname: "%player%"
  tabsuffix: " <gray>%ping%ms"
  tagsuffix: ""
_DEFAULT_:
  tabprefix: "%tntd_bac_pixel% %tntd_bac_ten% <white>%player%"
  tagprefix: "%tntd_bac_pixel% %tntd_bac_ten% <white>%player%"
  customtabname: "%player%"
  tabsuffix: " <gray>%ping%ms"
  tagsuffix: ""
'''
for p in [r'STAGING\P38_SMOKE_TEST\plugins\TAB\groups.yml', r'STAGING\P27_TEST_READY\plugins\TAB\groups.yml']:
    if os.path.isdir(os.path.dirname(p)):
        io.open(p, 'w', encoding='utf-8', newline='\n').write(groups)
        print('WROTE TAB groups', p)
