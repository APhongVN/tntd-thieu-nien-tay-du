#!/usr/bin/env python3
"""build_pack.py — dựng Resource Pack chuẩn MC 1.21.11 (IDEA-0761..0783, 0770):
- RESOURCEPACKS\\tntd_pack\\ : pack.mcmeta (75 + min/max), assets/tntd/{items,models/item,textures/item}, sounds.json, CREDITS.md
- Sinh placeholder PNG hợp pháp (tự vẽ pixel) cho icon chưa có ảnh, ghi rõ danh sách cần nghệ sĩ vẽ thật
- Xuất bản Full & Lite + SHA-1 + UUID v5 + ASSET_LICENSE_LEDGER.csv
Chỉ dùng thư viện chuẩn Python. KHÔNG đọc SECRETS\.
"""
import hashlib, json, os, shutil, struct, sys, uuid, zipfile, zlib

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
PACK_SRC = os.path.join(ROOT, "RESOURCEPACKS", "tntd_pack")
PREVIEW = os.path.join(ROOT, "STAGING", "PACK_PREVIEW_V2")
OUT_DIR = os.path.join(ROOT, "STAGING", "P27_TEST_READY", "PACK_DIST")
REL_DIR = os.path.join(ROOT, "RELEASES", "P27_STAGING_READY")

ICONS = [
    ("bagua_halo", "Vòng Bát Quái (Hào Quang)", "#E6C15A", "#3B3F52"),
    ("bodhi_bead", "Chuỗi Bồ Đề", "#9B5DE5", "#F3F1E7"),
    ("celestial_token", "Lệnh Bài Thiên Đình", "#4FB3E8", "#E6C15A"),
    ("demon_seal", "Ấn Ma Vương", "#D9482F", "#3B3F52"),
    ("dragon_pearl", "Long Châu", "#2ECC9A", "#F3F1E7"),
    ("hell_decree", "Sắc Lệnh Địa Phủ", "#FF7AA8", "#3B3F52"),
    ("ruyi_jingu_bang", "Gậy Như Ý", "#E6C15A", "#D9482F"),
]

def hex_rgb(h):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16))

def make_png(w, h, color_a, color_b):
    """PNG 16x16 pixel sạch (tự vẽ: khung viền color_a, tâm color_b, viền trong trắng nhạt)."""
    raw = bytearray()
    ca, cb = color_a, color_b
    border = (243, 241, 231)
    for y in range(h):
        raw.append(0)  # filter type 0
        for x in range(w):
            if x in (0, w - 1) or y in (0, h - 1):
                rgba = ca + (255,)
            elif (x in (2, w - 3) and 2 <= y <= h - 3) or (y in (2, h - 3) and 2 <= x <= w - 3):
                rgba = border + (255,)
            elif 5 <= x <= w - 6 and 5 <= y <= h - 6:
                rgba = cb + (255,)
            else:
                rgba = tuple(min(255, int(c * 0.75 + 25)) for c in ca) + (230,)
            raw.extend(rgba)
    def chunk(tag, data):
        c = struct.pack(">I", len(data)) + tag + data
        c += struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)
        return c
    ihdr = struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0)
    return (b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr)
            + chunk(b"IDAT", zlib.compress(bytes(raw), 9)) + chunk(b"IEND", b""))

def write_text(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write(text)

def build_src():
    os.makedirs(PACK_SRC, exist_ok=True)
    # KHÔNG xoá assets đã sinh từ generate_tntd_assets.py (27 nguyên liệu, 10 vũ khí × 3 bậc, badge, font, sounds)
    mcmeta = {
        "pack": {
            "pack_format": 75,
            "min_format": [75, 0],
            "max_format": [75, 255],
            "description": "§6Thiếu Niên Tây Du §7— gói tài nguyên gốc (A_PhongVN, không đè vanilla)"
        }
    }
    write_text(os.path.join(PACK_SRC, "pack.mcmeta"), json.dumps(mcmeta, ensure_ascii=False, indent=2) + "\n")
    ledger_rows = ["asset,path,source,license,author,note"]
    placeholder_list = []
    for name, label, ca, cb in ICONS:
        # items/<name>.json
        write_text(os.path.join(PACK_SRC, "assets", "tntd", "items", name + ".json"),
                   json.dumps({"model": {"type": "minecraft:model", "model": "tntd:item/" + name}}, ensure_ascii=False) + "\n")
        # models/item/<name>.json
        write_text(os.path.join(PACK_SRC, "assets", "tntd", "models", "item", name + ".json"),
                   json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": "tntd:item/" + name}}, ensure_ascii=False) + "\n")
        # texture png
        dst_tex = os.path.join(PACK_SRC, "assets", "tntd", "textures", "item", name + ".png")
        src_prev = os.path.join(PREVIEW, name + ".png")
        os.makedirs(os.path.dirname(dst_tex), exist_ok=True)
        if os.path.isfile(src_prev):
            shutil.copy2(src_prev, dst_tex)
            src_note = "lấy từ PACK_PREVIEW_V2 (project asset nội bộ)"
            license = "CC0-1.0 (tự sản xuất cho dự án)"
        else:
            with open(dst_tex, "wb") as f:
                f.write(make_png(16, 16, hex_rgb(ca), hex_rgb(cb)))
            src_note = "placeholder tự vẽ pixel (cần nghệ sĩ vẽ bản thật)"
            license = "CC0-1.0 (placeholder tự sinh)"
            placeholder_list.append(label)
        ledger_rows.append(f"{name},{dst_tex.replace(ROOT, '').lstrip(chr(92)).replace(chr(92), '/')},{src_note},{license},A_PhongVN,{label}")
    # gui_panel
    gui_src = os.path.join(PREVIEW, "gui_panel.png")
    gui_dst = os.path.join(PACK_SRC, "assets", "tntd", "textures", "gui", "gui_panel.png")
    os.makedirs(os.path.dirname(gui_dst), exist_ok=True)
    if os.path.isfile(gui_src):
        shutil.copy2(gui_src, gui_dst)
        ledger_rows.append(f"gui_panel,assets/tntd/textures/gui/gui_panel.png,lấy từ PACK_PREVIEW_V2,CC0-1.0 (tự sản xuất),A_PhongVN,Khung GUI")
    else:
        with open(gui_dst, "wb") as f:
            f.write(make_png(16, 16, hex_rgb("#3B3F52"), hex_rgb("#E6C15A")))
        ledger_rows.append("gui_panel,assets/tntd/textures/gui/gui_panel.png,placeholder tự vẽ,CC0-1.0,A_PhongVN,Khung GUI")
    # sounds.json — ánh xạ âm thanh vanilla (không cần file .ogg riêng, 0 missing)
    sounds = {
        "tntd.ui.click": {"sounds": ["minecraft:ui.button.click"], "subtitle": "Tiếng bấm giao diện"},
        "tntd.ui.open": {"sounds": ["minecraft:block.chest.open"], "subtitle": "Mở giao diện"},
        "tntd.ui.confirm": {"sounds": ["minecraft:ui.toast.challenge_complete"], "subtitle": "Xác nhận"},
        "tntd.ui.error": {"sounds": ["minecraft:entity.villager.no"], "subtitle": "Lỗi thao tác"},
        "tntd.skill.cast": {"sounds": ["minecraft:entity.blaze.shoot"], "subtitle": "Thi triển kỹ năng"}
    }
    write_text(os.path.join(PACK_SRC, "assets", "tntd", "sounds.json"), json.dumps(sounds, ensure_ascii=False, indent=2) + "\n")
    # CREDITS.md
    credits = "# CREDITS — Thiếu Niên Tây Du Resource Pack\n\n" \
              "- Tác giả dự án: A_PhongVN (tự sản xuất / CC0-1.0 cho asset tự vẽ).\n" \
              "- Asset placeholder tự sinh bằng `SCRIPTS/build_pack.py` — có thể thay bằng artwork thật.\n" \
              "- Không sử dụng texture gốc Mojang/vanilla ghi đè (namespace riêng `tntd`).\n" \
              "- Cần nghệ sĩ vẽ thật cho: " + (", ".join(placeholder_list) if placeholder_list else "(đã có ảnh đủ)") + ".\n"
    write_text(os.path.join(PACK_SRC, "CREDITS.md"), credits)
    write_text(os.path.join(ROOT, "DOCUMENTATION", "ASSET_LICENSE_LEDGER.csv"), "\n".join(ledger_rows) + "\n")
    print(f"build_pack src: {len(ICONS)} icons, placeholders={len(placeholder_list)}")
    return placeholder_list

def zip_pack(src_root, zip_path, include_textures=True):
    os.makedirs(os.path.dirname(zip_path), exist_ok=True)
    if os.path.exists(zip_path):
        os.remove(zip_path)
    with zipfile.ZipFile(zip_path, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        for dp, _, fns in os.walk(src_root):
            for fn in fns:
                p = os.path.join(dp, fn)
                rel = os.path.relpath(p, src_root).replace("\\", "/")
                if rel in ("CREDITS.md",):
                    continue
                if not include_textures and rel.startswith("assets/tntd/textures/"):
                    continue
                z.write(p, rel)
    h = hashlib.sha256(open(zip_path, "rb").read()).hexdigest()
    sha1 = hashlib.sha1(open(zip_path, "rb").read()).hexdigest()
    return zip_path, h, sha1, os.path.getsize(zip_path)

def main():
    ph = build_src()
    # Đóng gói TOÀN BỘ asset đã sinh (27 nguyên liệu, 10 vũ khí × 3 bậc, badge, font, sounds)
    if os.path.isdir(os.path.join(PACK_SRC, "assets", "tntd")):
        pass
    os.makedirs(OUT_DIR, exist_ok=True)
    full = zip_pack(PACK_SRC, os.path.join(OUT_DIR, "tntd_pack_full.zip"), True)
    lite = zip_pack(PACK_SRC, os.path.join(OUT_DIR, "tntd_pack_lite.zip"), False)
    # UUID v5 từ SHA-1 (pack id ổn định)
    ns = uuid.UUID("6ba7b810-9dad-11d1-80b4-00c04fd430c8")
    pack_uuid = str(uuid.uuid5(ns, full[2]))
    summary = {
        "pack_format": 75, "min_format": [75, 0], "max_format": [75, 255],
        "full": {"zip": os.path.basename(full[0]), "size": full[3], "sha256": full[1], "sha1": full[2]},
        "lite": {"zip": os.path.basename(lite[0]), "size": lite[3], "sha256": lite[1], "sha1": lite[2]},
        "pack_uuid": pack_uuid,
        "placeholders": ph
    }
    write_text(os.path.join(OUT_DIR, "PACK_SUMMARY.json"), json.dumps(summary, ensure_ascii=False, indent=2) + "\n")
    # copy full vào RELEASES
    os.makedirs(REL_DIR, exist_ok=True)
    shutil.copy2(full[0], os.path.join(REL_DIR, "tntd_pack_full.zip"))
    shutil.copy2(lite[0], os.path.join(REL_DIR, "tntd_pack_lite.zip"))
    print(json.dumps(summary, ensure_ascii=False, indent=2))

if __name__ == "__main__":
    main()
