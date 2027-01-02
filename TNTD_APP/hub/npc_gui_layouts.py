# -*- coding: utf-8 -*-
"""Per-NPC GUI layout store + YAML exporter for PhongNpc.

Hub is the source of truth (`.vault/npc_gui_layouts.json`); saving a layout also
syncs `STAGING/P38_SMOKE_TEST/plugins/PhongNpc/gui.yml` so the Java plugin can
render every NPC's own chest GUI (title, size, border, header, buttons, actions).
"""
from __future__ import annotations

import copy
import json
import re
import shutil
from datetime import datetime
from pathlib import Path
from typing import Any, Dict, List, Optional

import yaml

LAYOUT_FILE = Path(__file__).resolve().parent.parent / ".vault" / "npc_gui_layouts.json"

DEFAULT_BUTTONS: List[Dict[str, Any]] = [
    {"slot": 20, "material": "BOOK", "name": "§eHướng dẫn", "lore": ["§7Mở Đại Sảnh Menu 54 ô", "§7và các lệnh chính"], "action": "huongdan"},
    {"slot": 21, "material": "EXPERIENCE_BOTTLE", "name": "§6Tu vi & Đột phá", "lore": ["§7Mở tu vi, chọn tướng,", "§7đột phá cảnh giới"], "action": "tudao"},
    {"slot": 22, "material": "NETHER_STAR", "name": "§fChiêu thức", "lore": ["§7Xem 4 chiêu của tướng", "§7và vũ khí chiến đấu"], "action": "kynang"},
    {"slot": 23, "material": "COMPASS", "name": "§dDịch chuyển 5 cõi", "lore": ["§7Hoa Quả Sơn, Long Cung,", "§7Địa Phủ, Thiên Đình, Tây Thiên"], "action": "dichchuyen"},
    {"slot": 24, "material": "GOLD_INGOT", "name": "§aCửa hàng", "lore": ["§7Mua bán Linh Thạch", "§7và chợ người chơi"], "action": "thuongnhan"},
    {"slot": 29, "material": "ANVIL", "name": "§bChế tạo & Cường hóa", "lore": ["§7Chế tạo đan dược, bùa", "§7và cường hóa vũ khí +12"], "action": "renluyen"},
    {"slot": 30, "material": "DRAGON_EGG", "name": "§cBoss & Nhiệm vụ", "lore": ["§7Xem lịch boss trong tuần", "§7và nhiệm vụ ngày"], "action": "sukien"},
    {"slot": 31, "material": "ENDER_PEARL", "name": "§9Liên kết Discord", "lore": ["§7Nhận mã liên kết", "§7và hỏi trợ lý AI"], "action": "cholink"},
]

DEFAULT_LAYOUT: Dict[str, Any] = {
    "title": "{name} · {title}",
    "size": 54,
    "border": "BLACK_STAINED_GLASS_PANE",
    "header": {
        "slot": 4,
        "material": "PLAYER_HEAD",
        "name": "§6✦ {name}",
        "lore": ["{title}", "§7Bấm các nút bên dưới để trò chuyện", "§8Mã NPC: {id}"],
    },
    "hall_slot": 45,
    "hall": {"material": "COMPASS", "name": "§6Về Đại Sảnh", "lore": ["§7Mở /tntd — Đại Sảnh Menu 54 ô"]},
    "close_slot": 53,
    "close": {"material": "BARRIER", "name": "§cĐóng", "lore": ["§7Bấm để đóng cửa sổ"]},
    "buttons": DEFAULT_BUTTONS,
    "open_on_click": True,
}


def clean_material(value: Any, default: str = "STONE") -> str:
    m = re.sub(r"[^A-Za-z0-9_]", "_", str(value or "").strip().upper()).strip("_")
    return m or default


def _norm_lore(value: Any) -> List[str]:
    if isinstance(value, str):
        return [ln for ln in value.splitlines() if ln.strip()] or ([value] if value else [])
    if isinstance(value, (list, tuple)):
        return [str(x) for x in value if str(x) != ""]
    return []


def _merge(base: Dict[str, Any], override: Dict[str, Any]) -> Dict[str, Any]:
    out = copy.deepcopy(base)
    for k, v in (override or {}).items():
        if k in ("header", "hall", "close") and isinstance(v, dict) and isinstance(out.get(k), dict):
            out[k] = {**out[k], **v}
        elif k == "buttons" and isinstance(v, list):
            out[k] = copy.deepcopy(v)
        else:
            out[k] = copy.deepcopy(v)
    return out


def _norm_size(value: Any, default: int = 54) -> int:
    try:
        n = int(value)
    except Exception:
        n = default
    n = max(9, min(54, ((n + 8) // 9) * 9))
    return n


def normalize_layout(raw: Optional[Dict[str, Any]], base: Optional[Dict[str, Any]] = None) -> Dict[str, Any]:
    merged = _merge(base or DEFAULT_LAYOUT, raw or {})
    size = _norm_size(merged.get("size", 54))

    def clean_slot(v: Any, default: int) -> int:
        try:
            n = int(v)
        except Exception:
            n = default
        return max(0, min(size - 1, n))

    def clean_spec(key: str, slot_key: str) -> Dict[str, Any]:
        spec = merged.get(key) if isinstance(merged.get(key), dict) else {}
        dspec = DEFAULT_LAYOUT.get(key, {}) if isinstance(DEFAULT_LAYOUT.get(key), dict) else {}
        slot_default = int(merged.get(slot_key, dspec.get("slot", 0)) or 0)
        return {
            "slot": clean_slot(spec.get("slot", slot_default), slot_default),
            "material": clean_material(spec.get("material", dspec.get("material", "STONE")), clean_material(dspec.get("material", "STONE"))),
            "name": str(spec.get("name", dspec.get("name", key))),
            "lore": _norm_lore(spec.get("lore", dspec.get("lore", []))),
        }

    header = clean_spec("header", "header_slot")
    hall = clean_spec("hall", "hall_slot")
    close = clean_spec("close", "close_slot")
    hall["slot"] = clean_slot(merged.get("hall_slot", hall["slot"]), hall["slot"])
    close["slot"] = clean_slot(merged.get("close_slot", close["slot"]), close["slot"])

    seen_slots = set()
    # Reserved fixed slots (header / hall / close) must never be overwritten by action buttons.
    for fixed_slot in (header["slot"], hall["slot"], close["slot"]):
        seen_slots.add(int(fixed_slot))
    buttons: List[Dict[str, Any]] = []
    raw_buttons = merged.get("buttons", [])
    if not isinstance(raw_buttons, list):
        raw_buttons = []
    for b in raw_buttons[:60]:
        if not isinstance(b, dict):
            continue
        try:
            slot = int(b.get("slot", -1))
        except Exception:
            continue
        if slot < 0 or slot >= size or slot in seen_slots:
            continue
        seen_slots.add(slot)
        buttons.append({
            "slot": slot,
            "material": clean_material(b.get("material", "STONE"), "STONE"),
            "name": str(b.get("name", "Nút mới")),
            "lore": _norm_lore(b.get("lore", [])),
            "action": str(b.get("action", "huongdan") or "huongdan").strip(),
        })
    buttons.sort(key=lambda x: x["slot"])

    return {
        "title": str(merged.get("title", "{name} · {title}") or ""),
        "size": size,
        "border": clean_material(merged.get("border", "BLACK_STAINED_GLASS_PANE"), "BLACK_STAINED_GLASS_PANE"),
        "header": header,
        "hall_slot": hall["slot"],
        "hall": hall,
        "close_slot": close["slot"],
        "close": close,
        "buttons": buttons,
        "open_on_click": bool(merged.get("open_on_click", True)),
    }


def load_layouts(path: Optional[Path] = None) -> Dict[str, Any]:
    fp = Path(path) if path else LAYOUT_FILE
    raw: Dict[str, Any] = {}
    if fp.exists():
        try:
            loaded = json.loads(fp.read_text(encoding="utf-8"))
            if isinstance(loaded, dict):
                raw = loaded
        except Exception:
            raw = {}
    default = normalize_layout(raw.get("default") if isinstance(raw.get("default"), dict) else None)
    npcs_raw = raw.get("npcs") if isinstance(raw.get("npcs"), dict) else {}
    npcs = {}
    for nid, lay in npcs_raw.items():
        if isinstance(lay, dict):
            npcs[str(nid)] = normalize_layout(lay, base=default)
    return {"default": default, "npcs": npcs}


def apply_placeholders(text: Any, npc: Dict[str, Any]) -> Any:
    if isinstance(text, str):
        vals = {
            "name": str(npc.get("name") or "NPC"),
            "title": str(npc.get("title") or ""),
            "id": str(npc.get("id") or ""),
            "world": str(npc.get("world") or "world"),
            "profession": str(npc.get("profession") or ""),
            "realm": str(npc.get("realm") or ""),
        }
        out = text
        for k, v in vals.items():
            out = out.replace("{" + k + "}", v)
        return out
    if isinstance(text, list):
        return [apply_placeholders(x, npc) for x in text]
    if isinstance(text, dict):
        return {k: (v if k == "action" else apply_placeholders(v, npc)) for k, v in text.items()}
    return text


def resolve_for_npc(layouts: Dict[str, Any], npc: Dict[str, Any]) -> Dict[str, Any]:
    nid = str(npc.get("id") or "")
    default = normalize_layout(layouts.get("default") or DEFAULT_LAYOUT)
    override = (layouts.get("npcs") or {}).get(nid) or {}
    merged = normalize_layout(_merge(default, override), base=default)
    return apply_placeholders(merged, npc)


def _yaml_layout(layout: Dict[str, Any]) -> Dict[str, Any]:
    lay = normalize_layout(layout)
    return {
        "title": lay["title"],
        "size": lay["size"],
        "border": lay["border"],
        "header": lay["header"],
        "hall-slot": lay["hall_slot"],
        "hall": lay["hall"],
        "close-slot": lay["close_slot"],
        "close": lay["close"],
        "buttons": lay["buttons"],
    }


def export_plugin_yaml(server_dir: Path, layouts: Dict[str, Any], backup_dir: Optional[Path] = None) -> Dict[str, Any]:
    """Write plugins/PhongNpc/gui.yml (with backup) for the Java runtime."""
    fp = Path(server_dir) / "plugins" / "PhongNpc" / "gui.yml"
    fp.parent.mkdir(parents=True, exist_ok=True)
    default = normalize_layout(layouts.get("default") or DEFAULT_LAYOUT)
    npcs = layouts.get("npcs") or {}
    data = {
        "settings": {"open-gui-on-click": bool(default.get("open_on_click", True))},
        "default": _yaml_layout(default),
        "npcs": {str(nid): _yaml_layout(normalize_layout(lay, base=default)) for nid, lay in npcs.items() if isinstance(lay, dict)},
    }
    backup_name = ""
    if fp.exists():
        bdir = backup_dir or (Path(__file__).resolve().parent.parent / ".vault" / "file_backups")
        bdir.mkdir(parents=True, exist_ok=True)
        backup_name = f"npc_gui_{datetime.now().strftime('%Y%m%d_%H%M%S')}.yml.bak"
        shutil.copy2(fp, bdir / backup_name)
    fp.write_text(yaml.safe_dump(data, allow_unicode=True, sort_keys=False), encoding="utf-8")
    return {"plugin_file": str(fp), "backup": backup_name}


def save_npc_layout(
    npc_id: str,
    layout: Dict[str, Any],
    *,
    apply_to_default: bool = False,
    server_dir: Optional[Path] = None,
    backup_dir: Optional[Path] = None,
    path: Optional[Path] = None,
) -> Dict[str, Any]:
    fp = Path(path) if path else LAYOUT_FILE
    layouts = load_layouts(fp)
    nid = str(npc_id or "").strip()
    if not nid:
        return {"ok": False, "error": "Thiếu mã NPC (npc_id)."}
    default = layouts["default"]
    if nid in ("default", "*") or apply_to_default:
        new_default = normalize_layout(layout, base=default)
        layouts["default"] = new_default
        if nid in ("default", "*"):
            stored = new_default
        else:
            layouts["npcs"][nid] = normalize_layout(layout, base=new_default)
            stored = layouts["npcs"][nid]
    else:
        stored = normalize_layout(layout, base=default)
        layouts["npcs"][nid] = stored

    fp.parent.mkdir(parents=True, exist_ok=True)
    tmp = fp.with_suffix(".tmp")
    tmp.write_text(json.dumps(layouts, ensure_ascii=False, indent=2), encoding="utf-8")
    tmp.replace(fp)

    yaml_res = {"plugin_file": "", "backup": ""}
    if server_dir is not None:
        try:
            yaml_res = export_plugin_yaml(server_dir, layouts, backup_dir=backup_dir)
        except Exception as e:
            return {"ok": True, "npc_id": nid, "layout": stored, "layouts": layouts, "yaml_error": str(e), **yaml_res}
    return {"ok": True, "npc_id": nid, "layout": stored, "layouts": layouts, **yaml_res}
