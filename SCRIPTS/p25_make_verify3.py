import json
# quest test: bot takes quest at hub and waits; console teleports to Hoa Qua Son & back; bot logs completion/reward.
steps = [
 {"type":"cmd","cmd":"op M2Bot01","wait":0.5},
 {"type":"bot_bg","script":"p25_misc_bot.js","out":"p25_quest4_out.txt","args":["25577","M2Bot01","TestPass123","quest_take_wait"],"timeout":40,"wait":6.5},
 {"type":"cmd","cmd":"tp M2Bot01 -600 143 -600","wait":3.0},
 {"type":"cmd","cmd":"tp M2Bot01 -600 143 -612","wait":3.0},
 {"type":"cmd","cmd":"tp M2Bot01 0 143 0","wait":3.0},
 {"type":"cmd","cmd":"phongadmin economy report","wait":1.0},
 {"type":"join","timeout":30,"wait":0.5},
 {"type":"cmd","cmd":"phongadmin npc respawn","wait":2.0},
 {"type":"cmd","cmd":"phongadmin npc list","wait":1.5},
 {"type":"bot_bg","script":"p25_misc_bot.js","out":"p25_rank7c_out.txt","args":["25577","M2Bot01","TestPass123","rank7"],"timeout":40,"wait":12.0},
 {"type":"cmd","cmd":"execute if entity @e[tag=phong_phaptuong] run say CO_PHAP_TUONG","wait":1.0},
 {"type":"cmd","cmd":"execute as @e[tag=phong_phaptuong] run say PHAPTUONG_ENTITY","wait":1.0},
 {"type":"join","timeout":25,"wait":0.5},
 {"type":"cmd","cmd":"execute if entity @e[tag=phong_phaptuong] run say CON_PHAP_TUONG_SAU_QUIT","wait":1.0}
]
json.dump(steps, open(r"SCRIPTS\p25_steps_verify3.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print("ok3")
