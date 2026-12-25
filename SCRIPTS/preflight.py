#!/usr/bin/env python3
"""preflight.py — kiểm tra môi trường trước khi boot/staging (IDEA-0991). Chỉ metadata, KHÔNG đọc SECRETS."""
import os, shutil, subprocess, sys

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"

def main():
    ok = True
    for d in (r"C:\\", r"E:\\"):
        try:
            u = shutil.disk_usage(d)
            free = round(u.free / (1024**3), 2)
            print(f"[disk] {d} free={free} GB -> {'OK' if free >= 5 else 'WARN'}")
        except Exception as e:
            print("[disk] error", d, e)
    try:
        out = subprocess.check_output(["tasklist", "/FI", "IMAGENAME eq java.exe", "/NH"], text=True, stderr=subprocess.DEVNULL)
        print("[java] java.exe:", out.strip().replace("\n", " | ")[:200])
    except Exception as e:
        print("[java] error", e)
    db = os.path.join(ROOT, "SERVER_PAPER", "plugins", "PhongCore", "phong.db")
    print("[db] production phong.db exists:", os.path.exists(db), "size:", os.path.getsize(db) if os.path.exists(db) else 0)
    print("[git] workspace .git:", os.path.exists(os.path.join(ROOT, ".git")), "PROJECTS .git:", os.path.exists(os.path.join(ROOT, "PROJECTS", ".git")))
    print("[audit] 15_COMPREHENSIVE_AUDIT_READONLY intact:", os.path.isdir(os.path.join(ROOT, "DOCUMENTATION", "15_COMPREHENSIVE_AUDIT_READONLY")))
    return 0 if ok else 1

if __name__ == "__main__":
    sys.exit(main())
