import json
plan = json.load(open(r"SCRIPTS\p25_placement_plan.json", encoding="utf-8"))
cmds = []
for rid, x, z in [("hoaquason",-600,-600),("longcung",600,-600),("diaphu",-600,600),("thiendinh",600,600),("taythien",0,-1400)]:
    cmds.append({"type":"cmd","cmd":f"forceload add {x-60} {z-60} {x+60} {z+60}","wait":1.5})
for rid, tpl, x, y, z, note in plan:
    # one bot per realm selection (schem save per first template of each realm only)
    if tpl.startswith("mcs:temple/temple_hills") or tpl.startswith("mcs:temple/temple_desert") or tpl.startswith("mcs:tower/tower_1") or tpl.startswith("mcs:sky_palace/sky_palace_1") or tpl.startswith("mcs:buddha/desert/desert_buddha_1"):
        cmds.append({"type":"bot","script":"p25_schem_bot.js","out":f"p25_schem_{rid}_out.txt","args":["25577","M2Bot01","TestPass123",str(x),str(y),str(z),rid],"timeout":35,"wait":0.5})
    cmds.append({"type":"cmd","cmd":f"execute in minecraft:overworld run place template {tpl} {x} {y} {z}","wait":1.2})
cmds.append({"type":"cmd","cmd":"phongadmin npc respawn","wait":2.0})
cmds.append({"type":"cmd","cmd":"phongadmin npc list","wait":1.5})
json.dump(cmds, open(r"SCRIPTS\p25_steps_place_copy.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print("steps", len(cmds))
