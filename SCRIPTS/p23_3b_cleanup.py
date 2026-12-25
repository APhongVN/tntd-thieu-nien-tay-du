#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
p23_3b_cleanup.py - P23.3b (A_PhongVN)
Don dep CAC ARTIFACT PHAI SINH (tai tao duoc) sau khi di chuyen workspace ra Desktop.

KHONG dong den: world, plugin jar, config, BACKUPS, DOCUMENTATION, TEST_RESULTS,
                RELEASES, STAGING, ARCHIVE.

Mac dinh DRY-RUN. Ap dung that: --apply

Ket qua: BACKUPS\\P23_3B_WORKSPACE_MOVE_20261223\\CLEANUP\\
   MANIFEST_DELETED_<ts>.csv  (path, type, bytes, sha256)
   CLEANUP_SUMMARY_<ts>.txt
"""
import csv
import datetime
import hashlib
import os
import shutil
import sys

WS = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
OUT = os.path.join(WS, "BACKUPS", "P23_3B_WORKSPACE_MOVE_20261223", "CLEANUP")

TARGETS = [
    (r"PROJECTS\ThieuNienTayDu\build", "gradle_build_output"),
    (r"PROJECTS\ThieuNienTayDu\.gradle", "gradle_cache"),
    (r"PROJECTS\ThieuNienTayDu\wrapper\dists", "gradle_distribution"),
    (r"SERVER_PAPER\plugins\.paper-remapped", "paper_remapped_plugins"),
]

# thu muc nho sinh ra boi python
PYCACHE_GLOB = "__pycache__"

# log roi o root project mod -> chuyen vao LOGS (khong xoa)
LOG_MOVE_SRC = r"PROJECTS\ThieuNienTayDu"
LOG_MOVE_DST = r"LOGS\legacy_mod_root_logs"


def sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as fh:
        while True:
            chunk = fh.read(1024 * 1024)
            if not chunk:
                break
            h.update(chunk)
    return h.hexdigest().upper()


def main():
    apply = "--apply" in sys.argv
    ts = datetime.datetime.now().strftime("%Y%m%d-%H%M%S")
    os.makedirs(OUT, exist_ok=True)

    rows = []
    grand_files = 0
    grand_bytes = 0

    for rel, kind in TARGETS:
        full = os.path.join(WS, rel)
        if not os.path.isdir(full):
            print("SKIP (not found):", rel)
            continue
        fcount = 0
        bsum = 0
        for root, dirs, files in os.walk(full):
            for fn in files:
                p = os.path.join(root, fn)
                try:
                    size = os.path.getsize(p)
                    digest = sha256(p)
                except Exception as exc:
                    print("  hash-fail:", p, exc)
                    size, digest = -1, "ERROR"
                rows.append((os.path.relpath(p, WS), kind, size, digest))
                fcount += 1
                bsum += max(0, size)
        grand_files += fcount
        grand_bytes += bsum
        print("%s %-48s %5d files %9.1f MB" % ("DELETE" if apply else "WOULD-DELETE",
                                               rel, fcount, bsum / 1048576.0))

    # __pycache__ (chi trong TEST_RESULTS - da khao sat truoc, tranh quet 64k file)
    for root, dirs, files in os.walk(os.path.join(WS, "TEST_RESULTS")):
        for d in list(dirs):
            if d == PYCACHE_GLOB:
                full = os.path.join(root, d)
                for r2, d2, f2 in os.walk(full):
                    for fn in f2:
                        p = os.path.join(r2, fn)
                        try:
                            rows.append((os.path.relpath(p, WS), "pycache",
                                         os.path.getsize(p), sha256(p)))
                            grand_files += 1
                            grand_bytes += os.path.getsize(p)
                        except Exception:
                            pass
                dirs.remove(d)

    manifest = os.path.join(OUT, "MANIFEST_DELETED_%s.csv" % ts)
    with open(manifest, "w", newline="", encoding="utf-8") as fh:
        w = csv.writer(fh)
        w.writerow(["path", "type", "bytes", "sha256"])
        w.writerows(rows)
    print("MANIFEST:", manifest, "rows=%d" % len(rows))

    # log roi -> LOGS
    src_dir = os.path.join(WS, LOG_MOVE_SRC)
    dst_dir = os.path.join(WS, LOG_MOVE_DST)
    moved = 0
    if os.path.isdir(src_dir):
        for fn in sorted(os.listdir(src_dir)):
            p = os.path.join(src_dir, fn)
            if os.path.isfile(p) and fn.lower().endswith(".log"):
                if apply:
                    os.makedirs(dst_dir, exist_ok=True)
                    shutil.move(p, os.path.join(dst_dir, fn))
                moved += 1
    print("%s %d root .log -> %s" % ("MOVED" if apply else "WOULD-MOVE", moved, LOG_MOVE_DST))

    if apply:
        for rel, kind in TARGETS:
            full = os.path.join(WS, rel)
            if os.path.isdir(full):
                shutil.rmtree(full, onexc=None) if sys.version_info >= (3, 12) \
                    else shutil.rmtree(full, ignore_errors=False)
                print("REMOVED:", rel)
        for root, dirs, files in os.walk(os.path.join(WS, "TEST_RESULTS")):
            for d in list(dirs):
                if d == PYCACHE_GLOB:
                    shutil.rmtree(os.path.join(root, d), ignore_errors=True)
                    dirs.remove(d)
        print("REMOVED: __pycache__ dirs")

    summary = os.path.join(OUT, "CLEANUP_SUMMARY_%s.txt" % ts)
    with open(summary, "w", encoding="utf-8") as fh:
        fh.write("P23.3b CLEANUP %s\n" % ("APPLIED" if apply else "DRY-RUN"))
        fh.write("total files: %d\ntotal bytes: %d (%.2f MB)\n"
                 % (grand_files, grand_bytes, grand_bytes / 1048576.0))
        fh.write("root logs moved: %d -> %s\n" % (moved, LOG_MOVE_DST))
        fh.write("manifest: %s\n" % manifest)
        for rel, kind in TARGETS:
            fh.write("target: %s (%s)\n" % (rel, kind))
    print("SUMMARY:", summary)
    print("TOTAL: %d files, %.2f MB" % (grand_files, grand_bytes / 1048576.0))
    return 0


if __name__ == "__main__":
    sys.exit(main())
