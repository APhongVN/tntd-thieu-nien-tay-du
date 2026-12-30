#!/usr/bin/env python3
"""A4 read-only probe: support check under the arena/market slabs (no floating plate).

For every column in the arena slab, the market street, both roads, the pavilion, the
bank vault and the four corner posts, walks down from the slab and counts the air gap
before the first solid block. A gap >= 2 means the slab floats.
"""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, r"C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\TEST_RESULTS\VISUAL_HUB_A3_QA_20261218\tools")
from region_probe import RegionWorld  # noqa: E402

AIR = ("minecraft:air", "minecraft:cave_air", "minecraft:void_air", "<no chunk>", "<no sections>")


def gap(world: RegionWorld, x: int, y: int, z: int) -> int:
    """Air blocks directly below (x, y, z) before the first solid block."""
    run = 0
    yy = y - 1
    while yy > -64:
        if world.get_block(x, yy, z)[0] not in AIR:
            return run
        run += 1
        yy -= 1
    return 999


def main() -> int:
    world = RegionWorld(Path(sys.argv[1]))
    cy = int(sys.argv[2])
    print(f"world={sys.argv[1]} cy={cy}")
    regions = {
        "arena slab": [(x, z) for x in range(68, 93) for z in range(-12, 13)],
        "market street": [(x, z) for x in range(-100, -59) for z in range(-6, 7)],
        "east road": [(x, z) for x in range(14, 68) for z in range(-1, 2)],
        "west road": [(x, z) for x in range(-60, -13) for z in range(-1, 2)],
        "auction pavilion": [(x, z) for x in range(-112, -103) for z in range(-4, 5)],
        "bank vault": [(x, z) for x in range(-55, -49) for z in range(-3, 4)],
        "corner posts": [(80 + dx, dz) for dx in (-14, 14) for dz in (-14, 14)],
    }
    for name, cells in regions.items():
        bad = []
        maxgap = -1
        for (x, z) in cells:
            g = gap(world, x, cy, z)
            maxgap = max(maxgap, g)
            if g >= 2:
                bad.append((x, z, g))
        print(f"{name:18s} cells={len(cells):5d} maxGap={maxgap:3d} floating={len(bad)}")
        for b in bad[:8]:
            print("   floating:", b)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
