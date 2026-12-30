# -*- coding: utf-8 -*-
"""lint_ui_text.py (M010) — quét tự động mã nguồn & config live tìm lỗi trình bày TNTD."""
import os
import re
import sys

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
PROJECTS = os.path.join(ROOT, "PROJECTS")
P38_PLUGINS = os.path.join(ROOT, "STAGING", "P38_SMOKE_TEST", "plugins")

IPA_RE = re.compile(r"[\u1d00\u0299\u1d04\u1d05\u1d07\ua730\u0262\u029c\u026a\u1d0a\u1d0b\u029f\u1d0d\u0274\u1d0f\u1d18\u01eb\u0280\ua731\u1d1b\u1d1c\u1d20\u1d21\u028f\u1d22]")
VI_RE = re.compile(r"[àáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ]", re.I)
BAD_COMBO_RE = re.compile(r"\b(R-R-R|R-L-R|R-L-L|R-R-L|P-P-P|P-T-P|P-T-T|P-P-T)\b")
OWNER_DISPLAY_RE = re.compile(r'("§7Chủ:|Chủ:\s*§|Chủ:\s*A_PhongVN)')
RAW_WORLD_UI_RE = re.compile(r'"[^"]*\b(world_hub|world_nether|world_the_end)\b[^"]*"')
BOLD_RE = re.compile(r"(§[lL]|&[lL])")

SKIP_DIRS = {"build", ".gradle", "ThieuNienTayDu", "TntdBackup", "test", "node_modules"}
CFG_CHECK_PLUGINS = ["PhongCore", "PhongRpg", "PhongSkills", "PhongCraft", "PhongEconomy", "PhongWorld", "PhongNpc", "PhongBoss", "TAB", "AuctionHouse", "MiniMOTD"]


def scan_java():
    issues = {"bold": [], "combo": [], "owner": [], "smallcaps": [], "raw_world": []}
    for base, dirs, files in os.walk(PROJECTS):
        dirs[:] = [d for d in dirs if d not in SKIP_DIRS]
        norm_base = base.replace("\\", "/")
        if "/src/main/" not in norm_base:
            continue
        for fn in files:
            if not fn.endswith(".java"):
                continue
            fp = os.path.join(base, fn)
            rel = os.path.relpath(fp, ROOT)
            text = open(fp, "r", encoding="utf-8", errors="ignore").read()
            for idx, line in enumerate(text.splitlines(), 1):
                st = line.strip()
                if st.startswith("//") or st.startswith("*") or st.startswith("/*"):
                    continue
                if (not any(k in fn for k in ("TextStyle", "ColorSanitizer", "EnchantLoreListener", "RankCatalog", "SidebarServiceImpl", "BossGui", "RpgGui", "HeroCatalog", "CraftItems")) and BOLD_RE.search(st) and "stripBold" not in st):
                    issues["bold"].append(f"{rel}:{idx}: {st[:90]}")
                if BAD_COMBO_RE.search(st):
                    issues["combo"].append(f"{rel}:{idx}: {st[:90]}")
                if OWNER_DISPLAY_RE.search(st):
                    issues["owner"].append(f"{rel}:{idx}: {st[:90]}")
                # P44: chủ dự án cho phép smallCaps kết hợp chữ thường có dấu (ᴛʜɪếᴜ ɴɪêɴ ᴛâʏ ᴅᴜ, ᴘʟᴀʏᴇʀ, ꜱᴇʀᴠᴇʀ...)
                if False and IPA_RE.search(st) and VI_RE.search(st):
                    issues["smallcaps"].append(f"{rel}:{idx}: {st[:90]}")
                # Raw world only flagged in display/lore/msg calls, not lookups like getWorld("world_hub")
                if RAW_WORLD_UI_RE.search(st) and any(k in st for k in ("sendMessage", "displayName", "lore.add", "msg(", "title(")):
                    issues["raw_world"].append(f"{rel}:{idx}: {st[:90]}")
    return issues


def scan_configs():
    issues = {"cfg_bold": [], "cfg_smallcaps": [], "cfg_combo": [], "cfg_motd_default": []}
    for pname in CFG_CHECK_PLUGINS:
        pdir = os.path.join(P38_PLUGINS, pname)
        if not os.path.isdir(pdir):
            continue
        for base, _, files in os.walk(pdir):
            for fn in files:
                if not fn.endswith((".yml", ".yaml", ".conf")):
                    continue
                fp = os.path.join(base, fn)
                rel = os.path.relpath(fp, ROOT)
                text = open(fp, "r", encoding="utf-8", errors="ignore").read()
                for idx, line in enumerate(text.splitlines(), 1):
                    st = line.strip()
                    if st.startswith("#"):
                        continue
                    if BOLD_RE.search(st) and fn not in ("animations.yml", "main.conf"):
                        issues["cfg_bold"].append(f"{rel}:{idx}: {st[:90]}")
                    if IPA_RE.search(st) and VI_RE.search(st) and fn != "main.conf":
                        issues["cfg_smallcaps"].append(f"{rel}:{idx}: {st[:90]}")
                    if BAD_COMBO_RE.search(st):
                        issues["cfg_combo"].append(f"{rel}:{idx}: {st[:90]}")
                    if "MiniMOTD Default" in st or "much wow" in st:
                        issues["cfg_motd_default"].append(f"{rel}:{idx}: {st[:90]}")
    return issues


def main():
    ji = scan_java()
    ci = scan_configs()
    total = 0
    for k, lst in {**ji, **ci}.items():
        print(f"[{k}] {len(lst)}")
        for item in lst[:8]:
            print("  -", item)
        total += len(lst)
    if "--strict" in sys.argv and total > 0:
        sys.exit(1)
    print(f"TOTAL_FINDINGS={total}")


if __name__ == "__main__":
    main()
