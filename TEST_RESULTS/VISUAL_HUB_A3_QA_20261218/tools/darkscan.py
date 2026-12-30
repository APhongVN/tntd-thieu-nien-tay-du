#!/usr/bin/env python3
"""Scan walkable plaza cells for block-light 0 (hostile-spawn dark) zones."""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from region_probe import RegionWorld

AIR = ("minecraft:air", "minecraft:cave_air", "minecraft:void_air")
SOLID_OK = ("minecraft:",)


def nibble(arr, index: int) -> int:
    b = int(arr[index >> 1]) & 0xFF
    return (b >> 4) if index & 1 else (b & 0x0F)


def main() -> int:
    world = RegionWorld(Path(sys.argv[1]))
    cy = int(sys.argv[2])
    radius = int(sys.argv[3]) if len(sys.argv) > 3 else 16

    chunk = world._load_chunk(0, 0)
    sec = None
    for s in chunk["sections"]:
        if int(s["Y"]) == ((cy + 1) >> 4):
            sec = s
            break
    bl = sec.get("BlockLight")
    print("sections:", sorted(int(s["Y"]) for s in chunk["sections"]))
    print("BlockLight present:", bl is not None)

    def light_at(x, y, z):
        cx, cz = x >> 4, z >> 4
        if cx != 0 or cz != 0:
            return None
        idx = ((y & 15) << 8) | ((z & 15) << 4) | (x & 15)
        return nibble(bl, idx)

    dark = []
    histogram = {}
    for x in range(-radius, radius + 1):
        for z in range(-radius, radius + 1):
            feet, _ = world.get_block(x, cy + 1, z)
            head, _ = world.get_block(x, cy + 2, z)
            if feet not in AIR or head not in AIR:
                continue
            below, _ = world.get_block(x, cy, z)
            if below in AIR:
                continue
            lv = light_at(x, cy + 1, z)
            if lv is None:
                continue
            histogram[lv] = histogram.get(lv, 0) + 1
            if lv <= 4:
                dark.append((x, z, lv))
    print("walkable block-light histogram:", dict(sorted(histogram.items())))
    print("walkable cells with block light <= 4:", len(dark))
    for d in dark[:40]:
        print("   ", d)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
