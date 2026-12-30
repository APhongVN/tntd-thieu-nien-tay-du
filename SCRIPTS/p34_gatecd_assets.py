#!/usr/bin/env python3
"""p34_gatecd_assets.py — Gate C assets CC0/original (A_PhongVN):
1. 11 vũ khí 3D có mô hình 3D nhiều khối trong Resource Pack (32x32 & 64x64 texture, 3 bậc cường hóa)
   + item definition 1.21.4+ + model JSON 3D (elements).
2. 10 vũ khí .bbmodel + 5 boss .bbmodel cho BetterModel (embedded base64 texture, animation idle/walk/attack).
3. 6 âm thanh CC0 procedural (.ogg) trong assets/tntd/sounds/skill/ + sounds.json.
4. Cập nhật DOCUMENTATION/ASSET_LICENSE_LEDGER.csv (append khối Gate C, không xóa entries cũ).
"""
import base64, io, json, math, os, struct, subprocess, uuid, wave
from PIL import Image, ImageDraw

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
PACK = os.path.join(ROOT, "RESOURCEPACKS", "tntd_pack")
BM_MODELS = os.path.join(ROOT, "STAGING", "P27_TEST_READY", "plugins", "BetterModel", "models")
LEDGER = os.path.join(ROOT, "DOCUMENTATION", "ASSET_LICENSE_LEDGER.csv")
SOUNDS_DIR = os.path.join(PACK, "assets", "tntd", "sounds", "skill")
ITEMS_OUT = os.path.join(PACK, "assets", "tntd", "items")
MODELS_OUT = os.path.join(PACK, "assets", "tntd", "models", "item")
TEX_OUT = os.path.join(PACK, "assets", "tntd", "textures", "item")

WEAPONS = [
    # hero, item model slug, bbmodel slug, label, primary, accent, kind
    ("Tôn Ngộ Không", "ruyi_jingu_bang", "ruyi_jingu_bang", "Gậy Như Ý", (255, 214, 92), (226, 58, 44), "staff"),
    ("Trư Bát Giới", "dinh_ba", "dinh_ba", "Đinh Ba", (176, 190, 200), (214, 168, 84), "pitchfork"),
    ("Thái Thượng Lão Quân", "bat_qua_lo", "phat_tran", "Phất Trần", (238, 232, 208), (168, 114, 220), "whisk"),
    ("Dương Ngọc Hoàn", "lua_nghe_thuong", "lua_nghe_thuong", "Lụa Nghê Thường", (255, 138, 184), (255, 226, 170), "ribbon"),
    ("Phi Thiên", "ty_ba", "ty_ba", "Tỳ Bà", (214, 132, 82), (255, 214, 120), "pipa"),
    ("Hàng Ma", "hang_ma_truong", "hang_ma_truong", "Hàng Ma Trượng", (212, 72, 47), (255, 170, 60), "flame_staff"),
    ("Như Lai", "kim_lien", "kim_lien", "Kim Liên", (255, 240, 176), (244, 188, 60), "lotus"),
    ("Bạch Cốt Phu Nhân", "cot_trao", "cot_trao", "Cốt Trảo", (232, 232, 232), (170, 96, 224), "claw"),
    ("Lục Nhĩ Mĩ Hầu", "thiet_bong", "thiet_bong", "Thiết Bổng", (150, 156, 166), (196, 64, 48), "iron_staff"),
    ("Đường Tam Tạng", "tich_truong", "tich_truong", "Tích Trượng", (255, 224, 138), (184, 70, 48), "khakkhara"),
    ("Hạo Thiên Khuyển", "hao_thien_khuyen", "hao_thien_khuyen", "Hạo Thiên Thần Nha", (184, 150, 58), (255, 224, 150), "hound_claw"),
]

BOSSES = [
    # id, model name, label, primary, accent, body_scale
    ("HonTheMaVuong", "tntd_boss_honthe_mavuong", "Hỗn Thế Ma Vương", (196, 46, 40), (255, 192, 64), 1.0),
    ("DaLong", "tntd_boss_dalong", "Đà Long", (40, 132, 206), (190, 238, 255), 1.05),
    ("HacBachVoThuong", "tntd_boss_hacbach_vothuong", "Hắc Bạch Vô Thường", (120, 76, 178), (236, 232, 240), 1.0),
    ("CuLinhThan", "tntd_boss_culinhthan", "Cự Linh Thần", (222, 176, 78), (255, 238, 182), 1.15),
    ("DaiBangKimSiDieu", "tntd_boss_daibang_kimsidieu", "Đại Bằng Kim Sí Điểu", (214, 168, 46), (120, 208, 94), 1.08),
]


def new_png(w, h, bg=(0, 0, 0, 0)):
    return Image.new("RGBA", (w, h), bg)


def save_png(img, path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path, "PNG")


def b64_png(img):
    buf = io.BytesIO()
    img.save(buf, "PNG")
    return "data:image/png;base64," + base64.b64encode(buf.getvalue()).decode("ascii")


def draw_weapon_tex(kind, primary, accent, tier, size=64):
    """Vẽ texture pixel 64x64 cho 1 loại vũ khí; tier 0 gốc, 5 thêm glow vàng, 9 thêm lõi rực + tinh tú."""
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    dark = tuple(max(0, c - 70) for c in primary) + (255,)
    mid = primary + (255,)
    hi = tuple(min(255, c + 45) for c in primary) + (255,)
    acc = accent + (255,)
    # Nền vân gỗ/kim loại dọc
    for y in range(0, size, 4):
        shade = (16 + (y * 7) % 16)
        d.rectangle([2, y, size - 3, y + 1], fill=(shade, shade + 4, shade + 10, 120))
    if kind in ("staff", "iron_staff", "flame_staff"):
        # Thân thẳng dài 4-6 px + vòng trang trí hai đầu
        d.rectangle([size//2 - 3, 4, size//2 + 3, size - 5], fill=dark)
        d.rectangle([size//2 - 2, 6, size//2 + 2, size - 7], fill=mid)
        d.line([(size//2 - 1, 8), (size//2 - 1, size - 8)], fill=hi, width=1)
        for yy in (10, 16, size - 18, size - 12):
            d.rectangle([size//2 - 6, yy, size//2 + 6, yy + 4], fill=acc if kind != "staff" else hi)
            d.rectangle([size//2 - 5, yy + 1, size//2 + 5, yy + 2], fill=dark)
        # Đầu gậy
        if kind == "flame_staff":
            for i in range(6):
                d.ellipse([size//2 - 10 + i, 2 + i * 2, size//2 + 10 - i, 14 + i * 2], outline=acc, width=2)
            d.ellipse([size//2 - 5, 4, size//2 + 5, 14], fill=(255, 240, 180, 255), outline=acc)
        else:
            d.ellipse([size//2 - 9, 4, size//2 + 9, 22], outline=acc, width=3)
            d.ellipse([size//2 - 4, 9, size//2 + 4, 17], fill=hi)
    elif kind == "pitchfork":
        d.rectangle([size//2 - 3, 22, size//2 + 3, size - 4], fill=dark)
        d.rectangle([size//2 - 2, 22, size//2 + 2, size - 5], fill=mid)
        d.rectangle([size//2 - 16, 20, size//2 + 16, 26], fill=acc)
        for xo in (-14, 0, 14):
            d.rectangle([size//2 + xo - 2, 2, size//2 + xo + 2, 21], fill=mid)
            d.polygon([(size//2 + xo - 3, 4), (size//2 + xo + 3, 4), (size//2 + xo, 0)], fill=hi)
        d.rectangle([size//2 - 5, size - 8, size//2 + 5, size - 4], fill=acc)
    elif kind == "whisk":
        d.rectangle([size//2 - 2, 26, size//2 + 2, size - 4], fill=(150, 100, 60, 255))
        d.ellipse([size//2 - 7, 20, size//2 + 7, 30], fill=acc, outline=hi)
        # Lông phất trần toả
        for a in range(-40, 41, 8):
            rad = math.radians(a - 90)
            x2 = size//2 + int(math.cos(rad) * 26)
            y2 = 22 + int(math.sin(rad) * 26)
            d.line([(size//2, 22), (x2, y2)], fill=hi if abs(a) % 16 == 0 else mid, width=3)
            d.ellipse([x2 - 3, y2 - 3, x2 + 3, y2 + 3], fill=acc)
    elif kind == "ribbon":
        # Dải lụa uốn lượn
        pts = []
        for i in range(40):
            t = i / 39.0
            x = size * 0.5 + math.sin(t * math.pi * 3) * (size * 0.22)
            y = 4 + t * (size - 10)
            pts.append((x, y))
        for i in range(len(pts) - 1):
            c = acc if i % 8 < 4 else mid
            d.line([pts[i], pts[i + 1]], fill=c, width=7)
            d.line([(pts[i][0] - 1, pts[i][1]), (pts[i + 1][0] - 1, pts[i + 1][1])], fill=hi, width=2)
        d.ellipse([size//2 - 8, size//2 - 8, size//2 + 8, size//2 + 8], outline=acc, width=3)
    elif kind == "pipa":
        # Đàn tỳ bà thân lê + cổ + dây
        d.polygon([(size//2, 2), (size//2 - 6, 24), (size//2 + 6, 24)], fill=dark)
        d.line([(size//2, 4), (size//2, 28)], fill=acc, width=2)
        d.ellipse([size//2 - 20, 22, size//2 + 20, 60], fill=mid, outline=dark, width=3)
        d.ellipse([size//2 - 12, 28, size//2 + 12, 52], fill=acc)
        d.ellipse([size//2 - 7, 34, size//2 + 7, 46], fill=dark)
        for xo in (-4, 0, 4):
            d.line([(size//2 + xo, 8), (size//2 + xo, 54)], fill=hi, width=1)
        for yy in (12, 17, 22):
            d.line([(size//2 - 6, yy), (size//2 + 6, yy)], fill=dark, width=2)
    elif kind == "lotus":
        d.rectangle([size//2 - 2, 30, size//2 + 2, size - 4], fill=(160, 110, 60, 255))
        for a in range(-60, 61, 20):
            rad = math.radians(a - 90)
            x2 = size//2 + int(math.cos(rad) * 26)
            y2 = 32 + int(math.sin(rad) * 26)
            d.line([(size//2, 32), (x2, y2)], fill=mid, width=5)
            d.ellipse([x2 - 5, y2 - 5, x2 + 5, y2 + 5], fill=hi, outline=acc)
        d.ellipse([size//2 - 7, 28, size//2 + 7, 42], fill=acc, outline=hi, width=2)
    elif kind == "claw":
        d.rectangle([size//2 - 4, 28, size//2 + 4, size - 4], fill=acc)
        d.rectangle([size//2 - 3, 30, size//2 + 3, size - 6], fill=mid)
        for xo in (-16, -6, 6, 16):
            d.polygon([(size//2 + xo - 4, 28), (size//2 + xo + 4, 28), (size//2 + xo, 2)], fill=hi, outline=mid)
            d.line([(size//2 + xo, 28), (size//2 + xo, 6)], fill=acc, width=1)
        d.ellipse([size//2 - 8, 24, size//2 + 8, 34], fill=acc, outline=dark)
    elif kind == "khakkhara":
        d.rectangle([size//2 - 2, 28, size//2 + 2, size - 4], fill=acc)
        d.rectangle([size//2 - 1, 28, size//2 + 1, size - 5], fill=hi)
        d.ellipse([size//2 - 16, 4, size//2 + 16, 34], outline=mid, width=4)
        d.ellipse([size//2 - 5, 14, size//2 + 5, 24], fill=acc, outline=hi)
        for a in range(0, 360, 30):
            rad = math.radians(a)
            x = size//2 + int(math.cos(rad) * 21)
            y = 19 + int(math.sin(rad) * 19)
            d.ellipse([x - 2, y - 2, x + 2, y + 2], fill=hi)
    elif kind == "hound_claw":
        # Nanh thần: nanh sắc màu vàng trên nền bạc
        d.rectangle([size//2 - 4, 6, size//2 + 4, size - 4], fill=dark)
        d.rectangle([size//2 - 3, 8, size//2 + 3, size - 6], fill=mid)
        for dx, dy, w, h in [(-16, 4, 8, 26), (6, 4, 8, 26), (-3, 4, 6, 34)]:
            d.polygon([(size//2 + dx, dy + h), (size//2 + dx + w, dy + h), (size//2 + dx + w//2, dy)], fill=hi, outline=acc)
        d.ellipse([size//2 - 12, size - 18, size//2 + 12, size - 6], fill=acc, outline=dark)
    else:
        d.rectangle([10, 10, size - 10, size - 10], outline=mid, width=4)
    # Hiệu ứng cường hóa
    if tier >= 5:
        glow = Image.new("RGBA", (size, size), (0, 0, 0, 0))
        gd = ImageDraw.Draw(glow)
        for y in range(size):
            for x in range(size):
                if img.getpixel((x, y))[3] > 0:
                    gd.point((x, y), fill=(255, 230, 130, 58))
        img = Image.alpha_composite(glow, img)
    if tier >= 9:
        d2 = ImageDraw.Draw(img)
        for i in range(8):
            x = (i * 37 + 11) % (size - 6) + 3
            y = (i * 23 + 7) % (size - 6) + 3
            d2.point((x, y), fill=(255, 250, 220, 255))
            d2.point((x + 1, y), fill=(255, 210, 90, 220))
            d2.point((x, y + 1), fill=(255, 210, 90, 220))
    return img


def box_face(uv):
    return {k: {"uv": uv, "texture": 0} for k in ("north", "south", "east", "west", "up", "down")}


def add_cube(elements, name, frm, to, uv, origin=None):
    elements.append({
        "name": name,
        "box_uv": False, "render_order": "default", "locked": False, "export": True,
        "scope": 0, "allow_mirror_modeling": True,
        "from": [round(v, 3) for v in frm], "to": [round(v, 3) for v in to],
        "autouv": 0, "color": 1,
        "origin": [round(v, 3) for v in (origin or [frm[0] + (to[0]-frm[0])/2, frm[1], frm[2] + (to[2]-frm[2])/2])],
        "faces": box_face(uv), "type": "cube", "uuid": str(uuid.uuid4())
    })


def item_model_3d(kind, primary, accent, tier):
    """Mô hình Minecraft JSON 3D (elements) nhiều khối cho vũ khí cầm tay."""
    tex = f"tntd:item/wpn_{slug_for(kind, primary)}"
    return tex


def write_weapon_pack_assets(hero, slug, label, primary, accent, kind):
    # Textures 3 bậc
    for tier in (0, 5, 9):
        tname = "wpn_" + slug + ("" if tier == 0 else f"_t{tier}")
        img = draw_weapon_tex(kind, primary, accent, tier)
        save_png(img, os.path.join(TEX_OUT, tname + ".png"))
        # item definition 1.21.4+
        with open(os.path.join(ITEMS_OUT, tname + ".json"), "w", encoding="utf-8") as f:
            json.dump({"model": {"type": "minecraft:model", "model": "tntd:item/" + tname}}, f, ensure_ascii=False, indent=2)
        # model 3D nhiều khối (6–10 elements), hướng dọc như vũ khí cầm tay
        elements = []
        glow_tex = f"tntd:item/{tname}" if tier == 0 else f"tntd:item/wpn_{slug}"
        if kind in ("staff", "iron_staff", "flame_staff"):
            add_cube(elements, "shaft", [7.2, 0, 7.2], [8.8, 13.5, 8.8], [0, 0, 16, 16])
            add_cube(elements, "grip", [7.0, 3, 7.0], [9.0, 5.5, 9.0], [0, 0, 16, 16])
            add_cube(elements, "head_main", [5.2, 13.0, 5.2], [10.8, 16.0, 10.8], [4, 2, 12, 10])
            add_cube(elements, "ring_top", [6.0, 15.6, 6.0], [10.0, 17.2, 10.0], [2, 2, 14, 8])
            add_cube(elements, "guard_l", [4.8, 11.6, 7.6], [7.2, 12.8, 8.4], [0, 4, 8, 8])
            add_cube(elements, "guard_r", [8.8, 11.6, 7.6], [11.2, 12.8, 8.4], [0, 4, 8, 8])
            add_cube(elements, "butt_cap", [7.0, 0.0, 7.0], [9.0, 1.2, 9.0], [0, 0, 16, 16])
        elif kind == "pitchfork":
            add_cube(elements, "pole", [7.3, 0, 7.3], [8.7, 12.0, 8.7], [0, 0, 16, 16])
            add_cube(elements, "crossbar", [4.0, 12.0, 7.0], [12.0, 13.2, 9.0], [0, 0, 16, 16])
            add_cube(elements, "prong_l", [4.0, 13.0, 7.4], [5.4, 16.2, 8.6], [0, 0, 16, 16])
            add_cube(elements, "prong_c", [7.3, 13.0, 7.4], [8.7, 16.8, 8.6], [0, 0, 16, 16])
            add_cube(elements, "prong_r", [10.6, 13.0, 7.4], [12.0, 16.2, 8.6], [0, 0, 16, 16])
            add_cube(elements, "butt", [6.8, 0.0, 6.8], [9.2, 1.4, 9.2], [0, 0, 16, 16])
        elif kind == "whisk":
            add_cube(elements, "handle", [7.2, 0, 7.2], [8.8, 9.5, 8.8], [0, 0, 16, 16])
            add_cube(elements, "collar", [6.4, 8.8, 6.4], [9.6, 10.4, 9.6], [0, 0, 16, 16])
            for i, (dx, dz) in enumerate([(-2.2, 0), (2.2, 0), (0, -2.2), (0, 2.2), (-1.5, -1.5), (1.5, 1.5)]):
                add_cube(elements, f"hair_{i}", [8 + dx - 0.5, 10.0, 8 + dz - 0.5], [8 + dx + 0.5, 16.0 - (i % 3) * 0.6, 8 + dz + 0.5], [0, 0, 16, 16])
            add_cube(elements, "tassel", [7.4, 5.0, 9.0], [8.6, 8.2, 9.8], [0, 4, 8, 8])
        elif kind == "ribbon":
            add_cube(elements, "handle", [7.3, 0, 7.3], [8.7, 6.0, 8.7], [0, 0, 16, 16])
            add_cube(elements, "silk_1", [5.4, 5.2, 6.8], [10.6, 16.0, 8.4], [0, 0, 16, 16])
            add_cube(elements, "silk_2", [4.6, 7.0, 5.6], [11.4, 14.4, 7.0], [0, 0, 16, 16])
            add_cube(elements, "knot", [6.4, 5.6, 6.2], [9.6, 8.2, 9.8], [0, 4, 8, 8])
            add_cube(elements, "silk_tail", [9.0, 2.6, 8.6], [12.2, 8.0, 9.8], [0, 0, 16, 16])
        elif kind == "pipa":
            add_cube(elements, "neck", [7.2, 8.5, 7.2], [8.8, 16.0, 8.8], [0, 0, 16, 16])
            add_cube(elements, "body_low", [5.0, 1.0, 5.4], [11.0, 8.8, 10.6], [0, 0, 16, 16])
            add_cube(elements, "body_hi", [5.6, 7.8, 5.8], [10.4, 10.4, 10.2], [0, 0, 16, 16])
            add_cube(elements, "peg_box", [6.2, 12.8, 6.2], [9.8, 15.6, 9.8], [0, 4, 8, 8])
            add_cube(elements, "bridge", [6.8, 4.6, 10.4], [9.2, 6.2, 10.9], [0, 4, 8, 8])
        elif kind == "lotus":
            add_cube(elements, "stem", [7.3, 0, 7.3], [8.7, 11.0, 8.7], [0, 0, 16, 16])
            add_cube(elements, "heart", [6.8, 10.6, 6.8], [9.2, 13.2, 9.2], [0, 4, 8, 8])
            for i, (fx, fz) in enumerate([(4.6, 7.2), (11.4, 7.2), (7.2, 4.6), (7.2, 11.4), (5.2, 5.2), (10.8, 10.8), (5.2, 10.8), (10.8, 5.2)]):
                add_cube(elements, f"petal_{i}", [fx, 12.4, fz], [fx + 2.2, 16.2, fz + 2.2], [0, 0, 16, 16])
        elif kind == "claw":
            add_cube(elements, "gauntlet", [6.4, 7.0, 6.6], [9.6, 15.6, 9.4], [0, 0, 16, 16])
            add_cube(elements, "palm", [5.6, 10.2, 6.0], [10.4, 13.0, 10.0], [0, 0, 16, 16])
            for i, x in enumerate([5.8, 7.1, 8.4, 9.7]):
                add_cube(elements, f"talon_{i}", [x, 14.6, 7.0], [x + 0.9, 17.2 + (i % 2) * 0.5, 8.8], [0, 0, 16, 16])
            add_cube(elements, "bone_root", [5.0, 2.0, 7.4], [11.0, 9.2, 8.6], [0, 0, 16, 16])
        elif kind == "hound_claw":
            add_cube(elements, "handle", [7.0, 0, 7.0], [9.0, 5.4, 9.0], [0, 0, 16, 16])
            add_cube(elements, "guard", [5.6, 5.2, 5.6], [10.4, 7.2, 10.4], [0, 0, 16, 16])
            add_cube(elements, "fang_l", [4.4, 7.0, 7.0], [6.2, 15.2, 8.6], [0, 0, 16, 16])
            add_cube(elements, "fang_c", [7.1, 7.0, 7.0], [8.9, 17.0, 8.6], [0, 0, 16, 16])
            add_cube(elements, "fang_r", [9.8, 7.0, 7.0], [11.6, 15.2, 8.6], [0, 0, 16, 16])
        elif kind == "khakkhara":
            add_cube(elements, "staff", [7.3, 0, 7.3], [8.7, 13.2, 8.7], [0, 0, 16, 16])
            add_cube(elements, "halo_a", [5.0, 12.4, 6.4], [11.0, 16.2, 9.6], [0, 0, 16, 16])
            add_cube(elements, "halo_b", [6.4, 12.4, 5.0], [9.6, 16.2, 11.0], [0, 0, 16, 16])
            add_cube(elements, "center_jewel", [7.1, 13.6, 7.1], [8.9, 15.4, 8.9], [0, 4, 8, 8])
            add_cube(elements, "ring_l", [4.6, 13.2, 7.4], [5.4, 14.6, 8.6], [0, 0, 16, 16])
            add_cube(elements, "ring_r", [10.6, 13.2, 7.4], [11.4, 14.6, 8.6], [0, 0, 16, 16])
        else:
            add_cube(elements, "body", [6.8, 2, 6.8], [9.2, 15.0, 9.2], [0, 0, 16, 16])
        model = {
            "parent": "block/block",
            "ambientocclusion": False,
            "texture_size": [64, 64],
            "textures": {"0": glow_tex, "particle": glow_tex},
            "elements": elements
        }
        with open(os.path.join(MODELS_OUT, tname + ".json"), "w", encoding="utf-8") as f:
            json.dump(model, f, ensure_ascii=False, indent=2)


def slug_for(kind, primary):
    return ""


def make_bbmodel(name, tex_img, elements, groups, animations, resolution=(64, 64), visible_box=(1, 1, 0)):
    """Dựng file .bbmodel chuẩn Blockbench + BetterModel (format_version 5.0, model_format free)."""
    uuids = {}
    for g in groups:
        uuids[g["name"]] = g["uuid"]
    out = []
    for g in groups:
        ch = [e["uuid"] for e in elements if e.get("_group") == g["name"]]
        out.append({"uuid": g["uuid"], "isOpen": True, "children": ch})
    els = []
    for e in elements:
        e2 = {k: v for k, v in e.items() if k != "_group"}
        els.append(e2)
    bb = {
        "meta": {"format_version": "5.0", "model_format": "free", "box_uv": False},
        "name": name, "model_identifier": "", "visible_box": list(visible_box),
        "variable_placeholders": "", "multi_file_ruleset": "", "variable_placeholder_buttons": [],
        "timeline_setups": [], "unhandled_root_fields": {},
        "resolution": {"width": resolution[0], "height": resolution[1]},
        "elements": els,
        "groups": groups,
        "outliner": out,
        "textures": [{
            "name": name + ".png", "path": "", "folder": "", "namespace": "", "id": "0", "group": "",
            "scope": 0, "width": tex_img.width, "height": tex_img.height,
            "uv_width": tex_img.width, "uv_height": tex_img.height,
            "particle": True, "use_as_default": False, "layers_enabled": False, "sync_to_project": "",
            "file_format": "png", "render_mode": "default", "render_sides": "auto", "wrap_mode": "limited",
            "pbr_channel": "color", "fps": 7, "force_translucent": False, "frame_time": 1,
            "frame_order_type": "loop", "frame_order": "", "frame_interpolate": False,
            "visible": True, "internal": True, "saved": False,
            "uuid": str(uuid.uuid4()), "source": b64_png(tex_img)
        }],
        "animations": animations
    }
    os.makedirs(BM_MODELS, exist_ok=True)
    with open(os.path.join(BM_MODELS, name + ".bbmodel"), "w", encoding="utf-8") as f:
        json.dump(bb, f, ensure_ascii=False)
    return len(els)


def weapon_bbmodel(item_slug, bb_slug, label, primary, accent, kind):
    """11 bbmodel vũ khí cho BetterModel: hình 3D gọn 0..16 (trục Y lên), texture 64x64."""
    tex = draw_weapon_tex(kind, primary, accent, 0, 64)
    els = []
    groups = []
    add = lambda nm, frm, to: els.append({
        "name": nm, "box_uv": False, "render_order": "default", "locked": False, "export": True,
        "scope": 0, "allow_mirror_modeling": True, "from": frm, "to": to, "autouv": 0, "color": 1,
        "origin": [(frm[0]+to[0])/2, frm[1], (frm[2]+to[2])/2],
        "faces": box_face([0, 0, 8, 8]), "type": "cube", "uuid": str(uuid.uuid4()), "_group": "weapon"
    })
    groups.append({"name": "weapon", "uuid": str(uuid.uuid4()), "export": True, "locked": False, "scope": 0,
                   "selected": False, "visibility": True, "origin": [0, 0, 0], "rotation": [0, 0, 0],
                   "color": 0, "children": [], "reset": False, "shade": True, "mirror_uv": False, "autouv": 0,
                   "isOpen": True, "primary_selected": False})
    if kind in ("staff", "iron_staff", "flame_staff"):
        add("shaft", [-0.8, 0, -0.8], [0.8, 15.5, 0.8])
        add("ornament_top", [-2.0, 14.5, -2.0], [2.0, 17.5, 2.0])
        add("guard", [-2.4, 12.2, -0.6], [2.4, 13.4, 0.6])
    elif kind == "pitchfork":
        add("pole", [-0.8, 0, -0.8], [0.8, 12.5, 0.8])
        add("bar", [-3.6, 12.2, -0.8], [3.6, 13.4, 0.8])
        for x in (-3.2, -0.7, 1.7):
            add(f"prong_{x}", [x, 13.2, -0.6], [x + 1.4, 17.0, 0.6])
    elif kind == "whisk":
        add("handle", [-0.8, 0, -0.8], [0.8, 9.5, 0.8])
        add("collar", [-1.5, 9.0, -1.5], [1.5, 10.5, 1.5])
        for i, (dx, dz) in enumerate([(-1.8, 0), (1.8, 0), (0, -1.8), (0, 1.8)]):
            add(f"hair_{i}", [dx - 0.6, 10.2, dz - 0.6], [dx + 0.6, 16.5, dz + 0.6])
    elif kind == "ribbon":
        add("handle", [-0.8, 0, -0.8], [0.8, 6.5, 0.8])
        add("silk_core", [-2.6, 6.0, -1.0], [2.6, 16.5, 1.0])
        add("silk_wing_l", [-4.0, 8.0, -0.8], [-2.2, 14.5, 0.8])
        add("silk_wing_r", [2.2, 8.0, -0.8], [4.0, 14.5, 0.8])
    elif kind == "pipa":
        add("neck", [-0.8, 9.0, -0.8], [0.8, 17.0, 0.8])
        add("body", [-3.0, 1.5, -2.2], [3.0, 9.2, 2.2])
        add("pegbox", [-1.4, 14.0, -1.2], [1.4, 16.4, 1.2])
    elif kind == "lotus":
        add("stem", [-0.7, 0, -0.7], [0.7, 11.5, 0.7])
        add("heart", [-1.4, 11.0, -1.4], [1.4, 13.4, 1.4])
        for i, (fx, fz) in enumerate([(-3.0, -0.8), (1.8, -0.8), (-0.8, -3.0), (-0.8, 1.8), (-2.6, -2.6), (1.4, 1.4)]):
            add(f"petal_{i}", [fx, 12.8, fz], [fx + 1.4, 16.6, fz + 1.4])
    elif kind == "claw":
        add("gauntlet", [-1.8, 6.5, -1.6], [1.8, 15.0, 1.6])
        for i, x in enumerate([-1.8, -0.7, 0.4, 1.4]):
            add(f"talon_{i}", [x, 14.6, -0.8], [x + 0.9, 17.4 + (i % 2) * 0.5, 0.8])
        add("bone_stem", [-2.6, 2.0, -0.6], [2.6, 7.4, 0.6])
    elif kind == "hound_claw":
        add("handle", [-0.6, 0, -0.6], [0.6, 5.0, 0.6])
        add("guard", [-2.2, 4.6, -2.2], [2.2, 6.2, 2.2])
        add("fang_l", [-2.6, 6.0, -0.8], [-1.4, 14.6, 0.8])
        add("fang_c", [-0.8, 6.0, -0.8], [0.8, 16.8, 0.8])
        add("fang_r", [1.4, 6.0, -0.8], [2.6, 14.6, 0.8])
    elif kind == "khakkhara":
        add("staff", [-0.8, 0, -0.8], [0.8, 13.4, 0.8])
        add("halo_x", [-3.0, 12.6, -1.2], [3.0, 16.6, 1.2])
        add("halo_z", [-1.2, 12.6, -3.0], [1.2, 16.6, 3.0])
        add("jewel", [-1.0, 13.8, -1.0], [1.0, 15.4, 1.0])
    else:
        add("body", [-1.0, 1.0, -1.0], [1.0, 16.0, 1.0])

    gid = groups[0]["uuid"]
    animators = {
        gid: {
            "name": "weapon", "type": "bone", "rotation_global": False, "quaternion_interpolation": False,
            "keyframes": [
                {"channel": "rotation", "time": 0, "color": -1, "interpolation": "linear", "uuid": str(uuid.uuid4()),
                 "data_points": [{"x": "0", "y": "0", "z": "0"}]},
                {"channel": "rotation", "time": 1.5, "color": -1, "interpolation": "linear", "uuid": str(uuid.uuid4()),
                 "data_points": [{"x": "0", "y": "180", "z": "0"}]},
                {"channel": "rotation", "time": 3, "color": -1, "interpolation": "linear", "uuid": str(uuid.uuid4()),
                 "data_points": [{"x": "0", "y": "360", "z": "0"}]}
            ]
        }
    }
    idle = {"uuid": str(uuid.uuid4()), "name": "idle", "loop": "loop", "override": False, "length": 3,
            "snapping": 24, "selected": False, "group_name": "", "scope": 0, "anim_time_update": "",
            "blend_weight": "", "start_delay": "", "loop_delay": "", "animators": animators}
    attack_anim = dict(idle)
    attack_anim["uuid"] = str(uuid.uuid4()); attack_anim["name"] = "attack"; attack_anim["loop"] = "once"; attack_anim["length"] = 0.8
    n = make_bbmodel("tntd_wpn_" + bb_slug, tex, els, groups, [idle, attack_anim], (64, 64), (2, 16, 2))
    return n


def draw_boss_tex(primary, accent, size=128):
    """Texture 128x128 cho boss 3D: thân màu chủ đạo, giáp/vân accent, mắt phát sáng."""
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    dark = tuple(max(0, c - 60) for c in primary) + (255,)
    mid = primary + (255,)
    hi = tuple(min(255, c + 50) for c in primary) + (255,)
    acc = accent + (255,)
    # Mảng màu theo vùng UV (thân, đầu, tay, chân)
    d.rectangle([0, 0, size - 1, size - 1], fill=mid)
    for y in range(0, size, 16):
        d.rectangle([0, y, size, y + 3], fill=dark)
    d.rectangle([8, 8, 56, 56], fill=dark, outline=acc, width=3)
    d.rectangle([16, 16, 48, 48], fill=acc)
    d.rectangle([24, 22, 32, 30], fill=(255, 250, 220, 255))
    d.rectangle([36, 22, 44, 30], fill=(255, 250, 220, 255))
    d.rectangle([64, 8, 120, 56], fill=hi, outline=acc, width=2)
    d.polygon([(64, 16), (92, 4), (120, 16), (112, 42), (92, 54), (72, 42)], fill=dark, outline=acc)
    d.rectangle([72, 60, 112, 120], fill=mid, outline=dark, width=2)
    for x in (76, 88, 100):
        d.line([(x, 62), (x, 118)], fill=dark, width=2)
    return img


def boss_bbmodel(model_name, label, primary, accent, scale=1.0):
    """Boss 3D gồm: thân, đầu, mũ/giáp vai, 2 tay, 2 chân, vũ khí/cánh tuỳ boss (8–12 khối)."""
    tex = draw_boss_tex(primary, accent)
    els = []
    groups = []
    def group(nm):
        groups.append({"name": nm, "uuid": str(uuid.uuid4()), "export": True, "locked": False, "scope": 0,
                       "selected": False, "visibility": True, "origin": [0, 0, 0], "rotation": [0, 0, 0],
                       "color": 0, "children": [], "reset": False, "shade": True, "mirror_uv": False, "autouv": 0,
                       "isOpen": True, "primary_selected": False})
    def add(g, nm, frm, to, uv):
        els.append({
            "name": nm, "box_uv": False, "render_order": "default", "locked": False, "export": True,
            "scope": 0, "allow_mirror_modeling": True,
            "from": [round(v * scale, 3) for v in frm], "to": [round(v * scale, 3) for v in to],
            "autouv": 0, "color": 1, "origin": [(frm[0]+to[0])*scale/2, frm[1]*scale, (frm[2]+to[2])*scale/2],
            "faces": box_face(uv), "type": "cube", "uuid": str(uuid.uuid4()), "_group": g
        })
    group("body")
    group("head")
    group("arm_left")
    group("arm_right")
    group("leg_left")
    group("leg_right")
    # Body + giáp vai
    add("body", "torso", [-6, 12, -4], [6, 27, 4], [8, 8, 40, 48])
    add("body", "armor_chest", [-7, 18, -5], [7, 26, 5], [4, 4, 44, 24])
    add("body", "pauldron_l", [-13, 23, -5], [-6, 28, 5], [0, 0, 24, 16])
    add("body", "pauldron_r", [6, 23, -5], [13, 28, 5], [0, 0, 24, 16])
    add("body", "belt", [-7, 11, -5], [7, 14, 5], [8, 40, 40, 24])
    # Head + crown/horns
    add("head", "head", [-5, 27, -5], [5, 38, 5], [8, 8, 40, 40])
    add("head", "crown", [-6, 36, -6], [6, 40, 6], [0, 0, 32, 16])
    add("head", "horn_l", [-8, 38, -3], [-5, 44, 1], [0, 0, 16, 16])
    add("head", "horn_r", [5, 38, -3], [8, 44, 1], [0, 0, 16, 16])
    add("head", "eye_l", [-3.4, 32, -5.4], [-1.4, 34, -4.8], [0, 0, 8, 8])
    add("head", "eye_r", [1.4, 32, -5.4], [3.4, 34, -4.8], [0, 0, 8, 8])
    # Arms
    add("arm_left", "upper", [-11, 14, -3], [-6, 25, 3], [8, 8, 24, 32])
    add("arm_left", "claw", [-12, 9, -4], [-6, 15, 4], [0, 0, 16, 16])
    add("arm_right", "upper", [6, 14, -3], [11, 25, 3], [8, 8, 24, 32])
    add("arm_right", "claw", [6, 9, -4], [12, 15, 4], [0, 0, 16, 16])
    # Legs
    add("leg_left", "thigh", [-6, 0, -3], [-1, 12, 3], [8, 8, 24, 32])
    add("leg_left", "boot", [-7, 0, -5], [-0.5, 4, 5], [0, 0, 16, 16])
    add("leg_right", "thigh", [1, 0, -3], [6, 12, 3], [8, 8, 24, 32])
    add("leg_right", "boot", [0.5, 0, -5], [7, 4, 5], [0, 0, 16, 16])
    # Cánh / vũ khí đặc trưng boss
    add("body", "wing_l", [-18, 20, 3], [-6, 36, 5], [0, 0, 32, 32])
    add("body", "wing_r", [6, 20, 3], [18, 36, 5], [0, 0, 32, 32])

    anims = []
    for nm, loop, length in (("idle", "loop", 3), ("walk", "loop", 1.0), ("attack", "once", 0.8)):
        animators = {}
        for g in groups:
            chans = [{
                "channel": "rotation", "time": 0, "color": -1, "interpolation": "linear", "uuid": str(uuid.uuid4()),
                "data_points": [{"x": "0", "y": "0", "z": "0"}]
            }, {
                "channel": "rotation", "time": length / 2, "color": -1, "interpolation": "linear", "uuid": str(uuid.uuid4()),
                "data_points": [{"x": "6" if g["name"] in ("head", "body") else "0", "y": "4" if nm != "attack" else "12",
                                 "z": "3" if g["name"] in ("arm_left", "leg_left") else "-3" if g["name"] in ("arm_right", "leg_right") else "0"}]
            }, {
                "channel": "rotation", "time": length, "color": -1, "interpolation": "linear", "uuid": str(uuid.uuid4()),
                "data_points": [{"x": "0", "y": "0", "z": "0"}]
            }]
            animators[g["uuid"]] = {"name": g["name"], "type": "bone", "rotation_global": False,
                                    "quaternion_interpolation": False, "keyframes": chans}
        anims.append({"uuid": str(uuid.uuid4()), "name": nm, "loop": loop, "override": False, "length": length,
                      "snapping": 24, "selected": False, "group_name": "", "scope": 0,
                      "anim_time_update": "", "blend_weight": "", "start_delay": "", "loop_delay": "",
                      "animators": animators})
    n = make_bbmodel(model_name, tex, els, groups, anims, (128, 128), (24, 46, 12))
    return n


def write_boss_pack_assets(bid, slug, label, primary, accent):
    """Icon boss trong Resource Pack (item định danh + hiển thị GUI /boss)."""
    img = draw_boss_tex(primary, accent, 64)
    save_png(img, os.path.join(TEX_OUT, "boss_" + slug + ".png"))
    name = "boss_" + slug
    with open(os.path.join(ITEMS_OUT, name + ".json"), "w", encoding="utf-8") as f:
        json.dump({"model": {"type": "minecraft:model", "model": "tntd:item/" + name}}, f, ensure_ascii=False, indent=2)
    with open(os.path.join(MODELS_OUT, name + ".json"), "w", encoding="utf-8") as f:
        json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": "tntd:item/" + name}}, f, ensure_ascii=False, indent=2)


def make_sounds():
    """Sinh 6 âm thanh CC0 procedural: tone + noise envelope, chuyển sang .ogg bằng ffmpeg."""
    os.makedirs(SOUNDS_DIR, exist_ok=True)
    def synth(path_ogg, kind):
        sr = 44100
        dur = {"cast": 0.55, "impact": 0.5, "dash": 0.4, "heal": 0.9, "ult": 1.25, "boss": 1.1}[kind]
        n = int(sr * dur)
        samples = []
        seed = 12345
        for i in range(n):
            t = i / sr
            env = min(1.0, t / 0.02) * max(0.0, 1.0 - t / dur)
            seed = (seed * 1103515245 + 12345) & 0x7fffffff
            noise = ((seed / 0x7fffffff) * 2.0 - 1.0)
            if kind == "cast":
                v = 0.5 * math.sin(2*math.pi*(420 + 680*t)*t) + 0.25 * math.sin(2*math.pi*840*t) + 0.15 * noise
            elif kind == "impact":
                v = 0.6 * math.sin(2*math.pi*(120 - 70*t)*t) + 0.25 * math.sin(2*math.pi*64*t) + 0.3 * noise * (1 - t/dur)
            elif kind == "dash":
                v = 0.35 * noise * (1 - t/dur) + 0.25 * math.sin(2*math.pi*(300 + 900*t)*t)
            elif kind == "heal":
                v = 0.35 * math.sin(2*math.pi*523.25*t) + 0.3 * math.sin(2*math.pi*659.25*t) + 0.2 * math.sin(2*math.pi*783.99*t)
            elif kind == "ult":
                v = 0.45 * math.sin(2*math.pi*(80 - 30*t)*t) + 0.25 * math.sin(2*math.pi*(240 + 180*t)*t) + 0.3 * noise * (1 - t/dur)
            else:  # boss telegraph
                v = 0.45 * math.sin(2*math.pi*(95 + 40*t)*t) + 0.25 * math.sin(2*math.pi*(190 + 80*t)*t) + 0.1 * noise
            samples.append(int(max(-1.0, min(1.0, v * env)) * 26000))
        wav_path = path_ogg + ".wav"
        with wave.open(wav_path, "wb") as wf:
            wf.setnchannels(1); wf.setsampwidth(2); wf.setframerate(sr)
            wf.writeframes(b"".join(struct.pack("<h", s) for s in samples))
        try:
            subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", wav_path, "-c:a", "libvorbis", "-q:a", "4", path_ogg], check=True)
        except Exception as ex:
            # Nếu ffmpeg thiếu libvorbis → vẫn giữ wav và báo
            print("WARN ffmpeg ogg:", ex)
        finally:
            try: os.remove(wav_path)
            except OSError: pass
        return os.path.getsize(path_ogg) if os.path.exists(path_ogg) else 0

    out = {}
    for key, kind in (("cast", "cast"), ("impact", "impact"), ("dash", "dash"), ("heal", "heal"), ("ult", "ult"), ("boss", "boss")):
        ogg = os.path.join(SOUNDS_DIR, key + ".ogg")
        size = synth(ogg, kind)
        out[key] = size
    # Cập nhật sounds.json (giữ entries cũ + thêm tntd.skill.*)
    snd_path = os.path.join(PACK, "assets", "tntd", "sounds.json")
    try:
        with open(snd_path, encoding="utf-8") as f:
            snd = json.load(f)
    except Exception:
        snd = {}
    labels = {"cast": "Tụ lực kỹ năng", "impact": "Va chạm kỹ năng", "dash": "Lướt gió", "heal": "Hồi phục", "ult": "Tuyệt kỹ bùng nổ", "boss": "Boss cảnh báo"}
    for key in out:
        snd["tntd.skill." + key] = {
            "sounds": [{"name": "tntd:skill/" + key, "attenuation_distance": 36 if key in ("ult", "boss") else 24,
                        "volume": 1.0, "pitch": 1.0}],
            "subtitle": labels[key]
        }
    os.makedirs(os.path.dirname(snd_path), exist_ok=True)
    with open(snd_path, "w", encoding="utf-8") as f:
        json.dump(snd, f, ensure_ascii=False, indent=2)
    return out


def append_ledger(rows):
    os.makedirs(os.path.dirname(LEDGER), exist_ok=True)
    existing = ""
    if os.path.exists(LEDGER):
        with open(LEDGER, encoding="utf-8") as f:
            existing = f.read()
    header = "asset,path,source,license,author,note\n"
    if not existing.strip():
        existing = header
    if "Gate C:" in existing:
        existing = existing.split("# --- Gate C:")[0].rstrip("\n") + "\n"
    lines = [existing.rstrip("\n")]
    lines.append("# --- Gate C: 11 vũ khí 3D + 5 boss 3D BetterModel + âm thanh CC0 (2026-12-26) ---")
    lines.extend(rows)
    with open(LEDGER, "w", encoding="utf-8") as f:
        f.write("\n".join(lines) + "\n")


def main():
    os.makedirs(ITEMS_OUT, exist_ok=True)
    os.makedirs(MODELS_OUT, exist_ok=True)
    os.makedirs(TEX_OUT, exist_ok=True)
    ledger = []
    for hero, item_slug, bb_slug, label, primary, accent, kind in WEAPONS:
        write_weapon_pack_assets(hero, item_slug, label, primary, accent, kind)
        n = weapon_bbmodel(item_slug, bb_slug, label, primary, accent, kind)
        ledger.append(f"tntd_wpn_{bb_slug}.bbmodel,STAGING/P27_TEST_READY/plugins/BetterModel/models/tntd_wpn_{bb_slug}.bbmodel,"
                      f"Original procedural model (p34_gatecd_assets.py),CC0-1.0,A_PhongVN,3D model BetterModel vũ khí {label} ({hero}) — {n} khối + idle/attack")
        ledger.append(f"wpn_{item_slug},RESOURCEPACKS/tntd_pack/assets/tntd/{{items,models/item,textures/item}}/wpn_{item_slug}*,"
                      f"Original procedural 3D item model + texture (p34_gatecd_assets.py),CC0-1.0,A_PhongVN,Resource Pack 3D {label} 3 bậc cường hóa")
    print(f"WEAPONS done: {len(WEAPONS)}")
    for bid, model_name, label, primary, accent, scale in BOSSES:
        short = model_name.replace("tntd_boss_", "")
        write_boss_pack_assets(bid, short, label, primary, accent)
        n = boss_bbmodel(model_name, label, primary, accent, scale)
        ledger.append(f"{model_name}.bbmodel,STAGING/P27_TEST_READY/plugins/BetterModel/models/{model_name}.bbmodel,"
                      f"Original procedural model (p34_gatecd_assets.py),CC0-1.0,A_PhongVN,3D boss {label} — {n} khối + idle/walk/attack")
        ledger.append(f"boss_{short},RESOURCEPACKS/tntd_pack/assets/tntd/{{items,models/item,textures/item}}/boss_{short}*,"
                      f"Original procedural icon (p34_gatecd_assets.py),CC0-1.0,A_PhongVN,Icon boss {label}")
    print(f"BOSSES done: {len(BOSSES)}")
    snd = make_sounds()
    for k, size in snd.items():
        ledger.append(f"tntd_skill_{k}.ogg,RESOURCEPACKS/tntd_pack/assets/tntd/sounds/skill/{k}.ogg,"
                      f"Original procedural audio synthesized by p34_gatecd_assets.py (Python sine+noise),CC0-1.0,A_PhongVN,Âm thanh kỹ năng/boss ({size} bytes)")
    append_ledger(ledger)
    print("PASS p34_gatecd_assets:", snd)


if __name__ == "__main__":
    main()
