# -*- coding: utf-8 -*-
"""Model 3D command processor used by /api/models/command.

Lets admins edit .bbmodel files like a real 3D studio from a command box:
add/delete/duplicate, set from/to/origin/rotation/color, move, scale, mirror,
rotate, center, animations, new/load/save/audit.
"""
from __future__ import annotations

import copy
import json
import re
import shlex
import uuid as uuid_lib
from pathlib import Path
from typing import Any, Dict, List, Optional, Tuple


PRESETS: Dict[str, Dict[str, Any]] = {
    "cube": {"name": "new_cube", "from": [4, 12, 4], "to": [12, 20, 12], "origin": [8, 16, 8], "hex": "#8ECAE6"},
    "crown": {"name": "crown", "from": [3, 31.5, 3], "to": [13, 35, 13], "origin": [8, 32, 8], "hex": "#E9C46A"},
    "halo": {"name": "halo", "from": [1, 26, 13], "to": [15, 40, 14], "origin": [8, 33, 13.5], "hex": "#F4A261"},
    "wing_l": {"name": "wing_l", "from": [-10, 16, 11], "to": [3, 30, 12.2], "origin": [3, 22, 11.6], "rotation": [0, 18, -12], "hex": "#E9C46A"},
    "wing_r": {"name": "wing_r", "from": [13, 16, 11], "to": [26, 30, 12.2], "origin": [13, 22, 11.6], "rotation": [0, -18, 12], "hex": "#E9C46A"},
    "weapon": {"name": "staff_ruyi", "from": [16, 0, 7], "to": [17.5, 36, 8.5], "origin": [16.75, 18, 7.75], "hex": "#F4A261"},
    "cape": {"name": "cape", "from": [3.5, 4, 10.6], "to": [12.5, 24, 11.8], "origin": [8, 24, 11], "rotation": [12, 0, 0], "hex": "#B91C1C"},
    "head": {"name": "head", "from": [4, 24, 4], "to": [12, 32, 12], "origin": [8, 24, 8], "hex": "#F5D0B5"},
    "arm_l": {"name": "arm_l", "from": [0, 12, 6], "to": [4, 24, 10], "origin": [4, 22, 8], "hex": "#7C2D12"},
    "arm_r": {"name": "arm_r", "from": [12, 12, 6], "to": [16, 24, 10], "origin": [12, 22, 8], "hex": "#7C2D12"},
    "leg_l": {"name": "leg_l", "from": [4, 0, 6], "to": [7.8, 12, 10], "origin": [6, 12, 8], "hex": "#334155"},
    "leg_r": {"name": "leg_r", "from": [8.2, 0, 6], "to": [12, 12, 10], "origin": [10, 12, 8], "hex": "#334155"},
    "torso": {"name": "torso", "from": [4, 12, 5.5], "to": [12, 24, 10.5], "origin": [8, 12, 8], "hex": "#991B1B"},
}

HELP_TEXT = (
    "Lệnh Model 3D: help · info · audit · new <tên> [hero|weapon] · add <preset|box> [tên] [x0 y0 z0 x1 y1 z1] · "
    "delete <idx|tên> · select <idx|tên> · rename <tên mới> · set <idx|tên> <from|to|origin|rotation|hex|name> <giá trị...> · "
    "move <dx> <dy> <dz> [idx|tên] · scale <hệ số> [idx|tên] · mirror <x|y|z> · center · rotate <x> <y> <z> [idx|tên] · "
    "duplicate [idx|tên] · color <#hex> [idx|tên] · bones add <tên>|remove <tên>|list · anim add <tên>|remove <tên>|list · "
    "save [tên file] · load <đường dẫn .bbmodel> · repo <tên> <preset> [số lượng] [spacing]"
)


def _num(s: Any, default: float = 0.0) -> float:
    try:
        return float(str(s).replace(",", "."))
    except Exception:
        return default


def _vec3(parts: List[Any], default: List[float] | None = None) -> List[float]:
    d = default or [0.0, 0.0, 0.0]
    return [round(_num(parts[i], d[i]), 3) if i < len(parts) else d[i] for i in range(3)]


def _new_uuid() -> str:
    return str(uuid_lib.uuid4())


def blank_doc(name: str = "custom_model") -> Dict[str, Any]:
    return {
        "meta": {"format_version": "4.10", "model_format": "free", "box_uv": False},
        "name": name,
        "resolution": {"width": 64, "height": 64},
        "elements": [],
        "groups": [{"name": "root", "origin": [8, 0, 8]}, {"name": "body", "origin": [8, 12, 8]}],
        "outliner": [{"name": "root", "origin": [8, 0, 8], "children": [{"name": "body", "origin": [8, 12, 8], "children": []}]}],
        "animations": [{"name": "idle", "loop": "loop", "length": 2.0, "animators": {}}],
        "textures": [],
    }


def normalize_doc(doc: Optional[Dict[str, Any]], name: str = "") -> Dict[str, Any]:
    out = copy.deepcopy(doc) if isinstance(doc, dict) else blank_doc(name or "custom_model")
    out.setdefault("meta", {"format_version": "4.10", "model_format": "free", "box_uv": False})
    if name:
        out["name"] = name
    elif not out.get("name"):
        out["name"] = "custom_model"
    out.setdefault("resolution", {"width": 64, "height": 64})
    out.setdefault("groups", [])
    out.setdefault("outliner", [])
    out.setdefault("animations", [])
    out.setdefault("textures", [])
    elems = []
    for idx, e in enumerate(out.get("elements") or []):
        if not isinstance(e, dict) or "from" not in e or "to" not in e:
            continue
        ee = copy.deepcopy(e)
        ee.setdefault("uuid", _new_uuid())
        ee.setdefault("name", f"cube_{idx}")
        ee["from"] = [round(_num(v), 3) for v in (list(ee["from"]) + [0, 0, 0])[:3]]
        ee["to"] = [round(_num(v), 3) for v in (list(ee["to"]) + [0, 0, 0])[:3]]
        ee["origin"] = [round(_num(v), 3) for v in (list(ee.get("origin", [0, 0, 0])) + [0, 0, 0])[:3]]
        ee["rotation"] = [round(_num(v), 2) for v in (list(ee.get("rotation", [0, 0, 0])) + [0, 0, 0])[:3]]
        if ee.get("_tntd_hex") and not re.match(r"^#[0-9a-fA-F]{6}$", str(ee["_tntd_hex"])):
            ee.pop("_tntd_hex", None)
        elems.append(ee)
    out["elements"] = elems
    return out


def _model_payload(doc: Dict[str, Any], path: str = "") -> Dict[str, Any]:
    """Build the compact model view expected by model_editor_3d.js."""
    cn = normalize_doc(doc)
    elements = []
    for idx, el in enumerate(cn["elements"][:400]):
        elements.append({
            "uuid": el.get("uuid") or f"el_{idx}",
            "name": el.get("name", f"cube_{idx}"),
            "from": el["from"],
            "to": el["to"],
            "origin": el.get("origin", [0, 0, 0]),
            "rotation": el.get("rotation", [0, 0, 0]),
            "color": el.get("color", idx % 8),
            "hex": el.get("_tntd_hex", ""),
            "visible": el.get("visibility", True) is not False,
        })
    bones = [g.get("name") for g in (cn.get("groups") or []) if isinstance(g, dict) and g.get("name")]
    if not bones:
        def collect(node: Any) -> None:
            if isinstance(node, dict) and node.get("name"):
                bones.append(node["name"])
                for ch in node.get("children", []):
                    collect(ch)
        for n in cn.get("outliner") or []:
            collect(n)
    textures = []
    for t in (cn.get("textures") or [])[:8]:
        if isinstance(t, dict):
            src = str(t.get("source", ""))
            textures.append({
                "name": t.get("name", "tex.png"),
                "width": t.get("width", 16),
                "height": t.get("height", 16),
                "has_preview": src.startswith("data:image/"),
                "source": src if src.startswith("data:image/") else "",
            })
    anims = []
    for a in (cn.get("animations") or [])[:25]:
        if isinstance(a, dict):
            anims.append({
                "name": a.get("name", "anim"),
                "length": _num(a.get("length", 1.0), 1.0) or 1.0,
                "loop": a.get("loop", "once"),
                "bones_count": len(a.get("animators") or {}),
            })
    return {
        "name": cn.get("name", "custom_model"),
        "path": path,
        "format_version": (cn.get("meta") or {}).get("format_version", "4.10"),
        "resolution": cn.get("resolution", {"width": 16, "height": 16}),
        "elements_count": len(cn.get("elements") or []),
        "elements": elements,
        "bones": bones[:60],
        "textures": textures,
        "animations": anims,
        "doc": cn,
    }


def _find_index(elems: List[Dict[str, Any]], token: str) -> int:
    if not token:
        return -1
    try:
        i = int(token)
        if 0 <= i < len(elems):
            return i
    except Exception:
        pass
    low = token.lower()
    for i, el in enumerate(elems):
        if str(el.get("name", "")).lower() == low:
            return i
    for i, el in enumerate(elems):
        if low in str(el.get("name", "")).lower():
            return i
    return -1


def _clone_elem(el: Dict[str, Any]) -> Dict[str, Any]:
    c = copy.deepcopy(el)
    c["uuid"] = _new_uuid()
    return c


def _scale_vec(v: List[float], center: List[float], factor: float) -> List[float]:
    return [round(center[i] + (v[i] - center[i]) * factor, 3) for i in range(3)]


def _rotate_point(p: List[float], pivot: List[float], deg: List[float]) -> List[float]:
    import math
    x, y, z = p[0] - pivot[0], p[1] - pivot[1], p[2] - pivot[2]
    rx, ry, rz = (d * math.pi / 180.0 for d in deg)
    if rx:
        c, s = math.cos(rx), math.sin(rx)
        y, z = y * c - z * s, y * s + z * c
    if ry:
        c, s = math.cos(ry), math.sin(ry)
        x, z = x * c + z * s, -x * s + z * c
    if rz:
        c, s = math.cos(rz), math.sin(rz)
        x, y = x * c - y * s, x * s + y * c
    return [round(x + pivot[0], 3), round(y + pivot[1], 3), round(z + pivot[2], 3)]


def apply_command(
    doc_in: Optional[Dict[str, Any]],
    command: str,
    *,
    path: str = "",
    workspace: Optional[Path] = None,
    save_callback=None,
    load_callback=None,
) -> Dict[str, Any]:
    """Apply one text command. Never raises; returns {ok, message, doc, model, ...}."""
    raw = (command or "").strip()
    if not raw:
        return {"ok": False, "message": "Lệnh rỗng.", "doc": normalize_doc(doc_in)}
    try:
        parts = shlex.split(raw, posix=True)
    except Exception:
        parts = raw.split()
    if not parts:
        return {"ok": False, "message": "Lệnh rỗng.", "doc": normalize_doc(doc_in)}
    cmd = parts[0].lower()
    args = parts[1:]
    doc = normalize_doc(doc_in, name=(Path(path).stem if path else ""))
    elems = doc["elements"]
    selected_idx = -1
    saved = False
    new_path = path
    note = ""

    if cmd in ("help", "?", "huongdan"):
        return {"ok": True, "message": HELP_TEXT, "doc": doc, "model": _model_payload(doc, path), "selected_idx": -1}

    if cmd == "info":
        return {
            "ok": True,
            "message": f"Model {doc.get('name')} · {len(elems)} khối · {len(doc.get('animations', []))} animation · {len(doc.get('groups', []))} bone",
            "doc": doc, "model": _model_payload(doc, path), "selected_idx": -1,
        }

    if cmd == "audit":
        from . import workspace_ops as wops
        aud = wops.ai_audit_bbmodel(_model_payload(doc, path))
        msg = ("✓ Đạt kiểm tra. " if aud.get("ok") else "⚠ Cần sửa: " + "; ".join(aud.get("issues", []))) + " | " + " · ".join(aud.get("tips", [])[:3])
        return {"ok": True, "message": msg, "doc": doc, "model": _model_payload(doc, path), "audit": aud, "selected_idx": -1}

    if cmd in ("new", "create"):
        name = args[0] if args else "model_moi"
        kind = (args[1].lower() if len(args) > 1 else "hero")
        if kind not in ("hero", "boss", "weapon"):
            kind = "hero"
        slug = re.sub(r"[^a-z0-9_]+", "_", name.lower()).strip("_") or "model_moi"
        d = blank_doc(slug)
        from . import workspace_ops as wops
        tmp_dir = Path(workspace or Path.cwd()) / "__tmp_model_cmd__"
        template = wops.generate_bbmodel_template(slug, "weapon" if kind == "weapon" else "boss", tmp_dir)
        tmp_file = Path(template.get("path", ""))
        if tmp_file.exists():
            try:
                raw = json.loads(tmp_file.read_text(encoding="utf-8", errors="replace"))
                d = normalize_doc(raw, name=slug)
                tmp_file.unlink()
            except Exception:
                pass
        try:
            if tmp_dir.exists() and not any(tmp_dir.iterdir()):
                tmp_dir.rmdir()
        except Exception:
            pass
        if not d["elements"]:
            d["elements"] = [{"uuid": _new_uuid(), "name": "body", "from": [4, 12, 4], "to": [12, 24, 12], "origin": [8, 12, 8], "rotation": [0, 0, 0], "_tntd_hex": "#E9C46A", "visibility": True}]
        return {
            "ok": True, "message": f"Đã tạo model mới '{slug}' ({kind}) với {len(d['elements'])} khối. Bấm Lưu để ghi file.",
            "doc": d, "model": _model_payload(d, ""), "new_model": True, "selected_idx": 0,
        }

    if cmd in ("add", "them"):
        preset = (args[0].lower() if args else "cube")
        if preset in PRESETS:
            p = copy.deepcopy(PRESETS[preset])
            if len(args) > 1 and args[1].lower() not in ("box",):
                p["name"] = args[1]
            el = {"uuid": _new_uuid(), "name": p["name"], "from": p["from"], "to": p["to"], "origin": p["origin"],
                  "rotation": p.get("rotation", [0, 0, 0]), "_tntd_hex": p.get("hex", "#8ECAE6"), "visibility": True}
            elems.append(el)
            selected_idx = len(elems) - 1
            return {"ok": True, "message": f"Đã thêm khối '{el['name']}' (#{selected_idx}).", "doc": doc, "model": _model_payload(doc, path), "selected_idx": selected_idx}
        if preset in ("box", "cube_raw", "custom"):
            name = args[1] if len(args) > 1 else "box"
            nums = args[2:]
            if len(nums) >= 6:
                f = _vec3(nums[:3]); t = _vec3(nums[3:6])
            else:
                f = [4, 12, 4]; t = [12, 20, 12]
            hexv = next((a for a in nums[6:] if re.match(r"^#[0-9a-fA-F]{6}$", a)), "#8ECAE6")
            el = {"uuid": _new_uuid(), "name": name, "from": f, "to": t, "origin": [round((f[0]+t[0])/2, 3), f[1], round((f[2]+t[2])/2, 3)],
                  "rotation": [0, 0, 0], "_tntd_hex": hexv, "visibility": True}
            elems.append(el)
            selected_idx = len(elems) - 1
            return {"ok": True, "message": f"Đã thêm khối '{name}' (#{selected_idx}).", "doc": doc, "model": _model_payload(doc, path), "selected_idx": selected_idx}
        return {"ok": False, "message": f"Không có preset '{preset}'. Có: {', '.join(PRESETS)} hoặc box <tên> x0 y0 z0 x1 y1 z1 [hex].", "doc": doc, "model": _model_payload(doc, path)}

    if cmd in ("repo", "repeat"):
        # repo <tên> <preset> [số lượng] [spacing]
        preset = (args[1].lower() if len(args) > 1 else "cube")
        if preset not in PRESETS:
            return {"ok": False, "message": f"Preset không hợp lệ. Có: {', '.join(PRESETS)}", "doc": doc}
        base_name = args[0] if args else preset
        count = max(1, min(30, int(_num(args[2], 3) if len(args) > 2 else 3)))
        spacing = _num(args[3], 2.0) if len(args) > 3 else 2.0
        for i in range(count):
            p = copy.deepcopy(PRESETS[preset])
            el = {"uuid": _new_uuid(), "name": f"{base_name}_{i+1}", "from": [round(p["from"][0] + i*spacing, 3), p["from"][1], p["from"][2]],
                  "to": [round(p["to"][0] + i*spacing, 3), p["to"][1], p["to"][2]], "origin": p["origin"],
                  "rotation": p.get("rotation", [0, 0, 0]), "_tntd_hex": p.get("hex", "#8ECAE6"), "visibility": True}
            elems.append(el)
        selected_idx = len(elems) - 1
        return {"ok": True, "message": f"Đã tạo {count} khối {preset} cách nhau {spacing}.", "doc": doc, "model": _model_payload(doc, path), "selected_idx": selected_idx}

    if cmd in ("delete", "del", "xoa"):
        if not args:
            return {"ok": False, "message": "Cần chỉ số hoặc tên khối: delete <idx|tên>", "doc": doc}
        idx = _find_index(elems, args[0])
        if idx < 0:
            return {"ok": False, "message": f"Không tìm thấy khối '{args[0]}'.", "doc": doc}
        nm = elems[idx].get("name")
        elems.pop(idx)
        selected_idx = min(idx, len(elems) - 1)
        return {"ok": True, "message": f"Đã xóa khối '{nm}'.", "doc": doc, "model": _model_payload(doc, path), "selected_idx": selected_idx}

    if cmd in ("select", "chon"):
        idx = _find_index(elems, args[0] if args else "")
        if idx < 0:
            return {"ok": False, "message": f"Không tìm thấy khối '{args[0] if args else ''}'.", "doc": doc}
        return {"ok": True, "message": f"Đã chọn #{idx} {elems[idx].get('name')}.", "doc": doc, "model": _model_payload(doc, path), "selected_idx": idx}

    if cmd in ("rename", "doi_ten"):
        if not args:
            return {"ok": False, "message": "Dùng: rename <tên mới> [idx|tên cũ]", "doc": doc}
        if len(args) >= 2:
            idx = _find_index(elems, args[1])
            new_name = args[0]
        else:
            if not elems:
                return {"ok": False, "message": "Model chưa có khối.", "doc": doc}
            idx = 0
            new_name = args[0]
        if idx < 0:
            return {"ok": False, "message": f"Không tìm thấy khối '{args[-1]}'.", "doc": doc}
        old = elems[idx].get("name")
        elems[idx]["name"] = new_name
        return {"ok": True, "message": f"Đã đổi tên '{old}' → '{new_name}'.", "doc": doc, "model": _model_payload(doc, path), "selected_idx": idx}

    if cmd == "set":
        if len(args) < 3:
            return {"ok": False, "message": "Dùng: set <idx|tên> <from|to|origin|rotation|hex|name> <giá trị...>", "doc": doc}
        idx = _find_index(elems, args[0])
        if idx < 0:
            return {"ok": False, "message": f"Không tìm thấy khối '{args[0]}'.", "doc": doc}
        field = args[1].lower()
        vals = args[2:]
        el = elems[idx]
        if field in ("from", "to", "origin", "rotation"):
            if len(vals) < 3:
                return {"ok": False, "message": f"Cần 3 số cho {field}: set <idx> {field} x y z", "doc": doc}
            el[field] = _vec3(vals[:3], el.get(field, [0, 0, 0]))
        elif field in ("hex", "color", "mau"):
            hv = vals[0]
            if not re.match(r"^#[0-9a-fA-F]{6}$", hv):
                return {"ok": False, "message": "Mã màu phải dạng #RRGGBB, vd #E9C46A.", "doc": doc}
            el["_tntd_hex"] = hv
        elif field == "name":
            el["name"] = " ".join(vals)
        elif field == "visible":
            el["visibility"] = vals[0].lower() not in ("0", "false", "off", "an")
        else:
            return {"ok": False, "message": f"Thuộc tính không hỗ trợ: {field}", "doc": doc}
        return {"ok": True, "message": f"Đã cập nhật '{el.get('name')}' .{field}.", "doc": doc, "model": _model_payload(doc, path), "selected_idx": idx}

    if cmd in ("move", "dich"):
        if len(args) < 3:
            return {"ok": False, "message": "Dùng: move <dx> <dy> <dz> [idx|tên]", "doc": doc}
        delta = _vec3(args[:3])
        target = args[3] if len(args) > 3 else ""
        idx = _find_index(elems, target) if target else -1
        if target and idx < 0:
            return {"ok": False, "message": f"Không tìm thấy khối '{target}'.", "doc": doc}
        targets = [idx] if idx >= 0 else list(range(len(elems)))
        for i in targets:
            el = elems[i]
            for k in ("from", "to", "origin"):
                el[k] = [round(el[k][j] + delta[j], 3) for j in range(3)]
        return {"ok": True, "message": f"Đã dời {len(targets)} khối theo ({delta[0]}, {delta[1]}, {delta[2]}).", "doc": doc, "model": _model_payload(doc, path), "selected_idx": idx}

    if cmd in ("scale", "phong_to"):
        if not args:
            return {"ok": False, "message": "Dùng: scale <hệ số> [idx|tên]", "doc": doc}
        factor = _num(args[0], 1.0)
        if factor <= 0:
            return {"ok": False, "message": "Hệ số phải > 0.", "doc": doc}
        target = args[1] if len(args) > 1 else ""
        idx = _find_index(elems, target) if target else -1
        if target and idx < 0:
            return {"ok": False, "message": f"Không tìm thấy khối '{target}'.", "doc": doc}
        targets = [idx] if idx >= 0 else list(range(len(elems)))
        center = [8.0, 0.0, 8.0]
        for i in targets:
            el = elems[i]
            el["from"] = _scale_vec(el["from"], center, factor)
            el["to"] = _scale_vec(el["to"], center, factor)
            el["origin"] = _scale_vec(el["origin"], center, factor)
        return {"ok": True, "message": f"Đã scale {len(targets)} khối ×{factor}.", "doc": doc, "model": _model_payload(doc, path), "selected_idx": idx}

    if cmd in ("mirror", "lat"):
        axis = (args[0].lower() if args else "x")
        if axis not in ("x", "y", "z"):
            return {"ok": False, "message": "Dùng: mirror x|y|z", "doc": doc}
        ai = {"x": 0, "y": 1, "z": 2}[axis]
        # Mirror around X/Z = 8, Y = 12 (model center) — standard Blockbench mirror.
        pivot = 8.0 if ai != 1 else 12.0
        for el in elems:
            f = el["from"]; t = el["to"]
            nf = pivot * 2 - t[ai]
            nt = pivot * 2 - f[ai]
            el["from"][ai] = round(nf, 3)
            el["to"][ai] = round(nt, 3)
            el["origin"][ai] = round(pivot * 2 - el["origin"][ai], 3)
            rot = el.get("rotation", [0, 0, 0])
            if ai == 0:
                rot[1] = -rot[1]; rot[2] = -rot[2]
            elif ai == 1:
                rot[0] = -rot[0]; rot[2] = -rot[2]
            else:
                rot[0] = -rot[0]; rot[1] = -rot[1]
            el["rotation"] = rot
        return {"ok": True, "message": f"Đã lật đối xứng theo trục {axis.upper()} ({len(elems)} khối).", "doc": doc, "model": _model_payload(doc, path)}

    if cmd in ("center", "canh_giua"):
        if not elems:
            return {"ok": False, "message": "Model chưa có khối.", "doc": doc}
        xs0 = min(e["from"][0] for e in elems); xs1 = max(e["to"][0] for e in elems)
        zs0 = min(e["from"][2] for e in elems); zs1 = max(e["to"][2] for e in elems)
        dx = round(8.0 - (xs0 + xs1) / 2.0, 3)
        dz = round(8.0 - (zs0 + zs1) / 2.0, 3)
        for el in elems:
            for k in ("from", "to", "origin"):
                el[k][0] = round(el[k][0] + dx, 3)
                el[k][2] = round(el[k][2] + dz, 3)
        return {"ok": True, "message": f"Đã căn giữa X/Z (dời {dx}, {dz}).", "doc": doc, "model": _model_payload(doc, path)}

    if cmd in ("rotate", "xoay"):
        if len(args) < 3:
            return {"ok": False, "message": "Dùng: rotate <x°> <y°> <z°> [idx|tên]", "doc": doc}
        deg = _vec3(args[:3])
        target = args[3] if len(args) > 3 else ""
        idx = _find_index(elems, target) if target else -1
        if target and idx < 0:
            return {"ok": False, "message": f"Không tìm thấy khối '{target}'.", "doc": doc}
        targets = [idx] if idx >= 0 else list(range(len(elems)))
        pivot = [8.0, 12.0, 8.0]
        for i in targets:
            el = elems[i]
            el["from"] = _rotate_point(el["from"], pivot, deg)
            el["to"] = _rotate_point(el["to"], pivot, deg)
            el["origin"] = _rotate_point(el["origin"], pivot, deg)
            el["rotation"] = [round(el["rotation"][j] + deg[j], 2) for j in range(3)]
        return {"ok": True, "message": f"Đã xoay {len(targets)} khối ({deg[0]}°, {deg[1]}°, {deg[2]}°).", "doc": doc, "model": _model_payload(doc, path), "selected_idx": idx}

    if cmd in ("duplicate", "dup", "nhanban"):
        if not elems:
            return {"ok": False, "message": "Model chưa có khối.", "doc": doc}
        target = args[0] if args else ""
        idx = _find_index(elems, target) if target else 0
        if idx < 0:
            return {"ok": False, "message": f"Không tìm thấy khối '{target}'.", "doc": doc}
        c = _clone_elem(elems[idx])
        c["name"] = str(c.get("name", "cube")) + "_copy"
        c["from"][0] = round(c["from"][0] + 2, 3); c["to"][0] = round(c["to"][0] + 2, 3)
        c["origin"][0] = round(c["origin"][0] + 2, 3)
        elems.append(c)
        selected_idx = len(elems) - 1
        return {"ok": True, "message": f"Đã nhân bản '{elems[idx].get('name')}' → #{selected_idx}.", "doc": doc, "model": _model_payload(doc, path), "selected_idx": selected_idx}

    if cmd in ("color", "mau"):
        if not args or not re.match(r"^#[0-9a-fA-F]{6}$", args[0]):
            return {"ok": False, "message": "Dùng: color <#hex> [idx|tên]", "doc": doc}
        hv = args[0]
        target = args[1] if len(args) > 1 else ""
        idx = _find_index(elems, target) if target else -1
        if target and idx < 0:
            return {"ok": False, "message": f"Không tìm thấy khối '{target}'.", "doc": doc}
        targets = [idx] if idx >= 0 else list(range(len(elems)))
        for i in targets:
            elems[i]["_tntd_hex"] = hv
        return {"ok": True, "message": f"Đã đổi màu {len(targets)} khối thành {hv}.", "doc": doc, "model": _model_payload(doc, path), "selected_idx": idx}

    if cmd in ("bones", "bone"):
        sub = (args[0].lower() if args else "list")
        groups = doc.setdefault("groups", [])
        if sub == "list":
            names = [g.get("name") for g in groups if isinstance(g, dict)]
            return {"ok": True, "message": "Bones: " + (", ".join(str(n) for n in names) or "(trống)"), "doc": doc, "model": _model_payload(doc, path)}
        if sub == "add":
            if len(args) < 2:
                return {"ok": False, "message": "Dùng: bones add <tên>", "doc": doc}
            groups.append({"name": args[1], "origin": [8, 0, 8]})
            return {"ok": True, "message": f"Đã thêm bone '{args[1]}'.", "doc": doc, "model": _model_payload(doc, path)}
        if sub == "remove":
            if len(args) < 2:
                return {"ok": False, "message": "Dùng: bones remove <tên>", "doc": doc}
            before = len(groups)
            doc["groups"] = [g for g in groups if str(g.get("name", "")).lower() != args[1].lower()]
            return {"ok": True, "message": f"Đã xoá {before - len(doc['groups'])} bone.", "doc": doc, "model": _model_payload(doc, path)}
        return {"ok": False, "message": "Dùng: bones list|add|remove", "doc": doc}

    if cmd in ("anim", "animation"):
        sub = (args[0].lower() if args else "list")
        anims = doc.setdefault("animations", [])
        if sub == "list":
            names = [a.get("name", "?") for a in anims if isinstance(a, dict)]
            return {"ok": True, "message": "Animations: " + (", ".join(str(n) for n in names) or "(trống)"), "doc": doc, "model": _model_payload(doc, path)}
        if sub == "add":
            name = args[1] if len(args) > 1 else "idle"
            anims.append({"name": name, "loop": "loop", "length": 2.0, "animators": {}})
            return {"ok": True, "message": f"Đã thêm animation '{name}'.", "doc": doc, "model": _model_payload(doc, path)}
        if sub == "remove":
            name = args[1] if len(args) > 1 else ""
            before = len(anims)
            doc["animations"] = [a for a in anims if str(a.get("name", "")).lower() != name.lower()]
            return {"ok": True, "message": f"Đã xoá {before - len(doc['animations'])} animation.", "doc": doc, "model": _model_payload(doc, path)}
        return {"ok": False, "message": "Dùng: anim list|add|remove", "doc": doc}

    if cmd in ("save", "luu"):
        new_name = args[0] if args else ""
        if not save_callback:
            return {"ok": False, "message": "Không có bộ lưu file được cấu hình.", "doc": doc}
        res = save_callback(path, doc, new_name)
        if not res.get("ok"):
            return {"ok": False, "message": res.get("error", "Lỗi lưu file."), "doc": doc, "model": _model_payload(doc, path)}
        new_path = res.get("path", path)
        if res.get("name"):
            doc["name"] = Path(res["name"]).stem
        saved = True
        return {
            "ok": True, "message": f"Đã lưu {Path(new_path).name} ({res.get('elements_count', len(elems))} khối)." + (f" Backup: {res.get('backup')}" if res.get("backup") else ""),
            "doc": doc, "model": _model_payload(doc, new_path), "saved": saved, "path": new_path, "rel": res.get("rel", ""),
            "model_entry": res.get("model_entry", {}), "backup": res.get("backup", ""),
        }

    if cmd in ("load", "mo"):
        if not args:
            return {"ok": False, "message": "Dùng: load <đường dẫn .bbmodel>", "doc": doc}
        if load_callback:
            res = load_callback(args[0])
            if not res.get("ok"):
                return {"ok": False, "message": res.get("error", "Không đọc được model."), "doc": doc}
            nd = res["doc"]
            return {"ok": True, "message": f"Đã nạp {args[0]}.", "doc": nd, "model": _model_payload(nd, res.get("path", "")), "loaded": True, "path": res.get("path", "")}
        return {"ok": False, "message": "Không có bộ nạp file được cấu hình.", "doc": doc}

    return {"ok": False, "message": f"Lệnh '{cmd}' không hỗ trợ. Gõ help để xem danh sách.", "doc": doc, "model": _model_payload(doc, path)}
