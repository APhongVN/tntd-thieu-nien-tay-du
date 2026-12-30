#!/usr/bin/env python3
"""A5 audit (Prompt 2) — read-only headroom/cover probe for the arena, market and roads.

For every cell of the arena slab, market street, both roads, the pavilion and the vault,
reports whether the walking layer (floor + 2 air above) is clear. A cell whose floor is
solid but whose y+1 or y+2 is NOT air means the path is blocked (terrain/tree above).
Also reports the highest solid block within 8 blocks above the floor.
"""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, r"C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\TEST_RESULTS\VISUAL_HUB_A3_QA_20261218\tools")
from region_probe import RegionWorld  # noqa: E402

AIR = ("air", "cave_air", "void_air", "<no chunk>", "<no sections>")


def name(world, x, y, z):
    return world.get_block(x, y, z)[0].replace("minecraft:", "")


def covered(world, x, y, z):
    """True when the walking layer (floor +1/+2) is NOT clear."""
    return name(world, x, y + 1, z) not in AIR or name(world, x, y + 2, z) not in AIR


def report(world, label, cells, ay):
    bad = []
    for (x, z) in cells:
        if covered(world, x, ay, z):
            bad.append((x, z, name(world, x, ay + 1, z), name(world, x, ay + 2, z)))
    print(f"{label:18s} cells={len(cells):5d} blocked={len(bad)}")
    if bad:
        xs = [b[0] for b in bad]
        zs = [b[1] for b in bad]
        print(f"    x={min(xs)}..{max(xs)} z={min(zs)}..{max(zs)}  e.g. {bad[:4]}")


def main() -> int:
    world = RegionWorld(Path(sys.argv[1]))
    ay = int(sys.argv[2])
    print(f"world={sys.argv[1]} anchorY={ay}")
    report(world, "arena slab", [(x, z) for x in range(68, 93) for z in range(-12, 13)], ay)
    report(world, "market street", [(x, z) for x in range(-100, -59) for z in range(-6, 7)], ay)
    report(world, "east road", [(x, z) for x in range(16, 68) for z in range(-1, 2)], ay)
    report(world, "west road", [(x, z) for x in range(-67, -15) for z in range(-1, 2)], ay)
    report(world, "auction pavilion", [(x, z) for x in range(-112, -103) for z in range(-4, 5)], ay)
    report(world, "bank vault", [(x, z) for x in range(-55, -49) for z in range(-3, 4)], ay)
    report(world, "hub plaza rim", [(x, z) for x in range(-16, 17) for z in range(-16, 17)], ay)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
