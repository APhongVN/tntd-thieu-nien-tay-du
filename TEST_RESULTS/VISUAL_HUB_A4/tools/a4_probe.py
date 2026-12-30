#!/usr/bin/env python3
"""A4 read-only probe: terrain heights and arena/market presence near the hub.

Reads region files in binary read-only mode (never writes into a world dir).
Used by VISUAL_HUB_A4 Prompt 1 preflight for the RealmInterior elevation defect.
"""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, r"C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\TEST_RESULTS\VISUAL_HUB_A3_QA_20261218\tools")
from region_probe import RegionWorld  # noqa: E402

SITES = [(0, 0), (5, 5), (16, 0), (20, 0), (40, 0), (65, 0), (66, 0), (80, 0), (-20, 0), (-40, 0), (-65, 0), (-80, 0), (0, -74)]
SAMPLES = [141, 142, 143, 144, 145, 140, 139]


def main() -> int:
    world = RegionWorld(Path(sys.argv[1]))
    print(f"world={sys.argv[1]}")
    for (x, z) in SITES:
        top = world.top_solid(x, z, 0, 320)
        blocks = []
        for y in SAMPLES:
            name, _ = world.get_block(x, y, z)
            if name not in ("minecraft:air", "minecraft:cave_air"):
                blocks.append(f"{y}:{name.replace('minecraft:', '')}")
        print(f"({x:>4},{z:>4}) topSolid={top:>3} samples={blocks}")
    print()
    print("column (80,0) non-air y=60..200:")
    col = [(y, world.get_block(80, y, 0)[0].replace("minecraft:", "")) for y in range(60, 200)
           if world.get_block(80, y, 0)[0] not in ("minecraft:air", "minecraft:cave_air")]
    print(" ", col[:40])
    print("column (40,0) non-air y=60..200:")
    col = [(y, world.get_block(40, y, 0)[0].replace("minecraft:", "")) for y in range(60, 200)
           if world.get_block(40, y, 0)[0] not in ("minecraft:air", "minecraft:cave_air")]
    print(" ", col[:40])
    print("column (-80,0) non-air y=60..200:")
    col = [(y, world.get_block(-80, y, 0)[0].replace("minecraft:", "")) for y in range(60, 200)
           if world.get_block(-80, y, 0)[0] not in ("minecraft:air", "minecraft:cave_air")]
    print(" ", col[:40])
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
