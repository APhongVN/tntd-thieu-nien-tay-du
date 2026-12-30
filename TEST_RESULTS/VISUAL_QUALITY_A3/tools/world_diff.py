#!/usr/bin/env python3
"""Block-level diff of two worlds in the hub volume (read-only)."""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, r"C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\TEST_RESULTS\VISUAL_HUB_A3_QA_20261218\tools")
sys.path.insert(0, str(Path(__file__).resolve().parent))
from region_probe import RegionWorld


def main() -> int:
    a = RegionWorld(Path(sys.argv[1]))
    b = RegionWorld(Path(sys.argv[2]))
    cy = int(sys.argv[3]) if len(sys.argv) > 3 else 141
    radius = int(sys.argv[4]) if len(sys.argv) > 4 else 26
    diffs = []
    checked = 0
    for x in range(-radius, radius + 1):
        for z in range(-radius, radius + 1):
            for y in range(cy - 2, cy + 18):
                checked += 1
                na, pa = a.get_block(x, y, z)
                nb, pb = b.get_block(x, y, z)
                if na != nb or pa != pb:
                    diffs.append((x, y, z, na, pa, nb, pb))
    print(f"compared {checked} cells in x,z=-{radius}..{radius}, y={cy - 2}..{cy + 17}")
    print(f"differences: {len(diffs)}")
    for d in diffs[:60]:
        print("  ", d)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
