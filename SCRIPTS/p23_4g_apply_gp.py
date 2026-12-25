# -*- coding: utf-8 -*-
"""
p23_4g_apply_gp.py — P23.4-G: ap dung ban dich GriefPrevention messages.yml.

Doc cac tep STAGING\gp_vi_*.tsv (key<TAB>ban dich), thay gia tri Text tuong ung.
Giu nguyen key / thu tu / thut le. Text nhieu dong duoc gop thanh 1 dong trong ''.
In bao cao: so block thay, key khong tim thay trong file, key trong file chua dich.
"""
import io
import os
import re
import sys

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
SRC = os.path.join(ROOT, r"SERVER_PAPER\plugins\GriefPreventionData\messages.yml")
STAGING = os.path.join(ROOT, "STAGING")
SKIP = {"HowToClaimRegex", "TrappedChatKeyword", "BookAuthor"}


def load_dict():
    d = {}
    dups = []
    for fn in sorted(os.listdir(STAGING)):
        if fn.startswith("gp_vi_") and fn.endswith(".tsv"):
            for line in io.open(os.path.join(STAGING, fn), encoding="utf-8"):
                line = line.rstrip("\n").rstrip("\r")
                if not line.strip() or "\t" not in line:
                    continue
                k, v = line.split("\t", 1)
                k = k.strip()
                if k in d:
                    dups.append(k)
                d[k] = v.strip()
    return d, dups


def main():
    d, dups = load_dict()
    print("dict size =", len(d), "| duplicates =", dups)

    raw = io.open(SRC, encoding="utf-8").read().split("\n")
    out = []
    i = 0
    key = None
    changed = 0
    found = set()
    untouched = []

    while i < len(raw):
        line = raw[i]
        m = re.match(r"^  ([A-Za-z0-9_]+):\s*$", line)
        if m:
            key = m.group(1)
            out.append(line)
            i += 1
            continue
        if line.strip().startswith("Text:") and key:
            # gom tat ca dong Text (ke ca nhieu dong thut 6)
            j = i + 1
            while j < len(raw) and raw[j].startswith("      "):
                j += 1
            if key in SKIP:
                out.extend(raw[i:j])
            elif key in d:
                out.append("    Text: '" + d[key].replace("'", "''") + "'")
                changed += 1
                found.add(key)
            else:
                out.extend(raw[i:j])
                untouched.append(key)
            i = j
            continue
        out.append(line)
        i += 1

    io.open(SRC, "w", encoding="utf-8", newline="\n").write("\n".join(out))
    print("Text blocks replaced =", changed)
    print("keys in dict but NOT found in file =", sorted(set(d) - found))
    print("Text keys still untouched (not in dict, not in SKIP) =", len(untouched))
    print("  ", untouched)
    return 0


if __name__ == "__main__":
    sys.exit(main())
