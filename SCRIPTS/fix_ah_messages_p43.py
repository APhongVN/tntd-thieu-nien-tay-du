# -*- coding: utf-8 -*-
"""fix_ah_messages_p43.py — chuyển lore list YAML sang chuỗi &n chuẩn AuctionHouse 1.5.9
và đổi mã & màu sang § (tránh in thô &a/&7/&b và dấu ngoặc list [...])."""
import re

TARGETS = [
    r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\STAGING\P38_SMOKE_TEST\plugins\AuctionHouse\messages.yml",
    r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\STAGING\P27_TEST_READY\plugins\AuctionHouse\messages.yml",
]

# Also fix any `&l` / `&o` bold/italic just in case
LEGACY_MAP = re.compile(r"&([0-9a-fA-FkKmMoOrR])")


def clean_val(val):
    val = re.sub(r"&[lL]", "", val)
    val = LEGACY_MAP.sub(r"§\1", val)
    return val


for path in TARGETS:
    lines = open(path, "r", encoding="utf-8").read().splitlines()
    out = []
    i = 0
    converted = 0
    while i < len(lines):
        m = re.match(r"^(\s*)lore:\s*$", lines[i])
        if m:
            ind = m.group(1)
            j = i + 1
            items = []
            while j < len(lines):
                lm = re.match(r"^" + re.escape(ind) + r"\s*-\s*(.*)$", lines[j])
                if lm:
                    val = lm.group(1).strip()
                    if (val.startswith("'") and val.endswith("'")) or (val.startswith('"') and val.endswith('"')):
                        val = val[1:-1].replace("''", "'")
                    items.append(clean_val(val))
                    j += 1
                else:
                    break
            if items:
                joined = "&n".join(items).replace('"', "'")
                out.append(f'{ind}lore: "{joined}"')
                converted += 1
                i = j
                continue
        line = lines[i]
        if not line.lstrip().startswith("#"):
            line = clean_val(line)
        out.append(line)
        i += 1
    open(path, "w", encoding="utf-8").write("\n".join(out) + "\n")
    print(path, "converted_lists=", converted)
