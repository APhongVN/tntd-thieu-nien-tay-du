# -*- coding: utf-8 -*-
from pathlib import Path
root = Path(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\PROJECTS")
mods = ["PhongCore/core/src/main/java", "PhongCore/core-api/src/main/java", "PhongRpg/src/main/java",
        "PhongSkills/src/main/java", "PhongCraft/src/main/java", "PhongEconomy/src/main/java",
        "PhongWorld/src/main/java", "PhongNpc/src/main/java", "PhongBoss/src/main/java",
        "PhongBot/src/main/java", "PhongOps/src/main/java"]
for mod in mods:
    print("##", mod)
    for p in sorted((root / mod).rglob("*.java")):
        n = len(p.read_text(encoding="utf-8", errors="ignore").splitlines())
        print(f"{n:5d} {p.relative_to(root / mod)}")
