import hashlib
import json
import os
import re
from collections import defaultdict
from datetime import datetime
from pathlib import Path

SCAN_ROOTS = [
    Path(r"C:\Users\ASUS\Desktop"),
    Path(r"C:\Users\ASUS\Documents"),
    Path(r"C:\Users\ASUS\Downloads"),
    Path(r"E:\ASUS"),
]

# Optional summary-only extra roots on E:
SUMMARY_ONLY_ROOTS = [
    Path(r"E:\Bandicam"),
    Path(r"E:\OllamaModels"),
    Path(r"E:\node_modules"),
]

SKIP_DIR_NAMES = {
    "windows",
    "program files",
    "program files (x86)",
    "appdata",
    "$recycle.bin",
    "system volume information",
    "windowsapps",
    "wpsystem",
    "wudownloadcache",
    "node_modules",
    ".git",
    "__pycache__",
    ".gradle",
    ".m2",
    "cache",
}

STUDY_KEYWORDS = re.compile(
    r"(cisp|gradexelite|vat\s*ly|vatly|triet\s*hoc|triethoc|stirling|hinh\s*hoa|ve\s*ky\s*thuat|"
    r"chu\s*the\s*tu\s*duy|bai\s*tap|baitap|on\s*tap|ontap|ass\d|chuong\s*\d|dut-|26thxd|111260079|"
    r"hoc\s*tap|truong|do\s*an|bao\s*cao\s*mo\s*hinh)",
    re.IGNORECASE,
)

MOD_KEYWORDS = re.compile(
    r"(02_mod_fabric|mod_fabric|fabric-1\.21|mod_research|thieunientaydu_mod|archive_2026|"
    r"fabric-api|fabric-loader|fabricloader)",
    re.IGNORECASE,
)

TNTD_KEYWORDS = re.compile(
    r"(tntd|thieu\s*nien\s*tay\s*du|phongcore|phongbot|server_paper|sakurayama|sakura-square|"
    r"castledungeon|pvpbox|prismatic\s*royalty|fishingdistrict|minecraft_server_master_spec|"
    r"mcstacker|itemedit|p4[0-9]|p3[0-9])",
    re.IGNORECASE,
)

ACTIVE_WORLD_RE = re.compile(r"\\SERVER_PAPER\\world(_nether|_the_end)?(\\|$)", re.IGNORECASE)
LIVE_DB_EXTS = {".db", ".sqlite", ".sqlite3", ".db-wal", ".db-shm", ".sqlite-wal", ".sqlite-shm"}

MIN_HASH_SIZE = 1024 * 1024  # 1 MB threshold for fast, high-impact duplicate detection
HASH_CHUNK = 1024 * 1024
# First 64 KB + size fingerprint before full SHA-256 to avoid wasting I/O on unique same-size files
QUICK_CHUNK = 64 * 1024


def quick_hash_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        h.update(f.read(QUICK_CHUNK))
    return h.hexdigest()


def format_size(num_bytes: int) -> str:
    if num_bytes >= 1024 ** 3:
        return f"{num_bytes / (1024 ** 3):.2f} GB"
    if num_bytes >= 1024 ** 2:
        return f"{num_bytes / (1024 ** 2):.2f} MB"
    if num_bytes >= 1024:
        return f"{num_bytes / 1024:.1f} KB"
    return f"{num_bytes} B"


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        while True:
            chunk = f.read(HASH_CHUNK)
            if not chunk:
                break
            h.update(chunk)
    return h.hexdigest()


def is_protected(path_str: str) -> tuple[bool, str]:
    low = path_str.lower()
    if ACTIVE_WORLD_RE.search(path_str):
        return True, "Active world (SERVER_PAPER)"
    ext = Path(path_str).suffix.lower()
    if ext in LIVE_DB_EXTS and "\\server_paper\\" in low:
        return True, "Live server DB"
    if "\\backups\\professional_pre_remediation_" in low:
        return True, "Latest pre-remediation backup"
    if "\\secrets\\" in low:
        return True, "Secrets folder"
    return False, ""


def dir_size(root: Path, max_files: int = 200000) -> tuple[int, int]:
    total = 0
    count = 0
    for dp, dns, fns in os.walk(root):
        dns[:] = [d for d in dns if d.lower() not in {".git"}]
        for fn in fns:
            count += 1
            if count > max_files:
                return total, count
            fp = os.path.join(dp, fn)
            try:
                total += os.path.getsize(fp)
            except OSError:
                pass
    return total, count


def main():
    t0 = datetime.now()
    print(f"[AUDIT] Starting READ-ONLY dry-run scan at {t0.isoformat(timespec='seconds')}...", flush=True)

    # 1. Top-level folder sizes
    top_sizes = {}
    for root in SCAN_ROOTS:
        if not root.exists():
            continue
        items = []
        try:
            for entry in os.scandir(root):
                try:
                    if entry.is_dir(follow_symlinks=False):
                        sz, cnt = dir_size(Path(entry.path))
                        items.append({"name": entry.name, "path": entry.path, "type": "dir", "bytes": sz, "files": cnt})
                    else:
                        sz = entry.stat(follow_symlinks=False).st_size
                        items.append({"name": entry.name, "path": entry.path, "type": "file", "bytes": sz, "files": 1})
                except OSError:
                    pass
        except OSError:
            pass
        items.sort(key=lambda x: x["bytes"], reverse=True)
        top_sizes[str(root)] = items

    # TNTD_WORKSPACE top-level breakdown
    ws = Path(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE")
    ws_sizes = []
    if ws.exists():
        for entry in os.scandir(ws):
            try:
                if entry.is_dir(follow_symlinks=False):
                    sz, cnt = dir_size(Path(entry.path))
                    ws_sizes.append({"name": entry.name, "path": entry.path, "type": "dir", "bytes": sz, "files": cnt})
                else:
                    sz = entry.stat(follow_symlinks=False).st_size
                    ws_sizes.append({"name": entry.name, "path": entry.path, "type": "file", "bytes": sz, "files": 1})
            except OSError:
                pass
        ws_sizes.sort(key=lambda x: x["bytes"], reverse=True)

    # Extra summary-only roots
    extra_sizes = []
    for root in SUMMARY_ONLY_ROOTS:
        if root.exists():
            sz, cnt = dir_size(root)
            extra_sizes.append({"path": str(root), "bytes": sz, "files": cnt})

    # 2. Walk all SCAN_ROOTS to collect files for classification & SHA-256 duplicate detection
    size_buckets = defaultdict(list)
    mod_candidates = []
    study_candidates = []
    tntd_scattered = []
    cache_candidates = []
    total_files = 0
    total_bytes = 0

    # Track top-level mod/study dirs we already record so lists stay clean
    seen_mod_dirs = set()
    seen_study_items = set()

    for root in SCAN_ROOTS:
        if not root.exists():
            continue
        for dp, dns, fns in os.walk(root):
            dp_path = Path(dp)
            dp_low = dp.lower()

            # Check if directory is a Mod Fabric / ARCHIVE dir
            dp_name_low = dp_path.name.lower()
            if (
                MOD_KEYWORDS.search(dp_name_low)
                or dp_name_low in {"02_mod_fabric", "mod_research"}
                or dp_name_low.startswith("archive_")
            ):
                parent_already = any(str(dp_path).startswith(p + os.sep) for p in seen_mod_dirs)
                if not parent_already:
                    seen_mod_dirs.add(str(dp_path))
                    sz, cnt = dir_size(dp_path)
                    mod_candidates.append({"path": str(dp_path), "bytes": sz, "files": cnt, "kind": "dir"})

            # Check if directory is a study project dir (outside TNTD_WORKSPACE)
            if "tntd_workspace" not in dp_low and STUDY_KEYWORDS.search(dp_path.name):
                parent_already = any(str(dp_path).startswith(p + os.sep) for p in seen_study_items)
                if not parent_already and dp_path.parent in {
                    Path(r"C:\Users\ASUS\Desktop"),
                    Path(r"C:\Users\ASUS\Documents"),
                    Path(r"C:\Users\ASUS\Downloads"),
                    Path(r"E:\ASUS"),
                    Path(r"E:\ASUS\Data"),
                    Path(r"E:\ASUS\Development"),
                    Path(r"E:\ASUS\UserData"),
                }:
                    seen_study_items.add(str(dp_path))
                    sz, cnt = dir_size(dp_path)
                    study_candidates.append({"path": str(dp_path), "bytes": sz, "files": cnt, "kind": "dir"})

            # Filter skipped dirs for recursive hashing
            dns[:] = [d for d in dns if d.lower() not in SKIP_DIR_NAMES]

            for fn in fns:
                fp = os.path.join(dp, fn)
                try:
                    sz = os.path.getsize(fp)
                except OSError:
                    continue
                total_files += 1
                total_bytes += sz

                if sz >= MIN_HASH_SIZE:
                    size_buckets[sz].append(fp)

                # Scattered study files (in Desktop/Downloads/Documents/E:\ASUS outside TNTD_WORKSPACE)
                if "tntd_workspace" not in dp_low and STUDY_KEYWORDS.search(fn):
                    if not any(fp.startswith(p + os.sep) for p in seen_study_items):
                        study_candidates.append({"path": fp, "bytes": sz, "files": 1, "kind": "file"})

                # Scattered TNTD files outside TNTD_WORKSPACE
                if "tntd_workspace" not in dp_low and TNTD_KEYWORDS.search(fn):
                    tntd_scattered.append({"path": fp, "bytes": sz, "kind": "file"})

                # Mod JARs or mod logs outside already-listed mod dirs
                fn_low = fn.lower()
                if ("fabric" in fn_low and (fn_low.endswith(".jar") or fn_low.endswith(".log") or fn_low.endswith(".zip"))):
                    if not any(fp.startswith(p + os.sep) for p in seen_mod_dirs):
                        mod_candidates.append({"path": fp, "bytes": sz, "files": 1, "kind": "file"})

    # 3. Pre-filter with quick 64KB hash, then full SHA-256 ONLY on colliding pairs
    hash_groups = defaultdict(list)
    candidate_size_count = sum(len(v) for v in size_buckets.values() if len(v) > 1)
    print(f"[AUDIT] Files scanned: {total_files:,} ({format_size(total_bytes)}). Quick-filtering {candidate_size_count:,} size-matched candidates (>= 1 MB)...", flush=True)

    hashed = 0
    for sz, paths in sorted(size_buckets.items(), key=lambda kv: kv[0] * (len(kv[1]) - 1), reverse=True):
        if len(paths) < 2:
            continue
        qbuckets = defaultdict(list)
        for p in paths:
            try:
                qbuckets[quick_hash_file(Path(p))].append(p)
            except OSError:
                pass
        for qp in qbuckets.values():
            if len(qp) < 2:
                continue
            for p in qp:
                try:
                    digest = sha256_file(Path(p))
                    hash_groups[(digest, sz)].append(p)
                    hashed += 1
                except OSError:
                    pass

    duplicates = []
    total_reclaimable_dup = 0
    for (digest, sz), paths in hash_groups.items():
        if len(paths) < 2:
            continue
        # Sort so the best "keep" candidate is FIRST:
        # 1) protected active files first
        # 2) inside TNTD_WORKSPACE/SERVER_PAPER or PROJECTS or RESOURCEPACKS
        # 3) not in ARCHIVE/STAGING/BACKUPS/Downloads
        def keep_score(p: str):
            prot, _ = is_protected(p)
            low = p.lower()
            if prot:
                return (0, len(p))
            if "\\tntd_workspace\\server_paper\\" in low:
                return (1, len(p))
            if "\\tntd_workspace\\projects\\" in low:
                return (2, len(p))
            if "\\tntd_workspace\\resourcepacks\\" in low:
                return (3, len(p))
            if "\\tntd_workspace\\" in low and "\\backups\\" not in low and "\\staging\\" not in low and "\\archive_" not in low:
                return (4, len(p))
            if "\\downloads\\" in low:
                return (8, len(p))
            if "\\backups\\" in low or "\\archive_" in low or "\\staging\\" in low:
                return (9, len(p))
            return (5, len(p))

        paths_sorted = sorted(paths, key=keep_score)
        keep = paths_sorted[0]
        extras = paths_sorted[1:]
        reclaim_here = 0
        extra_info = []
        for ex in extras:
            prot, reason = is_protected(ex)
            extra_info.append({"path": ex, "protected": prot, "reason": reason})
            if not prot:
                reclaim_here += sz
        total_reclaimable_dup += reclaim_here
        duplicates.append({
            "sha256": digest,
            "size_bytes": sz,
            "count": len(paths),
            "reclaimable_bytes": reclaim_here,
            "keep": keep,
            "duplicates": extra_info,
        })

    duplicates.sort(key=lambda d: d["reclaimable_bytes"], reverse=True)

    # Calculate staging / old archive / backup sizes inside TNTD_WORKSPACE
    ws_staging_bytes = 0
    ws_archive_bytes = 0
    ws_backups_bytes = 0
    for item in ws_sizes:
        n = item["name"].lower()
        if n == "staging":
            ws_staging_bytes += item["bytes"]
        elif n.startswith("archive_") or n == "mod_research":
            ws_archive_bytes += item["bytes"]
        elif n == "backups":
            ws_backups_bytes += item["bytes"]

    result = {
        "generated_at": datetime.now().isoformat(timespec="seconds"),
        "total_files_scanned": total_files,
        "total_bytes_scanned": total_bytes,
        "hashed_candidates": hashed,
        "duplicate_groups_count": len(duplicates),
        "total_reclaimable_duplicate_bytes": total_reclaimable_dup,
        "ws_staging_bytes": ws_staging_bytes,
        "ws_archive_bytes": ws_archive_bytes,
        "ws_backups_bytes": ws_backups_bytes,
        "top_sizes": top_sizes,
        "ws_sizes": ws_sizes,
        "extra_sizes": extra_sizes,
        "mod_candidates": sorted(mod_candidates, key=lambda x: x["bytes"], reverse=True),
        "study_candidates": sorted(study_candidates, key=lambda x: x["bytes"], reverse=True),
        "tntd_scattered": sorted(tntd_scattered, key=lambda x: x["bytes"], reverse=True),
        "top_duplicates": duplicates[:60],
    }

    out_json = Path(__file__).resolve().parent.parent / "data" / "disk_audit_result.json"
    out_json.write_text(json.dumps(result, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"[AUDIT] Done in {(datetime.now() - t0).total_seconds():.1f}s")
    print(f"[AUDIT] Duplicate groups: {len(duplicates)}, Reclaimable (unprotected dupes): {format_size(total_reclaimable_dup)}")
    print(f"[AUDIT] WS STAGING: {format_size(ws_staging_bytes)}, ARCHIVE/MOD_RESEARCH: {format_size(ws_archive_bytes)}, BACKUPS: {format_size(ws_backups_bytes)}")
    print(f"[AUDIT] Mod candidates: {len(mod_candidates)}, Study candidates: {len(study_candidates)}, TNTD scattered: {len(tntd_scattered)}")


if __name__ == "__main__":
    main()
