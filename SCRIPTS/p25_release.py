import os, shutil, hashlib, datetime, json
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
rel = os.path.join(root, "RELEASES", "P25_ALL_20261225")
os.makedirs(rel, exist_ok=True)
files = {
 "PhongCore-2.0.0.jar": "PROJECTS/PhongCore/build/libs/PhongCore-2.0.0.jar",
 "PhongRpg-2.0.0.jar": "PROJECTS/PhongRpg/build/libs/PhongRpg-2.0.0.jar",
 "PhongSkills-1.0.0.jar": "PROJECTS/PhongSkills/build/libs/PhongSkills-1.0.0.jar",
 "PhongEconomy-1.0.0.jar": "PROJECTS/PhongEconomy/build/libs/PhongEconomy-1.0.0.jar",
 "PhongCraft-1.0.0.jar": "PROJECTS/PhongCraft/build/libs/PhongCraft-1.0.0.jar",
 "PhongBoss-1.0.0.jar": "PROJECTS/PhongBoss/build/libs/PhongBoss-1.0.0.jar",
 "PhongWorld-1.0.0.jar": "PROJECTS/PhongWorld/build/libs/PhongWorld-1.0.0.jar",
 "PhongBot-1.0.0.jar": "PROJECTS/PhongBot/build/libs/PhongBot-1.0.0.jar",
 "PhongOps-1.0.0.jar": "PROJECTS/PhongOps/build/libs/PhongOps-1.0.0.jar",
 "PhongNpc-1.0.0.jar": "PROJECTS/PhongNpc/build/libs/PhongNpc-1.0.0.jar",
 "PhongGuard-2.0.0.jar": "SERVER_PAPER/build/PhongGuard-2.0.0.jar",
 "quests.yml": "SERVER_PAPER/plugins/Quests/storage/quests.yml",
 "PhongNpc-config.yml": "SERVER_PAPER/plugins/PhongNpc/config.yml",
 "PhongWorld-config.yml": "SERVER_PAPER/plugins/PhongWorld/config.yml",
 "PhongOps-config.yml": "SERVER_PAPER/plugins/PhongOps/config.yml",
}
sums = []
for dstn, relp in files.items():
    s = os.path.join(root, relp.replace("/", os.sep))
    d = os.path.join(rel, dstn)
    shutil.copy2(s, d)
    h = hashlib.sha256(open(d, "rb").read()).hexdigest().upper()
    sums.append(f"{h}  {dstn}")
    print(dstn, os.path.getsize(d), h[:16])
open(os.path.join(rel, "SHA256SUMS.txt"), "w", encoding="utf-8").write("\n".join(sums) + "\n")
print("release ready", len(sums))
