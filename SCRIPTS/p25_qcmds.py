# Test using Quests admin: inspect command usage / list quest ids via /quests list pages or /questadmin
# Check plugin class for subcommand names
import zipfile, re
z = zipfile.ZipFile(r"STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST\plugins\Quests-5.3.2.jar")
for n in z.namelist():
    if "Command" in n and n.endswith(".class") and ("Quest" in n or "Admin" in n):
        print(n)
