#!/usr/bin/env python3
"""A4 audit (Prompt 2) — read-only probe of the hub/arena junction.

Reports, from real saved block data:
  * the hub decor cells the arena/market road can overwrite (lane mouth tint at
    x=+-14, calcite rim at x=+-16, bollards at x=+-14 z=+-2, gateways at x=+-19);
  * whether the road floor is continuous and WALKABLE (solid at anchor Y, air for
    at least 2 blocks above) from the plaza rim to the arena/market slab;
  * whether the gateway opening at x=+-19 is still air at dy 1..5 with the core at dy 6.
"""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, r"C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\TEST_RESULTS\VISUAL_HUB_A3_QA_20261218\tools")
from region_probe import RegionWorld  # noqa: E402

AIR = ("air", "cave_air", "void_air", "<no chunk>", "<no sections>")


def block(world, x, y, z):
    return world.get_block(x, y, z)[0].replace("minecraft:", "")


def headroom_ok(world, x, y, z):
    """Solid at y, air at y+1 and y+2."""
    return block(world, x, y, z) not in AIR and block(world, x, y + 1, z) in AIR \
        and block(world, x, y + 2, z) in AIR


def main() -> int:
    world = RegionWorld(Path(sys.argv[1]))
    cy = int(sys.argv[2])
    print(f"world={sys.argv[1]} anchorY={cy}")

    print("\n-- hub decor east of centre (x=12..21, z=-2..2) at anchor Y --")
    for z in (-2, -1, 0, 1, 2):
        row = [f"{x}:{block(world, x, cy, z)}" for x in range(12, 22)]
        print(f"  z={z:+d}: " + " | ".join(row))
    print("\n-- hub decor west of centre (x=-21..-12, z=-2..2) at anchor Y --")
    for z in (-2, -1, 0, 1, 2):
        row = [f"{x}:{block(world, x, cy, z)}" for x in range(-21, -11)]
        print(f"  z={z:+d}: " + " | ".join(row))

    print("\n-- bollard columns at x=+-14, z=+-2 (dy 1..3) --")
    for (x, z) in [(14, -2), (14, 2), (-14, -2), (-14, 2)]:
        print(f"  ({x},{z}): " + ", ".join(f"+{dy}={block(world, x, cy + dy, z)}" for dy in (1, 2, 3)))

    print("\n-- gateway openings at x=+-19 (z=-2..2, dy 1..6) --")
    for gx in (19, -19):
        for z in (-2, -1, 0, 1, 2):
            cells = ", ".join(f"+{dy}={block(world, gx, cy + dy, z)}" for dy in (1, 2, 5, 6))
            print(f"  x={gx} z={z:+d}: {cells}")

    for label, x0, x1 in (("east", 16, 68), ("west", -68, -16)):
        bad = [x for x in range(x0, x1 + 1) if not headroom_ok(world, x, cy, 0)]
        floor_gap = [x for x in range(x0, x1 + 1) if block(world, x, cy, 0) in AIR]
        print(f"\n-- {label} road x={x0}..{x1} at z=0 --")
        print(f"  floor gaps: {floor_gap or 'none'}")
        print(f"  headroom problems (need solid + 2 air): {bad or 'none'}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
