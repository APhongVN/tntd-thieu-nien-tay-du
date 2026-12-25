import zipfile, re
z = zipfile.ZipFile(r"SERVER_PAPER\plugins\Quests-5.3.2.jar")
b = z.read("me/pikamug/quests/storage/implementation/file/BukkitQuestYamlStorage.class")
strs = re.findall(rb"[A-Za-z][A-Za-z0-9_\-\.]{2,50}", b)
seen = []
for s in strs:
    t = s.decode("ascii","ignore")
    if any(k in t for k in ["location", "reach", "mob", "amount", "redo", "delay", "block", "fish", "deliver", "requirement", "stage", "reward", "command", "money", "quest", "items", "permission", "event", "name", "message", "options", "password", "radius"]):
        if t not in seen: seen.append(t)
print("\n".join(seen))
