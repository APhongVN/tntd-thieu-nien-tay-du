import os, re
p = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\SCRIPTS\p25_write_quests.py"
t = open(p, encoding="utf-8").read()
t = t.replace("f\"            - 'world {x} 142 {z}'\"", "f\"            - 'world {x} {y} {z}'\"")
t = t.replace("for i, (dx, dz, locname) in enumerate(offsets, start=1):", "for i, (dx, dz, locname) in enumerate(offsets, start=1):\n        y = 43 if rid == 'HoaQuaSon' else (65 if rid == 'LongCung' else (47 if rid == 'DiaPhu' else (79 if rid == 'ThienDinh' else 50)))")
# dailies: replace hardcoded y with actual ground y
t = t.replace('"world 0 142 0", 15, "Quảng trường Trung Tâm"', '"world 0 143 0", 15, "Quảng trường Trung Tâm"')
t = t.replace('"world -600 142 -600", 15, "Cổng Hoa Quả Sơn"', '"world -600 44 -600", 15, "Cổng Hoa Quả Sơn"')
t = t.replace('"world 600 142 -600", 15, "Cổng Long Cung"', '"world 600 66 -600", 15, "Cổng Long Cung"')
open(p, "w", encoding="utf-8").write(t)
print("patched y")
