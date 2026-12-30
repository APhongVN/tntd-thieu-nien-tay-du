# -*- coding: utf-8 -*-
"""Sinh thêm 7 icon tộc (race_*), 5 icon cõi (realm_*), và server-icon.png 64x64 pixel-art TNTD (M054, M060)."""
import csv
import json
import os
from PIL import Image

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
PACK = os.path.join(ROOT, "RESOURCEPACKS", "tntd_pack", "assets", "tntd")
TEX_ITEM = os.path.join(PACK, "textures", "item")
MODELS_ITEM = os.path.join(PACK, "models", "item")
ITEMS_DIR = os.path.join(PACK, "items")
LEDGER = os.path.join(ROOT, "DOCUMENTATION", "ASSET_LICENSE_LEDGER.csv")


def hex_rgb(h, a=255):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


def lerp(c1, c2, t):
    return tuple(int(c1[i] + (c2[i] - c1[i]) * t) for i in range(3)) + (255,)


def bright(c, f):
    return (min(255, max(0, int(c[0] * f))), min(255, max(0, int(c[1] * f))), min(255, max(0, int(c[2] * f))), 255)


GLYPHS_8 = {
    "nhan": ["..1111..", ".111111.", "..1111..", "...11...", ".111111.", "1.1111.1", "..1..1..", ".11..11."],
    "yeu": ["1......1", "11....11", ".111111.", "11011011", "11111111", ".1.11.1.", "..1111..", "........"],
    "tien": ["...11...", "..1111..", ".111111.", "11111111", "..1111..", ".11..11.", "11....11", "........"],
    "phat": ["...11...", "..1111..", ".1.11.1.", "11.11.11", "11111111", ".111111.", "..1111..", "........"],
    "long": ["..11111.", ".1110111", "1111111.", ".11111..", "..11111.", ".11..111", "11....11", "........"],
    "than": ["...11...", ".1.11.1.", "11111111", ".111111.", "..1111..", ".111111.", "..1..1..", "........"],
    "quy": ["11....11", ".111111.", "11011011", "11111111", "11100111", ".1.11.1.", "..1..1..", "........"],
    "peach": ["...11...", "..11111.", ".111111.", "11111111", "11111111", ".111111.", "..1111..", "........"],
    "wave": ["..1111..", ".11..11.", "11.11.11", ".111111.", "..1111..", "111..111", ".111111.", "........"],
    "flame": ["...1....", "..111...", ".11111..", "1110111.", "1110111.", "1111111.", ".11111..", "..111..."],
    "cloud": ["...11...", "..11111.", ".1111111", "11111111", ".111111.", "..1111..", "........", "........"],
    "lotus": ["...11...", ".1.11.1.", "11111111", ".111111.", "11111111", ".111111.", "..1111..", "........"],
}


def make_medallion(shape_key, c1, c2, fg, bg="#140D20"):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = im.load()
    col1, col2, fgc, bgc = hex_rgb(c1), hex_rgb(c2), hex_rgb(fg), hex_rgb(bg)
    dark = (12, 8, 18, 255)
    for y in range(1, 15):
        for x in range(1, 15):
            r2 = (x - 7.5) ** 2 + (y - 7.5) ** 2
            if r2 > 44:
                continue
            if r2 > 34:
                px[x, y] = dark
            elif r2 > 24:
                px[x, y] = bright(lerp(col1, col2, (x + y) / 28.0), 1.2 if y < 8 else 0.78)
            else:
                px[x, y] = lerp(bgc, lerp(col1, col2, y / 14.0), 0.35)
    pat = GLYPHS_8[shape_key]
    for ry, row in enumerate(pat):
        for rx, ch in enumerate(row):
            if ch == "1":
                px[4 + rx + 1 if 4 + rx + 1 < 15 else 4 + rx, 4 + ry + 1 if 4 + ry + 1 < 15 else 4 + ry] = (14, 10, 22, 220)
    for ry, row in enumerate(pat):
        for rx, ch in enumerate(row):
            if ch == "1":
                px[4 + rx, 4 + ry] = bright(fgc, 1.22 if ry <= 2 else 1.0)
    return im


def make_server_icon():
    """Vẽ server-icon.png 64x64: vòng kim quang + sen vàng Tây Du trên nền trời tím chàm."""
    im = Image.new("RGBA", (64, 64), (0, 0, 0, 255))
    px = im.load()
    top = hex_rgb("#1E1038")
    mid = hex_rgb("#0F0A1A")
    bot = hex_rgb("#2C164E")
    gold = hex_rgb("#FACC15")
    amber = hex_rgb("#F97316")
    cream = hex_rgb("#FEF08A")
    jade = hex_rgb("#34D399")
    for y in range(64):
        for x in range(64):
            c = lerp(top, mid, y / 34.0) if y < 34 else lerp(mid, bot, (y - 34) / 30.0)
            # Đĩa hào quang tròn giữa
            dx, dy = x - 31.5, y - 31.5
            d = (dx * dx + dy * dy) ** 0.5
            if 26.5 <= d <= 29.0:
                c = bright(lerp(gold, amber, (x + y) / 128.0), 1.15 if y < 32 else 0.85)
            elif 25.0 <= d < 26.5 or 29.0 < d <= 30.5:
                c = (20, 12, 30, 255)
            elif d < 25.0:
                glow = max(0.0, 1.0 - d / 25.0)
                c = lerp(c, amber, glow * 0.28)
            px[x, y] = c
    # Đài sen / Kim Cô cách điệu 16x16 phóng 2.5x ở giữa (40x40)
    art = [
        "........GG........",
        ".......GYYG.......",
        "......GYYYYG......",
        "...G..GYYYYG..G...",
        "..GYG..GYYG..GYG..",
        "..GYYG.GGGG.GYYG..",
        "...GYYGGGGGGYYG...",
        ".G..GYYYYYYYYG..G.",
        "GYG.GYYGGGGYYG.GYG",
        "GYYGGYGGGGGGYGGYYG",
        ".GYYYYYYYYYYYYYYG.",
        "..GYYYYAAAAYYYYG..",
        "...GGGGAAAAGGGG...",
        "..JJJJJJJJJJJJJJ..",
        "...JJJJJJJJJJJJ...",
        ".....GGGGGGGG.....",
    ]
    ox, oy = 14, 15
    for ry, row in enumerate(art):
        for rx, ch in enumerate(row):
            if ch == ".":
                continue
            col = gold if ch == "G" else cream if ch == "Y" else amber if ch == "A" else jade
            for dy in range(2):
                for dx in range(2):
                    tx, ty = ox + rx * 2 + dx, oy + ry * 2 + dy
                    if 0 <= tx < 64 and 0 <= ty < 64:
                        px[tx, ty] = col
    # Ngôi sao 4 góc
    for sx, sy in [(10, 12), (53, 14), (11, 51), (52, 49)]:
        px[sx, sy] = cream
        px[sx - 1, sy] = gold
        px[sx + 1, sy] = gold
        px[sx, sy - 1] = gold
        px[sx, sy + 1] = gold
    return im


def write_model(mid):
    with open(os.path.join(MODELS_ITEM, f"{mid}.json"), "w", encoding="utf-8") as f:
        json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": f"tntd:item/{mid}"}}, f)
    with open(os.path.join(ITEMS_DIR, f"{mid}.json"), "w", encoding="utf-8") as f:
        json.dump({"model": {"type": "minecraft:model", "model": f"tntd:item/{mid}"}}, f)


def append_ledger(rows):
    seen = set()
    if os.path.isfile(LEDGER):
        with open(LEDGER, "r", encoding="utf-8") as f:
            for r in csv.reader(f):
                if r:
                    seen.add(r[0])
    new_rows = [r for r in rows if r[0] not in seen]
    if new_rows:
        with open(LEDGER, "a", encoding="utf-8", newline="") as f:
            w = csv.writer(f)
            w.writerows(new_rows)
    return len(new_rows)


def main():
    ledger = []
    races = [
        ("race_nhan", "nhan", "#94A3B8", "#E2E8F0", "#FFFFFF"),
        ("race_yeu", "yeu", "#15803D", "#4ADE80", "#FEF08A"),
        ("race_tien", "tien", "#0284C7", "#7DD3FC", "#E0F2FE"),
        ("race_phat", "phat", "#B45309", "#FACC15", "#FEF08A"),
        ("race_long", "long", "#0E7490", "#22D3EE", "#E0F2FE"),
        ("race_than", "than", "#A16207", "#FDE047", "#FFFFFF"),
        ("race_quy", "quy", "#581C87", "#C084FC", "#F472B6"),
    ]
    realms = [
        ("realm_hoaquason", "peach", "#EA580C", "#FACC15", "#FDBA74"),
        ("realm_longcung", "wave", "#0369A1", "#22D3EE", "#E0F2FE"),
        ("realm_diaphu", "flame", "#4C1D95", "#F43F5E", "#FDA4AF"),
        ("realm_thiendinh", "cloud", "#CA8A04", "#FEF08A", "#FFFFFF"),
        ("realm_taythien", "lotus", "#9D174D", "#F472B6", "#FEF08A"),
    ]
    for mid, sk, c1, c2, fg in races + realms:
        im = make_medallion(sk, c1, c2, fg)
        im.save(os.path.join(TEX_ITEM, f"{mid}.png"))
        write_model(mid)
        ledger.append((mid, f"RESOURCEPACKS/tntd_pack/assets/tntd/textures/item/{mid}.png", "sinh tự động (Pillow pixel-art nội bộ)", "CC0-1.0 (tự sản xuất cho dự án)", "A_PhongVN", f"Icon {mid}"))

    icon = make_server_icon()
    for dst in [
        os.path.join(ROOT, "STAGING", "P38_SMOKE_TEST", "server-icon.png"),
        os.path.join(ROOT, "STAGING", "P27_TEST_READY", "server-icon.png"),
        os.path.join(ROOT, "STAGING", "P38_SMOKE_TEST", "plugins", "MiniMOTD", "icons", "tntd.png"),
        os.path.join(ROOT, "STAGING", "P27_TEST_READY", "plugins", "MiniMOTD", "icons", "tntd.png"),
    ]:
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        icon.save(dst)
    added = append_ledger(ledger)
    print(f"PASS extra assets: 7 race + 5 realm + server-icon 64x64 | ledger +{added}")


if __name__ == "__main__":
    main()
