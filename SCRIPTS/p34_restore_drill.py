#!/usr/bin/env python3
"""p34_restore_drill.py — Gate E Restore Drill thật (cô lập, KHÔNG chạm dữ liệu staging/production).

Quy trình:
1. Chụp backup nhất quán `phong.db` bằng SQLite Online Backup API + copy `world_hub`, `world` (level.dat + toàn bộ)
   và ghi manifest SHA-256 từng file.
2. Tạo bản sao "server đang chạy" trong thư mục tạm, giả lập sự cố: ghi đè 1 byte giữa `phong.db`, xoá 1 file region,
   sửa `level.dat` — xác nhận phát hiện hỏng bằng SHA-256 / integrity_check.
3. Khôi phục từ backup vào thư mục đích, đo thời gian (giây), đối chiếu 100% SHA-256 manifest + `PRAGMA integrity_check=ok`
   + `schema_version` + số dòng các bảng chính + hash file world.
4. Ghi kết quả JSON `DOCUMENTATION/QA/P35_RESTORE_DRILL_RESULT.json` và in PASS/FAIL.
"""
import datetime, hashlib, json, os, shutil, sqlite3, sys, tempfile, time

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
SRC_PLUG = os.path.join(ROOT, "STAGING", "P27_TEST_READY", "plugins", "PhongCore")
SRC_DB = os.path.join(SRC_PLUG, "phong.db")
SRC_WORLDS = [os.path.join(ROOT, "STAGING", "P27_TEST_READY", w) for w in ("world_hub", "world")]
OUT_JSON = os.path.join(ROOT, "DOCUMENTATION", "QA", "P35_RESTORE_DRILL_RESULT.json")
KEY_TABLES = ["players", "module_data", "ledger", "balances", "mailbox", "market_listings",
              "player_settings", "boss_first_kill", "boss_top_dps", "reports"]


def sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def snapshot_db(src, dst):
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    con = sqlite3.connect("file:" + src + "?mode=ro", uri=True)
    out = sqlite3.connect(dst)
    with out:
        con.backup(out)
    out.close()
    con.close()


def manifest_tree(base):
    m = {}
    for dp, _, fs in os.walk(base):
        for fn in fs:
            p = os.path.join(dp, fn)
            rel = os.path.relpath(p, base).replace("\\", "/")
            m[rel] = {"sha256": sha256(p), "size": os.path.getsize(p)}
    return m


def db_summary(db_path):
    con = sqlite3.connect("file:" + db_path + "?mode=ro", uri=True)
    ic = con.execute("PRAGMA integrity_check").fetchone()[0]
    sv = con.execute("SELECT MAX(version) FROM schema_version").fetchone()[0]
    counts = {}
    for t in KEY_TABLES:
        try:
            counts[t] = con.execute(f"SELECT COUNT(*) FROM {t}").fetchone()[0]
        except Exception:
            counts[t] = None
    con.close()
    return {"integrity_check": ic, "schema_version": sv, "row_counts": counts}


def main():
    t0 = time.time()
    started = datetime.datetime.now(datetime.timezone.utc).isoformat()
    work = tempfile.mkdtemp(prefix="tntd_restore_drill_")
    backup_dir = os.path.join(work, "backup")
    live_dir = os.path.join(work, "simulated_failed_server")
    restored_dir = os.path.join(work, "restored_server")
    os.makedirs(backup_dir, exist_ok=True)
    os.makedirs(live_dir, exist_ok=True)
    os.makedirs(restored_dir, exist_ok=True)
    result = {"status": "FAIL", "started_utc": started}
    try:
        # 1. BACKUP
        tb = time.time()
        for name, world_path in (("world_hub", SRC_WORLDS[0]), ("world", SRC_WORLDS[1])):
            dst = os.path.join(backup_dir, name)
            shutil.copytree(world_path, dst, ignore=shutil.ignore_patterns("session.lock"))
        snapshot_db(SRC_DB, os.path.join(backup_dir, "phong.db"))
        backup_seconds = round(time.time() - tb, 2)
        backup_files = manifest_tree(backup_dir)
        backup_db_info = db_summary(os.path.join(backup_dir, "phong.db"))
        # 2. COPY LIVE + CORRUPT (isolated)
        shutil.copytree(backup_dir, live_dir, dirs_exist_ok=True)
        live_db = os.path.join(live_dir, "phong.db")
        with open(live_db, "r+b") as f:
            size = os.path.getsize(live_db)
            f.seek(size // 2)
            b = f.read(1)
            f.seek(-1, 1)
            f.write(bytes([b[0] ^ 0xFF]))
        corrupted_db_sha = sha256(live_db)
        corruption_detected_db = corrupted_db_sha != backup_files["phong.db"]["sha256"]
        # xoá 1 region file + sửa level.dat
        reg_files = sorted(f for f in backup_files if f.startswith("world/region/") and f.endswith(".mca"))
        removed_region = reg_files[0] if reg_files else None
        if removed_region:
            os.remove(os.path.join(live_dir, removed_region))
        lvl = os.path.join(live_dir, "world", "level.dat")
        with open(lvl, "ab") as f:
            f.write(b"GATEE-CORRUPT")
        live_missing = []
        for rel, meta in backup_files.items():
            p = os.path.join(live_dir, rel)
            if not os.path.isfile(p) or sha256(p) != meta["sha256"]:
                live_missing.append(rel)
        # 3. RESTORE
        tr = time.time()
        shutil.copytree(backup_dir, restored_dir, dirs_exist_ok=True)
        restore_seconds = round(time.time() - tr, 2)
        restored_files = manifest_tree(restored_dir)
        restored_db_info = db_summary(os.path.join(restored_dir, "phong.db"))
        # 4. VERIFY
        mismatch = [rel for rel, meta in backup_files.items()
                    if rel not in restored_files or restored_files[rel]["sha256"] != meta["sha256"]]
        ok = (corruption_detected_db and bool(live_missing) and not mismatch
              and restored_db_info["integrity_check"] == "ok"
              and restored_db_info["schema_version"] == backup_db_info["schema_version"]
              and restored_db_info["row_counts"] == backup_db_info["row_counts"]
              and backup_db_info["integrity_check"] == "ok")
        total_seconds = round(time.time() - t0, 2)
        result.update({
            "status": "PASS" if ok else "FAIL",
            "scope": "isolated staging copy (STAGING/P27_TEST_READY phong.db + world_hub + world)",
            "backup_seconds": backup_seconds,
            "restore_seconds": restore_seconds,
            "total_seconds": total_seconds,
            "under_30_minutes": total_seconds < 1800,
            "backup_file_count": len(backup_files),
            "backup_size_mb": round(sum(m["size"] for m in backup_files.values()) / (1024 * 1024), 2),
            "backup_db": backup_db_info,
            "restored_db": restored_db_info,
            "simulated_corruption_detected_in_live": len(live_missing),
            "simulated_removed_region": removed_region,
            "simulated_modified_files_sample": live_missing[:6],
            "restored_mismatch_count": len(mismatch),
            "db_sha256_match": restored_files.get("phong.db", {}).get("sha256") == backup_files["phong.db"]["sha256"],
            "world_hub_sha256_match": all(rel in restored_files and restored_files[rel]["sha256"] == meta["sha256"]
                                          for rel, meta in backup_files.items() if rel.startswith("world_hub/")),
            "world_sha256_match": all(rel in restored_files and restored_files[rel]["sha256"] == meta["sha256"]
                                      for rel, meta in backup_files.items() if rel.startswith("world/")),
        })
    except Exception as e:
        result["error"] = repr(e)
    finally:
        shutil.rmtree(work, ignore_errors=True)
    os.makedirs(os.path.dirname(OUT_JSON), exist_ok=True)
    with open(OUT_JSON, "w", encoding="utf-8") as f:
        json.dump(result, f, ensure_ascii=False, indent=2)
        f.write("\n")
    print(json.dumps(result, ensure_ascii=False, indent=2))
    sys.exit(0 if result["status"] == "PASS" else 1)


if __name__ == "__main__":
    main()
