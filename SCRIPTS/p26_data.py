import json
steps = [
 {"type":"cmd","cmd":"data get entity @e[type=minecraft:mannequin,limit=1]","wait":1.5},
 {"type":"cmd","cmd":"data get entity @e[type=minecraft:mannequin,limit=1] profile","wait":1.5},
 {"type":"cmd","cmd":"phongadmin npc list","wait":1.0},
 {"type":"cmd","cmd":"phongadmin npc status","wait":1.0}
]
json.dump(steps, open(r"SCRIPTS\p26_steps_data.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print("ok data")
