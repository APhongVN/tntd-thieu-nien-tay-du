# -*- coding: utf-8 -*-
"""
Silent Windows Desktop App Launcher for TNTD Control Hub.
- Never shows an ugly black cmd console window.
- Starts FastAPI/Uvicorn backend on 127.0.0.1:8180 if not already running.
- Opens the UI as a clean standalone Desktop App window via Edge/Chrome --app mode.
"""
from __future__ import annotations

import os
import socket
import subprocess
import time
import webbrowser
from pathlib import Path

APP_DIR = Path(__file__).resolve().parent
URL = "http://127.0.0.1:8180"
PORT = 8180


def is_port_open(port: int) -> bool:
    try:
        with socket.create_connection(("127.0.0.1", port), timeout=0.35):
            return True
    except OSError:
        return False


def find_browser_app_exe() -> str | None:
    candidates = [
        r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe",
        r"C:\Program Files\Microsoft\Edge\Application\msedge.exe",
        r"C:\Program Files\Google\Chrome\Application\chrome.exe",
    ]
    for c in candidates:
        if Path(c).exists():
            return c
    return None


def main() -> None:
    if not is_port_open(PORT):
        creation_flags = getattr(subprocess, "CREATE_NO_WINDOW", 0x08000000)
        log_path = APP_DIR / "hub_runtime.log"
        log_f = open(log_path, "a", encoding="utf-8")
        subprocess.Popen(
            [r"C:\Python315\python.exe" if Path(r"C:\Python315\python.exe").exists() else "python", "-m", "uvicorn", "hub.app:app", "--host", "127.0.0.1", "--port", str(PORT)],
            cwd=str(APP_DIR),
            stdout=log_f,
            stderr=log_f,
            creationflags=creation_flags,
        )
        for _ in range(30):
            if is_port_open(PORT):
                break
            time.sleep(0.25)

    exe = find_browser_app_exe()
    if exe:
        subprocess.Popen([exe, f"--app={URL}", "--window-size=1420,880"])
    else:
        webbrowser.open(URL)


if __name__ == "__main__":
    main()
