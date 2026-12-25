import json
steps = [
 {"type":"cmd","cmd":"op M2Bot01","wait":0.5},
 {"type":"cmd","cmd":"phongadmin npc respawn","wait":2.0},
 {"type":"cmd","cmd":"phongadmin npc list","wait":1.0},
 {"type":"bot_bg","script":"p25_misc_bot.js","out":"p25_rank7d_out.txt","args":["25577","M2Bot01","TestPass123","rank7"],"timeout":40,"wait":6.8},
 {"type":"cmd","cmd":"phongadmin rpg set M2Bot01 760000","wait":4.5},
 {"type":"cmd","cmd":"execute if entity @e[tag=phong_phaptuong] run say CO_PHAP_TUONG_1","wait":2.0},
 {"type":"cmd","cmd":"execute as @e[tag=phong_phaptuong] run say PHAPTUONG_ENTITY","wait":2.0},
 {"type":"cmd","cmd":"execute if entity @e[tag=phong_phaptuong] run say CO_PHAP_TUONG_2","wait":1.5},
 {"type":"join","timeout":30,"wait":0.5},
 {"type":"cmd","cmd":"execute if entity @e[tag=phong_phaptuong] run say CON_PHAP_TUONG_SAU_QUIT","wait":1.0}
]
json.dump(steps, open(r"SCRIPTS\p25_steps_pt.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print("ok pt2")
