import os, shutil, zipfile, re
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
copy = os.path.join(root, "STAGING", "P23_3A_TESTCOPY_20261224", "SERVER_PAPER_TEST")
bk = os.path.join(root, "STAGING", "P23_3A_TESTCOPY_20261224", "BACKUP_P25_PRE_20261225-090802")
# restore copy world from pre-placement backup
wd = os.path.join(copy, "world")
if os.path.exists(wd): shutil.rmtree(wd)
shutil.copytree(os.path.join(bk, "world"), wd)
# reinstall static datapacks
dp = os.path.join(wd, "datapacks")
for src, dst in [("panda_temple_static", "panda_temple"), ("aios_static", "aios_extra_structures")]:
    s = os.path.join(root, "STAGING", "P25_WORLD_STRUCTURES", src)
    d = os.path.join(dp, dst)
    if os.path.exists(d): shutil.rmtree(d)
    shutil.copytree(s, d)
print("copy world restored + static datapacks")
# Quests config confirm-accept false, confirm-abandon false
for b in [copy, os.path.join(root, "SERVER_PAPER")]:
    p = os.path.join(b, "plugins", "Quests", "config.yml")
    t = open(p, encoding="utf-8").read()
    t = re.sub(r"(?m)^confirm-abandon:.*$", "confirm-abandon: false", t)
    t = re.sub(r"(?m)^confirm-accept:.*$", "confirm-accept: false", t)
    open(p, "w", encoding="utf-8").write(t)
    print("quests confirm off", b)
# quests locations y = 142
p = os.path.join(root, "SCRIPTS", "p25_write_quests.py")
t = open(p, encoding="utf-8").read()
t = re.sub(r"y = 43 if rid == 'HoaQuaSon'.*", "y = 142", t)
t = t.replace("'world 0 143 0'", "'world 0 142 0'").replace("'world -600 44 -600'", "'world -600 142 -600'").replace("'world 600 66 -600'", "'world 600 142 -600'")
open(p, "w", encoding="utf-8").write(t)
print("quests y updated to 142")
