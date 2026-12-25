import zipfile, re
z = zipfile.ZipFile(r"SERVER_PAPER\plugins\Quests-5.3.2.jar")
for n in z.namelist():
    if n.endswith(".class") and "storage" in n.lower() and "yaml" in n.lower():
        print(n)
