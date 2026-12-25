import json
steps = [
 {"type":"cmd","cmd":"forceload add -680 -680 -520 -520","wait":1.0},
 {"type":"cmd","cmd":"forceload add 520 -680 680 -520","wait":1.0},
 {"type":"cmd","cmd":"forceload add -680 520 -520 680","wait":1.0},
 {"type":"cmd","cmd":"forceload add 520 520 680 680","wait":1.0},
 {"type":"cmd","cmd":"forceload add -90 -1490 90 -1310","wait":1.0},
 {"type":"cmd","cmd":"phongadmin npc respawn","wait":2.0},
 {"type":"cmd","cmd":"phongadmin npc list","wait":1.5},
 {"type":"cmd","cmd":"op M2Bot01","wait":0.5},
 {"type":"bot_bg","script":"p25_misc_bot.js","out":"p25_npcfull_out.txt","args":["25577","M2Bot01","TestPass123","npc"],"timeout":30,"wait":4.0},
 {"type":"join","timeout":25,"wait":0.5},
 {"type":"bot_bg","script":"p25_misc_bot.js","out":"p25_quest3_out.txt","args":["25577","M2Bot01","TestPass123","quest2"],"timeout":35,"wait":7.5},
 {"type":"cmd","cmd":"tp M2Bot01 -600 143 -600","wait":5.0},
 {"type":"cmd","cmd":"phongadmin economy report","wait":1.0},
 {"type":"join","timeout":25,"wait":0.5},
 {"type":"cmd","cmd":"phongadmin rpg set M2Bot01 760000","wait":0.5},
 {"type":"bot_bg","script":"p25_misc_bot.js","out":"p25_rank7b_out.txt","args":["25577","M2Bot01","TestPass123","rank7"],"timeout":40,"wait":12.0},
 {"type":"cmd","cmd":"execute if entity @e[tag=phong_phaptuong] run say CO_PHAP_TUONG","wait":1.0},
 {"type":"cmd","cmd":"execute as @e[tag=phong_phaptuong] run say PHAPTUONG_ENTITY","wait":1.0},
 {"type":"join","timeout":25,"wait":0.5},
 {"type":"cmd","cmd":"execute if entity @e[tag=phong_phaptuong] run say CON_PHAP_TUONG_SAU_QUIT","wait":1.0},
 {"type":"cmd","cmd":"phongadmin ops resourcepack status","wait":1.0},
 {"type":"cmd","cmd":"phongadmin economy report","wait":1.0}
]
json.dump(steps, open(r"SCRIPTS\p25_steps_verify2.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print("ok2")
