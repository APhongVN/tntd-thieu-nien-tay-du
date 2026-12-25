import os, re, io

roots = [
    r'PROJECTS\PhongCore', r'PROJECTS\PhongRpg', r'PROJECTS\PhongSkills',
    r'PROJECTS\PhongEconomy', r'PROJECTS\PhongCraft', r'PROJECTS\PhongBoss',
    r'PROJECTS\PhongWorld', r'PROJECTS\PhongBot', r'PROJECTS\PhongOps',
    r'SERVER_PAPER\src\main\java\vn\tntd\guard',
]
ascii_words = ['Khong', 'khong', 'Duoc', 'duoc', 'Nguoi', 'nguoi', 'choi', 'Lenh', 'lenh', 'thuong', 'Thuong',
               'thanh', 'Thanh', 'cong', 'Cong', 'chi', 'Chi', 'dung', 'Dung', 'ban', 'Ban', 'va', 'Va']
pat = re.compile(r'"([^"\n]{4,160})"')
for root in roots:
    for dp, dn, fn in os.walk(root):
        if 'build' in dp.split(os.sep) or 'test' in dp.split(os.sep):
            continue
        for f in fn:
            if not f.endswith(('.java', '.yml')):
                continue
            p = os.path.join(dp, f)
            try:
                t = io.open(p, encoding='utf-8').read()
            except Exception:
                continue
            for i, line in enumerate(t.splitlines(), 1):
                for m in pat.finditer(line):
                    s = m.group(1)
                    # only Vietnamese-ish ascii strings: contains ascii-only words and no accented chars
                    if all(ord(c) < 128 for c in s) and any(w in s for w in ['nguoi', 'Khong', 'khong', 'duoc', 'Duoc', 'lenh', 'Lenh', 'thanh', 'cong', 'thuong', 'cho ', ' ban', 'Ban ', 'dung ', 'Dung ']):
                        print(f'{p}:{i}: {s}')
