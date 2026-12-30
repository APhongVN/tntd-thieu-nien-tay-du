#!/usr/bin/env python3
"""A5 audit — is the walking layer clear? Separates intentional decor from buried paths.

Only checks cells that MUST be walkable:
  * road centre lanes (z=-1..1) between the hub rim and the structures;
  * the arena interior (excluding the 1-high border ring);
  * the market centre lane (z=0) and the pavilion interior centre;
and reports, for each blocked cell, what is standing in the way.
"""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, r"C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\TEST_RESULTS\VISUAL_HUB_A3_QA_20261218\tools")
from region_probe import RegionWorld  # noqa: E402

AIR = ("air", "cave_air", "void_air", "<no chunk>", "<no sections>")


def name(world, x, y, z):
    return world.get_block(x, y, z)[0].replace("minecraft:", "")


def blocked(world, x, ay, z):
    return name(world, x, ay + 1, z) not in AIR or name(world, x, ay + 2, z) not in AIR


def report(world, label, cells, ay):
    bad = [(x, z, name(world, x, ay + 1, z), name(world, x, ay + 2, z))
           for (x, z) in cells if blocked(world, x, ay, z)]
    print(f"{label:22s} cells={len(cells):5d} blocked={len(bad)}")
    if bad:
        xs = [b[0] for b in bad]
        zs = [b[1] for b in bad]
        kinds = {}
        for b in bad:
            kinds[b[2]] = kinds.get(b[2], 0) + 1
        top = sorted(kinds.items(), key=lambda kv: -kv[1])[:5]
        print(f"    x={min(xs)}..{max(xs)} z={min(zs)}..{max(zs)} blockers={top}")


def main() -> int:
    world = RegionWorld(Path(sys.argv[1]))
    ay = int(sys.argv[2])
    print(f"world={sys.argv[1]} anchorY={ay}")
    report(world, "east road (z-1..1)", [(x, z) for x in range(17, 68) for z in range(-1, 2)], ay)
    report(world, "west road (z-1..1)", [(x, z) for x in range(-67, -16) for z in range(-1, 2)], ay)
    report(world, "arena interior", [(x, z) for x in range(69, 92) for z in range(-11, 12)], ay)
    report(world, "market lane z=0", [(x, 0) for x in range(-100, -59)], ay)
    report(world, "market lane z=-2..2", [(x, z) for x in range(-100, -59) for z in range(-2, 3)], ay)
    report(world, "pavilion floor", [(x, z) for x in range(-111, -104) for z in range(-3, 4)], ay)
    report(world, "arena entry south", [(80, z) for z in range(13, 19)], ay)
    report(world, "hub rim crossing", [(x, z) for x in (16, 17, 18, 19, 20) for z in (-1, 0, 1)], ay)
    report(world, "hub rim crossing W", [(x, z) for x in (-20, -19, -18, -17, -16) for z in (-1, 0, 1)], ay)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
