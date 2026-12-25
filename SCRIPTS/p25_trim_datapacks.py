import os, zipfile, shutil, json
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
outbase = os.path.join(root, "STAGING", "P25_WORLD_STRUCTURES")
copy_dp = os.path.join(root, "STAGING", "P23_3A_TESTCOPY_20261224", "SERVER_PAPER_TEST", "world", "datapacks")
def build_static(zip_path, out_dir, ns_filter=None, desc="", allowed_prefixes=None):
    if os.path.exists(out_dir): shutil.rmtree(out_dir)
    os.makedirs(out_dir, exist_ok=True)
    z = zipfile.ZipFile(zip_path)
    mcmeta = json.loads(z.read("pack.mcmeta").decode("utf-8"))
    mcmeta["pack"]["description"] = desc
    open(os.path.join(out_dir, "pack.mcmeta"), "w", encoding="utf-8").write(json.dumps(mcmeta, ensure_ascii=False, indent=2))
    count = 0
    for n in z.namelist():
        if not n.endswith(".nbt"): continue
        if "/structure/" not in n: continue
        if allowed_prefixes and not any(n.startswith(p) for p in allowed_prefixes): continue
        # skip tiny entity templates for panda (entities/...)
        parts = n.split("/")
        if len(parts) >= 2 and parts[1] == "entities": continue
        dst = os.path.join(out_dir, n.replace("/", os.sep))
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        open(dst, "wb").write(z.read(n))
        count += 1
    print("static", out_dir, "nbt", count)
build_static(os.path.join(outbase, "panda-temple.zip"), os.path.join(outbase, "panda_temple_static"),
             desc="Panda Temple (tĩnh, chỉ structure template; không tự sinh worldgen) — Dark_Phoenix_, MIT")
build_static(os.path.join(outbase, "aios-extra-structures.zip"), os.path.join(outbase, "aios_static"),
             desc="Aio's Extra Structures (tĩnh, chỉ structure template) — CC-BY-4.0")
# install to copy
for d in ["panda_temple", "aios_extra_structures"]:
    p = os.path.join(copy_dp, d)
    if os.path.exists(p): shutil.rmtree(p)
for src, dst in [("panda_temple_static", "panda_temple"), ("aios_static", "aios_extra_structures")]:
    shutil.copytree(os.path.join(outbase, src), os.path.join(copy_dp, dst))
# also sync to main world datapacks (templates only, no worldgen auto-spawn)
main_dp = os.path.join(root, "SERVER_PAPER", "world", "datapacks")
for src, dst in [("panda_temple_static", "panda_temple"), ("aios_static", "aios_extra_structures")]:
    dd = os.path.join(main_dp, dst)
    if os.path.exists(dd): shutil.rmtree(dd)
    shutil.copytree(os.path.join(outbase, src), dd)
print("copy+main datapacks installed (static)")
