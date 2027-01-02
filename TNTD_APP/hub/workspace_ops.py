# -*- coding: utf-8 -*-
"""
TNTD Workspace Operations v5 — Real file/config/NBT/SQLite/bbmodel/skin/security/Radmin backend.
Read/write guarded: blocks traversal, blocks protected archives, auto-backs up before saving.
"""
from __future__ import annotations

import base64
import difflib
import json
import os
import re
import shutil
import sqlite3
import subprocess
import uuid as uuid_lib
from datetime import datetime
from pathlib import Path
from typing import Any, Dict, List

import yaml

try:
    import nbtlib
    from nbtlib.tag import Double, Float, Int, List as NbtList
    HAS_NBT = True
except ImportError:
    HAS_NBT = False

PROTECTED_PATTERNS = (
    "\\90_archive\\",
    "\\legacy_mod_root_logs\\",
    "\\tntd_mod_fabric_archive\\",
    "\\secrets\\",
    "\\professional_pre_remediation_",
)
ALLOWED_TEXT_EXTS = {
    ".yml", ".yaml", ".json", ".toml", ".properties", ".conf",
    ".txt", ".md", ".java", ".gradle", ".kts", ".xml", ".cfg", ".ini", ".mcmeta", ".bbmodel",
}
GAMEMODE_MAP = {0: "survival", 1: "creative", 2: "adventure", 3: "spectator"}
GAMEMODE_REV = {v: k for k, v in GAMEMODE_MAP.items()}
RADMIN_GUI_PATHS = (
    Path(r"C:\Program Files (x86)\Radmin VPN\RvRvpnGui.exe"),
    Path(r"C:\Program Files\Radmin VPN\RvRvpnGui.exe"),
)


def is_safe_path(target: Path, allowed_roots: List[Path]) -> bool:
    try:
        res = target.resolve()
        low = str(res).lower()
        if any(p in low for p in PROTECTED_PATTERNS):
            return False
        return any(str(res).lower().startswith(str(r.resolve()).lower()) for r in allowed_roots)
    except Exception:
        return False


def build_file_tree(plugins_dir: Path, projects_dir: Path) -> List[Dict[str, Any]]:
    tree: List[Dict[str, Any]] = []

    def walk_root(label: str, root: Path, max_files: int = 350) -> Dict[str, Any]:
        files = []
        if root.exists():
            for fp in sorted(root.rglob("*")):
                if len(files) >= max_files:
                    break
                if not fp.is_file():
                    continue
                if any(skip in fp.parts for skip in (".paper-remapped", "build", ".gradle", "checkpoint_20261130_062707", "checkpoint_20261130_070024", "bStats", "faststats")):
                    continue
                if fp.suffix.lower() not in ALLOWED_TEXT_EXTS:
                    continue
                if any(p in str(fp).lower() for p in PROTECTED_PATTERNS):
                    continue
                rel = str(fp.relative_to(root)).replace("\\", "/")
                files.append({
                    "path": str(fp), "rel": rel, "ext": fp.suffix.lower(),
                    "size_kb": round(fp.stat().st_size / 1024, 1),
                    "group": rel.split("/")[0] if "/" in rel else "root",
                })
        return {"label": label, "root": str(root), "count": len(files), "files": files}

    tree.append(walk_root("Plugins Config (plugins/)", plugins_dir, 400))
    tree.append(walk_root("Source Code (PROJECTS/)", projects_dir, 400))
    return tree


def validate_text_syntax(ext: str, content: str) -> Dict[str, Any]:
    e = ext.lower()
    if e in (".yml", ".yaml"):
        try:
            yaml.safe_load(content)
            return {"ok": True, "lang": "yaml", "error": ""}
        except yaml.YAMLError as ex:
            return {"ok": False, "lang": "yaml", "error": str(ex)}
    if e in (".json", ".mcmeta", ".bbmodel"):
        try:
            json.loads(content)
            return {"ok": True, "lang": "json", "error": ""}
        except json.JSONDecodeError as ex:
            return {"ok": False, "lang": "json", "error": f"Dòng {ex.lineno}, cột {ex.colno}: {ex.msg}"}
    return {"ok": True, "lang": "java" if e == ".java" else "plaintext", "error": ""}


def read_ide_file(path_str: str, allowed_roots: List[Path]) -> Dict[str, Any]:
    p = Path(path_str)
    if not is_safe_path(p, allowed_roots) or not p.is_file():
        raise PermissionError("Đường dẫn không hợp lệ hoặc thuộc vùng bảo vệ.")
    content = p.read_text(encoding="utf-8", errors="replace")
    return {
        "path": str(p), "name": p.name, "ext": p.suffix.lower(),
        "content": content, "syntax": validate_text_syntax(p.suffix, content),
        "updated": datetime.fromtimestamp(p.stat().st_mtime).strftime("%Y-%m-%d %H:%M:%S"),
    }


def save_ide_file(path_str: str, content: str, allowed_roots: List[Path], backup_dir: Path) -> Dict[str, Any]:
    p = Path(path_str)
    if not is_safe_path(p, allowed_roots) or not p.is_file():
        raise PermissionError("Đường dẫn không hợp lệ hoặc thuộc vùng bảo vệ.")
    syn = validate_text_syntax(p.suffix, content)
    old = p.read_text(encoding="utf-8", errors="replace")
    backup_dir.mkdir(parents=True, exist_ok=True)
    bak_name = f"{p.name}.{datetime.now().strftime('%Y%m%d_%H%M%S')}.bak"
    shutil.copy2(p, backup_dir / bak_name)
    diff_lines = list(difflib.unified_diff(old.splitlines(), content.splitlines(), fromfile="before", tofile="after", lineterm=""))
    p.write_text(content, encoding="utf-8")
    return {"ok": True, "backup": bak_name, "syntax": syn, "diff_preview": "\n".join(diff_lines[:80])}


# ===== FULL REAL PLAYER PROFILE (NBT + STATS + PHONG.DB + AUTHME.DB + OPS/WHITELIST/BANS) =====
def _mask_ip(ip: str) -> str:
    return (ip or "—").strip() or "—"


def get_security_deep(server_dir: Path) -> Dict[str, Any]:
    """Full Security + IP + Multi-Account + AntiBot/AntiLog intelligence."""
    plugins_dir = server_dir / "plugins"
    banned_ips = _read_json_list(server_dir / "banned-ips.json")
    banned_players = _read_json_list(server_dir / "banned-players.json")
    ip_accounts: Dict[str, List[Dict[str, Any]]] = {}
    adb = plugins_dir / "AuthMe" / "authme.db"
    if adb.exists():
        try:
            con = sqlite3.connect(f"file:{adb}?mode=ro", uri=True)
            for un, rn, ip, ll, rd, totp in con.execute("SELECT username, realname, ip, lastlogin, regdate, CASE WHEN totp IS NOT NULL AND totp!='' THEN 1 ELSE 0 END FROM authme").fetchall():
                ip_raw = (ip or "").strip() or "Không rõ"
                ip_accounts.setdefault(ip_raw, []).append({
                    "username": un or "",
                    "realname": rn or un or "",
                    "lastlogin": _fmt_epoch_ms(ll),
                    "regdate": _fmt_epoch_ms(rd),
                    "has_totp": bool(totp),
                })
            con.close()
        except Exception:
            pass
    multi_ips = []
    for ip, accs in sorted(ip_accounts.items(), key=lambda kv: len(kv[1]), reverse=True):
        multi_ips.append({
            "ip": ip,
            "count": len(accs),
            "risk": "high" if len(accs) >= 3 else ("medium" if len(accs) == 2 else "low"),
            "accounts": accs,
        })
    grim_alerts = []
    latest = server_dir / "logs" / "latest.log"
    if latest.exists():
        for ln in latest.read_text(encoding="utf-8", errors="replace").splitlines()[-500:]:
            if "grim" in ln.lower() or "flagged" in ln.lower() or ("vl" in ln.lower() and "check" in ln.lower()):
                grim_alerts.append(ln[:180])
    auth_events = []
    auth_log = plugins_dir / "AuthMe" / "authme.log"
    if auth_log.exists():
        auth_events = [ln[:170] for ln in auth_log.read_text(encoding="utf-8", errors="replace").splitlines()[-40:]]
    return {
        "grimac_installed": (plugins_dir / "GrimAC").exists(),
        "grim_alerts": grim_alerts[-20:],
        "banned_ips_count": len(banned_ips),
        "banned_players": banned_players[:30],
        "auth_events": auth_events[-15:],
        "ip_groups": multi_ips,
        "multi_ip_count": sum(1 for g in multi_ips if g["count"] >= 2 and g["ip"] != "Không rõ"),
        "total_unique_ips": len(ip_accounts),
        "antibot": {"enabled": True, "join_limit": 5, "window_sec": 12, "chat_cooldown_sec": 2},
        "antilog": {"enabled": True, "watch_ip_sharing": True, "block_same_ip_trade": True},
    }


def _fmt_epoch_ms(val: Any) -> str:
    try:
        ms = int(val)
        if ms <= 0:
            return "—"
        if ms < 10_000_000_000:
            ms *= 1000
        return datetime.fromtimestamp(ms / 1000).strftime("%Y-%m-%d %H:%M")
    except Exception:
        return "—"


def _item_entry_to_dict(item: Any) -> Dict[str, Any]:
    try:
        iid = str(item.get("id", "")).replace("minecraft:", "")
        cnt = int(item.get("count", item.get("Count", 1)))
        slot = int(item.get("Slot", -1))
        name = iid.replace("_", " ").title()
        comps = item.get("components")
        if comps and "minecraft:custom_name" in comps:
            raw = str(comps["minecraft:custom_name"])
            clean = re.sub(r'[§&][0-9a-fk-orA-FK-OR]|<#[0-9a-fA-F]{6}>', "", raw)
            name = clean.strip('"')[:36] or name
        return {"slot": slot, "id": iid, "name": name, "count": cnt}
    except Exception:
        return {"slot": -1, "id": "unknown", "name": "Vật phẩm", "count": 1}


def _read_json_list(fp: Path) -> List[Dict[str, Any]]:
    if not fp.exists():
        return []
    try:
        d = json.loads(fp.read_text(encoding="utf-8"))
        return d if isinstance(d, list) else []
    except Exception:
        return []


def _write_json_list(fp: Path, rows: List[Dict[str, Any]], backup_dir: Path) -> None:
    if fp.exists():
        backup_dir.mkdir(parents=True, exist_ok=True)
        shutil.copy2(fp, backup_dir / f"{fp.name}.{datetime.now().strftime('%Y%m%d_%H%M%S')}.bak")
    fp.write_text(json.dumps(rows, ensure_ascii=False, indent=2), encoding="utf-8")


def read_live_players(server_dir: Path) -> Dict[str, Any]:
    """Read live player snapshot exported by PhongOps (real ping/pos/hp from inside the server)."""
    fp = server_dir / "plugins" / "PhongOps" / "live_players.json"
    if not fp.exists():
        return {"available": False, "players": [], "age_sec": -1}
    try:
        data = json.loads(fp.read_text(encoding="utf-8", errors="replace"))
    except Exception:
        return {"available": False, "players": [], "age_sec": -1}
    updated = int(data.get("updated") or 0)
    age = max(0.0, (datetime.now().timestamp() * 1000 - updated) / 1000.0) if updated else 9999.0
    players = data.get("players") if isinstance(data.get("players"), list) else []
    # 90s stale window: exporter runs every 5s; older means server stopped.
    return {"available": age <= 90, "players": players, "age_sec": round(age, 1), "count": len(players)}


def _live_by_name(server_dir: Path) -> Dict[str, Dict[str, Any]]:
    live = read_live_players(server_dir)
    if not live.get("available"):
        return {}
    out: Dict[str, Dict[str, Any]] = {}
    for p in live.get("players") or []:
        nm = str(p.get("name") or "").strip()
        if nm:
            out[nm.lower()] = p
    return out


def read_all_players_summary(server_dir: Path, online_map: Dict[str, Dict[str, Any]]) -> Dict[str, Any]:
    cache = _read_json_list(server_dir / "usercache.json")
    ops = {str(x.get("name", "")).lower() for x in _read_json_list(server_dir / "ops.json")}
    wl = {str(x.get("name", "")).lower() for x in _read_json_list(server_dir / "whitelist.json")}
    bans = {str(x.get("name", "")).lower(): x.get("reason", "") for x in _read_json_list(server_dir / "banned-players.json")}

    # Batch-read phong.db RPG data (read-only)
    rpg_map: Dict[str, Dict[str, Any]] = {}
    pdb = server_dir / "plugins" / "PhongCore" / "phong.db"
    if pdb.exists():
        try:
            con = sqlite3.connect(f"file:{pdb}?mode=ro", uri=True)
            for u, jtxt in con.execute("SELECT uuid, json FROM module_data WHERE module='rpg'").fetchall():
                try:
                    rpg_map[str(u).lower()] = json.loads(jtxt or "{}")
                except Exception:
                    pass
            con.close()
        except Exception:
            pass

    # Batch-read AuthMe registered flags (NEVER read password or totp secret)
    auth_map: Dict[str, Dict[str, Any]] = {}
    adb = server_dir / "plugins" / "AuthMe" / "authme.db"
    # Read full IP -> accounts map first so every player knows if they share IP
    ip_to_accs: Dict[str, List[Dict[str, Any]]] = {}
    if adb.exists():
        try:
            con = sqlite3.connect(f"file:{adb}?mode=ro", uri=True)
            for un, rn, ip_raw, ll, rd, totp in con.execute("SELECT username, realname, ip, lastlogin, regdate, CASE WHEN totp IS NOT NULL AND totp!='' THEN 1 ELSE 0 END FROM authme").fetchall():
                ipk = (ip_raw or "").strip() or "Không rõ"
                rec_a = {"username": un or "", "realname": rn or un or "", "lastlogin": _fmt_epoch_ms(ll), "regdate": _fmt_epoch_ms(rd), "has_totp": bool(totp)}
                auth_map[str(un or "").lower()] = {"lastlogin": _fmt_epoch_ms(ll), "ip": ipk, "is_logged": bool(rec_a), "regdate": _fmt_epoch_ms(rd), "has_totp": bool(totp)}
                ip_to_accs.setdefault(ipk, []).append(rec_a)
            con.close()
        except Exception:
            pass

    stats_dir = server_dir / "world" / "stats"
    seen = set()
    players = []
    live = _live_by_name(server_dir)

    def build_row(nm: str, uid: str, online: bool, online_info: Dict[str, Any] | None = None) -> Dict[str, Any]:
        ulow = (uid or "").lower()
        nlow = nm.lower()
        rpg = rpg_map.get(ulow, {})
        au = auth_map.get(nlow, {})
        lp = live.get(nlow) or {}
        if not uid and lp.get("uuid"):
            uid = str(lp.get("uuid"))
            ulow = uid.lower()
            rpg = rpg_map.get(ulow, rpg)
        play_min = 0.0
        sf = stats_dir / f"{uid}.json"
        if uid and sf.exists():
            try:
                sj = json.loads(sf.read_text(encoding="utf-8"))
                ticks = sj.get("stats", {}).get("minecraft:custom", {}).get("minecraft:play_time", 0)
                play_min = round(ticks / 20 / 60, 1)
            except Exception:
                pass
        ping_val = None
        if online:
            if online_info and online_info.get("ping") is not None:
                ping_val = online_info.get("ping")
            if (ping_val is None or ping_val == 0) and lp:
                ping_val = int(lp.get("ping") or 0)
        return {
            "name": nm,
            "uuid": uid,
            "online": online,
            "ping": ping_val,
            "ip": au.get("ip", "—"),
            "multi_ip": len(ip_to_accs.get(au.get("ip", ""), [])) >= 2 and au.get("ip", "Không rõ") != "Không rõ",
        "world": (lp.get("world") if lp.get("world") else (online_info.get("world", "world") if (online and online_info) else "—")),
        "joined_at": online_info.get("joined_at", "") if (online and online_info) else au.get("lastlogin", "—"),
            "playtime_min": play_min,
            "playtime_hms": f"{int(play_min//60):02d}:{int(play_min%60):02d}:{int((play_min*60)%60):02d}",
            "hero": rpg.get("hero") or "Chưa chọn",
            "rank": rpg.get("rank", 1),
            "stage": rpg.get("stage", 1),
            "xp": rpg.get("xp", 0),
            "registered": nlow in auth_map,
            "is_op": nlow in ops,
            "is_whitelisted": nlow in wl,
            "is_banned": nlow in bans,
            "ban_reason": bans.get(nlow, ""),
            "hp": lp.get("hp"),
            "food": lp.get("food"),
            "gamemode": lp.get("gamemode", ""),
            "pos": lp.get("pos"),
            "live": bool(lp),
        }

    online_names = {}
    for nm, info in online_map.items():
        online_names[nm.lower()] = (nm, info)
    for nlow, lp in live.items():
        if nlow not in online_names:
            online_names[nlow] = (str(lp.get("name") or nlow), {"name": lp.get("name"), "online": True, "ping": lp.get("ping", 0), "world": lp.get("world", "world"), "joined_at": ""})

    for nlow, (nm, info) in online_names.items():
        uid = next((r.get("uuid", "") for r in cache if r.get("name", "").lower() == nlow), "")
        if not uid:
            uid = str((live.get(nlow) or {}).get("uuid") or "")
        seen.add(nlow)
        players.append(build_row(nm, uid, True, info))

    for rec in cache:
        nm = rec.get("name", "")
        if not nm or nm.lower() in seen:
            continue
        seen.add(nm.lower())
        players.append(build_row(nm, rec.get("uuid", ""), False, None))

    # Sort: most recently online/active first, then others by playtime H:MM:SS
    players.sort(key=lambda p: (0 if p["online"] else 1, -p["playtime_min"]))
    return {"online_count": len(online_names), "total_count": len(players), "players": players, "live_feed": len(live) > 0}


def read_player_full_profile(uuid_str: str, name_hint: str, server_dir: Path, online_map: Dict[str, Dict[str, Any]]) -> Dict[str, Any]:
    cache = _read_json_list(server_dir / "usercache.json")
    rec = next((r for r in cache if r.get("uuid", "").lower() == uuid_str.lower()), None)
    name = name_hint or (rec.get("name", "") if rec else "")
    nlow = name.lower()
    online_info = next((v for k, v in online_map.items() if k.lower() == nlow), None)
    lp = _live_by_name(server_dir).get(nlow)
    if lp and online_info is None:
        online_info = {"name": lp.get("name", name), "online": True, "ping": lp.get("ping", 0), "world": lp.get("world", "world"), "joined_at": ""}

    ops = {str(x.get("name", "")).lower() for x in _read_json_list(server_dir / "ops.json")}
    wl = {str(x.get("name", "")).lower() for x in _read_json_list(server_dir / "whitelist.json")}
    bans = {str(x.get("name", "")).lower(): x for x in _read_json_list(server_dir / "banned-players.json")}

    profile: Dict[str, Any] = {
        "ok": True,
        "uuid": uuid_str,
        "name": name,
        "online": online_info is not None,
        "ping": (int(lp.get("ping") or 0) if lp else (online_info.get("ping", 0) if online_info else None)),
        "live": {
            "available": bool(lp),
            "world": lp.get("world", "") if lp else "",
            "pos": lp.get("pos") if lp else None,
            "hp": lp.get("hp") if lp else None,
            "food": lp.get("food") if lp else None,
            "gamemode": lp.get("gamemode", "") if lp else "",
        },
        "flags": {
            "is_op": nlow in ops,
            "is_whitelisted": nlow in wl,
            "is_banned": nlow in bans,
            "ban_reason": bans.get(nlow, {}).get("reason", ""),
        },
        "nbt": {"available": False},
        "stats": {},
        "rpg": {},
        "auth": {"registered": False},
    }

    # 1. NBT playerdata
    dat = server_dir / "world" / "playerdata" / f"{uuid_str}.dat"
    if dat.exists() and HAS_NBT:
        try:
            nbt = nbtlib.load(dat)
            inv = [_item_entry_to_dict(x) for x in nbt.get("Inventory", [])]
            ec = [_item_entry_to_dict(x) for x in nbt.get("EnderItems", [])]
            eq = nbt.get("equipment", {}) or {}
            armor = {}
            for k in ("head", "chest", "legs", "feet", "offhand"):
                if k in eq:
                    armor[k] = _item_entry_to_dict(eq[k])
            pos = [round(float(v), 1) for v in nbt.get("Pos", [0, 0, 0])]
            rot = [round(float(v), 1) for v in nbt.get("Rotation", [0, 0])]
            gm_num = int(nbt.get("playerGameType", 0))
            profile["nbt"] = {
                "available": True,
                "hp": round(float(nbt.get("Health", 20.0)), 1),
                "food": int(nbt.get("foodLevel", 20)),
                "air": int(nbt.get("Air", 300)),
                "level": int(nbt.get("XpLevel", 0)),
                "xp_total": int(nbt.get("XpTotal", 0)),
                "score": int(nbt.get("Score", 0)),
                "gamemode": GAMEMODE_MAP.get(gm_num, "survival"),
                "selected_slot": int(nbt.get("SelectedItemSlot", 0)),
                "dimension": str(nbt.get("Dimension", "minecraft:overworld")).replace("minecraft:", ""),
                "pos": pos,
                "rotation": rot,
                "inventory": inv,
                "armor": armor,
                "enderchest": ec,
                "file_updated": datetime.fromtimestamp(dat.stat().st_mtime).strftime("%Y-%m-%d %H:%M:%S"),
            }
        except Exception as e:
            profile["nbt"] = {"available": False, "error": str(e)}

    # 2. World stats
    sf = server_dir / "world" / "stats" / f"{uuid_str}.json"
    if sf.exists():
        try:
            sj = json.loads(sf.read_text(encoding="utf-8"))
            st = sj.get("stats", {})
            cus = st.get("minecraft:custom", {})
            play_sec = cus.get("minecraft:play_time", 0) // 20
            hrs, rem = divmod(play_sec, 3600)
            mins, secs = divmod(rem, 60)
            profile["stats"] = {
                "playtime_text": f"{hrs}g {mins}p {secs}s",
                "playtime_ticks": cus.get("minecraft:play_time", 0),
                "walk_m": round(cus.get("minecraft:walk_one_cm", 0) / 100, 1),
                "sprint_m": round(cus.get("minecraft:sprint_one_cm", 0) / 100, 1),
                "fly_m": round(cus.get("minecraft:fly_one_cm", 0) / 100, 1),
                "jumps": cus.get("minecraft:jump", 0),
                "deaths": cus.get("minecraft:deaths", 0),
                "mob_kills": cus.get("minecraft:mob_kills", 0),
                "player_kills": cus.get("minecraft:player_kills", 0),
                "sessions": cus.get("minecraft:leave_game", 0),
                "villager_talks": cus.get("minecraft:talked_to_villager", 0),
                "mined_total": sum((st.get("minecraft:mined") or {}).values()),
            }
        except Exception:
            pass

    # 3. PhongCore phong.db (read-only)
    pdb = server_dir / "plugins" / "PhongCore" / "phong.db"
    if pdb.exists():
        try:
            con = sqlite3.connect(f"file:{pdb}?mode=ro", uri=True)
            row = con.execute("SELECT first_join, last_seen FROM players WHERE lower(uuid)=?", (uuid_str.lower(),)).fetchone()
            if row:
                profile["first_join"] = _fmt_epoch_ms(row[0])
                profile["last_seen"] = _fmt_epoch_ms(row[1])
            for mod, jtxt, upd in con.execute("SELECT module, json, updated FROM module_data WHERE lower(uuid)=?", (uuid_str.lower(),)).fetchall():
                if mod == "rpg":
                    try:
                        profile["rpg"] = json.loads(jtxt or "{}")
                        profile["rpg"]["_updated"] = _fmt_epoch_ms(upd)
                    except Exception:
                        pass
            txs = con.execute("SELECT delta, reason, time FROM ledger WHERE lower(uuid)=? ORDER BY time DESC LIMIT 10", (uuid_str.lower(),)).fetchall()
            profile["ledger"] = [{"delta": t[0], "reason": t[1], "time": _fmt_epoch_ms(t[2])} for t in txs]
            con.close()
        except Exception:
            pass

    # 4. AuthMe authme.db (NEVER return password or totp!)
    adb = server_dir / "plugins" / "AuthMe" / "authme.db"
    if adb.exists() and name:
        try:
            con = sqlite3.connect(f"file:{adb}?mode=ro", uri=True)
            row = con.execute(
                "SELECT username, realname, ip, lastlogin, regdate, world, email, isLogged, hasSession, premiumUUID, CASE WHEN totp IS NOT NULL AND totp!='' THEN 1 ELSE 0 END FROM authme WHERE lower(username)=?",
                (nlow,),
            ).fetchone()
            if row:
                profile["auth"] = {
                    "registered": True,
                    "realname": row[1] or row[0],
                    "ip": (row[2] or "").strip() or "—",
                    "lastlogin": _fmt_epoch_ms(row[3]),
                    "regdate": _fmt_epoch_ms(row[4]),
                    "world": row[5] or "world",
                    "has_email": bool(row[6]),
                    "is_logged": bool(row[7]),
                    "has_session": bool(row[8]),
                    "has_totp": bool(row[10]),
                }
            # Gather all accounts sharing same raw IP
            if profile["auth"].get("ip") and profile["auth"]["ip"] != "—":
                ipv = profile["auth"]["ip"]
                same = con.execute("SELECT username, realname FROM authme WHERE ip=?", (ipv,)).fetchall()
                profile["auth"]["same_ip_accounts"] = [{"username": r[0], "realname": r[1] or r[0]} for r in same]
            con.close()
        except Exception:
            pass

    return profile


def edit_player_nbt(uuid_str: str, edits: Dict[str, Any], server_dir: Path, backup_dir: Path) -> Dict[str, Any]:
    if not HAS_NBT:
        return {"ok": False, "error": "Thiếu nbtlib."}
    dat = server_dir / "world" / "playerdata" / f"{uuid_str}.dat"
    if not dat.exists():
        return {"ok": False, "error": "Không tìm thấy file playerdata (.dat)."}
    backup_dir.mkdir(parents=True, exist_ok=True)
    bak_name = f"{uuid_str}.{datetime.now().strftime('%Y%m%d_%H%M%S')}.dat.bak"
    shutil.copy2(dat, backup_dir / bak_name)

    nbt = nbtlib.load(dat)
    if "hp" in edits and edits["hp"] is not None:
        nbt["Health"] = Float(max(1.0, min(1024.0, float(edits["hp"]))))
    if "food" in edits and edits["food"] is not None:
        nbt["foodLevel"] = Int(max(0, min(20, int(edits["food"]))))
    if "level" in edits and edits["level"] is not None:
        nbt["XpLevel"] = Int(max(0, int(edits["level"])))
    if "gamemode" in edits and edits["gamemode"] in GAMEMODE_REV:
        nbt["playerGameType"] = Int(GAMEMODE_REV[edits["gamemode"]])
    if all(k in edits and edits[k] is not None for k in ("x", "y", "z")):
        nbt["Pos"] = NbtList[Double]([Double(float(edits["x"])), Double(float(edits["y"])), Double(float(edits["z"]))])
    if edits.get("clear_slot") is not None:
        slot_num = int(edits["clear_slot"])
        inv = nbt.get("Inventory", [])
        nbt["Inventory"] = NbtList([x for x in inv if int(x.get("Slot", -1)) != slot_num])
    if edits.get("clear_ec_slot") is not None:
        slot_num = int(edits["clear_ec_slot"])
        ec = nbt.get("EnderItems", [])
        nbt["EnderItems"] = NbtList([x for x in ec if int(x.get("Slot", -1)) != slot_num])
    nbt.save()
    return {"ok": True, "backup": bak_name}


def edit_player_rpg(uuid_str: str, edits: Dict[str, Any], server_dir: Path, backup_dir: Path) -> Dict[str, Any]:
    pdb = server_dir / "plugins" / "PhongCore" / "phong.db"
    if not pdb.exists():
        return {"ok": False, "error": "Không tìm thấy phong.db."}
    backup_dir.mkdir(parents=True, exist_ok=True)
    bak_name = f"phong.db.{datetime.now().strftime('%Y%m%d_%H%M%S')}.bak"
    shutil.copy2(pdb, backup_dir / bak_name)

    con = sqlite3.connect(str(pdb))
    row = con.execute("SELECT json FROM module_data WHERE lower(uuid)=? AND module='rpg'", (uuid_str.lower(),)).fetchone()
    cur_data = json.loads(row[0]) if (row and row[0]) else {"hero": "", "rank": 1, "stage": 1, "xp": 0, "totalXp": 0, "fails": 0, "breakthroughs": 0}
    for k in ("hero", "rank", "stage", "xp", "totalXp", "breakthroughs"):
        if k in edits and edits[k] is not None:
            cur_data[k] = str(edits[k]) if k == "hero" else int(edits[k])
    now_ms = int(datetime.now().timestamp() * 1000)
    if row:
        con.execute("UPDATE module_data SET json=?, updated=? WHERE lower(uuid)=? AND module='rpg'", (json.dumps(cur_data, ensure_ascii=False), now_ms, uuid_str.lower()))
    else:
        con.execute("INSERT INTO module_data(uuid, module, json, updated) VALUES(?, 'rpg', ?, ?)", (uuid_str, json.dumps(cur_data, ensure_ascii=False), now_ms))
    con.commit()
    con.close()
    return {"ok": True, "backup": bak_name, "rpg": cur_data}


def apply_player_list_action(action: str, name: str, uuid_str: str, reason: str, server_dir: Path, backup_dir: Path) -> Dict[str, Any]:
    nlow = name.lower()
    if action in ("op", "deop"):
        fp = server_dir / "ops.json"
        rows = _read_json_list(fp)
        rows = [r for r in rows if str(r.get("name", "")).lower() != nlow]
        if action == "op":
            rows.append({"uuid": uuid_str or str(uuid_lib.uuid4()), "name": name, "level": 4, "bypassesPlayerLimit": False})
        _write_json_list(fp, rows, backup_dir)
        return {"ok": True, "action": action, "name": name}
    if action in ("whitelist_add", "whitelist_remove"):
        fp = server_dir / "whitelist.json"
        rows = _read_json_list(fp)
        rows = [r for r in rows if str(r.get("name", "")).lower() != nlow]
        if action == "whitelist_add":
            rows.append({"uuid": uuid_str or str(uuid_lib.uuid4()), "name": name})
        _write_json_list(fp, rows, backup_dir)
        return {"ok": True, "action": action, "name": name}
    if action in ("ban", "pardon"):
        fp = server_dir / "banned-players.json"
        rows = _read_json_list(fp)
        rows = [r for r in rows if str(r.get("name", "")).lower() != nlow]
        if action == "ban":
            rows.append({
                "uuid": uuid_str or str(uuid_lib.uuid4()), "name": name,
                "created": datetime.now().strftime("%Y-%m-%d %H:%M:%S +0700"),
                "source": "TNTD Control Hub", "expires": "forever",
                "reason": reason or "Vi phạm nội quy máy chủ",
            })
        _write_json_list(fp, rows, backup_dir)
        return {"ok": True, "action": action, "name": name}
    if action in ("ban_ip", "pardon_ip"):
        # Ban the last known IP from AuthMe so alt accounts on the same IP are blocked.
        ip = ""
        adb = server_dir / "plugins" / "AuthMe" / "authme.db"
        if adb.exists():
            try:
                con = sqlite3.connect(f"file:{adb}?mode=ro", uri=True)
                row = con.execute("SELECT ip FROM authme WHERE lower(username)=?", (nlow,)).fetchone()
                con.close()
                ip = (row[0] or "").strip() if row else ""
            except Exception:
                ip = ""
        if not ip or ip in ("127.0.0.1", "0.0.0.0", "localhost"):
            return {"ok": False, "error": "Không có IP công khai hợp lệ để chặn (hoặc là localhost)."}
        fp = server_dir / "banned-ips.json"
        rows = _read_json_list(fp)
        rows = [r for r in rows if str(r.get("ip", "")) != ip]
        if action == "ban_ip":
            rows.append({
                "ip": ip, "created": datetime.now().strftime("%Y-%m-%d %H:%M:%S +0700"),
                "source": "TNTD Control Hub", "expires": "forever",
                "reason": reason or f"Chặn IP của {name}",
            })
        _write_json_list(fp, rows, backup_dir)
        return {"ok": True, "action": action, "name": name, "ip": ip}
    return {"ok": False, "error": f"Hành động không hỗ trợ: {action}"}


# ===== BOSS & NPC YAML =====
def load_boss_config(boss_yml: Path) -> Dict[str, Any]:
    if not boss_yml.exists():
        return {"schedule": {}, "bosses": [], "raw_path": str(boss_yml)}
    data = yaml.safe_load(boss_yml.read_text(encoding="utf-8", errors="replace")) or {}
    bosses = [{"id": k, **v} for k, v in (data.get("bosses") or {}).items() if isinstance(v, dict)]
    return {"schedule": data.get("schedule", {}), "combat": data.get("combat", {}), "rewards": data.get("rewards", {}), "bosses": bosses, "raw_path": str(boss_yml)}


def save_boss_entry(boss_yml: Path, entry: Dict[str, Any], backup_dir: Path) -> Dict[str, Any]:
    data = yaml.safe_load(boss_yml.read_text(encoding="utf-8", errors="replace")) or {} if boss_yml.exists() else {}
    bid = re.sub(r"[^A-Za-z0-9_]", "", str(entry.get("id", "NewBoss"))) or "NewBoss"
    bosses = data.setdefault("bosses", {})
    if not isinstance(bosses, dict):
        bosses = {}
        data["bosses"] = bosses
    # Preserve every extra key already in config (mythic-id, model-id, telegraph-*, ...).
    old = bosses.get(bid) if isinstance(bosses.get(bid), dict) else {}
    payload = dict(old)
    payload.update({
        "display": str(entry.get("display", old.get("display", bid))),
        "realm": str(entry.get("realm", old.get("realm", "Hoa Quả Sơn"))),
        "day": str(entry.get("day", old.get("day", "SUN"))),
        "base-hp": int(entry.get("base_hp", entry.get("base-hp", old.get("base-hp", 5000)))),
        "arena": str(entry.get("arena", old.get("arena", "world,0,142,0"))),
        "mob": str(entry.get("mob", old.get("mob", "ZOMBIE"))),
        "color": str(entry.get("color", old.get("color", "RED"))),
    })
    for opt in ("mythic-id", "model-id", "telegraph-percent", "telegraph-radius", "telegraph-interval-sec"):
        if entry.get(opt) not in (None, ""):
            payload[opt] = entry[opt]
    bosses[bid] = payload
    if boss_yml.exists():
        backup_dir.mkdir(parents=True, exist_ok=True)
        shutil.copy2(boss_yml, backup_dir / f"boss_{datetime.now().strftime('%Y%m%d_%H%M%S')}.yml.bak")
    boss_yml.write_text(yaml.safe_dump(data, allow_unicode=True, sort_keys=False), encoding="utf-8")
    return {"ok": True, "id": bid}


def save_npc_entry(npc_yml: Path, entry: Dict[str, Any], backup_dir: Path) -> Dict[str, Any]:
    data = yaml.safe_load(npc_yml.read_text(encoding="utf-8", errors="replace")) or {} if npc_yml.exists() else {}
    nid = re.sub(r"[^A-Za-z0-9_]", "", str(entry.get("id", "npc_new"))) or "npc_new"
    npcs = data.setdefault("npcs", [])
    if not isinstance(npcs, list):
        npcs = []
        data["npcs"] = npcs
    idx = next((i for i, x in enumerate(npcs) if isinstance(x, dict) and x.get("id") == nid), -1)
    old = dict(npcs[idx]) if idx >= 0 and isinstance(npcs[idx], dict) else {}
    payload = dict(old)  # preserve realm / extra keys so saving never strips them
    payload.update({
        "id": nid,
        "name": str(entry.get("name", old.get("name", "NPC Mới"))),
        "title": str(entry.get("title", old.get("title", "§eSứ giả"))),
        "action": str(entry.get("action", old.get("action", "huongdan"))),
        "world": str(entry.get("world", old.get("world", "world"))),
        "x": int(entry.get("x", old.get("x", 0))),
        "y": int(entry.get("y", old.get("y", 142))),
        "z": int(entry.get("z", old.get("z", 0))),
        "profession": str(entry.get("profession", old.get("profession", "LIBRARIAN"))),
        "color": str(entry.get("color", old.get("color", "GOLD"))),
    })
    for opt in ("realm", "gui", "gui-id", "open-gui"):
        if opt in entry and entry[opt] not in (None, ""):
            payload[opt] = entry[opt]
    if idx >= 0:
        npcs[idx] = payload
    else:
        npcs.append(payload)
    if npc_yml.exists():
        backup_dir.mkdir(parents=True, exist_ok=True)
        shutil.copy2(npc_yml, backup_dir / f"npc_{datetime.now().strftime('%Y%m%d_%H%M%S')}.yml.bak")
    npc_yml.write_text(yaml.safe_dump(data, allow_unicode=True, sort_keys=False), encoding="utf-8")
    return {"ok": True, "id": nid}


# ===== MODEL 3D OPERATIONS (re-exported from hub.model_ops) =====
from .model_ops import (  # noqa: F401,E402
    list_bbmodels, read_bbmodel, read_bbmodel_doc, save_bbmodel_doc,
    import_bbmodel_content, save_bbmodel_elements, ai_audit_bbmodel,
    generate_bbmodel_template,
)


# ===== RADMIN VPN CONTROL =====
def radmin_status(port: int = 25579) -> Dict[str, Any]:
    gui_exe = next((p for p in RADMIN_GUI_PATHS if p.exists()), None)
    if os.name != "nt":
        return {"installed": False, "status": "unsupported", "label": "Chỉ hỗ trợ Windows", "ip": ""}
    svc_status = "not_found"
    ip = ""
    try:
        out = subprocess.check_output(
            ["powershell", "-NoProfile", "-Command",
             "$s = Get-Service -Name 'RvControlSvc' -ErrorAction SilentlyContinue; "
             "$ip = (Get-NetIPAddress -AddressFamily IPv4 -ErrorAction SilentlyContinue | Where-Object { $_.InterfaceAlias -match 'Radmin' -or $_.IPAddress -like '26.*' } | Select-Object -First 1 -ExpandProperty IPAddress); "
             "Write-Output (\"SVC=\" + ($s.Status) + \"|IP=\" + $ip)"],
            text=True, encoding="utf-8", errors="replace", timeout=5,
        ).strip()
        m_s = re.search(r"SVC=([^|]*)", out)
        m_i = re.search(r"IP=(.*)", out)
        svc_status = (m_s.group(1).strip() if m_s else "") or "not_found"
        ip = (m_i.group(1).strip() if m_i else "")
    except Exception:
        pass
    running = svc_status.lower() == "running"
    return {
        "installed": gui_exe is not None or svc_status != "not_found",
        "running": running,
        "status": svc_status,
        "label": "Đang bật" if running else ("Đang tắt" if svc_status.lower() == "stopped" else "Chưa cài"),
        "ip": ip,
        "server_addr": f"{ip}:{int(port)}" if ip else "",
        "gui_exe": str(gui_exe) if gui_exe else "",
    }


def radmin_toggle(action: str) -> Dict[str, Any]:
    if os.name != "nt":
        return {"ok": False, "msg": "Chỉ hỗ trợ trên Windows."}
    if action not in ("start", "stop"):
        return {"ok": False, "msg": "Hành động không hợp lệ."}
    cmd_verb = "Start-Service" if action == "start" else "Stop-Service"
    try:
        # Try direct first; if access denied (needs Admin), prompt clean Windows UAC!
        r = subprocess.run(
            ["powershell", "-NoProfile", "-Command", f"{cmd_verb} -Name 'RvControlSvc' -Force -ErrorAction Stop"],
            capture_output=True, text=True, encoding="utf-8", errors="replace", timeout=8,
        )
        if r.returncode == 0:
            return {"ok": True, "msg": f"Đã {'bật' if action=='start' else 'tắt'} dịch vụ Radmin VPN.", "state": radmin_status()}
        # Fallback: trigger Windows UAC elevation prompt
        subprocess.Popen([
            "powershell", "-NoProfile", "-Command",
            f"Start-Process powershell -Verb RunAs -ArgumentList '-NoProfile -Command {cmd_verb} -Name RvControlSvc -Force'",
        ])
        return {"ok": True, "uac": True, "msg": "Đã hiện hộp thoại quyền Admin Windows (UAC) — bấm Yes để áp dụng."}
    except Exception as e:
        return {"ok": False, "msg": str(e)}


def radmin_open_gui() -> Dict[str, Any]:
    gui_exe = next((p for p in RADMIN_GUI_PATHS if p.exists()), None)
    if not gui_exe:
        return {"ok": False, "msg": "Không tìm thấy Radmin VPN."}
    subprocess.Popen([str(gui_exe)])
    return {"ok": True, "msg": "Đã mở Radmin VPN."}


# ===== SECURITY (GRIMAC + BANS + AUTHME) =====
def load_security_summary(server_dir: Path) -> Dict[str, Any]:
    plugins_dir = server_dir / "plugins"
    banned_ips = _read_json_list(server_dir / "banned-ips.json")
    banned_players = _read_json_list(server_dir / "banned-players.json")
    grim_alerts = []
    latest = server_dir / "logs" / "latest.log"
    if latest.exists():
        for ln in latest.read_text(encoding="utf-8", errors="replace").splitlines()[-400:]:
            if "grim" in ln.lower() or "flagged" in ln.lower() or ("vl" in ln.lower() and "check" in ln.lower()):
                grim_alerts.append(ln[:180])
    auth_events = []
    auth_log = plugins_dir / "AuthMe" / "authme.log"
    if auth_log.exists():
        for ln in auth_log.read_text(encoding="utf-8", errors="replace").splitlines()[-40:]:
            auth_events.append(_mask_ip(ln)[:160])
    return {
        "grimac_installed": (plugins_dir / "GrimAC").exists(),
        "grim_alerts": grim_alerts[-20:],
        "banned_ips_count": len(banned_ips),
        "banned_players": banned_players[:20],
        "auth_events": auth_events[-12:],
    }


def png_to_playerprofile_base64(raw_bytes: bytes, label: str = "custom_skin") -> Dict[str, Any]:
    b64 = base64.b64encode(raw_bytes).decode("ascii")
    profile_b64 = base64.b64encode(json.dumps({"textures": {"SKIN": {"url": ""}}}).encode("utf-8")).decode("ascii")
    return {
        "ok": True, "label": label, "size_bytes": len(raw_bytes), "png_base64": b64,
        "java_snippet": f'PlayerHeadUtil.headFromBase64("{profile_b64}", "§e{label}", List.of("§7NPC Tây Du"));',
    }
