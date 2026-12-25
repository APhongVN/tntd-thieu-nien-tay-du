import io
p = r"SCRIPTS\p25_write_quests.py"
t = io.open(p, encoding="utf-8").read()
t = t.replace("lines.append(f\"        - TNTD_{rid}_{i-1} · Chuỗi {rname} — {offsets[i-2][2] if i>1 else ''}\")", "lines.append(f\"        - TNTD_{rid}_{i-1}\")")
io.open(p, "w", encoding="utf-8").write(t)
print("fixed requirements ids")
