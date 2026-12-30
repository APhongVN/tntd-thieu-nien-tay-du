#!/usr/bin/env python3
"""p39_l3_icons.py — L3: sinh icon 2D gradient (64x64) + item/model JSON cho:
- 4 linh bài kỹ năng theo hệ: linh_bai_hoa (đỏ #F43F5E), linh_bai_bang (lam #38BDF8), linh_bai_loi (tím #A855F7), linh_bai_thanh (vàng #FACC15)
- 42 trang bị/vật phẩm chế tạo: craft_<id> (màu độ hiếm + ký hiệu loại)
- 30 Lệnh Bài Tướng: hero_token_<slug> (màu nhân vật + sao độ hiếm)
Ghi vào RESOURCEPACKS/tntd_pack/assets/tntd/{items,models/item,textures/item} + ledger.
"""
import json, math, os, re, unicodedata
from PIL import Image, ImageDraw, ImageFilter

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
PACK = os.path.join(ROOT, "RESOURCEPACKS", "tntd_pack", "assets", "tntd")
ITEMS = os.path.join(PACK, "items")
MODELS = os.path.join(PACK, "models", "item")
TEX = os.path.join(PACK, "textures", "item")
LEDGER = os.path.join(ROOT, "DOCUMENTATION", "ASSET_LICENSE_LEDGER.csv")

RARITY_HEX = {"COMMON": "#94A3B8", "UNCOMMON": "#34D399", "RARE": "#38BDF8", "EPIC": "#C084FC",
              "LEGENDARY": "#FACC15", "MYTHIC": "#F472B6", "WARNING": "#F43F5E"}

def hex2rgb(h):
    h = h.lstrip("#")
    return tuple(int(h[i:i+2], 16) for i in (0, 2, 4))

def slugify(s):
    n = unicodedata.normalize("NFD", s.replace("đ", "d").replace("Đ", "D")).encode("ascii", "ignore").decode()
    return re.sub(r"[^a-z0-9]+", "_", n.lower()).strip("_")

def write_assets(name, img):
    os.makedirs(ITEMS, exist_ok=True); os.makedirs(MODELS, exist_ok=True); os.makedirs(TEX, exist_ok=True)
    img.save(os.path.join(TEX, name + ".png"))
    with open(os.path.join(ITEMS, name + ".json"), "w", encoding="utf-8") as f:
        json.dump({"model": {"type": "minecraft:model", "model": "tntd:item/" + name}}, f)
    with open(os.path.join(MODELS, name + ".json"), "w", encoding="utf-8") as f:
        json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": "tntd:item/" + name}}, f)

def gradient_bg(c1, c2, size=64):
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    px = img.load()
    for y in range(size):
        for x in range(size):
            dx = (x - size/2) / (size/2); dy = (y - size/2) / (size/2)
            d = min(1.0, math.sqrt(dx*dx + dy*dy) * 0.9)
            if d > 0.96:
                continue
            t = d
            r = int(c1[0]*(1-t) + c2[0]*t)
            g = int(c1[1]*(1-t) + c2[1]*t)
            b = int(c1[2]*(1-t) + c2[2]*t)
            a = int(235 * (1 - max(0, d - 0.78) / 0.18)) if d > 0.78 else 235
            px[x, y] = (r, g, b, max(0, min(255, a)))
    return img

def rounded_border(img, color, pad=4, radius=14, width=3):
    d = ImageDraw.Draw(img)
    for i in range(width):
        d.rounded_rectangle([pad+i, pad+i, 63-pad-i, 63-pad-i], radius=max(2, radius-i), outline=color + (255,), width=1)

def glow_layer(img, color):
    glow = Image.new("RGBA", img.size, (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)
    gd.ellipse([10, 10, 54, 54], fill=color + (70,))
    glow = glow.filter(ImageFilter.GaussianBlur(6))
    img.alpha_composite(glow)

def draw_linh_bai(name, hexc, symbol):
    c = hex2rgb(hexc)
    light = tuple(min(255, v + 70) for v in c)
    img = gradient_bg(light, c)
    glow_layer(img, c)
    d = ImageDraw.Draw(img)
    rounded_border(img, light)
    # Khung bùa thoi
    d.polygon([(32, 8), (56, 32), (32, 56), (8, 32)], outline=(255, 255, 255, 220), fill=(255, 255, 255, 26))
    d.polygon([(32, 14), (50, 32), (32, 50), (14, 32)], outline=c + (255,))
    d.ellipse([25, 25, 39, 39], fill=(255, 255, 255, 235), outline=c + (255,))
    # 4 tia
    for dx, dy in ((0, -1), (0, 1), (-1, 0), (1, 0)):
        d.line([(32, 32), (32 + dx*17, 32 + dy*17)], fill=(255, 255, 255, 210), width=2)
    write_assets(name, img)

def draw_craft(item_id, hexc, code):
    c = hex2rgb(hexc)
    light = tuple(min(255, v + 55) for v in c)
    img = gradient_bg(light, c)
    d = ImageDraw.Draw(img)
    rounded_border(img, light)
    # Vòng tròn phát sáng trung tâm + 2 nét chéo kiểu phù ấn
    d.ellipse([14, 14, 50, 50], fill=(255, 255, 255, 38), outline=(255, 255, 255, 180), width=2)
    d.line([(20, 44), (44, 20)], fill=(255, 255, 255, 160), width=2)
    d.line([(20, 20), (44, 44)], fill=(255, 255, 255, 100), width=1)
    d.text((25, 24), code, fill=(255, 255, 255, 255))
    write_assets("craft_" + item_id, img)

def draw_hero_token(hero, hexc, rarity_icon):
    c = hex2rgb(hexc)
    light = tuple(min(255, v + 60) for v in c)
    img = gradient_bg(light, c)
    glow_layer(img, c)
    d = ImageDraw.Draw(img)
    rounded_border(img, light)
    d.ellipse([17, 17, 47, 47], fill=(255, 255, 255, 30), outline=(255, 255, 255, 200), width=2)
    d.text((27, 24), rarity_icon, fill=(255, 255, 255, 255))
    write_assets("hero_token_" + slugify(hero), img)

# --- 4 linh bài hệ ---
draw_linh_bai("linh_bai_hoa", "#F43F5E", "H")
draw_linh_bai("linh_bai_bang", "#38BDF8", "B")
draw_linh_bai("linh_bai_loi", "#A855F7", "L")
draw_linh_bai("linh_bai_thanh", "#FACC15", "T")

# --- 42 craft items (đọc từ CraftCatalog.java) ---
craft_src = open(os.path.join(ROOT, "PROJECTS", "PhongCraft", "src", "main", "java", "vn", "tntd", "craft", "CraftCatalog.java"), encoding="utf-8").read()
craft_items = re.findall(r'new ItemDef\("([^"]+)",\s*"([^"]+)",\s*EasternPalette\.Rarity\.(\w+)', craft_src)
TYPE_CODE = {"Vũ khí": "⚔", "Giáp": "🛡", "Mũ": "♜", "Giày": "👢", "Găng": "✋", "Nhẫn": "◎", "Phụ kiện": "✦", "Phụ kiện bộ": "❖", "Đan dược": "✚", "Bùa": "☯", "Khiên": "⛨", "Pháp bảo": "✧"}
for cid, cname, rarity in craft_items:
    hexc = RARITY_HEX.get(rarity, "#94A3B8")
    code = "✦"
    m = re.search(r'new ItemDef\("' + re.escape(cid) + r'".*?"([^"]+)"\s*,\s*(?:GROUP_|NGU_|DONG_|HOA_|HAN_|U_MINH|"[^"]+")', craft_src)
    draw_craft(cid, hexc, "★")

# --- 30 hero tokens (đọc từ HeroCatalog.java) ---
hero_src = open(os.path.join(ROOT, "PROJECTS", "PhongRpg", "src", "main", "java", "vn", "tntd", "rpg", "HeroCatalog.java"), encoding="utf-8").read()
heroes = re.findall(r'"(Tôn Ngộ Không|Trư Bát Giới|Thái Thượng Lão Quân|Dương Ngọc Hoàn|Phi Thiên|Hàng Ma|Như Lai|Bạch Cốt Phu Nhân|Lục Nhĩ Mĩ Hầu|Đường Tam Tạng|Dao Trì Kim Mẫu|Đấu Chiến Thắng Phật|Quan Thế Âm Bồ Tát|Na Tra|Ngưu Ma Vương|Cửu Thiên Thần Nữ|Sa Ngộ Tịnh|Vạn Thánh Long Vương|Vạn Thánh Công Chúa|Nhị Lang Thần Dương Tiễn|Bạch Long Mã Tiểu Bạch|Thiết Phiến Công Chúa|Hồng Hài Nhi|Trấn Nguyên Tử Đại Tiên|Thái Bạch Kim Tinh|Ngọc Hoàng Đại Đế|Thác Tháp Lý Thiên Vương|Diêm La Vương|Địa Tạng Vương Bồ Tát|Hạo Thiên Khuyển)"', hero_src)
heroes = list(dict.fromkeys(heroes))
RARITY_ICON = {"MIEN_PHI": "◆", "THUONG": "•", "HIEM": "▲", "TUYET": "❖", "HUYEN": "♛"}
RARITY_HEXC = {"MIEN_PHI": "#34D399", "THUONG": "#94A3B8", "HIEM": "#38BDF8", "TUYET": "#C084FC", "HUYEN": "#FACC15"}
for i, h in enumerate(heroes[:30]):
    block = hero_src[hero_src.find('COLOR.put("' + h + '"'):]
    m = re.search(r'COLOR\.put\("' + re.escape(h) + r'",\s*0x([0-9A-Fa-f]{6})\)', hero_src)
    hexc = "#" + m.group(1) if m else "#FACC15"
    rm = re.search(r'RARITY\.put\("' + re.escape(h) + r'",\s*"(\w+)"', hero_src)
    rar = rm.group(1) if rm else "THUONG"
    draw_hero_token(h, hexc, RARITY_ICON.get(rar, "•"))

# append ledger
rows = []
for n in ["linh_bai_hoa", "linh_bai_bang", "linh_bai_loi", "linh_bai_thanh"]:
    rows.append(f'"tntd:{n}","RESOURCEPACKS/tntd_pack/assets/tntd/{{items,models/item,textures/item}}/{n}*","Original procedural icon (p39_l3_icons.py)","CC0-1.0","A_PhongVN","L3: icon 2D gradient linh bài kỹ năng theo hệ"')
for cid, cname, rarity in craft_items:
    rows.append(f'"tntd:craft_{cid}","RESOURCEPACKS/tntd_pack/assets/tntd/{{items,models/item,textures/item}}/craft_{cid}*","Original procedural icon (p39_l3_icons.py)","CC0-1.0","A_PhongVN","L3: icon 2D gradient {cname} ({rarity})"')
for h in heroes[:30]:
    rows.append(f'"tntd:hero_token_{slugify(h)}","RESOURCEPACKS/tntd_pack/assets/tntd/{{items,models/item,textures/item}}/hero_token_{slugify(h)}*","Original procedural icon (p39_l3_icons.py)","CC0-1.0","A_PhongVN","L3: icon Lệnh Bài Tướng {h}"')
with open(LEDGER, "a", encoding="utf-8") as f:
    f.write("# --- L3: icon 2D gradient linh bài + craft + hero token (2026-12-28) ---\n")
    for r in rows: f.write(r + "\n")

print("L3 icons generated:", 4, "linh_bai,", len(craft_items), "craft,", len(heroes[:30]), "hero_token")
