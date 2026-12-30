# -*- coding: utf-8 -*-
from pathlib import Path
import re
dir = Path(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\STAGING\P38_SMOKE_TEST\plugins\SuperEnchants\enchants")
weak = []
for f in sorted(dir.glob("*.yml")):
    t = f.read_text(encoding="utf-8", errors="ignore")
    m = re.search(r"description:\s*\n((?:\s+-.*\n?)*)", t)
    desc = (m.group(1).strip() if m else "")
    name_m = re.search(r'display_name:\s*"?([^"\n]+)', t)
    if len(re.sub(r'<[^>]+>', '', desc)) < 18:
        weak.append((f.stem, name_m.group(1) if name_m else "", desc[:80].replace("\n", " ")))
print("total", len(list(dir.glob("*.yml"))), "weak", len(weak))
for w in weak[:40]: print(w)
