#!/usr/bin/env python3
"""A4 read-only probe: block coverage along the arena/market strips at a given Y.

Prints, per x, whether y=<cy> is solid, and lists the contiguous solid runs, so gaps
between the hub rim, the roads, the arena slab, the market slab, the auction pavilion
and the bank vault can be measured instead of guessed.
"""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, r"C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\TEST_RESULTS\VISUAL_HUB_A3_QA_20261218\tools")
from region_probe import RegionWorld  # noqa: E402

AIR = ("minecraft:air", "minecraft:cave_air", "minecraft:void_air", "<no chunk>", "<no sections>")


def runs(world: RegionWorld, xs, cy: int, z: int):
    out = []
    start = None
    prev = None
    for x in xs:
        name, _ = world.get_block(x, cy, z)
        solid = name not in AIR
        if solid and start is None:
            start = x
        if not solid and start is not None:
            out.append((start, prev))
            start = None
        prev = x
    if start is not None:
        out.append((start, prev))
    return out


def main() -> int:
    world = RegionWorld(Path(sys.argv[1]))
    cy = int(sys.argv[2]) if len(sys.argv) > 2 else 141
    print(f"world={sys.argv[1]} cy={cy}")
    east = list(range(10, 96))
    west = list(range(-118, -10))
    print("east solid runs at z=0 (y=%d):" % cy)
    for a, b in runs(world, east, cy, 0):
        print(f"  x={a}..{b}  ({b - a + 1} blocks)  first={world.get_block(a, cy, 0)[0]}")
    print("west solid runs at z=0 (y=%d):" % cy)
    for a, b in runs(world, west, cy, 0):
        print(f"  x={a}..{b}  ({b - a + 1} blocks)  first={world.get_block(a, cy, 0)[0]}")
    print()
    print("gap columns east (z=0):", [x for x in range(60, 75)
          if world.get_block(x, cy, 0)[0] in AIR])
    print("gap columns west (z=0):", [x for x in range(-70, -55)
          if world.get_block(x, cy, 0)[0] in AIR])
    print("gap columns west far (z=0):", [x for x in range(-113, -99)
          if world.get_block(x, cy, 0)[0] in AIR])
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
