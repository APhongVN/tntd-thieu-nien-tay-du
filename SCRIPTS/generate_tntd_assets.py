#!/usr/bin/env python3
"""generate_tntd_assets.py — sinh PIXEL-ART gốc 100% (CC0) bằng Pillow cho TNTD pack (IDEA-0761..0792).
Không dùng asset bản quyền bên ngoài; mọi hình đều vẽ bằng thuật toán (đa giác/đường/hình học) trên nền trong suốt.
Xuất vào RESOURCEPACKS/tntd_pack/assets/tntd/textures/... + items/models JSON + badge font atlas.
"""
import json, math, os, random, sys
from PIL import Image, ImageDraw

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
PACK = os.path.join(ROOT, "RESOURCEPACKS", "tntd_pack")
TEX = os.path.join(PACK, "assets", "tntd", "textures")
ITEMS_OUT = os.path.join(PACK, "assets", "tntd", "items")
MODELS_OUT = os.path.join(PACK, "assets", "tntd", "models", "item")

PAL = {
    "ngoc_bich": (46, 204, 154), "chu_sa": (217, 72, 47), "vang_co": (230, 193, 90),
    "huyen_thach": (59, 63, 82), "ngoc_lam": (79, 179, 232), "tu_dang": (155, 93, 229),
    "hong_lien": (255, 122, 168), "trang_ngoc": (243, 241, 231), "den": (28, 30, 40),
    "xanh_la": (126, 217, 87), "cam": (255, 150, 60), "tim": (190, 140, 255),
    "bac": (200, 210, 225), "nau": (140, 96, 56), "may": (170, 180, 200)
}

def blank(n=16):
    return Image.new("RGBA", (n, n), (0, 0, 0, 0))

def save(img, rel):
    p = os.path.join(TEX, rel)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    img.save(p, "PNG")
    return p

def draw_rock(c, hi, low):
    img = blank(); d = ImageDraw.Draw(img)
    d.polygon([(4, 13), (2, 8), (6, 4), (11, 4), (14, 9), (12, 13)], fill=c + (255,), outline=(20, 20, 30, 255))
    d.polygon([(5, 9), (7, 6), (10, 6), (9, 9)], fill=hi + (255,))
    d.line([(9, 9), (12, 11), (11, 13)], fill=low + (255,), width=1)
    return img

def draw_crystal(c, hi):
    img = blank(); d = ImageDraw.Draw(img)
    d.polygon([(8, 2), (12, 7), (8, 14), (4, 7)], fill=c + (255,), outline=(255, 255, 255, 200))
    d.line([(8, 3), (8, 13)], fill=hi + (255,), width=1)
    d.line([(5, 7), (11, 7)], fill=hi + (200,), width=1)
    return img

def draw_herb(c, hi):
    img = blank(); d = ImageDraw.Draw(img)
    d.line([(8, 14), (8, 8)], fill=PAL["nau"] + (255,), width=1)
    d.ellipse([(3, 4), (8, 9)], fill=c + (255,), outline=(20, 20, 30, 255))
    d.ellipse([(8, 3), (13, 8)], fill=c + (255,), outline=(20, 20, 30, 255))
    d.ellipse([(5, 3), (9, 7)], fill=hi + (255,))
    return img

def draw_paper(c, mark):
    img = blank(); d = ImageDraw.Draw(img)
    d.rectangle([3, 2, 12, 14], fill=c + (255,), outline=(120, 90, 50, 255))
    for y in (5, 8, 11):
        d.line([(5, y), (10, y)], fill=mark + (255,), width=1)
    return img

def draw_pill(c, hi):
    img = blank(); d = ImageDraw.Draw(img)
    d.ellipse([3, 4, 13, 14], fill=c + (255,), outline=(20, 20, 30, 255))
    d.rectangle([6, 2, 10, 5], fill=PAL["nau"] + (255,), outline=(20, 20, 30, 255))
    d.ellipse([5, 6, 8, 9], fill=hi + (255,))
    return img

def draw_dan(c):
    img = blank(); d = ImageDraw.Draw(img)
    d.ellipse([3, 3, 13, 13], fill=c + (255,), outline=(255, 255, 255, 220))
    d.ellipse([6, 6, 10, 10], fill=(255, 255, 255, 230))
    return img

def draw_orb(c):
    img = blank(); d = ImageDraw.Draw(img)
    d.ellipse([2, 2, 14, 14], fill=c + (230,), outline=(20, 20, 30, 255), width=2)
    d.ellipse([5, 5, 8, 8], fill=(255, 255, 255, 240))
    return img

# 27 nguyên liệu — tên khớp CraftItems.MATERIALS
MATERIALS = [
    ("DaoTien", "crystal", PAL["ngoc_lam"], PAL["trang_ngoc"]),
    ("LinhMoc", "herb", PAL["xanh_la"], PAL["trang_ngoc"]),
    ("HauMao", "orb", PAL["trang_ngoc"]),
    ("ThachNhu", "crystal", PAL["ngoc_bich"], PAL["trang_ngoc"]),
    ("LinhTuyen", "pill", PAL["tu_dang"], PAL["trang_ngoc"]),
    ("LongLan", "crystal", PAL["chu_sa"], PAL["vang_co"]),
    ("TranChau", "orb", PAL["ngoc_bich"]),
    ("SanHoHuyet", "herb", PAL["hong_lien"], PAL["trang_ngoc"]),
    ("HaiTamThiet", "rock", PAL["huyen_thach"], PAL["bac"], PAL["den"]),
    ("GiaoTieu", "pill", PAL["ngoc_lam"], PAL["trang_ngoc"]),
    ("MinhThiet", "rock", PAL["bac"], PAL["trang_ngoc"], PAL["huyen_thach"]),
    ("HonHoa", "orb", PAL["cam"]),
    ("BiNganHoa", "paper", PAL["trang_ngoc"], PAL["chu_sa"]),
    ("UMinhThach", "rock", PAL["huyen_thach"], PAL["tu_dang"], PAL["den"]),
    ("VongXuyenThuy", "crystal", PAL["ngoc_lam"], PAL["trang_ngoc"]),
    ("TinhThanSa", "rock", PAL["vang_co"], PAL["trang_ngoc"], PAL["cam"]),
    ("VanCam", "paper", PAL["hong_lien"], PAL["tu_dang"]),
    ("LoiTinh", "crystal", PAL["vang_co"], PAL["trang_ngoc"]),
    ("TienNgoc", "dan", PAL["ngoc_bich"]),
    ("CuuThienThiet", "rock", PAL["vang_co"], PAL["trang_ngoc"], PAL["chu_sa"]),
    ("BoDeTu", "herb", PAL["vang_co"], PAL["trang_ngoc"]),
    ("KimLienTu", "herb", PAL["vang_co"], PAL["hong_lien"]),
    ("XaLoi", "paper", PAL["trang_ngoc"], PAL["vang_co"]),
    ("PhanDiep", "herb", PAL["hong_lien"], PAL["tu_dang"]),
    ("PhatQuangSa", "crystal", PAL["trang_ngoc"], PAL["vang_co"]),
    ("YeuDan", "dan", PAL["chu_sa"]),
    ("ChanKinhTanPhien", "paper", PAL["vang_co"], PAL["chu_sa"]),
    ("XpPill", "pill", PAL["tu_dang"], PAL["hong_lien"]),
]

def make_material(name, kind, *cols):
    if kind == "crystal": return draw_crystal(cols[0], cols[1])
    if kind == "herb": return draw_herb(cols[0], cols[1])
    if kind == "paper": return draw_paper(cols[0], cols[1])
    if kind == "pill": return draw_pill(cols[0], cols[1])
    if kind == "dan": return draw_dan(cols[0])
    if kind == "orb": return draw_orb(cols[0])
    return draw_rock(cols[0], cols[1], cols[2])

# 10 vũ khí 32x32 — mỗi cái 3 bậc cường hóa (+0, +5, +9) với glow light_emission
WEAPONS = [
    ("ruyi_jingu_bang", PAL["vang_co"], "staff"),
    ("dinh_ba", PAL["bac"], "trident"),
    ("bat_qua_lo", PAL["tu_dang"], "orb"),
    ("ba_tieu_quat", PAL["ngoc_bich"], "fan"),
    ("phat_tran", PAL["trang_ngoc"], "staff"),
    ("hang_ma_truong", PAL["chu_sa"], "staff"),
    ("kim_lien", PAL["vang_co"], "flower"),
    ("cot_trao", PAL["trang_ngoc"], "claw"),
    ("thiet_bong", PAL["bac"], "staff"),
    ("tich_truong", PAL["vang_co"], "staff"),
]

def draw_weapon(kind, c, tier):
    S = 32
    img = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    hi = tuple(min(255, v + 60) for v in c)
    glow = (255, 240, 150) if tier >= 9 else (150, 230, 255) if tier >= 5 else None
    if kind == "staff":
        d.line([(14, 28), (18, 4)], fill=PAL["nau"] + (255,), width=3)
        d.rectangle([14, 2, 22, 8], fill=c + (255,), outline=(20, 20, 30, 255))
        d.rectangle([16, 4, 20, 6], fill=hi + (255,))
    elif kind == "trident":
        d.line([(16, 30), (16, 6)], fill=c + (255,), width=2)
        d.line([(10, 10), (16, 4), (22, 10)], fill=c + (255,), width=3)
        d.line([(16, 8), (16, 14)], fill=hi + (255,), width=2)
    elif kind == "orb":
        d.ellipse([6, 8, 26, 28], fill=c + (255,), outline=(20, 20, 30, 255), width=2)
        d.ellipse([12, 14, 20, 22], fill=hi + (255,))
    elif kind == "fan":
        d.pieslice([4, 2, 28, 26], 200, 340, fill=c + (255,), outline=(20, 20, 30, 255))
        d.line([(16, 26), (16, 10)], fill=PAL["nau"] + (255,), width=2)
    elif kind == "flower":
        for a in range(0, 360, 60):
            x = 16 + int(7 * math.cos(math.radians(a))); y = 16 + int(7 * math.sin(math.radians(a)))
            d.ellipse([x - 4, y - 4, x + 4, y + 4], fill=c + (255,), outline=(20, 20, 30, 255))
        d.ellipse([12, 12, 20, 20], fill=hi + (255,))
    elif kind == "claw":
        for i in range(3):
            d.line([(8 + i * 6, 26), (10 + i * 6, 6)], fill=c + (255,), width=2)
    if glow:
        d.ellipse([10, 10, 22, 22], outline=glow + (180,), width=1)
        d.point([(16, 2), (30, 16), (16, 30), (2, 16)], fill=glow + (220,))
    return img

def write_item_json(name, model):
    os.makedirs(ITEMS_OUT, exist_ok=True)
    with open(os.path.join(ITEMS_OUT, name + ".json"), "w", encoding="utf-8") as f:
        json.dump({"model": {"type": "minecraft:model", "model": model}}, f, ensure_ascii=False)

def write_model_json(name, tex):
    os.makedirs(MODELS_OUT, exist_ok=True)
    with open(os.path.join(MODELS_OUT, name + ".json"), "w", encoding="utf-8") as f:
        json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": tex}}, f, ensure_ascii=False)

def make_badges():
    # atlas 256x32 có 8 ô 32x32: badge [TNTD], [LT], [CĐ], + 5 rank glyph (chữ cái cách điệu đơn giản)
    atlas = Image.new("RGBA", (256, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(atlas)
    labels = [("[TNTD]", PAL["ngoc_bich"]), ("[LT]", PAL["vang_co"]), ("[CĐ]", PAL["ngoc_lam"]),
              ("R1", PAL["trang_ngoc"]), ("R2", PAL["ngoc_bich"]), ("R3", PAL["ngoc_lam"]),
              ("R4", PAL["tu_dang"]), ("R5", PAL["chu_sa"])]
    for i, (txt, col) in enumerate(labels):
        x0 = i * 32
        d.rounded_rectangle([x0 + 2, 4, x0 + 30, 28], radius=5, fill=PAL["huyen_thach"] + (255,), outline=col + (255,), width=2)
        d.text((x0 + 5, 11), txt, fill=col + (255,))
    p = os.path.join(TEX, "gui", "tntd_badges.png")
    os.makedirs(os.path.dirname(p), exist_ok=True)
    atlas.save(p, "PNG")
    return p

def main():
    count = 0
    for (name, kind, *cols) in MATERIALS:
        img = make_material(name, kind, *cols)
        save(img, os.path.join("item", "mat_" + name + ".png"))
        write_item_json("mat_" + name.lower(), "tntd:item/mat_" + name.lower())
        write_model_json("mat_" + name.lower(), "tntd:item/mat_" + name.lower())
        count += 1
    for (wid, col, kind) in WEAPONS:
        for tier in (0, 5, 9):
            img = draw_weapon(kind, col, tier)
            tname = "wpn_" + wid + ("" if tier == 0 else ("_t" + str(tier)))
            save(img, os.path.join("item", tname + ".png"))
            write_item_json(tname, "tntd:item/" + tname)
            write_model_json(tname, "tntd:item/" + tname)
            count += 1
    make_badges()
    # sound config chuẩn attenuation/pitch (IDEA-0792)
    snd = {
        "tntd.ui.click": {"sounds": [{"name": "minecraft:ui.button.click", "attenuation_distance": 8, "pitch": 0.95}], "subtitle": "Bấm giao diện"},
        "tntd.ui.confirm": {"sounds": [{"name": "minecraft:ui.toast.challenge_complete", "attenuation_distance": 12, "pitch": 1.0}], "subtitle": "Xác nhận"},
        "tntd.ui.error": {"sounds": [{"name": "minecraft:entity.villager.no", "attenuation_distance": 8, "pitch": 0.93}], "subtitle": "Lỗi thao tác"},
        "tntd.skill.cast": {"sounds": [{"name": "minecraft:entity.blaze.shoot", "attenuation_distance": 24, "pitch": 1.05}], "subtitle": "Thi triển kỹ năng"},
        "tntd.boss.telegraph": {"sounds": [{"name": "minecraft:entity.wither.spawn", "attenuation_distance": 40, "pitch": 0.93}], "subtitle": "Boss cảnh báo"}
    }
    with open(os.path.join(PACK, "assets", "tntd", "sounds.json"), "w", encoding="utf-8") as f:
        json.dump(snd, f, ensure_ascii=False, indent=2)
    # font badge JSON (bitmap provider)
    fdir = os.path.join(PACK, "assets", "tntd", "font")
    os.makedirs(fdir, exist_ok=True)
    with open(os.path.join(fdir, "tntd_badges.json"), "w", encoding="utf-8") as f:
        json.dump({"providers": [{"type": "bitmap", "file": "tntd:gui/tntd_badges.png", "ascent": 7, "height": 8,
                                  "chars": ["\uE000", "\uE001", "\uE002", "\uE003", "\uE004", "\uE005", "\uE006", "\uE007"]}]}, f, ensure_ascii=False, indent=2)
    # Blockbench .bbmodel mẫu hợp lệ (1 vũ khí mẫu + 1 boss mẫu) để nghệ sĩ mở chỉnh
    bb_dir = os.path.join(ROOT, "RESOURCEPACKS", "blockbench")
    os.makedirs(bb_dir, exist_ok=True)
    for nm, tex in (("weapon_ruyi_jingu_bang", "tntd:item/wpn_ruyi_jingu_bang.png"), ("boss_honthe_mavuong", "tntd:item/mat_YeuDan.png")):
        bb = {"meta": {"format_version": "4.10", "model_format": "java_block", "box_uv": False},
              "name": nm, "resolution": {"width": 16, "height": 16}, "elements": [
                  {"name": "body", "from": [6, 0, 6], "to": [10, 12, 10], "origin": [8, 0, 8],
                   "faces": {k: {"uv": [0, 0, 4, 4], "texture": 0} for k in ("north", "east", "south", "west", "up", "down")}}],
              "textures": [{"path": tex, "name": nm, "width": 16, "height": 16}]}
        with open(os.path.join(bb_dir, nm + ".bbmodel"), "w", encoding="utf-8") as f:
            json.dump(bb, f, ensure_ascii=False, indent=2)
    # license ledger
    ledger = os.path.join(ROOT, "DOCUMENTATION", "ASSET_LICENSE_LEDGER.csv")
    rows = ["asset,path,source,license,author,note"]
    rows.append(f"materials_27,RESOURCEPACKS/tntd_pack/assets/tntd/textures/item/mat_*.png,Original procedural artwork — TNTD (generate_tntd_assets.py),CC0-1.0,A_PhongVN,27 icon nguyên liệu 16x16 tự vẽ")
    rows.append(f"weapons_10x3,RESOURCEPACKS/tntd_pack/assets/tntd/textures/item/wpn_*.png,Original procedural artwork — TNTD (generate_tntd_assets.py),CC0-1.0,A_PhongVN,10 vũ khí 32x32 × 3 bậc cường hóa")
    rows.append(f"badges,RESOURCEPACKS/tntd_pack/assets/tntd/textures/gui/tntd_badges.png,Original procedural artwork — TNTD,CC0-1.0,A_PhongVN,Atlas badge/font 256x32")
    rows.append(f"blockbench_samples,RESOURCEPACKS/blockbench/*.bbmodel,Original procedural model — TNTD,CC0-1.0,A_PhongVN,Mẫu Blockbench chỉnh sửa được")
    with open(ledger, "w", encoding="utf-8") as f:
        f.write("\n".join(rows) + "\n")
    print(f"PASS generate_tntd_assets: {count} item textures + badge atlas + sounds + bbmodel")

if __name__ == "__main__":
    main()
