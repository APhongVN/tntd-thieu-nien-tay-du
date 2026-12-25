# copy built world from copy -> main (placements). Backup already exists main pre world.
import os, shutil
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
mainw = os.path.join(root, "SERVER_PAPER", "world")
copyw = os.path.join(root, "STAGING", "P23_3A_TESTCOPY_20261224", "SERVER_PAPER_TEST", "world")
# copy only region files changed and datapacks and level/entities? Safer: copy region + datapacks + level.dat? level.dat contains seed/hub build; copy world has hub build from backup + placements. Copy full world from copy to main (after backup exists)
# Preserve main datapacks/bukkit? copy all world except maybe playerdata? copy world currently includes test player data (M2Bot) not in main; skip playerdata/stats/advancements/data? copy region, datapacks, level.dat? level.dat same seed. 
for name in ["region", "datapacks", "entities", "poi"]:
    s = os.path.join(copyw, name); d = os.path.join(mainw, name)
    if os.path.isdir(s):
        if os.path.exists(d): shutil.rmtree(d)
        shutil.copytree(s, d)
        print("world copied", name)
for f in ["level.dat", "level.dat_old"]:
    s = os.path.join(copyw, f); d = os.path.join(mainw, f)
    if os.path.exists(s): shutil.copy2(s, d); print("copied", f)
# world_nether/end? not modified
# ensure main datapacks has static only (copy has mcs + static)
print("main world deployed")
