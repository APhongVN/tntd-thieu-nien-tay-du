# -*- coding: utf-8 -*-
"""Đợt B/C config polish:
- Đồng bộ 24 phù chú Tây Du từ P27 -> P38 (sửa 4 tên tiếng Việt bị trùng với bộ 98).
- Làm sạch toàn bộ AuctionHouse/messages.yml (bỏ tiếng Anh, sửa chính tả, nút <=10 từ/dòng).
- Tắt AuthMe geoIpDatabase khi chưa cấu hình key (M080).
- Xóa &l khỏi TAB/messages.yml.
- Cập nhật MiniMOTD/main.conf chuẩn TNTD không A_PhongVN (M047).
- Bỏ A_PhongVN khỏi server.properties motd (M047).
"""
import os
import re
import shutil

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
P27 = os.path.join(ROOT, "STAGING", "P27_TEST_READY")
P38 = os.path.join(ROOT, "STAGING", "P38_SMOKE_TEST")

RENAME_DUPES = {
    "undying_grace": "<#F07BC2>Bất Tử Ân",
    "haste_steps": "<#5FC29B>Tật Phong",
    "thorns_custom": "<#E26D5C>Gai Phản Chấn",
    "cloud_jump": "<#5FC29B>Đằng Vân Nhảy",
}


def sync_24_enchants():
    d27 = os.path.join(P27, "plugins", "SuperEnchants", "enchants")
    d38 = os.path.join(P38, "plugins", "SuperEnchants", "enchants")
    copied = 0
    for fn in sorted(os.listdir(d27)):
        if not fn.endswith(".yml"):
            continue
        dst = os.path.join(d38, fn)
        src = os.path.join(d27, fn)
        eid = fn[:-4]
        if eid in RENAME_DUPES:
            txt = open(src, "r", encoding="utf-8").read()
            txt = re.sub(r'^display_name:.*$', f'display_name: "{RENAME_DUPES[eid]}"', txt, flags=re.M)
            open(src, "w", encoding="utf-8", newline="\n").write(txt)
            open(dst, "w", encoding="utf-8", newline="\n").write(txt)
            copied += 1
        elif not os.path.isfile(dst):
            shutil.copy2(src, dst)
            copied += 1
    print(f"Enchants synced: {copied} | P27={len(os.listdir(d27))} P38={len(os.listdir(d38))}")


def clean_ah_messages(base):
    fp = os.path.join(base, "plugins", "AuctionHouse", "messages.yml")
    if not os.path.isfile(fp):
        return
    t = open(fp, "r", encoding="utf-8").read()
    replacements = {
        "blacklist-success: '&aĐã thêm vat pham vao danh sach chan.'": "blacklist-success: '&aĐã thêm vật phẩm vào danh sách chặn.'",
        "summon: §6/ah summon:§f Summons the auction master npc or the item displays. Remove\n      them by punching them in creative mode while being op": "summon: '&6/ah summon: &7Triệu hồi NPC hoặc bảng đấu giá.'",
        "test: §6/ah test:§f Used to save the item from your main hand to the files": "test: '&6/ah test: &7Lưu vật phẩm đang cầm vào layout.yml.'",
        "bid: '&6/ah bid <giá> <số lượng>: &7Dđăng đấu giá vật phẩm đang cầm.'": "bid: '&6/ah bid <giá> <số lượng>: &7Đăng đấu giá vật phẩm đang cầm.'",
        "- '&6Chuột phải để nhảy trang · Chuột trái để sang trang'": "- '&6Trái: &7sang trang'\n    - '&6Phải: &7nhảy trang'",
        "- '&6Chuột phải để nhảy trang · Chuột trái để lùi trang'": "- '&6Trái: &7lùi trang'\n    - '&6Phải: &7nhảy trang'",
        "- '&7Tìm theo tên, loại hoặc phù chú'\n    - '&6Bộ lọc: %filter%'\n    - '&6Chuột phải để xóa bộ lọc'": "- '&7Tìm tên, loại, phù chú'\n    - '&6Lọc: &f%filter%'\n    - '&6Phải: &7xóa lọc'",
        "- '&7Dặt lại tùy chọn xem chợ (trừ lọc mua ngay)'": "- '&7Đặt lại bộ lọc chợ'",
        "- '&a► Giá cao nhất · &7Giá thấp nhất · Kết thúc sớm · Theo tên'": "- '&a▸ Giá cao nhất'\n    - '&7Giá thấp nhất · Sắp hết · Tên'",
        "- '&7Giá cao nhất · &a► Giá thấp nhất &7· Kết thúc sớm · Theo tên'": "- '&7Giá cao nhất'\n    - '&a▸ Giá thấp nhất'\n    - '&7Sắp hết · Tên'",
        "- '&7Giá cao nhất · Giá thấp nhất · &a► Kết thúc sớm &7· Theo tên'": "- '&7Giá cao nhất · Giá thấp nhất'\n    - '&a▸ Sắp hết'\n    - '&7Tên A-Z'",
        "- '&7Giá cao nhất · Giá thấp nhất · Kết thúc sớm · &a► Tên A-Z'": "- '&7Giá cao nhất · Giá thấp nhất'\n    - '&7Sắp hết'\n    - '&a▸ Tên A-Z'",
        "lore: ' &n§b► Show All &n§7 BIN Only &n§7 Auctions Only &n &n§eRight-Click to\n      go backwards! &n§aClick to switch filter!'": "lore:\n    - '&b▸ Tất cả'\n    - '&7Chỉ mua ngay · Chỉ đấu giá'\n    - '&eTrái/Phải: &7đổi bộ lọc'",
        "lore: ' &n§7 Show All &n§b► BIN Only &n§7 Auctions Only &n &n§eRight-Click to\n      go backwards! &n§aClick to switch filter!'": "lore:\n    - '&7Tất cả'\n    - '&b▸ Chỉ mua ngay'\n    - '&7Chỉ đấu giá'\n    - '&eTrái/Phải: &7đổi bộ lọc'",
        "lore: ' &n§7 Show All &n§7 BIN Only &n§b► Auctions Only &n &n§eRight-Click to\n      go backwards! &n§aClick to switch filter!'": "lore:\n    - '&7Tất cả · Chỉ mua ngay'\n    - '&b▸ Chỉ đấu giá'\n    - '&eTrái/Phải: &7đổi bộ lọc'",
        "lore: ' &n§b► All Auctions &n§7 Sold Items &n§7 Expired Items &n§7 Active Auctions\n      &n &n§eRight-Click to go backwards! &n§aClick to switch sort!'": "lore:\n    - '&b▸ Tất cả tin'\n    - '&7Đã bán · Hết hạn · Đang bán'\n    - '&eTrái/Phải: &7đổi mục'",
        "lore: ' &n§7 All Auctions &n§b► Sold Items &n§7 Expired Items &n§7 Active Auctions\n      &n &n§eRight-Click to go backwards! &n§aClick to switch sort!'": "lore:\n    - '&7Tất cả tin'\n    - '&b▸ Đã bán'\n    - '&7Hết hạn · Đang bán'\n    - '&eTrái/Phải: &7đổi mục'",
        "lore: ' &n§7 All Auctions &n§7 Sold Items &n§b► Expired Items &n§7 Active Auctions\n      &n &n§eRight-Click to go backwards! &n§aClick to switch sort!'": "lore:\n    - '&7Tất cả tin · Đã bán'\n    - '&b▸ Hết hạn'\n    - '&7Đang bán'\n    - '&eTrái/Phải: &7đổi mục'",
        "lore: ' &n§7 All Auctions &n§7 Sold Items &n§7 Expired Items &n§b► Active Auctions\n      &n &n§eRight-Click to go backwards! &n§aClick to switch sort!'": "lore:\n    - '&7Tất cả · Đã bán · Hết hạn'\n    - '&b▸ Đang bán'\n    - '&eTrái/Phải: &7đổi mục'",
        "name: '&7Dang tải...'": "name: '&7Đang tải...'",
        "own-auction: '&7Dây là vật phẩm của chính bạn'": "own-auction: '&7Đây là vật phẩm của chính bạn'",
        "lore: ' &n§7New Bid: %price% &n &n§cCannot afford bid!'": "lore:\n    - '&7Giá mới: %price%'\n    - '&cKhông đủ Linh Thạch!'",
        "lore: ' &n§7New bid: %price% &n &n§aThis is your own auction!'": "lore:\n    - '&7Giá mới: %price%'\n    - '&aĐây là tin của bạn!'",
        "bid: '§8------------------ &n§7Bid: %price% &n§7By: %player% &n§b%time% ago'": "bid: '&8──────────── &n&7Giá: %price% &n&7Người: %player% &n&b%time% trước'",
        "more: §8------------------ &n§7...%amount% more": "more: '&8──────────── &n&7...thêm %amount% lượt'",
    }
    for old, new in replacements.items():
        t = t.replace(old, new)
    open(fp, "w", encoding="utf-8", newline="\n").write(t)
    print(os.path.basename(base), "AH messages cleaned")


def clean_misc(base):
    tag = os.path.basename(base)
    # 1. TAB messages: strip &l
    tm = os.path.join(base, "plugins", "TAB", "messages.yml")
    if os.path.isfile(tm):
        t = open(tm, "r", encoding="utf-8").read()
        t = t.replace("&l", "").replace("&L", "").replace("§l", "").replace("§L", "")
        open(tm, "w", encoding="utf-8", newline="\n").write(t)
        print(tag, "TAB messages stripped bold")

    # 2. AuthMe GeoIP off when no keys
    am = os.path.join(base, "plugins", "AuthMe", "config.yml")
    if os.path.isfile(am):
        t = open(am, "r", encoding="utf-8").read()
        t = re.sub(r"(geoIpDatabase:\s*\n(?:\s*#.*\n)*\s*enabled:\s*)true", r"\1false", t)
        open(am, "w", encoding="utf-8", newline="\n").write(t)
        print(tag, "AuthMe GeoIP disabled")

    # 3. MiniMOTD branding
    mm = os.path.join(base, "plugins", "MiniMOTD", "main.conf")
    if os.path.isfile(mm):
        t = open(mm, "r", encoding="utf-8").read()
        new_motds = '''motds=[
    {
        line1="      <gradient:#FACC15:#F97316>✦ THIẾU NIÊN TÂY DU ✦</gradient> <dark_gray>[<aqua>1.21.11</aqua>]"
        line2="  <color:#C084FC>30 Tướng</color> <dark_gray>·</dark_gray> <color:#38BDF8>Ngũ Cõi</color> <dark_gray>·</dark_gray> <color:#34D399>122 Phù Chú</color> <dark_gray>·</dark_gray> <gray>Đang mở: <green><online_players></green>"
        icon=random
    },
    {
        line1="      <gradient:#38BDF8:#C084FC>❖ ĐẠI SẢNH TÂY DU ❖</gradient> <dark_gray>[<yellow>Công Bằng</yellow>]"
        line2="   <gray>Phi-P2W · Săn Boss Ngũ Cõi · Chúc đạo hữu vui vẻ!"
        icon=random
    }
]'''
        t = re.sub(r"motds=\[.*?^\]", new_motds, t, flags=re.S | re.M)
        open(mm, "w", encoding="utf-8", newline="\n").write(t)
        print(tag, "MiniMOTD branded")

    # 4. server.properties motd remove A_PhongVN
    sp = os.path.join(base, "server.properties")
    if os.path.isfile(sp):
        t = open(sp, "r", encoding="utf-8").read()
        new_motd = "motd=\u00a76✦ Thiếu Niên Tây Du \u00a78| \u00a7bPaper 1.21.11 \u00a78· \u00a7a30 Tướng · Ngũ Cõi"
        t = re.sub(r"^motd=.*$", lambda m: new_motd, t, flags=re.M)
        open(sp, "w", encoding="utf-8", newline="\n").write(t)
        print(tag, "server.properties motd updated")


def main():
    sync_24_enchants()
    for base in (P38, P27):
        if os.path.isdir(base):
            clean_ah_messages(base)
            clean_misc(base)


if __name__ == "__main__":
    main()
