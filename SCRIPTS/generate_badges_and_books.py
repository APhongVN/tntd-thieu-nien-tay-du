# -*- coding: utf-8 -*-
"""Sinh bộ pixel-art Rank Badges (font + 16x16 icons) và 10 icon sách phù chú nhiều màu cho tntd_pack."""
import csv
import json
import os
from PIL import Image, ImageDraw

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
PACK = os.path.join(ROOT, "RESOURCEPACKS", "tntd_pack", "assets", "tntd")
TEX_ITEM = os.path.join(PACK, "textures", "item")
TEX_GUI = os.path.join(PACK, "textures", "gui")
MODELS_ITEM = os.path.join(PACK, "models", "item")
ITEMS_DIR = os.path.join(PACK, "items")
FONT_DIR = os.path.join(PACK, "font")
LEDGER = os.path.join(ROOT, "DOCUMENTATION", "ASSET_LICENSE_LEDGER.csv")

# Bitmap pixel font 4x5 sắc nét (uppercase ASCII) cho badge giống ảnh mẫu
FONT_4X5 = {
    "A": ["0110", "1001", "1111", "1001", "1001"],
    "B": ["1110", "1001", "1110", "1001", "1110"],
    "C": ["0111", "1000", "1000", "1000", "0111"],
    "D": ["1110", "1001", "1001", "1001", "1110"],
    "E": ["1111", "1000", "1110", "1000", "1111"],
    "F": ["1111", "1000", "1110", "1000", "1000"],
    "G": ["0111", "1000", "1011", "1001", "0111"],
    "H": ["1001", "1001", "1111", "1001", "1001"],
    "I": ["111", "010", "010", "010", "111"],
    "K": ["1001", "1010", "1100", "1010", "1001"],
    "L": ["1000", "1000", "1000", "1000", "1111"],
    "M": ["10001", "11011", "10101", "10001", "10001"],
    "N": ["1001", "1101", "1111", "1011", "1001"],
    "O": ["0110", "1001", "1001", "1001", "0110"],
    "P": ["1110", "1001", "1110", "1000", "1000"],
    "R": ["1110", "1001", "1110", "1010", "1001"],
    "S": ["0111", "1000", "0110", "0001", "1110"],
    "T": ["11111", "00100", "00100", "00100", "00100"],
    "U": ["1001", "1001", "1001", "1001", "0110"],
    "V": ["10001", "10001", "10001", "01010", "00100"],
    "W": ["10001", "10001", "10101", "11011", "10001"],
    "X": ["1001", "1001", "0110", "1001", "1001"],
    "Y": ["10001", "01010", "00100", "00100", "00100"],
    " ": ["00", "00", "00", "00", "00"],
}

# Small pixel icons 7x7 cho bên trái pill badge
ICONS = {
    "crown": [
        "0001000",
        "1001001",
        "1101011",
        "1111111",
        "1111111",
        "0111110",
        "0000000",
    ],
    "star": [
        "0001000",
        "0011100",
        "1111111",
        "0111110",
        "0110110",
        "1100011",
        "0000000",
    ],
    "shield": [
        "1111111",
        "1111111",
        "1111111",
        "1111111",
        "0111110",
        "0011100",
        "0001000",
    ],
    "heart": [
        "0110110",
        "1111111",
        "1111111",
        "1111111",
        "0111110",
        "0011100",
        "0001000",
    ],
    "gem": [
        "0011100",
        "0111110",
        "1111111",
        "1111111",
        "0111110",
        "0011100",
        "0001000",
    ],
    "sprout": [
        "0110011",
        "1111111",
        "0111110",
        "0001000",
        "0001000",
        "0011100",
        "0111110",
    ],
    "flame": [
        "0001000",
        "0011100",
        "0111110",
        "1110111",
        "1110111",
        "0111110",
        "0011100",
    ],
    "drop": [
        "0001000",
        "0011100",
        "0111110",
        "1111111",
        "1111111",
        "0111110",
        "0011100",
    ],
    "mountain": [
        "0001000",
        "0011100",
        "0111110",
        "1111111",
        "1111111",
        "1111111",
        "0000000",
    ],
    "bolt": [
        "0011110",
        "0111000",
        "1111110",
        "0011100",
        "0111000",
        "1100000",
        "1000000",
    ],
}


def hex_rgb(h, a=255):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


def lerp_rgb(c1, c2, t):
    return tuple(int(c1[i] + (c2[i] - c1[i]) * t) for i in range(3)) + (255,)


def brighten(c, factor):
    return (
        min(255, max(0, int(c[0] * factor))),
        min(255, max(0, int(c[1] * factor))),
        min(255, max(0, int(c[2] * factor))),
        255,
    )


def draw_bitmap_text(img, text, x0, y0, fg, shadow):
    px = img.load()
    x = x0
    for ch in text.upper():
        pat = FONT_4X5.get(ch, FONT_4X5[" "])
        w = len(pat[0])
        for ry, row in enumerate(pat):
            for rx, bit in enumerate(row):
                if bit == "1":
                    if 0 <= x + rx + 1 < img.width and 0 <= y0 + ry + 1 < img.height:
                        px[x + rx + 1, y0 + ry + 1] = shadow
        for ry, row in enumerate(pat):
            for rx, bit in enumerate(row):
                if bit == "1":
                    if 0 <= x + rx < img.width and 0 <= y0 + ry < img.height:
                        px[x + rx, y0 + ry] = fg
        x += w + 1


def draw_icon(img, icon_key, x0, y0, fg, highlight, shadow):
    px = img.load()
    pat = ICONS.get(icon_key, ICONS["gem"])
    for ry, row in enumerate(pat):
        for rx, bit in enumerate(row):
            if bit == "1":
                if 0 <= x0 + rx + 1 < img.width and 0 <= y0 + ry + 1 < img.height:
                    px[x0 + rx + 1, y0 + ry + 1] = shadow
    for ry, row in enumerate(pat):
        for rx, bit in enumerate(row):
            if bit == "1":
                col = highlight if ry <= 1 else fg
                if 0 <= x0 + rx < img.width and 0 <= y0 + ry < img.height:
                    px[x0 + rx, y0 + ry] = col


def render_pill_badge(label, icon_key, c_left, c_right, border_hex, icon_hex, w=64, h=14):
    """Vẽ huy hiệu viên thuốc pixel-art sắc nét (giống image.png & TAB Bến Phà)."""
    img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    px = img.load()
    cl = hex_rgb(c_left)
    cr = hex_rgb(c_right)
    bcol = hex_rgb(border_hex)
    dark_out = (14, 10, 20, 255)
    icon_c = hex_rgb(icon_hex)
    icon_hi = brighten(icon_c, 1.35)

    # Bo góc kiểu pixel-art: bỏ 2px ở góc ngoài cùng
    for y in range(h):
        for x in range(w):
            corner = (x == 0 and (y <= 1 or y >= h - 2)) or (x == w - 1 and (y <= 1 or y >= h - 2))
            if corner:
                continue
            outer = (x == 0 or x == w - 1 or y == 0 or y == h - 1
                     or (x == 1 and (y == 1 or y == h - 2))
                     or (x == w - 2 and (y == 1 or y == h - 2)))
            if outer:
                px[x, y] = dark_out
                continue
            inner_border = (x == 1 or x == w - 2 or y == 1 or y == h - 2)
            if inner_border:
                t = x / max(1, w - 1)
                px[x, y] = brighten(bcol, 1.15 if y == 1 else (0.72 if y == h - 2 else 0.95))
                continue
            t = (x - 2) / max(1, w - 5)
            base = lerp_rgb(cl, cr, t)
            # Highlight trên cùng, bóng dưới cùng
            if y == 2:
                base = brighten(base, 1.28)
            elif y == h - 3:
                base = brighten(base, 0.72)
            elif y == 3:
                base = brighten(base, 1.10)
            # Hộp nền icon bên trái
            if 2 <= x <= 12:
                base = brighten(lerp_rgb(dark_out, cl, 0.35), 1.0)
                if x == 12:
                    base = brighten(bcol, 0.85)
            px[x, y] = base

    draw_icon(img, icon_key, 4, 4, icon_c, icon_hi, (18, 12, 24, 220))

    # Căn giữa chữ trong vùng [14..w-3]
    text_w = sum(len(FONT_4X5.get(c, FONT_4X5[" "])[0]) + 1 for c in label.upper()) - 1
    area_start = 14
    area_w = w - 3 - area_start
    tx = area_start + max(0, (area_w - text_w) // 2)
    draw_bitmap_text(img, label, tx, 5, (255, 255, 255, 255), (20, 14, 28, 220))
    return img


def render_rank_icon_16(icon_key, c1, c2, gem_c):
    """Vẽ icon 16x16 cho ô GUI /rank (không dùng PAPER/REDSTONE_TORCH thô)."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    col1, col2, gcol = hex_rgb(c1), hex_rgb(c2), hex_rgb(gem_c)
    dark = (18, 12, 26, 255)
    # Huy hiệu lục giác bo góc 14x14
    for y in range(1, 15):
        for x in range(1, 15):
            dist = abs(x - 7.5) + abs(y - 7.5)
            if dist > 10.5:
                continue
            if dist > 9.0:
                px[x, y] = dark
            elif dist > 7.6:
                t = (x + y) / 28.0
                px[x, y] = brighten(lerp_rgb(col1, col2, t), 1.25 if y < 7 else 0.78)
            else:
                base = lerp_rgb(dark, lerp_rgb(col1, col2, y / 14.0), 0.55)
                if y <= 4:
                    base = brighten(base, 1.2)
                px[x, y] = base
    draw_icon(img, icon_key, 4, 5, gcol, brighten(gcol, 1.4), (16, 10, 22, 220))
    # Điểm sáng nhỏ
    px[4, 3] = (255, 255, 255, 210)
    px[11, 12] = brighten(gcol, 1.1)
    return img


def render_enchant_book_16(cover_a, cover_b, trim_hex, rune_hex, pages_hex="#F4EFE6", wings=False, sparkle=True):
    """Vẽ icon sách phù chú 16x16 sắc nét nhiều màu kiểu ảnh 5 (Enchanting GUI)."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    ca, cb = hex_rgb(cover_a), hex_rgb(cover_b)
    trim = hex_rgb(trim_hex)
    rune = hex_rgb(rune_hex)
    pages = hex_rgb(pages_hex)
    dark = (22, 16, 28, 255)
    # Dáng sách nghiêng cổ điển Minecraft 16x16
    book_mask = [
        "................",
        "......OOOOOO....",
        "....OOAAAAAAOO..",
        "...OAABBBBBBAO..",
        "..OABBBBRBBBBAO.",
        ".OABBBBRRRBBBAO.",
        ".OABBBBRRRBBBAO.",
        ".OABBBRRRRRBBAO.",
        ".OABBBBRRRBBBAO.",
        ".OABBBBRRRBBBO..",
        ".OAABBBBRBBBO...",
        ".OPPPAAAABBO....",
        ".OPPPPOOOOO.....",
        "..OPPPPO........",
        "...OOOO.........",
        "................",
    ]
    for y in range(16):
        for x in range(16):
            ch = book_mask[y][x]
            if ch == ".":
                continue
            if ch == "O":
                px[x, y] = dark
            elif ch == "A":
                px[x, y] = brighten(trim, 1.18 if y < 6 else 0.85)
            elif ch == "B":
                t = (x + y) / 22.0
                base = lerp_rgb(ca, cb, min(1.0, max(0.0, t)))
                if y <= 4 or x <= 4:
                    base = brighten(base, 1.18)
                elif y >= 9:
                    base = brighten(base, 0.80)
                px[x, y] = base
            elif ch == "R":
                px[x, y] = brighten(rune, 1.25 if (x == 8 and y <= 6) else 1.0)
            elif ch == "P":
                px[x, y] = brighten(pages, 1.05 if (x + y) % 2 == 0 else 0.86)
    # Dây buộc / góc lấp lánh
    if wings:
        px[1, 3] = brighten(rune, 1.3)
        px[2, 2] = (255, 255, 255, 255)
        px[14, 3] = brighten(rune, 1.3)
        px[13, 2] = (255, 255, 255, 255)
    if sparkle:
        px[13, 1] = (255, 255, 255, 240)
        px[12, 1] = brighten(rune, 1.1)
        px[13, 2] = brighten(rune, 1.1)
        px[2, 12] = brighten(trim, 1.25)
    return img


def write_item_model_and_def(model_id):
    os.makedirs(MODELS_ITEM, exist_ok=True)
    os.makedirs(ITEMS_DIR, exist_ok=True)
    with open(os.path.join(MODELS_ITEM, f"{model_id}.json"), "w", encoding="utf-8") as f:
        json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": f"tntd:item/{model_id}"}}, f)
    with open(os.path.join(ITEMS_DIR, f"{model_id}.json"), "w", encoding="utf-8") as f:
        json.dump({"model": {"type": "minecraft:model", "model": f"tntd:item/{model_id}"}}, f)


def append_ledger(entries):
    existing = set()
    if os.path.isfile(LEDGER):
        with open(LEDGER, "r", encoding="utf-8") as f:
            for row in csv.reader(f):
                if row:
                    existing.add(row[0])
    new_rows = [e for e in entries if e[0] not in existing]
    if not new_rows:
        return 0
    with open(LEDGER, "a", encoding="utf-8", newline="") as f:
        w = csv.writer(f)
        for row in new_rows:
            w.writerow(row)
    return len(new_rows)


def main():
    os.makedirs(TEX_ITEM, exist_ok=True)
    os.makedirs(TEX_GUI, exist_ok=True)
    os.makedirs(FONT_DIR, exist_ok=True)
    ledger_rows = []

    # 1) Font sheet pixel-art badge (P44): chỉ ADMIN/HELPER + PHÀM (không còn NEWBIE/OWNER/MOD/MEMBER) + 9 cảnh giới mới (PHÀM → THẦN)
    badges = [
        ("\uE100", "ADMIN", "crown", "#B91C1C", "#EA580C", "#FACC15", "#FDE047"),
        ("\uE101", "ADMIN", "star", "#D97706", "#F59E0B", "#FEF08A", "#FFFFFF"),
        ("\uE102", "HELPER", "shield", "#059669", "#10B981", "#6EE7B7", "#ECFDF5"),
        ("\uE103", "HELPER", "heart", "#059669", "#10B981", "#6EE7B7", "#ECFDF5"),
        ("\uE104", "PHAM", "sprout", "#52525B", "#71717A", "#D4D4D8", "#E4E4E7"),
        ("\uE105", "PHAM", "sprout", "#52525B", "#71717A", "#D4D4D8", "#E4E4E7"),
        ("\uE110", "PHAM", "sprout", "#52525B", "#71717A", "#D4D4D8", "#E4E4E7"),
        ("\uE111", "L KHI", "drop", "#0369A1", "#0EA5E9", "#7DD3FC", "#E0F2FE"),
        ("\uE112", "TRUC", "mountain", "#047857", "#10B981", "#6EE7B7", "#ECFDF5"),
        ("\uE113", "K DAN", "star", "#A16207", "#EAB308", "#FEF08A", "#FFFFFF"),
        ("\uE114", "N ANH", "flame", "#B91C1C", "#F97316", "#FDBA74", "#FEF08A"),
        ("\uE115", "HUYET", "drop", "#7F1D1D", "#E11D48", "#FDA4AF", "#FFE4E6"),
        ("\uE116", "H THAN", "bolt", "#581C87", "#9333EA", "#D8B4FE", "#F3E8FF"),
        ("\uE117", "TIEN", "star", "#B45309", "#FACC15", "#FEF08A", "#FFFFFF"),
        ("\uE118", "THAN", "crown", "#9D174D", "#EC4899", "#F9A8D4", "#FDF2F8"),
    ]
    bw, bh = 64, 14
    sheet = Image.new("RGBA", (bw, bh * len(badges)), (0, 0, 0, 0))
    chars = []
    for idx, (ch, text, icon_k, cl, cr, bd, ic) in enumerate(badges):
        pill = render_pill_badge(text, icon_k, cl, cr, bd, ic, bw, bh)
        sheet.paste(pill, (0, idx * bh))
        chars.append(ch)
    sheet_path = os.path.join(TEX_GUI, "tntd_rank_badges.png")
    sheet.save(sheet_path)
    font_json = {
        "providers": [
            {
                "type": "bitmap",
                "file": "tntd:gui/tntd_rank_badges.png",
                "ascent": 8,
                "height": 10,
                "chars": chars,
            }
        ]
    }
    with open(os.path.join(FONT_DIR, "tntd_rank_badges.json"), "w", encoding="utf-8") as f:
        json.dump(font_json, f, ensure_ascii=False, indent=2)
    ledger_rows.append(("tntd_rank_badges", "RESOURCEPACKS/tntd_pack/assets/tntd/textures/gui/tntd_rank_badges.png", "sinh tự động (Pillow pixel-art nội bộ)", "CC0-1.0 (tự sản xuất cho dự án)", "A_PhongVN", "15 pill badge rank + cảnh giới"))

    # 2) 6 icon 16x16 cho ô GUI /rank
    rank_icons = [
        ("rank_owner", "crown", "#B91C1C", "#FACC15", "#FDE047"),
        ("rank_admin", "star", "#D97706", "#F59E0B", "#FEF08A"),
        ("rank_moderator", "shield", "#0284C7", "#38BDF8", "#E0F2FE"),
        ("rank_helper", "heart", "#059669", "#34D399", "#ECFDF5"),
        ("rank_player", "gem", "#0E7490", "#22D3EE", "#ECFEFF"),
        ("rank_default", "sprout", "#475569", "#94A3B8", "#E2E8F0"),
    ]
    for mid, ik, c1, c2, gc in rank_icons:
        im = render_rank_icon_16(ik, c1, c2, gc)
        im.save(os.path.join(TEX_ITEM, f"{mid}.png"))
        write_item_model_and_def(mid)
        ledger_rows.append((mid, f"RESOURCEPACKS/tntd_pack/assets/tntd/textures/item/{mid}.png", "sinh tự động (Pillow pixel-art nội bộ)", "CC0-1.0 (tự sản xuất cho dự án)", "A_PhongVN", f"Icon huy hiệu rank {mid}"))

    # 3) 10 icon sách phù chú nhiều màu (se_book_*)
    books = [
        ("se_book_mythic", "#B45309", "#FACC15", "#FEF08A", "#FFFFFF", True, True),
        ("se_book_epic", "#6B21A8", "#C084FC", "#F472B6", "#FDE68A", True, True),
        ("se_book_rare", "#0369A1", "#38BDF8", "#7DD3FC", "#E0F2FE", False, True),
        ("se_book_uncommon", "#047857", "#34D399", "#A7F3D0", "#ECFDF5", False, False),
        ("se_book_fire", "#991B1B", "#F97316", "#FACC15", "#FEF08A", True, True),
        ("se_book_ice", "#0C4A6E", "#06B6D4", "#CFFAFE", "#FFFFFF", False, True),
        ("se_book_blood", "#450A0A", "#DC2626", "#991B1B", "#FCA5A5", False, True),
        ("se_book_lightning", "#312E81", "#6366F1", "#FACC15", "#FEF08A", True, True),
        ("se_book_wind", "#115E59", "#2DD4BF", "#E2E8F0", "#FFFFFF", True, False),
        ("se_book_nature", "#14532D", "#22C55E", "#FDE047", "#BBF7D0", False, True),
    ]
    for mid, ca, cb, tr, ru, wg, sp in books:
        im = render_enchant_book_16(ca, cb, tr, ru, wings=wg, sparkle=sp)
        im.save(os.path.join(TEX_ITEM, f"{mid}.png"))
        write_item_model_and_def(mid)
        ledger_rows.append((mid, f"RESOURCEPACKS/tntd_pack/assets/tntd/textures/item/{mid}.png", "sinh tự động (Pillow pixel-art nội bộ)", "CC0-1.0 (tự sản xuất cho dự án)", "A_PhongVN", f"Sách phù chú {mid}"))

    added = append_ledger(ledger_rows)
    print(f"PASS generated: 15 pill badges + 6 rank icons + 10 enchant books | ledger +{added}")


if __name__ == "__main__":
    main()
