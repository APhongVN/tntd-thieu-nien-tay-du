import json
steps = [
 {"type":"cmd","cmd":"phongadmin npc list","wait":1.5},
 {"type":"cmd","cmd":"phongadmin npc","wait":1.0},
 {"type":"cmd","cmd":"execute if entity @e[tag=PhongNpc]","wait":1.0},
 {"type":"cmd","cmd":"execute as @e[tag=PhongNpc,limit=3] run data get entity @s id","wait":1.0},
 {"type":"cmd","cmd":"execute as @e[type=minecraft:mannequin,limit=2] run data get entity @s id","wait":1.0},
 {"type":"cmd","cmd":"execute as @e[type=minecraft:mannequin,limit=2] run data get entity @s Pos","wait":1.0},
 {"type":"cmd","cmd":"execute as @e[type=minecraft:mannequin,limit=1] run data get entity @s profile","wait":1.0},
 {"type":"cmd","cmd":"op M2Bot01","wait":0.5},
 {"type":"bot","script":"p25_misc_bot.js","out":"p26_npc_out.txt","args":["25577","M2Bot01","TestPass123","npc"],"timeout":35,"wait":1.0},
 {"type":"cmd","cmd":"phongadmin npc respawn","wait":1.5},
 {"type":"cmd","cmd":"phongadmin npc","wait":1.0}
]
json.dump(steps, open(r"SCRIPTS\p26_steps_npc.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print("p26 steps ready")
