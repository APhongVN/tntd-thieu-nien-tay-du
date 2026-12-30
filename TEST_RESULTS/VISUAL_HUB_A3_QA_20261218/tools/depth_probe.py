#!/usr/bin/env python3
"""Full column dump outside the plaza to see how deep causeways must fill."""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from region_probe import RegionWorld

SKIP = ("minecraft:air", "minecraft:cave_air", "minecraft:void_air")


def s(n: str) -> str:
    return n.replace("minecraft:", "")


def runs(cols):
    out = []
    for y, name in cols:
        if out and out[-1][2] == name and out[-1][1] == y - 1:
            out[-1][1] = y
        else:
            out.append([y, y, name])
    return ", ".join(f"{a}-{b}:{n}" if a != b else f"{a}:{n}" for a, b, n in out)


def main() -> int:
    w = RegionWorld(Path(sys.argv[1]))
    pts = [(0, -20), (2, -19), (0, -17), (19, 0), (18, 0), (17, 0),
           (0, 19), (18, 19), (19, 18), (19, 19), (20, 19), (19, 20),
           (16, 16), (17, 17), (18, 18), (2, 18), (1, 19)]
    for (x, z) in pts:
        col = [(y, s(w.get_block(x, y, z)[0])) for y in range(40, 160)
               if w.get_block(x, y, z)[0] not in SKIP]
        print(f"({x:>3},{z:>3}) {runs(col)}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
