# -*- coding: utf-8 -*-
import subprocess, sys
gradle = r"C:\Users\ASUS\.gradle\wrapper\dists\gradle-9.4.0-bin\lcvyxq3t37f6mx9miaydrrgs\gradle-9.4.0\bin\gradle.bat"
mods = sys.argv[1:] or ["PhongCore", "PhongRpg", "PhongSkills"]
ok = True
for mod in mods:
    r = subprocess.run([gradle, "-p", f"PROJECTS\\{mod}", "test", "--no-daemon"], capture_output=True, text=True, encoding="utf-8", errors="replace", timeout=300)
    print(mod, "test RC", r.returncode)
    if r.returncode != 0:
        out = (r.stdout or "") + (r.stderr or "")
        # print failure lines
        for line in out.splitlines():
            if "FAILED" in line or "error:" in line or "Exception" in line or "expected" in line.lower() or " > " in line:
                print(line[:220])
        ok = False
sys.exit(0 if ok else 1)
