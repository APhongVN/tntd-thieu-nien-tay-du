#!/usr/bin/env python3
"""p47_live_keepalive.py - Boot Paper server and KEEP it running.

Unlike p24_server_runner.py (which always sends `stop` after boot),
this one boots the server and then just sleeps forever, keeping stdin
open so the server never exits. Console commands cannot be typed by the
user here, but the server stays alive for playtesting.
"""
import os, subprocess, sys, time, datetime

JAVA25 = r"C:\Program Files\Java\jdk-25.0.4\bin\java.exe"
ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
SRV = os.path.join(ROOT, "STAGING", "P38_SMOKE_TEST")
LOGDIR = os.path.join(ROOT, "SCRIPTS", "logs")

def main():
    os.makedirs(LOGDIR, exist_ok=True)
    stamp = datetime.datetime.now().strftime("%Y%m%d-%H%M%S")
    logpath = os.path.join(LOGDIR, f"p47_live_{stamp}.log")
    logf = open(logpath, "w", encoding="utf-8", errors="replace")

    paper = None
    for f in os.listdir(SRV):
        if f.startswith("paper-") and f.endswith(".jar"):
            paper = f
            break
    if not paper:
        logf.write("!! paper jar not found\n")
        sys.exit(2)

    cmd = [JAVA25, "-Xms2G", "-Xmx4G", "-XX:+UseG1GC", "-jar", paper, "nogui"]
    p = subprocess.Popen(cmd, cwd=SRV, stdin=subprocess.PIPE, stdout=subprocess.PIPE,
                         stderr=subprocess.STDOUT, bufsize=1, text=True,
                         encoding="utf-8", errors="replace")

    def reader():
        try:
            for line in p.stdout:
                logf.write(line.rstrip("\r\n") + "\n")
                logf.flush()
        except Exception:
            pass

    import threading
    t = threading.Thread(target=reader, daemon=True)
    t.start()

    print("LOG:", logpath, flush=True)
    print("PID:", p.pid, flush=True)

    # Wait for boot
    deadline = time.time() + 240
    booted = False
    pos = 0
    while time.time() < deadline:
        time.sleep(5)
        try:
            with open(logpath, encoding="utf-8", errors="replace") as f:
                txt = f.read()
            if "Done (" in txt and "For help" in txt:
                booted = True
                break
            if p.poll() is not None:
                break
        except Exception:
            pass

    print("BOOTED:", booted, flush=True)
    if not booted:
        sys.exit(1)

    # Keep alive forever - periodically check, write nothing to stdin
    # (stdin pipe open but idle keeps the server console console alive)
    while True:
        time.sleep(30)
        if p.poll() is not None:
            print("SERVER_EXITED:", p.returncode, flush=True)
            sys.exit(1)

if __name__ == "__main__":
    main()
