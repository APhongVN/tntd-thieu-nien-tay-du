import io, os
for base in [r"SERVER_PAPER\plugins\PhongNpc\config.yml", r"STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST\plugins\PhongNpc\config.yml", r"PROJECTS\PhongNpc\src\main\resources\config.yml"]:
    p = os.path.join(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE", base)
    if not os.path.exists(p): continue
    t = io.open(p, encoding="utf-8").read()
    lines = t.splitlines(); out = []; cur = None
    for ln in lines:
        m = __import__("re").match(r"\s*-\s*id:\s*(\S+)", ln)
        if m: cur = m.group(1)
        if cur and cur.startswith("hub_") and __import__("re").match(r"\s*y:\s*0\s*$", ln):
            ln = ln.replace("y: 0", "y: 142")
        out.append(ln)
    t = "\n".join(out) + "\n"
    for a, b in [("    x: 9\n    y: 142\n    z: 0", "    x: 4\n    y: 142\n    z: 0"),
                 ("    x: -9\n    y: 142\n    z: 0", "    x: -4\n    y: 142\n    z: 0"),
                 ("    x: 0\n    y: 142\n    z: 9", "    x: 0\n    y: 142\n    z: 4"),
                 ("    x: 0\n    y: 142\n    z: -9", "    x: 0\n    y: 142\n    z: -4"),
                 ("    x: 7\n    y: 142\n    z: 7", "    x: 4\n    y: 142\n    z: 4"),
                 ("    x: -7\n    y: 142\n    z: 7", "    x: -4\n    y: 142\n    z: 4"),
                 ("    x: 7\n    y: 142\n    z: -7", "    x: 4\n    y: 142\n    z: -4"),
                 ("    x: -7\n    y: 142\n    z: -7", "    x: -4\n    y: 142\n    z: -4")]:
        t = t.replace(a, b)
    io.open(p, "w", encoding="utf-8").write(t)
    print("npc pos patched", base)
