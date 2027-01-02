# -*- coding: utf-8 -*-
"""
Vietnamese Security Log Translator — turns GrimAC / AuthMe / PhongGuard raw technical lines
into clear, human-readable Vietnamese chat messages for the Security Live Feed.
Filters out Java stack traces, startup boilerplate (packetevents, grim-datastore migrations, etc.).
"""
from __future__ import annotations

import re
from collections import deque
from datetime import datetime
from pathlib import Path
from typing import Any, Dict, List


def _strip_prefix(line: str) -> str:
    s = line.strip()
    s = re.sub(r"^\[\d{2}:\d{2}:\d{2}\]\s*", "", s)
    s = re.sub(r"^\[\d{2}-\d{2}\s+\d{2}:\d{2}:\d{2}\]:\s*", "", s)
    s = re.sub(r"^\[[^\]]+/\w+\]:\s*", "", s)
    s = re.sub(r"^\[[A-Z ]+\]:\s*", "", s)
    return s.strip()


def translate_security_line(raw: str, source: str = "") -> Dict[str, Any] | None:
    """
    Returns None if the line is pure technical noise/stacktrace/startup boilerplate.
    Otherwise returns {readable, severity, category, actor, ts}.
    """
    s = raw.strip()
    if not s:
        return None
    low = s.lower()

    # Extract timestamp if present
    m_ts = re.search(r"(\d{2}:\d{2}:\d{2})", s)
    ts = m_ts.group(1) if m_ts else datetime.now().strftime("%H:%M:%S")

    # Ignore Java stack trace lines & FileNotFoundException noise
    if s.startswith("\tat ") or s.startswith("at java.") or s.startswith("at com.") or s.startswith("at org.") or s.startswith("at fr.") or s.startswith("Caused by:"):
        return None
    if "FileNotFoundException" in s or "BufferHolder" in s or "DatabaseReader" in s or "Reader.<init>" in s:
        return None

    body = _strip_prefix(s)

    # --- Noise / technical startup lines to hide ---
    noise_patterns = (
        "loading server plugin grimac",
        "loading packetevents",
        "loaded packetevents",
        "enabling grimac",
        "registering packets",
        "registering tick schedulers",
        "[grim-datastore]",
        "sqlite engine",
        "migration(s)",
        "storage initialized:",
        "history retention is configured",
        "luckperms detected",
        "placeholderapi",
        "registered a listener for ac.grim",
        "no maxmind credentials found",
        "no newer geo ip database uploaded",
        "there is no newer geo ip",
        "geoliteapi database",
        "premium invalid user",
    )
    if any(p in low for p in noise_patterns):
        return None

    # Also ignore bare star separator lines from Paper
    if re.match(r"^\*+$", body):
        return None

    # --- Actual security events translated to friendly Vietnamese ---
    # 1. GrimAC flag / anticheat detection
    m_flag = re.search(r"([A-Za-z0-9_]{2,16})\s+(?:failed|flagged)\s+([A-Za-z0-9_]+)\s*\((.*?)\)", body, re.I)
    if m_flag:
        player, check, detail = m_flag.group(1), m_flag.group(2), m_flag.group(3)
        return {
            "readable": f"{player} bị phát hiện dấu hiệu bất thường [{check}] — chi tiết: {detail}",
            "severity": "danger",
            "category": "Chống gian lận",
            "actor": player,
            "ts": ts,
        }

    # 2. PhongGuard GrimAC listener
    if "phongguard" in low and "grimac" in low:
        return {
            "readable": "Hệ thống PhongGuard đã kết nối thành công với GrimAC (đang tự động ghi nhận mọi cảnh báo hack).",
            "severity": "ok",
            "category": "Hệ thống bảo mật",
            "actor": "PhongGuard",
            "ts": ts,
        }

    # 3. GrimAC + ViaBackwards compatibility warning
    if "viabackwards" in low and "grimac" in low:
        return {
            "readable": "Cảnh báo tương thích: GrimAC và ViaBackwards có thể chưa đồng bộ khi người chơi phiên bản cũ dùng thuyền/ngựa.",
            "severity": "warn",
            "category": "Hệ thống bảo mật",
            "actor": "GrimAC",
            "ts": ts,
        }
    if "grimac" in low and "unsupported" in low and "older clients" in low:
        return None  # combined with previous line

    # 4. GrimAC version / update notice
    if "new grimac version found" in low or ("grimac" in low and "available" in low and "version" in low):
        m_v = re.search(r"version\s+([^\s]+)\s+is available", body, re.I)
        ver = f" ({m_v.group(1)})" if m_v else ""
        return {
            "readable": f"Có bản cập nhật mới cho GrimAC{ver} — nên cập nhật để chống hack tốt hơn.",
            "severity": "info",
            "category": "Cập nhật bảo mật",
            "actor": "GrimAC",
            "ts": ts,
        }
    if low.startswith("grim version:") or "grim version:" in low:
        mv = re.search(r"([0-9][0-9A-Za-z.\-]+)", body)
        ver = mv.group(1) if mv else ""
        return {
            "readable": f"GrimAC phiên bản {ver} đã khởi động và đang giám sát server.",
            "severity": "ok",
            "category": "Hệ thống bảo mật",
            "actor": "GrimAC",
            "ts": ts,
        }

    # 5. AuthMe captcha / wrong password / login success / register
    m_wrong = re.search(r"([A-Za-z0-9_]{2,16})\s+(?:failed to log in|logged in with wrong password|has not registered)", body, re.I)
    if m_wrong:
        return {
            "readable": f"Tài khoản {m_wrong.group(1)} nhập sai mật khẩu hoặc chưa đăng ký đúng cách.",
            "severity": "warn",
            "category": "Đăng nhập",
            "actor": m_wrong.group(1),
            "ts": ts,
        }
    m_wrong_ip = re.search(r"ip\s+([0-9a-fA-F.:]+)\s+has failed", body, re.I)
    if m_wrong_ip:
        return {
            "readable": f"Địa chỉ IP {m_wrong_ip.group(1)} vừa thử sai mật khẩu quá nhiều lần — đã tạm khóa đăng nhập.",
            "severity": "danger",
            "category": "Chặn IP / AntiBot",
            "actor": m_wrong_ip.group(1),
            "ts": ts,
        }
    m_join_login = re.search(r"([A-Za-z0-9_]{2,16})\s+logged in", body, re.I)
    if m_join_login:
        return {
            "readable": f"Người chơi {m_join_login.group(1)} đã đăng nhập thành công.",
            "severity": "ok",
            "category": "Đăng nhập",
            "actor": m_join_login.group(1),
            "ts": ts,
        }
    m_reg = re.search(r"([A-Za-z0-9_]{2,16})\s+registered", body, re.I)
    if m_reg and m_reg.group(1).lower() not in ("has", "is", "was", "user", "player", "new"):
        return {
            "readable": f"Người chơi {m_reg.group(1)} vừa tạo tài khoản mới thành công.",
            "severity": "info",
            "category": "Đăng nhập",
            "actor": m_reg.group(1),
            "ts": ts,
        }
    if "geoip" in low or "maxmind" in low or "geolite" in low:
        return {
            "readable": "AuthMe chưa bật cơ sở dữ liệu GeoIP (vùng IP) — cảnh báo VPN theo quốc gia đang tắt (không ảnh hưởng đăng nhập).",
            "severity": "warn",
            "category": "Hệ thống bảo mật",
            "actor": "AuthMe",
            "ts": ts,
        }
    if "antibot" in low or "bot attack" in low or "too many" in low and "join" in low:
        return {
            "readable": f"Hệ thống chống Bot phát hiện nhiều kết nối lạ: {body[:160]}",
            "severity": "danger",
            "category": "Chặn IP / AntiBot",
            "actor": "AntiBot",
            "ts": ts,
        }
    if "banned" in low or "kicked" in low or "ban" in low:
        return {
            "readable": f"Xử lý chặn người chơi: {body[:180]}",
            "severity": "danger",
            "category": "Chặn IP / AntiBot",
            "actor": "Bảo mật",
            "ts": ts,
        }

    # Known safe summarised technical lines from AuthMe/GrimAC if any slipped through
    if source == "authme" and not any(k in low for k in ("fail", "wrong", "ban", "kick", "ip", "login", "regist", "captcha", "bot")):
        return None
    if source == "grim" and not any(k in low for k in ("flag", "failed", "vl", "alert", "hack", "check", "version")):
        return None

    return None


def build_security_feeds(server_dir: Path) -> Dict[str, Any]:
    """Scan latest.log & authme.log and return clean Vietnamese security chat feeds."""
    grim_feed: List[Dict[str, Any]] = []
    auth_feed: List[Dict[str, Any]] = []
    hidden_noise = 0

    latest = server_dir / "logs" / "latest.log"
    if latest.exists():
        for ln in latest.read_text(encoding="utf-8", errors="replace").splitlines()[-1200:]:
            low = ln.lower()
            if not any(k in low for k in ("grim", "antibot", "antilog", "failed", "flagged", "phongguard", "authme")):
                continue
            tr = translate_security_line(ln, source="grim")
            if tr is None:
                if any(k in low for k in ("grim", "authme", "geoip", "maxmind", "geolite", "packetevents")):
                    hidden_noise += 1
                continue
            grim_feed.append(tr)

    auth_log = server_dir / "plugins" / "AuthMe" / "authme.log"
    if auth_log.exists():
        for ln in auth_log.read_text(encoding="utf-8", errors="replace").splitlines()[-400:]:
            tr = translate_security_line(ln, source="authme")
            if tr is None:
                hidden_noise += 1
                continue
            auth_feed.append(tr)

    # Deduplicate consecutive identical readables
    def dedup(rows: List[Dict[str, Any]]) -> List[Dict[str, Any]]:
        out, seen = [], set()
        for r in reversed(rows):
            key = (r["readable"], r["category"])
            if key in seen:
                continue
            seen.add(key)
            out.append(r)
        return list(reversed(out))[-30:]

    grim_clean = dedup(grim_feed)
    auth_clean = dedup(auth_feed)

    # Ensure friendly status rows even when no violations exist
    if not grim_clean:
        grim_clean = [{
            "readable": "GrimAC đang bảo vệ server — chưa có người chơi nào bị cảnh báo gian lận trong phiên này.",
            "severity": "ok",
            "category": "Chống gian lận",
            "actor": "GrimAC",
            "ts": datetime.now().strftime("%H:%M:%S"),
        }]
    if not auth_clean:
        auth_clean = [{
            "readable": "AuthMe đang giám sát đăng nhập — chưa có lỗi sai mật khẩu hay khóa IP nào.",
            "severity": "ok",
            "category": "Đăng nhập",
            "actor": "AuthMe",
            "ts": datetime.now().strftime("%H:%M:%S"),
        }]

    return {
        "grim_feed": grim_clean,
        "auth_feed": auth_clean,
        "hidden_noise_count": hidden_noise,
    }
