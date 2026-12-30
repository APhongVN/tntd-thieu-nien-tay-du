#!/usr/bin/env python3
"""List exact walkable cells whose block light is below a threshold.

NOTE: light nibbles are stored per chunk section, so the section MUST be read
from the chunk that owns (x,z) — reading chunk (0,0) for negative coordinates
silently returns another column's light.
"""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from region_probe import RegionWorld

AIR = ("minecraft:air", "minecraft:cave_air", "minecraft:void_air")


def nibble(arr, index: int) -> int:
    b = int(arr[index >> 1]) & 0xFF
    return (b >> 4) if index & 1 else (b & 0x0F)


def main() -> int:
    world = RegionWorld(Path(sys.argv[1]))
    cy = int(sys.argv[2])
    thr = int(sys.argv[3]) if len(sys.argv) > 3 else 8
    radius = int(sys.argv[4]) if len(sys.argv) > 4 else 16

    sec_cache: dict[tuple[int, int, int], object] = {}

    def section(x, y, z):
        key = (x >> 4, y >> 4, z >> 4)
        if key not in sec_cache:
            chunk = world._load_chunk(x >> 4, z >> 4)
            found = None
            if chunk is not None:
                for s in chunk["sections"]:
                    if int(s["Y"]) == (y >> 4):
                        found = s
                        break
            sec_cache[key] = found
        return sec_cache[key]

    def light_at(x, y, z):
        sec = section(x, y, z)
        if sec is None or "BlockLight" not in sec:
            return None
        idx = ((y & 15) << 8) | ((z & 15) << 4) | (x & 15)
        return nibble(sec["BlockLight"], idx)

    rows = []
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
            if lv is not None and lv < thr:
                rows.append((lv, x, z, below.replace("minecraft:", "")))
    rows.sort()
    print(f"walkable cells with block light < {thr}: {len(rows)}")
    for lv, x, z, below in rows:
        print(f"  light={lv:>2} ({x:>3},{z:>3}) floor={below}")

    hist = {}
    for x in range(-radius, radius + 1):
        for z in range(-radius, radius + 1):
            feet, _ = world.get_block(x, cy + 1, z)
            head, _ = world.get_block(x, cy + 2, z)
            if feet in AIR and head in AIR and world.get_block(x, cy, z)[0] not in AIR:
                lv = light_at(x, cy + 1, z)
                if lv is not None:
                    hist[lv] = hist.get(lv, 0) + 1
    print("histogram:", dict(sorted(hist.items())))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

