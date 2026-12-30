#!/usr/bin/env python3
"""Determine the exact Heightmap bit-packing used by this DataVersion.

Tries the legacy padded layout (7 entries / long) and the compact layout
(entries may straddle longs) and validates each against the real top solid.
"""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from region_probe import RegionWorld


def padded(longs, idx, bits=9):
    per = 64 // bits
    li = idx // per
    sh = (idx % per) * bits
    return (longs[li] >> sh) & ((1 << bits) - 1)


def compact(longs, idx, bits=9):
    bit = idx * bits
    li = bit // 64
    sh = bit % 64
    v = longs[li] >> sh
    if sh + bits > 64 and li + 1 < len(longs):
        v |= longs[li + 1] << (64 - sh)
    return v & ((1 << bits) - 1)


def main() -> int:
    world = RegionWorld(Path(sys.argv[1]))
    pts = [(0, 0), (0, 17), (5, 5), (30, 30), (0, -30), (8, 8), (14, 0), (16, 16)]
    for (x, z) in pts:
        chunk = world._load_chunk(x >> 4, z >> 4)
        longs = [int(v) & 0xFFFFFFFFFFFFFFFF for v in chunk["Heightmaps"]["MOTION_BLOCKING_NO_LEAVES"]]
        lx, lz = x & 15, z & 15
        idx = (lz << 4) | lx
        top = world.top_solid(x, z, 0, 320)
        print(f"({x:>3},{z:>3}) longs={len(longs)} topSolid={top:>3} "
              f"expect={top + 1:>3} padded={padded(longs, idx):>3} compact={compact(longs, idx):>3}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
