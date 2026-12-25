import os, shutil, re
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
main = os.path.join(root, "SERVER_PAPER")
copy = os.path.join(root, "STAGING", "P23_3A_TESTCOPY_20261224", "SERVER_PAPER_TEST")
# copy latest jars from build outputs to main
jars = {
 "PhongCore": "PROJECTS/PhongCore/build/libs/PhongCore-2.0.0.jar",
 "PhongRpg": "PROJECTS/PhongRpg/build/libs/PhongRpg-2.0.0.jar",
 "PhongSkills": "PROJECTS/PhongSkills/build/libs/PhongSkills-1.0.0.jar",
 "PhongEconomy": "PROJECTS/PhongEconomy/build/libs/PhongEconomy-1.0.0.jar",
 "PhongCraft": "PROJECTS/PhongCraft/build/libs/PhongCraft-1.0.0.jar",
 "PhongBoss": "PROJECTS/PhongBoss/build/libs/PhongBoss-1.0.0.jar",
 "PhongWorld": "PROJECTS/PhongWorld/build/libs/PhongWorld-1.0.0.jar",
 "PhongBot": "PROJECTS/PhongBot/build/libs/PhongBot-1.0.0.jar",
 "PhongOps": "PROJECTS/PhongOps/build/libs/PhongOps-1.0.0.jar",
 "PhongNpc": "PROJECTS/PhongNpc/build/libs/PhongNpc-1.0.0.jar",
 "PhongGuard": "SERVER_PAPER/build/PhongGuard-2.0.0.jar",
}
for name, rel in jars.items():
    s = os.path.join(root, rel.replace("/", os.sep))
    d = os.path.join(main, "plugins", ("PhongNpc-1.0.0.jar" if name == "PhongNpc" else os.path.basename(s)))
    shutil.copy2(s, d)
    print("jar->main", os.path.basename(d))
# configs: copy updated project configs (PhongNpc patched, PhongWorld, PhongOps etc) from copy server plugins config where synced, else project
for name in jars:
    for base in [os.path.join(copy, "plugins", name, "config.yml"), os.path.join(root, "PROJECTS", name, "src", "main", "resources", "config.yml"), os.path.join(root, "PROJECTS", name, "core", "src", "main", "resources", "config.yml"), os.path.join(root, "PROJECTS", name, "build", "resources", "main", "config.yml")]:
        if os.path.exists(base):
            # prefer copy server config for module because it may have runtime patches; for PhongNpc copy config has y=142
            if name == "PhongGuard": continue
            shutil.copy2(base, os.path.join(main, "plugins", name, "config.yml"))
            print("cfg->main", name, "from", os.path.basename(os.path.dirname(base)))
            break
# copy server settings
sp = os.path.join(main, "server.properties")
t = open(sp, encoding="utf-8").read()
t = re.sub(r"(?m)^view-distance=.*$", "view-distance=7", t)
t = re.sub(r"(?m)^simulation-distance=.*$", "simulation-distance=5", t)
t = re.sub(r"(?m)^motd=.*$", "motd=&6&lTHIẾU NIÊN TÂY DU &8| &eA_PhongVN &7- Paper 1.21.11", t)
open(sp, "w", encoding="utf-8").write(t)
sg = os.path.join(main, "spigot.yml")
t = open(sg, encoding="utf-8").read()
t = re.sub(r"(?m)^(\s*)restart-on-crash:\s*true", r"\1restart-on-crash: false", t)
open(sg, "w", encoding="utf-8").write(t)
pw = os.path.join(main, "config", "paper-world-defaults.yml")
t = open(pw, encoding="utf-8").read()
t = t.replace("  anti-xray:\n    enabled: false\n    engine-mode: 1", "  anti-xray:\n    enabled: true\n    engine-mode: 2")
open(pw, "w", encoding="utf-8").write(t)
print("main settings updated")
