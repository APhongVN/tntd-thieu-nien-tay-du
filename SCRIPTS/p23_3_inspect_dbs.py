#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
p23_3_inspect_dbs.py - P23.3 (A_PhongVN) READ-ONLY inspection of player-data databases.
Khong ghi, khong xoa. Chi doc de lap danh sach du lieu nguoi choi.
"""
import os
import sqlite3
import sys
import json

SRV = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\SERVER_PAPER"


def sqlite_dump(path, label):
    print("=" * 70)
    print("SQLITE:", label)
    print("PATH  :", path)
    if not os.path.exists(path):
        print("  MISSING")
        return
    print("  size:", os.path.getsize(path))
    uri = "file:" + path.replace("\\", "/") + "?mode=ro"
    try:
        con = sqlite3.connect(uri, uri=True)
    except Exception as exc:  # noqa
        print("  OPEN FAIL:", exc)
        return
    cur = con.cursor()
    try:
        tables = [r[0] for r in cur.execute(
            "select name from sqlite_master where type='table' order by name")]
    except Exception as exc:  # noqa
        print("  QUERY FAIL:", exc)
        con.close()
        return
    print("  tables:", tables)
    for t in tables:
        try:
            cols = [d[0] for d in cur.execute("select * from \"%s\" limit 1" % t).description]
            n = cur.execute("select count(*) from \"%s\"" % t).fetchone()[0]
        except Exception as exc:  # noqa
            print("   -", t, "ERR", exc)
            continue
        print("   - %s rows=%d cols=%s" % (t, n, cols))
    con.close()


def main():
    targets = [
        (os.path.join(SRV, "plugins", "AuthMe", "authme.db"), "AuthMe accounts"),
        (os.path.join(SRV, "plugins", "WorldGuard", "cache", "profiles.sqlite"), "WorldGuard profiles cache"),
        (os.path.join(SRV, "plugins", "GrimAC", "data", "history.v1.db"), "GrimAC history"),
    ]
    for path, label in targets:
        sqlite_dump(path, label)
    return 0


if __name__ == "__main__":
    sys.exit(main())
