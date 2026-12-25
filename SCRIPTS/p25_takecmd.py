# Copy quests yaml content to file reading; also check quest ids in Quests loaded names via /quests list output already showed names; check if take uses page or id
import zipfile, re
z = zipfile.ZipFile(r"STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST\plugins\Quests-5.3.2.jar")
b = z.read("me/pikamug/quests/commands/quests/subcommands/BukkitQuestsTakeCommand.class")
print("\n".join(sorted(set(s.decode("ascii","ignore") for s in re.findall(rb"[A-Za-z][A-Za-z0-9_\- ]{4,50}", b)))))
