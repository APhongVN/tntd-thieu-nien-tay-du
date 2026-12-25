#!/usr/bin/env python3
"""Tạo PLUGIN_LOCKFILE.csv (SHA-256) — IDEA-0974. CHỈ ĐỌC metadata JAR, KHÔNG mở nội dung SECRETS."""
import csv, hashlib, os, sys, datetime

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\SERVER_PAPER\plugins"
OUT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\DOCUMENTATION\PLUGIN_LOCKFILE.csv"

def sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()

def main():
    rows = []
    for name in sorted(os.listdir(ROOT)):
        if not name.lower().endswith(".jar"):
            continue
        p = os.path.join(ROOT, name)
        rows.append({
            "file": name,
            "size_bytes": os.path.getsize(p),
            "sha256": sha256(p),
            "mtime_utc": datetime.datetime.utcfromtimestamp(os.path.getmtime(p)).isoformat() + "Z",
        })
    with open(OUT, "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, fieldnames=["file", "size_bytes", "sha256", "mtime_utc"])
        w.writeheader(); w.writerows(rows)
    print(f"Wrote {len(rows)} rows -> {OUT}")

if __name__ == "__main__":
    main()
