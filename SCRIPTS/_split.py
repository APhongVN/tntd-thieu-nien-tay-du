import io
p = r"SCRIPTS\p23_3a_inventory.py"
lines = io.open(p, encoding="utf-8").read().split("\n")
part_a = lines[0:226]
part_main = lines[229:307]
print(repr(part_a[-1]))
print(repr(part_main[0]))
print(repr(part_main[-1]))
io.open(r"SCRIPTS\_p23_3a_a.txt","w",encoding="utf-8").write("\n".join(part_a))
io.open(r"SCRIPTS\_p23_3a_main.txt","w",encoding="utf-8").write("\n".join(part_main))
