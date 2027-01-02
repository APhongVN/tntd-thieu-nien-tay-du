# -*- coding: utf-8 -*-
"""
TNTD Node Agent (Scaffold) — chạy nền nhẹ trên Node Local (Windows 11) hoặc VPS (Linux).
Thu thập TPS/MSPT/CPU/RAM/Disk, kiểm tra port game (mặc định 25579) / 8126, chống zombie Java process.
"""
from __future__ import annotations

import argparse
import os
import shutil
import socket
import time
from pathlib import Path
from typing import List, Dict

import psutil


def check_port(host: str, port: int, timeout: float = 0.35) -> bool:
    try:
        with socket.create_connection((host, port), timeout=timeout):
            return True
    except OSError:
        return False


def find_java_server_processes() -> List[Dict]:
    procs = []
    for p in psutil.process_iter(["pid", "name", "cmdline", "memory_info", "cpu_percent"]):
        try:
            name = (p.info["name"] or "").lower()
            cmd = " ".join(p.info["cmdline"] or []).lower()
            if "java" in name and ("paper" in cmd or "server.jar" in cmd):
                procs.append({
                    "pid": p.info["pid"],
                    "rss_mb": round((p.info["memory_info"].rss if p.info["memory_info"] else 0) / (1024 ** 2), 1),
                    "cpu_pct": p.info["cpu_percent"],
                })
        except (psutil.NoSuchProcess, psutil.AccessDenied):
            continue
    return procs


def collect_snapshot(node_id: str) -> dict:
    vm = psutil.virtual_memory()
    drives = []
    for root in (["C:\\", "E:\\"] if os.name == "nt" else ["/"]):
        if Path(root).exists():
            du = shutil.disk_usage(root)
            drives.append({
                "root": root,
                "free_gb": round(du.free / (1024 ** 3), 2),
                "total_gb": round(du.total / (1024 ** 3), 2),
            })
    return {
        "node_id": node_id,
        "cpu_pct": psutil.cpu_percent(interval=0.2),
        "ram_pct": vm.percent,
        "drives": drives,
        "ports": {
            "game_25579": check_port("127.0.0.1", 25579),
            "pack_8126": check_port("127.0.0.1", 8126),
        },
        "java_procs": find_java_server_processes(),
    }


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="TNTD Node Agent")
    parser.add_argument("--node-id", default="local-win11")
    parser.add_argument("--interval", type=int, default=5)
    parser.add_argument("--once", action="store_true")
    args = parser.parse_args()
    while True:
        snap = collect_snapshot(args.node_id)
        print(snap, flush=True)
        if args.once:
            break
        time.sleep(args.interval)

