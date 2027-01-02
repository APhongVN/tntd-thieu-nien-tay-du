# -*- coding: utf-8 -*-
"""
TNTD Model 3D operations — extracted from workspace_ops.py to keep the Hub maintainable.
Handles .bbmodel listing/reading/import/save/audit/template generation.
"""
from __future__ import annotations

import json
import os
import re
import shutil
import uuid as uuid_lib
from datetime import datetime
from pathlib import Path
from typing import Any, Dict, List

from . import model_commands as mcmd


def list_bbmodels(workspace: Path) -> List[Dict[str, Any]]:
    out = []
    skip_dirs = {"BACKUPS", "STAGING", "RELEASES", "SERVER_PAPER", "logs", "cache", "libraries", "versions", ".gradle", "build", "bluemap", "config", "plugins"}
    seen = set()
    try:
        for root, dirs, files in os.walk(workspace):
            dirs[:] = [d for d in dirs if d not in skip_dirs and not d.startswith("world")]
            for fn in files:
                if not fn.lower().endswith(".bbmodel"):
                    continue
                f = Path(root) / fn
                try:
                    if not f.is_file():
                        continue
                    rp = str(f)
                    if rp in seen:
                        continue
                    seen.add(rp)
                    out.append({"name": f.name, "path": rp, "rel": str(f.relative_to(workspace)).replace("\\", "/"), "size_kb": round(f.stat().st_size / 1024, 1)})
                except OSError:
                    continue
    except OSError:
        pass
    out.sort(key=lambda x: x["name"].lower())
    return out


def _safe_path(target: Path, allowed_roots: List[Path]) -> bool:
    try:
        res = target.resolve()
        low = str(res).lower()
        if any(p in low for p in ("\\90_archive\\", "\\legacy_mod_root_logs\\", "\\tntd_mod_fabric_archive\\", "\\secrets\\", "\\professional_pre_remediation_")):
            return False
        return any(str(res).lower().startswith(str(r.resolve()).lower()) for r in allowed_roots)
    except Exception:
        return False


def read_bbmodel(path_str: str, allowed_roots: List[Path]) -> Dict[str, Any]:
    p = Path(path_str)
    if not p.is_absolute() and allowed_roots:
        for r in allowed_roots:
            cand = r / path_str
            if cand.exists():
                p = cand
                break
    if not _safe_path(p, allowed_roots) or p.suffix.lower() != ".bbmodel":
        raise PermissionError("File .bbmodel không hợp lệ.")
    data = json.loads(p.read_text(encoding="utf-8", errors="replace"))
    elements = []
    for idx, el in enumerate((data.get("elements") or [])[:400]):
        if isinstance(el, dict) and "from" in el and "to" in el:
            row = {
                "uuid": el.get("uuid") or f"el_{idx}",
                "name": el.get("name", f"cube_{idx}"),
                "from": [round(float(v), 3) for v in el["from"]],
                "to": [round(float(v), 3) for v in el["to"]],
                "origin": [round(float(v), 3) for v in el.get("origin", [0, 0, 0])],
                "rotation": [round(float(v), 2) for v in el.get("rotation", [0, 0, 0])],
                "color": el.get("color", idx % 8),
                "hex": el.get("_tntd_hex", ""),
                "visible": el.get("visibility", True) is not False,
            }
            if el.get("faces"):
                row["faces"] = el.get("faces")
            elements.append(row)
    groups = data.get("groups") or []
    bone_names = [g.get("name") for g in groups if isinstance(g, dict) and g.get("name")]
    if not bone_names:
        def collect(node: Any) -> None:
            if isinstance(node, dict) and node.get("name"):
                bone_names.append(node["name"])
                for ch in node.get("children", []):
                    collect(ch)
        for n in (data.get("outliner") or []):
            collect(n)

    textures = []
    for t in (data.get("textures") or [])[:8]:
        if isinstance(t, dict):
            src = t.get("source", "")
            textures.append({
                "name": t.get("name", "tex.png"),
                "width": t.get("width", 16), "height": t.get("height", 16),
                "has_preview": src.startswith("data:image/"),
                "source": src if src.startswith("data:image/") else "",
            })

    anims = []
    for a in (data.get("animations") or [])[:25]:
        if isinstance(a, dict):
            anims.append({
                "name": a.get("name", "anim"),
                "length": float(a.get("length", 1.0) or 1.0),
                "loop": a.get("loop", "once"),
                "bones_count": len(a.get("animators") or {}),
            })

    return {
        "name": data.get("name", p.stem),
        "path": str(p),
        "format_version": (data.get("meta") or {}).get("format_version", "4.10"),
        "resolution": data.get("resolution", {"width": 16, "height": 16}),
        "elements_count": len(data.get("elements") or []),
        "elements": elements,
        "bones": bone_names[:60],
        "textures": textures,
        "animations": anims,
        "doc": data,
    }


def read_bbmodel_doc(path_str: str, allowed_roots: List[Path]) -> tuple[Path, Dict[str, Any]]:
    """Read a full .bbmodel JSON document (preserving outliner/groups/textures/animations)."""
    p = Path(path_str)
    if not p.is_absolute() and allowed_roots:
        for r in allowed_roots:
            cand = r / path_str
            if cand.exists():
                p = cand
                break
    if not _safe_path(p, allowed_roots) or p.suffix.lower() != ".bbmodel" or not p.is_file():
        raise PermissionError("File .bbmodel không hợp lệ.")
    data = json.loads(p.read_text(encoding="utf-8", errors="replace"))
    if not isinstance(data, dict):
        raise ValueError("Nội dung .bbmodel phải là JSON object.")
    return p, mcmd.normalize_doc(data, name=str(data.get("name") or p.stem))


def _safe_model_filename(name: str, fallback: str = "model_moi") -> str:
    base = Path(str(name or fallback)).name.strip()
    for ext in (".bbmodel", ".json"):
        if base.lower().endswith(ext):
            base = base[:-len(ext)]
    base = re.sub(r"[^A-Za-z0-9_\- ]+", "_", base).strip(" ._-")
    if not base:
        base = fallback
    return base[:80] + ".bbmodel"


def save_bbmodel_doc(
    path_or_name: str,
    doc: Dict[str, Any],
    allowed_roots: List[Path],
    backup_dir: Path,
    *,
    new_name: str = "",
    workspace: Path | None = None,
    overwrite: bool = True,
) -> Dict[str, Any]:
    ws = workspace or (allowed_roots[0] if allowed_roots else Path.cwd())
    model_dir = ws / "RESOURCEPACKS" / "blockbench"
    model_dir.mkdir(parents=True, exist_ok=True)

    if new_name:
        fn = _safe_model_filename(new_name, str(doc.get("name") or "model_moi"))
        target = model_dir / fn
        if target.exists() and not overwrite:
            stem = target.stem
            n = 2
            while (model_dir / f"{stem}_{n}.bbmodel").exists():
                n += 1
            target = model_dir / f"{stem}_{n}.bbmodel"
    elif path_or_name:
        cand = Path(path_or_name)
        if not cand.is_absolute():
            cand = ws / path_or_name
        if cand.suffix.lower() != ".bbmodel":
            cand = model_dir / _safe_model_filename(path_or_name, str(doc.get("name") or "model_moi"))
        target = cand
    else:
        target = model_dir / _safe_model_filename(str(doc.get("name") or "model_moi"))

    if not _safe_path(target, allowed_roots + [model_dir]):
        raise PermissionError("Đường dẫn model không hợp lệ hoặc thuộc vùng bảo vệ.")
    target.parent.mkdir(parents=True, exist_ok=True)
    out = mcmd.normalize_doc(doc, name=(target.stem if new_name else str(doc.get("name") or target.stem)))
    backup_name = ""
    if target.exists():
        backup_dir.mkdir(parents=True, exist_ok=True)
        backup_name = f"{target.name}.{datetime.now().strftime('%Y%m%d_%H%M%S')}.bak"
        shutil.copy2(target, backup_dir / backup_name)
    target.write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")
    payload = mcmd._model_payload(out, str(target))
    rel = str(target.relative_to(ws)).replace("\\", "/") if str(target).lower().startswith(str(ws).lower()) else target.name
    return {
        "ok": True,
        "path": str(target),
        "rel": rel,
        "name": target.name,
        "backup": backup_name,
        "elements_count": len(out.get("elements") or []),
        "model": payload,
        "model_entry": {"name": target.name, "path": str(target), "rel": rel, "size_kb": round(target.stat().st_size / 1024, 1)},
    }


def import_bbmodel_content(
    filename: str,
    content: str,
    allowed_roots: List[Path],
    backup_dir: Path,
    *,
    workspace: Path | None = None,
    overwrite: bool = False,
) -> Dict[str, Any]:
    ws = workspace or (allowed_roots[0] if allowed_roots else Path.cwd())
    txt = (content or "").strip()
    if not txt:
        return {"ok": False, "error": "File rỗng."}
    try:
        raw = json.loads(txt)
    except json.JSONDecodeError as ex:
        return {"ok": False, "error": f"JSON lỗi dòng {ex.lineno}, cột {ex.colno}: {ex.msg}"}
    if isinstance(raw, dict) and isinstance(raw.get("model"), str):
        raw = raw["model"]
    elif isinstance(raw, dict) and isinstance(raw.get("model"), dict) and isinstance(raw["model"].get("elements"), list):
        raw = raw["model"]
    if isinstance(raw, list):
        raw = {"elements": raw}
    if not isinstance(raw, dict):
        return {"ok": False, "error": "Nội dung .bbmodel phải là JSON object có 'elements'."}
    if not isinstance(raw.get("elements"), list):
        raw["elements"] = []
    base_name = str(raw.get("name") or Path(filename or "model_import").stem)
    model_dir = ws / "RESOURCEPACKS" / "blockbench"
    model_dir.mkdir(parents=True, exist_ok=True)
    src_name = Path(str(filename or base_name)).name
    target_name = _safe_model_filename(src_name or base_name, base_name)
    target = model_dir / target_name
    renamed = False
    if target.exists() and not overwrite:
        stem = target.stem
        n = 2
        while (model_dir / f"{stem}_{n}.bbmodel").exists():
            n += 1
        target = model_dir / f"{stem}_{n}.bbmodel"
        renamed = True
    if not _safe_path(target, allowed_roots + [model_dir]):
        return {"ok": False, "error": "Tên/đường dẫn file không hợp lệ."}
    doc = mcmd.normalize_doc(raw, name=str(raw.get("name") or target.stem))
    backup_name = ""
    if target.exists():
        backup_dir.mkdir(parents=True, exist_ok=True)
        backup_name = f"{target.name}.{datetime.now().strftime('%Y%m%d_%H%M%S')}.bak"
        shutil.copy2(target, backup_dir / backup_name)
    target.write_text(json.dumps(doc, ensure_ascii=False, indent=2), encoding="utf-8")
    rel = str(target.relative_to(ws)).replace("\\", "/")
    return {
        "ok": True,
        "path": str(target),
        "rel": rel,
        "name": target.name,
        "renamed": renamed,
        "backup": backup_name,
        "elements_count": len(doc.get("elements") or []),
        "doc": doc,
        "model": mcmd._model_payload(doc, str(target)),
        "model_entry": {"name": target.name, "path": str(target), "rel": rel, "size_kb": round(target.stat().st_size / 1024, 1)},
    }


def save_bbmodel_elements(path_str: str, elements_in: List[Dict[str, Any]], allowed_roots: List[Path], backup_dir: Path) -> Dict[str, Any]:
    p = Path(path_str)
    if not _safe_path(p, allowed_roots) or p.suffix.lower() != ".bbmodel":
        raise PermissionError("File .bbmodel không hợp lệ.")
    backup_dir.mkdir(parents=True, exist_ok=True)
    bak_name = f"{p.name}.{datetime.now().strftime('%Y%m%d_%H%M%S')}.bak"
    shutil.copy2(p, backup_dir / bak_name)

    data = json.loads(p.read_text(encoding="utf-8", errors="replace"))
    old_by_uuid = {str(e.get("uuid")): e for e in (data.get("elements") or []) if isinstance(e, dict) and e.get("uuid")}
    new_elems = []
    for idx, ein in enumerate(elements_in):
        uid = str(ein.get("uuid") or uuid_lib.uuid4())
        base = dict(old_by_uuid.get(uid, {}))
        base["uuid"] = uid
        base["name"] = str(ein.get("name", f"cube_{idx}"))
        base["from"] = [round(float(v), 3) for v in ein.get("from", [0, 0, 0])]
        base["to"] = [round(float(v), 3) for v in ein.get("to", [4, 4, 4])]
        base["origin"] = [round(float(v), 3) for v in ein.get("origin", [0, 0, 0])]
        base["rotation"] = [round(float(v), 2) for v in ein.get("rotation", [0, 0, 0])]
        base["visibility"] = bool(ein.get("visible", True))
        if ein.get("hex"):
            base["_tntd_hex"] = str(ein["hex"])
        if "faces" not in base:
            base["faces"] = {f: {"uv": [0, 0, 4, 4], "texture": 0} for f in ("north", "east", "south", "west", "up", "down")}
        new_elems.append(base)
    data["elements"] = new_elems
    p.write_text(json.dumps(data, ensure_ascii=False, indent=2), encoding="utf-8")
    return {"ok": True, "backup": bak_name, "elements_count": len(new_elems)}


def ai_audit_bbmodel(model: Dict[str, Any]) -> Dict[str, Any]:
    tips, issues = [], []
    if not model.get("bones"):
        issues.append("Chưa có bone/outliner — thêm root → body → head/arms/legs để chạy animation.")
    bad_bones = [b for b in model.get("bones", []) if not re.match(r"^[a-z0-9_]+$", b)]
    if bad_bones:
        issues.append(f"Nên đặt tên bone chữ thường không dấu: {', '.join(bad_bones[:5])}")
    if not model.get("animations"):
        tips.append("Gợi ý thêm animation: idle, walk, attack.")
    if model.get("elements_count", 0) <= 3:
        tips.append("Model ít khối — bấm AI Thêm phụ kiện (Vương miện / Hào quang / Kiếm / Cánh) để tạo dáng uy nghi.")
    tips.append("Bảng màu Tây Du: Vàng #E9C46A · Cam #F4A261 · Ngọc #8ECAE6 · Viền tối #1E293B.")
    return {"ok": len(issues) == 0, "issues": issues, "tips": tips}


def generate_bbmodel_template(name: str, kind: str, out_dir: Path) -> Dict[str, Any]:
    slug = re.sub(r"[^a-z0-9_]+", "_", name.lower()).strip("_") or "tntd_model"
    out_dir.mkdir(parents=True, exist_ok=True)
    if kind == "weapon":
        elements = [
            {"uuid": str(uuid_lib.uuid4()), "name": "grip", "from": [7.5, 0, 7.5], "to": [8.5, 9, 8.5], "origin": [8, 4.5, 8], "_tntd_hex": "#78350F"},
            {"uuid": str(uuid_lib.uuid4()), "name": "guard", "from": [5.5, 9, 6.8], "to": [10.5, 10.6, 9.2], "origin": [8, 9.8, 8], "_tntd_hex": "#E9C46A"},
            {"uuid": str(uuid_lib.uuid4()), "name": "blade", "from": [7.0, 10.6, 7.6], "to": [9.0, 24, 8.4], "origin": [8, 12, 8], "_tntd_hex": "#8ECAE6"},
            {"uuid": str(uuid_lib.uuid4()), "name": "pommel", "from": [7.0, -1.5, 7.0], "to": [9.0, 0, 9.0], "origin": [8, -0.7, 8], "_tntd_hex": "#F4A261"},
        ]
    else:
        elements = [
            {"uuid": str(uuid_lib.uuid4()), "name": "leg_l", "from": [4, 0, 6], "to": [7.8, 12, 10], "origin": [6, 12, 8], "_tntd_hex": "#334155"},
            {"uuid": str(uuid_lib.uuid4()), "name": "leg_r", "from": [8.2, 0, 6], "to": [12, 12, 10], "origin": [10, 12, 8], "_tntd_hex": "#334155"},
            {"uuid": str(uuid_lib.uuid4()), "name": "torso", "from": [4, 12, 5.5], "to": [12, 24, 10.5], "origin": [8, 12, 8], "_tntd_hex": "#991B1B"},
            {"uuid": str(uuid_lib.uuid4()), "name": "chest_plate", "from": [3.6, 16, 5.1], "to": [12.4, 23, 10.9], "origin": [8, 19, 8], "_tntd_hex": "#E9C46A"},
            {"uuid": str(uuid_lib.uuid4()), "name": "head", "from": [4, 24, 4], "to": [12, 32, 12], "origin": [8, 24, 8], "_tntd_hex": "#F5D0B5"},
            {"uuid": str(uuid_lib.uuid4()), "name": "crown", "from": [3.5, 31.5, 3.5], "to": [12.5, 34, 12.5], "origin": [8, 32, 8], "_tntd_hex": "#F4A261"},
            {"uuid": str(uuid_lib.uuid4()), "name": "arm_l", "from": [0, 12, 6], "to": [4, 24, 10], "origin": [4, 22, 8], "_tntd_hex": "#7C2D12"},
            {"uuid": str(uuid_lib.uuid4()), "name": "arm_r", "from": [12, 12, 6], "to": [16, 24, 10], "origin": [12, 22, 8], "_tntd_hex": "#7C2D12"},
            {"uuid": str(uuid_lib.uuid4()), "name": "halo", "from": [2, 27, 13], "to": [14, 39, 14], "origin": [8, 33, 13.5], "_tntd_hex": "#8ECAE6"},
        ]
    bb = {
        "meta": {"format_version": "4.10", "model_format": "free", "box_uv": False},
        "name": slug, "resolution": {"width": 64, "height": 64}, "elements": elements,
        "groups": [{"name": "root", "origin": [8, 0, 8]}, {"name": "body", "origin": [8, 12, 8]}],
        "outliner": [{"name": "root", "origin": [8, 0, 8], "children": [{"name": "body", "origin": [8, 12, 8], "children": []}]}],
        "animations": [{"name": "idle", "loop": "loop", "length": 2.0, "animators": {}}],
    }
    fp = out_dir / f"{slug}.bbmodel"
    fp.write_text(json.dumps(bb, ensure_ascii=False, indent=2), encoding="utf-8")
    return {"ok": True, "path": str(fp), "name": fp.name}
