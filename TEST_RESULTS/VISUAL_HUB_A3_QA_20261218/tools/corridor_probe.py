#!/usr/bin/env python3
"""Check the north road corridor at the Thiên Đình portal, and the SE diagonal lane."""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from region_probe import RegionWorld

AIR = ("minecraft:air", "minecraft:cave_air", "minecraft:void_air")


def s(n: str) -> str:
    return n.replace("minecraft:", "")[:10]


def main() -> int:
    w = RegionWorld(Path(sys.argv[1]))
    cy = int(sys.argv[2])

    print("=== North road corridor, walkable check at cy+1 / cy+2 (x=-4..4, z=-16..-24) ===")
    print("      " + "".join(f"{x:>13}" for x in range(-4, 5)))
    for z in range(-16, -25, -1):
        row = f" z={z:>3}"
        for x in range(-4, 5):
            f1, _ = w.get_block(x, cy + 1, z)
            f2, _ = w.get_block(x, cy + 2, z)
            floor, _ = w.get_block(x, cy, z)
            cell = "." if (f1 in AIR and f2 in AIR) else s(f1)[:6]
            row += f" {cell:>6}/{s(floor)[:5]:<5}"
        print(row)

    print()
    print("=== Are there any gaps around the portal (x=+-3, z=-19)? ===")
    for x in range(-4, 5):
        col = [(y - cy, s(w.get_block(x, y, -19)[0])) for y in range(cy, cy + 9)
               if w.get_block(x, y, -19)[0] not in AIR]
        print(f"  x={x:>3} z=-19: {col}")

    print()
    print("=== Diagonal lane cells at floor level cy, t=3..16 ===")
    for t in range(3, 17):
        centre = s(w.get_block(t, cy, t)[0])
        above = s(w.get_block(t, cy + 1, t)[0])
        east = s(w.get_block(t + 1, cy, t)[0])
        south = s(w.get_block(t, cy, t + 1)[0])
        print(f"  t={t:>2} centre={centre:<16} above={above:<14} east={east:<16} south={south:<16}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
