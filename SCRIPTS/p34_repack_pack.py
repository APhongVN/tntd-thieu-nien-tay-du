#!/usr/bin/env python3
"""p34_repack_pack.py — Gate C: dựng lại Resource Pack chính thức (giữ nguyên NegativeSpaceFont assets/space),
chép vào mọi vị trí (PACK_DIST, PhongOps resourcepack, RELEASES P28_STAGING_READY / P27_STAGING_READY,
PROJECTS/PhongOps/build/resourcepack), cập nhật PACK_SUMMARY.json + server.properties (resource-pack-sha1/id).
"""
import hashlib, json, os, shutil, uuid, zipfile

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
SRC = os.path.join(ROOT, "RESOURCEPACKS", "tntd_pack")
STAGING = os.path.join(ROOT, "STAGING", "P27_TEST_READY")
PACK_DIST = os.path.join(STAGING, "PACK_DIST")
REL28 = os.path.join(ROOT, "RELEASES", "P28_STAGING_READY")
REL27 = os.path.join(ROOT, "RELEASES", "P27_STAGING_READY")


def zip_pack(src_root, zip_path, include_textures=True):
    os.makedirs(os.path.dirname(zip_path), exist_ok=True)
    if os.path.exists(zip_path):
        os.remove(zip_path)
    n = 0
    with zipfile.ZipFile(zip_path, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        for base, _, files in os.walk(src_root):
            for fn in files:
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


def main():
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
        os.path.join(ROOT, "PROJECTS", "PhongOps", "build", "resourcepack", "tntd_resourcepack.zip"),
        os.path.join(REL28, "tntd_pack_full.zip"),
        os.path.join(REL28, "tntd_pack_lite.zip"),
        os.path.join(REL27, "tntd_pack_full.zip"),
        os.path.join(REL27, "tntd_pack_lite.zip"),
    ]
    for i, dst in enumerate(targets):
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        src = full[0] if dst.endswith("tntd_resourcepack.zip") or dst.endswith("tntd_pack_full.zip") else lite[0]
        shutil.copy2(src, dst)
    # server.properties
    sp = os.path.join(STAGING, "server.properties")
    lines = open(sp, encoding="utf-8").read().splitlines()
    out = []
    seen = set()
    for ln in lines:
        if ln.startswith("resource-pack="):
            out.append("resource-pack=http\\://127.0.0.1\\:8123/tntd_resourcepack.zip"); seen.add("rp")
        elif ln.startswith("resource-pack-sha1="):
            out.append("resource-pack-sha1=" + full[2]); seen.add("sha1")
        elif ln.startswith("resource-pack-id="):
            out.append("resource-pack-id=" + pack_uuid); seen.add("id")
        else:
            out.append(ln)
    if "rp" not in seen: out.append("resource-pack=http\\://127.0.0.1\\:8123/tntd_resourcepack.zip")
    if "sha1" not in seen: out.append("resource-pack-sha1=" + full[2])
    if "id" not in seen: out.append("resource-pack-id=" + pack_uuid)
    with open(sp, "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(out) + "\n")
    print("PASS repack:", summary)


if __name__ == "__main__":
    main()
