import os, shutil, re
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
copy = os.path.join(root, "STAGING", "P23_3A_TESTCOPY_20261224", "SERVER_PAPER_TEST")
main = os.path.join(root, "SERVER_PAPER")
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
 "PhongNpc": "PROJECTS/PhongNpc/build/resources/main/config.yml",
 "PhongGuard": "SERVER_PAPER/build/guard_res/config.yml",
}
for name, rel in jars.items():
    if name in ("PhongNpc", "PhongGuard"):
        s = os.path.join(root, rel.replace("/", os.sep))
        d = os.path.join(main, "plugins", name, "config.yml")
    else:
        sc = os.path.join(copy, "plugins", name, "config.yml")
        s = sc if os.path.exists(sc) else os.path.join(root, rel.replace("/", os.sep))
        d = os.path.join(main, "plugins", name, "config.yml")
    os.makedirs(os.path.dirname(d), exist_ok=True)
    shutil.copy2(s, d)
    print("cfg->main", name, "<-", s[-40:])
sp = os.path.join(main, "server.properties")
t = open(sp, encoding="utf-8").read()
t = re.sub(r"(?m)^view-distance=.*$", "view-distance=7", t)
t = re.sub(r"(?m)^simulation-distance=.*$", "simulation-distance=5", t)
t = re.sub(r"(?m)^motd=.*$", "motd=&6&lTHIẾU NIÊN TÂY DU &8| &eA_PhongVN &7- Paper 1.21.11", t)
open(sp, "w", encoding="utf-8").write(t)
for sb, key, val in [(os.path.join(main,"spigot.yml"), r"(?m)^(\s*)restart-on-crash:\s*true", r"\1restart-on-crash: false"),
                     (os.path.join(main,"config","paper-world-defaults.yml"), None, None)]:
    if key:
        t = open(sb, encoding="utf-8").read(); t = re.sub(key, val, t); open(sb, "w", encoding="utf-8").write(t)
    else:
        t = open(sb, encoding="utf-8").read(); t = t.replace("  anti-xray:\n    enabled: false\n    engine-mode: 1", "  anti-xray:\n    enabled: true\n    engine-mode: 2"); open(sb, "w", encoding="utf-8").write(t)
print("main settings updated")
