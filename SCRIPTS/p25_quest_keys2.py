import zipfile, re
z = zipfile.ZipFile(r"SERVER_PAPER\plugins\Quests-5.3.2.jar")
for cls in ["me/pikamug/quests/quests/components/BukkitStage.class", "me/pikamug/quests/quests/components/BukkitRequirements.class", "me/pikamug/quests/quests/components/BukkitRewards.class"]:
    b = z.read(cls)
    strs = sorted(set(s.decode("ascii","ignore") for s in re.findall(rb"[a-z][a-z0-9\-]{3,40}", b) if b"-" in s or b"amount" in s or b"reach" in s or b"kill" in s or b"redo" in s or b"delay" in s))
    print("==", cls)
    for s in strs: print("  ", s)
