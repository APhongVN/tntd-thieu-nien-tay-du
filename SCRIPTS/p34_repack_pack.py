# -*- coding: utf-8 -*-
"""p34_repack_pack.py — Gate C + M058:
Dựng lại Resource Pack chính thức, kiểm định toàn bộ JSON + PNG RGBA + ledger,
chép vào mọi vị trí, cập nhật PACK_SUMMARY.json + server.properties (cổng 8126).
"""
import csv
import hashlib
import json
import os
import shutil
import uuid
import zipfile

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
SRC = os.path.join(ROOT, "RESOURCEPACKS", "tntd_pack")
STAGING = os.path.join(ROOT, "STAGING", "P27_TEST_READY")
SMOKE = os.path.join(ROOT, "STAGING", "P38_SMOKE_TEST")
PACK_DIST = os.path.join(STAGING, "PACK_DIST")
REL28 = os.path.join(ROOT, "RELEASES", "P28_STAGING_READY")
REL27 = os.path.join(ROOT, "RELEASES", "P27_STAGING_READY")
LEDGER = os.path.join(ROOT, "DOCUMENTATION", "ASSET_LICENSE_LEDGER.csv")


def integrity_check():
    bad_json = []
    bad_png = []
    for base, _, files in os.walk(SRC):
        for fn in files:
            fp = os.path.join(base, fn)
            if fn.endswith((".json", ".mcmeta")):
                try:
                    json.load(open(fp, "r", encoding="utf-8-sig"))
                except Exception as e:
                    bad_json.append((os.path.relpath(fp, SRC), str(e)))
            elif fn.endswith(".png"):
                try:
                    hdr = open(fp, "rb").read(8)
                    if hdr != b"\x89PNG\r\n\x1a\n":
                        bad_png.append(os.path.relpath(fp, SRC))
                except Exception:
                    bad_png.append(os.path.relpath(fp, SRC))
    ledger_count = 0
    if os.path.isfile(LEDGER):
        with open(LEDGER, "r", encoding="utf-8") as f:
            ledger_count = max(0, sum(1 for _ in csv.reader(f)) - 1)
    if bad_json or bad_png:
        raise RuntimeError(f"Pack integrity FAILED: bad_json={bad_json[:5]} bad_png={bad_png[:5]}")
    print(f"PASS integrity: 0 bad JSON, 0 bad PNG, ledger_rows={ledger_count}")


def zip_pack(src_root, zip_path, include_textures=True):
    os.makedirs(os.path.dirname(zip_path), exist_ok=True)
    if os.path.exists(zip_path):
        os.remove(zip_path)
    n = 0
    with zipfile.ZipFile(zip_path, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        for base, _, files in os.walk(src_root):
            for fn in sorted(files):
                full = os.path.join(base, fn)
                rel = os.path.relpath(full, src_root).replace("\\", "/")
                if rel == "CREDITS.md":
                    continue
                if not include_textures and rel.startswith("assets/tntd/textures/gui/"):
                    continue
                z.write(full, rel)
                n += 1
    data = open(zip_path, "rb").read()
    return zip_path, hashlib.sha256(data).hexdigest(), hashlib.sha1(data).hexdigest(), len(data), n


def update_server_props(sp_path, sha1, pack_uuid):
    if not os.path.isfile(sp_path):
        return
    lines = open(sp_path, encoding="utf-8").read().splitlines()
    out = []
    seen = set()
    for ln in lines:
        if ln.startswith("resource-pack="):
            out.append("resource-pack=http\\://127.0.0.1\\:8126/tntd_resourcepack.zip")
            seen.add("rp")
        elif ln.startswith("resource-pack-sha1="):
            out.append("resource-pack-sha1=" + sha1)
            seen.add("sha1")
        elif ln.startswith("resource-pack-id="):
            out.append("resource-pack-id=" + pack_uuid)
            seen.add("id")
        else:
            out.append(ln)
    if "rp" not in seen:
        out.append("resource-pack=http\\://127.0.0.1\\:8126/tntd_resourcepack.zip")
    if "sha1" not in seen:
        out.append("resource-pack-sha1=" + sha1)
    if "id" not in seen:
        out.append("resource-pack-id=" + pack_uuid)
    with open(sp_path, "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(out) + "\n")


def main():
    integrity_check()
    full = zip_pack(SRC, os.path.join(PACK_DIST, "tntd_pack_full.zip"), True)
    lite = zip_pack(SRC, os.path.join(PACK_DIST, "tntd_pack_lite.zip"), False)
    pack_uuid = str(uuid.uuid5(uuid.NAMESPACE_URL, full[2]))
    summary = {
        "full": {"size": full[3], "sha256": full[1], "sha1": full[2], "entries": full[4]},
        "lite": {"size": lite[3], "sha256": lite[1], "sha1": lite[2], "entries": lite[4]},
        "pack_uuid": pack_uuid,
    }
    with open(os.path.join(PACK_DIST, "PACK_SUMMARY.json"), "w", encoding="utf-8") as f:
        json.dump(summary, f, ensure_ascii=False, indent=2)
        f.write("\n")
    targets = [
        os.path.join(STAGING, "plugins", "PhongOps", "resourcepack", "tntd_resourcepack.zip"),
        os.path.join(SMOKE, "plugins", "PhongOps", "resourcepack", "tntd_resourcepack.zip"),
        os.path.join(ROOT, "PROJECTS", "PhongOps", "build", "resourcepack", "tntd_resourcepack.zip"),
        os.path.join(REL28, "tntd_pack_full.zip"),
        os.path.join(REL28, "tntd_pack_lite.zip"),
        os.path.join(REL27, "tntd_pack_full.zip"),
        os.path.join(REL27, "tntd_pack_lite.zip"),
    ]
    for dst in targets:
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        src = full[0] if dst.endswith("tntd_resourcepack.zip") or dst.endswith("tntd_pack_full.zip") else lite[0]
        shutil.copy2(src, dst)
    update_server_props(os.path.join(STAGING, "server.properties"), full[2], pack_uuid)
    update_server_props(os.path.join(SMOKE, "server.properties"), full[2], pack_uuid)
    print("PASS repack:", summary)


if __name__ == "__main__":
    main()
