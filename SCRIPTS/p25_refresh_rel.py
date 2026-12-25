import os, shutil, hashlib
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
rel = os.path.join(root, "RELEASES", "P25_ALL_20261225")
for src, dst in [("PROJECTS/PhongCore/build/libs/PhongCore-2.0.0.jar", "PhongCore-2.0.0.jar"), ("PROJECTS/PhongWorld/build/libs/PhongWorld-1.0.0.jar", "PhongWorld-1.0.0.jar"), ("PROJECTS/PhongOps/build/libs/PhongOps-1.0.0.jar", "PhongOps-1.0.0.jar"), ("SERVER_PAPER/plugins/Quests/storage/quests.yml", "quests.yml"), ("SERVER_PAPER/plugins/PhongWorld/config.yml", "PhongWorld-config.yml"), ("SERVER_PAPER/plugins/PhongOps/config.yml", "PhongOps-config.yml")]:
    shutil.copy2(os.path.join(root, src.replace("/", os.sep)), os.path.join(rel, dst))
sums = []
for base, _, files in os.walk(rel):
    for f in sorted(files):
        if f == "SHA256SUMS.txt": continue
        p = os.path.join(base, f)
        h = hashlib.sha256(open(p, "rb").read()).hexdigest().upper()
        sums.append(f"{h}  {os.path.relpath(p, rel).replace(os.sep, '/')}")
open(os.path.join(rel, "SHA256SUMS.txt"), "w", encoding="utf-8").write("\n".join(sums) + "\n")
print("release refreshed", len(sums))
