# -*- coding: utf-8 -*-
import subprocess, sys
gradle = r"C:\Users\ASUS\.gradle\wrapper\dists\gradle-9.4.0-bin\lcvyxq3t37f6mx9miaydrrgs\gradle-9.4.0\bin\gradle.bat"
mods = sys.argv[1:] or ["PhongCore", "PhongRpg", "PhongSkills", "PhongNpc", "PhongWorld"]
for mod in mods:
    task = "bundleJar" if mod == "PhongCore" else "jar"
    r = subprocess.run([gradle, "-p", f"PROJECTS\\{mod}", task, "--no-daemon", "-q"], capture_output=True, text=True, encoding="utf-8", errors="replace")
    print(mod, task, "RC", r.returncode)
    if r.returncode != 0:
        print(r.stdout[-3500:])
        print(r.stderr[-3500:])
        sys.exit(1)
