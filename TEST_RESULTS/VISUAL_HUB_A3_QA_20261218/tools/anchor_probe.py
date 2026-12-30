#!/usr/bin/env python3
"""Read-only anchor probe: where would WorldBaker.ground(0,0) land, and what
does the saved hub column look like above it?"""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from region_probe import RegionWorld


def heightmap(chunk, typ: str, x: int, z: int) -> int:
    lx, lz = x & 15, z & 15
    data = [int(v) & 0xFFFFFFFFFFFFFFFF for v in chunk["Heightmaps"][typ]]
    idx = (lz << 4) | lx
    li = idx // 7
    sh = (idx % 7) * 9
    return (data[li] >> sh) & 0x1FF


def main() -> int:
    world = RegionWorld(Path(sys.argv[1]))
    for (x, z) in [(0, 0), (0, -1), (0, 17), (5, 5), (0, 30), (30, 30), (0, -30), (8, 8), (16, 16)]:
        cx, cz = x >> 4, z >> 4
        chunk = world._load_chunk(cx, cz)
        if chunk is None:
            print(f"({x},{z}) no chunk")
            continue
        print(f"({x:>3},{z:>3}) topSolid={world.top_solid(x, z, 0, 320):>3} "
              f"MB_NO_LEAVES={heightmap(chunk, 'MOTION_BLOCKING_NO_LEAVES', x, z):>3} "
              f"MB={heightmap(chunk, 'MOTION_BLOCKING', x, z):>3}")
    print()
    print("Column (0,0) non-air blocks y=141..320:")
    blocks = [(y, world.get_block(0, y, 0)[0].replace("minecraft:", ""))
              for y in range(141, 321)
              if world.get_block(0, y, 0)[0] not in ("minecraft:air", "minecraft:cave_air")]
    print(" ", blocks)
    print()
    print("Stacked floors at column (5,5) — polished_andesite rows:")
    floors = [y for y in range(60, 200)
              if world.get_block(5, y, 5)[0] == "minecraft:polished_andesite"]
    print(" ", floors)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
