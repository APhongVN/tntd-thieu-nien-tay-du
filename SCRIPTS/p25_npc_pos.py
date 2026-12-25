import os, io, re
for base in [r"SERVER_PAPER\plugins\PhongNpc\config.yml", r"STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST\plugins\PhongNpc\config.yml", r"PROJECTS\PhongNpc\src\main\resources\config.yml"]:
    p = os.path.join(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE", base)
    if not os.path.exists(p): continue
    t = io.open(p, encoding="utf-8").read()
    # hub NPCs explicit y 142: replace y: 0 only for hub_x entries using simple line loop
    lines = t.splitlines()
    out = []
    cur_id = None
    for ln in lines:
        m = re.match(r"\s*-\s*id:\s*(\S+)", ln)
        if m: cur_id = m.group(1)
        if cur_id and cur_id.startswith("hub_") and re.match(r"\s*y:\s*0\s*$", ln):
            ln = ln.replace("y: 0", "y: 142")
        out.append(ln)
    t = "\n".join(out) + "\n"
    # hub positions tight around spawn
    t = t.replace("    x: 9\n    y: 142\n    z: 0", "    x: 4\n    y: 142\n    z: 0")
    t = t.replace("    x: -9\n    y: 142\n    z: 0", "    x: -4\n    y: 142\n    z: 0")
    t = t.replace("    x: 0\n    y: 142\n    z: 9", "    x: 0\n    y: 142\n    z: 4")
    t = t.replace("    x: 0\n    y: 142\n    z: -9", "    x: 0\n    y: 142\n    z: -4")
    t = t.replace("    x: 7\n    y: 142\n    z: 7", "    x: 4\n    y: 142\n    z: 4")
    t = t.replace("    x: -7\n    y: 142\n    z: 7", "    x: -4\n    y: 142\n    z: 4")
    t = t.replace("    x: 7\n    y: 142\n    z: -7", "    x: 4\n    y: 142\n    z: -4")
    t = t.replace("    x: -7\n    y: 142\n    z: -7", "    x: -4\n    y: 142\n    z: -4")
    io.open(p, "w", encoding="utf-8").write(t)
    print("patched npc config", base)
    # print hub positions
    for ln in out:
        if 'x:' in ln or 'z:' in ln or 'id:' in ln:
            pass
