import json
# Build platform + place templates on copy cleanly. y_stand=142 (platform top at 141)
realms = {
  "hoaquason": (-600, -600, "grass_block", "stone_bricks", "stone"),
  "longcung": (600, -600, "prismarine_bricks", "sea_lantern", "prismarine"),
  "diaphu": (-600, 600, "blackstone", "polished_blackstone_bricks", "basalt"),
  "thiendinh": (600, 600, "quartz_block", "chiseled_quartz_block", "quartz_bricks"),
  "taythien": (0, -1400, "grass_block", "stone_bricks", "stone"),
}
plan = json.load(open(r"SCRIPTS\p25_placement_plan.json", encoding="utf-8"))
cmds = []
for rid, (rx, rz, surf, edge, base) in realms.items():
    cmds.append({"type":"cmd","cmd":f"forceload add {rx-90} {rz-90} {rx+90} {rz+90}","wait":2.0})
    cmds.append({"type":"cmd","cmd":f"fill {rx-80} 140 {rz-80} {rx+80} 140 {rz+80} minecraft:{base}","wait":1.5})
    cmds.append({"type":"cmd","cmd":f"fill {rx-80} 141 {rz-80} {rx+80} 141 {rz+80} minecraft:{surf}","wait":1.5})
    # border ring at y=142
    for a,b,c,d in [(rx-80,rz-80,rx+80,rz-80),(rx-80,rz+80,rx+80,rz+80),(rx-80,rz-80,rx-80,rz+80),(rx+80,rz-80,rx+80,rz+80)]:
        cmds.append({"type":"cmd","cmd":f"fill {a} 142 {b} {c} 142 {d} minecraft:{edge}","wait":0.8})
# schematic save via bot per realm (selection 81x46x81)
for rid, (rx, rz, surf, edge, base) in realms.items():
    cmds.append({"type":"bot","script":"p25_schem_bot.js","out":f"p25_schem_{rid}_out.txt","args":["25577","M2Bot01","TestPass123",str(rx),str(142),str(rz),rid],"timeout":35,"wait":0.5})
# place templates at y=142
for rid, tpl, x, y, z, note in plan:
    cmds.append({"type":"cmd","cmd":f"execute in minecraft:overworld run place template {tpl} {x} 142 {z}","wait":1.5})
cmds.append({"type":"cmd","cmd":"phongadmin npc respawn","wait":3.0})
cmds.append({"type":"cmd","cmd":"phongadmin npc list","wait":1.5})
cmds.append({"type":"cmd","cmd":"phongadmin world status","wait":1.5})
json.dump(cmds, open(r"SCRIPTS\p25_steps_build_copy.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print("build steps", len(cmds))
