#!/usr/bin/env python3
"""Horizontal slice map: prints an ASCII map of one Y level over a square."""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from region_probe import RegionWorld

AIR = ("minecraft:air", "minecraft:cave_air", "minecraft:void_air")


def main() -> int:
    world = RegionWorld(Path(sys.argv[1]))
    y = int(sys.argv[2])
    r = int(sys.argv[3]) if len(sys.argv) > 3 else 24
    print(f"=== y={y} map, x/z in -{r}..{r} (row = z, col = x) ===")
    header = "     " + "".join(str(abs(x) % 10) for x in range(-r, r + 1))
    print(header)
    for z in range(-r, r + 1):
        row = f"{z:>4} "
        for x in range(-r, r + 1):
            name, _ = world.get_block(x, y, z)
            if name in AIR:
                row += "."
            else:
                row += name.replace("minecraft:", "")[0].upper()
        print(row)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
