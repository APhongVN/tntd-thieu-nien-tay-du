import os, shutil
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
# copy world placements from copy server to main world regions? Verify main world untouched pending; do later with backup.
# Create manifest of placed structures from copy
import json, datetime
plan = json.load(open(os.path.join(root, "SCRIPTS", "p25_placement_plan.json"), encoding="utf-8"))
man = {
  "time": datetime.datetime.now().isoformat(),
  "world": "world",
  "status": "placed_on_copy_first",
  "placements": [{"realm": r[0], "template": r[1], "pos": [r[2], r[3], r[4]], "note": r[5]} for r in plan]
}
json.dump(man, open(os.path.join(root, "STAGING", "P25_WORLD_BUILD_MANIFEST.json"), "w", encoding="utf-8"), ensure_ascii=False, indent=2)
print("manifest written", len(plan))
