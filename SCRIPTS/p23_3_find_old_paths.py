#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
p23_3_find_old_paths.py - P23.3b (A_PhongVN)
Tim moi file van ban con hard-code duong dan CU cua TNTD_WORKSPACE
(de cap nhat sau khi di chuyen workspace ra Desktop).

Chi DOC, khong sua.
"""
import os
import sys

WS = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
OLD = r"instances\1.21.11(1)\minecraft\TNTD_WORKSPACE"

TEXT_EXT = {".ps1", ".md", ".txt", ".csv", ".json", ".yml", ".yaml",
            ".bat", ".cmd", ".properties", ".py", ".toml", ".gradle",
            ".env", ".conf", ".mcfunction", ".mcmeta", ".log"}

SKIP_DIR = (".git", "ARCHIVE_20261220", "BACKUPS", "bluemap", "libraries",
            "versions", "cache", ".gradle", "build", "wrapper", "node_modules",
            "TEST_RESULTS", "run")
MAX_BYTES = 3 * 1024 * 1024


def main():
    total_hits = 0
    files_with_hits = 0
    for root, dirs, files in os.walk(WS):
        parts = os.path.normpath(root).split(os.sep)
        if any(p in SKIP_DIR for p in parts):
            dirs[:] = []
            continue
        for fn in files:
            ext = os.path.splitext(fn)[1].lower()
            if ext not in TEXT_EXT:
                continue
            path = os.path.join(root, fn)
            try:
                if os.path.getsize(path) > MAX_BYTES:
                    continue
                with open(path, "r", encoding="utf-8", errors="replace") as fh:
                    lines = fh.read().splitlines()
            except Exception:
                continue
            hits = [(i + 1, ln) for i, ln in enumerate(lines) if OLD in ln]
            if hits:
                files_with_hits += 1
                rel = os.path.relpath(path, WS)
                print("=== %s" % rel)
                for no, ln in hits:
                    total_hits += 1
                    print("   %4d: %s" % (no, ln.strip()[:220]))
    print("-" * 60)
    print("FILES WITH OLD PATH: %d | TOTAL LINES: %d" % (files_with_hits, total_hits))
    return 0


if __name__ == "__main__":
    sys.exit(main())
