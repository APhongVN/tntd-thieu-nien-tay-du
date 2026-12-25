import zipfile, re
z = zipfile.ZipFile(r"STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST\plugins\Quests-5.3.2.jar")
b = z.read("me/pikamug/quests/commands/quests/subcommands/BukkitQuestsTakeCommand.class")
# constant pool strings with slash or # or parse
for s in re.findall(rb"[\x20-\x7e]{4,80}", b):
    t = s.decode("ascii","ignore")
    if any(k in t.lower() for k in ["quest", "take", "name", "id", "list", "not", "error"]):
        print(t)
