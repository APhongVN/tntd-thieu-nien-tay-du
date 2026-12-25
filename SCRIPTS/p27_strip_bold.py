import pathlib, re
root = pathlib.Path(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\PROJECTS")
changed = []
for p in root.rglob("*"):
    if not p.is_file(): continue
    s = str(p).replace("\\","/")
    if any(x in s for x in ["/build/", "ThieuNienTayDu", "TntdBackup", "checkpoint_"]): continue
    if "/src/main/" not in s: continue
    if p.suffix not in (".java", ".yml", ".yaml"): continue
    t = p.read_text(encoding="utf-8")
    nt = t.replace("§l","").replace("§L","").replace("&l","").replace("&L","")
    if nt != t:
        p.write_text(nt, encoding="utf-8", newline="")
        changed.append((str(p.relative_to(root)), len(t)-len(nt)))
for c in changed: print(c)
print("changed files:", len(changed))
