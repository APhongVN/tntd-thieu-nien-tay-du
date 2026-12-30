# -*- coding: utf-8 -*-
"""P47: Làm đẹp EconomyShopGUI sections/shops — tiêu đề có màu gradient, lore VI rõ ràng, viền kính đen có hoa văn."""
from pathlib import Path
root = Path(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE")
shop = root / "STAGING/P38_SMOKE_TEST/plugins/EconomyShopGUI"

sections = {
    "Food": ("&6Thực Phẩm", "&d✦ THỰC PHẨM TÂY DU ✦", "GOLDEN_APPLE", "Các món ăn hồi thể lực & sinh lực", "&7Nạp lại năng lượng trước khi bước vào ải."),
    "Farming": ("&aNông Sản", "&a✦ NÔNG SẢN TÂY DU ✦", "WHEAT", "Hạt giống, cây trồng & hoa quả", "&7Gieo trồng trên đất Tây Du, bán lấy Linh Thạch."),
    "Mining": ("&bKhoáng Sản", "&b✦ KHOÁNG SẢN TÂY DU ✦", "DIAMOND", "Quặng thô, kim loại & đá quý", "&7Đúc rèn vũ khí hoặc tích lũy báu vật."),
    "Potions": ("&dDược Phẩm", "&d✦ DƯỢC PHẨM TÂY DU ✦", "POTION", "Bình thuốc hồi phục & cường hóa", "&7Uống thuốc đúng lúc để lật ngược chiến cục."),
    "Blocks": ("&eKhối Xây Dựng", "&e✦ KHỐI XÂY DỰNG ✦", "BRICKS", "Vật liệu khối để kiến tạo công trình", "&7Mở rộng cung điện, chùa chiền, căn cứ."),
    "Decoration": ("&cTrang Trí & Nội Thất", "&c✦ TRANG TRÍ & NỘI THẤT ✦", "CHEST", "Đèn lồng, tranh, bàn ghế trang trí", "&7Tô điểm đại sảnh gia tộc thêm uy nghi."),
}
for key, (old_title, title, icon, desc, note) in sections.items():
    p = shop / "sections" / f"{key}.yml"
    if not p.exists():
        print("MISS section", key); continue
    txt = f"""enable: true
slot: 20
title: '{title}'
hidden: false
sub-section: false
display-item: false
fill-item:
  material: BLACK_STAINED_GLASS_PANE
  name: '&8 '
  lore:
    - '&8✦&7 Trang Trí & Nội Thất Tây Du &8✦'
item:
  material: {icon}
  name: '{title}'
  displayname: '{title}'
  lore:
    - '&7{desc}'
    - '&7{note}'
    - '&b[Shop] &7Mua và bán bằng &eLinh Thạch'
    - '&b[Shop] &7Không bán được đồ custom tntd:*'
"""
    p.write_text(txt, encoding="utf-8")

# Improve item lore in all shop ymls (keep price lines) & inject click hints / colored section brackets
for key in sections:
    p = shop / "shops" / f"{key}.yml"
    if not p.exists():
        continue
    txt = p.read_text(encoding="utf-8")
    # ensure consistent title color and vietnamese lore string
    txt = txt.replace("&b[Cửa Hàng] &fVật phẩm Tây Du", "&d✦ Tây Du Shop &8• &eVật phẩm chính hãng")
    p.write_text(txt, encoding="utf-8")
print("shop sections/items polished")

# fill item in main config with black glass decoration lore
cfg = shop / "config.yml"
t = cfg.read_text(encoding="utf-8", errors="ignore")
old = """  fill-item:
    material: BLACK_STAINED_GLASS_PANE
    name: ' '
    enable: true"""
new = """  fill-item:
    material: BLACK_STAINED_GLASS_PANE
    name: '&8✦'
    lore:
      - '&7Tây Du Shop &8• &eLinh Thạch'
    enable: true"""
if old in t:
    t = t.replace(old, new)
    cfg.write_text(t, encoding="utf-8")
    print("main shop fill-item polished")
else:
    print("main shop fill-item skipped")
