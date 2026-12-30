# -*- coding: utf-8 -*-
from pathlib import Path
root = Path(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE")
p = root / "PROJECTS/PhongCraft/src/main/java/vn/tntd/craft/CraftCatalog.java"
t = p.read_text(encoding="utf-8")
repl = {
    '"Cờ Tập Sự"': '"Trúc Mộc Tập Sự Kích"',
    '"Cờ Thanh Đồng"': '"Thanh Đồng Chiến Thương"',
    '"Cờ Ngũ Hành Sơn"': '"Ngũ Hành Sơn Chiến Kỳ"',
    '"Cờ Long Cung"': '"Đông Hải Long Kỳ"',
    '"Cờ Hỏa Diệm Sơn"': '"Hỏa Diệm Sơn Liệt Kỳ"',
    '"Cờ Thiên Đình"': '"Thiên Đình Hộ Pháp Kỳ"',
    '"Cờ Tây Thiên"': '"Tây Thiên Phật Quang Kích"',
    '"Cờ An Dương"': '"An Dương Thần Kích"',
}
for a, b in repl.items():
    print(a, t.count(a))
    t = t.replace(a, b)
p.write_text(t, encoding="utf-8")

# CraftStationGui preview slot uses actual crafted item so GUI shows 4 sockets + new lore
g = root / "PROJECTS/PhongCraft/src/main/java/vn/tntd/craft/CraftStationGui.java"
gt = g.read_text(encoding="utf-8", errors="ignore")
old = 'menu.getInventory().setItem(PREVIEW_SLOT, icon(def.icon == null ? Material.PAPER : def.icon,'
idx = gt.find(old)
print("preview found", idx)
if idx >= 0:
    # find end of statement line(s) up to ; after idx
    end = gt.find(";", idx)
    print(gt[idx:end+1][:800])
