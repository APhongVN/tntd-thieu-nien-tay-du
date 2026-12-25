import zipfile
z = zipfile.ZipFile(r"STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST\plugins\Quests-5.3.2.jar")
print([n for n in z.namelist() if "vi-VN" in n or "vi_VN" in n][:10])
