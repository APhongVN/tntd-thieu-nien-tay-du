#!/usr/bin/env python3
"""Reachability probe: is there walkable ground between the plaza and each portal?"""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from region_probe import RegionWorld

AIR = ("minecraft:air", "minecraft:cave_air", "minecraft:void_air")


def s(name: str) -> str:
    return name.replace("minecraft:", "")[:11]


def main() -> int:
    world = RegionWorld(Path(sys.argv[1]))
    cy = int(sys.argv[2])

    print("=== Walk east from plaza corner toward LinhSon portal (z=-2..2) ===")
    for x in range(15, 24):
        row = []
        for z in (-2, -1, 0, 1, 2):
            name, _ = world.get_block(x, cy, z)
            above, _ = world.get_block(x, cy + 1, z)
            row.append(f"z{z}:{s(name)}/{s(above)}")
        print(f"  x={x:>2}: " + " ".join(row))

    print()
    print("=== Walk south toward LongCung portal (x=-2..2) ===")
    for z in range(15, 24):
        row = []
        for x in (-2, -1, 0, 1, 2):
            name, _ = world.get_block(x, cy, z)
            above, _ = world.get_block(x, cy + 1, z)
            row.append(f"x{x}:{s(name)}/{s(above)}")
        print(f"  z={z:>3}: " + " ".join(row))

    print()
    print("=== Walk diagonally toward YeuVuc portal (19,19) ===")
    for t in range(14, 23):
        cells = []
        for (x, z) in ((t, t), (t, t - 1), (t - 1, t)):
            name, _ = world.get_block(x, cy, z)
            above, _ = world.get_block(x, cy + 1, z)
            cells.append(f"({x},{z}):{s(name)}/{s(above)}")
        print(f"  t={t:>2}: " + "  ".join(cells))

    print()
    print("=== YeuVuc portal frame base + neighbourhood (19,19) ===")
    for (x, z) in [(19, 19), (18, 19), (20, 19), (19, 18), (19, 20), (18, 18), (20, 20),
                   (17, 17), (18, 17), (17, 18)]:
        col = [(y - cy, s(world.get_block(x, y, z)[0])) for y in range(cy - 1, cy + 7)
               if world.get_block(x, y, z)[0] not in AIR]
        print(f"  ({x},{z}): {col}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
