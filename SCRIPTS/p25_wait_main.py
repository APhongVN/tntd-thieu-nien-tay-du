# wait main boot then read log
import time, os, subprocess
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
logs = sorted([os.path.join(root, "SCRIPTS", "logs", f) for f in os.listdir(os.path.join(root, "SCRIPTS", "logs")) if "p25_main_check" in f])
p = logs[-1]
for i in range(40):
    try:
        txt = open(p, encoding="utf-8", errors="replace").read()
        if "Done (" in txt or "EXIT CODE" in txt:
            break
    except Exception:
        pass
    time.sleep(5)
print("log:", p, os.path.getsize(p))
