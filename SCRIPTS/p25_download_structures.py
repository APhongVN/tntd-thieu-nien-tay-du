import os, urllib.request, zipfile, json
dst = r"STAGING\P25_WORLD_STRUCTURES"
os.makedirs(dst, exist_ok=True)
files = {
  "panda-temple.zip": "https://cdn.modrinth.com/data/z0qJSbtP/versions/iH5FicSI/Panda%20Temple.zip",
  "aios-extra-structures.zip": "https://cdn.modrinth.com/data/fhlJH7f6/versions/liFcfaH9/AioStructures-4.9.5.1.zip",
}
for name, url in files.items():
    p = os.path.join(dst, name)
    if not os.path.exists(p):
        req = urllib.request.Request(url, headers={"User-Agent":"TNTD-local/1.0"})
        open(p, "wb").write(urllib.request.urlopen(req, timeout=60).read())
    print("DOWNLOADED", name, os.path.getsize(p))
    z = zipfile.ZipFile(p)
    names = [n for n in z.namelist() if n.endswith(".nbt") or n.endswith("pack.mcmeta") or n.endswith(".json")]
    print(" entries", len(z.namelist()), "nbt/json", len(names))
    for n in names[:40]:
        print("  ", n)
    if "pack.mcmeta" in z.namelist():
        print(" meta:", z.read("pack.mcmeta").decode("utf-8", "replace")[:300])
    print(" top:", [n for n in z.namelist() if n.count("/") <= 1][:25])
