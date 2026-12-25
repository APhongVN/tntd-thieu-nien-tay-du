import os, zipfile, re
# find Quests config settings key for quest command by name vs id; decompile getQuest in BukkitQuestsPlugin quickly via strings
z = zipfile.ZipFile(r"STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST\plugins\Quests-5.3.2.jar")
b = z.read("me/pikamug/quests/BukkitQuestsPlugin.class")
for s in re.findall(rb"[A-Za-z0-9_./\-]{4,60}", b):
    t = s.decode("ascii","ignore")
    if "quests" in t or "quest" in t.lower() and ("/" in t or "." in t):
        pass
# look in config for any 'quest-id' or similar
t = open(r"STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST\plugins\Quests\config.yml", encoding="utf-8").read()
print(t[-1500:])
