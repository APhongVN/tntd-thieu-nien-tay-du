# -*- coding: utf-8 -*-
from pathlib import Path
root = Path(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE")
dir = root / "STAGING/P38_SMOKE_TEST/plugins/SuperEnchants/enchants"
for stem, extra in {
    "hanhphuc": ["<gray>Tự hồi 2% HP mỗi 3 giây khi mặc giáp (cấp cao mạnh hơn hồi máu thường)."],
    "chopnhoang": ["<gray>Mỗi đòn có tỉ lệ chí mạng kèm tia sét nhỏ; cấp càng cao càng bạo."],
    "trauthanh": ["<gray>Giảm sát thương nhận, tăng máu tối đa và kháng đẩy lùi cực mạnh."],
    "tuyquyencuong": ["<gray>Liên kích hút sinh lực; cấp VI mạnh hơn hẳn Túy Quyền cơ bản."],
    "tuyquyenthan": ["<gray>Bùng nổ sóng kiếm và choáng diện rộng — tuyệt kỹ cao nhất hệ Túy Quyền."],
}.items():
    f = dir / f"{stem}.yml"
    if f.exists():
        t = f.read_text(encoding="utf-8", errors="ignore")
        if extra[0] not in t:
            idx = t.find("description:")
            if idx >= 0:
                nl = t.find("\n", idx)
                t = t[:nl+1] + "  - '" + extra[0] + "'\n" + t[nl+1:]
                f.write_text(t, encoding="utf-8")
                print("desc added", stem)
    else:
        print("missing super enchant", stem)
print("done")
