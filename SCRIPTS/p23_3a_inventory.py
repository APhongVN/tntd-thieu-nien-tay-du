#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
p23_3a_inventory.py - P23.3-A (A_PhongVN) READ-ONLY inventory of per-player gameplay data.

Khac SCRIPTS/p23_3_scan_player_data.py (chi co danh sach UUID co dinh, bo file > 8 MiB):
  * UUID suy ra tu cac NGUON THAM CHIEU (usercache.json, bridge store, ten file
    playerdata/stats/advancements/userdata, world/tntd_data, AuthMe sqlite).
  * Moi file trong SERVER_PAPER deu duoc xem xet; thu muc bo qua duoc GHI RO ly do.
  * Khong sua/xoa bat ky file nao. Chi doc, ghi ket qua vao TEST_RESULTS.

Ket qua trong <out>:
  P23_3A_INVENTORY_FILES.csv   - tung file: category, format, bytes, so UUID
  P23_3A_INVENTORY_SOURCES.csv - tung NGUON du lieu: so ho so, pham vi, truong
  P23_3A_UUID_MAP.csv          - UUID -> ten + nguon xac minh + bridge hero/xp
  P23_3A_INVENTORY_SUMMARY.txt - tom tat
"""
import os
import re
import csv
import json
import sqlite3
import sys
from datetime import datetime

SRV = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\SERVER_PAPER"
OUT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\TEST_RESULTS\P23_3A_20261224"

# Thu muc KHONG the la du lieu nguoi choi (runtime/tai lap duoc) - ghi ro ly do.
SKIP = [
    ("\\libraries\\", "Paper runtime libraries (jar)"),
    ("\\versions\\", "Paper version jar"),
    ("\\cache\\", "Paper cache (mojang/minecraft jar)"),
    ("\\.paper-remapped\\", "Paper remapped plugins (tai sinh)"),
    ("\\bluemap\\", "BlueMap web tiles/render data"),
    ("\\plugins\\bettermodel\\.libs\\", "BetterModel runtime libs"),
    ("\\plugins\\luckperms\\libs\\", "LuckPerms runtime libs"),
    ("\\plugins\\worldedit\\assets\\", "WorldEdit asset cache"),
    ("\\plugins\\gravesx\\lib\\", "GravesX runtime lib"),
    ("\\logs\\", "server logs"),
    ("\\world\\region\\", "world region NBT (cong trinh/dia hinh)"),
    ("\\world\\entities\\", "world entity NBT"),
    ("\\world\\poi\\", "world POI"),
    ("\\world\\data\\", "world boss/raids/map data"),
    ("\\world\\datapacks\\", "datapack"),
    ("\\world\\serverconfig\\", "world server config"),
    ("\\plugins\\grimac\\databases\\", "GrimAC database"),
]
MAX_BYTES = 32 * 1024 * 1024  # 32 MiB

UUID_RE = re.compile(
    r"[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}")


def rel(path):
    return os.path.relpath(path, SRV)


def read_text(path):
    with open(path, "rb") as fh:
        data = fh.read(MAX_BYTES)
    return data.decode("utf-8", "replace")


def collect_uuids():
    """Uuid authority: usercache + ten file playerdata/stats/... + bridge + tntd_data + AuthMe."""
    uuid_names = {}
    bridge_profiles = {}

    uc = os.path.join(SRV, "usercache.json")
    if os.path.exists(uc):
        for e in json.loads(read_text(uc)):
            uuid_names.setdefault(e["uuid"].lower(), set()).add(
                "usercache.json:" + e["name"])

    bridge = os.path.join(SRV, "plugins", "TntdRpgBridge", "tntd_bridge_players.json")
    if os.path.exists(bridge):
        txt = read_text(bridge)
        for m in UUID_RE.finditer(txt):
            uuid_names.setdefault(m.group(0).lower(), set()).add("bridge store")
        pat = (r'\{\s*"id"\s*:\s*"([0-9a-f\-]{36})"\s*,\s*"hero"\s*:\s*"([^"]*)"'
               r'\s*,\s*"xp"\s*:\s*(-?\d+)')
        for m in re.finditer(pat, txt):
            bridge_profiles[m.group(1).lower()] = (m.group(2), int(m.group(3)))

    folder_sources = [
        (r"world\playerdata", "vanilla playerdata"),
        (r"world\stats", "vanilla stats"),
        (r"world\advancements", "vanilla advancements"),
        (r"plugins\Essentials\userdata", "Essentials userdata"),
        (r"plugins\Essentials\userdata-npc-backup", "Essentials npc backup"),
        (r"plugins\AuraSkills\userdata", "AuraSkills userdata"),
        (r"plugins\Quests\data", "Quests player data"),
        (r"plugins\MythicMobs\data\players", "MythicMobs player data"),
        (r"plugins\GriefPreventionData\PlayerData", "GriefPrevention player data"),
        (r"world\ec_player_profiles", "EssentialCommands player profile"),
        (r"world\modplayerdata", "mod-era player data"),
    ]
    for sub, label in folder_sources:
        d = os.path.join(SRV, sub)
        if not os.path.isdir(d):
            continue
        for fn in os.listdir(d):
            for m in UUID_RE.finditer(fn):
                uuid_names.setdefault(m.group(0).lower(), set()).add(label)

    mod_uuids = set()
    td = os.path.join(SRV, "world", "tntd_data")
    if os.path.isdir(td):
        for fn in ("data_overworld.json", "tntd_aura_stats.json", "data_default.json"):
            p = os.path.join(td, fn)
            if os.path.exists(p):
                txt = read_text(p)
                for m in UUID_RE.finditer(txt):
                    u = m.group(0).lower()
                    mod_uuids.add(u)
                    uuid_names.setdefault(u, set()).add("world/tntd_data/" + fn)

    authme_accounts = []
    db = os.path.join(SRV, "plugins", "AuthMe", "authme.db")
    if os.path.exists(db):
        try:
            uri = "file:%s?mode=ro" % db.replace("\\", "/")
            con = sqlite3.connect(uri, uri=True)
            cur = con.cursor()
            cur.execute("SELECT name FROM sqlite_master WHERE type='table'")
            tables = [r[0] for r in cur.fetchall()]
            if "authme" in tables:
                cur.execute("PRAGMA table_info(authme)")
                cols = [r[1] for r in cur.fetchall()]
                keep = [c for c in ("id", "username", "realname", "regdate",
                                    "lastlogin") if c in cols]
                cur.execute("SELECT %s FROM authme" % ",".join(keep))
                for row in cur.fetchall():
                    authme_accounts.append(dict(zip(keep, row)))
            con.close()
        except Exception as exc:
            print("WARN authme:", exc)

    return uuid_names, bridge_profiles, mod_uuids, authme_accounts

    return data.decode("utf-8", "replace")



def scan(all_uuids):
    rows = []
    skipped = []
    scanned = 0
    pat_dash = [u.encode("ascii") for u in all_uuids]
    pat_raw = [u.replace("-", "").encode("ascii") for u in all_uuids]

    for root, dirs, files in os.walk(SRV):
        low = (root + "\\").lower()
        reason = None
        for frag, why in SKIP:
            if frag in low:
                reason = why
                break
        if reason:
            skipped.append((rel(root), reason))
            dirs[:] = []
            continue
        for fn in files:
            path = os.path.join(root, fn)
            r = rel(path)
            try:
                size = os.path.getsize(path)
            except OSError:
                continue
            hit = {u.lower() for u in UUID_RE.findall(fn)}
            note = []
            fmt = os.path.splitext(fn)[1].lower().lstrip(".") or "none"
            if size == 0:
                note.append("empty")
            elif size <= MAX_BYTES:
                try:
                    with open(path, "rb") as fh:
                        data = fh.read()
                    scanned += 1
                    for i, b in enumerate(pat_dash):
                        if b in data:
                            hit.add(all_uuids[i])
                    for i, b in enumerate(pat_raw):
                        if b in data:
                            hit.add(all_uuids[i])
                    if size > 1_000_000:
                        note.append("large-body")
                except OSError:
                    note.append("read-error")
            else:
                note.append("gt32MiB-no-body-scan")
            rows.append({
                "path": r,
                "category": r.split(os.sep)[0] if os.sep in r else "(root)",
                "format": fmt,
                "bytes": size,
                "uuid_hits": len(hit),
                "uuids": ";".join(sorted(hit)[:4]),
                "note": ",".join(note),
            })
    return rows, skipped, scanned


def count(sub):
    p = os.path.join(SRV, sub)
    if not os.path.isdir(p):
        return 0
    return sum(1 for _, _, fns in os.walk(p) for _ in fns)


SOURCES = [
    ("plugins/TntdRpgBridge/tntd_bridge_players.json", "TntdRpgBridge 1.2.0",
     "JSON (tu viet)", "nguoi choi (1 file chung)", "xp, hero"),
    ("world/playerdata", "Vanilla/Paper 1.21.11", "NBT .dat", "nguoi choi (1 file/UUID)",
     "inventory, ender chest, vi tri, XP vanilla, health, stats"),
    ("world/stats", "Vanilla/Paper", "JSON", "nguoi choi (1 file/UUID)",
     "thong ke (minecraft:killed ...)"),
    ("world/advancements", "Vanilla/Paper", "JSON", "nguoi choi (1 file/UUID)",
     "tien trinh advancement"),
    ("plugins/Essentials/userdata", "EssentialsX 2.22.1", "YAML", "nguoi choi",
     "vi tri, homes, balance (Vault), last-logout"),
    ("plugins/AuraSkills/userdata", "AuraSkills 2.4.2", "YAML", "nguoi choi",
     "skills level/xp, mana"),
    ("plugins/Quests/data", "Quests 5.3.2", "YAML", "nguoi choi", "tien trinh quest"),
    ("plugins/MythicMobs/data/players", "MythicMobs 5.14.0", "JSON", "nguoi choi",
     "du lieu player cua MythicMobs"),
    ("plugins/GriefPreventionData/PlayerData", "GriefPrevention 16.18.7", "binary 8B",
     "nguoi choi", "claim blocks / accrued"),
    ("plugins/AuthMe/authme.db", "AuthMe 6.1.0-b2795", "SQLite", "nguoi choi (1 bang)",
     "TAI KHOAN dang nhap - NGOAI PHAM VI"),
    ("plugins/WorldGuard/worlds/*/regions.yml", "WorldGuard 7.0.17", "YAML",
     "dung chung (cong trinh)", "region tntd_spawn"),
    ("plugins/LuckPerms/luckperms-h2-v2.mv.db", "LuckPerms 5.5.95", "H2", "dung chung",
     "nhom/quyen - NGOAI PHAM VI"),
    ("plugins/CoreProtect/database.duckdb", "CoreProtect 25.0", "DuckDB",
     "dung chung (lich su block)", "log thao tac block"),
    ("plugins/GravesX/data/graves.data.mv.db", "GravesX 2026.4.9.3", "H2", "dung chung",
     "mo (grave) cua nguoi choi"),
    ("world/tntd_data/data_overworld.json", "mod Fabric (legacy)", "JSON",
     "dung chung, key theo UUID", "heroes, xp, mana, rage, balances (UUID mod-era)"),
    ("world/tntd_data/tntd_aura_stats.json", "mod Fabric (legacy)", "JSON",
     "dung chung, key theo UUID", "aura stats"),
    ("world/modplayerdata", "mod Fabric (legacy)", "NBT .dat", "nguoi choi",
     "legacy mod playerdata"),
    ("world/ec_player_profiles", "EssentialCommands (legacy)", "binary .dat", "nguoi choi",
     "profile cu"),
    ("plugins/BetterModel/players", "BetterModel 3.9.0-SNAPSHOT-564", "binary", "nguoi choi",
     "skin/model override"),
    ("plugins/ItemEdit/database", "ItemEdit 4.0.2", "binary", "nguoi choi", "item da sua"),
    ("plugins/Veinminer", "Veinminer 2.14.1", "-", "cau hinh", "khong co du lieu nguoi choi"),
]


def main():
    os.makedirs(OUT, exist_ok=True)
    stamp = datetime.now().strftime("%Y-%m-%d %H:%M:%S")

    uuid_names, bridge_profiles, mod_uuids, authme_accounts = collect_uuids()
    all_uuids = sorted(uuid_names.keys())
    rows, skipped, scanned = scan(all_uuids)

    with open(os.path.join(OUT, "P23_3A_INVENTORY_FILES.csv"), "w", newline="",
              encoding="utf-8") as fh:
        w = csv.DictWriter(fh, fieldnames=["path", "category", "format", "bytes",
                                           "uuid_hits", "uuids", "note"])
        w.writeheader()
        for r in sorted(rows, key=lambda x: x["path"]):
            w.writerow(r)

    with open(os.path.join(OUT, "P23_3A_INVENTORY_SOURCES.csv"), "w", newline="",
              encoding="utf-8") as fh:
        w = csv.writer(fh)
        w.writerow(["path", "owner_plugin", "storage", "scope", "records_found",
                    "fields_candidate"])
        for path, owner, storage, scope, fields in SOURCES:
            rec = count(path.replace("/", "\\")) if not path.endswith(
                (".json", ".db", ".duckdb", "-v2.mv.db", "regions.yml")) else 0
            if path.endswith("tntd_bridge_players.json"):
                rec = len(bridge_profiles)
            elif path.endswith("authme.db"):
                rec = len(authme_accounts)
            elif path.endswith("data_overworld.json"):
                rec = len(mod_uuids)
            w.writerow([path, owner, storage, scope, rec, fields])

    with open(os.path.join(OUT, "P23_3A_UUID_MAP.csv"), "w", newline="",
              encoding="utf-8") as fh:
        w = csv.writer(fh)
        w.writerow(["uuid", "name", "sources", "bridge_hero", "bridge_xp"])
        for u in all_uuids:
            name = ""
            for s in uuid_names[u]:
                if s.startswith("usercache.json:"):
                    name = s.split(":", 1)[1]
            hero, xp = bridge_profiles.get(u, ("", ""))
            w.writerow([u, name, "|".join(sorted(uuid_names[u])), hero, xp])

    hits = [r for r in rows if r["uuid_hits"] > 0]
    out = []
    out.append("P23.3-A INVENTORY (read-only) - %s" % stamp)
    out.append("SERVER_PAPER = %s" % SRV)
    out.append("UUID authority set: %d" % len(all_uuids))
    out.append("Files enumerated: %d   bodies scanned: %d" % (len(rows), scanned))
    out.append("Files with >=1 player UUID: %d" % len(hits))
    out.append("Bridge store profiles: %d (xp>0: %d, hero set: %d)" % (
        len(bridge_profiles),
        sum(1 for v in bridge_profiles.values() if v[1] > 0),
        sum(1 for v in bridge_profiles.values() if v[0])))
    out.append("AuthMe accounts: %d (NGOAI PHAM VI)" % len(authme_accounts))
    out.append("")
    out.append("Files with UUID, by category:")
    cats = {}
    for r in hits:
        cats[r["category"]] = cats.get(r["category"], 0) + 1
    for k in sorted(cats):
        out.append("  %-26s %d" % (k, cats[k]))
    out.append("")
    out.append("Skipped directories (reason):")
    for p, why in skipped:
        out.append("  %-48s %s" % (p, why))
    with open(os.path.join(OUT, "P23_3A_INVENTORY_SUMMARY.txt"), "w",
              encoding="utf-8") as fh:
        fh.write("\n".join(out) + "\n")

    print("\n".join(out))
    print("OUT:", OUT)
    return 0


if __name__ == "__main__":
    sys.exit(main())
