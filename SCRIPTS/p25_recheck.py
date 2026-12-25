# check remaining ASCII Vietnamese in Phong plugin configs and Java sources quickly
import os, re
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
bad = []
for proj in ["PhongCore","PhongRpg","PhongSkills","PhongEconomy","PhongCraft","PhongBoss","PhongWorld","PhongBot","PhongOps","PhongNpc"]:
    for base, dirs, files in os.walk(os.path.join(root, "PROJECTS", proj, "src", "main")):
        for f in files:
            if not f.endswith((".java", ".yml")): continue
            p = os.path.join(base, f)
            for i, line in enumerate(open(p, encoding="utf-8", errors="ignore"), 1):
                if line.strip().startswith("//") or line.strip().startswith("#"): continue
                # find quoted strings with suspicious ascii-only vietnamese-ish words
                for m in re.finditer(r'"([^"]{6,})"', line):
                    s = m.group(1)
                    if re.search(r'\b(khong|nguoi|duoc|lenh|nhiem|vuong|chuyen|thanh|cong|hoat|dong|tren|duoi|khi|trong|ngoai|cua|va|cho)\b', s, re.I) and '§' not in s and not any(ord(c) > 127 for c in s):
                        bad.append((proj, f, i, s))
print(len(bad))
for b in bad[:80]:
    print(b)
