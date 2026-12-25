# rewrite quest names to start with ID so /quests take <id> and requirements work, keeping Vietnamese names
import io, os, re
p = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\SCRIPTS\p25_write_quests.py"
t = io.open(p, encoding="utf-8").read()
t = t.replace("lines.append(f\"    name: 'Chuỗi {rname} — {locname}'\")", "lines.append(f\"    name: '{questId} · Chuỗi {rname} — {locname}'\")")
t = t.replace("lines.append(f\"        - TNTD_{rid}_{i-1}\")", "lines.append(f\"        - TNTD_{rid}_{i-1} · Chuỗi {rname} — {offsets[i-2][2] if i>1 else ''}\")")
t = t.replace("lines.append(f\"    name: '{name}'\")", "lines.append(f\"    name: '{qid2} · {name}'\")")
io.open(p, "w", encoding="utf-8").write(t)
print("patched quests script")
