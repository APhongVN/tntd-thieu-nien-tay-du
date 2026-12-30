#!/usr/bin/env python3
"""Read-only hub geometry dump for the TNTD Visual Hub QA.

Prints grounded facts about the saved hub so design decisions rest on real
block data: plaza height, gate body, eave/cornice band, tower silhouettes,
lane mouths, service stands, pads and the 5 portal frames.
"""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from region_probe import RegionWorld

NICE = {
    "minecraft:polished_andesite": "andesite",
    "minecraft:stone_bricks": "s_brick",
    "minecraft:calcite": "CALCITE",
    "minecraft:quartz_block": "QUARTZ",
    "minecraft:quartz_bricks": "q_brick",
    "minecraft:quartz_pillar": "q_pillr",
    "minecraft:quartz_stairs": "q_stair",
    "minecraft:gold_block": "GOLD",
    "minecraft:sea_lantern": "SEALANT",
    "minecraft:lantern": "lantern",
    "minecraft:beacon": "BEACON",
    "minecraft:air": ".",
    "minecraft:cave_air": ".",
    "minecraft:grass_block": "grass",
    "minecraft:dirt": "dirt",
    "minecraft:oak_leaves": "leaves",
    "minecraft:short_grass": "grass2",
    "minecraft:tall_grass": "tallg",
    "minecraft:snow": "snow",
}


def short(name: str) -> str:
    if name in NICE:
        return NICE[name]
    return name.replace("minecraft:", "")[:7]


def main() -> int:
    world = RegionWorld(Path(sys.argv[1]))
    cy = int(sys.argv[2])
    cx = cz = 0
    print(f"=== Vertical section x=0, z=-8..8, y={cy-1}..{cy+15} ===")
    header = "  y  " + "".join(f"{z:>8}" for z in range(-8, 9))
    print(header)
    for y in range(cy + 15, cy - 2, -1):
        row = f"{y:>5} "
        for z in range(-8, 9):
            name, props = world.get_block(cx, y, cz + z)
            label = short(name)
            if label == "q_stair":
                label = f"qS:{props.get('facing','?')[0]}"
            row += f"{label:>8}"
        print(row)
    print()
    print("=== Top solid at selected columns ===")
    for (x, z) in [(0, 0), (0, -3), (0, 3), (0, -17), (0, 17), (17, 0), (-17, 0), (19, 19),
                   (9, 0), (-9, 0), (0, -2), (0, 2), (0, -6), (0, 6)]:
        y = world.top_solid(x, z, 60, 200)
        name, _ = world.get_block(x, y, z)
        print(f"  ({x:>3},{z:>3}) top y={y} {name}")
    print()
    print("=== Gate eave band (cy+10..cy+13), x=-6..6, z=-3..3 ===")
    for y in range(cy + 13, cy + 9, -1):
        print(f" y={y}")
        for z in range(-3, 4):
            row = f"   z={z:>2} "
            for x in range(-6, 7):
                name, props = world.get_block(x, y, z)
                if name in ("minecraft:air", "minecraft:cave_air"):
                    row += " ."
                else:
                    row += f" {short(name)[0:2].upper()}"
            print(row)
    print()
    print("=== Lane rows at plaza level (cy) — tinted mouths ===")
    for y in (cy,):
        print("  north lane z=-14..-3 at x=0:", [short(world.get_block(0, y, z)[0]) for z in range(-14, -2)])
        print("  east  lane x=3..14  at z=0:", [short(world.get_block(x, y, 0)[0]) for x in range(3, 15)])
        print("  south lane z=3..14   x=0 :", [short(world.get_block(0, y, z)[0]) for z in range(3, 15)])
        print("  west  lane x=-14..-3 z=0 :", [short(world.get_block(x, y, 0)[0]) for x in range(-14, -2)])
        print("  diag  (t,t) t=3..15  x=z :", [short(world.get_block(t, y, t)[0]) for t in range(3, 16)])
    print()
    print("=== Portal frames (core blocks at cy+2) ===")
    for name, dx, dz in [("thienDinh", 0, -19), ("linhSon", 19, 0), ("longCung", 0, 19),
                         ("diaPhu", -19, 0), ("yeuVuc", 19, 19)]:
        cells = [world.get_block(dx + a, cy + 2, dz + b)[0].replace("minecraft:", "")
                 for a in (-1, 0, 1) for b in (-1, 0, 1)]
        print(f"  {name:>9} ({dx:>3},{dz:>3}) core={world.get_block(dx, cy + 2, dz)[0].replace('minecraft:','')}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
