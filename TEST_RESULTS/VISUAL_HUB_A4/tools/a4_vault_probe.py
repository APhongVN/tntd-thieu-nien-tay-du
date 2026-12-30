#!/usr/bin/env python3
"""A5 audit — bank vault / market street overlap check (read-only).

The bank vault sits at mx+28 = -52 with a 6x6 obsidian facade at ay+1..ay+2, and the west
road runs from x=-67 to x=-22 at z=-1..1 on the SAME level. This prints the real blocks so
the overlap can be judged from data instead of guessed.
"""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, r"C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\TEST_RESULTS\VISUAL_HUB_A3_QA_20261218\tools")
from region_probe import RegionWorld  # noqa: E402


def n(w, x, y, z):
    return w.get_block(x, y, z)[0].replace("minecraft:", "")


def main() -> int:
    w = RegionWorld(Path(sys.argv[1]))
    ay = int(sys.argv[2])
    print(f"world={sys.argv[1]} anchorY={ay}")
    for z in (-3, -1, 0, 1, 3):
        print(f"  z={z:+d} floor(ay):   ", [(x, n(w, x, ay, z)) for x in (-55, -52, -49)])
        print(f"  z={z:+d} above(ay+1): ", [(x, n(w, x, ay + 1, z)) for x in (-55, -52, -49)])
    print("\n  vault facade rows (obsidian) at ay+1:")
    print("   ", [(x, z) for x in range(-55, -49) for z in range(-3, 4) if n(w, x, ay + 1, z) == "obsidian"])
    print("\n  road cells (z=-1..1, x=-67..-22) that are NOT polished_andesite at ay:")
    odd = [(x, z, n(w, x, ay, z)) for x in range(-67, -22) for z in range(-1, 2) if n(w, x, ay, z) != "polished_andesite"]
    print("   ", odd[:20], f"(total {len(odd)})")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
