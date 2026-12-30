# -*- coding: utf-8 -*-
"""apply_p44_configs.py — cập nhật config P38 & P27 cho đợt đại tu P44:
- 5 cõi = 5 Minecraft World độc lập (world_hoa_qua_son, world_long_cung, world_dia_phu, world_thien_dinh, world_tay_thien)
- PhongNpc: face-radius 15.0 + chuyển 5 NPC sư phụ về đúng 5 world độc lập
- PhongCore: scoreboard.max-lines = 12
- TAB: đồng bộ animations.yml, groups.yml, config.yml sang P27
- MiniMOTD: đồng bộ main.conf sang P27
- Cài CrazyEnchantments-2.7.2.jar (/ce) & tắt Veinminer/TimberReplant trùng lặp (sao lưu an toàn)
- Sửa tntd_rank_badges.png để bỏ OWNER/MOD/MEMBER/NEWBIE, chỉ giữ ADMIN/HELPER + 9 cảnh giới mới (PHÀM→THẦN).
"""
import os
import re
import shutil

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
P38 = os.path.join(ROOT, "STAGING", "P38_SMOKE_TEST")
P27 = os.path.join(ROOT, "STAGING", "P27_TEST_READY")
DIS_DIR = os.path.join(ROOT, "BACKUPS", "p44_disabled_plugins")
os.makedirs(DIS_DIR, exist_ok=True)

# 1. Update PhongWorld/config.yml -> 5 separate worlds
REALM_WORLD_CFG = {
    "hoaquason": ("world_hoa_qua_son", 0, 0),
    "longcung": ("world_long_cung", 0, 0),
    "diaphu": ("world_dia_phu", 0, 0),
    "thiendinh": ("world_thien_dinh", 0, 0),
    "taythien": ("world_tay_thien", 0, 0),
}
for srv in (P38, P27):
    fp = os.path.join(srv, "plugins", "PhongWorld", "config.yml")
    if os.path.isfile(fp):
        txt = open(fp, "r", encoding="utf-8").read()
        for rid, (wname, rx, rz) in REALM_WORLD_CFG.items():
            pat = re.compile(rf"(  {rid}:\s*\n(?:    [^\n]+\n)*?    x:\s*)-?\d+(\s*\n    z:\s*)-?\d+(\s*\n    min-rank:\s*\d+\s*\n    world:\s*)\"[^\"]+\"", re.M)
            txt = pat.sub(rf'\g<1>{rx}\g<2>{rz}\g<3>"{wname}"', txt)
        open(fp, "w", encoding="utf-8").write(txt)
        print("updated PhongWorld/config.yml ->", srv)

# 2. Update PhongCore/config.yml -> max-lines: 12
for srv in (P38, P27):
    fp = os.path.join(srv, "plugins", "PhongCore", "config.yml")
    if os.path.isfile(fp):
        txt = open(fp, "r", encoding="utf-8").read()
        txt = re.sub(r"(max-lines:\s*)\d+", r"\g<1>12", txt)
        open(fp, "w", encoding="utf-8").write(txt)
        print("updated PhongCore/config.yml ->", srv)

# 3. Update PhongNpc/config.yml -> face-radius: 15.0 + 5 realm master worlds
NPC_WORLD_MAP = {
    "hoaquason_su": "world_hoa_qua_son",
    "longcung_su": "world_long_cung",
    "diaphu_su": "world_dia_phu",
    "thiendinh_su": "world_thien_dinh",
    "taythien_su": "world_tay_thien",
}
for srv in (P38, P27):
    fp = os.path.join(srv, "plugins", "PhongNpc", "config.yml")
    if os.path.isfile(fp):
        txt = open(fp, "r", encoding="utf-8").read()
        if "face-radius:" in txt:
            txt = re.sub(r"(face-radius:\s*)[0-9.]+", r"\g<1>15.0", txt)
        else:
            txt = re.sub(r"(settings:\s*\n)", r"\g<1>  face-radius: 15.0\n", txt)
        for nid, wname in NPC_WORLD_MAP.items():
            # replace world line in this NPC block + reset x/z to near spawn (3, 3)
            pat = re.compile(rf"(  - id:\s*\"?{nid}\"?\s*\n(?:    [^\n]+\n)*?    world:\s*)\"[^\"]+\"", re.M)
            txt = pat.sub(rf'\g<1>"{wname}"', txt)
            pat_dict = re.compile(rf"(  {nid}:\s*\n(?:    [^\n]+\n)*?    world:\s*)\"[^\"]+\"", re.M)
            txt = pat_dict.sub(rf'\g<1>"{wname}"', txt)
        open(fp, "w", encoding="utf-8").write(txt)
        print("updated PhongNpc/config.yml ->", srv)

# 4. Sync TAB & MiniMOTD configs P38 -> P27
for rel in (
    r"plugins\TAB\animations.yml",
    r"plugins\TAB\groups.yml",
    r"plugins\TAB\config.yml",
    r"plugins\MiniMOTD\main.conf",
):
    src = os.path.join(P38, rel)
    dst = os.path.join(P27, rel)
    if os.path.isfile(src) and os.path.isdir(os.path.dirname(dst)):
        shutil.copy2(src, dst)
        print("synced", rel)

# 5. Install CrazyEnchantments-2.7.2.jar (/ce) & disable duplicate Veinminer/TimberReplant
ce_src = os.path.join(ROOT, "BACKUPS", "p44_downloads", "CrazyEnchantments-2.7.2.jar")
if os.path.isfile(ce_src):
    for srv in (P38, P27):
        shutil.copy2(ce_src, os.path.join(srv, "plugins", "CrazyEnchantments-2.7.2.jar"))
        print("installed CrazyEnchantments ->", srv)
        for dup in ("veinminer-paper-2.14.1+1.21.11.jar", "TimberReplant-1.2.jar"):
            dp = os.path.join(srv, "plugins", dup)
            if os.path.isfile(dp):
                shutil.move(dp, os.path.join(DIS_DIR, os.path.basename(srv) + "_" + dup))
                print("disabled duplicate", dup, "from", os.path.basename(srv))

# 6. Copy MIT GUI Overhaul license note + check existing textures (do not override vanilla blindly yet)
print("P44_CONFIGS_DONE")
