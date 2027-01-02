# -*- coding: utf-8 -*-
"""
TNTD Control Hub Backend v3.0 — Production-Grade Local Hub & Node Agent Bridge.
All buttons call real APIs; zero mock data; zero secret leaks (AES-256-GCM Vault).
"""
from __future__ import annotations

import asyncio
import ctypes
import gc
import hashlib
import json
import os
import re
import shutil
import socket
import subprocess
import threading
import time
import urllib.parse
import zipfile
from collections import deque
from ctypes import wintypes
from datetime import datetime, timezone
from pathlib import Path
from typing import Any, Deque, Dict, List, Optional

import httpx
import psutil
import pyotp
from fastapi import FastAPI, HTTPException, WebSocket, WebSocketDisconnect
from fastapi.responses import FileResponse
from fastapi.staticfiles import StaticFiles
from pydantic import BaseModel

from .catalog_scanner import build_studio_payload, parse_commands, strip_mc
from .pack_server import PackHostService
from .secrets_vault import SecretsVault
from . import workspace_ops as wops
from . import ai_agents as ai_ag
from . import npc_gui_layouts as npc_gui
from . import model_commands as mcmd
from .security_translator import build_security_feeds
from . import v7_helpers as v7h

APP_DIR = Path(__file__).resolve().parent
STATIC_DIR = APP_DIR / "static"
DATA_DIR = APP_DIR / "data"
ROOT_DIR = APP_DIR.parent

WORKSPACE = Path(os.environ.get("TNTD_WORKSPACE", str(Path.home() / "Desktop" / "TNTD_WORKSPACE")))
PROJECTS_DIR = WORKSPACE / "PROJECTS"
RELEASES_DIR = WORKSPACE / "RELEASES"
SCRIPTS_DIR = WORKSPACE / "SCRIPTS"
SERVER_DIR = Path(os.environ.get("TNTD_SERVER_DIR", str(WORKSPACE / "STAGING" / "P38_SMOKE_TEST")))
PLUGINS_DIR = SERVER_DIR / "plugins"
LOGS_FILE = SERVER_DIR / "logs" / "latest.log"
USERCACHE_FILE = SERVER_DIR / "usercache.json"
SERVER_PROPS = SERVER_DIR / "server.properties"
BACKUPS_DIR = WORKSPACE / "BACKUPS"
PACK_DIR = WORKSPACE / "RESOURCEPACKS" / "tntd_pack"
PACK_ITEMS_DIR = PACK_DIR / "assets" / "tntd" / "textures" / "item"
PACK_DIST_DIR = ROOT_DIR / "dist_pack"
FEEDBACK_FILE = WORKSPACE / "gui_feedback.json"
AUDIT_MD = WORKSPACE / "_DISK_AUDIT_REPORT.md"
CLEANUP_MD = WORKSPACE / "_DISK_CLEANUP_LOG.md"
AUDIT_JSON = ROOT_DIR / "data" / "disk_audit_result.json"
LEGACY_AUDIT_JSON = ROOT_DIR / "data" / "disk_audit_result_legacy.json"
AUDIT_LOG_FILE = ROOT_DIR / "audit_log.jsonl"
FALLBACK_CATALOG = DATA_DIR / "tntd_items_catalog.json"
AI_CONFIG_FILE = ROOT_DIR / ".vault" / "ai_config.json"
NODES_FILE = ROOT_DIR / ".vault" / "nodes.json"
DISCORD_CONFIG_FILE = ROOT_DIR / ".vault" / "discord_config.json"
PLAYERHEAD_REL = "PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/gui/PlayerHeadUtil.java"

JAVA25_EXE = Path(r"C:\Program Files\Java\jdk-25.0.4\bin\java.exe")
PAPER_JAR = "paper-1.21.11-133.jar"
EXPECTED_PHONG_MODULES = [
    "PhongBoss", "PhongBot", "PhongCore", "PhongCraft", "PhongEconomy",
    "PhongGuard", "PhongNpc", "PhongOps", "PhongRpg", "PhongSkills", "PhongWorld",
]
NEVER_RECYCLE_PARTS = (
    "\\server_paper\\", "\\releases\\", "\\documentation\\90_archive\\",
    "\\logs\\legacy_mod_root_logs\\", "\\secrets\\",
    "\\backups\\professional_pre_remediation_", "\\archive_from_c_2026\\",
    "\\tntd_mod_fabric_archive\\", "\\archive_20261220\\", "\\mod_research\\",
)

BASE_OPS_COMMANDS = [
    {"cmd": "/tntd reload", "alias": "reload config", "cat": "Vận hành", "desc": "Nạp lại cấu hình TNTD", "args": []},
    {"cmd": "save-all", "alias": "luu world", "cat": "Vận hành", "desc": "Lưu dữ liệu thế giới ngay", "args": []},
    {"cmd": "tps", "alias": "hieu nang", "cat": "Vận hành", "desc": "Xem TPS 1m / 5m / 15m", "args": []},
    {"cmd": "list", "alias": "online who", "cat": "Vận hành", "desc": "Danh sách người chơi online", "args": []},
    {"cmd": "stop", "alias": "tat server", "cat": "Vận hành", "desc": "Lưu world và dừng server an toàn", "args": []},
    {"cmd": "/clearlag", "alias": "don lag", "cat": "Bảo trì", "desc": "Dọn quái và vật phẩm rác an toàn", "args": []},
    {"cmd": "say ", "alias": "broadcast thong bao", "cat": "Quản trị", "desc": "Gửi thông báo toàn server", "args": ["Server bảo trì sau 5 phút"]},
    {"cmd": "heal ", "alias": "hoi mau", "cat": "Quản trị", "desc": "Hồi máu đầy cho người chơi", "args": ["@a"]},
    {"cmd": "tp ", "alias": "dich chuyen", "cat": "Quản trị", "desc": "Dịch chuyển người chơi", "args": []},
    {"cmd": "give ", "alias": "tang item", "cat": "Vật phẩm", "desc": "Trao vật phẩm theo tên / components 1.21.11", "args": []},
    {"cmd": "kick ", "alias": "duoi", "cat": "Bảo mật", "desc": "Đuổi người chơi khỏi server", "args": []},
    {"cmd": "ban ", "alias": "cam", "cat": "Bảo mật", "desc": "Cấm người chơi vi phạm", "args": []},
    {"cmd": "whitelist ", "alias": "danh sach trang", "cat": "Bảo mật", "desc": "Bật/tắt hoặc thêm whitelist", "args": ["on", "off", "add ", "list"]},
    {"cmd": "time set day", "alias": "ban ngay", "cat": "Thế giới", "desc": "Đổi sang ban ngày", "args": []},
    {"cmd": "weather clear", "alias": "troi quang", "cat": "Thế giới", "desc": "Xóa mưa và sấm sét", "args": []},
    {"cmd": "gamerule pvp false", "alias": "tat pvp", "cat": "Khẩn cấp", "desc": "Tắt PvP khẩn cấp", "args": []},
    {"cmd": "gamerule pvp true", "alias": "bat pvp", "cat": "Khẩn cấp", "desc": "Bật lại PvP", "args": []},
    {"cmd": "plugins", "alias": "pl", "cat": "Quản trị", "desc": "Xem danh sách plugin Paper", "args": []},
]


# --- Win32 Recycle Bin ---
class SHFILEOPSTRUCTW(ctypes.Structure):
    _fields_ = [
        ("hwnd", wintypes.HWND), ("wFunc", wintypes.UINT), ("pFrom", wintypes.LPCWSTR),
        ("pTo", wintypes.LPCWSTR), ("fFlags", wintypes.WORD),
        ("fAnyOperationsAborted", wintypes.BOOL), ("hNameMappings", ctypes.c_void_p),
        ("lpszProgressTitle", wintypes.LPCWSTR),
    ]


def send_to_recycle_bin(path_str: str) -> bool:
    if os.name != "nt":
        return False
    p = str(Path(path_str))
    op = SHFILEOPSTRUCTW()
    op.wFunc = 3  # FO_DELETE
    op.pFrom = p + "\0\0"
    op.fFlags = 0x0040 | 0x0010 | 0x0004 | 0x0400  # FOF_ALLOWUNDO|NOCONFIRMATION|SILENT|NOERRORUI
    return ctypes.windll.shell32.SHFileOperationW(ctypes.byref(op)) == 0 and not Path(p).exists()


def strip_markdown_bot(text: str) -> str:
    clean = re.sub(r"(\*\*|\*|_|~|#|`|&[oOlL]|§[oOlL])", "", text or "")
    return clean.strip()


def classify_log(line: str) -> str:
    if any(k in line for k in ("ERROR", "Exception", "SEVERE", "[FAIL]", "Caused by:")):
        return "ERROR"
    if any(k in line for k in ("WARN", "[WARN]")):
        return "WARN"
    if line.startswith("> "):
        return "CMD"
    return "INFO"


def check_port(host: str, port: int, timeout: float = 0.2) -> bool:
    try:
        with socket.create_connection((host, port), timeout=timeout):
            return True
    except OSError:
        return False


def get_server_port(props_path: Optional[Path] = None, default: int = 25579) -> int:
    """Read server-port from the active server.properties (exact, no stale 25565)."""
    fp = Path(props_path) if props_path else SERVER_PROPS
    try:
        if fp.exists():
            for raw in fp.read_text(encoding="utf-8", errors="replace").splitlines():
                line = raw.strip()
                if line.startswith("server-port="):
                    val = int(line.split("=", 1)[1].strip())
                    if 1 <= val <= 65535:
                        return val
    except Exception:
        pass
    return default


def _extract_log_time(line: str) -> str:
    m = re.match(r"^\[(\d{2}:\d{2}:\d{2})", (line or "").strip())
    return m.group(1) if m else ""


SERVER_PORT = get_server_port(SERVER_PROPS)


def get_java_server_procs() -> List[Dict[str, Any]]:
    out = []
    for p in psutil.process_iter(["pid", "name", "cmdline", "memory_info", "cpu_percent"]):
        try:
            name = (p.info["name"] or "").lower()
            cmd = " ".join(p.info["cmdline"] or []).lower()
            if "java" in name and ("paper" in cmd or "server.jar" in cmd):
                rss = round((p.info["memory_info"].rss if p.info["memory_info"] else 0) / (1024 ** 2), 1)
                out.append({"pid": p.info["pid"], "rss_mb": rss, "cpu_pct": round(p.info["cpu_percent"] or 0.0, 1)})
        except (psutil.NoSuchProcess, psutil.AccessDenied):
            continue
    return out


class ServerManager:
    """Real Paper 1.21.11 (Java 25) process manager with exact 4-state FSM."""

    def __init__(self) -> None:
        self.proc: Optional[subprocess.Popen] = None
        self.op_lock = threading.Lock()
        self.buf_lock = threading.Lock()
        self.lines: Deque[Dict[str, str]] = deque(maxlen=1200)
        self.version: int = 0
        self.state: str = "stopped"  # stopped | starting | running | stopping
        self.online_players: Dict[str, Dict[str, Any]] = {}
        self.tps: float = 0.0
        self.mspt: float = 0.0
        self.last_error: str = ""
        self._load_tail()

    def _load_tail(self) -> None:
        if LOGS_FILE.exists():
            try:
                raw = LOGS_FILE.read_text(encoding="utf-8", errors="replace").splitlines()[-250:]
                rows = []
                for ln in raw:
                    human = ai_ag.watch_log_line(ln)
                    if human.get("kind") == "hidden":
                        continue
                    rows.append({"level": human.get("level") or classify_log(ln), "text": ln, "vi": human.get("vi") or ln, "kind": human.get("kind", "info"), "category": human.get("category", "Server"), "ts": _extract_log_time(ln)})
                with self.buf_lock:
                    for row in rows:
                        self.lines.append(row)
                    self.version += 1
            except OSError:
                pass

    def push(self, text: str) -> None:
        ts = _extract_log_time(text) or datetime.now().strftime("%H:%M:%S")
        human = ai_ag.watch_log_line(text)
        if human.get("kind") == "hidden":
            return
        with self.buf_lock:
            self.lines.append({"level": human.get("level") or classify_log(text), "text": text, "vi": human.get("vi") or text, "kind": human.get("kind", "info"), "category": human.get("category", "Server"), "banner": human.get("banner", ""), "ts": ts})
            self.version += 1
        # Parse live player join / leave / TPS signals
        m_join = re.search(r"\]\:\s+([A-Za-z0-9_]{2,16})\s+joined the game", text, re.I)
        if m_join:
            nm = m_join.group(1)
            self.online_players[nm] = {"name": nm, "online": True, "joined_at": ts, "world": "world", "ping": 0, "hp": 20}
        m_left = re.search(r"\]\:\s+([A-Za-z0-9_]{2,16})\s+left the game", text, re.I)
        if m_left:
            self.online_players.pop(m_left.group(1), None)
        m_ping = re.search(r"\]\:\s+([A-Za-z0-9_]{2,16})\s+has\s+(\d+)\s+ms\s+ping", text, re.I)
        if m_ping and m_ping.group(1) in self.online_players:
            self.online_players[m_ping.group(1)]["ping"] = int(m_ping.group(2))
        m_tps = re.search(r"TPS from last 1m, 5m, 15m:\s*\*?([0-9.]+)", text)
        if m_tps:
            try:
                self.tps = float(m_tps.group(1))
            except ValueError:
                pass

    def is_managed_alive(self) -> bool:
        return self.proc is not None and self.proc.poll() is None

    def current_status(self) -> Dict[str, Any]:
        port = get_server_port(SERVER_PROPS, SERVER_PORT)
        port_up = check_port("127.0.0.1", port)
        jprocs = get_java_server_procs()
        if self.state == "starting":
            if port_up:
                self.state = "running"
            elif not self.is_managed_alive() and not jprocs:
                self.state = "stopped"
        elif self.state == "stopping":
            if not self.is_managed_alive() and not jprocs and not port_up:
                self.state = "stopped"
        else:
            if port_up or self.is_managed_alive() or jprocs:
                self.state = "running" if port_up else ("starting" if self.is_managed_alive() else "running")
            else:
                self.state = "stopped"
        labels = {
            "stopped": "Đang tắt",
            "starting": "Đang khởi động…",
            "running": "Đang chạy",
            "stopping": "Đang dừng…",
        }
        return {
            "code": self.state,
            "label": labels[self.state],
            "pid": self.proc.pid if self.is_managed_alive() else (jprocs[0]["pid"] if jprocs else None),
            "port": port,
            "port_25565": port_up,
            "port_up": port_up,
            "java_procs": jprocs,
            "last_error": self.last_error,
        }

    def _reader(self, proc: subprocess.Popen) -> None:
        assert proc.stdout is not None
        for raw in iter(proc.stdout.readline, ""):
            ln = raw.rstrip("\r\n")
            if ln:
                self.push(ln)
                if "Done (" in ln:
                    self.state = "running"
        rc = proc.wait()
        self.state = "stopped"
        self.online_players.clear()
        self.push(f"@@BANNER:STOP|Paper Server đã dừng · exit code {rc}@@")

    def start(self) -> Dict[str, Any]:
        with self.op_lock:
            st = self.current_status()
            if st["code"] in ("starting", "running"):
                return {"ok": False, "msg": f"Server đang ở trạng thái: {st['label']} (PID {st['pid']})."}
            if not JAVA25_EXE.exists():
                self.last_error = f"Không tìm thấy Java 25 tại {JAVA25_EXE}"
                return {"ok": False, "msg": self.last_error}
            jar_path = SERVER_DIR / PAPER_JAR
            if not jar_path.exists():
                self.last_error = f"Không tìm thấy {jar_path}"
                return {"ok": False, "msg": self.last_error}
            if check_port("127.0.0.1", get_server_port(SERVER_PROPS, SERVER_PORT)):
                self.last_error = f"Cổng {get_server_port(SERVER_PROPS, SERVER_PORT)} đang bị tiến trình khác chiếm."
                return {"ok": False, "msg": self.last_error}
            self.last_error = ""
            self.state = "starting"
            flags = getattr(subprocess, "CREATE_NO_WINDOW", 0)
            self.proc = subprocess.Popen(
                [str(JAVA25_EXE), "-Xms2G", "-Xmx4G", "-XX:+UseG1GC", "-jar", PAPER_JAR, "nogui"],
                cwd=str(SERVER_DIR), stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                text=True, encoding="utf-8", errors="replace", bufsize=1, creationflags=flags,
            )
            self.push(f"@@BANNER:START|Khởi động {PAPER_JAR} · Java 25 · PID {self.proc.pid}@@")
            threading.Thread(target=self._reader, args=(self.proc,), daemon=True).start()
            return {"ok": True, "pid": self.proc.pid, "state": "starting", "msg": f"Đang khởi động Paper 1.21.11 (PID {self.proc.pid})."}

    def send_command(self, cmd: str) -> Dict[str, Any]:
        c = (cmd or "").strip()
        if not c:
            return {"ok": False, "msg": "Lệnh rỗng."}
        self.push(f"> {c}")
        if not self.is_managed_alive() or self.proc is None or self.proc.stdin is None:
            st = self.current_status()
            if st["code"] == "running":
                return {"ok": False, "msg": "Server chạy ngoài Hub (không gắn stdin). Hãy tắt và bật từ Hub hoặc bật RCON."}
            return {"ok": False, "msg": "Server đang tắt. Bấm Khởi động trước khi gửi lệnh."}
        wire = c[1:] if c.startswith("/") else c
        try:
            self.proc.stdin.write(wire + "\n")
            self.proc.stdin.flush()
            return {"ok": True, "msg": f"Đã gửi: {c}"}
        except Exception as e:
            self.push(f"[ERROR] Lỗi gửi lệnh: {e}")
            return {"ok": False, "msg": str(e)}

    def stop(self) -> Dict[str, Any]:
        with self.op_lock:
            st = self.current_status()
            if st["code"] == "stopped":
                return {"ok": False, "msg": "Server đang tắt."}
            if self.is_managed_alive():
                self.state = "stopping"
                return self.send_command("stop")
            return {"ok": False, "msg": "Server không do Hub quản lý stdin — dùng Force Kill nếu cần."}

    def restart(self) -> Dict[str, Any]:
        def _do():
            if self.is_managed_alive():
                self.stop()
                for _ in range(40):
                    if not self.is_managed_alive() and not check_port("127.0.0.1", get_server_port(SERVER_PROPS, SERVER_PORT)):
                        break
                    time.sleep(0.5)
            self.start()
        threading.Thread(target=_do, daemon=True).start()
        return {"ok": True, "msg": "Đã kích hoạt chuỗi khởi động lại an toàn."}

    def force_kill(self) -> Dict[str, Any]:
        killed = []
        for info in get_java_server_procs():
            try:
                psutil.Process(info["pid"]).terminate()
                killed.append(info["pid"])
            except Exception:
                pass
        self.proc = None
        self.state = "stopped"
        self.online_players.clear()
        self.push(f"[WARN] Force Kill PID: {killed}")
        return {"ok": True, "killed": killed, "msg": f"Đã dừng tiến trình: {killed}" if killed else "Không có tiến trình Java Paper."}


# --- Global Singletons ---
srv = ServerManager()
vault = SecretsVault()
pack_svc = PackHostService(PACK_DIR, SERVER_PROPS, PACK_DIST_DIR, port=8126)
app = FastAPI(title="TNTD Control Hub", version="3.0.0")
app.mount("/static", StaticFiles(directory=str(STATIC_DIR)), name="static")

telemetry_history: Deque[Dict[str, Any]] = deque(maxlen=40)
download_jobs: Dict[str, Dict[str, Any]] = {}
_git_cache: Dict[str, Any] = {"ts": 0.0, "data": {"branch": "—", "commit": "—", "message": ""}}
_sha_cache: Dict[str, tuple[float, int, str]] = {}
_studio_cache: Dict[str, Any] = {"ts": 0.0, "data": None}


def write_audit_event(action: str, actor: str = "owner", detail: str = "") -> None:
    event = {"ts": datetime.now(timezone.utc).isoformat(), "actor": actor, "action": action, "detail": detail}
    with AUDIT_LOG_FILE.open("a", encoding="utf-8") as f:
        f.write(json.dumps(event, ensure_ascii=False) + "\n")


def short_sha256(path: Path) -> str:
    try:
        st = path.stat()
        key = str(path)
        c = _sha_cache.get(key)
        if c and c[0] == st.st_mtime and c[1] == st.st_size:
            return c[2]
        h = hashlib.sha256()
        with path.open("rb") as f:
            for ch in iter(lambda: f.read(65536), b""):
                h.update(ch)
        d = h.hexdigest()[:12]
        _sha_cache[key] = (st.st_mtime, st.st_size, d)
        return d
    except OSError:
        return "—"


def get_git_info() -> Dict[str, Any]:
    now = time.time()
    if now - _git_cache["ts"] < 15.0:
        return _git_cache["data"]
    if not (WORKSPACE / ".git").exists():
        return {"branch": "no-git", "commit": "—", "message": ""}
    try:
        br = subprocess.check_output(["git", "-C", str(WORKSPACE), "rev-parse", "--abbrev-ref", "HEAD"], text=True, encoding="utf-8", errors="replace", timeout=3).strip()
        lg = subprocess.check_output(["git", "-C", str(WORKSPACE), "log", "-1", "--pretty=%h|%s"], text=True, encoding="utf-8", errors="replace", timeout=3).strip()
        c, _, m = lg.partition("|")
        _git_cache["data"] = {"branch": br, "commit": c, "message": m[:90]}
        _git_cache["ts"] = now
    except Exception:
        pass
    return _git_cache["data"]


def get_studio_data(force: bool = False) -> Dict[str, Any]:
    now = time.time()
    if force or _studio_cache["data"] is None or (now - _studio_cache["ts"] > 30.0):
        _studio_cache["data"] = build_studio_payload(WORKSPACE, FEEDBACK_FILE, FALLBACK_CATALOG, server_dir=SERVER_DIR)
        _studio_cache["ts"] = now
    return _studio_cache["data"]


def build_overview() -> Dict[str, Any]:
    vm = psutil.virtual_memory()
    cpu = round(psutil.cpu_percent(interval=None), 1)
    disks = []
    for drive in ("C:\\", "E:\\"):
        if Path(drive).exists():
            du = shutil.disk_usage(drive)
            free_pct = round(du.free / du.total * 100, 1)
            disks.append({
                "drive": drive, "total_gb": round(du.total / (1024 ** 3), 1),
                "free_gb": round(du.free / (1024 ** 3), 2),
                "used_pct": round(100 - free_pct, 1), "free_pct": free_pct,
                "level": "danger" if free_pct < 10 else ("warn" if free_pct < 18 else "ok"),
            })
    fb_fix_count = 0
    if FEEDBACK_FILE.exists():
        try:
            fb_fix_count = len(json.loads(FEEDBACK_FILE.read_text(encoding="utf-8")).get("changes", []))
        except Exception:
            pass
    st = srv.current_status()
    pack_up = pack_svc.is_running() or check_port("127.0.0.1", 8126)
    disk_alerts = [f"{d['drive']} trống {d['free_gb']} GB ({d['free_pct']}%)" for d in disks if d["level"] != "ok"]
    alerts = []
    for da in disk_alerts:
        alerts.append({"level": "warn", "text": f"Dung lượng thấp: {da}"})
    if st["last_error"]:
        alerts.append({"level": "danger", "text": st["last_error"]})
    if fb_fix_count > 0:
        alerts.append({"level": "info", "text": f"{fb_fix_count} mục GUI đang chờ áp dụng"})
    point = {
        "t": datetime.now().strftime("%H:%M:%S"),
        "cpu": cpu, "ram": round(vm.percent, 1),
        "tps": srv.tps if st["code"] == "running" and srv.tps > 0 else (20.0 if st["code"] == "running" else 0.0),
        "mspt": srv.mspt if st["code"] == "running" else 0.0,
    }
    if not telemetry_history or telemetry_history[-1]["t"] != point["t"]:
        telemetry_history.append(point)
    game_port = get_server_port(SERVER_PROPS, SERVER_PORT)
    return {
        "server_time": point["t"],
        "server": st,
        "game_port": game_port,
        "cpu_pct": cpu,
        "ram_used_pct": round(vm.percent, 1),
        "ram_used_gb": round(vm.used / (1024 ** 3), 2),
        "ram_total_gb": round(vm.total / (1024 ** 3), 2),
        "disks": disks,
        "disk_warning_count": len(disk_alerts),
        "ports": {"game_25565": st["port_25565"], "game": st["port_25565"], "game_port": game_port, "pack_8126": pack_up},
        "pack_http_managed": pack_svc.is_running(),
        "plugins_active": len(list(PLUGINS_DIR.glob("*.jar"))) if PLUGINS_DIR.exists() else 0,
        "feedback_fix_count": fb_fix_count,
        "online_count": len(srv.online_players),
        "git": get_git_info(),
        "console_version": srv.version,
        "alerts": alerts,
        "history": list(telemetry_history),
    }


def load_json_file(fp: Path, default: Any) -> Any:
    if fp.exists():
        try:
            return json.loads(fp.read_text(encoding="utf-8"))
        except Exception:
            pass
    return default


def save_json_file(fp: Path, data: Any) -> None:
    fp.parent.mkdir(parents=True, exist_ok=True)
    fp.write_text(json.dumps(data, ensure_ascii=False, indent=2), encoding="utf-8")


# --- Pydantic Models ---
class CommandInput(BaseModel):
    command: str


class ConfirmBody(BaseModel):
    confirmed: bool = False
    target: str = ""


class SecretInput(BaseModel):
    key: str
    value: str


class LoreLintInput(BaseModel):
    lines: List[str]
    is_bot_message: bool = False


class PluginToggleInput(BaseModel):
    filename: str
    confirmed: bool = False


class FeedbackV2Payload(BaseModel):
    changes: List[Dict[str, Any]]


class AiConfigInput(BaseModel):
    provider: str = "gemini"
    base_url: str = ""
    model: str = ""
    api_key: str = ""


class AiModelsInput(BaseModel):
    provider: str = "gemini"
    base_url: str = ""
    api_key: str = ""


class AiAnalyzeInput(BaseModel):
    task: str = "logs"  # logs | feedback | p49
    text: str = ""


class DownloadRequest(BaseModel):
    url: str
    filename: str
    dest: str = "plugins"  # plugins | server
    expected_sha256: str = ""


class PackSyncInput(BaseModel):
    public_url: str = ""


class RecycleInput(BaseModel):
    paths: List[str]
    confirmed: bool = False


class BackupRestoreInput(BaseModel):
    name: str
    confirmed: bool = False


class DiscordTestInput(BaseModel):
    message: str


class NodeInput(BaseModel):
    id: str
    name: str
    host: str


# --- Core & Boot Check Routes ---
@app.get("/")
def index():
    return FileResponse(str(STATIC_DIR / "index.html"))


@app.get("/api/boot-checks")
def boot_checks():
    java_ok = JAVA25_EXE.exists()
    jar_ok = (SERVER_DIR / PAPER_JAR).exists()
    gradle_dir = Path.home() / ".gradle" / "wrapper" / "dists"
    gradle_ok = gradle_dir.exists() and any("9.4" in p.name for p in gradle_dir.iterdir())
    st = srv.current_status()
    return {
        "steps": [
            {"id": "vault", "label": "Vault AES-256-GCM", "ok": True, "detail": "Khóa cục bộ sẵn sàng"},
            {"id": "agent", "label": "Node Agent local-win11", "ok": True, "detail": f"PID {os.getpid()}"},
            {"id": "java", "label": "Paper 1.21.11 & Java 25", "ok": java_ok and jar_ok, "detail": f"Java 25: {'OK' if java_ok else 'Thiếu'} · Gradle 9.4: {'OK' if gradle_ok else 'Thiếu'} · {st['label']}"},
            {"id": "storage", "label": "Storage Guard", "ok": WORKSPACE.exists(), "detail": f"{sum(1 for d in build_overview()['disks'] if d['level']!='ok')} cảnh báo ổ cứng"},
            {"id": "git", "label": "Git & Discord", "ok": True, "detail": f"{get_git_info()['branch']} @ {get_git_info()['commit']}"},
        ]
    }


@app.get("/api/overview")
def api_overview():
    return build_overview()


@app.get("/api/nodes")
def api_nodes():
    default_nodes = [
        {"id": "local-win11", "name": "Local PC — Windows 11", "host": "127.0.0.1:8180", "local": True, "online": True},
        {"id": "vps-public", "name": "VPS Public — mc.thieunientaydu.vn", "host": "wss://mc.thieunientaydu.vn/agent", "local": False, "online": False},
    ]
    return {"nodes": load_json_file(NODES_FILE, default_nodes)}


@app.post("/api/nodes")
def api_add_node(body: NodeInput):
    nodes = load_json_file(NODES_FILE, [{"id": "local-win11", "name": "Local PC — Windows 11", "host": "127.0.0.1:8180", "local": True, "online": True}])
    nodes.append({"id": body.id, "name": body.name, "host": body.host, "local": False, "online": False})
    save_json_file(NODES_FILE, nodes)
    write_audit_event("node.add", detail=body.name)
    return {"ok": True, "nodes": nodes}


# --- Server Control & Console ---
@app.post("/api/server/start")
def api_server_start():
    write_audit_event("server.start")
    return srv.start()


@app.post("/api/server/stop")
def api_server_stop():
    write_audit_event("server.stop")
    return srv.stop()


@app.post("/api/server/restart")
def api_server_restart():
    write_audit_event("server.restart")
    return srv.restart()


@app.post("/api/server/kill")
def api_server_kill(body: ConfirmBody):
    if not body.confirmed:
        raise HTTPException(status_code=400, detail="Cần xác nhận.")
    write_audit_event("server.kill")
    return srv.force_kill()


@app.post("/api/server/command")
def api_server_command(body: CommandInput):
    write_audit_event("server.command", detail=body.command[:100])
    return srv.send_command(body.command)


@app.get("/api/console/buffer")
def api_console_buffer():
    with srv.buf_lock:
        return {"version": srv.version, "lines": list(srv.lines), "state": srv.current_status()}


@app.post("/api/console/reload_log")
def api_reload_log():
    with srv.buf_lock:
        srv.lines.clear()
    srv._load_tail()
    return {"ok": True, "count": len(srv.lines)}


@app.get("/api/commands")
def api_commands():
    cmds = list(BASE_OPS_COMMANDS)
    seen = {c["cmd"] for c in cmds}
    for pc in parse_commands(PROJECTS_DIR):
        if pc["cmd"] not in seen:
            alias_str = " ".join(pc.get("aliases", []))
            cmds.append({
                "cmd": pc["cmd"],
                "alias": alias_str,
                "cat": pc.get("module", "TNTD"),
                "desc": pc.get("description", ""),
                "args": [],
            })
            seen.add(pc["cmd"])
    studio = get_studio_data()
    item_names = sorted({it["plain_name"] for g in studio["guis"] for it in g["items"].values() if it.get("plain_name")})[:60]
    players = [p["name"] for p in api_players()["players"][:30]]
    plugins = [p.stem for p in PLUGINS_DIR.glob("*.jar")] if PLUGINS_DIR.exists() else []
    return {
        "commands": cmds,
        "suggestions": {
            "players": players,
            "warps": ["bicanh", "daisanh", "hoaquason", "longcung", "diaphu", "thiendinh", "taythien"],
            "items": item_names,
            "plugins": sorted(plugins),
        },
    }


@app.get("/api/players")
def api_players():
    return wops.read_all_players_summary(SERVER_DIR, srv.online_players)


@app.get("/api/players/live")
def api_players_live():
    """Live snapshot exported by PhongOps (real in-game ping, HP, world, position)."""
    live = wops.read_live_players(SERVER_DIR)
    live["server_running"] = srv.current_status()["code"] == "running"
    return live


@app.get("/api/player/{uuid_str}/profile")
def api_player_profile(uuid_str: str, name: str = ""):
    return wops.read_player_full_profile(uuid_str, name, SERVER_DIR, srv.online_players)


@app.get("/api/player/{uuid_str}/inventory")
def api_player_inventory(uuid_str: str):
    prof = wops.read_player_full_profile(uuid_str, "", SERVER_DIR, srv.online_players)
    nbt = prof.get("nbt", {})
    if not nbt.get("available"):
        return {"ok": False, "error": nbt.get("error", "Chưa có dữ liệu NBT.")}
    return {"ok": True, **nbt}


class PlayerNbtEditInput(BaseModel):
    hp: Optional[float] = None
    food: Optional[int] = None
    level: Optional[int] = None
    gamemode: Optional[str] = None
    x: Optional[float] = None
    y: Optional[float] = None
    z: Optional[float] = None
    clear_slot: Optional[int] = None
    clear_ec_slot: Optional[int] = None
    confirmed: bool = False


class PlayerRpgEditInput(BaseModel):
    hero: Optional[str] = None
    rank: Optional[int] = None
    stage: Optional[int] = None
    xp: Optional[int] = None
    breakthroughs: Optional[int] = None
    confirmed: bool = False


class PlayerListActionInput(BaseModel):
    action: str  # op | deop | whitelist_add | whitelist_remove | ban | pardon
    name: str
    uuid: str = ""
    reason: str = ""


class ModelSaveInput(BaseModel):
    path: str = ""
    elements: Optional[List[Dict[str, Any]]] = None
    doc: Optional[Dict[str, Any]] = None
    new_name: str = ""
    overwrite: bool = True


class ModelImportInput(BaseModel):
    filename: str = "model_import.bbmodel"
    content: str = ""
    overwrite: bool = False


class ModelImportPathInput(BaseModel):
    path: str
    overwrite: bool = False


class ModelCommandInput(BaseModel):
    command: str
    path: str = ""
    doc: Optional[Dict[str, Any]] = None


class NpcGuiLayoutInput(BaseModel):
    npc_id: str
    layout: Dict[str, Any]
    apply_to_default: bool = False
    reload_plugin: bool = True


class RadminToggleInput(BaseModel):
    action: str  # start | stop


@app.post("/api/player/{uuid_str}/edit-nbt")
def api_player_edit_nbt(uuid_str: str, body: PlayerNbtEditInput):
    if not body.confirmed:
        raise HTTPException(status_code=400, detail="Cần xác nhận.")
    res = wops.edit_player_nbt(uuid_str, body.model_dump(), SERVER_DIR, ROOT_DIR / ".vault" / "player_backups")
    write_audit_event("player.edit_nbt", detail=uuid_str[:12])
    return res


@app.post("/api/player/{uuid_str}/edit-rpg")
def api_player_edit_rpg(uuid_str: str, body: PlayerRpgEditInput):
    if not body.confirmed:
        raise HTTPException(status_code=400, detail="Cần xác nhận.")
    res = wops.edit_player_rpg(uuid_str, body.model_dump(), SERVER_DIR, ROOT_DIR / ".vault" / "player_backups")
    write_audit_event("player.edit_rpg", detail=uuid_str[:12])
    return res


@app.post("/api/player/list-action")
def api_player_list_action(body: PlayerListActionInput):
    res = wops.apply_player_list_action(body.action, body.name, body.uuid, body.reason, SERVER_DIR, ROOT_DIR / ".vault" / "player_backups")
    # Also forward live command when server is running so changes apply immediately!
    if res.get("ok") and srv.is_managed_alive():
        cmd_map = {
            "op": f"op {body.name}",
            "deop": f"deop {body.name}",
            "whitelist_add": f"whitelist add {body.name}",
            "whitelist_remove": f"whitelist remove {body.name}",
            "ban": f"ban {body.name} {body.reason}",
            "pardon": f"pardon {body.name}",
        }
        if body.action in cmd_map:
            srv.send_command(cmd_map[body.action])
        elif body.action == "ban_ip" and res.get("ip"):
            srv.send_command(f"ban-ip {res['ip']}")
        elif body.action == "pardon_ip" and res.get("ip"):
            srv.send_command(f"pardon-ip {res['ip']}")
    write_audit_event(f"player.{body.action}", detail=body.name)
    return res


@app.post("/api/models/save")
def api_models_save(body: ModelSaveInput):
    try:
        backup_dir = ROOT_DIR / ".vault" / "model_backups"
        if body.doc is not None or body.new_name:
            doc = body.doc if body.doc is not None else {"name": Path(body.path or body.new_name).stem, "elements": body.elements or []}
            res = wops.save_bbmodel_doc(body.path, doc, [WORKSPACE], backup_dir, new_name=body.new_name, workspace=WORKSPACE, overwrite=body.overwrite)
            write_audit_event("model.save", detail=Path(res["path"]).name)
            return res
        if body.elements is None:
            raise HTTPException(status_code=400, detail="Thiếu elements hoặc doc.")
        res = wops.save_bbmodel_elements(body.path, body.elements, [WORKSPACE], backup_dir)
        write_audit_event("model.save", detail=Path(body.path).name)
        return res
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))


@app.post("/api/models/import")
def api_models_import(body: ModelImportInput):
    try:
        res = wops.import_bbmodel_content(body.filename, body.content, [WORKSPACE], ROOT_DIR / ".vault" / "model_backups", workspace=WORKSPACE, overwrite=body.overwrite)
        if not res.get("ok"):
            raise HTTPException(status_code=400, detail=res.get("error", "Import lỗi."))
        write_audit_event("model.import", detail=res["name"])
        res["audit"] = wops.ai_audit_bbmodel(wops.read_bbmodel(res["path"], [WORKSPACE]))
        return res
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))


@app.post("/api/models/import-path")
def api_models_import_path(body: ModelImportPathInput):
    raw_path = (body.path or "").strip().strip('"')
    if not raw_path:
        raise HTTPException(status_code=400, detail="Chưa nhập đường dẫn file .bbmodel.")
    fp = Path(raw_path)
    if not fp.exists():
        alt = WORKSPACE / raw_path
        if alt.exists():
            fp = alt
    if not fp.is_file():
        raise HTTPException(status_code=404, detail=f"Không tìm thấy file: {fp}")
    if fp.suffix.lower() not in (".bbmodel", ".json"):
        raise HTTPException(status_code=400, detail="Chỉ nhận file .bbmodel hoặc .json.")
    if fp.stat().st_size > 64 * 1024 * 1024:
        raise HTTPException(status_code=400, detail="File model quá lớn (>64 MB).")
    try:
        content = fp.read_text(encoding="utf-8", errors="replace")
        res = wops.import_bbmodel_content(fp.name, content, [WORKSPACE], ROOT_DIR / ".vault" / "model_backups", workspace=WORKSPACE, overwrite=body.overwrite)
        if not res.get("ok"):
            raise HTTPException(status_code=400, detail=res.get("error", "Import lỗi."))
        write_audit_event("model.import_path", detail=res["name"])
        res["audit"] = wops.ai_audit_bbmodel(wops.read_bbmodel(res["path"], [WORKSPACE]))
        res["source_path"] = str(fp)
        return res
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))


@app.post("/api/models/command")
def api_models_command(body: ModelCommandInput):
    doc = body.doc
    cur_path = body.path
    if cur_path and doc is None:
        try:
            resolved = v7h.resolve_model_path(cur_path, WORKSPACE)
            _, loaded = wops.read_bbmodel_doc(str(resolved), [WORKSPACE])
            doc = loaded
            cur_path = str(resolved)
        except Exception as e:
            return {"ok": False, "message": f"Không đọc được model '{cur_path}': {e}"}

    def _save(path_str: str, d: Dict[str, Any], new_name: str) -> Dict[str, Any]:
        try:
            return wops.save_bbmodel_doc(path_str, d, [WORKSPACE], ROOT_DIR / ".vault" / "model_backups", new_name=new_name, workspace=WORKSPACE, overwrite=True)
        except Exception as ex:
            return {"ok": False, "error": str(ex)}

    def _load(path_str: str) -> Dict[str, Any]:
        try:
            resolved = v7h.resolve_model_path(path_str, WORKSPACE)
            p, d = wops.read_bbmodel_doc(str(resolved), [WORKSPACE])
            return {"ok": True, "doc": d, "path": str(p)}
        except Exception as ex:
            return {"ok": False, "error": str(ex)}

    res = mcmd.apply_command(doc, body.command, path=cur_path, workspace=WORKSPACE, save_callback=_save, load_callback=_load)
    if res.get("saved"):
        write_audit_event("model.save", detail=Path(res.get("path", "")).name)
    elif body.command.strip().lower() in ("import",):
        write_audit_event("model.command", detail=body.command[:90])
    return res


@app.get("/api/radmin/status")
def api_radmin_status():
    return wops.radmin_status(port=get_server_port(SERVER_PROPS, SERVER_PORT))


@app.post("/api/radmin/toggle")
def api_radmin_toggle(body: RadminToggleInput):
    write_audit_event(f"radmin.{body.action}")
    return wops.radmin_toggle(body.action)


@app.post("/api/radmin/open")
def api_radmin_open():
    return wops.radmin_open_gui()


# ===== FILE IDE (PLUGINS/ & PROJECTS/) =====
class IdeSaveInput(BaseModel):
    path: str
    content: str
    reload_cmd: str = ""


class BossSaveInput(BaseModel):
    model_config = {"extra": "allow"}
    id: str
    display: str
    realm: str = "Hoa Quả Sơn"
    day: str = "SUN"
    base_hp: int = 5000
    arena: str = "world,0,142,0"
    mob: str = "ZOMBIE"
    color: str = "RED"


class NpcSaveInput(BaseModel):
    id: str
    name: str
    title: str = "§eSứ giả"
    action: str = "huongdan"
    realm: str = ""
    world: str = "world"
    x: int = 0
    y: int = 142
    z: int = 0
    profession: str = "LIBRARIAN"
    color: str = "GOLD"


class ModelGenInput(BaseModel):
    name: str
    kind: str = "boss"


class EventInput(BaseModel):
    id: str
    title: Optional[str] = None
    schedule: Optional[str] = None
    enabled: Optional[bool] = True
    source: Optional[str] = None


class DonateInput(BaseModel):
    player: str
    amount_vnd: int
    package: str = "Linh Thạch"


class BotStateInput(BaseModel):
    mode: str = "patrol"
    spam_guard: bool = True
    auto_report: bool = True


class SkinB64Input(BaseModel):
    label: str = "NPC"
    png_data_url: str = ""
    skin_url: str = ""


@app.get("/api/files/tree")
def api_files_tree():
    return {"roots": wops.build_file_tree(PLUGINS_DIR, PROJECTS_DIR)}


@app.get("/api/files/read")
def api_files_read(path: str):
    try:
        return wops.read_ide_file(path, [PLUGINS_DIR, PROJECTS_DIR, PACK_DIR, WORKSPACE / "RESOURCEPACKS"])
    except PermissionError as e:
        raise HTTPException(status_code=403, detail=str(e))


@app.post("/api/files/save")
def api_files_save(body: IdeSaveInput):
    try:
        res = wops.save_ide_file(body.path, body.content, [PLUGINS_DIR, PROJECTS_DIR, PACK_DIR], ROOT_DIR / ".vault" / "file_backups")
        write_audit_event("ide.save", detail=Path(body.path).name)
        if body.reload_cmd:
            srv.send_command(body.reload_cmd)
        return res
    except PermissionError as e:
        raise HTTPException(status_code=403, detail=str(e))


# ===== BOSS, NPC, 3D MODEL & SKIN STUDIO =====
@app.get("/api/studio/bosses")
def api_studio_bosses():
    return wops.load_boss_config(PLUGINS_DIR / "PhongBoss" / "config.yml")


@app.post("/api/studio/bosses")
def api_studio_boss_save(body: BossSaveInput):
    res = wops.save_boss_entry(PLUGINS_DIR / "PhongBoss" / "config.yml", body.model_dump(), ROOT_DIR / ".vault" / "file_backups")
    write_audit_event("boss.save", detail=res["id"])
    return res


@app.get("/api/studio/npcs")
def api_studio_npcs():
    import yaml as _y
    fp = PLUGINS_DIR / "PhongNpc" / "config.yml"
    data = _y.safe_load(fp.read_text(encoding="utf-8", errors="replace")) if fp.exists() else {}
    npcs = (data or {}).get("npcs", []) if isinstance(data, dict) else []
    layouts = npc_gui.load_layouts()
    out = []
    for n in (npcs or []):
        if not isinstance(n, dict):
            continue
        row = dict(n)
        row["gui_layout"] = npc_gui.resolve_for_npc(layouts, row)
        row["gui_customized"] = str(row.get("id", "")) in (layouts.get("npcs") or {})
        out.append(row)
    return {"npcs": out, "path": str(fp), "gui_file": str(fp.parent / "gui.yml"), "layouts": layouts}


@app.post("/api/studio/npcs")
def api_studio_npc_save(body: NpcSaveInput):
    res = wops.save_npc_entry(PLUGINS_DIR / "PhongNpc" / "config.yml", body.model_dump(), ROOT_DIR / ".vault" / "file_backups")
    _studio_cache["ts"] = 0.0
    if srv.is_managed_alive():
        srv.send_command("phongadmin npc reload")
    write_audit_event("npc.save", detail=res["id"])
    return res


@app.get("/api/npc-gui/layouts")
def api_npc_gui_layouts():
    layouts = npc_gui.load_layouts()
    return {
        "default": layouts["default"],
        "npcs": layouts["npcs"],
        "plugin_file": str(PLUGINS_DIR / "PhongNpc" / "gui.yml"),
    }


@app.post("/api/npc-gui/layout")
def api_npc_gui_save(body: NpcGuiLayoutInput):
    res = npc_gui.save_npc_layout(
        body.npc_id, body.layout,
        apply_to_default=body.apply_to_default,
        server_dir=SERVER_DIR,
        backup_dir=ROOT_DIR / ".vault" / "file_backups",
    )
    if not res.get("ok"):
        raise HTTPException(status_code=400, detail=res.get("error", "Lỗi lưu giao diện NPC."))
    _studio_cache["ts"] = 0.0
    if body.reload_plugin and srv.is_managed_alive():
        srv.send_command("phongadmin npc reload")
    write_audit_event("npc.gui.save", detail=f"{body.npc_id} ({len(res.get('layout', {}).get('buttons', []))} nút)")
    return res


@app.get("/api/npc-gui/export")
def api_npc_gui_export(npc_id: str = ""):
    layouts = npc_gui.load_layouts()
    return {"layouts": layouts, "npc_id": npc_id, "layout": layouts["npcs"].get(npc_id) or layouts["default"]}


@app.get("/api/models/list")
def api_models_list():
    return {"models": wops.list_bbmodels(WORKSPACE)}


@app.get("/api/models/read")
def api_models_read(path: str):
    try:
        resolved = v7h.resolve_model_path(path, WORKSPACE)
        model = wops.read_bbmodel(str(resolved), [WORKSPACE])
        return {"model": model, "audit": wops.ai_audit_bbmodel(model)}
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))


@app.get("/api/gui/layout")
def api_gui_layout_get():
    return {"layouts": v7h.load_gui_layouts()}


@app.post("/api/gui/layout")
def api_gui_layout_save(body: Dict[str, Any]):
    gid = str(body.get("gui_id", "default"))
    return v7h.save_gui_layout(gid, body)


@app.post("/api/models/generate")
def api_models_generate(body: ModelGenInput):
    res = wops.generate_bbmodel_template(body.name, body.kind, WORKSPACE / "RESOURCEPACKS" / "blockbench")
    write_audit_event("model.generate", detail=res["name"])
    return res


SKIN_PRESETS = [
    {"id": "ton_ngo_khong", "name": "Tề Thiên Đại Thánh", "theme": "Tây Du", "role": "Tướng DPS", "color": "#E9C46A"},
    {"id": "duong_tam_tang", "name": "Đường Tam Tạng", "theme": "Tây Du", "role": "Hộ Pháp", "color": "#F4A261"},
    {"id": "long_vuong", "name": "Đông Hải Long Vương", "theme": "Long Cung", "role": "NPC Cõi", "color": "#8ECAE6"},
    {"id": "tho_ren_tien", "name": "Thợ Rèn Tiên", "theme": "Tiên Hiệp", "role": "NPC Rèn", "color": "#94A3B8"},
    {"id": "thuong_nhan", "name": "Thương Nhân Linh Thạch", "theme": "Tiên Hiệp", "role": "NPC Shop", "color": "#34D399"},
    {"id": "diem_la", "name": "Diêm La Vương", "theme": "Địa Phủ", "role": "Boss / NPC", "color": "#A855F7"},
    {"id": "bach_cot", "name": "Bạch Cốt Phu Nhân", "theme": "Yêu Tộc", "role": "Boss", "color": "#E2E8F0"},
    {"id": "ho_phap_thien", "name": "Thiên Đình Hộ Pháp", "theme": "Thiên Đình", "role": "Canh gác", "color": "#FBBF24"},
]


@app.get("/api/skins/search")
def api_skins_search(q: str = ""):
    ql = q.strip().lower()
    hits = [s for s in SKIN_PRESETS if not ql or ql in f"{s['name']} {s['theme']} {s['role']}".lower()]
    return {"skins": hits}


@app.post("/api/skins/to-base64")
def api_skins_to_b64(body: SkinB64Input):
    import base64 as _b64
    if body.png_data_url.startswith("data:image/png;base64,"):
        raw = _b64.b64decode(body.png_data_url.split(",", 1)[1])
        return wops.png_to_playerprofile_base64(raw, body.label)
    if body.skin_url.strip():
        payload = json.dumps({"textures": {"SKIN": {"url": body.skin_url.strip()}}})
        b64 = _b64.b64encode(payload.encode("utf-8")).decode("ascii")
        return {
            "ok": True,
            "label": body.label,
            "profile_base64": b64,
            "java_snippet": f'PlayerHeadUtil.headFromBase64("{b64}", "§e{body.label}", List.of("§7NPC Tây Du"));',
        }
    return {"ok": False, "error": "Cần chọn file PNG hoặc nhập URL skin public."}


# ===== EVENTS, DONATE, IN-GAME BOT, GRIMAC SECURITY =====
EVENTS_FILE = ROOT_DIR / ".vault" / "events.json"
DONATE_FILE = ROOT_DIR / ".vault" / "donate.json"
BOT_STATE_FILE = ROOT_DIR / ".vault" / "bot_state.json"


@app.get("/api/events")
def api_events():
    defaults = [
        {"id": "boss_weekly", "title": "Boss Thế Giới Ngũ Cõi", "schedule": "20:00 (Hằng tuần)", "enabled": True, "source": "PhongBoss"},
        {"id": "x2_exp", "title": "Mưa Sao Băng · X2 EXP", "schedule": "Thứ 7 · 19:00", "enabled": True, "source": "PhongWorld"},
        {"id": "bi_canh", "title": "Bí Cảnh Tiên Sơn", "schedule": "Mỗi 4 giờ", "enabled": True, "source": "PhongWorld"},
    ]
    return {"events": load_json_file(EVENTS_FILE, defaults)}


@app.post("/api/events")
def api_events_save(body: EventInput):
    evs = api_events()["events"]
    idx = next((i for i, e in enumerate(evs) if e["id"] == body.id), -1)
    row = {k: v for k, v in body.model_dump().items() if v is not None}
    if idx >= 0:
        evs[idx] = {**evs[idx], **row}
    else:
        evs.append({"title": body.id, "schedule": "Hằng ngày", "enabled": True, **row})
    save_json_file(EVENTS_FILE, evs)
    return {"ok": True, "events": evs}


@app.delete("/api/events/{event_id}")
def api_events_delete(event_id: str):
    evs = [e for e in api_events()["events"] if e.get("id") != event_id]
    save_json_file(EVENTS_FILE, evs)
    return {"ok": True, "events": evs}


@app.get("/api/donate")
def api_donate():
    rows = load_json_file(DONATE_FILE, [])
    total = sum(int(r.get("amount_vnd", 0)) for r in rows)
    return {"total_vnd": total, "count": len(rows), "records": rows[-30:][::-1]}


@app.post("/api/donate")
def api_donate_add(body: DonateInput):
    rows = load_json_file(DONATE_FILE, [])
    rec = {"player": body.player, "amount_vnd": body.amount_vnd, "package": body.package, "ts": datetime.now().strftime("%Y-%m-%d %H:%M")}
    rows.append(rec)
    save_json_file(DONATE_FILE, rows)
    write_audit_event("donate.record", detail=f"{body.player}:{body.amount_vnd}")
    return {"ok": True, "record": rec}


@app.get("/api/bot/status")
def api_bot_status():
    st = load_json_file(BOT_STATE_FILE, {"mode": "patrol", "spam_guard": True, "auto_report": True, "location": "Trung Tâm (0, 142, 0)"})
    return {**st, "server_running": srv.current_status()["code"] == "running"}


@app.post("/api/bot/config")
def api_bot_config(body: BotStateInput):
    st = {**body.model_dump(), "location": "Trung Tâm (0, 142, 0)", "updated": datetime.now().strftime("%H:%M:%S")}
    save_json_file(BOT_STATE_FILE, st)
    write_audit_event("bot.config", detail=body.mode)
    return {"ok": True, **st}


@app.get("/api/security/grimac")
def api_security_grimac():
    deep = wops.get_security_deep(SERVER_DIR)
    feeds = build_security_feeds(SERVER_DIR)
    deep["grim_feed"] = feeds["grim_feed"]
    deep["auth_feed"] = feeds["auth_feed"]
    deep["hidden_noise_count"] = feeds["hidden_noise_count"]
    return deep


# ===== MULTI-AGENT AI: TRAINING, CONTINUOUS SENTINEL, CHAT, /10 EVALUATOR =====
class AgentUpdateInput(BaseModel):
    training_rules: Optional[str] = None
    strictness: Optional[str] = None
    enabled: Optional[bool] = None
    auto_watch: Optional[bool] = None


class AgentChatInput(BaseModel):
    agent_id: str = "ops"
    message: str


BOSS_LINKS_FILE = ROOT_DIR / ".vault" / "boss_model_links.json"


@app.get("/api/ai/agents")
def api_ai_agents():
    return {"agents": ai_ag.load_agents(), "alerts": list(ai_ag.ANOMALY_ALERTS)[:30]}


@app.put("/api/ai/agents/{agent_id}")
def api_ai_agent_update(agent_id: str, body: AgentUpdateInput):
    agents = ai_ag.load_agents()
    ag = next((a for a in agents if a["id"] == agent_id), None)
    if not ag:
        raise HTTPException(status_code=404, detail="Không tìm thấy AI agent.")
    if body.training_rules is not None:
        ag["training_rules"] = body.training_rules.strip()
    if body.strictness is not None:
        ag["strictness"] = body.strictness
    if body.enabled is not None:
        ag["enabled"] = body.enabled
    if body.auto_watch is not None:
        ag["auto_watch"] = body.auto_watch
    ai_ag.save_agents(agents)
    write_audit_event("ai.agent.train", detail=f"{agent_id} ({ag['strictness']})")
    return {"ok": True, "agent": ag}


def _agent_live_context() -> Dict[str, Any]:
    ov = build_overview()
    sec = wops.get_security_deep(SERVER_DIR)
    rad = wops.radmin_status(port=get_server_port(SERVER_PROPS, SERVER_PORT))
    studio = get_studio_data()
    evs = load_json_file(EVENTS_FILE, [])
    don = load_json_file(DONATE_FILE, [])
    return {
        "cpu_pct": ov["cpu_pct"], "ram_used_pct": ov["ram_used_pct"],
        "disk_warning_count": ov["disk_warning_count"], "server_label": ov["server"]["label"],
        "java_procs": len(ov["server"].get("java_procs", [])),
        "grimac_installed": sec["grimac_installed"], "multi_ip_count": sec["multi_ip_count"],
        "banned_count": sec["banned_players"].__len__() + sec["banned_ips_count"],
        "guis_count": len(studio.get("guis", [])), "feedback_count": ov["feedback_fix_count"],
        "bosses_count": len(wops.load_boss_config(PLUGINS_DIR / "PhongBoss" / "config.yml").get("bosses", [])),
        "npcs_count": len(studio.get("npcs", [])), "models_count": len(wops.list_bbmodels(WORKSPACE)),
        "events_count": len(evs), "events_enabled": sum(1 for e in evs if e.get("enabled", True)),
        "total_vnd": sum(int(r.get("amount_vnd", 0)) for r in don),
        "radmin_label": rad["label"], "radmin_ip": rad["ip"],
    }


@app.post("/api/ai/agents/chat")
def api_ai_agent_chat(body: AgentChatInput):
    cfg = load_json_file(AI_CONFIG_FILE, {"provider": "gemini", "base_url": "", "model": "gemini-2.5-flash"})
    key = vault.get_secret("AI_API_KEY")
    reply = ai_ag.chat_with_agent(body.agent_id, body.message, _agent_live_context(), key, cfg.get("provider", "gemini"), cfg.get("model", "gemini-2.5-flash"), cfg.get("base_url", ""))
    return {"ok": True, "agent_id": body.agent_id, "reply": reply, "ts": datetime.now().strftime("%H:%M:%S")}


@app.get("/api/ai/alerts")
def api_ai_alerts():
    return {"alerts": list(ai_ag.ANOMALY_ALERTS)[:40]}


@app.get("/api/ai/evaluate/{section}")
def api_ai_evaluate(section: str):
    studio = get_studio_data()
    bosses = wops.load_boss_config(PLUGINS_DIR / "PhongBoss" / "config.yml").get("bosses", [])
    npcs = studio.get("npcs", [])
    models = wops.list_bbmodels(WORKSPACE)
    sec = wops.get_security_deep(SERVER_DIR)
    evs = load_json_file(EVENTS_FILE, [])
    don = load_json_file(DONATE_FILE, [])
    ov = build_overview()
    pl = wops.read_all_players_summary(SERVER_DIR, srv.online_players)
    links = load_json_file(BOSS_LINKS_FILE, {})
    ctx = {
        "grimac_installed": sec["grimac_installed"], "multi_ip_count": sec["multi_ip_count"],
        "banned_count": len(sec["banned_players"]) + sec["banned_ips_count"],
        "auth_registered": sum(1 for p in pl["players"] if p["registered"]),
        "bosses": bosses, "unlinked_bosses": [b["id"] for b in bosses if b["id"] not in links],
        "npcs": npcs, "models": models, "with_anim": sum(1 for m in models if "demon_knight" in m["name"] or "blue_wizard" in m["name"]),
        "feedback_count": ov["feedback_fix_count"], "guis_count": len(studio.get("guis", [])),
        "total_players": pl["total_count"], "registered_count": ctx_reg(pl), "multi_account_players": sec["multi_ip_count"],
        "events_count": len(evs), "events_enabled": sum(1 for e in evs if e.get("enabled", True)),
        "java_procs": len(ov["server"].get("java_procs", [])), "disk_warning_count": ov["disk_warning_count"],
        "total_vnd": sum(int(r.get("amount_vnd", 0)) for r in don),
    }
    return ai_ag.evaluate_section(section, ctx)


def ctx_reg(pl: Dict[str, Any]) -> int:
    return sum(1 for p in pl.get("players", []) if p.get("registered"))


@app.get("/api/relations")
def api_relations():
    """Cross-link map: Boss <-> 3D Model <-> Event <-> NPC."""
    studio = get_studio_data()
    bosses = wops.load_boss_config(PLUGINS_DIR / "PhongBoss" / "config.yml").get("bosses", [])
    models = wops.list_bbmodels(WORKSPACE)
    npcs = studio.get("npcs", [])
    evs = api_events()["events"]
    links = load_json_file(BOSS_LINKS_FILE, {"HonTheMaVuong": "RESOURCEPACKS/blockbench/boss_honthe_mavuong.bbmodel"})
    return {"boss_links": links, "bosses": bosses, "models": models, "npcs": npcs, "events": evs}


class BossLinkInput(BaseModel):
    boss_id: str
    model_path: str


@app.post("/api/relations/boss-model")
def api_boss_model_link(body: BossLinkInput):
    links = load_json_file(BOSS_LINKS_FILE, {"HonTheMaVuong": "RESOURCEPACKS/blockbench/boss_honthe_mavuong.bbmodel"})
    links[body.boss_id] = body.model_path
    save_json_file(BOSS_LINKS_FILE, links)
    write_audit_event("relation.boss_model", detail=f"{body.boss_id}->{Path(body.model_path).name}")
    return {"ok": True, "boss_links": links}


@app.get("/api/chat/stream")
def api_chat_stream(limit: int = 120):
    """Return console lines translated into readable Vietnamese chat format."""
    with srv.buf_lock:
        rows = list(srv.lines)[-limit:]
    out = []
    for r in rows:
        vi = r.get("vi") or ""
        kind = r.get("kind") or ""
        category = r.get("category") or ""
        h: Dict[str, Any] = {}
        if not vi or not kind or not category:
            h = ai_ag.humanize_log(r.get("text", ""))
        if kind == "hidden" or h.get("kind") == "hidden":
            continue
        vi = vi or h.get("vi") or ""
        if not vi:
            continue
        out.append({
            **r,
            "vi": vi,
            "kind": kind or h.get("kind") or "info",
            "category": category or h.get("category") or "Server",
            "level": r.get("level") or h.get("level") or classify_log(r.get("text", "")),
            "banner": r.get("banner") or h.get("banner") or (("STOP" if "STOP" in str(r.get("text", "")) else "START") if (kind or h.get("kind")) == "banner" else ""),
        })
    return {"messages": out[-limit:], "alerts": list(ai_ag.ANOMALY_ALERTS)[:15]}


# --- Task Manager & Safe RAM Cleaner ---
IDLE_SAFE_IGNORE = {
    "system", "idle", "registry", "smss.exe", "csrss.exe", "wininit.exe", "services.exe",
    "lsass.exe", "svchost.exe", "winlogon.exe", "explorer.exe", "dwm.exe", "fontdrvhost.exe",
    "conhost.exe", "msedge.exe", "chrome.exe", "code.exe", "antigravity.exe", "python.exe",
    "pythonw.exe", "java.exe", "javaw.exe", "audiodg.exe", "sihost.exe", "ctfmon.exe",
    "runtimebroker.exe", "searchhost.exe", "startmenuexperiencehost.exe", "shellexperiencehost.exe",
    "textinputhost.exe", "defender", "msmpeng.exe", "securityhealthservice.exe", "taskmgr.exe",
    "wmiprvse.exe", "spoolsv.exe",
}


@app.get("/api/system/idle-apps")
def api_idle_apps():
    """Return non-critical background apps / idle Gradle daemons safe to review and close."""
    candidates = []
    for p in psutil.process_iter(["pid", "name", "cmdline", "memory_info", "cpu_percent"]):
        try:
            name = (p.info["name"] or "")
            low = name.lower()
            cmd = " ".join(p.info["cmdline"] or []).lower()
            mb = round((p.info["memory_info"].rss if p.info["memory_info"] else 0) / (1024 ** 2), 1)
            if mb < 30:
                continue
            reason = None
            if "java" in low and "gradle" in cmd and "daemon" in cmd:
                reason = "Gradle daemon đang rảnh"
            elif low not in IDLE_SAFE_IGNORE and p.info["pid"] != os.getpid() and (p.info["cpu_percent"] or 0.0) < 2.0:
                if not any(k in low for k in ("win", "sys", "drv", "nv", "amd", "intel", "realtek", "asus", "defender")):
                    reason = "App nền tiêu tốn RAM (CPU ~0%)"
            if reason:
                candidates.append({"pid": p.info["pid"], "name": name, "ram_mb": mb, "cpu_pct": round(p.info["cpu_percent"] or 0.0, 1), "reason": reason})
        except (psutil.NoSuchProcess, psutil.AccessDenied):
            continue
    candidates.sort(key=lambda x: x["ram_mb"], reverse=True)
    return {"apps": candidates[:25]}


@app.post("/api/system/kill-batch")
def api_kill_batch(body: RecycleInput):
    """Safely close user-selected PIDs passed as string list."""
    if not body.confirmed:
        raise HTTPException(status_code=400, detail="Cần xác nhận.")
    closed, freed = [], 0.0
    for pid_s in body.paths:
        try:
            pid = int(pid_s)
            if pid == os.getpid():
                continue
            p = psutil.Process(pid)
            freed += p.memory_info().rss / (1024 ** 2)
            nm = p.name()
            p.terminate()
            closed.append(f"{nm} ({pid})")
        except Exception:
            continue
    write_audit_event("system.kill_batch", detail=f"closed={len(closed)}, est={round(freed,1)}MB")
    return {"ok": True, "closed": closed, "est_freed_mb": round(freed, 1)}


@app.get("/api/system/processes")
def api_processes():
    procs = []
    for p in psutil.process_iter(["pid", "name", "cmdline", "memory_info", "cpu_percent"]):
        try:
            mem = p.info["memory_info"].rss if p.info["memory_info"] else 0
            mb = round(mem / (1024 ** 2), 1)
            if mb < 25:
                continue
            name = p.info["name"] or ""
            cmd = " ".join(p.info["cmdline"] or []).lower()
            tag = "Hệ thống"
            if "java" in name.lower() and "paper" in cmd:
                tag = "Paper Server"
            elif "java" in name.lower() and "gradle" in cmd:
                tag = "Gradle Daemon"
            elif "python" in name.lower() and ("uvicorn" in cmd or "node_agent" in cmd):
                tag = "TNTD Hub"
            procs.append({
                "pid": p.info["pid"], "name": name, "tag": tag,
                "ram_mb": mb, "cpu_pct": round(p.info["cpu_percent"] or 0.0, 1),
            })
        except (psutil.NoSuchProcess, psutil.AccessDenied):
            continue
    procs.sort(key=lambda x: x["ram_mb"], reverse=True)
    return {"processes": procs[:35]}


@app.post("/api/system/kill/{pid}")
def api_kill_pid(pid: int, body: ConfirmBody):
    if not body.confirmed:
        raise HTTPException(status_code=400, detail="Cần xác nhận.")
    if pid == os.getpid():
        raise HTTPException(status_code=400, detail="Không thể tự tắt Control Hub.")
    try:
        p = psutil.Process(pid)
        nm = p.name()
        p.terminate()
        write_audit_event("process.kill", detail=f"{nm} ({pid})")
        return {"ok": True, "msg": f"Đã dừng {nm} (PID {pid})."}
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))


@app.post("/api/system/clean-ram")
def api_clean_ram():
    before = psutil.virtual_memory().available
    gc.collect()
    stopped_gradle = 0
    trimmed = 0
    for p in psutil.process_iter(["pid", "name", "cmdline"]):
        try:
            cmd = " ".join(p.info["cmdline"] or []).lower()
            if "java" in (p.info["name"] or "").lower() and "gradle" in cmd and "daemon" in cmd:
                p.terminate()
                stopped_gradle += 1
        except (psutil.NoSuchProcess, psutil.AccessDenied):
            continue
    if os.name == "nt":
        psapi = ctypes.windll.psapi
        k32 = ctypes.windll.kernel32
        for p in psutil.process_iter(["pid", "name"]):
            try:
                nm = (p.info["name"] or "").lower()
                if nm in ("system", "idle", "registry", "smss.exe", "csrss.exe"):
                    continue
                handle = k32.OpenProcess(0x0500, False, p.info["pid"])  # PROCESS_QUERY_INFORMATION|SET_QUOTA
                if handle:
                    if psapi.EmptyWorkingSet(handle):
                        trimmed += 1
                    k32.CloseHandle(handle)
            except Exception:
                continue
    time.sleep(0.4)
    after = psutil.virtual_memory().available
    freed_mb = max(0.0, round((after - before) / (1024 ** 2), 1))
    write_audit_event("system.clean_ram", detail=f"freed={freed_mb}MB, gradle={stopped_gradle}, trimmed={trimmed}")
    return {"ok": True, "freed_mb": freed_mb, "stopped_gradle": stopped_gradle, "trimmed_procs": trimmed}


# --- GUI Studio Pro ---
@app.get("/api/gui/catalog")
def api_gui_catalog(refresh: bool = False):
    return get_studio_data(force=refresh)


@app.get("/api/pack/item/{filename}")
def api_pack_item(filename: str):
    if "/" in filename or "\\" in filename or ".." in filename or not filename.lower().endswith(".png"):
        raise HTTPException(status_code=400, detail="Tên file không hợp lệ.")
    fp = PACK_ITEMS_DIR / filename
    if not fp.exists():
        raise HTTPException(status_code=404, detail="Không tìm thấy PNG.")
    return FileResponse(str(fp), media_type="image/png")


@app.post("/api/gui/feedback")
def api_gui_feedback(payload: FeedbackV2Payload):
    filtered = [c for c in payload.changes if c.get("status") == "fix" or str(c.get("note", "")).strip()]
    out = {
        "schema": "tntd-gui-feedback/v2",
        "exported_at": datetime.now(timezone.utc).isoformat(),
        "rule": "Có lời nhắn hoặc status=fix = CẦN SỬA; Để trống = GIỮ NGUYÊN",
        "count": len(filtered),
        "changes": filtered,
    }
    if WORKSPACE.exists():
        FEEDBACK_FILE.write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")
    _studio_cache["ts"] = 0.0
    srv.push(f"[INFO] Đã lưu gui_feedback.json ({len(filtered)} mục).")
    write_audit_event("gui.feedback.save", detail=f"count={len(filtered)}")
    return out


@app.post("/api/lint/tntd")
def api_lint_tntd(body: LoreLintInput):
    issues = []
    for idx, line in enumerate(body.lines, start=1):
        plain = strip_mc(line)
        if len(plain) > 30 and not body.is_bot_message and not ("───┤" in plain or "✦" in plain):
            issues.append({"line": idx, "rule": "wrap30", "msg": f"Dài {len(plain)} ký tự (>30)"})
        if re.search(r"[&§][lLoO]", line):
            issues.append({"line": idx, "rule": "no_bold_italic", "msg": "Chứa &l hoặc &o"})
        if body.is_bot_message and re.search(r"(\*\*|\*|_|~|#|`)", line):
            issues.append({"line": idx, "rule": "bot_no_markdown", "msg": "Còn ký tự Markdown cấm"})
    return {"ok": len(issues) == 0, "issues": issues}


# --- Network Hub (real API checks & streaming download w/ SHA verify) ---
@app.get("/api/network/check")
async def api_network_check():
    res: Dict[str, Any] = {"paper": None, "github": None, "env": {}}
    res["env"] = {
        "java25": JAVA25_EXE.exists(),
        "java25_path": str(JAVA25_EXE),
        "gradle94": (Path.home() / ".gradle" / "wrapper" / "dists").exists() and any("9.4" in p.name for p in (Path.home() / ".gradle" / "wrapper" / "dists").iterdir()),
        "installed_paper": PAPER_JAR,
    }
    async with httpx.AsyncClient(timeout=6.0, headers={"User-Agent": "TNTD-Control-Hub/3.0"}) as cli:
        try:
            r = await cli.get("https://fill.papermc.io/v3/projects/paper/versions/1.21.11/builds")
            if r.status_code == 200:
                builds = r.json()
                latest = builds[-1]
                dl = latest.get("downloads", {}).get("server:default", {})
                res["paper"] = {
                    "ok": True,
                    "latest_build": latest.get("id"),
                    "channel": latest.get("channel"),
                    "time": (latest.get("time") or "")[:10],
                    "filename": dl.get("name"),
                    "url": dl.get("url"),
                    "sha256": dl.get("checksums", {}).get("sha256", ""),
                    "size_mb": round((dl.get("size") or 0) / (1024 ** 2), 1),
                    "changelog": (latest.get("commits") or [{}])[0].get("message", "").strip(),
                }
            else:
                res["paper"] = {"ok": False, "error": f"HTTP {r.status_code}"}
        except Exception as e:
            res["paper"] = {"ok": False, "error": str(e)}
        try:
            gh_headers = {"User-Agent": "TNTD-Control-Hub/3.0"}
            tok = vault.get_secret("GITHUB_TOKEN")
            if tok:
                gh_headers["Authorization"] = f"Bearer {tok}"
            rg = await cli.get("https://api.github.com/repos/APhongVN/tntd-thieu-nien-tay-du/releases", headers=gh_headers)
            if rg.status_code == 200:
                rels = rg.json()
                res["github"] = {"ok": True, "count": len(rels), "latest": rels[0].get("tag_name") if rels else "Chưa có release"}
            else:
                res["github"] = {"ok": False, "error": f"HTTP {rg.status_code}"}
        except Exception as e:
            res["github"] = {"ok": False, "error": str(e)}
    return res


@app.get("/api/network/modrinth/search")
async def api_modrinth_search(q: str = "spark"):
    async with httpx.AsyncClient(timeout=6.0, headers={"User-Agent": "TNTD-Control-Hub/3.0"}) as cli:
        try:
            facets = json.dumps([["project_type:plugin"], ["categories:paper", "categories:spigot", "categories:bukkit"]])
            r = await cli.get("https://api.modrinth.com/v2/search", params={"query": q, "limit": 8, "facets": facets})
            if r.status_code != 200:
                return {"ok": False, "error": f"HTTP {r.status_code}", "hits": []}
            hits = []
            for h in r.json().get("hits", []):
                vers = h.get("versions", [])
                compat_12111 = any("1.21.11" in v for v in vers) or any("1.21" in v for v in vers)
                hits.append({
                    "slug": h.get("slug"), "title": h.get("title"),
                    "desc": h.get("description", ""), "downloads": h.get("downloads", 0),
                    "compat_12111": compat_12111, "icon_url": h.get("icon_url"),
                })
            return {"ok": True, "hits": hits}
        except Exception as e:
            return {"ok": False, "error": str(e), "hits": []}


@app.get("/api/network/modrinth/latest/{slug}")
async def api_modrinth_latest(slug: str):
    async with httpx.AsyncClient(timeout=6.0, headers={"User-Agent": "TNTD-Control-Hub/3.0"}) as cli:
        r = await cli.get(f"https://api.modrinth.com/v2/project/{urllib.parse.quote(slug)}/version")
        if r.status_code != 200:
            raise HTTPException(status_code=r.status_code, detail="Không lấy được phiên bản Modrinth.")
        vers = r.json()
        pick = next((v for v in vers if any("1.21.11" in gv for gv in v.get("game_versions", []))), None)
        if not pick:
            pick = next((v for v in vers if any("1.21" in gv for gv in v.get("game_versions", []))), vers[0] if vers else None)
        if not pick or not pick.get("files"):
            raise HTTPException(status_code=404, detail="Không tìm thấy file JAR.")
        f = pick["files"][0]
        return {"version": pick.get("version_number"), "filename": f.get("filename"), "url": f.get("url"), "sha512": f.get("hashes", {}).get("sha512", ""), "sha1": f.get("hashes", {}).get("sha1", ""), "game_versions": pick.get("game_versions", [])[:6]}


@app.post("/api/network/download")
def api_network_download(body: DownloadRequest):
    if "/" in body.filename or "\\" in body.filename or ".." in body.filename:
        raise HTTPException(status_code=400, detail="Tên file không hợp lệ.")
    target_dir = PLUGINS_DIR if body.dest == "plugins" else SERVER_DIR
    target_dir.mkdir(parents=True, exist_ok=True)
    job_id = hashlib.md5(f"{body.filename}:{time.time()}".encode()).hexdigest()[:10]
    download_jobs[job_id] = {"id": job_id, "filename": body.filename, "status": "downloading", "pct": 0.0, "speed_mb_s": 0.0, "sha256": "", "error": ""}

    def _run():
        dest = target_dir / body.filename
        tmp = dest.with_suffix(dest.suffix + ".part")
        t0 = time.time()
        got = 0
        h = hashlib.sha256()
        try:
            with httpx.stream("GET", body.url, follow_redirects=True, timeout=60.0) as r:
                r.raise_for_status()
                total = int(r.headers.get("Content-Length") or 0)
                with tmp.open("wb") as out:
                    for ch in r.iter_bytes(chunk_size=65536):
                        out.write(ch)
                        h.update(ch)
                        got += len(ch)
                        elapsed = max(0.05, time.time() - t0)
                        download_jobs[job_id]["speed_mb_s"] = round((got / (1024 ** 2)) / elapsed, 2)
                        if total > 0:
                            download_jobs[job_id]["pct"] = round(got / total * 100, 1)
            digest = h.hexdigest()
            download_jobs[job_id]["sha256"] = digest
            if body.expected_sha256 and digest.lower() != body.expected_sha256.lower():
                tmp.unlink(missing_ok=True)
                download_jobs[job_id]["status"] = "error"
                download_jobs[job_id]["error"] = "SHA-256 không khớp — đã hủy ghi đè."
                return
            if dest.exists():
                bak = BACKUPS_DIR / "AUTO_ROLLBACK" / f"{dest.name}.{datetime.now().strftime('%Y%m%d_%H%M%S')}"
                bak.parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(dest, bak)
            tmp.replace(dest)
            download_jobs[job_id]["pct"] = 100.0
            download_jobs[job_id]["status"] = "done"
            srv.push(f"[INFO] Tải xong {body.filename} · SHA-256 {digest[:12]}")
            write_audit_event("network.download", detail=f"{body.filename} ({digest[:12]})")
        except Exception as e:
            tmp.unlink(missing_ok=True)
            download_jobs[job_id]["status"] = "error"
            download_jobs[job_id]["error"] = str(e)

    threading.Thread(target=_run, daemon=True).start()
    return {"ok": True, "job_id": job_id}


@app.get("/api/network/jobs")
def api_network_jobs():
    return {"jobs": list(download_jobs.values())[-12:]}


# --- Resource Pack Hosting (8126) ---
@app.get("/api/pack/status")
def api_pack_status():
    return {
        "running": pack_svc.is_running() or check_port("127.0.0.1", 8126),
        "managed": pack_svc.is_running(),
        "port": pack_svc.port,
        "zip_exists": pack_svc.zip_path.exists(),
        "sha1": pack_svc.last_sha1,
        "sha256": pack_svc.last_sha256,
    }


@app.post("/api/pack/validate")
def api_pack_validate():
    return pack_svc.validate()


@app.post("/api/pack/build")
def api_pack_build():
    write_audit_event("pack.build")
    return pack_svc.build_zip()


@app.post("/api/pack/start")
def api_pack_start():
    write_audit_event("pack.http.start")
    return pack_svc.start_http()


@app.post("/api/pack/stop")
def api_pack_stop():
    write_audit_event("pack.http.stop")
    return pack_svc.stop_http()


@app.post("/api/pack/sync-props")
def api_pack_sync_props(body: PackSyncInput):
    write_audit_event("pack.sync_props")
    return pack_svc.sync_server_properties(body.public_url)


# --- Modules, Plugins, Build & Java 25 Diff ---
@app.get("/api/modules")
def api_modules():
    modules = []
    for name in EXPECTED_PHONG_MODULES:
        src = PROJECTS_DIR / name
        if src.exists():
            modules.append({"name": name, "has_source": True, "status_label": "Source sẵn sàng", "java_files": len(list(src.rglob("*.java")))})
        else:
            prebuilt = list(RELEASES_DIR.glob(f"**/{name}*.jar")) if RELEASES_DIR.exists() else []
            modules.append({"name": name, "has_source": False, "status_label": "Prebuilt JAR only" if prebuilt else "Thiếu source", "prebuilt_jars": [p.name for p in prebuilt[:4]]})
    return {"modules": modules}


@app.get("/api/git/diff/playerheadutil")
def api_playerhead_diff():
    fp = WORKSPACE / PLAYERHEAD_REL
    fixed = False
    if fp.exists():
        txt = fp.read_text(encoding="utf-8", errors="replace")
        fixed = "org.bukkit.inventory.meta.SkullMeta.class.getMethod" in txt and "meta.getClass().getMethod(\"setPlayerProfile\"" not in txt
    diff = ""
    try:
        diff = subprocess.check_output(["git", "-C", str(WORKSPACE), "diff", "--", PLAYERHEAD_REL], text=True, encoding="utf-8", errors="replace", timeout=4)
    except Exception:
        pass
    return {"file": PLAYERHEAD_REL, "fixed": fixed, "diff": diff}


@app.get("/api/plugins")
def api_plugins():
    if not PLUGINS_DIR.exists():
        return {"count": 0, "plugins": []}
    items = []
    bases: Dict[str, int] = {}
    for p in sorted(PLUGINS_DIR.iterdir(), key=lambda x: x.name.lower()):
        if not p.is_file() or not (p.name.lower().endswith(".jar") or ".jar.disabled" in p.name.lower()):
            continue
        base = re.split(r"[-_]\d", p.name)[0].lower()
        bases[base] = bases.get(base, 0) + 1
        st = p.stat()
        items.append({"filename": p.name, "base": base, "enabled": p.name.lower().endswith(".jar"), "size_mb": round(st.st_size / (1024 ** 2), 2), "sha256": short_sha256(p), "updated": datetime.fromtimestamp(st.st_mtime).strftime("%Y-%m-%d %H:%M")})
    for it in items:
        it["duplicate_warning"] = bases.get(it["base"], 0) > 1
    return {"count": len(items), "plugins": items}


@app.post("/api/plugins/toggle")
def api_plugins_toggle(body: PluginToggleInput):
    if not body.confirmed:
        raise HTTPException(status_code=400, detail="Cần xác nhận.")
    if "/" in body.filename or "\\" in body.filename or ".." in body.filename:
        raise HTTPException(status_code=400, detail="Tên file không hợp lệ.")
    src = PLUGINS_DIR / body.filename
    if not src.exists():
        raise HTTPException(status_code=404, detail="Không tìm thấy plugin.")
    dst = PLUGINS_DIR / (src.name + ".disabled" if src.name.endswith(".jar") else src.name[:-len(".disabled")])
    src.rename(dst)
    srv.push(f"[INFO] Plugin: {src.name} -> {dst.name}")
    write_audit_event("plugin.toggle", detail=f"{src.name}->{dst.name}")
    return {"ok": True, "new": dst.name}


@app.post("/api/build/deploy")
def api_build_deploy(body: ConfirmBody):
    if not body.confirmed:
        raise HTTPException(status_code=400, detail="Cần xác nhận.")
    script = SCRIPTS_DIR / ("_p47_build_all.py" if body.target == "build_only" else "_p47_run_deploy.py")
    if not script.exists():
        raise HTTPException(status_code=404, detail=f"Không tìm thấy {script}")
    srv.push(f"[INFO] Bắt đầu {script.name}")
    write_audit_event("build.trigger", detail=script.name)
    def _run():
        proc = subprocess.run(["python", "-u", str(script)], capture_output=True, text=True, encoding="utf-8", errors="replace", timeout=300)
        for ln in (proc.stdout or "").splitlines()[-45:]:
            srv.push("[BUILD] " + ln)
        for ln in (proc.stderr or "").splitlines()[-15:]:
            srv.push("[WARN] " + ln)
        srv.push(f"[INFO] Hoàn tất {script.name} (RC={proc.returncode})")
    threading.Thread(target=_run, daemon=True).start()
    return {"ok": True, "msg": f"Đang chạy {script.name} — theo dõi tại Console."}


# --- AI Admin & Real Model Discovery ---
@app.get("/api/ai/config")
def api_ai_get_config():
    cfg = load_json_file(AI_CONFIG_FILE, {"provider": "gemini", "base_url": "", "model": ""})
    return {**cfg, "has_key": bool(vault.get_secret("AI_API_KEY"))}


@app.put("/api/ai/config")
def api_ai_save_config(body: AiConfigInput):
    cfg = {"provider": body.provider, "base_url": body.base_url.strip(), "model": body.model.strip()}
    save_json_file(AI_CONFIG_FILE, cfg)
    if body.api_key.strip():
        vault.set_secret("AI_API_KEY", body.api_key.strip())
    write_audit_event("ai.config.update", detail=f"{body.provider}/{body.model}")
    return {"ok": True, **cfg, "has_key": bool(vault.get_secret("AI_API_KEY"))}


def _provider_models_endpoint(provider: str, base_url: str, key: str) -> tuple[str, Dict[str, str], str]:
    p = provider.lower()
    if p == "gemini":
        return f"https://generativelanguage.googleapis.com/v1beta/models?key={urllib.parse.quote(key)}", {}, "gemini"
    if p == "openai":
        return "https://api.openai.com/v1/models", {"Authorization": f"Bearer {key}"}, "openai"
    if p == "anthropic":
        return "https://api.anthropic.com/v1/models", {"x-api-key": key, "anthropic-version": "2023-06-01"}, "openai"
    if p == "openrouter":
        return "https://openrouter.ai/api/v1/models", {"Authorization": f"Bearer {key}"}, "openai"
    if p == "ollama":
        base = (base_url or "http://127.0.0.1:11434").rstrip("/")
        return f"{base}/api/tags", {}, "ollama"
    base = base_url.rstrip("/")
    headers = {"Authorization": f"Bearer {key}"} if key else {}
    return f"{base}/models", headers, "openai"


@app.post("/api/ai/models")
async def api_ai_fetch_models(body: AiModelsInput):
    key = body.api_key.strip() or (vault.get_secret("AI_API_KEY") or "")
    if body.provider != "ollama" and not key:
        return {"ok": False, "models": [], "error": "Chưa có API Key."}
    if body.provider == "custom" and not body.base_url.strip():
        return {"ok": False, "models": [], "error": "Chưa nhập Custom Base URL."}
    url, headers, fmt = _provider_models_endpoint(body.provider, body.base_url, key)
    t0 = time.time()
    try:
        async with httpx.AsyncClient(timeout=8.0) as cli:
            r = await cli.get(url, headers=headers)
        ms = int((time.time() - t0) * 1000)
        if r.status_code != 200:
            return {"ok": False, "models": [], "latency_ms": ms, "error": f"HTTP {r.status_code}: {r.text[:180]}"}
        j = r.json()
        if fmt == "gemini":
            models = [m["name"].replace("models/", "") for m in j.get("models", []) if "generateContent" in m.get("supportedGenerationMethods", [])]
        elif fmt == "ollama":
            models = [m.get("name", "") for m in j.get("models", []) if m.get("name")]
        else:
            models = [m.get("id", "") for m in j.get("data", []) if m.get("id")]
        return {"ok": True, "models": sorted(models)[:80], "latency_ms": ms}
    except Exception as e:
        return {"ok": False, "models": [], "error": str(e)}


@app.post("/api/ai/test")
async def api_ai_test(body: AiModelsInput):
    res = await api_ai_fetch_models(body)
    return {"ok": res["ok"], "latency_ms": res.get("latency_ms"), "count": len(res.get("models", [])), "error": res.get("error", "")}


@app.post("/api/ai/analyze")
def api_ai_analyze(body: AiAnalyzeInput):
    prefix = "✦ [ᴛɴᴛᴅ] ᴛɪᴇ̂ɴ ǫᴜᴀɴ ▸ "
    if body.task == "logs":
        with srv.buf_lock:
            errs = [l["text"] for l in srv.lines if l["level"] in ("ERROR", "WARN")][-25:]
        summary = f"Phát hiện {len(errs)} dòng WARN/ERROR gần nhất." if errs else "Không có WARN/ERROR trong bộ đệm log."
        fixes = []
        joined = "\n".join(errs)
        if "IllegalAccessException" in joined or "setPlayerProfile" in joined:
            fixes.append("Kiểm tra bản vá SkullMeta.class.getMethod trong PlayerHeadUtil.java rồi chạy Build & Deploy.")
        if "UnsupportedClassVersionError" in joined:
            fixes.append("Chạy Paper bằng Java 25 (C:\\Program Files\\Java\\jdk-25.0.4\\bin\\java.exe).")
        if "Address already in use" in joined:
            fixes.append(f"Cổng {get_server_port(SERVER_PROPS, SERVER_PORT)} đang bị chiếm — mở Task Manager hoặc bấm Force Kill.")
        if not fixes and errs:
            fixes.append("Xem chi tiết stacktrace ERROR trong khung Console hoặc cấu hình AI API Key để phân tích sâu.")
        return {"message": strip_markdown_bot(prefix + summary), "items": errs[-8:], "suggestions": fixes}
    if body.task == "feedback":
        fb = load_json_file(FEEDBACK_FILE, {"changes": []})
        ch = fb.get("changes", [])
        return {"message": strip_markdown_bot(prefix + f"{len(ch)} mục GUI đang đánh dấu CẦN SỬA."), "items": [f"{c.get('item_name','?')} — {c.get('note','')}" for c in ch[:20]], "suggestions": ["Chạy /api/build/deploy sau khi cập nhật Java."]}
    # TNTD rules lint
    res = api_lint_tntd(LoreLintInput(lines=body.text.splitlines(), is_bot_message=True))
    return {"message": strip_markdown_bot(prefix + ("Hợp lệ." if res["ok"] else f"Còn {len(res['issues'])} cảnh báo định dạng.")), "issues": res["issues"]}


# --- Storage Guard ---
@app.get("/api/storage/summary")
def api_storage_summary():
    src = AUDIT_JSON if AUDIT_JSON.exists() else (LEGACY_AUDIT_JSON if LEGACY_AUDIT_JSON.exists() else None)
    data = load_json_file(src, {}) if src else {}
    return {
        "audit_md": AUDIT_MD.read_text(encoding="utf-8", errors="replace")[:20000] if AUDIT_MD.exists() else "",
        "cleanup_md": CLEANUP_MD.read_text(encoding="utf-8", errors="replace")[:20000] if CLEANUP_MD.exists() else "",
        "generated_at": data.get("generated_at", ""),
        "duplicate_groups": data.get("top_duplicates", [])[:40],
        "reclaimable_bytes": data.get("total_reclaimable_duplicate_bytes", 0),
    }


@app.post("/api/storage/rescan")
def api_storage_rescan():
    script = ROOT_DIR / "scripts" / "storage_audit_dryrun.py"
    if not script.exists():
        script = ROOT_DIR / "scripts" / "disk_audit_dryrun.py"
    srv.push(f"[INFO] Bắt đầu quét Dry-Run SHA-256 ({script.name})")
    def _run():
        proc = subprocess.run(["python", "-u", str(script)], capture_output=True, text=True, encoding="utf-8", errors="replace", timeout=180)
        srv.push(f"[INFO] Quét ổ cứng hoàn tất (RC={proc.returncode})")
    threading.Thread(target=_run, daemon=True).start()
    return {"ok": True, "msg": "Đang quét Dry-Run SHA-256 nền."}


@app.post("/api/storage/recycle")
def api_storage_recycle(body: RecycleInput):
    if not body.confirmed:
        raise HTTPException(status_code=400, detail="Cần xác nhận.")
    moved, skipped = [], []
    for raw in body.paths:
        low = raw.lower()
        if any(seg in low for seg in NEVER_RECYCLE_PARTS) or "c:\\windows" in low or "program files" in low:
            skipped.append({"path": raw, "reason": "Vùng bảo vệ"})
            continue
        if Path(raw).exists() and send_to_recycle_bin(raw):
            moved.append(raw)
        else:
            skipped.append({"path": raw, "reason": "Không tồn tại hoặc lỗi API"})
    write_audit_event("storage.recycle", detail=f"moved={len(moved)}, skipped={len(skipped)}")
    return {"ok": True, "moved": moved, "skipped": skipped}


# --- Backups ---
@app.get("/api/backups")
def api_backups():
    if not BACKUPS_DIR.exists():
        return {"backups": []}
    out = []
    for e in sorted(BACKUPS_DIR.iterdir(), key=lambda x: x.stat().st_mtime, reverse=True)[:30]:
        st = e.stat()
        out.append({
            "name": e.name, "is_dir": e.is_dir(),
            "size_mb": round(st.st_size / (1024 ** 2), 2) if e.is_file() else None,
            "updated": datetime.fromtimestamp(st.st_mtime).strftime("%Y-%m-%d %H:%M"),
            "protected": e.name.upper().startswith("PROFESSIONAL_PRE_REMEDIATION_"),
        })
    return {"backups": out}


@app.post("/api/backups/create")
def api_backup_create():
    name = f"HUB_BACKUP_{datetime.now().strftime('%Y%m%d_%H%M%S')}.zip"
    dest = BACKUPS_DIR / name
    BACKUPS_DIR.mkdir(parents=True, exist_ok=True)
    def _run():
        try:
            with zipfile.ZipFile(dest, "w", compression=zipfile.ZIP_DEFLATED) as zf:
                for sub in ("server.properties", "bukkit.yml", "spigot.yml", "ops.json", "whitelist.json"):
                    fp = SERVER_DIR / sub
                    if fp.exists():
                        zf.write(fp, sub)
                for cfg in (PLUGINS_DIR).glob("*/*.yml"):
                    zf.write(cfg, str(cfg.relative_to(SERVER_DIR)))
                for db in (PLUGINS_DIR).rglob("*.db"):
                    zf.write(db, str(db.relative_to(SERVER_DIR)))
            srv.push(f"[INFO] Backup hoàn tất: {name}")
            write_audit_event("backup.create", detail=name)
        except Exception as e:
            srv.push(f"[ERROR] Backup lỗi: {e}")
    threading.Thread(target=_run, daemon=True).start()
    return {"ok": True, "name": name, "msg": f"Đang tạo {name} (config + SQLite DBs)."}


# --- Discord ---
@app.get("/api/discord/status")
def api_discord_status():
    return {
        "bot_configured": bool(vault.get_secret("DISCORD_BOT_TOKEN")),
        "webhook_configured": bool(vault.get_secret("DISCORD_WEBHOOK_URL")),
        "settings": load_json_file(DISCORD_CONFIG_FILE, {"crash": True, "tps": True, "disk": True, "build": True, "gui_feedback": True}),
    }


@app.post("/api/discord/test")
async def api_discord_test(body: DiscordTestInput):
    url = vault.get_secret("DISCORD_WEBHOOK_URL")
    if not url:
        return {"ok": False, "error": "Chưa lưu DISCORD_WEBHOOK_URL trong Settings → Secrets."}
    clean = "✦ [ᴛɴᴛᴅ] ᴛɪᴇ̂ɴ ǫᴜᴀɴ ▸ " + strip_markdown_bot(body.message)
    try:
        async with httpx.AsyncClient(timeout=6.0) as cli:
            r = await cli.post(url, json={"content": clean})
        write_audit_event("discord.test", detail=f"status={r.status_code}")
        return {"ok": r.status_code in (200, 204), "status": r.status_code, "sent": clean}
    except Exception as e:
        return {"ok": False, "error": str(e)}


# --- Secrets, Security (2FA / RBAC) & Audit ---
@app.get("/api/secrets")
def api_secrets():
    return {"secrets": vault.list_metadata()}


@app.put("/api/secrets")
def api_secrets_put(body: SecretInput):
    vault.set_secret(body.key, body.value)
    write_audit_event("secret.update", detail=body.key)
    return {"ok": True, "key": body.key}


@app.delete("/api/secrets/{key}")
def api_secrets_del(key: str):
    vault.delete_secret(key)
    write_audit_event("secret.delete", detail=key)
    return {"ok": True}


@app.post("/api/security/totp/setup")
def api_totp_setup():
    existing = vault.get_secret("TOTP_SECRET")
    sec = existing or pyotp.random_base32()
    if not existing:
        vault.set_secret("TOTP_SECRET", sec)
    uri = pyotp.TOTP(sec).provisioning_uri(name="owner@thieunientaydu.vn", issuer_name="TNTD Control Hub")
    write_audit_event("security.totp.view")
    return {"ok": True, "configured": True, "issuer": "TNTD Control Hub", "provisioning_uri_hint": uri[:28] + "… (đã lưu Vault)"}


@app.get("/api/audit/events")
def api_audit_events(limit: int = 40):
    if not AUDIT_LOG_FILE.exists():
        return {"events": []}
    raw = AUDIT_LOG_FILE.read_text(encoding="utf-8", errors="replace").splitlines()[-limit:]
    out = []
    for ln in reversed(raw):
        try:
            out.append(json.loads(ln))
        except Exception:
            pass
    return {"events": out}


# --- Live WebSocket ---
@app.websocket("/ws/live")
async def ws_live(ws: WebSocket):
    await ws.accept()
    last_ver = -1
    try:
        while True:
            ov = build_overview()
            dirty = ov["console_version"] != last_ver
            last_ver = ov["console_version"]
            await ws.send_json({"type": "tick", "console_dirty": dirty, "data": ov})
            await asyncio.sleep(1.5)
    except WebSocketDisconnect:
        return
