# -*- coding: utf-8 -*-
"""
TNTD Node Agent — thu thập telemetry nhẹ (CPU/RAM/Disk/Ports/Java server) và gửi về TNTD Control Hub.

Dùng cho máy local hoặc VPS/LAN:
  python agent/node_agent.py --hub http://127.0.0.1:8180 --node-id vps-01 --interval 5
  python agent/node_agent.py --hub http://192.168.1.10:8180 --node-id lan-pc --token <NODE_AGENT_TOKEN>
  python agent/node_agent.py --once

Không ghi log chứa token. Token ưu tiên đọc từ biến môi trường NODE_AGENT_TOKEN.
"""
from __future__ import annotations

import argparse
import json
import os
import shutil
import socket
import sys
import time
import urllib.error
import urllib.request
from datetime import datetime, timezone
from pathlib import Path
from typing import Any, Dict, List

import psutil


def check_port(host: str, port: int, timeout: float = 0.35) -> bool:
    try:
        with socket.create_connection((host, port), timeout=timeout):
            return True
    except OSError:
        return False


def find_java_server_processes() -> List[Dict[str, Any]]:
    procs = []
    for p in psutil.process_iter(["pid", "name", "cmdline", "memory_info", "cpu_percent"]):
        try:
            name = (p.info["name"] or "").lower()
            cmd = " ".join(p.info["cmdline"] or []).lower()
            if "java" in name and ("paper" in cmd or "server.jar" in cmd):
                procs.append({
                    "pid": p.info["pid"],
                    "rss_mb": round((p.info["memory_info"].rss if p.info["memory_info"] else 0) / (1024 ** 2), 1),
                    "cpu_pct": round(p.info["cpu_percent"] or 0.0, 1),
                })
        except (psutil.NoSuchProcess, psutil.AccessDenied):
            continue
    return procs


def detect_server_port(default: int = 25579) -> int:
    for env_name in ("TNTD_SERVER_PORT", "SERVER_PORT"):
        v = (os.environ.get(env_name) or "").strip()
        if v.isdigit() and 1 <= int(v) <= 65535:
            return int(v)
    props = (os.environ.get("TNTD_SERVER_PROPERTIES") or "").strip()
    candidates = []
    if props:
        candidates.append(Path(props))
    ws = (os.environ.get("TNTD_WORKSPACE") or "").strip()
    if ws:
        candidates.append(Path(ws) / "STAGING" / "P38_SMOKE_TEST" / "server.properties")
    for fp in candidates:
        try:
            if not fp.is_file():
                continue
            for line in fp.read_text(encoding="utf-8", errors="replace").splitlines():
                if line.strip().startswith("server-port="):
                    val = int(line.split("=", 1)[1].strip())
                    if 1 <= val <= 65535:
                        return val
        except Exception:
            continue
    return default


def collect_snapshot(node_id: str, server_port: int | None = None, pack_port: int = 8126) -> Dict[str, Any]:
    vm = psutil.virtual_memory()
    drives = []
    for root in (["C:\\", "E:\\"] if os.name == "nt" else ["/"]):
        if Path(root).exists():
            du = shutil.disk_usage(root)
            drives.append({
                "root": root,
                "free_gb": round(du.free / (1024 ** 3), 2),
                "total_gb": round(du.total / (1024 ** 3), 2),
                "free_pct": round(du.free / du.total * 100, 1) if du.total else 0.0,
            })
    gport = int(server_port or detect_server_port())
    return {
        "node_id": node_id,
        "hostname": socket.gethostname(),
        "version": "2.0.0",
        "ts": round(time.time(), 3),
        "iso": datetime.now(timezone.utc).isoformat(),
        "cpu_pct": round(psutil.cpu_percent(interval=0.2), 1),
        "ram_pct": round(vm.percent, 1),
        "ram_used_gb": round(vm.used / (1024 ** 3), 2),
        "ram_total_gb": round(vm.total / (1024 ** 3), 2),
        "drives": drives,
        "ports": {
            "game": check_port("127.0.0.1", gport),
            f"game_{gport}": check_port("127.0.0.1", gport),
            f"pack_{pack_port}": check_port("127.0.0.1", pack_port),
        },
        "server_port": gport,
        "java_procs": find_java_server_processes(),
    }


def post_json(url: str, payload: Dict[str, Any], token: str = "", timeout: float = 5.0) -> tuple[int, str]:
    body = json.dumps(payload, ensure_ascii=False).encode("utf-8")
    headers = {"Content-Type": "application/json", "User-Agent": "TNTD-NodeAgent/2.0"}
    if token:
        headers["X-Node-Token"] = token
    req = urllib.request.Request(url, data=body, headers=headers, method="POST")
    try:
        with urllib.request.urlopen(req, timeout=timeout) as resp:
            return resp.status, resp.read().decode("utf-8", errors="replace")[:200]
    except urllib.error.HTTPError as e:
        return e.code, e.read().decode("utf-8", errors="replace")[:200]
    except Exception as e:
        return 0, str(e)


def main(argv: List[str] | None = None) -> int:
    ap = argparse.ArgumentParser(description="TNTD Node Agent — gửi telemetry về Control Hub")
    ap.add_argument("--hub", default=os.environ.get("TNTD_HUB_URL", "http://127.0.0.1:8180"), help="Hub base URL")
    ap.add_argument("--node-id", default=os.environ.get("TNTD_NODE_ID", "local-win11"))
    ap.add_argument("--interval", type=float, default=5.0)
    ap.add_argument("--token", default=os.environ.get("NODE_AGENT_TOKEN", ""))
    ap.add_argument("--server-port", type=int, default=None)
    ap.add_argument("--pack-port", type=int, default=8126)
    ap.add_argument("--once", action="store_true")
    args = ap.parse_args(argv)

    hub = args.hub.rstrip("/")
    url = hub + "/api/agent/telemetry"
    token = (args.token or "").strip()
    if not token and (os.environ.get("TNTD_HUB_API_KEY") or "").strip():
        # Fallback: local Hub trusts loopback; for remote Hub set NODE_AGENT_TOKEN.
        token = ""

    while True:
        snap = collect_snapshot(args.node_id, args.server_port, args.pack_port)
        status, detail = post_json(url, snap, token=token)
        if status == 200:
            print(f"[{snap['iso']}] sent {args.node_id} -> HTTP 200", flush=True)
        else:
            print(f"[{snap['iso']}] send failed status={status} detail={detail[:160]}", flush=True)
        if args.once:
            break
        try:
            time.sleep(max(1.0, float(args.interval)))
        except KeyboardInterrupt:
            break
    return 0


if __name__ == "__main__":
    sys.exit(main())
