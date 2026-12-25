import os, shutil, re, zipfile
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
copy = os.path.join(root, "STAGING", "P23_3A_TESTCOPY_20261224", "SERVER_PAPER_TEST")
proj = os.path.join(root, "PROJECTS")
jars = {
  "PhongCore": ("PhongCore/build/libs/PhongCore-2.0.0.jar", "PhongCore-2.0.0.jar"),
  "PhongRpg": ("PhongRpg/build/libs/PhongRpg-2.0.0.jar", "PhongRpg-2.0.0.jar"),
  "PhongSkills": ("PhongSkills/build/libs/PhongSkills-1.0.0.jar", "PhongSkills-1.0.0.jar"),
  "PhongEconomy": ("PhongEconomy/build/libs/PhongEconomy-1.0.0.jar", "PhongEconomy-1.0.0.jar"),
  "PhongCraft": ("PhongCraft/build/libs/PhongCraft-1.0.0.jar", "PhongCraft-1.0.0.jar"),
  "PhongBoss": ("PhongBoss/build/libs/PhongBoss-1.0.0.jar", "PhongBoss-1.0.0.jar"),
  "PhongWorld": ("PhongWorld/build/libs/PhongWorld-1.0.0.jar", "PhongWorld-1.0.0.jar"),
  "PhongBot": ("PhongBot/build/libs/PhongBot-1.0.0.jar", "PhongBot-1.0.0.jar"),
  "PhongOps": ("PhongOps/build/libs/PhongOps-1.0.0.jar", "PhongOps-1.0.0.jar"),
  "PhongNpc": ("PhongNpc/build/libs/PhongNpc-1.0.0.jar", "PhongNpc-1.0.0.jar"),
  "PhongGuard": ("SERVER_PAPER/build/PhongGuard-2.0.0.jar", "PhongGuard-2.0.0.jar"),
}
for name, (src, dst) in jars.items():
    s = os.path.join(root, src.replace("/", os.sep)) if src.startswith("SERVER_PAPER/") else os.path.join(proj, src.replace("/", os.sep))
    d = os.path.join(copy, "plugins", dst)
    shutil.copy2(s, d)
    print("jar ->", dst, os.path.getsize(d))
cfgs = {
  "PhongCore": "PROJECTS/PhongCore/core/build/resources/main/config.yml",
  "PhongRpg": "PROJECTS/PhongRpg/build/resources/main/config.yml",
  "PhongSkills": "PROJECTS/PhongSkills/build/resources/main/config.yml",
  "PhongEconomy": "PROJECTS/PhongEconomy/build/resources/main/config.yml",
  "PhongCraft": "PROJECTS/PhongCraft/build/resources/main/config.yml",
  "PhongBoss": "PROJECTS/PhongBoss/build/resources/main/config.yml",
  "PhongWorld": "PROJECTS/PhongWorld/build/resources/main/config.yml",
  "PhongBot": "PROJECTS/PhongBot/build/resources/main/config.yml",
  "PhongOps": "PROJECTS/PhongOps/build/resources/main/config.yml",
  "PhongNpc": "PROJECTS/PhongNpc/build/resources/main/config.yml",
  "PhongGuard": "SERVER_PAPER/build/guard_res/config.yml",
}
for name, rel in cfgs.items():
    s = os.path.join(root, rel.replace("/", os.sep))
    pd = os.path.join(copy, "plugins", name)
    os.makedirs(pd, exist_ok=True)
    shutil.copy2(s, os.path.join(pd, "config.yml"))
    print("cfg ->", name)
sp = os.path.join(copy, "server.properties")
t = open(sp, encoding="utf-8").read()
t = re.sub(r"(?m)^view-distance=.*$", "view-distance=7", t)
t = re.sub(r"(?m)^simulation-distance=.*$", "simulation-distance=5", t)
t = re.sub(r"(?m)^motd=.*$", "motd=&6&lTHIẾU NIÊN TÂY DU &8| &eA_PhongVN &7- Paper 1.21.11", t)
open(sp, "w", encoding="utf-8").write(t)
sg = os.path.join(copy, "spigot.yml")
t = open(sg, encoding="utf-8").read()
t = re.sub(r"(?m)^(\s*)restart-on-crash:\s*true", r"\1restart-on-crash: false", t)
open(sg, "w", encoding="utf-8").write(t)
pw = os.path.join(copy, "config", "paper-world-defaults.yml")
t = open(pw, encoding="utf-8").read()
t = t.replace("  anti-xray:\n    enabled: false\n    engine-mode: 1", "  anti-xray:\n    enabled: true\n    engine-mode: 2")
open(pw, "w", encoding="utf-8").write(t)
print("copy settings updated")
dp = os.path.join(copy, "world", "datapacks")
os.makedirs(dp, exist_ok=True)
for zname, dname in [("panda-temple.zip", "panda_temple"), ("aios-extra-structures.zip", "aios_extra_structures")]:
    src = os.path.join(root, "STAGING", "P25_WORLD_STRUCTURES", zname)
    dst = os.path.join(dp, dname)
    if os.path.exists(dst): shutil.rmtree(dst)
    zipfile.ZipFile(src).extractall(dst)
    print("datapack ->", dname)

