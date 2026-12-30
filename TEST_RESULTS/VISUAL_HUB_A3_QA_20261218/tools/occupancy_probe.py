#!/usr/bin/env python3
"""Occupancy probe: lists non-air blocks at cy+1..cy+3 in the plaza and checks
candidate cells for planned edits (read-only)."""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from region_probe import RegionWorld

AIR = ("minecraft:air", "minecraft:cave_air", "minecraft:void_air")


def s(name: str) -> str:
    return name.replace("minecraft:", "")


def main() -> int:
    world = RegionWorld(Path(sys.argv[1]))
    cy = int(sys.argv[2])

    print("=== All non-air at cy+1..cy+2 in plaza x,z in -16..16 (grouped) ===")
    cells = {}
    for x in range(-16, 17):
        for z in range(-16, 17):
            for dy in (1, 2, 3):
                name, _ = world.get_block(x, cy + dy, z)
                if name not in AIR:
                    cells.setdefault((dy, s(name)), []).append((x, z))
    for (dy, name), pts in sorted(cells.items()):
        if len(pts) > 40:
            print(f"  dy+{dy} {name}: {len(pts)} cells (many)")
        else:
            print(f"  dy+{dy} {name}: {pts}")

    print()
    print("=== Candidate spawn cells (south approach) ===")
    for z in range(2, 16):
        row = []
        for dy in (1, 2):
            name, _ = world.get_block(0, cy + dy, z)
            row.append(f"y+{dy}:{s(name)}")
        print(f"  (0,{z:>3}) " + " ".join(row))

    print()
    print("=== Road lamp posts currently inside plaza (x=-2) ===")
    for z in range(-2, -18, -1):
        name, _ = world.get_block(-2, cy + 1, z)
        if name not in AIR:
            name2, _ = world.get_block(-2, cy + 2, z)
            print(f"  (-2,{z:>3}) cy+1={s(name)} cy+2={s(name2)}")

    print()
    print("=== Plaza border blocks at lane mouths (cy) ===")
    for label, (x, z) in [("north", (0, -16)), ("east", (16, 0)), ("south", (0, 16)),
                          ("west", (-16, 0)), ("diag-corner", (16, 16))]:
        name, _ = world.get_block(x, cy, z)
        above, _ = world.get_block(x, cy + 1, z)
        print(f"  {label:>11} ({x:>3},{z:>3}) floor={s(name)} above={s(above)}")

    print()
    print("=== Pads: centre column and ring at cy..cy+1 ===")
    for row in range(2):
        for col in range(4):
            px = -12 + col * 8
            pz = 8 + row * 5
            floor, _ = world.get_block(px, cy, pz)
            top, _ = world.get_block(px, cy + 1, pz)
            north, _ = world.get_block(px, cy + 1, pz - 1)
            print(f"  pad({px:>3},{pz:>3}) cy={s(floor):<14} cy+1={s(top):<12} north_edge={s(north)}")

    print()
    print("=== Tower interior (x=+9) column at centre z=0 ===")
    for dy in range(1, 16):
        name, _ = world.get_block(9, cy + dy, 0)
        ring_n, _ = world.get_block(9, cy + dy, -2)
        print(f"  dy+{dy:>2} centre={s(name):<16} northface={s(ring_n)}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
