import json
steps = [
 {"type":"cmd","cmd":"op M2Bot01","wait":0.5},
 {"type":"cmd","cmd":"phongadmin status","wait":1.5},
 {"type":"cmd","cmd":"phongadmin npc list","wait":1.5},
 {"type":"cmd","cmd":"phongadmin guard","wait":1.5},
 {"type":"cmd","cmd":"phongadmin world regions","wait":1.5},
 {"type":"cmd","cmd":"phongadmin world nodes","wait":1.5},
 {"type":"bot","script":"p25_misc_bot.js","out":"p25_npc_out.txt","args":["25577","M2Bot01","TestPass123","npc"],"timeout":40,"wait":1.0},
 {"type":"bot","script":"p25_misc_bot.js","out":"p25_quest_out.txt","args":["25577","M2Bot01","TestPass123","quest"],"timeout":40,"wait":1.0},
 {"type":"cmd","cmd":"phongadmin rpg set M2Bot01 760000","wait":1.5},
 {"type":"bot","script":"p25_misc_bot.js","out":"p25_phaptuong_out.txt","args":["25577","M2Bot01","TestPass123","phaptuong"],"timeout":45,"wait":1.0},
 {"type":"cmd","cmd":"execute if entity @e[tag=phong_phaptuong]","wait":1.0},
 {"type":"cmd","cmd":"execute as @e[tag=phong_phaptuong] run data get entity @s id","wait":1.0},
 {"type":"cmd","cmd":"tntdguard alerts","wait":1.0},
 {"type":"cmd","cmd":"phongadmin economy report","wait":1.0}
]
json.dump(steps, open(r"SCRIPTS\p25_steps_misc1.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1)
# probe steps for structure ground heights
probe = []
for rid, x, z in [("hoaquason",-600,-600),("longcung",600,-600),("diaphu",-600,600),("thiendinh",600,600),("taythien",0,-1400),("hub",0,0)]:
    probe.append({"type":"cmd","cmd":f"execute in minecraft:overworld positioned {x} 300 {z} run summon armor_stand ~ ~ ~ {{Tags:[\"p25probe_{rid}\"],NoGravity:0b,Invulnerable:1b}}","wait":0.7})
probe.append({"type":"cmd","cmd":"phongadmin world status","wait":1.0})
for rid, x, z in [("hoaquason",-600,-600),("longcung",600,-600),("diaphu",-600,600),("thiendinh",600,600),("taythien",0,-1400),("hub",0,0)]:
    probe.append({"type":"cmd","cmd":f"data get entity @e[tag=p25probe_{rid},limit=1] Pos","wait":1.0})
    probe.append({"type":"cmd","cmd":f"kill @e[tag=p25probe_{rid}]","wait":0.5})
json.dump(probe, open(r"SCRIPTS\p25_steps_probe.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print("steps written")
