import json
steps = [
 {"type":"cmd","cmd":"op M2Bot01","wait":0.5},
 {"type":"bot","script":"p25_we_debug.js","out":"p25_we_debug_out.txt","args":["25577"],"timeout":30,"wait":1.0}
]
json.dump(steps, open(r"SCRIPTS\p25_steps_we.json", "w", encoding="utf-8"), ensure_ascii=False, indent=1)
