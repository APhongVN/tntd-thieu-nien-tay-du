#!/usr/bin/env python3
"""Read block/sky light nibbles from chunk sections (read-only) to measure the
actual light level on the baked plaza floor."""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from region_probe import RegionWorld


def nibble(arr, index: int) -> int:
    b = int(arr[index >> 1]) & 0xFF
    return (b >> 4) if index & 1 else (b & 0x0F)


def main() -> int:
    world = RegionWorld(Path(sys.argv[1]))
    cy = int(sys.argv[2])
    chunk = world._load_chunk(0, 0)
    sec = None
    for s in chunk["sections"]:
        if int(s["Y"]) == (cy >> 4):
            sec = s
            break
    print("section keys:", sorted(sec.keys()))
    bl = sec.get("BlockLight")
    sl = sec.get("SkyLight")
    print("has BlockLight:", bl is not None, "has SkyLight:", sl is not None)

    def light_at(x: int, y: int, z: int):
        idx = ((y & 15) << 8) | ((z & 15) << 4) | (x & 15)
        b = nibble(bl, idx) if bl is not None else None
        s = nibble(sl, idx) if sl is not None else None
        return b, s

    print(f"light at plaza floor y={cy} (block, sky):")
    for (x, z) in [(0, 0), (0, 8), (0, 14), (8, 8), (-8, -8), (8, -8), (-8, 8),
                   (12, 12), (-12, 12), (4, 4), (14, 14), (0, -14), (14, 0),
                   (2, 2), (6, 6), (10, 10), (-4, -4), (0, 5), (0, 10)]:
        b, s = light_at(x, cy + 1, z)
        print(f"  ({x:>3},{z:>3}) block={b} sky={s}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
