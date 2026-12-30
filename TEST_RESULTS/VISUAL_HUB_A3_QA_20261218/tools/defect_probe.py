#!/usr/bin/env python3
"""Verify specific defect hypotheses against a baked world (read-only)."""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from region_probe import RegionWorld


def s(name: str) -> str:
    return name.replace("minecraft:", "")


def main() -> int:
    world = RegionWorld(Path(sys.argv[1]))
    cy = int(sys.argv[2])

    print("--- H1: spawn point block (0, cy+1, 0) ---")
    print("   ", world.get_block(0, cy + 1, 0))
    print("--- H1b: open cells around gate threshold on plaza ---")
    for (x, z) in [(0, 2), (0, 3), (0, 4), (0, 5), (0, 6), (0, -2), (0, -3)]:
        print(f"    ({x},{z}) cy+1={s(world.get_block(x, cy + 1, z)[0])} "
              f"cy+2={s(world.get_block(x, cy + 2, z)[0])}")

    print("--- H2: eave stair facings (cy+12, z=-2 and z=+2) ---")
    for z in (-2, 2):
        row = []
        for x in range(-6, 7):
            name, props = world.get_block(x, cy + 12, z)
            row.append(f"{s(name)}:{props.get('facing', '-')}")
        print(f"    z={z}: {row}")

    print("--- H3: tower cap ring at dy=13 (x=+9, z=-2..2) ---")
    for z in range(-2, 3):
        row = []
        for x in range(7, 12):
            name, props = world.get_block(x, cy + 13, z)
            row.append(f"{s(name)[:9]}:{props.get('facing', '-')[:1]}")
        print(f"    z={z:>2}: {row}")

    print("--- H4: north lane tint vs road overwrite (x=-1..1, z=-13..-2) ---")
    for z in range(-2, -16, -1):
        row = [s(world.get_block(x, cy, z)[0])[:12] for x in (-1, 0, 1)]
        print(f"    z={z:>3}: {row}")

    print("--- H4b: north cairn at (0, cy+1..2, cz-15) ---")
    for y in (cy + 1, cy + 2):
        print(f"    y={y}: {s(world.get_block(0, y, -15)[0])}")

    print("--- H5: portal frame tops / light blocks (cy+1..cy+8) ---")
    for name, dx, dz in [("thienDinh", 0, -19), ("linhSon", 19, 0), ("longCung", 0, 19),
                         ("diaPhu", -19, 0), ("yeuVuc", 19, 19)]:
        col = [(y - cy, s(world.get_block(dx, y, dz)[0])[:14]) for y in range(cy + 1, cy + 9)
               if world.get_block(dx, y, dz)[0] not in ("minecraft:air", "minecraft:cave_air")]
        around = [(ddx, ddz, s(world.get_block(dx + ddx, cy + 1, dz + ddz)[0])[:12])
                  for ddx, ddz in ((2, 0), (-2, 0), (0, 2), (0, -2))]
        print(f"    {name:>9}: col={col} sides={around}")

    print("--- H6: diagonal YeuVuc corridor obstruction at cy+1 ---")
    for t in range(10, 17):
        cell = s(world.get_block(t, cy + 1, t)[0])
        west = s(world.get_block(t - 1, cy + 1, t)[0])
        north = s(world.get_block(t, cy + 1, t - 1)[0])
        print(f"    t={t:>2} (t,t)={cell:<14} (t-1,t)={west:<14} (t,t-1)={north:<14}")

    print("--- H7: lane mouths readable (cy) ---")
    for label, cells in [
        ("north x=0 z=-14..-11", [(0, z) for z in range(-14, -10)]),
        ("east  z=0 x=11..14", [(x, 0) for x in range(11, 15)]),
        ("south x=0 z=11..14", [(0, z) for z in range(11, 15)]),
        ("west  z=0 x=-14..-11", [(x, 0) for x in range(-14, -10)]),
    ]:
        print(f"    {label}: {[s(world.get_block(x, cy, z)[0])[:11] for x, z in cells]}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
