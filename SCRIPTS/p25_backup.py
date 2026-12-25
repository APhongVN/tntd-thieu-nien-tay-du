import os, shutil, hashlib, datetime, json
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
stamp = datetime.datetime.now().strftime("%Y%m%d-%H%M%S")
backup = os.path.join(root, "BACKUPS", f"P25_PRE_MAIN_{stamp}")
os.makedirs(backup, exist_ok=True)
main = os.path.join(root, "SERVER_PAPER")
entries = []
for name in ["server.properties", "spigot.yml", "bukkit.yml", "config", "plugins"]:
    src = os.path.join(main, name)
    dst = os.path.join(backup, name)
    if os.path.isdir(src):
        shutil.copytree(src, dst, dirs_exist_ok=True)
    elif os.path.isfile(src):
        shutil.copy2(src, dst)
for base, dirs, files in os.walk(backup):
    for f in files:
        if f == "MANIFEST_PRE_SHA256.csv":
            continue
        p = os.path.join(base, f)
        h = hashlib.sha256()
        with open(p, "rb") as fh:
            for chunk in iter(lambda: fh.read(1 << 20), b""):
                h.update(chunk)
        entries.append((os.path.relpath(p, backup).replace("\\", "/"), h.hexdigest().upper(), os.path.getsize(p)))
with open(os.path.join(backup, "MANIFEST_PRE_SHA256.csv"), "w", encoding="utf-8") as f:
    f.write("path,sha256,size\n")
    for e in entries:
        f.write(f"{e[0]},{e[1]},{e[2]}\n")
print("backup", backup, "files", len(entries))
# also backup world separately with manifest (world_tar not necessary, direct copy)
wb = os.path.join(backup, "world")
if not os.path.exists(wb):
    shutil.copytree(os.path.join(main, "world"), wb)
    wentries = []
    for base, dirs, files in os.walk(wb):
        for f in files:
            p = os.path.join(base, f)
            h = hashlib.sha256()
            with open(p, "rb") as fh:
                for chunk in iter(lambda: fh.read(1 << 20), b""):
                    h.update(chunk)
            wentries.append((os.path.relpath(p, backup).replace("\\", "/"), h.hexdigest().upper(), os.path.getsize(p)))
    with open(os.path.join(backup, "MANIFEST_PRE_WORLD_SHA256.csv"), "w", encoding="utf-8") as f:
        f.write("path,sha256,size\n")
        for e in wentries:
            f.write(f"{e[0]},{e[1]},{e[2]}\n")
    print("world backup files", len(wentries))
