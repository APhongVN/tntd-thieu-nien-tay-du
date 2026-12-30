#!/usr/bin/env python3
"""A4 read-only probe: where did the arena/market land, and is there a second layer?

Reads the real saved block data of a scratch world and reports the arena centre block,
the market centre block, every gold-block row in the arena centre column (a second layer
would show up as a second row) and the road/slab continuity at the manifest anchor Y.
"""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, r"C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\TEST_RESULTS\VISUAL_HUB_A3_QA_20261218\tools")
from region_probe import RegionWorld  # noqa: E402

AIR = ("minecraft:air", "minecraft:cave_air", "minecraft:void_air", "<no chunk>", "<no sections>")


def main() -> int:
    world = RegionWorld(Path(sys.argv[1]))
    cy = int(sys.argv[2])
    print(f"world={sys.argv[1]} cy={cy}")
    print(f"  arena centre (80,{cy},0)   = {world.get_block(80, cy, 0)[0]}")
    print(f"  arena centre (80,{cy},1)   = {world.get_block(80, cy, 1)[0]}")
    print(f"  market centre (-80,{cy},0) = {world.get_block(-80, cy, 0)[0]}")
    gold_rows = [y for y in range(0, 320) if world.get_block(80, y, 0)[0] == "minecraft:gold_block"]
    print(f"  gold_block rows in arena centre column: {gold_rows}")
    beacon_rows = [y for y in range(0, 320) if world.get_block(80, y, 0)[0] == "minecraft:beacon"]
    print(f"  beacon rows in arena centre column: {beacon_rows}")
    # the old defect: anything built at y=141 on a world whose anchor is not 141
    legacy = [y for y in (141,) if world.get_block(80, y, 0)[0] not in AIR]
    print(f"  block at legacy y=141 in arena column: {legacy or 'none'}")
    # a second arena slab would show a polished_andesite row at another y in the centre column
    andesite_rows = [y for y in range(0, 320) if world.get_block(81, y, 0)[0] == "minecraft:polished_andesite"]
    print(f"  polished_andesite rows at (81,z=0): {andesite_rows}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
