import json
probe = []
for rid, x, z in [("hoaquason",-600,-600),("longcung",600,-600),("diaphu",-600,600),("thiendinh",600,600),("taythien",0,-1400)]:
    probe.append({"type":"cmd","cmd":f"forceload add {x-50} {z-50} {x+50} {z+50}","wait":2.0})
    probe.append({"type":"cmd","cmd":f"execute in minecraft:overworld positioned {x} 180 {z} run summon armor_stand ~ ~ ~ {{Tags:[\"p25probe_{rid}\"],Invulnerable:1b}}","wait":0.8})
for rid, x, z in [("hoaquason",-600,-600),("longcung",600,-600),("diaphu",-600,600),("thiendinh",600,600),("taythien",0,-1400)]:
    probe.append({"type":"cmd","cmd":f"data get entity @e[tag=p25probe_{rid},limit=1] Pos","wait":1.0})
    probe.append({"type":"cmd","cmd":f"kill @e[tag=p25probe_{rid}]","wait":0.4})
json.dump(probe, open(r"SCRIPTS\p25_steps_probe2.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1)
# placement plan for templates. We'll do after heights known. 
print("ok")
