# -*- coding: utf-8 -*-
"""
Real TNTD Workspace Catalog Scanner for GUI Studio Pro.
Reads actual SSOT files from TNTD_WORKSPACE:
- PROJECTS/content/heroes/tntd_heroes.yml  -> 30 heroes, weapons, 120 skills
- PROJECTS/PhongCraft/.../CraftItems.java  -> real Vietnamese materials & craft items
- STAGING/P38_SMOKE_TEST/plugins/PhongNpc/config.yml -> real NPCs with dialogues & actions
- PROJECTS/*/src/main/resources/plugin.yml -> real bilingual Command menus
- RESOURCEPACKS/tntd_pack/.../textures/item/*.png -> 269 real textures
Never shows raw numeric IDs as primary names; preserves P49 formatting rules.
"""
from __future__ import annotations

import json
import re
import unicodedata
from pathlib import Path
from typing import Any, Dict, List, Tuple

FOOTER = "<#4A5568>✦ <#E9C46A>[ᴛɴᴛᴅ] ᴛʜɪᴇ̂́ᴜ ɴɪᴇ̂ɴ ᴛᴀ̂ʏ ᴅᴜ <#4A5568>✦"

VI_KNOWN_STEMS: Dict[str, Tuple[str, str]] = {
    "ruyi_jingu_bang": ("Gậy Như Ý Kim Cô", "Vũ khí"),
    "bagua_halo": ("Hào Quang Bát Quái", "Giáp & Phụ kiện"),
    "bodhi_bead": ("Tràng Hạt Bồ Đề", "Tín vật"),
    "celestial_token": ("Lệnh Bài Thiên Đình", "Tín vật"),
    "demon_seal": ("Yêu Ma Phong Ấn", "Tín vật"),
    "dragon_pearl": ("Long Châu Đông Hải", "Nguyên liệu"),
    "hell_decree": ("Minh Phủ Sắc Lệnh", "Tín vật"),
    "la_ban_tay_du": ("La Bàn Tây Du", "Menu Hệ thống"),
    "boss_culinhthan": ("Tín Vật Boss Cự Linh Thần", "Tín vật"),
    "boss_daibang_kimsidieu": ("Tín Vật Đại Bàng Kim Sí Điểu", "Tín vật"),
    "boss_dalong": ("Tín Vật Boss Đa Long", "Tín vật"),
    "boss_hacbach_vothuong": ("Tín Vật Hắc Bạch Vô Thường", "Tín vật"),
    "boss_honthe_mavuong": ("Tín Vật Hỗn Thế Ma Vương", "Tín vật"),
    "linh_bai_bang": ("Lệnh Bài Hệ Băng", "Kỹ năng"),
    "linh_bai_hoa": ("Lệnh Bài Hệ Hỏa", "Kỹ năng"),
    "linh_bai_loi": ("Lệnh Bài Hệ Lôi", "Kỹ năng"),
    "linh_bai_thanh": ("Lệnh Bài Hệ Thánh", "Kỹ năng"),
    "skill_slot_1": ("Ô Kỹ Năng 1 (Hệ Hỏa)", "Kỹ năng"),
    "skill_slot_2": ("Ô Kỹ Năng 2 (Hệ Băng)", "Kỹ năng"),
    "skill_slot_3": ("Ô Kỹ Năng 3 (Hệ Lôi)", "Kỹ năng"),
    "skill_slot_4": ("Ô Kỹ Năng 4 (Tuyệt Kỹ)", "Kỹ năng"),
}

PREFIX_CATEGORY = {
    "wpn": "Vũ khí",
    "craft": "Giáp & Phụ kiện",
    "hero": "Tín vật",
    "mat": "Nguyên liệu",
    "card": "Thẻ bài",
    "se": "Kỹ năng",
    "race": "Tín vật",
    "rank": "Menu Hệ thống",
    "flag": "Vũ khí",
    "realm": "Menu Hệ thống",
    "boss": "Tín vật",
    "skill": "Kỹ năng",
    "linh": "Kỹ năng",
}


def slug_vi(s: str) -> str:
    s = (s or "").replace("đ", "d").replace("Đ", "D")
    nfd = unicodedata.normalize("NFD", s)
    clean = "".join(c for c in nfd if unicodedata.category(c) != "Mn")
    return re.sub(r"[^a-z0-9]+", "_", clean.lower()).strip("_")


def strip_mc(s: str) -> str:
    return re.sub(r"<#[0-9a-fA-F]{6}>|&#[0-9a-fA-F]{6}|[&§]x([&§][0-9a-fA-F]){6}|[&§][0-9a-fk-orA-FK-OR]", "", s or "")


def humanize_stem(stem: str) -> Tuple[str, str]:
    if stem in VI_KNOWN_STEMS:
        return VI_KNOWN_STEMS[stem]
    prefix = stem.split("_")[0]
    cat = PREFIX_CATEGORY.get(prefix, "Tín vật")
    tier = ""
    s = stem
    if s.endswith("_t9"):
        tier = " (Bậc 9)"
        s = s[:-3]
    elif s.endswith("_t5"):
        tier = " (Bậc 5)"
        s = s[:-3]
    s = re.sub(r"^(wpn_|craft_ev_|craft_gen_|craft_|hero_token_|mat_|card_|se_book_|race_|rank_|flag_weapon_|realm_|boss_)", "", s)
    vi_word_map = {
        "kiem": "Kiếm", "dao": "Đao", "bong": "Bổng", "gay": "Gậy", "thuong": "Thương",
        "cung": "Cung", "quat": "Quạt", "trao": "Trảo", "truong": "Trượng", "an": "Ấn",
        "lo": "Lô", "ky": "Kỳ", "bach": "Bạch", "long": "Long", "hoa": "Hỏa", "thien": "Thiên",
        "dia": "Địa", "phu": "Phủ", "ngoc": "Ngọc", "kim": "Kim", "linh": "Linh", "thach": "Thạch",
        "ma": "Ma", "vuong": "Vuong", "de": "Đế", "phat": "Phật", "than": "Thần", "tien": "Tiên",
        "yeu": "Yêu", "quy": "Quỷ", "nhan": "Nhân", "dan": "Đan", "giap": "Giáp", "khien": "Khiên",
        "ho": "Hộ", "tinh": "Tinh", "ngu": "Ngũ", "hanh": "Hành", "son": "Sơn", "dai": "Đại",
        "thanh": "Thánh", "tay": "Tây", "dong": "Đông", "bat": "Bát", "quai": "Quái", "hong": "Hồng",
        "hai": "Hải", "nhi": "Nhi", "na": "Na", "tra": "Tra", "tam": "Tam", "tang": "Tăng",
        "ton": "Tôn", "ngo": "Ngộ", "khong": "Không", "tru": "Trư", "gioi": "Giới", "duong": "Đường",
        "lao": "Lão", "quan": "Quân", "tieu": "Tiêu", "cot": "Cốt", "minh": "Minh", "ban": "Bàn",
        "mu": "Mũ", "ao": "Áo", "crown": "Vương Miện", "cloak": "Áo Choàng", "boots": "Ủng",
        "mask": "Mặt Nạ", "lantern": "Đèn Lồng", "cake": "Bánh Trung Thu", "excalibur": "Thần Kiếm",
    }
    words = [vi_word_map.get(w, w.capitalize()) for w in s.split("_") if w]
    label = " ".join(words)
    if prefix == "hero":
        label = "Lệnh Bài " + label
    elif prefix == "card":
        label = "Thẻ " + label
    elif prefix == "race":
        label = "Tộc Lệnh " + label
    elif prefix == "realm":
        label = "Cõi " + label
    elif prefix == "rank":
        label = "Huy Hiệu " + label
    elif prefix == "se":
        label = "Sách Phù " + label
    elif prefix == "flag":
        label = "Cờ " + label
    return (label + tier).strip(), cat


def wrap30(text: str) -> List[str]:
    words = (text or "").split()
    lines, cur = [], ""
    for w in words:
        if len(cur) + len(w) + (1 if cur else 0) <= 30:
            cur = f"{cur} {w}".strip()
        else:
            if cur:
                lines.append(cur)
            cur = w
    if cur:
        lines.append(cur)
    return lines


def parse_heroes_yml(path: Path) -> List[Dict[str, Any]]:
    if not path.exists():
        return []
    heroes = []
    cur: Dict[str, Any] | None = None
    in_skills = False
    for raw in path.read_text(encoding="utf-8", errors="replace").splitlines():
        line = raw.rstrip()
        if not line.strip() or line.strip().startswith("#"):
            continue
        m_name = re.match(r'^  - name:\s*"([^"]+)"', line)
        if m_name:
            if cur:
                heroes.append(cur)
            cur = {"name": m_name.group(1), "skills": []}
            in_skills = False
            continue
        if cur is None:
            continue
        if line.strip() == "skills:":
            in_skills = True
            continue
        if in_skills and line.strip().startswith("- {"):
            sid = re.search(r'id:\s*"([^"]+)"', line)
            lbl = re.search(r'label:\s*"([^"]+)"', line)
            cd = re.search(r'cd:\s*(\d+)', line)
            mana = re.search(r'mana:\s*(\d+)', line)
            dmg = re.search(r'dmg:\s*([0-9.]+)', line)
            rng = re.search(r'range:\s*([0-9.]+)', line)
            typ = re.search(r'type:\s*"([^"]+)"', line)
            cur["skills"].append({
                "id": sid.group(1) if sid else "",
                "label": lbl.group(1) if lbl else "Kỹ năng",
                "cd": int(cd.group(1)) if cd else 0,
                "mana": int(mana.group(1)) if mana else 0,
                "dmg": float(dmg.group(1)) if dmg else 0.0,
                "range": float(rng.group(1)) if rng else 0.0,
                "type": typ.group(1) if typ else "single",
            })
            continue
        m_kv = re.match(r'^    (\w+):\s*"?([^"{}]+)"?$', line)
        if m_kv and not in_skills:
            cur[m_kv.group(1)] = m_kv.group(2).strip()
        m_st = re.search(r'stats:\s*\{([^}]+)\}', line)
        if m_st:
            cur["stats"] = m_st.group(1).strip()
    if cur:
        heroes.append(cur)
    return heroes


def parse_craft_materials(path: Path) -> List[Tuple[str, str]]:
    if not path.exists():
        return []
    txt = path.read_text(encoding="utf-8", errors="replace")
    return re.findall(r'\{"([A-Za-z0-9_]+)",\s*"([^"]+)"\}', txt)


def _parse_npcs_yaml(path: Path) -> List[Dict[str, Any]]:
    if not path.exists():
        return []
    import yaml as _yaml
    try:
        data = _yaml.safe_load(path.read_text(encoding="utf-8", errors="replace")) or {}
        raw = data.get("npcs") if isinstance(data, dict) else []
        out: List[Dict[str, Any]] = []
        for item in (raw or []):
            if isinstance(item, dict) and item.get("id"):
                out.append({k: ("" if v is None else v) for k, v in item.items()})
        return out
    except Exception:
        pass
    return parse_npcs(path)


def parse_npcs(path: Path) -> List[Dict[str, Any]]:
    if not path.exists():
        return []
    npcs = []
    cur: Dict[str, Any] | None = None
    in_list = False
    for raw in path.read_text(encoding="utf-8", errors="replace").splitlines():
        line = raw.rstrip()
        if line.strip().startswith("npcs:"):
            in_list = True
            continue
        if not in_list or not line.strip() or line.strip().startswith("#"):
            continue
        m_id = re.match(r'^\s*-\s*id:\s*"?([^"\s]+)"?', line)
        if m_id:
            if cur:
                npcs.append(cur)
            cur = {"id": m_id.group(1)}
            continue
        if cur is None:
            continue
        m_kv = re.match(r'^\s+(\w+):\s*"?([^"]*)"?$', line)
        if m_kv:
            cur[m_kv.group(1)] = m_kv.group(2).strip()
    if cur:
        npcs.append(cur)
    return npcs


def parse_commands(projects_dir: Path) -> List[Dict[str, Any]]:
    cmds = []
    for yml in sorted(projects_dir.rglob("plugin.yml")):
        if any(seg in str(yml) for seg in ("\\build\\", "checkpoint_", "ThieuNienTayDu\\")):
            continue
        mod = yml.parts[yml.parts.index("PROJECTS") + 1] if "PROJECTS" in yml.parts else yml.parent.name
        txt = yml.read_text(encoding="utf-8", errors="replace")
        in_cmds = False
        cur: Dict[str, Any] | None = None
        for raw in txt.splitlines():
            if re.match(r'^commands:\s*$', raw):
                in_cmds = True
                continue
            if in_cmds and re.match(r'^[a-zA-Z]', raw):
                break
            if not in_cmds:
                continue
            m_cmd = re.match(r'^  ([a-zA-Z0-9_-]+):\s*$', raw)
            if m_cmd:
                if cur:
                    cmds.append(cur)
                cur = {"cmd": "/" + m_cmd.group(1), "module": mod, "aliases": [], "description": "", "usage": "", "permission": "", "file": str(yml)}
                continue
            if cur is None:
                continue
            m_d = re.match(r'^    description:\s*(.+)$', raw)
            if m_d:
                cur["description"] = m_d.group(1).strip().strip('"')
            m_u = re.match(r'^    usage:\s*(.+)$', raw)
            if m_u:
                cur["usage"] = m_u.group(1).strip().strip('"')
            m_p = re.match(r'^    permission:\s*(.+)$', raw)
            if m_p:
                cur["permission"] = m_p.group(1).strip().strip('"')
            m_a = re.match(r'^    aliases:\s*\[([^\]]*)\]', raw)
            if m_a:
                cur["aliases"] = [x.strip().strip('"\'') for x in m_a.group(1).split(",") if x.strip()]
        if cur:
            cmds.append(cur)
    return cmds


def build_studio_payload(workspace: Path, feedback_file: Path, fallback_catalog: Path, server_dir: Path | None = None) -> Dict[str, Any]:
    pack_items_dir = workspace / "RESOURCEPACKS" / "tntd_pack" / "assets" / "tntd" / "textures" / "item"
    png_map: Dict[str, str] = {}
    pack_textures: List[Dict[str, Any]] = []
    if pack_items_dir.exists():
        for p in sorted(pack_items_dir.glob("*.png"), key=lambda x: x.name.lower()):
            lbl, cat = humanize_stem(p.stem)
            url = f"/api/pack/item/{p.name}"
            png_map[p.stem.lower()] = url
            pack_textures.append({"file": p.name, "stem": p.stem, "label": lbl, "category": cat, "url": url})

    def find_tex(hint_words: str) -> str | None:
        slug = slug_vi(hint_words)
        if not slug:
            return None
        for k in (slug, "wpn_" + slug, "hero_token_" + slug, "mat_" + slug.replace("_", ""), "card_" + slug):
            if k in png_map:
                return png_map[k]
        tokens = [t for t in slug.split("_") if len(t) >= 3]
        for stem, url in png_map.items():
            if len(tokens) >= 2 and all(t in stem for t in tokens[:2]):
                return url
        return None

    # 1. Real Chest GUIs built from SSOT (readable Vietnamese names!)
    heroes = parse_heroes_yml(workspace / "PROJECTS" / "content" / "heroes" / "tntd_heroes.yml")
    craft_mats = parse_craft_materials(workspace / "PROJECTS" / "PhongCraft" / "src" / "main" / "java" / "vn" / "tntd" / "craft" / "CraftItems.java")

    slot_pool = [10,11,12,13,14,15,16, 19,20,21,22,23,24,25, 28,29,30,31,32,33,34, 37,38,39,40,41,42,43]
    weapons_items: Dict[str, Any] = {}
    hero_tokens_items: Dict[str, Any] = {}
    skills_items: Dict[str, Any] = {}

    for idx, h in enumerate(heroes[:28]):
        sl = str(slot_pool[idx])
        hname = h.get("name", "Tướng")
        wname = h.get("weapon", "Vũ khí")
        lore_desc = wrap30(h.get("lore", ""))
        w_tex = find_tex(wname) or find_tex(hname)
        weapons_items[sl] = {
            "icon": "⚔️", "name": f"<#8ECAE6>{wname}", "plain_name": wname,
            "category": "Vũ khí", "status": "keep", "note": "", "texture_url": w_tex,
            "hero_name": hname, "hero_role": h.get("role", "DPS"), "hero_race": h.get("race", "Yêu tộc"),
            "hero_weapon": wname, "hero_stats": h.get("stats", "atk 4 · def 3 · cc 3 · mob 4"),
            "hero_lore": h.get("lore", ""), "hero_skills": h.get("skills", []),
            "file": "PROJECTS/content/heroes/tntd_heroes.yml",
            "lore": [
                "<#4A5568>──────┤ <#E9C46A>ᴛʜᴏ̂ɴɢ ᴛɪɴ <#4A5568>├──────",
                f"<#F4A261>▸ Chủ nhân: <#E2E8F0>{hname}",
                f"<#F4A261>▸ Vai trò: <#E2E8F0>{h.get('role','DPS')}",
                f"<#F4A261>▸ Hệ tộc: <#E2E8F0>{h.get('race','Yêu tộc')}",
                FOOTER,
            ],
        }
        t_tex = find_tex("hero_token_" + slug_vi(hname)) or find_tex(hname)
        hero_tokens_items[sl] = {
            "icon": "👑", "name": f"<#E9C46A>Lệnh Bài · {hname}", "plain_name": f"Lệnh Bài {hname}",
            "category": "Tín vật", "status": "keep", "note": "", "texture_url": t_tex,
            "hero_name": hname, "hero_role": h.get("role", "DPS"), "hero_race": h.get("race", "Yêu tộc"),
            "hero_weapon": wname, "hero_stats": h.get("stats", "atk 4 · def 3 · cc 3 · mob 4"),
            "hero_lore": h.get("lore", ""), "hero_skills": h.get("skills", []),
            "file": "PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/HeroItems.java",
            "lore": [
                "<#4A5568>──────┤ <#E9C46A>ᴍᴏ̂ ᴛᴀ̉ <#4A5568>├──────",
                *[f"<#E2E8F0>{ln}" for ln in lore_desc[:3]],
                f"<#F4A261>▸ Vũ khí: <#8ECAE6>{wname}",
                f"<#F4A261>▸ Giá: <#E2E8F0>{h.get('price','0')} Linh Thạch",
                FOOTER,
            ],
        }
        if idx < 7:
            for si, sk in enumerate(h.get("skills", [])[:4]):
                s_slot = str(slot_pool[idx * 4 + si])
                skills_items[s_slot] = {
                    "icon": ["🔥","❄","⚡","✦"][si],
                    "name": f"<#8ECAE6>{sk['label']}",
                    "plain_name": f"{sk['label']} ({hname})",
                    "category": "Kỹ năng", "status": "keep", "note": "",
                    "texture_url": png_map.get(f"skill_slot_{si+1}"),
                    "file": "PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/SkillSpecs.java",
                    "lore": [
                        "<#4A5568>──────┤ <#E9C46A>ᴄʜɪ ᴛɪᴇ̂́ᴛ <#4A5568>├──────",
                        f"<#F4A261>▸ Tướng: <#E2E8F0>{hname}",
                        f"<#F4A261>▸ Linh lực: <#E2E8F0>{sk['mana']}",
                        f"<#F4A261>▸ Hồi chiêu: <#E2E8F0>{sk['cd']}s",
                        f"<#F4A261>▸ Tầm đánh: <#E2E8F0>{sk['range']}m",
                        FOOTER,
                    ],
                }

    mat_items: Dict[str, Any] = {}
    for idx, (mid, vi_name) in enumerate(craft_mats[:28]):
        sl = str(slot_pool[idx])
        mat_items[sl] = {
            "icon": "💎", "name": f"<#8ECAE6>{vi_name}", "plain_name": vi_name,
            "category": "Nguyên liệu", "status": "keep", "note": "",
            "texture_url": png_map.get("mat_" + mid.lower()) or find_tex(vi_name),
            "file": "PROJECTS/PhongCraft/src/main/java/vn/tntd/craft/CraftItems.java",
            "lore": [
                "<#4A5568>──────┤ <#E9C46A>ɴɢᴜʏᴇ̂ɴ ʟɪᴇ̣̂ᴜ <#4A5568>├──────",
                "<#F4A261>▸ Dùng tại: <#8ECAE6>/chetao",
                f"<#F4A261>▸ Mã nội bộ: <#E2E8F0>{mid}",
                FOOTER,
            ],
        }

    # Build Chest GUIs for cards & craft gear from real PNGs
    cards_items: Dict[str, Any] = {}
    for idx, tx in enumerate([t for t in pack_textures if t["category"] == "Thẻ bài"][:28]):
        cards_items[str(slot_pool[idx])] = {
            "icon": "🃏", "name": f"<#E9C46A>{tx['label']}", "plain_name": tx["label"],
            "category": "Thẻ bài", "status": "keep", "note": "", "texture_url": tx["url"],
            "file": f"RESOURCEPACKS/tntd_pack/assets/tntd/textures/item/{tx['file']}",
            "lore": ["<#4A5568>──────┤ <#E9C46A>ᴛʜᴇ̉ ʙᴀ̀ɪ <#4A5568>├──────", "<#E2E8F0>Thẻ định mệnh Tây Du.", FOOTER],
        }
    gear_items: Dict[str, Any] = {}
    for idx, tx in enumerate([t for t in pack_textures if t["category"] == "Giáp & Phụ kiện"][:28]):
        gear_items[str(slot_pool[idx])] = {
            "icon": "🛡️", "name": f"<#8ECAE6>{tx['label']}", "plain_name": tx["label"],
            "category": "Giáp & Phụ kiện", "status": "keep", "note": "", "texture_url": tx["url"],
            "file": f"RESOURCEPACKS/tntd_pack/assets/tntd/textures/item/{tx['file']}",
            "lore": ["<#4A5568>──────┤ <#E9C46A>ᴄʜɪ̉ ꜱᴏ̂́ <#4A5568>├──────", "<#F4A261>▸ Cường hóa: <#E2E8F0>+0/12", FOOTER],
        }

    guis: List[Dict[str, Any]] = [
        {"id": "wpn_heroes", "label": "Vũ Khí Tướng", "category": "Vũ khí", "title": "Kho Vũ Khí Thiếu Niên Tây Du", "items": weapons_items},
        {"id": "gear_craft", "label": "Giáp & Phụ Kiện", "category": "Giáp & Phụ kiện", "title": "Xưởng Rèn · Giáp & Phụ Kiện", "items": gear_items},
        {"id": "hero_tokens", "label": "Lệnh Bài Tướng", "category": "Tín vật", "title": "Cửa Hàng Lệnh Bài Tướng", "items": hero_tokens_items},
        {"id": "destiny_cards", "label": "Thẻ Bài Định Mệnh", "category": "Thẻ bài", "title": "Bộ Sưu Tập Thẻ Bài", "items": cards_items},
        {"id": "materials_craft", "label": "Nguyên Liệu Rèn", "category": "Nguyên liệu", "title": "Kho Nguyên Liệu 5 Cõi", "items": mat_items},
        {"id": "hero_skills", "label": "Kỹ Năng Tướng", "category": "Kỹ năng", "title": "Bảng Kỹ Năng (/skills)", "items": skills_items},
    ]

    # Add curated System GUIs from fallback catalog
    if fallback_catalog.exists():
        try:
            raw_cat = json.loads(fallback_catalog.read_text(encoding="utf-8"))
            sys_items: Dict[str, Any] = {}
            s_idx = 0
            for g in raw_cat:
                for _, it in (g.get("items") or {}).items():
                    pn = strip_mc(it.get("name", "")).strip()
                    if not pn or pn in ("Đóng", "Về Đại Sảnh (/tntd)"):
                        continue
                    if s_idx >= len(slot_pool):
                        break
                    sys_items[str(slot_pool[s_idx])] = {
                        "icon": it.get("icon", "🎛️"),
                        "name": it.get("name", ""),
                        "plain_name": pn,
                        "category": "Menu Hệ thống",
                        "status": "keep",
                        "note": "",
                        "file": it.get("file", ""),
                        "lore": it.get("lore", []),
                        "texture_url": find_tex(pn),
                    }
                    s_idx += 1
            if sys_items:
                guis.append({"id": "system_menus", "label": "Menu Hệ Thống", "category": "Menu Hệ thống", "title": "Đại Sảnh & Menu Hệ Thống", "items": sys_items})
        except Exception:
            pass

    # 2. Real NPC GUIs from active server plugins/PhongNpc/config.yml + gui.yml
    active_server = Path(server_dir) if server_dir else (workspace / "STAGING" / "P38_SMOKE_TEST")
    npc_cfg_path = active_server / "plugins" / "PhongNpc" / "config.yml"
    npc_defs = _parse_npcs_yaml(npc_cfg_path)
    npc_guis = []
    try:
        from . import npc_gui_layouts as _npcl
        stored_layouts = _npcl.load_layouts()
        plugin_gui = active_server / "plugins" / "PhongNpc" / "gui.yml"
        if plugin_gui.exists():
            import yaml as _yaml2
            try:
                raw_gui = _yaml2.safe_load(plugin_gui.read_text(encoding="utf-8", errors="replace")) or {}
                if isinstance(raw_gui, dict) and isinstance(raw_gui.get("default"), dict):
                    if not stored_layouts.get("npcs"):
                        stored_layouts = {"default": _npcl.normalize_layout(raw_gui.get("default")), "npcs": {k: _npcl.normalize_layout(v, base=_npcl.normalize_layout(raw_gui.get("default"))) for k, v in (raw_gui.get("npcs") or {}).items() if isinstance(v, dict)}}
            except Exception:
                pass
    except Exception:
        _npcl = None
        stored_layouts = {"default": {}, "npcs": {}}
    for n in npc_defs:
        gui_layout = _npcl.resolve_for_npc(stored_layouts, n) if _npcl is not None else {}
        npc_guis.append({
            "id": n.get("id", "npc"),
            "name": n.get("name", "NPC"),
            "title": strip_mc(str(n.get("title", ""))),
            "raw_title": n.get("title", ""),
            "action": n.get("action", "huongdan"),
            "realm": n.get("realm", ""),
            "world": n.get("world", "world"),
            "x": n.get("x", 0), "y": n.get("y", 0), "z": n.get("z", 0),
            "coords": f"X:{n.get('x',0)} Y:{n.get('y',0)} Z:{n.get('z',0)}",
            "profession": n.get("profession", "LIBRARIAN"),
            "color": n.get("color", "GOLD"),
            "dialogue": [
                f"Chào đạo hữu! Ta là {n.get('name','NPC')} ({strip_mc(str(n.get('title','')))}).",
                "Chọn tác vụ bên dưới để bắt đầu.",
            ],
            "buttons": [
                {"label": b.get("name", "Nút"), "action": b.get("action", ""), "slot": b.get("slot", 0), "material": b.get("material", "STONE"), "lore": b.get("lore", [])}
                for b in (gui_layout.get("buttons") or [])
            ],
            "gui_layout": gui_layout,
            "gui_customized": n.get("id") in (stored_layouts.get("npcs") or {}),
            "file": str(npc_cfg_path),
            "status": "keep",
            "note": "",
        })

    # 3. Real Command GUIs from plugin.yml files
    cmd_guis = parse_commands(workspace / "PROJECTS")

    # Merge saved gui_feedback.json
    saved_changes = []
    if feedback_file.exists():
        try:
            fb = json.loads(feedback_file.read_text(encoding="utf-8"))
            saved_changes = fb.get("changes", [])
            for ch in saved_changes:
                g = next((x for x in guis if x["id"] == ch.get("gui_id")), None)
                if g and str(ch.get("slot")) in g["items"]:
                    it = g["items"][str(ch["slot"])]
                    it["name"] = ch.get("name", it["name"])
                    it["plain_name"] = strip_mc(it["name"]).strip() or it["plain_name"]
                    it["lore"] = ch.get("lore", it["lore"])
                    it["note"] = ch.get("note", "")
                    it["status"] = "fix"
        except Exception:
            pass

    return {
        "guis": guis,
        "npcs": npc_guis,
        "npcs_path": str(npc_cfg_path),
        "npc_gui_layouts": stored_layouts,
        "commands_gui": cmd_guis,
        "pack_textures": pack_textures,
        "saved_changes": saved_changes,
    }
