import re, pathlib
p = pathlib.Path(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\STAGING\P27_TEST_READY\plugins\MythicMobs\skills\tntd_skills.yml")
lines = p.read_text(encoding="utf-8").splitlines()
neg = re.compile(r"(type=(SLOW|WEAKNESS|POISON|WITHER|HARM|BLINDNESS|CONFUSION|HUNGER|LEVITATION|UNLUCK|SLOW_DIGGING)|^-\s*ignite|^-\s*throw|^-\s*damage)", re.I)
out=[]; changed=0
for ln in lines:
    m = re.search(r"@PlayersInRadius\{r=(\d+)\}", ln)
    if m and neg.search(ln.strip()):
        ln2 = ln.replace(m.group(0), "@EntitiesNearby{r=" + m.group(1) + ";target=monsters}")
        changed += 1
        out.append(ln2)
    else:
        out.append(ln)
p.write_text("\n".join(out)+"\n", encoding="utf-8", newline="\n")
print("changed:", changed)
