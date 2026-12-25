#!/usr/bin/env python3
"""Preflight kiểm tra môi trường trước khi chạy server (IDEA-0991) — CHỈ ĐỌC METADATA, KHÔNG ĐỌC SECRETS."""
import os, shutil, socket, subprocess, sys, glob

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"

def disk(path):
    try:
        u = shutil.disk_usage(path)
        return round(u.free / (1024**3), 2), round(u.total / (1024**3), 2)
    except Exception as e:
        return None, str(e)

def java_procs():
    try:
        out = subprocess.check_output(["tasklist", "/FI", "IMAGENAME eq java.exe", "/FO", "CSV", "/NH"], text=True, stderr=subprocess.DEVNULL)
        out2 = subprocess.check_output(["tasklist", "/FI", "IMAGENAME eq javaw.exe", "/FO", "CSV", "/NH"], text=True, stderr=subprocess.DEVNULL)
        return (out + out2).strip()
    except Exception as e:
        return "ERR:" + str(e)

def port_open(port):
    s = socket.socket(); s.settimeout(0.5)
    try:
        return s.connect_ex(("127.0.0.1", port)) == 0
    finally:
        s.close()

def main():
    print("=== PREFLIGHT (IDEA-0991) ===")
    for d in ("C:\\", "E:\\"):
        free, total = disk(d)
        print(f"Disk {d}: free={free}GB total={total}GB -> {'PASS' if isinstance(free,(int,float)) and free >= 20 else 'WARN (<20GB)'}")
    print("Java procs:", java_procs().replace("\n", " | "))
    for p in (25565, 25577, 8123):
        print(f"Port {p} open:", port_open(p))
    srv = os.path.join(ROOT, "SERVER_PAPER")
    db = os.path.join(srv, "plugins", "PhongCore", "phong.db")
    print("phong.db exists:", os.path.exists(db), "size:", os.path.getsize(db) if os.path.exists(db) else 0)
    print("Backups count:", len(glob.glob(os.path.join(ROOT, "BACKUPS", "P2*"))))
    print("Git repo PROJECTS:", os.path.exists(os.path.join(ROOT, "PROJECTS", ".git")))
    print("Audit dir intact:", os.path.isdir(os.path.join(ROOT, "DOCUMENTATION", "15_COMPREHENSIVE_AUDIT_READONLY")))

if __name__ == "__main__":
    main()
