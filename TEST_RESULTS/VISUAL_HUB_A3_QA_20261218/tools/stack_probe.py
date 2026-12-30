#!/usr/bin/env python3
"""Dump full non-air columns along several axes to map stacked bake layers."""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from region_probe import RegionWorld

SKIP = ("minecraft:air", "minecraft:cave_air", "minecraft:void_air")


def short(name: str) -> str:
    return name.replace("minecraft:", "")


def main() -> int:
    world = RegionWorld(Path(sys.argv[1]))
    pts = [(16, 0), (20, 0), (14, 0), (12, 0), (8, 0), (0, 16), (0, 18), (0, 20),
           (2, 2), (10, 10), (16, 16), (0, -16), (0, -18), (-16, 0), (4, 8), (12, 13)]
    for (x, z) in pts:
        col = [(y, short(world.get_block(x, y, z)[0]))
               for y in range(55, 160)
               if world.get_block(x, y, z)[0] not in SKIP]
        # compress into (start,end,name) runs
        runs = []
        for y, name in col:
            if runs and runs[-1][2] == name and runs[-1][1] == y - 1:
                runs[-1][1] = y
            else:
                runs.append([y, y, name])
        text = ", ".join(f"{a}-{b}:{n}" if a != b else f"{a}:{n}" for a, b, n in runs)
        print(f"({x:>3},{z:>3}) {text}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
