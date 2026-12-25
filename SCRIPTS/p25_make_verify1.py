import json
steps = [
 {"type":"cmd","cmd":"op M2Bot01","wait":0.5},
 {"type":"cmd","cmd":"phongadmin npc respawn","wait":2.0},
 {"type":"cmd","cmd":"phongadmin npc list","wait":1.0},
 {"type":"bot","script":"p25_misc_bot.js","out":"p25_quest2_out.txt","args":["25577","M2Bot01","TestPass123","quest2"],"timeout":35,"wait":1.0},
 {"type":"cmd","cmd":"phongadmin economy report","wait":1.0},
 {"type":"cmd","cmd":"chetao give M2Bot01 XpPill 1","wait":1.0},
 {"type":"bot_bg","script":"p25_misc_bot.js","out":"p25_pill_out.txt","args":["25577","M2Bot01","TestPass123","pill"],"wait":10},
 {"type":"cmd","cmd":"tntd reward M2Bot01 0 100 test_pill","wait":1.0},
 {"type":"join","timeout":26,"wait":0.5},
 {"type":"bot_bg","script":"p25_misc_bot.js","out":"p25_rank7_out.txt","args":["25577","M2Bot01","TestPass123","rank7"],"wait":9},
 {"type":"cmd","cmd":"phongadmin rpg set M2Bot01 760000","wait":1.0},
 {"type":"cmd","cmd":"execute if entity @e[tag=phong_phaptuong]","wait":13.0},
 {"type":"cmd","cmd":"execute if entity @e[tag=phong_phaptuong]","wait":1.0},
 {"type":"cmd","cmd":"execute as @e[tag=phong_phaptuong,limit=1] run data get entity @s id","wait":1.0},
 {"type":"join","timeout":20,"wait":0.5},
 {"type":"cmd","cmd":"execute if entity @e[tag=phong_phaptuong]","wait":1.0},
 {"type":"cmd","cmd":"tntdguard status","wait":1.0},
 {"type":"cmd","cmd":"phongadmin economy report","wait":1.0}
]
json.dump(steps, open(r"SCRIPTS\p25_steps_verify1.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print("ok")
