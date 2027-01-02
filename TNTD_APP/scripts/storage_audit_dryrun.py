# -*- coding: utf-8 -*-
"""
TNTD Storage Guard — Standalone Read-Only Dry-Run SHA-256 Audit Script.
- NEVER modifies, moves, or deletes any file.
- Strictly skips C:\\Windows, Program Files, AppData, and protected system folders.
- Detects real SHA-256 content duplicates (independent of filenames).
- Outputs TNTD_WORKSPACE/_DISK_AUDIT_REPORT.md + data/disk_audit_result.json.
"""
from __future__ import annotations

import hashlib
import json
import os
import re
from collections import defaultdict
from datetime import datetime
from pathlib import Path

WORKSPACE = Path(os.environ.get("TNTD_WORKSPACE", str(Path.home() / "Desktop" / "TNTD_WORKSPACE")))
APP_DATA_DIR = Path(__file__).resolve().parent.parent / "data"
OUT_MD = WORKSPACE / "_DISK_AUDIT_REPORT.md"
OUT_JSON = APP_DATA_DIR / "disk_audit_result.json"

SCAN_ROOTS = [
    Path.home() / "Desktop",
    Path.home() / "OneDrive" / "Máy tính",
    Path.home() / "Documents",
    Path.home() / "Downloads",
    Path(r"E:\ASUS"),
]

SKIP_DIRS = {
    "windows", "program files", "program files (x86)", "appdata",
    "$recycle.bin", "system volume information", "windowsapps",
    "wpsystem", "wudownloadcache", "node_modules", ".git", "__pycache__",
    ".gradle", ".m2", "cache",
}
PROTECTED_RE = re.compile(
    r"(\\server_paper\\world|\\releases\\|\\documentation\\90_archive\\|"
    r"\\logs\\legacy_mod_root_logs\\|\\secrets\\|\\professional_pre_remediation_|"
    r"\\tntd_mod_fabric_archive\\|\\archive_from_c_2026\\)",
    re.IGNORECASE,
)

MIN_SIZE = 1024 * 1024  # 1 MB


def fmt(b: int) -> str:
    if b >= 1024 ** 3:
        return f"{b / (1024 ** 3):.2f} GB"
    if b >= 1024 ** 2:
        return f"{b / (1024 ** 2):.2f} MB"
    return f"{b / 1024:.1f} KB"


def sha256_file(path: Path, limit: int | None = None) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        if limit:
            h.update(f.read(limit))
        else:
            for ch in iter(lambda: f.read(1024 * 1024), b""):
                h.update(ch)
    return h.hexdigest()


def main() -> None:
    t0 = datetime.now()
    size_buckets: dict[int, list[str]] = defaultdict(list)
    total_files = 0
    total_bytes = 0
    seen_real = set()

    for root in SCAN_ROOTS:
        if not root.exists():
            continue
        rp = str(root.resolve()).lower()
        if rp in seen_real:
            continue
        seen_real.add(rp)
        for dp, dns, fns in os.walk(root):
            dns[:] = [d for d in dns if d.lower() not in SKIP_DIRS]
            for fn in fns:
                fp = os.path.join(dp, fn)
                try:
                    sz = os.path.getsize(fp)
                except OSError:
                    continue
                total_files += 1
                total_bytes += sz
                if sz >= MIN_SIZE:
                    size_buckets[sz].append(fp)

    hash_groups: dict[tuple[str, int], list[str]] = defaultdict(list)
    for sz, paths in sorted(size_buckets.items(), key=lambda kv: kv[0] * (len(kv[1]) - 1), reverse=True):
        if len(paths) < 2:
            continue
        qbuckets: dict[str, list[str]] = defaultdict(list)
        for p in paths:
            try:
                qbuckets[sha256_file(Path(p), limit=65536)].append(p)
            except OSError:
                pass
        for qp in qbuckets.values():
            if len(qp) < 2:
                continue
            for p in qp:
                try:
                    hash_groups[(sha256_file(Path(p)), sz)].append(p)
                except OSError:
                    pass

    dups = []
    reclaim_total = 0
    for (digest, sz), paths in hash_groups.items():
        if len(paths) < 2:
            continue
        paths_s = sorted(paths, key=lambda p: (0 if PROTECTED_RE.search(p) else 1, 0 if "server_paper" in p.lower() else 1, len(p)))
        keep, extras = paths_s[0], paths_s[1:]
        ex_list = []
        rec = 0
        for ex in extras:
            prot = bool(PROTECTED_RE.search(ex))
            ex_list.append({"path": ex, "protected": prot, "reason": "Vùng bảo vệ" if prot else ""})
            if not prot:
                rec += sz
        reclaim_total += rec
        dups.append({"sha256": digest, "size_bytes": sz, "count": len(paths), "reclaimable_bytes": rec, "keep": keep, "duplicates": ex_list})

    dups.sort(key=lambda d: d["reclaimable_bytes"], reverse=True)
    result = {
        "generated_at": datetime.now().isoformat(timespec="seconds"),
        "total_files_scanned": total_files,
        "total_bytes_scanned": total_bytes,
        "duplicate_groups_count": len(dups),
        "total_reclaimable_duplicate_bytes": reclaim_total,
        "top_duplicates": dups[:60],
    }
    APP_DATA_DIR.mkdir(parents=True, exist_ok=True)
    OUT_JSON.write_text(json.dumps(result, ensure_ascii=False, indent=2), encoding="utf-8")

    md = [
        "# _DISK_AUDIT_REPORT.md (Dry-Run SHA-256)",
        f"- Quét lúc: `{result['generated_at']}` (chỉ đọc, không xóa/di chuyển)",
        f"- Tổng file: **{total_files:,}** ({fmt(total_bytes)})",
        f"- Nhóm trùng SHA-256 (≥ 1 MB): **{len(dups)}**",
        f"- Tiết kiệm tiềm năng (ngoài vùng bảo vệ): **{fmt(reclaim_total)}**",
        "",
        "| # | SHA-256 | Kích thước | Số bản | Tiết kiệm | KEEP | DUPE |",
        "| :---: | :---: | ---: | :---: | ---: | :--- | :--- |",
    ]
    for i, g in enumerate(dups[:35], 1):
        dstr = "<br>".join((f"[PROTECTED] `{d['path']}`" if d["protected"] else f"`{d['path']}`") for d in g["duplicates"][:3])
        md.append(f"| {i} | `{g['sha256'][:12]}` | {fmt(g['size_bytes'])} | {g['count']} | {fmt(g['reclaimable_bytes'])} | `{g['keep']}` | {dstr} |")
    OUT_MD.write_text("\n".join(md) + "\n", encoding="utf-8")
    print(f"[DRY-RUN] {total_files:,} files | {len(dups)} groups | reclaimable {fmt(reclaim_total)} | {(datetime.now()-t0).total_seconds():.1f}s")


if __name__ == "__main__":
    main()
