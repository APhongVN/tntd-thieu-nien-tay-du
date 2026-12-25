# Check ItemDisplay spawnEntity with EntityKind works on 1.21.11 via Paper. The issue: EntityType.ITEM_DISPLAY exists but spawnEntity requires EntityType; that's what we do. But no log appears - maybe showPhapTuong returns early due to hasItemDisplay or rank check. Check adapter.hasItemDisplay impl + whether VfxService uses wrong plugin config (PhongSkills config). Also rank from rpg().get(p).rank.
# Let's inspect the compiled log for any warning from spawnDisplayPart
import re
log = open(r"SCRIPTS\logs\p24_p25_verify3_20261225-100041.log", encoding="utf-8", errors="replace").read()
for m in re.finditer(r"Pháp Tướng.*", log):
    print(m.group(0))
print("--- check spawnEntity errors")
for m in re.finditer(r"(?i)(spawnEntity|ItemDisplay|Item display).{0,160}", log):
    print(m.group(0)[:180])
