import io, os, re, shutil
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
bases = [os.path.join(root, "SERVER_PAPER"), os.path.join(root, "STAGING", "P23_3A_TESTCOPY_20261224", "SERVER_PAPER_TEST")]

# 1. Essentials: vi locale + currency Linh Thạch
for b in bases:
    p = os.path.join(b, "plugins", "Essentials", "config.yml")
    if not os.path.exists(p): continue
    t = io.open(p, encoding="utf-8").read()
    t = t.replace("#locale: en", "locale: vi", 1) if "locale: vi" not in t else t
    t = re.sub(r"(?m)^currency-symbol:.*$", "currency-symbol: 'Linh Thạch'", t)
    t = re.sub(r"(?m)^currency-symbol-suffix:.*$", "currency-symbol-suffix: true", t)
    io.open(p, "w", encoding="utf-8").write(t)
    print("essentials vi", b)

# 2. Quests: language vi-VN
for b in bases:
    p = os.path.join(b, "plugins", "Quests", "config.yml")
    if not os.path.exists(p): continue
    t = io.open(p, encoding="utf-8").read()
    t = re.sub(r"(?m)^language:.*$", "language: vi-VN", t)
    io.open(p, "w", encoding="utf-8").write(t)
    print("quests vi-VN", b)

# 3. Phong config comments Vietnamese (Economy, Boss, Core, Rpg, Skills)
def patch(rel, pairs, extra_fn=None):
    for b in bases:
        p = os.path.join(b, rel)
        if not os.path.exists(p): continue
        t = io.open(p, encoding="utf-8").read()
        for a, c in pairs:
            t = t.replace(a, c)
        if extra_fn:
            t = extra_fn(t)
        io.open(p, "w", encoding="utf-8").write(t)
    print("patched", rel)

patch(os.path.join("plugins","PhongEconomy","config.yml"), [
 ("# PhongEconomy 1.0.0 - cau hinh (A_PhongVN)", "# PhongEconomy 1.0.0 — cấu hình kinh tế (A_PhongVN)"),
 ("  # 3 nhiem vu ngay x 100 Linh Thach (API cho PhongWorld goi)", "  # 3 nhiệm vụ ngày × 100 Linh Thạch (API cho PhongWorld gọi)"),
 ("  # NPC thu mua nguyen lieu toi da 2000/nguoi/ngay", "  # NPC thu mua nguyên liệu tối đa 2000/người/ngày"),
 ("  # Ten hien thi -> material; gia mua (buy) phai > gia ban (sell) de khong the mua-ban kiem loi", "  # Tên hiển thị -> material; giá mua (buy) phải lớn hơn giá bán (sell) để không thể mua-bán vòng lặp kiếm lời"),
])
patch(os.path.join("plugins","PhongBoss","config.yml"), [
 ("# PhongBoss 1.0.0 - cau hinh (A_PhongVN)", "# PhongBoss 1.0.0 — cấu hình boss theo lịch (A_PhongVN)"),
 ("  # Gio server (24h)", "  # Giờ máy chủ (24h)"),
 ("  # Canh bao truoc (phut)", "  # Cảnh báo trước (phút)"),
 ("  # Boss bien mat sau bao nhieu phut", "  # Boss biến mất sau bao nhiêu phút"),
 ("  # Reset neu khong con nguoi choi trong arena (giay)", "  # Đặt lại nếu không còn người chơi trong đấu trường (giây)"),
 ("  # Thoi diem co dinh he so HP sau khi spawn (giay)", "  # Thời điểm cố định hệ số HP sau khi xuất hiện (giây)"),
 ("  # canh bao mat dat toi thieu 1.5 giay", "  # cảnh báo mặt đất tối thiểu 1.5 giây"),
 ("  # Tam roi arena", "  # Tầm rời đấu trường"),
 ("  # XP share cua pool 100", "  # Chia XP từ quỹ 100"),
 ("  # Tien share cua pool 2000-5000 (random)", "  # Chia tiền từ quỹ 2000–5000 (ngẫu nhiên)"),
 ("  # Vat pham", "  # Vật phẩm thưởng"),
])
# 4. server.properties motd main+copy; also ensure view/sim on main later (main backup exists, edit now)
for b in bases:
    p = os.path.join(b, "server.properties")
    t = io.open(p, encoding="utf-8").read()
    t = re.sub(r"(?m)^motd=.*$", "motd=&6&lTHIẾU NIÊN TÂY DU &8| &eA_PhongVN &7- Paper 1.21.11", t)
    io.open(p, "w", encoding="utf-8").write(t)
print("server motd vi")
