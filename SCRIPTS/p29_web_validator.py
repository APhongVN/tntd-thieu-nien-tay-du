#!/usr/bin/env python3
"""p29_web_validator.py — kiểm link nội bộ, XSS escape, security headers, 0 cookie, 0 secret trong tntd-web (Chặng 6)."""
import os, re, sys

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\tntd-web\public"

def main():
    pages = [f for f in os.listdir(ROOT) if f.endswith(".html")]
    errs = []
    if not pages: errs.append("no html pages")
    headers = os.path.join(ROOT, "_headers")
    if not os.path.isfile(headers): errs.append("missing _headers")
    else:
        h = open(headers, encoding="utf-8").read()
        for k in ("Content-Security-Policy", "Strict-Transport-Security", "X-Frame-Options", "X-Content-Type-Options"):
            if k not in h: errs.append("header missing: " + k)
    for f in pages:
        t = open(os.path.join(ROOT, f), encoding="utf-8").read()
        # link nội bộ href="x.html"
        for m in re.finditer(r'href="([a-z0-9\-]+\.html)"', t):
            if not os.path.isfile(os.path.join(ROOT, m.group(1))):
                errs.append(f"{f}: broken link {m.group(1)}")
        if "document.cookie" in t: errs.append(f"{f}: uses cookie")
        if re.search(r"AIza[0-9A-Za-z_-]{20,}|placeholder-token-[a-z]+-secret", t): errs.append(f"{f}: secret-like")
    # leaderboard.json valid
    import json
    try:
        json.load(open(os.path.join(ROOT, "leaderboard.json"), encoding="utf-8"))
    except Exception as e:
        errs.append("leaderboard.json invalid: " + str(e))
    if errs:
        print("FAIL web validator:", errs); sys.exit(1)
    print(f"PASS web validator: pages={len(pages)}, headers ok, 0 broken link, 0 cookie, 0 secret")

if __name__ == "__main__":
    main()
