import json
steps = [
 {"type":"cmd","cmd":"op M2Bot01","wait":0.5},
 {"type":"cmd","cmd":"questadmin help","wait":1.0},
 {"type":"bot_bg","script":"p25_misc_bot.js","out":"p25_rank7e_out.txt","args":["25577","M2Bot01","TestPass123","rank7"],"timeout":40,"wait":20.0},
 {"type":"cmd","cmd":"execute if entity @e[tag=phong_phaptuong] run say CO_PHAP_TUONG","wait":1.0},
 {"type":"cmd","cmd":"execute as @e[tag=phong_phaptuong] run say PHAPTUONG_ENTITY","wait":1.0},
 {"type":"cmd","cmd":"execute as @e[tag=phong_phaptuong,limit=1] run data get entity @s id","wait":1.0},
 {"type":"join","timeout":30,"wait":0.5},
 {"type":"cmd","cmd":"execute if entity @e[tag=phong_phaptuong] run say CON_PHAP_TUONG_SAU_QUIT","wait":1.0},
 {"type":"cmd","cmd":"phongadmin economy report","wait":1.0}
]
json.dump(steps, open(r"SCRIPTS\p25_steps_pt2.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print("pt2 ok")
