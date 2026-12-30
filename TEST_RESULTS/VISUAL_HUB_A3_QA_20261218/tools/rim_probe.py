#!/usr/bin/env python3
"""Read-only survey of the hub surroundings: plaza rim, portal frames, terrain
drop-off. Answers: are the 5 realm portals reachable from the plaza?"""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from region_probe import RegionWorld

AIR = ("minecraft:air", "minecraft:cave_air")


def short(name: str) -> str:
    return name.replace("minecraft:", "")[:9]


def main() -> int:
    world = RegionWorld(Path(sys.argv[1]))
    cy = int(sys.argv[2])
    print(f"=== Column walk from plaza centre outward, y at plaza level {cy} ===")
    for label, cells in [
        ("north (z-)", [(0, z) for z in range(0, -23, -1)]),
        ("south (z+)", [(0, z) for z in range(0, 23)]),
        ("east  (x+)", [(x, 0) for x in range(0, 23)]),
        ("west  (x-)", [(x, 0) for x in range(0, -23, -1)]),
        ("diag  x=z+", [(t, t) for t in range(0, 23)]),
    ]:
        row = []
        for (x, z) in cells:
            top = world.top_solid(x, z, 0, 320)
            name, _ = world.get_block(x, top, z)
            row.append(f"({x},{z})y{top}:{short(name)}")
        print(f"  {label}:")
        print("    " + " | ".join(row))

    print()
    print("=== Vertical slice along north axis x=0, z=-14..-23, y=cy-1..cy+7 ===")
    print("   y  " + "".join(f"{z:>8}" for z in range(-14, -24, -1)))
    for y in range(cy + 7, cy - 2, -1):
        row = f"{y:>5} "
        for z in range(-14, -24, -1):
            name, _ = world.get_block(0, y, z)
            row += f"{short(name):>8}"
        print(row)

    print()
    print("=== Vertical slice along south axis x=0, z=14..23, y=cy-1..cy+7 ===")
    print("   y  " + "".join(f"{z:>8}" for z in range(14, 24)))
    for y in range(cy + 7, cy - 2, -1):
        row = f"{y:>5} "
        for z in range(14, 24):
            name, _ = world.get_block(0, y, z)
            row += f"{short(name):>8}"
        print(row)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
