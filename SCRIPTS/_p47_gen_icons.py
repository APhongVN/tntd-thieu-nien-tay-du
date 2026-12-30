# -*- coding: utf-8 -*-
"""Sinh icon 16x16 pixel-art thực thụ cho các model còn là 'tờ giấy' hoặc thiếu (skill_slot_1..4,
flag_weapon_*, boss_*, race_*, se_book_*, card_* mới) — đủ khác biệt, đúng màu chủ đề."""
from pathlib import Path
from PIL import Image, ImageDraw
import json

root = Path(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\RESOURCEPACKS\tntd_pack\assets\tntd")
tex = root / "textures/item"
items = root / "items"
models = root / "models/item"
tex.mkdir(parents=True, exist_ok=True)
items.mkdir(parents=True, exist_ok=True)
models.mkdir(parents=True, exist_ok=True)

def ensure_meta(name, parent="minecraft:item/generated"):
    ij = items / f"{name}.json"
    if not ij.exists():
        ij.write_text(json.dumps({"model": {"type": "minecraft:model", "model": f"tntd:item/{name}"}}), encoding="utf-8")
    mj = models / f"{name}.json"
    if not mj.exists():
        mj.write_text(json.dumps({"parent": parent, "textures": {"layer0": f"tntd:item/{name}"}}), encoding="utf-8")

def save(name, img):
    img.save(tex / f"{name}.png")
    ensure_meta(name)

def new():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))

def outline_rect(d, box, fill, outline):
    d.rectangle(box, fill=fill, outline=outline)

def skill_slot(idx, c1, c2, c3):
    im = new(); d = ImageDraw.Draw(im)
    # ornate circular formation / rune medallion with distinct card shape
    # outer ring
    for (x, y) in [(7,1),(8,1),(6,2),(9,2),(5,3),(10,3),(4,4),(11,4),(3,5),(12,5),(2,6),(13,6),
                   (2,9),(13,9),(3,10),(12,10),(4,11),(11,11),(5,12),(10,12),(6,13),(9,13),(7,14),(8,14)]:
        d.point((x, y), fill=c2)
    # inner filled diamond
    for y in range(16):
        for x in range(16):
            if abs(x-7.5)+abs(y-7.5) <= 5.2:
                d.point((x, y), fill=c1)
    # center glyph per slot
    if idx == 1:   # Hỏa: flame tongue
        for y in range(4, 12):
            w = 1 if y < 6 else (2 if y < 9 else 3)
            for x in range(8-w, 7+w+1):
                d.point((x, y), fill=c3)
        d.point((7,6), fill=(255,255,230,255)); d.point((8,5), fill=(255,255,230,255))
    elif idx == 2: # Băng: 6-point snowflake
        d.line((7,3,7,12), fill=c3); d.line((3,7,12,7), fill=c3)
        d.line((5,5,10,10), fill=c3); d.line((10,5,5,10), fill=c3)
        d.point((7,7), fill=(240,250,255,255)); d.point((8,8), fill=(240,250,255,255))
    elif idx == 3: # Lôi: lightning zigzag
        pts = [(9,3),(6,7),(9,7),(6,12)]
        d.line((9,3,7,7), fill=c3, width=2); d.line((7,7,10,7), fill=c3, width=2); d.line((10,7,7,12), fill=c3, width=2)
        d.point((8,5), fill=(255,255,255,255))
    else:          # Thánh: four-point holy star
        d.line((7,3,7,12), fill=c3, width=2); d.line((3,7,12,7), fill=c3, width=2)
        for (x,y) in [(6,6),(7,6),(8,6),(9,6),(6,7),(7,7),(8,7),(9,7),(6,8),(7,8),(8,8),(9,8)]: d.point((x,y), fill=(255,248,200,255))
    # corner studs
    for (x,y) in [(2,2),(13,2),(2,13),(13,13)]: d.point((x,y), fill=c3)
    save(f"skill_slot_{idx}", im)

skill_slot(1, (200,35,60,255), (255,170,60,255), (255,240,190,255))
skill_slot(2, (30,130,210,255), (110,220,255,255), (235,250,255,255))
skill_slot(3, (110,55,200,255), (190,150,255,255), (255,245,200,255))
skill_slot(4, (200,150,20,255), (255,225,110,255), (255,255,240,255))

# Flag weapons: distinct diagonal banner on pole with different cloth pattern + emblem color
def flag_weapon(name, cloth1, cloth2, trim, emblem):
    im = new(); d = ImageDraw.Draw(im)
    # pole
    for y in range(1, 16): d.point((3, y), fill=(120, 92, 55, 255)); d.point((4, y), fill=(190, 155, 95, 255))
    d.point((3, 0), fill=(240, 220, 150, 255)); d.point((4, 0), fill=(240, 220, 150, 255))
    # banner rectangle 5..13
    for y in range(2, 12):
        for x in range(5, 14):
            c = cloth1 if ((x + y) % 2 == 0) else cloth2
            d.point((x, y), fill=c)
        d.point((13, y), fill=trim)
    for x in range(5, 14):
        d.point((x, 2), fill=trim); d.point((x, 11), fill=trim)
    # swallowtail cut
    for y in (4,5,8,9):
        d.point((13, y), fill=(0,0,0,0))
        d.point((12, y), fill=(0,0,0,0))
    # emblem
    for (x,y) in [(8,6),(9,6),(8,7),(9,7),(8,5),(9,8),(7,7),(10,6)]:
        d.point((x,y), fill=emblem)
    # pole tip
    d.point((3,1), fill=trim); d.point((4,1), fill=trim)
    save(name, im)

flag_weapon("flag_weapon_default", (190, 70, 40, 255), (140, 45, 25, 255), (240, 200, 90, 255), (255, 235, 160, 255))
flag_weapon("flag_weapon_hoaquason", (240, 140, 50, 255), (190, 80, 30, 255), (255, 220, 120, 255), (255, 245, 210, 255))
flag_weapon("flag_weapon_longcung", (30, 110, 190, 255), (20, 70, 140, 255), (130, 220, 255, 255), (230, 250, 255, 255))
flag_weapon("flag_weapon_diaphu", (90, 50, 140, 255), (50, 30, 90, 255), (190, 140, 240, 255), (240, 220, 255, 255))
flag_weapon("flag_weapon_thiendinh", (220, 180, 60, 255), (170, 120, 30, 255), (255, 245, 180, 255), (255, 255, 240, 255))
flag_weapon("flag_weapon_taythien", (230, 200, 90, 255), (210, 160, 60, 255), (255, 250, 210, 255), (255, 255, 245, 255))

# Race icons: distinct emblem per race
def race_icon(key, c1, c2, kind):
    im = new(); d = ImageDraw.Draw(im)
    for y in range(2, 14):
        for x in range(2, 14):
            if abs(x-7.5)+abs(y-7.5) <= 6.3:
                d.point((x,y), fill=c2)
    for y in range(4, 12):
        for x in range(4, 12):
            if abs(x-7.5)+abs(y-7.5) <= 4.2:
                d.point((x,y), fill=c1)
    if kind == "nhan":
        d.line((7,4,7,11), fill=(255,255,255,255)); d.line((4,7,11,7), fill=(255,255,255,255))
    elif kind == "yeu":
        for x in (5,9,6,10,7,11): d.line((x,5,x,10), fill=(255,255,255,255))
    elif kind == "tien":
        d.polygon([(7,4),(10,7),(7,11),(4,7)], outline=(255,255,255,255))
    elif kind == "phat":
        d.ellipse((5,5,10,10), outline=(255,255,255,255))
        d.point((7,7), fill=(255,255,255,255)); d.point((8,8), fill=(255,255,255,255))
    elif kind == "long":
        d.line((4,10,10,4), fill=(255,255,255,255), width=2); d.line((4,6,8,10), fill=(255,255,255,255), width=2)
    elif kind == "than":
        for (x,y) in [(7,4),(8,4),(6,5),(9,5),(5,6),(10,6),(6,8),(9,8),(5,9),(10,9),(7,11),(8,11)]: d.point((x,y), fill=(255,255,255,255))
    else: # quy
        d.line((5,5,10,10), fill=(255,255,255,255), width=2); d.line((10,5,5,10), fill=(255,255,255,255), width=2)
    save(f"race_{key}", im)

race_icon("nhan", (120, 140, 160, 255), (70, 85, 105, 255), "nhan")
race_icon("yeu", (60, 160, 70, 255), (30, 90, 40, 255), "yeu")
race_icon("tien", (80, 190, 230, 255), (30, 120, 170, 255), "tien")
race_icon("phat", (230, 190, 60, 255), (150, 110, 20, 255), "phat")
race_icon("long", (60, 170, 190, 255), (20, 90, 120, 255), "long")
race_icon("than", (220, 140, 40, 255), (130, 70, 10, 255), "than")
race_icon("quy", (150, 70, 180, 255), (80, 30, 110, 255), "quy")

# Se book models distinct covers (10 top-tier + tiers)
def book(name, c1, c2, rune):
    im = new(); d = ImageDraw.Draw(im)
    # cover
    d.rectangle((3, 2, 12, 13), fill=c1, outline=c2)
    for y in range(3, 13):
        d.point((3, y), fill=(230, 220, 190, 255))  # spine pages
        d.point((4, y), fill=c2)
    # corners
    for (x,y) in [(11,3),(11,12),(3,3),(3,12)]: d.point((x,y), fill=(255,230,120,255))
    # rune center
    if rune == "fire": pts=[(8,5),(7,6),(8,7),(7,8),(8,9),(9,8),(9,6)]
    elif rune == "ice": pts=[(8,5),(8,6),(8,7),(8,8),(8,9),(6,7),(7,7),(9,7),(10,7)]
    elif rune == "blood": pts=[(8,6),(7,7),(8,8),(9,7),(8,7)]
    elif rune == "light": pts=[(9,5),(8,6),(8,7),(9,7),(8,8),(7,9)]
    elif rune == "wind": pts=[(7,6),(8,6),(9,6),(9,7),(8,7),(7,8),(8,8),(9,8)]
    elif rune == "nature": pts=[(8,8),(7,7),(8,6),(9,7),(7,9),(8,9)]
    else: pts=[(8,6),(7,7),(8,8),(9,7),(8,7)]
    for x,y in pts: d.point((x,y), fill=(255,245,195,255))
    save(name, im)

book("se_book_mythic", (150, 85, 20, 255), (90, 45, 10, 255), "fire")
book("se_book_epic", (110, 50, 150, 255), (60, 25, 90, 255), "light")
book("se_book_rare", (30, 110, 150, 255), (15, 60, 90, 255), "wind")
book("se_book_uncommon", (35, 120, 60, 255), (15, 70, 35, 255), "nature")
book("se_book_fire", (180, 50, 30, 255), (100, 25, 15, 255), "fire")
book("se_book_ice", (70, 150, 200, 255), (30, 80, 130, 255), "ice")
book("se_book_blood", (140, 20, 40, 255), (80, 10, 20, 255), "blood")
book("se_book_lightning", (60, 80, 190, 255), (30, 40, 110, 255), "light")
book("se_book_wind", (70, 160, 140, 255), (30, 90, 80, 255), "wind")
book("se_book_nature", (70, 130, 40, 255), (35, 75, 20, 255), "nature")

# Boss icons distinct
def boss(name, c1, c2, mark):
    im = new(); d = ImageDraw.Draw(im)
    d.ellipse((2,2,13,13), fill=c1, outline=c2)
    for (x,y) in mark: d.point((x,y), fill=(255,245,200,255))
    save(name, im)

boss("boss_honthe_mavuong", (120, 25, 25, 255), (240, 170, 60, 255), [(5,6),(6,6),(9,6),(10,6),(7,8),(8,8),(6,10),(9,10)])
boss("boss_dalong", (20, 80, 130, 255), (110, 220, 255, 255), [(5,7),(10,7),(7,5),(8,5),(7,8),(8,8),(6,10),(9,10)])
boss("boss_hacbach_vothuong", (50, 40, 80, 255), (200, 180, 255, 255), [(6,5),(9,5),(7,9),(8,9),(5,8),(10,7)])
boss("boss_culinhthan", (140, 100, 20, 255), (255, 230, 120, 255), [(7,4),(8,4),(6,6),(9,6),(5,7),(10,7),(7,9),(8,9),(6,11),(9,11)])
boss("boss_daibang_kimsidieu", (30, 30, 30, 255), (255, 190, 40, 255), [(5,5),(10,5),(7,7),(8,7),(6,9),(9,9),(7,11),(8,11)])

# New card textures (20 cards)
card_colors = [
    ("card_linh_thach", (240, 200, 70), (140, 90, 10)),
    ("card_truong_tho", (120, 220, 100), (40, 110, 30)),
    ("card_phuc_lanh", (130, 230, 170), (25, 110, 70)),
    ("card_bao_ngoc", (90, 190, 240), (20, 80, 140)),
    ("card_tu_vi", (170, 140, 240), (80, 40, 160)),
    ("card_hoa_qua", (250, 150, 60), (150, 60, 20)),
    ("card_long_cung", (100, 230, 240), (20, 110, 140)),
    ("card_dia_phu", (170, 120, 250), (70, 30, 140)),
    ("card_thien_dinh", (250, 230, 100), (150, 110, 10)),
    ("card_tay_thien", (250, 220, 150), (190, 80, 150)),
    ("card_ngu_hanh", (250, 140, 140), (150, 30, 30)),
    ("card_tu_dao", (140, 190, 250), (30, 70, 180)),
    ("card_tuyet_anh", (200, 240, 255), (50, 140, 210)),
    ("card_hoa_diem", (250, 90, 100), (130, 10, 30)),
    ("card_dai_thanh", (250, 210, 60), (180, 80, 20)),
    ("card_ngoc_de", (255, 240, 130), (200, 160, 20)),
    ("card_phat_quang", (255, 240, 190), (210, 150, 40)),
    ("card_hac_de", (140, 150, 170), (180, 40, 40)),
    ("card_sang_the", (255, 220, 80), (200, 150, 30)),
    ("card_hy_van", (255, 240, 180), (240, 190, 40)),
]
for name, c1, c2 in card_colors:
    im = new(); d = ImageDraw.Draw(im)
    d.rectangle((2, 1, 13, 14), fill=c2, outline=(255, 230, 130, 255))
    d.rectangle((4, 3, 11, 12), fill=c1)
    # card symbol diamond
    for y in range(5, 11):
        for x in range(5, 11):
            if abs(x-7.5)+abs(y-7.5) <= 2.6: d.point((x,y), fill=(255,255,255,255) if name in ("card_hy_van","card_sang_the") else (30,30,30,255))
    save(name, im)

# Also update realm_* item jsons referenced by WorldHubGui if missing
for rid, c1, c2 in [("realm_hoaquason",(60,160,70,255),(20,90,40,255)),("realm_longcung",(30,120,190,255),(20,60,120,255)),
                    ("realm_diaphu",(110,50,160,255),(50,20,80,255)),("realm_thiendinh",(230,190,60,255),(140,100,10,255)),
                    ("realm_taythien",(240,210,110,255),(170,120,40,255))]:
    if not (tex / f"{rid}.png").exists():
        im = new(); d = ImageDraw.Draw(im)
        d.ellipse((2,2,13,13), fill=c1, outline=c2); d.ellipse((5,5,10,10), fill=(255,245,200,255))
        save(rid, im)
print("icons generated")
