#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
p23_3b_fix_old_paths.py - P23.3b (A_PhongVN)
Cap nhat duong dan CU -> MOI cho cac SCRIPT dang song sau khi di chuyen workspace.

Chi sua cac file trong danh sach LIVE_FILES (backup da co o
BACKUPS\\P23_3B_WORKSPACE_MOVE_20261223\\PRE). KHONG sua bao cao/log lich su.

Chay thu (dry-run):  python p23_3b_fix_old_paths.py
Ap dung that:        python p23_3b_fix_old_paths.py --apply
"""
import os
import sys

WS = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
OLD = r"C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE"
NEW = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"

LIVE_FILES = [
    r"SCRIPTS\paper_console.ps1",
    r"SCRIPTS\lp_dump.ps1",
    r"SCRIPTS\probe_mod_command_overlap.ps1",
    r"SCRIPTS\cleanup_archive_20261220.ps1",
    r"SERVER_PAPER\phong\gen_skills.ps1",
    r"PROJECTS\ThieuNienTayDu\p3_count_tests.ps1",
    r"PROJECTS\ThieuNienTayDu\p4_audit_cmds.ps1",
]


def main():
    apply = "--apply" in sys.argv
    changed = 0
    for rel in LIVE_FILES:
        path = os.path.join(WS, rel)
        if not os.path.exists(path):
            print("MISSING:", rel)
            continue
        with open(path, "r", encoding="utf-8", errors="replace") as fh:
            text = fh.read()
        n = text.count(OLD)
        if n == 0:
            print("no-change:", rel)
            continue
        new_text = text.replace(OLD, NEW)
        print("%s %-55s (%d line)" % ("FIX" if apply else "WOULD-FIX", rel, n))
        changed += 1
        if apply:
            with open(path, "w", encoding="utf-8", newline="") as fh:
                fh.write(new_text)
    print("-" * 60)
    print(("APPLIED: %d files" if apply else "DRY-RUN: %d files would change") % changed)
    return 0


if __name__ == "__main__":
    sys.exit(main())
