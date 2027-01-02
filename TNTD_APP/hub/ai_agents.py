# -*- coding: utf-8 -*-
"""
TNTD Multi-Agent AI System — 5 specialized agents, strict training rules,
continuous log watcher for anomaly detection, and real per-section /10 evaluator.
Every agent works offline with real workspace/server heuristics AND leverages configured LLM key if present.
"""
from __future__ import annotations

import json
import os
import re
import time
from collections import deque
from datetime import datetime
from pathlib import Path
from typing import Any, Dict, List

import httpx

AGENTS_FILE = Path(__file__).resolve().parent.parent / ".vault" / "ai_agents.json"

DEFAULT_AGENTS: List[Dict[str, Any]] = [
    {
        "id": "guard",
        "name": "AI Bảo vệ",
        "emoji": "🛡️",
        "color": "#F87171",
        "role": "Chuyên giám sát GrimAC, AntiBot, AntiLog, IP trùng & tài khoản bất thường",
        "enabled": True,
        "auto_watch": True,
        "strictness": "Nghiêm khắc",
        "sections": ["security", "players"],
        "training_rules": (
            "1. Ưu tiên phát hiện tức thì: nhiều tài khoản cùng 1 IP, đăng nhập bất thường, spam join (AntiBot), "
            "cảnh báo hack Fly/Speed/KillAura từ GrimAC.\n"
            "2. Mọi tài khoản có dấu hiệu chuyển đồ trái phép (AntiLog) phải báo đỏ kèm bằng chứng thời gian.\n"
            "3. Không bao giờ bỏ qua lỗi Security/Exception liên quan AuthMe.\n"
            "4. Đề xuất hành động cụ thể: khóa IP, kick, ban tạm, hoặc bật AntiBot."
        ),
    },
    {
        "id": "ops",
        "name": "AI Vận hành",
        "emoji": "⚙️",
        "color": "#8ECAE6",
        "role": "Chuyên giám sát TPS, MSPT, RAM, CPU, ổ đĩa, crash log & tối ưu hiệu năng",
        "enabled": True,
        "auto_watch": True,
        "strictness": "Nghiêm khắc",
        "sections": ["dashboard", "plugins", "taskmgr", "backup", "storage", "ide"],
        "training_rules": (
            "1. Cảnh báo ngay khi TPS < 18, MSPT > 35ms, RAM > 85% hoặc ổ cứng trống < 12%.\n"
            "2. Phát hiện StackOverflow, OutOfMemoryError, Plugin load fail, Chunk corruption trong log.\n"
            "3. Đề xuất dọn Gradle daemon, ClearLag, tối ưu view-distance, hoặc backup trước khi sửa."
        ),
    },
    {
        "id": "studio",
        "name": "AI Biên tập",
        "emoji": "🎨",
        "color": "#E9C46A",
        "role": "Chuyên đánh giá GUI, Lore, Boss, NPC, Model 3D & tính nhất quán nội dung Tây Du",
        "enabled": True,
        "auto_watch": True,
        "strictness": "Cân bằng",
        "sections": ["guistudio", "boss", "npc", "models"],
        "training_rules": (
            "1. Đánh giá từng vật phẩm/GUI/Boss/NPC/Model theo thang 10: màu sắc, độ rõ nghĩa tiếng Việt, tính cân bằng.\n"
            "2. Không cho phép chữ lỗi font, thiếu chân trang chuẩn, dòng lore quá dài (>30 ký tự) hoặc gộp chỉ số.\n"
            "3. Model 3D cần có bone rõ ràng, đủ animation idle/walk/attack, bảng màu Tây Du đồng bộ.\n"
            "4. Phát hiện nội dung rỗng hoặc thiếu liên kết giữa Boss ↔ Model ↔ Sự kiện."
        ),
    },
    {
        "id": "community",
        "name": "AI Cộng đồng",
        "emoji": "💬",
        "color": "#34D399",
        "role": "Chuyên đánh giá trải nghiệm người chơi, sự kiện, Discord & thông báo in-game",
        "enabled": True,
        "auto_watch": True,
        "strictness": "Cân bằng",
        "sections": ["events", "donate", "discord", "network"],
        "training_rules": (
            "1. Mọi thông báo in-game/Discord phải ngắn gọn, lịch sự, tiếng Việt có dấu, không dùng Markdown rác.\n"
            "2. Nhắc nhở tổ chức sự kiện Boss/X2 EXP đều đặn để giữ người chơi online.\n"
            "3. Kiểm tra Bot Discord, mạng Radmin VPN và thông báo tốc độ kết nối rõ ràng."
        ),
    },
    {
        "id": "economy",
        "name": "AI Kinh tế",
        "emoji": "💰",
        "color": "#F4A261",
        "role": "Chuyên cân bằng Linh Thạch, rèn cường hóa, đấu giá, don don & phần thưởng Boss",
        "enabled": True,
        "auto_watch": False,
        "strictness": "Nghiêm khắc",
        "sections": ["donate", "boss", "events"],
        "training_rules": (
            "1. Phát hiện lạm phát khi tổng Linh Thạch hoặc phần thưởng Boss tăng vọt bất thường.\n"
            "2. Giá vật phẩm shop phải tương xứng thời gian chơi và giới hạn tuần.\n"
            "3. Đề xuất cân bằng gói Donate nhưng không phá vỡ cân bằng PvP/PvE."
        ),
    },
]

# Global anomaly alert queue
ANOMALY_ALERTS: deque[Dict[str, Any]] = deque(maxlen=120)
_WATCH_STATE: Dict[str, Any] = {"recent_joins": deque(maxlen=40), "last_alert_ts": {}, "log_errors_seen": 0}


def load_agents() -> List[Dict[str, Any]]:
    if AGENTS_FILE.exists():
        try:
            saved = json.loads(AGENTS_FILE.read_text(encoding="utf-8"))
            by_id = {a["id"]: a for a in saved if isinstance(a, dict)}
            merged = []
            for d in DEFAULT_AGENTS:
                m = dict(d)
                if d["id"] in by_id:
                    m.update({k: v for k, v in by_id[d["id"]].items() if k in d})
                merged.append(m)
            return merged
        except Exception:
            pass
    return [dict(d) for d in DEFAULT_AGENTS]


def save_agents(agents: List[Dict[str, Any]]) -> None:
    AGENTS_FILE.parent.mkdir(parents=True, exist_ok=True)
    AGENTS_FILE.write_text(json.dumps(agents, ensure_ascii=False, indent=2), encoding="utf-8")


def get_agent(agent_id: str) -> Dict[str, Any]:
    for a in load_agents():
        if a["id"] == agent_id:
            return a
    return load_agents()[0]


def push_alert(agent_id: str, severity: str, title: str, detail: str, section: str = "") -> Dict[str, Any]:
    ag = get_agent(agent_id)
    now = time.time()
    # Rate-limit duplicate titles within 30s
    key = f"{agent_id}:{title}"
    if now - _WATCH_STATE["last_alert_ts"].get(key, 0) < 30:
        return {}
    _WATCH_STATE["last_alert_ts"][key] = now
    alert = {
        "id": f"{int(now*1000)}",
        "ts": datetime.now().strftime("%H:%M:%S"),
        "agent_id": agent_id,
        "agent_name": ag["name"],
        "emoji": ag["emoji"],
        "severity": severity,  # info | warn | danger
        "title": title,
        "detail": detail,
        "section": section,
    }
    ANOMALY_ALERTS.appendleft(alert)
    return alert


def _strip_log_prefix(raw: str) -> str:
    """Strip Paper/Vanilla console prefixes exactly (timestamp + thread/level + colon)."""
    s = (raw or "").strip()
    # [13:31:12] [Server thread/INFO]: message  OR  [13:31:12 INFO]: message
    m = re.match(r"^\[\d{2}:\d{2}:\d{2}(?:\s+[A-Za-z]+)?\]\s*(?:\[[^\]]+\]:?\s*)?", s)
    if m and m.group(0).strip():
        s = s[m.end():]
    # Any remaining leading [Thread/LEVEL]: or [LEVEL]: (mixed case safe)
    s = re.sub(r"^\[[A-Za-z0-9 _-]+/[A-Za-z]+\]:\s*", "", s)
    s = re.sub(r"^\[[A-Za-z0-9 _-]+\]:\s*", "", s)
    return s.strip()


def humanize_log(raw: str) -> Dict[str, Any]:
    """Convert raw Minecraft/Fabric/Paper log line into clear Vietnamese chat message + level."""
    s = raw.strip()
    low = s.lower()
    clean = _strip_log_prefix(s)

    # Banner marker
    m_ban = re.match(r"^@@BANNER:(START|STOP)\|(.*)@@$", s)
    if m_ban:
        return {"kind": "banner", "banner": m_ban.group(1), "vi": m_ban.group(2), "level": "SYSTEM", "category": "Hệ thống"}

    # Command echo
    if s.startswith("> "):
        return {"kind": "chat", "vi": f"Bạn đã gửi lệnh: {s[2:]}", "level": "CMD", "category": "Lệnh"}

    # World save / shutdown I/O lines: clean Vietnamese only, hide technical noise.
    if clean.startswith("ChunkHolderManager") or clean.startswith("[ChunkHolderManager]"):
        return {"kind": "hidden", "vi": "", "level": "INFO", "category": ""}
    if clean.startswith("ThreadedAnvilChunkStorage"):
        if "All dimensions are saved" in clean:
            return {"kind": "system", "vi": "💾 Đã lưu toàn bộ thế giới.", "level": "INFO", "category": "Hệ thống"}
        m_world = re.search(r"\(([^)]+)\)", clean)
        if m_world and "All chunks are saved" in clean:
            w = m_world.group(1).strip()
            w = {"DIM-1": "Địa Ngục (Nether)", "DIM1": "Mạt Thế (The End)"}.get(w, w)
            return {"kind": "system", "vi": f"💾 Đã lưu xong thế giới: {w}", "level": "INFO", "category": "Hệ thống"}
        return {"kind": "hidden", "vi": "", "level": "INFO", "category": ""}
    if clean.startswith("[MoonriseCommon]") or "Waiting for all RegionFile" in clean or "All RegionFile I/O" in clean:
        return {"kind": "hidden", "vi": "", "level": "INFO", "category": ""}

    # Banner / command shortcut
    if s.startswith("@@BANNER:"):
        return {"kind": "banner", "banner": "STOP" if "STOP" in s else "START", "vi": s.split("|", 1)[-1].rstrip("@"), "level": "SYSTEM", "category": "Hệ thống"}
    if s.startswith("> "):
        return {"kind": "chat", "vi": f"Bạn đã gửi lệnh: {s[2:]}", "level": "CMD", "category": "Lệnh"}

    # Player join / leave
    m = re.search(r"([A-Za-z0-9_]{2,16})\s+joined the game", clean, re.I)
    if m:
        # AntiBot detection: > 5 joins in 12 seconds
        now = time.time()
        _WATCH_STATE["recent_joins"].append(now)
        recent = [t for t in _WATCH_STATE["recent_joins"] if now - t < 12]
        if len(recent) >= 5:
            push_alert("guard", "danger", "Cảnh báo AntiBot: Nhiều người vào cùng lúc", f"{len(recent)} tài khoản join trong 12 giây (mới nhất: {m.group(1)}).", "security")
        return {"kind": "player", "vi": f"👋 Người chơi {m.group(1)} vừa vào server", "level": "INFO", "category": "Người chơi"}

    m = re.search(r"([A-Za-z0-9_]{2,16})\s+left the game", clean, re.I)
    if m:
        return {"kind": "player", "vi": f"🚪 Người chơi {m.group(1)} đã rời khỏi server", "level": "INFO", "category": "Người chơi"}

    m = re.search(r"([A-Za-z0-9_]{2,16})\s+lost connection", clean, re.I)
    if m:
        return {"kind": "player", "vi": f"📴 {m.group(1)} bị mất kết nối mạng", "level": "WARN", "category": "Người chơi"}

    m = re.search(r"Done \(([^)]+)\)! For help", clean)
    if m:
        return {"kind": "system", "vi": f"✅ Server khởi động hoàn tất trong {m.group(1)} — sẵn sàng chơi!", "level": "INFO", "category": "Hệ thống"}

    if "Starting minecraft server version" in clean:
        ver = clean.split("version", 1)[-1].strip()
        return {"kind": "system", "vi": f"🚀 Bắt đầu khởi động Paper Minecraft {ver}", "level": "INFO", "category": "Hệ thống"}

    if "Stopping the server" in clean or "Stopping server" in clean:
        return {"kind": "system", "vi": "⏹ Server đang lưu thế giới và dừng an toàn", "level": "WARN", "category": "Hệ thống"}

    if "Loading " in clean and " plugin" in clean.lower():
        return {"kind": "plugin", "vi": f"🔌 Đang nạp plugin: {clean}", "level": "INFO", "category": "Plugin"}

    m = re.search(r"Enabling\s+([^\s]+)", clean, re.I)
    if m:
        return {"kind": "plugin", "vi": f"🧩 Kích hoạt plugin {m.group(1)}", "level": "INFO", "category": "Plugin"}

    if "TPS from last 1m, 5m, 15m" in clean:
        return {"kind": "system", "vi": f"⚡ Hiệu năng server: {clean}", "level": "INFO", "category": "Hiệu năng"}
    m_tps = re.search(r"TPS\s+thấp\s*\(([0-9.]+)\)", low)
    if m_tps:
        val = re.search(r"\(([0-9.]+)\)", clean)
        v = val.group(1) if val else "<18"
        return {"kind": "system", "vi": f"⚡ Cảnh báo hiệu năng: TPS đang thấp ({v}/20) — server hơi lag, nên bật ClearLag hoặc dọn RAM.", "level": "WARN", "category": "Hiệu năng"}

    # Hide pure technical boilerplate / stacktrace noise
    if s.startswith("\tat ") or "migration(s)" in low or "[grim-datastore]" in low or "loading packetevents" in low or "loaded packetevents" in low or "registering packets" in low or "registering tick schedulers" in low:
        return {"kind": "hidden", "vi": "", "level": "INFO", "category": ""}
    # Detect Paper level from raw prefix so WARN/ERROR are not hidden as boilerplate.
    raw_level_m = re.search(r"/(WARN|ERROR|FATAL)\]", s)
    log_level = raw_level_m.group(1).upper() if raw_level_m else ""
    if log_level in ("WARN", "ERROR", "FATAL"):
        if log_level in ("ERROR", "FATAL"):
            _WATCH_STATE["log_errors_seen"] += 1
            if any(k in low for k in ("outofmemoryerror", "severe", "exception", "error", "failed", "caused by")):
                push_alert("ops", "danger", "Lỗi nghiêm trọng từ Server", clean[:180], "dashboard")
            return {"kind": "error", "vi": f"❌ Lỗi hệ thống: {clean[:260]}", "level": "ERROR", "category": "Lỗi"}
        return {"kind": "warn", "vi": f"⚠️ Cảnh báo: {clean[:220]}", "level": "WARN", "category": "Cảnh báo"}
    if any(k in low for k in ("loading server plugin grimac", "enabling grimac", "luckperms detected", "placeholderapi", "no maxmind credentials", "geoliteapi database", "geolite2-country.mmdb", "filenotfoundexception: plugins\\authme", "bufferholder", "databasereader", "loading properties", "server ping", "environment:", "starting gc", "default game type")):
        return {"kind": "hidden", "vi": "", "level": "INFO", "category": ""}
    if "new grimac version found" in low or ("grimac" in low and "available to be downloaded" in low):
        return {"kind": "security", "vi": "🛡️ Có bản cập nhật mới cho hệ thống chống hack GrimAC.", "level": "INFO", "category": "Bảo mật"}
    if "phongguard" in low and "grimac" in low:
        return {"kind": "security", "vi": "🛡️ PhongGuard đã kết nối thành công với GrimAC để tự động ghi nhận cảnh báo.", "level": "INFO", "category": "Bảo mật"}
    if "viabackwards" in low and "grimac" in low:
        return {"kind": "security", "vi": "⚠️ GrimAC lưu ý: ViaBackwards có thể gây lỗi nhỏ cho người chơi phiên bản cũ khi dùng thuyền/ngựa.", "level": "WARN", "category": "Bảo mật"}
    if "geoip" in low or "maxmind" in low:
        return {"kind": "security", "vi": "⚠️ AuthMe chưa bật dữ liệu GeoIP vùng (cảnh báo VPN theo quốc gia tắt, đăng nhập vẫn bình thường).", "level": "WARN", "category": "Bảo mật"}
    # GrimAC / AntiCheat flag
    m_flag = re.search(r"([A-Za-z0-9_]{2,16})\s+(?:failed|flagged)\s+([A-Za-z0-9_]+)\s*\((.*?)\)", clean, re.I)
    if m_flag:
        push_alert("guard", "danger", f"Phát hiện gian lận: {m_flag.group(1)} ({m_flag.group(2)})", m_flag.group(0), "security")
        return {"kind": "security", "vi": f"🛡️ {m_flag.group(1)} bị cảnh báo gian lận [{m_flag.group(2)}] — {m_flag.group(3)}", "level": "WARN", "category": "Bảo mật"}
    if "grim" in low or "flagged" in low:
        push_alert("guard", "danger", "Phát hiện dấu hiệu bất thường (GrimAC)", clean[:180], "security")
        return {"kind": "security", "vi": f"🛡️ Cảnh báo chống gian lận: {clean}", "level": "WARN", "category": "Bảo mật"}

    # Errors / crashes
    if any(k in low for k in ("outofmemoryerror", "stackoverflow", "severe", "exception", "caused by:", "error")):
        _WATCH_STATE["log_errors_seen"] += 1
        if "outofmemoryerror" in low or "severe" in low:
            push_alert("ops", "danger", "Lỗi nghiêm trọng từ Server", clean[:180], "dashboard")
        return {"kind": "error", "vi": f"❌ Lỗi hệ thống: {clean[:220]}", "level": "ERROR", "category": "Lỗi"}

    if "warn" in low:
        vi_clean = clean.replace("§c", "").replace("§e", "").replace("§6", "").strip(" :")
        return {"kind": "warn", "vi": f"⚠️ Cảnh báo hệ thống: {vi_clean[:200]}", "level": "WARN", "category": "Cảnh báo"}

    if any(k in low for k in ("authme", "login", "logged in", "register")):
        return {"kind": "security", "vi": f"🔐 Xác thực người chơi: {clean[:200]}", "level": "INFO", "category": "Bảo mật"}

    return {"kind": "info", "vi": clean[:240] or s[:240], "level": "INFO", "category": "Server"}


def watch_log_line(raw: str) -> Dict[str, Any]:
    """Continuous AI sentinel observing every new console line."""
    return humanize_log(raw)


def evaluate_section(section: str, ctx: Dict[str, Any]) -> Dict[str, Any]:
    """Real heuristic + domain AI evaluation returning score /10, findings, and strict recommendations."""
    sec = (section or "dashboard").lower()
    findings: List[str] = []
    good: List[str] = []
    actions: List[str] = []
    score = 8.0

    if sec == "security":
        grim = ctx.get("grimac_installed", False)
        multi = ctx.get("multi_ip_count", 0)
        bans = ctx.get("banned_count", 0)
        auth_n = ctx.get("auth_registered", 0)
        if grim:
            good.append("GrimAC AntiCheat đã cài và đang giám sát.")
        else:
            score -= 2.5; findings.append("Chưa cài plugin GrimAC.")
        if multi > 0:
            score -= 1.2
            findings.append(f"Phát hiện {multi} IP đang dùng chung từ 2 tài khoản trở lên (nghi Alt/AntiLog).")
            actions.append("Mở bảng IP ở dưới, kiểm tra các tài khoản chung IP và khóa IP nếu có dấu hiệu chuyển đồ trái phép.")
        else:
            good.append("Không phát hiện IP dùng chung nhiều tài khoản.")
        if bans == 0:
            score -= 0.4; findings.append("Danh sách Ban hiện trống — nên cấu hình mẫu AntiBot/RateLimit.")
        actions.append("Bật cảnh báo tự động AntiBot (>5 join/12s) và đôn đốc người chơi đăng ký 2FA/AuthMe.")
        score = max(2.0, min(10.0, round(score, 1)))

    elif sec == "boss":
        bosses = ctx.get("bosses", [])
        unlinked = ctx.get("unlinked_bosses", [])
        if len(bosses) >= 5:
            good.append(f"Đã cấu hình đủ {len(bosses)} Boss Thế Giới 5 cõi.")
        else:
            score -= 2; findings.append(f"Mới có {len(bosses)} Boss — nên bổ sung đủ 5 cõi.")
        if unlinked:
            score -= 1.0
            findings.append(f"{len(unlinked)} Boss chưa gắn Model 3D (.bbmodel).")
            actions.append("Bấm nút 'Gắn Model 3D' cho từng Boss để hiển thị hình ảnh riêng trong game.")
        else:
            good.append("Tất cả Boss đã gắn Model 3D.")
        actions.append("Rà soát HP theo số người chơi và kiểm tra bảng rớt đồ trước mỗi sự kiện tối.")

    elif sec == "npc":
        npcs = ctx.get("npcs", [])
        if len(npcs) >= 8:
            good.append(f"Có {len(npcs)} NPC phục vụ các cõi và sảnh chính.")
        else:
            score -= 1.5; findings.append(f"Chỉ có {len(npcs)} NPC — nên bổ sung NPC hướng dẫn/thương nhân ở các cõi.")
        actions.append("Gắn Skin Base64 chuẩn Tây Du cho từng NPC và kiểm tra tọa độ đứng đúng mặt đất (auto-ground).")

    elif sec == "models":
        models = ctx.get("models", [])
        with_anim = ctx.get("with_anim", 0)
        if models:
            good.append(f"Thư viện có {len(models)} model 3D (.bbmodel).")
        else:
            score -= 3; findings.append("Chưa có model 3D nào.")
        if with_anim < len(models):
            score -= 0.8; findings.append("Một số model thiếu animation idle/walk/attack.")
            actions.append("Mở model thiếu animation, thêm animation cơ bản và lưu.")
        actions.append("Đặt tên bone chữ thường không dấu để BetterModel nhận diện đúng khi xoay/đánh.")

    elif sec == "guistudio":
        changes = ctx.get("feedback_count", 0)
        guis = ctx.get("guis_count", 0)
        if guis >= 6:
            good.append(f"Đã nạp {guis} bộ GUI với tên hiển thị tiếng Việt đầy đủ.")
        else:
            score -= 1.5; findings.append("Thiếu bộ GUI khởi tạo.")
        if changes > 0:
            score -= 0.6; findings.append(f"Còn {changes} mục đang đánh dấu CẦN SỬA chưa deploy.")
            actions.append("Bấm 'Build & Deploy' sau khi lưu gui_feedback.json để áp dụng vào server.")
        actions.append("Kiểm tra màu chữ vàng/ngọc và độ dài dòng lore ≤ 30 ký tự trên từng vật phẩm.")

    elif sec == "players":
        total = ctx.get("total_players", 0)
        pals = ctx.get("registered_count", 0)
        multi = ctx.get("multi_account_players", 0)
        if total > 0:
            good.append(f"Đã quản lý {total} hồ sơ người chơi (đọc trực tiếp NBT + RPG + AuthMe).")
        if pals < total:
            score -= 0.7; findings.append(f"{total - pals} tài khoản chưa liên kết AuthMe.")
        if multi > 0:
            findings.append(f"{multi} tài khoản đang dùng chung địa chỉ IP với tài khoản khác.")
        actions.append("Kiểm tra kỹ các tài khoản Offline có IP trùng nhau trước khi mở giao dịch hoặc vật phẩm giá trị.")

    elif sec == "events":
        evs = ctx.get("events_count", 0)
        enabled = ctx.get("events_enabled", 0)
        if evs == 0:
            score -= 2.5; findings.append("Chưa có sự kiện nào được lên lịch.")
        else:
            good.append(f"Có {evs} sự kiện ({enabled} đang bật).")
        if enabled < evs:
            findings.append("Một số sự kiện đang tắt.")
            actions.append("Bật lại các sự kiện cuối tuần và đồng bộ thông báo ra Discord.")
        actions.append("Liên kết sự kiện Boss với lịch PhongBoss 20:00 để tránh trùng giờ.")

    elif sec == "dashboard":
        procs = ctx.get("java_procs", 0)
        disk_warn = ctx.get("disk_warning_count", 0)
        if procs > 1:
            score -= 2.5; findings.append(f"Có {procs} tiến trình Java Paper đang chạy (nguy cơ zombie process).")
            actions.append("Vào Dashboard bấm Force Kill rồi khởi động lại sạch.")
        if disk_warn > 0:
            score -= 1.0; findings.append(f"{disk_warn} ổ đĩa dung lượng thấp (<18%).")
            actions.append("Mở Storage Guard để quét và dọn bản trùng an toàn vào Recycle Bin.")
        good.append("Hệ thống giám sát log tiếng Việt và cảnh báo AI đang chạy trực tiếp.")
        actions.append("Khởi động server khi mở phiên treo máy, bật Radmin VPN để bạn bè vào nhanh.")

    elif sec == "donate":
        total_vnd = ctx.get("total_vnd", 0)
        good.append(f"Tổng donate đã ghi nhận: {total_vnd:,} VNĐ.")
        actions.append("Ghi nhận đầy đủ từng giao dịch và tự động gửi quà trong game kèm thông báo Discord.")

    else:
        good.append("Hệ thống hoạt động ổn định.")
        actions.append("Tiếp tục theo dõi log và các cảnh báo AI ở góc màn hình.")

    score = max(1.0, min(10.0, round(score, 1)))
    agent_id = {
        "security": "guard", "players": "guard", "boss": "studio", "npc": "studio",
        "models": "studio", "guistudio": "studio", "events": "community",
        "donate": "economy", "dashboard": "ops",
    }.get(sec, "ops")
    ag = get_agent(agent_id)
    verdict = "Xuất sắc" if score >= 9 else ("Tốt" if score >= 7.5 else ("Cần cải thiện" if score >= 6 else "Yếu — cần sửa ngay"))
    return {
        "section": sec,
        "agent_id": agent_id,
        "agent_name": ag["name"],
        "emoji": ag["emoji"],
        "score": score,
        "verdict": verdict,
        "good": good,
        "findings": findings,
        "actions": actions,
        "evaluated_at": datetime.now().strftime("%H:%M:%S"),
    }


def chat_with_agent(agent_id: str, message: str, ctx: Dict[str, Any], ai_key: str | None = None,
                    provider: str = "gemini", model: str = "gemini-2.5-flash", base_url: str = "") -> str:
    """Talk to the chosen AI specialist. Uses real LLM if key provided, otherwise strict built-in Vietnamese engine."""
    ag = get_agent(agent_id)
    msg_low = (message or "").lower()

    if ai_key:
        try:
            sys_prompt = (
                f"Bạn là {ag['name']} của máy chủ Minecraft Thiếu Niên Tây Du. Vai trò: {ag['role']}. "
                f"Mức độ nghiêm khắc: {ag['strictness']}.\n"
                f"Nguyên tắc huấn luyện bắt buộc:\n{ag['training_rules']}\n"
                f"Luôn trả lời bằng tiếng Việt có dấu rõ ràng, ngắn gọn, thực dụng, không dùng ký tự Markdown (** * _ ~ # `)."
            )
            if provider == "gemini":
                url = f"https://generativelanguage.googleapis.com/v1beta/models/{model or 'gemini-2.5-flash'}:generateContent?key={ai_key}"
                r = httpx.post(url, json={"contents": [{"parts": [{"text": sys_prompt + "\n\nCâu hỏi: " + message}]}]}, timeout=12.0)
                if r.status_code == 200:
                    text = r.json()["candidates"][0]["content"]["parts"][0]["text"]
                    return re.sub(r"[*_~#`]", "", text).strip()
            elif provider in ("openai", "openrouter", "custom"):
                base = (base_url or ("https://api.openai.com/v1" if provider == "openai" else "https://openrouter.ai/api/v1")).rstrip("/")
                r = httpx.post(
                    f"{base}/chat/completions",
                    headers={"Authorization": f"Bearer {ai_key}"},
                    json={"model": model or "gpt-4o-mini", "messages": [{"role": "system", "content": sys_prompt}, {"role": "user", "content": message}]},
                    timeout=12.0,
                )
                if r.status_code == 200:
                    text = r.json()["choices"][0]["message"]["content"]
                    return re.sub(r"[*_~#`]", "", text).strip()
        except Exception:
            pass  # Fall through to local specialist engine

    # Built-in specialist answers using real live context
    if ag["id"] == "guard":
        multi = ctx.get("multi_ip_count", 0)
        grim = ctx.get("grimac_installed", False)
        return (
            f"Báo cáo từ AI Bảo vệ (mức Nghiêm khắc):\n"
            f"• GrimAC AntiCheat: {'Đang hoạt động' if grim else 'CHƯA CÀI — rủi ro hack cao'}.\n"
            f"• IP dùng chung nhiều tài khoản: {multi} trường hợp — {'CẦN KHÓA HOẶC THEO DÕI NGAY' if multi else 'An toàn'}.\n"
            f"• AntiBot đang giám sát join flood tự động. Khuyến nghị: kiểm tra trực tiếp bảng IP trong mục Bảo mật & IP."
        )
    if ag["id"] == "ops":
        return (
            f"Báo cáo từ AI Vận hành:\n"
            f"• CPU: {ctx.get('cpu_pct', '?')}% · RAM: {ctx.get('ram_used_pct', '?')}% · Ổ đĩa cảnh báo: {ctx.get('disk_warning_count', 0)}.\n"
            f"• Server: {ctx.get('server_label', 'Đang tắt')} · Java process: {ctx.get('java_procs', 0)}.\n"
            f"• Khuyến nghị nghiêm khắc: Dọn RAM trước khi build hoặc restart và không để ổ đĩa dưới 12%."
        )
    if ag["id"] == "studio":
        return (
            f"Báo cáo từ AI Biên tập:\n"
            f"• GUI: {ctx.get('guis_count', 0)} bộ · Mục đang chờ sửa: {ctx.get('feedback_count', 0)}.\n"
            f"• Boss/NPC: {ctx.get('bosses_count', 0)} Boss, {ctx.get('npcs_count', 0)} NPC, {ctx.get('models_count', 0)} model 3D.\n"
            f"• Đánh giá: Tên vật phẩm và lore cần đồng bộ một lần cho cả item, không gộp chỉ số, màu Tây Du rõ ràng."
        )
    if ag["id"] == "community":
        return (
            f"Báo cáo từ AI Cộng đồng:\n"
            f"• Sự kiện đang bật: {ctx.get('events_enabled', 0)}/{ctx.get('events_count', 0)}.\n"
            f"• Radmin VPN: {ctx.get('radmin_label', '?')} ({ctx.get('radmin_ip', '')}).\n"
            f"• Khuyến nghị: Thông báo lịch Boss 20:00 lên Discord trước 15 phút để tụ họp đông đủ."
        )
    return (
        f"Báo cáo từ AI Kinh tế:\n"
        f"• Tổng Donate: {ctx.get('total_vnd', 0):,} VNĐ.\n"
        f"• Cảnh báo: Cần cân bằng tỷ lệ thưởng Boss và giá rèn để tránh lạm phát Linh Thạch."
    )
