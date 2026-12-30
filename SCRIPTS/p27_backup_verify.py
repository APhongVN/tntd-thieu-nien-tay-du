#!/usr/bin/env python3
"""p27_backup_verify.py — kiểm tra bản sao lưu PhongOps: zip + manifest SHA-256 + giải nén thử vào thư mục tạm.
Chặng 7.5: dùng cho thử nghiệm backup/restore trên thư mục tạm (không đụng dữ liệu thật).

Cách dùng:
  python SCRIPTS\\p27_backup_verify.py --dir <PHONGOPS_BACKUPS> [--zip <file.zip>] [--temp]

Trả mã 0 nếu mọi kiểm tra đạt (zip hợp lệ, manifest khớp SHA-256 & size, giải nén được, có ít nhất 1 file).
"""
import argparse
import hashlib
import os
import shutil
import sys
import tempfile
import zipfile

def sha256_of(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()

def verify_pair(zip_path, manifest_path, temp_extract=True):
    errors = []
    if not os.path.isfile(zip_path):
        return [f"thiếu zip: {zip_path}"]
    if not os.path.isfile(manifest_path):
        return [f"thiếu manifest: {manifest_path}"]
    with open(manifest_path, "r", encoding="utf-8") as f:
        line = f.readline().strip()
    parts = line.split()
    if len(parts) < 2:
        return [f"manifest sai định dạng: {line!r}"]
    expect_sha, expect_name = parts[0].lower(), parts[1]
    if expect_name != os.path.basename(zip_path):
        errors.append(f"tên trong manifest {expect_name} != {os.path.basename(zip_path)}")
    actual = sha256_of(zip_path)
    if actual != expect_sha:
        errors.append(f"SHA-256 lệch: manifest={expect_sha} actual={actual}")
    if len(parts) >= 3:
        try:
            if int(parts[2]) != os.path.getsize(zip_path):
                errors.append(f"size lệch: manifest={parts[2]} actual={os.path.getsize(zip_path)}")
        except ValueError:
            errors.append(f"size manifest không phải số: {parts[2]}")
    try:
        with zipfile.ZipFile(zip_path) as z:
            bad = z.testzip()
            if bad is not None:
                errors.append(f"zip hỏng ở entry: {bad}")
            names = z.namelist()
            if not names:
                errors.append("zip rỗng")
            if temp_extract:
                tmp = tempfile.mkdtemp(prefix="tntd_bkverify_")
                try:
                    z.extractall(tmp)
                    extracted = sum(len(fs) for _, _, fs in os.walk(tmp))
                    if extracted != len([n for n in names if not n.endswith("/")]):
                        errors.append(f"số file giải nén ({extracted}) != số entry ({len(names)})")
                finally:
                    shutil.rmtree(tmp, ignore_errors=True)
    except zipfile.BadZipFile as e:
        errors.append(f"không mở được zip: {e}")
    return errors

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--dir", default="")
    ap.add_argument("--zip", default="")
    ap.add_argument("--temp", action="store_true", default=True)
    args = ap.parse_args()
    targets = []
    if args.zip:
        base = args.zip[:-4] if args.zip.endswith(".zip") else args.zip
        targets.append((args.zip, base + ".sha256.txt"))
    elif args.dir:
        for name in sorted(os.listdir(args.dir)):
            if name.startswith("backup-") and name.endswith(".zip"):
                targets.append((os.path.join(args.dir, name), os.path.join(args.dir, name[:-4] + ".sha256.txt")))
    else:
        print("Dùng: --dir <thư mục backup> hoặc --zip <file.zip>")
        return 2
    if not targets:
        print("FAIL: không tìm thấy backup-*.zip nào")
        return 1
    ok = 0
    fail = 0
    for z, m in targets:
        errs = verify_pair(z, m, args.temp)
        if errs:
            fail += 1
            print(f"FAIL {os.path.basename(z)}: " + "; ".join(errs))
        else:
            ok += 1
            print(f"OK   {os.path.basename(z)} ({os.path.getsize(z)} B) SHA-256 khớp, giải nén tạm thành công")
    print(f"KẾT QUẢ: PASS {ok} / FAIL {fail}")
    return 0 if fail == 0 else 1

if __name__ == "__main__":
    sys.exit(main())
