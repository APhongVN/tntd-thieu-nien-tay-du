# -*- coding: utf-8 -*-
import subprocess, sys
ps = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\SCRIPTS\build_and_deploy.ps1"
r = subprocess.run(["powershell", "-NoProfile", "-ExecutionPolicy", "Bypass", "-File", ps], capture_output=True, text=True, encoding="utf-8", errors="replace")
print("RC", r.returncode)
print("OUT_TAIL:\n", r.stdout[-6000:])
print("ERR_TAIL:\n", r.stderr[-3000:])
