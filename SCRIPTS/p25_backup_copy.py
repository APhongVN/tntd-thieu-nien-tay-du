import os, shutil, datetime
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
stamp = datetime.datetime.now().strftime("%Y%m%d-%H%M%S")
copy = os.path.join(root, "STAGING", "P23_3A_TESTCOPY_20261224", "SERVER_PAPER_TEST")
backup = os.path.join(root, "STAGING", "P23_3A_TESTCOPY_20261224", f"BACKUP_P25_PRE_{stamp}")
os.makedirs(backup, exist_ok=True)
for name in ["plugins", "server.properties", "spigot.yml", "bukkit.yml", "config"]:
    src = os.path.join(copy, name)
    dst = os.path.join(backup, name)
    if os.path.isdir(src):
        shutil.copytree(src, dst, dirs_exist_ok=True)
    elif os.path.isfile(src):
        shutil.copy2(src, dst)
print("copy backup", backup)
# copy world backup
wb = os.path.join(backup, "world")
if not os.path.exists(wb):
    shutil.copytree(os.path.join(copy, "world"), wb)
    print("copy world backed up")
