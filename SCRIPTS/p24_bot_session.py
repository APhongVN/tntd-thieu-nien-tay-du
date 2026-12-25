#!/usr/bin/env python3
"""p24_bot_session.py - Start copy Paper, wait for Done, run steps (console commands / node bots), then stop."""
import argparse, json, os, subprocess, sys, threading, time, datetime

JAVA25 = r"C:\Program Files\Java\jdk-25.0.4\bin\java.exe"
ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
LOGDIR = os.path.join(ROOT, "SCRIPTS", "logs")
CLIENTDIR = os.path.join(ROOT, "STAGING", "P23_3A_TESTCLIENT_20261224")

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--srv", required=True)
    ap.add_argument("--tag", required=True)
    ap.add_argument("--steps-json", default="")
    ap.add_argument("--steps-file", default="")
    ap.add_argument("--boot-timeout", type=int, default=180)
    args = ap.parse_args()
    if args.steps_file:
        with open(args.steps_file, "r", encoding="utf-8-sig") as f:
            steps = json.load(f)
    else:
        steps = json.loads(args.steps_json)

    os.makedirs(LOGDIR, exist_ok=True)
    stamp = datetime.datetime.now().strftime("%Y%m%d-%H%M%S")
    logpath = os.path.join(LOGDIR, f"p24_{args.tag}_{stamp}.log")
    logf = open(logpath, "w", encoding="utf-8", errors="replace")
    lock = threading.Lock()

    def log(line):
        with lock:
            logf.write(line + "\n")
            logf.flush()

    paper = next((f for f in os.listdir(args.srv) if f.startswith("paper-") and f.endswith(".jar")), None)
    if not paper:
        log("!! paper jar not found")
        sys.exit(2)
    cmd = [JAVA25, "-Xms2G", "-Xmx4G", "-XX:+UseG1GC", "-jar", paper, "nogui"]
    p = subprocess.Popen(cmd, cwd=args.srv, stdin=subprocess.PIPE, stdout=subprocess.PIPE,
                         stderr=subprocess.STDOUT, bufsize=1, text=True, encoding="utf-8", errors="replace")
    done_ev = threading.Event()
    bg_procs = []

    def reader():
        try:
            for line in p.stdout:
                line = line.rstrip("\r\n")
                log(line)
                if "Done (" in line and "For help" in line:
                    done_ev.set()
        except Exception as e:
            log(f"!! reader error {e}")

    threading.Thread(target=reader, daemon=True).start()
    booted = done_ev.wait(args.boot_timeout)
    if not booted:
        log(f"!! NOT BOOTED in {args.boot_timeout}s")
    else:
        time.sleep(2.0)
        for st in steps:
            kind = st.get("type")
            if kind == "cmd":
                c = st["cmd"]
                log(f">>> CONSOLE CMD: {c}")
                p.stdin.write(c + "\n")
                p.stdin.flush()
                time.sleep(st.get("wait", 1.2))
            elif kind == "bot_bg":
                script = os.path.join(CLIENTDIR, st["script"])
                outfile = os.path.join(CLIENTDIR, st["out"])
                log(f">>> BOT_BG START {st['script']} -> {st['out']}")
                proc = subprocess.Popen(["node", script] + st.get("args", []) + [outfile],
                                        cwd=CLIENTDIR, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                                        text=True, encoding="utf-8", errors="replace")
                bg_procs.append((st["script"], proc))
                time.sleep(st.get("wait", 1.0))
            elif kind == "join":
                for name, proc in list(bg_procs):
                    try:
                        out, _ = proc.communicate(timeout=st.get("timeout", 90))
                        log(f">>> BOT_BG DONE {name} rc={proc.returncode}")
                        if out:
                            for l in out.splitlines()[-40:]:
                                log("  [bot] " + l)
                    except Exception as e:
                        proc.kill()
                        log(f"!! BOT_BG JOIN ERROR {name}: {e}")
                    bg_procs.remove((name, proc))
                time.sleep(st.get("wait", 1.0))
            elif kind == "killpaper":
                # Forced-kill the Paper java process (simulate crash) to test persistence
                log(">>> FORCE KILL PAPER JAVA")
                subprocess.run(["powershell", "-NoProfile", "-Command",
                                "Get-CimInstance Win32_Process -Filter \"Name='java.exe'\" | Where-Object { $_.CommandLine -match 'paper' } | ForEach-Object { Stop-Process -Id $_.ProcessId -Force }"],
                               capture_output=True)
                time.sleep(st.get("wait", 3.0))
            elif kind == "bot":
                script = os.path.join(CLIENTDIR, st["script"])
                outfile = os.path.join(CLIENTDIR, st["out"])
                log(f">>> BOT START {st['script']} -> {st['out']}")
                try:
                    r = subprocess.run(["node", script] + st.get("args", []) + [outfile],
                                       cwd=CLIENTDIR, capture_output=True, text=True,
                                       encoding="utf-8", errors="replace", timeout=st.get("timeout", 90))
                    log(f">>> BOT DONE rc={r.returncode}")
                    if r.stdout:
                        for l in r.stdout.splitlines()[-60:]:
                            log("  [bot] " + l)
                    if r.stderr:
                        for l in r.stderr.splitlines()[-10:]:
                            log("  [bot-err] " + l)
                except Exception as e:
                    log(f"!! BOT ERROR {e}")
                time.sleep(st.get("wait", 1.0))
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
    log(f"=== EXIT CODE: {p.returncode} ===")
    logf.close()
    print("LOG:", logpath)
    print("BOOTED:", booted, "EXIT:", p.returncode)

if __name__ == "__main__":
    main()
