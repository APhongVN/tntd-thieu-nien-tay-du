#!/usr/bin/env python3
"""A4 read-only probe: count hub layers and floor rows in a scratch world.

Proves a re-bake did not stack a second hub: counts polished_andesite floor rows in the
plaza columns and lists the y of EVERY floor row found, so a second layer would show up.
"""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, r"C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\TEST_RESULTS\VISUAL_HUB_A3_QA_20261218\tools")
from region_probe import RegionWorld  # noqa: E402


def main() -> int:
    world = RegionWorld(Path(sys.argv[1]))
    print(f"world={sys.argv[1]}")
    for (x, z) in [(5, 5), (0, 0), (0, 4), (9, 0), (-9, 0)]:
        rows = [(y, world.get_block(x, y, z)[0].replace("minecraft:", ""))
                for y in range(0, 320)
                if world.get_block(x, y, z)[0] in ("minecraft:polished_andesite", "minecraft:calcite",
                                                   "minecraft:quartz_block", "minecraft:gold_block")]
        print(f"column ({x},{z}) plaza-material rows: {rows}")
    # hub signature blocks anywhere above the expected roof band?
    top = world.top_solid(0, 0, 0, 320)
    print(f"top solid at (0,0) = {top}")
    # count distinct hub floor y levels over the plaza footprint
    levels = {}
    for x in range(-16, 17):
        for z in range(-16, 17):
            for y in range(0, 320):
                if world.get_block(x, y, z)[0] == "minecraft:polished_andesite":
                    levels[y] = levels.get(y, 0) + 1
    print("polished_andesite y-level histogram (y: count over 33x33 plaza footprint):")
    for y in sorted(levels):
        print(f"  y={y}: {levels[y]}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
