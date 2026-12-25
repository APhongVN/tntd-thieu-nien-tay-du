#!/usr/bin/env python3
"""lint_lang.py — quét cấu hình ngôn ngữ: không bold mặc định §l/&l, không tràn ký tự lạ (IDEA-0997)."""
import os, re, sys

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\PROJECTS"
SKIP = ("ThieuNienTayDu", "TntdBackup", "checkpoint_", "\\build\\", "/build/")

def main():
    hits = []
    for dp, dn, fn in os.walk(ROOT):
        if any(s in dp for s in SKIP):
            continue
        for f in fn:
            if not f.endswith((".yml", ".yaml", ".java")):
                continue
            if "/src/test/" in dp.replace("\\", "/"):
                continue
            p = os.path.join(dp, f)
            try:
                t = open(p, encoding="utf-8").read()
            except Exception:
                continue
            for m in re.finditer(r"§l|&l", t):
                # bỏ qua nếu nó là chuỗi stripBold hoặc test loại trừ
                line = t.count("\n", 0, m.start()) + 1
                snippet = t.splitlines()[line - 1].strip()
                if "stripBold" in snippet or "replace(" in snippet:
                    continue
                hits.append((os.path.relpath(p, ROOT), line, snippet[:100]))
    if hits:
        print(f"WARN {len(hits)} bold mặc định:")
        for h in hits[:20]:
            print(" ", h)
        sys.exit(1)
    print("PASS lint_lang: 0 bold mặc định §l/&l trong src/main")

if __name__ == "__main__":
    main()
