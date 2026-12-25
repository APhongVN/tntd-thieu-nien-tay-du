p = r"SERVER_PAPER\build\javac_guard2.txt"
out = r"SERVER_PAPER\build\javac_guard3.txt"
lines = open(p, encoding="utf-8").read().splitlines()
res = []
for ln in lines:
    if ln.strip() == "-cp":
        res.append(ln)
    elif ln.startswith('"C:/Users/ASUS/Desktop/TNTD_WORKSPACE/SERVER_PAPER/phong/libs/paper-api.jar') and ln.endswith('"'):
        base = ln[:-1]
        res.append(base + ";C:/Users/ASUS/Desktop/TNTD_WORKSPACE/SERVER_PAPER/plugins/grimac-bukkit-2.3.75-71a1e59.jar\"")
    else:
        res.append(ln)
res.append('"C:/Users/ASUS/Desktop/TNTD_WORKSPACE/SERVER_PAPER/src/main/java/vn/tntd/guard/GrimFlagListener.java"')
open(out, "w", encoding="utf-8").write("\n".join(res) + "\n")
print("wrote", out, "lines", len(res))
