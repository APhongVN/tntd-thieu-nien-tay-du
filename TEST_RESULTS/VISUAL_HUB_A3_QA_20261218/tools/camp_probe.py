#!/usr/bin/env python3
"""Probe the starter camp for stacked bakes."""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from region_probe import RegionWorld

SKIP = ("minecraft:air", "minecraft:cave_air", "minecraft:void_air")


def s(n: str) -> str:
    return n.replace("minecraft:", "")[:14]


def main() -> int:
    w = RegionWorld(Path(sys.argv[1]))
    print("=== camp columns (moss_block floors) ===")
    for (x, z) in [(0, -74), (3, -74), (-3, -74), (5, -70), (0, -68), (5, -78), (0, -84), (0, -64)]:
        floors = [y for y in range(60, 200)
                  if w.get_block(x, y, z)[0] == "minecraft:moss_block"]
        print(f"  ({x:>3},{z:>4}) moss floors at {floors}")
    print()
    print("=== full range (0,-74) ===")
    col = [(y, s(w.get_block(0, y, -74)[0])) for y in range(60, 200)
           if w.get_block(0, y, -74)[0] not in SKIP]
    print(" ", col[:40])
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
