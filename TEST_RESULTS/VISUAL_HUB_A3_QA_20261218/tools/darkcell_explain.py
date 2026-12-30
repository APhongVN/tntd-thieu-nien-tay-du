#!/usr/bin/env python3
"""Explain the low-block-light cells: what is above them, and what is the sky light?"""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from region_probe import RegionWorld

SKIP = ("minecraft:air", "minecraft:cave_air", "minecraft:void_air")


def nibble(arr, index):
    b = int(arr[index >> 1]) & 0xFF
    return (b >> 4) if index & 1 else (b & 0x0F)


def main() -> int:
    w = RegionWorld(Path(sys.argv[1]))
    cy = int(sys.argv[2])
    pts = [(6, -2), (8, -3), (10, -5), (16, -4), (-16, -3), (0, 8), (0, 12), (4, 4),
           (0, -8), (0, 2), (7, 0), (9, 0)]
    for (x, z) in pts:
        above = [(y - cy, w.get_block(x, y, z)[0].replace("minecraft:", ""))
                 for y in range(cy + 1, cy + 16) if w.get_block(x, y, z)[0] not in SKIP]
        chunk = w._load_chunk(x >> 4, z >> 4)
        sec = None
        for s in chunk["sections"]:
            if int(s["Y"]) == ((cy + 1) >> 4):
                sec = s
                break
        idx = (((cy + 1) & 15) << 8) | ((z & 15) << 4) | (x & 15)
        bl = nibble(sec["BlockLight"], idx) if "BlockLight" in sec else None
        sl = nibble(sec["SkyLight"], idx) if "SkyLight" in sec else None
        print(f"({x:>3},{z:>3}) blockLight={bl} skyLight={sl} above_cy={above}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
