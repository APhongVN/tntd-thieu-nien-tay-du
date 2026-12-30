# -*- coding: utf-8 -*-
import json
from pathlib import Path
root = Path(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE")
t = (root / "P46_CHECKLIST_PLAYTEST.html").read_text(encoding="utf-8", errors="ignore")
dec = json.JSONDecoder()
data = []
pos = 0
while True:
    i = t.find('{"id": "M', pos)
    if i < 0: break
    try:
        obj, end = dec.raw_decode(t[i:])
        if isinstance(obj, dict) and "id" in obj:
            data.append(obj)
        pos = i + end
    except Exception:
        pos = i + 1
print("count", len(data))
ids = [x["id"] for x in data]
print(ids[:5], ids[-5:])
(root / "SCRIPTS" / "_p46_criteria.json").write_text(json.dumps(data, ensure_ascii=False, indent=1), encoding="utf-8")
state = json.loads((root / "P46_PLAYTEST_STATE_A_PhongVN.json").read_text(encoding="utf-8"))
with open(root / "SCRIPTS" / "_p47_failed_criteria.txt", "w", encoding="utf-8") as f:
    for c in data:
        st = state["status"].get(c["id"])
        if st != "pass":
            f.write("===== " + c["id"] + " " + str(st) + "\n")
            f.write("TEXT: " + str(c.get("text")) + "\n")
            f.write("DETAIL: " + str(c.get("detail")) + "\n")
            f.write("CMDS: " + str(c.get("cmds")) + "\n")
            note = state["notes"].get(c["id"])
            if note:
                f.write("NOTE: " + note + "\n")
