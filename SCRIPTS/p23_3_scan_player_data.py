#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
p23_3_scan_player_data.py - P23.3 (A_PhongVN) READ-ONLY scan: tim MOI file chua UUID nguoi choi.
Chi doc file, khong sua gi. Ket qua: danh sach file + so UUID khop.
"""
import os
import re
import sys

SRV = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\SERVER_PAPER"

UUIDS = [
    "8c43efd2-3a09-39bc-877e-2293485f9c3f",  # A_PhongVN (owner)
    "e1cc315e-6bf7-3154-889a-a9db3d803767",  # truong12345
    "aac75684-bffa-37d2-be9a-48a1603c7cf8",  # Toji
    "631791fd-bfca-3af6-9363-f97626497d3a",  # minhnhatdeptri
    "8948ee14-c0d8-3ca4-ae3e-e9f3682e6543",  # vuthanhdo
    "805ea4ea-f96f-3e05-a951-8bc80173bd35",  # lann12345
    "b99041f7-5027-3cd0-8704-21b3ada5ce21",  # SikeThuocla
    "fbf35228-05e4-3bbc-9cd0-d129729a0727",  # quyett_fps
    "b8e46504-274d-3847-ac77-ed94dbe8064b",  # Wemmbu
    "ea0d455a-a81a-3555-8771-7130f2a61cf3",  # giahung1
    "4c4a2878-15dc-31f5-9855-b2f5d856c462",  # BlockmanGo
    "364be7ad-6502-31fa-befe-e81a7fc0d66a",  # raumalala3
    "6146d944-6d75-38de-9a7d-5b19cac9fe17",  # lequocminh
    "6f1f8cba-2682-394d-8dd4-bf5cb19d888a",  # Lion_TNH
    "72538117-11ac-3626-a674-ac99fb020237",  # haidong
    "534b9c22-0829-399e-9e97-06b2b2d958fb",  # Teawood
    "dadf1714-d852-32f5-8018-b9d16d75c8ea",  # Hirokata_
    "528238f0-383f-3dd5-9763-7fd17cbb7bee",  # Siloe_Ice
    "8e1e5cb2-1158-4193-858b-7adfaf7a7837",  # mod-era legacy A_PhongVN
]

SKIP_DIR = ("\\logs\\", "\\cache\\", "\\.paper-remapped\\", "\\libraries\\", "\\versions\\",
            "\\bluemap\\web\\", "\\natives\\", "\\.libs\\", "\\lib\\", "\\backups\\",
            "\\translations\\")
MAX_BYTES = 8 * 1024 * 1024


def main():
    pat_bytes = [u.encode("ascii") for u in UUIDS]
    pat_raw = [u.replace("-", "").encode("ascii") for u in UUIDS]
    hits = {}
    scanned = 0
    for root, dirs, files in os.walk(SRV):
        low = (root + "\\").lower()
        if any(s.lower() in low for s in SKIP_DIR):
            dirs[:] = []
            continue
        for fn in files:
            path = os.path.join(root, fn)
            try:
                if os.path.getsize(path) > MAX_BYTES or os.path.getsize(path) == 0:
                    continue
                with open(path, "rb") as fh:
                    data = fh.read()
            except Exception:
                continue
            scanned += 1
            found = set()
            for i, b in enumerate(pat_bytes):
                if b in data:
                    found.add(UUIDS[i])
            for i, b in enumerate(pat_raw):
                if b in data:
                    found.add(UUIDS[i])
            # ten file la UUID
            base = fn.lower()
            for u in UUIDS:
                if base.startswith(u):
                    found.add(u)
            if found:
                hits[path] = len(found)
    print("FILES SCANNED:", scanned)
    print("FILES WITH PLAYER-UUID:", len(hits))
    for path in sorted(hits):
        rel = path[len(SRV) + 1:]
        print("  [%2d] %s" % (hits[path], rel))
    return 0


if __name__ == "__main__":
    sys.exit(main())
