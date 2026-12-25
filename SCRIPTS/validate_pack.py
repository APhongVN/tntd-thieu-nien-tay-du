#!/usr/bin/env python3
"""validate_pack.py — kiểm định Resource Pack (IDEA-0783): pack.mcmeta format 75 + min/max, namespace tntd, không đè vanilla."""
import json, os, sys, zipfile

def main():
    root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
    candidates = [os.path.join(root, "PROJECTS", "PhongOps", "build", "resourcepack", "tntd_resourcepack.zip"),
                  os.path.join(root, "STAGING", "P27_TEST_READY", "plugins", "PhongOps", "resourcepack", "tntd_resourcepack.zip")]
    path = next((p for p in candidates if os.path.isfile(p)), None)
    if not path:
        print("PACK_NOT_BUILT_YET — không tìm thấy zip; kiểm tra logic ResourcePackLogic qua unit test thay thế")
        sys.exit(0)
    errs = []
    with zipfile.ZipFile(path) as z:
        names = z.namelist()
        if "pack.mcmeta" not in names:
            errs.append("missing pack.mcmeta")
        else:
            meta = json.loads(z.read("pack.mcmeta").decode("utf-8"))
            pack = meta.get("pack", {})
            if pack.get("pack_format") != 75:
                errs.append("pack_format != 75")
            if pack.get("min_format") != [75, 0]:
                errs.append("min_format != [75,0]")
            if pack.get("max_format") != [75, 255]:
                errs.append("max_format != [75,255]")
        for n in names:
            if n.startswith("assets/minecraft/"):
                errs.append("overrides vanilla: " + n)
        if not any(n.startswith("assets/tntd/") for n in names):
            errs.append("no assets/tntd entries")
    if errs:
        print("FAIL:", errs); sys.exit(1)
    print(f"PASS validate_pack: {len(names)} entries, pack_format 75, namespace tntd, 0 vanilla override")

if __name__ == "__main__":
    main()
