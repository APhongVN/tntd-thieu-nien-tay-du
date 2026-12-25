#!/usr/bin/env python3
"""p24_server_runner.py - Reliable headless Paper runner for copy-server tests.
Starts Paper, waits for 'Done (', sends commands with delays, then 'stop'.
Logs everything to SCRIPTS/logs/p24_<tag>_<stamp>.log
"""
import argparse, os, subprocess, sys, threading, time, datetime

JAVA25 = r"C:\Program Files\Java\jdk-25.0.4\bin\java.exe"
ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
LOGDIR = os.path.join(ROOT, "SCRIPTS", "logs")

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--srv", required=True)
    ap.add_argument("--tag", required=True)
    ap.add_argument("--cmds", default="", help="commands separated by '||'")
    ap.add_argument("--boot-timeout", type=int, default=180)
    ap.add_argument("--delay", type=float, default=1.5)
    ap.add_argument("--java", default=JAVA25)
    ap.add_argument("--xmx", default="4G")
    ap.add_argument("--xms", default="2G")
    args = ap.parse_args()

    os.makedirs(LOGDIR, exist_ok=True)
    stamp = datetime.datetime.now().strftime("%Y%m%d-%H%M%S")
    logpath = os.path.join(LOGDIR, f"p24_{args.tag}_{stamp}.log")
    logf = open(logpath, "w", encoding="utf-8", errors="replace")

    def log(line):
        logf.write(line + "\n")
        logf.flush()

    paper = None
    for f in os.listdir(args.srv):
        if f.startswith("paper-") and f.endswith(".jar"):
            paper = f
            break
    if not paper:
        log("!! paper jar not found")
        sys.exit(2)

    cmd = [args.java, f"-Xms{args.xms}", f"-Xmx{args.xmx}", "-XX:+UseG1GC", "-jar", paper, "nogui"]
    p = subprocess.Popen(cmd, cwd=args.srv, stdin=subprocess.PIPE, stdout=subprocess.PIPE,
                         stderr=subprocess.STDOUT, bufsize=1, text=True, encoding="utf-8", errors="replace")
    done_ev = threading.Event()

    def reader():
        try:
            for line in p.stdout:
                line = line.rstrip("\r\n")
                log(line)
                if "Done (" in line and "For help" in line:
                    done_ev.set()
        except Exception as e:
            log(f"!! reader error {e}")

    t = threading.Thread(target=reader, daemon=True)
    t.start()

    booted = done_ev.wait(args.boot_timeout)
    if not booted:
        log(f"!! NOT BOOTED in {args.boot_timeout}s")
    else:
        time.sleep(2.0)
        try:
            p.stdin.write("phongadmin status\n")
            p.stdin.flush()
            time.sleep(1.0)
        except Exception:
            pass
        for c in [x.strip() for x in args.cmds.split("||") if x.strip()]:
            log(f">>> CONSOLE CMD: {c}")
            try:
                p.stdin.write(c + "\n")
                p.stdin.flush()
            except Exception as e:
                log(f"!! write cmd error {e}")
                break
            time.sleep(args.delay)
        log(">>> CONSOLE CMD: stop")
        try:
            p.stdin.write("stop\n")
            p.stdin.flush()
        except Exception:
            pass
    try:
        p.wait(timeout=90)
    except Exception:
        log("!! stop timeout, killing")
        p.kill()
    t.join(timeout=3)
    log(f"=== EXIT CODE: {p.returncode} ===")
    logf.close()
    print("LOG:", logpath)
    print("BOOTED:", booted, "EXIT:", p.returncode)

if __name__ == "__main__":
    main()
