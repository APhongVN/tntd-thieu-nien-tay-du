#!/usr/bin/env python3
"""A4 read-only classifier for a world_diff.py output file.

Groups the difference lines by (from_block -> to_block) so a report can say what the
differences actually are instead of quoting a raw count.
"""
from __future__ import annotations

import sys
from collections import Counter
from pathlib import Path


def parse_line(line: str):
    """world_diff.py prints: (x, y, z, 'block_a', {props}, 'block_b', {props})."""
    s = line.strip()
    if not s.startswith("("):
        return None
    parts = s.lstrip("(").split(",")
    if len(parts) < 7:
        return None
    try:
        x, y, z = int(parts[0]), int(parts[1]), int(parts[2])
    except ValueError:
        return None
    from_block = parts[3].strip().strip("'")
    # block_b is after the first '{...}' props group
    rest = s.split("}", 1)[1] if "}" in s else ""
    to_block = rest.split("'")[1] if "'" in rest else "?"
    return x, y, z, from_block, to_block


def main() -> int:
    lines = Path(sys.argv[1]).read_text(encoding="utf-8", errors="replace").splitlines()
    pairs = Counter()
    xs, ys = [], []
    for line in lines:
        parsed = parse_line(line)
        if parsed is None:
            continue
        x, y, z, a, b = parsed
        xs.append(x)
        ys.append(y)
        pairs[f"{a.replace('minecraft:', '')} -> {b.replace('minecraft:', '')}"] += 1
    print(f"file={sys.argv[1]}")
    print(f"classified lines={sum(pairs.values())}")
    for k, v in pairs.most_common():
        print(f"  {v:5d}  {k}")
    if xs:
        print(f"x range={min(xs)}..{max(xs)}  y range={min(ys)}..{max(ys)}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
