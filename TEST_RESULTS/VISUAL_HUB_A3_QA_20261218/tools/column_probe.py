#!/usr/bin/env python3
"""Inspect a column fully (all sections) to explain heightmap vs block mismatch."""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from region_probe import RegionWorld


def main() -> int:
    world = RegionWorld(Path(sys.argv[1]))
    x, z = int(sys.argv[2]), int(sys.argv[3])
    chunk = world._load_chunk(x >> 4, z >> 4)
    if chunk is None:
        print("no chunk")
        return 1
    print("chunk keys:", sorted(chunk.keys()))
    print("DataVersion:", chunk.get("DataVersion"), "Status:", chunk.get("Status"))
    ys = sorted(int(s["Y"]) for s in chunk["sections"])
    print("sections Y:", ys)
    hm = chunk["Heightmaps"]
    for k, v in hm.items():
        data = [int(t) & 0xFFFFFFFFFFFFFFFF for t in v]
        lx, lz = x & 15, z & 15
        idx = (lz << 4) | lx
        li = idx // 7
        sh = (idx % 7) * 9
        print(f"  {k} = {(data[li] >> sh) & 0x1FF}")
    for y in range(60, 240):
        name, _ = world.get_block(x, y, z)
        if name not in ("minecraft:air", "minecraft:cave_air"):
            print(f"  y={y} {name}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
