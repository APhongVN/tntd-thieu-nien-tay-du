# wait schem done & copy to release; then update docs + status
import os, shutil, time
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
schem = os.path.join(root, "STAGING", "P23_3A_TESTCOPY_20261224", "SERVER_PAPER_TEST", "plugins", "WorldEdit", "schematics")
rel = os.path.join(root, "RELEASES", "P25_ALL_20261225", "schematics")
os.makedirs(rel, exist_ok=True)
for f in ["p25_hoaquason.schem", "p25_longcung.schem", "p25_diaphu.schem", "p25_thiendinh.schem", "p25_taythien.schem"]:
    s = os.path.join(schem, f)
    if os.path.exists(s):
        shutil.copy2(s, os.path.join(rel, f))
        print("copied", f, os.path.getsize(s))
    else:
        print("missing", f)
# copy main world schematics too (already on main? schem saved in copy; main world folder may need copy)
mw = os.path.join(root, "SERVER_PAPER", "plugins", "WorldEdit", "schematics")
os.makedirs(mw, exist_ok=True)
for f in os.listdir(rel):
    shutil.copy2(os.path.join(rel, f), os.path.join(mw, f))
print("main schematics synced")
