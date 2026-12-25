import zipfile, re
z = zipfile.ZipFile(r"SERVER_PAPER\plugins\Quests-5.3.2.jar")
for cls in ["me/pikamug/quests/quests/components/BukkitStage.class", "me/pikamug/quests/quests/components/BukkitRequirements.class", "me/pikamug/quests/quests/components/BukkitRewards.class", "me/pikamug/quests/quests/BukkitQuest.class"]:
    try:
        b = z.read(cls)
        strs = re.findall(rb"[A-Za-z0-9_\-\. ]{4,60}", b)
        keep = set()
        for s in strs:
            t = s.decode("ascii", "ignore").strip()
            if any(k in t for k in ["mob", "location", "reach", "kill", "quest", "break-block", "fish", "deliver", "redo", "ask-message", "finish-message", "requirements", "stages", "ordered", "unordered", "rewards", "commands", "money", "perms", "fail", "amount", "radius", "radii", "name", "allow-", "ignore-"]):
                keep.add(t)
        print("==", cls)
        for t in sorted(keep):
            print("  ", t)
    except Exception as e:
        print("ERR", cls, e)
