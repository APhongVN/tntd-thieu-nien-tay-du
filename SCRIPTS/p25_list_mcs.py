import zipfile
for zp in [r"STAGING\P23_4A_WORLD_SOURCES_20261224\mcs-v1.1.1.zip"]:
    z = zipfile.ZipFile(zp)
    for n in z.namelist():
        if "/structure/" in n and n.endswith(".nbt") and "__MACOSX" not in n:
            print(n.replace("data/mcs/structure/","").replace(".nbt",""))
