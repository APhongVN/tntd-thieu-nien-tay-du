import re, pathlib
p = pathlib.Path(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\STAGING\P27_TEST_READY\plugins\MythicMobs\skills\tntd_skills.yml")
lines = p.read_text(encoding="utf-8").splitlines()
neg = re.compile(r"(type=(SLOW|WEAKNESS|POISON|WITHER|HARM|BLINDNESS|CONFUSION|HUNGER|LEVITATION|UNLUCK|SLOW_DIGGING)|^-\s*ignite|^-\s*throw|^-\s*damage|^-\s*potion\{type=SLOW)", re.I)
changed = 0
out = []
for ln in lines:
    if "@PlayersInRadius" in ln and neg.search(ln.strip()):
        ln2 = ln.replace("@PlayersInRadius", "@EnemiesInRadius")
        if ln2 != ln: changed += 1
        out.append(ln2)
    else:
        out.append(ln)
text = "\n".join(out) + "\n"
text = text.replace("lvl=128", "lvl=2")
text = text.replace("amount=300", "amount=120")
p.write_text(text, encoding="utf-8", newline="\n")
print("changed lines:", changed)
print("EnemiesInRadius:", text.count("@EnemiesInRadius"), "PlayersInRadius:", text.count("@PlayersInRadius"))
