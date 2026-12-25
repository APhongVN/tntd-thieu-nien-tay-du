#!/usr/bin/env python3
"""Chuẩn bị STAGING\\P27_TEST_READY: copy từ STAGING cũ, đổi port 25578, BlueMap 8124, rcon off, command-block off, nạp JAR mới."""
import os, shutil, sys, hashlib, time

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
SRC = os.path.join(ROOT, "STAGING", "P23_3A_TESTCOPY_20261224", "SERVER_PAPER_TEST")
DST = os.path.join(ROOT, "STAGING", "P27_TEST_READY")
PROJECTS = os.path.join(ROOT, "PROJECTS")

def patch_props(path):
    lines = open(path, encoding="utf-8", errors="replace").read().splitlines()
    out = []
    seen = set()
    for ln in lines:
        if ln.startswith("server-port="):
            out.append("server-port=25578"); seen.add("server-port"); continue
        if ln.startswith("query.port="):
            out.append("query.port=25578"); seen.add("query.port"); continue
        if ln.startswith("enable-rcon="):
            out.append("enable-rcon=false"); seen.add("enable-rcon"); continue
        if ln.startswith("enable-command-block="):
            out.append("enable-command-block=false"); seen.add("enable-command-block"); continue
        if ln.startswith("difficulty="):
            out.append("difficulty=normal"); seen.add("difficulty"); continue
        out.append(ln)
    for k, v in (("server-port","25578"),("query.port","25578"),("enable-rcon","false"),("enable-command-block","false"),("difficulty","normal")):
        if k not in seen:
            out.append(f"{k}={v}")
    open(path, "w", encoding="utf-8").write("\n".join(out) + "\n")

def patch_bluemap():
    w = os.path.join(DST, "plugins", "BlueMap", "webserver.conf")
    if os.path.isfile(w):
        t = open(w, encoding="utf-8", errors="replace").read()
        t = t.replace("port: 8100", "port: 8124")
        t = t.replace("port: 8100", "port: 8124")
        open(w, "w", encoding="utf-8").write(t)

def main():
    if os.path.exists(DST):
        shutil.rmtree(DST)
    if not os.path.isdir(SRC):
        print("SRC missing:", SRC); sys.exit(1)
    print("Copying", SRC, "->", DST)
    shutil.copytree(SRC, DST)
    # xoá logs/cache cũ để boot sạch
    for sub in ("logs", "cache"):
        p = os.path.join(DST, sub)
        if os.path.isdir(p):
            shutil.rmtree(p, ignore_errors=True)
    patch_props(os.path.join(DST, "server.properties"))
    patch_bluemap()
    # nạp JAR mới: PhongCore-2.0.0 + 9 module
    jars = {
        "PhongCore": "PhongCore/build/libs/PhongCore-2.0.0.jar",
        "PhongEconomy": "PhongEconomy/build/libs/PhongEconomy-1.0.0.jar",
        "PhongRpg": "PhongRpg/build/libs/PhongRpg-2.0.0.jar",
        "PhongSkills": "PhongSkills/build/libs/PhongSkills-1.0.0.jar",
        "PhongWorld": "PhongWorld/build/libs/PhongWorld-1.0.0.jar",
        "PhongOps": "PhongOps/build/libs/PhongOps-1.0.0.jar",
        "PhongBot": "PhongBot/build/libs/PhongBot-1.0.0.jar",
        "PhongCraft": "PhongCraft/build/libs/PhongCraft-1.0.0.jar",
        "PhongBoss": "PhongBoss/build/libs/PhongBoss-1.0.0.jar",
        "PhongNpc": "PhongNpc/build/libs/PhongNpc-1.0.0.jar",
    }
    pdir = os.path.join(DST, "plugins")
    for name, rel in jars.items():
        src = os.path.join(PROJECTS, rel.replace("/", os.sep))
        if not os.path.isfile(src):
            print("MISSING JAR:", src); sys.exit(2)
        dstname = os.path.basename(src)
        for f in os.listdir(pdir):
            if f.startswith(name + "-") and f.endswith(".jar"):
                os.remove(os.path.join(pdir, f))
        shutil.copy2(src, os.path.join(pdir, dstname))
        print("installed", dstname, os.path.getsize(os.path.join(pdir, dstname)))
    print("STAGING READY:", DST)

if __name__ == "__main__":
    main()
