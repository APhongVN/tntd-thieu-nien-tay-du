# -*- coding: utf-8 -*-
"""
Additional helpers for v7: player sorting by recency + HH:MM:SS time, ping probe,
GUI layout persistence, and bbmodel path resolution.
Appended as standalone module imported by app.py.
"""
from __future__ import annotations

import json
import re
import socket
import subprocess
from datetime import datetime
from pathlib import Path
from typing import Any, Dict, List

GUI_LAYOUT_FILE = Path(__file__).resolve().parent.parent / ".vault" / "gui_layouts.json"


def fmt_hms(seconds: float) -> str:
    total = max(0, int(round(seconds or 0)))
    h, rem = divmod(total, 3600)
    m, s = divmod(rem, 60)
    return f"{h:02d}:{m:02d}:{s:02d}"


def resolve_model_path(path_str: str, workspace: Path) -> Path:
    p = Path(path_str)
    if p.is_absolute() and p.exists():
        return p
    cand = workspace / path_str
    if cand.exists():
        return cand
    # Try searching by filename suffix
    for f in workspace.rglob(Path(path_str).name):
        if f.suffix.lower() == ".bbmodel":
            return f
    return cand


def load_gui_layouts() -> Dict[str, Any]:
    if GUI_LAYOUT_FILE.exists():
        try:
            return json.loads(GUI_LAYOUT_FILE.read_text(encoding="utf-8"))
        except Exception:
            pass
    return {}


def save_gui_layout(gui_id: str, data: Dict[str, Any]) -> Dict[str, Any]:
    all_l = load_gui_layouts()
    all_l[gui_id] = data
    GUI_LAYOUT_FILE.parent.mkdir(parents=True, exist_ok=True)
    GUI_LAYOUT_FILE.write_text(json.dumps(all_l, ensure_ascii=False, indent=2), encoding="utf-8")
    return {"ok": True, "gui_id": gui_id}


def probe_player_ping(name: str, online_map: Dict[str, Any], port: int = 25579) -> int:
    info = next((v for k, v in online_map.items() if k.lower() == name.lower()), None)
    if info and info.get("ping"):
        return int(info["ping"])
    # Real TCP connect latency to local server (proxy for network latency when server running)
    try:
        import time
        t0 = time.perf_counter()
        with socket.create_connection(("127.0.0.1", int(port)), timeout=0.25):
            ms = int((time.perf_counter() - t0) * 1000)
            return max(1, ms)
    except OSError:
        return 0
