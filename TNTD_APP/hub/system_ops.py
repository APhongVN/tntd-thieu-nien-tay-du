# -*- coding: utf-8 -*-
"""
System process / idle app / safe RAM cleaner helpers — extracted from app.py.
"""
from __future__ import annotations

import ctypes
import gc
import os
import time
from typing import Any, Dict, List

import psutil

IDLE_SAFE_IGNORE = {
    "system", "idle", "registry", "smss.exe", "csrss.exe", "wininit.exe", "services.exe",
    "lsass.exe", "svchost.exe", "winlogon.exe", "explorer.exe", "dwm.exe", "fontdrvhost.exe",
    "conhost.exe", "msedge.exe", "chrome.exe", "code.exe", "antigravity.exe", "python.exe",
    "pythonw.exe", "java.exe", "javaw.exe", "audiodg.exe", "sihost.exe", "ctfmon.exe",
    "runtimebroker.exe", "searchhost.exe", "startmenuexperiencehost.exe", "shellexperiencehost.exe",
    "textinputhost.exe", "defender", "msmpeng.exe", "securityhealthservice.exe", "taskmgr.exe",
    "wmiprvse.exe", "spoolsv.exe",
}


def list_idle_apps() -> List[Dict[str, Any]]:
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
    return candidates[:25]


def kill_batch(paths: List[str]) -> Dict[str, Any]:
    closed, freed = [], 0.0
    for pid_s in paths:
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
    return {"ok": True, "closed": closed, "est_freed_mb": round(freed, 1)}


def list_processes() -> List[Dict[str, Any]]:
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
    return procs[:35]


def clean_ram() -> Dict[str, Any]:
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
                handle = k32.OpenProcess(0x0500, False, p.info["pid"])
                if handle:
                    if psapi.EmptyWorkingSet(handle):
                        trimmed += 1
                    k32.CloseHandle(handle)
            except Exception:
                continue
    time.sleep(0.4)
    after = psutil.virtual_memory().available
    freed_mb = max(0.0, round((after - before) / (1024 ** 2), 1))
    return {"ok": True, "freed_mb": freed_mb, "stopped_gradle": stopped_gradle, "trimmed_procs": trimmed}
