#!/usr/bin/env python3
"""Before/after particle-call budget for the Wukong ultimate after the A3 ownership fix."""
from __future__ import annotations

from vfx_budget import nova_emits, pilot_emits, star3d_emits

BASE_RADIUS = 12.0
ULT_MUL = 3.0
R = BASE_RADIUS * ULT_MUL


def before_after() -> None:
    nova = nova_emits(R, True)
    pilot = pilot_emits()
    before_total = sum(v for k, v in nova.items() if k != "bolts") + pilot["ring"] + pilot["helix"]
    skipped = nova["star3d"] + nova["explosion_emitter"] + nova["helix"]
    after_total = before_total - skipped
    print(f"ult radius = {R}")
    print(f"nova() generic emits (unchanged parts): {sum(v for k, v in nova.items() if k not in ('bolts', 'star3d', 'explosion_emitter', 'helix'))}")
    print(f"skipped for the signature skill: star3D={nova['star3d']} "
          f"explosion_emitter={nova['explosion_emitter']} helix={nova['helix']} "
          f"-> total {skipped}")
    print(f"signature pilot emits: {pilot['ring'] + pilot['helix']} particles + {pilot['displays']} displays")
    print()
    print(f"particle-call total per cast BEFORE: {before_total}")
    print(f"particle-call total per cast AFTER : {after_total}  "
          f"(-{100.0 * skipped / before_total:.1f}%)")
    print(f"signature share BEFORE: {100.0 * (pilot['ring'] + pilot['helix']) / before_total:.2f}%")
    print(f"signature share AFTER : {100.0 * (pilot['ring'] + pilot['helix']) / after_total:.2f}%")
    print()
    print("lightning bolts still spawned (cosmetic, unchanged):", nova["bolts"])
    print("displays per cast (unchanged, <= MAX_VOXELS_PER_MODEL=96):", pilot["displays"])


if __name__ == "__main__":
    before_after()
