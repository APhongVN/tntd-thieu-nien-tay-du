# -*- coding: utf-8 -*-
"""P48 batch18: MiniMOTD fix: 4 motds -> 2 motds (1 alternating per refresh, not 4), max-players-enabled true with 50; server.properties max-players=50.
Also P38/P27 motd cleanup (no literal #?).
"""
import io, sys, os, re
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

main_conf = '''# MiniMOTD Main Configuration — P48 (2 MOTD xoay vòng theo mỗi lần refresh)
motds=[
    {
        line1="<color:#FACC15><bold>✦</bold></color> <b><color:#FDE68A>ᴛʜɪếᴜ ɴɪêɴ ᴛâʏ ᴅᴜ</color></b> <color:#FACC15><bold>✦</bold></color> <dark_gray>[<white>1.21.11</white>]</dark_gray> <dark_gray>-</dark_gray> <color:#22C55E><online_players></color><gray>/</gray><color:#94A3B8><max_players></color>"
        line2="<color:#4ADE80>ʀᴘɢ</color> <dark_gray>•</dark_gray> <color:#38BDF8><b>ꜱᴜʀᴠɪᴠᴀʟ</b></color> <dark_gray>•</dark_gray> <color:#C084FC>ᴅế ᴅᴇxᴘʟᴏʀᴇ</color> <dark_gray>┃</dark_gray> <white>ᴀᴅᴍɪɴ:</white> <color:#FACC15>ᴀ_ᴘʜᴏɴɢᴠɴ</color>"
        icon=tntd
    },
    {
        line1="<color:#FACC15><bold>✧</bold></color> <b><color:#FDE68A>ᴛʜɪếᴜ ɴɪêɴ ᴛâʏ ᴅᴜ</color></b> <color:#FACC15><bold>✧</bold></color> <dark_gray>[<white>1.21.11</white>]</dark_gray> <dark_gray>-</dark_gray> <color:#22C55E><online_players></color><gray>/</gray><color:#94A3B8><max_players></color>"
        line2="<color:#FDE68A>✦</color> <color:#4ADE80>ʀᴘɢ</color> <dark_gray>•</dark_gray> <color:#38BDF8><b>ꜱᴜʀᴠɪᴠᴀʟ</b></color> <dark_gray>•</dark_gray> <color:#C084FC>ᴅế ᴅᴇxᴘʟᴏʀᴇ</color> <dark_gray>┃</dark_gray> <white>ᴀᴅᴍɪɴ:</white> <color:#FACC15>ᴀ_ᴘʜᴏɴɢᴠɴ</color>"
        icon=tntd
    }
]
motd-enabled=true
icon-enabled=true
player-count-settings {
    max-players-enabled=true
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
for p in ['STAGING/P38_SMOKE_TEST/plugins/MiniMOTD/main.conf', 'STAGING/P27_TEST_READY/plugins/MiniMOTD/main.conf']:
    if os.path.isdir(os.path.dirname(p)):
        io.open(p, 'w', encoding='utf-8', newline='\n').write(main_conf)
        print('MiniMOTD main.conf rewritten:', p)

for p in ['STAGING/P38_SMOKE_TEST/server.properties', 'STAGING/P27_TEST_READY/server.properties']:
    if os.path.exists(p):
        t = io.open(p, encoding='utf-8', errors='replace').read()
        t = re.sub(r'(?m)^max-players=.*$', 'max-players=50', t)
        io.open(p, 'w', encoding='utf-8', newline='\n').write(t)
        print('max-players=50:', p)
