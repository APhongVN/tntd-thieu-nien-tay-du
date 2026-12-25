import io, os, re
for p in [r"PROJECTS\PhongNpc\src\main\resources\config.yml", r"SERVER_PAPER\plugins\PhongNpc\config.yml", r"STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST\plugins\PhongNpc\config.yml"]:
    fp = os.path.join(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE", p)
    t = io.open(fp, encoding="utf-8").read()
    # set realm NPCs y=0 -> 142 (stand on platform surface top y=141)
    lines = t.splitlines(); out=[]; cur=None; realm=False
    for ln in lines:
        m = re.match(r"\s*-\s*id:\s*(\S+)", ln)
        if m:
            cur = m.group(1); realm = not cur.startswith("hub_")
        if realm and re.match(r"\s*y:\s*0\s*$", ln):
            ln = ln.replace("y: 0", "y: 142")
        out.append(ln)
    io.open(fp, "w", encoding="utf-8").write("\n".join(out) + "\n")
    print("realm npc y set 142", p)
