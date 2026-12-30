#!/usr/bin/env python3
"""Probe the causeway (road) from the plaza to the starter camp."""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from region_probe import RegionWorld

AIR = ("minecraft:air", "minecraft:cave_air", "minecraft:void_air")


def s(n: str) -> str:
    return n.replace("minecraft:", "")[:12]


def main() -> int:
    w = RegionWorld(Path(sys.argv[1]))
    print("=== road column x=0, z=-16..-80: top solid + 2 blocks below ===")
    for z in range(-16, -81, -4):
        top = w.top_solid(0, z, 50, 220)
        col = [(y, s(w.get_block(0, y, z)[0])) for y in range(top, top - 4, -1)]
        print(f"  z={z:>4} top={top:>3} {col}")
    print()
    print("=== camp area (0,-74): columns over x=-10..10 at z=-74 ===")
    for x in range(-10, 11, 2):
        top = w.top_solid(x, -74, 50, 220)
        print(f"  x={x:>3} top={top:>3} {s(w.get_block(x, top, -74)[0])}")
    print()
    print("=== where does the road end? top solid along x=0 z=-60..-80 ===")
    for z in range(-60, -81):
        top = w.top_solid(0, z, 50, 220)
        print(f"  z={z:>4} top={top:>3} {s(w.get_block(0, top, z)[0])}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
