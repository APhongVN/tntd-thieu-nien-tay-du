# Backup main/copy before this change (small targeted manifest)
import os, shutil, hashlib, datetime
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
stamp = datetime.datetime.now().strftime("%Y%m%d-%H%M%S")
for base_rel, tag in [("SERVER_PAPER", "MAIN"), (r"STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST", "COPY")]:
    b = os.path.join(root, base_rel)
    d = os.path.join(root, "BACKUPS", f"P26_NPC_MODEL_PRE_{tag}_{stamp}")
    os.makedirs(os.path.join(d, "plugins", "PhongNpc"), exist_ok=True)
    for rel in ["plugins/PhongNpc-1.0.0.jar", "plugins/PhongNpc/config.yml", "plugins/PhongNpc"]:
        s = os.path.join(b, rel); t = os.path.join(d, rel)
        if os.path.isdir(s):
            shutil.copytree(s, t, dirs_exist_ok=True)
        elif os.path.isfile(s):
            os.makedirs(os.path.dirname(t), exist_ok=True); shutil.copy2(s, t)
    print("backup", d)
