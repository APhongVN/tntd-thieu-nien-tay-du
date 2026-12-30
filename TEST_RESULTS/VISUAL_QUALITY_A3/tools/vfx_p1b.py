#!/usr/bin/env python3
"""Prompt 1B budget: adds the new Wukong impact cue to the Prompt 2 numbers.

Counts spawnParticles() CALLS per cast. Vanilla ServerWorld.spawnParticles sends one
S2C packet per call to every tracking client, so calls == packets per client.
Fx.quality=2 => Fx.dens()=1.0 => Fx.n(x)=x.
"""
from __future__ import annotations

from vfx_budget import nova_emits, pilot_emits

R = 12.0 * 3.0
RING_POINTS = 28        # WukongUltimateVfx.IMPACT_RING_POINTS
CROSS_POINTS = 8        # WukongUltimateVfx.IMPACT_CROSS_POINTS
CROSS_EMITS_PER_POINT = 6  # Fx.crossBurst: 4 arms + up + down


def main() -> None:
    nova = nova_emits(R, True)
    pilot = pilot_emits()
    pilot_calls = pilot["ring"] + pilot["helix"]          # 24 + 20
    impact_calls = RING_POINTS + CROSS_POINTS * CROSS_EMITS_PER_POINT
    a2_total = sum(v for k, v in nova.items() if k != "bolts") + pilot_calls
    p2_skipped = nova["star3d"] + nova["explosion_emitter"] + nova["helix"]
    p2_total = a2_total - p2_skipped
    p1b_total = p2_total + impact_calls

    print(f"ult radius = {R} (base 12 x Balance.ULT_RADIUS_MUL 3)")
    print(f"impact cue: ring {RING_POINTS} + crossBurst {CROSS_POINTS}x{CROSS_EMITS_PER_POINT}"
          f" = {impact_calls} particle calls, 0 entities")
    print()
    print(f"A2 baseline (generic cascade + pilot)      : {a2_total}")
    print(f"Prompt 2 (signature owns stage, no impact) : {p2_total}")
    print(f"Prompt 1B (adds signature impact cue)      : {p1b_total}")
    print(f"net vs A2: {100.0 * (p1b_total - a2_total) / a2_total:+.1f}%")
    print()
    print(f"signature share of the cast: {(pilot_calls + impact_calls) / p1b_total * 100:.1f}%"
          f"  (was {pilot_calls / p2_total * 100:.1f}% at Prompt 2, 1.9% at A2)")
    print(f"per-cast cost of the impact cue: +{impact_calls} calls (+{impact_calls / p2_total * 100:.1f}% over Prompt 2)")
    print()
    print("display entities per cast (unchanged):", pilot["displays"],
          "-> 4 simultaneous casts =", pilot["displays"] * 4, "of MAX_ACTIVE_DISPLAYS 512")
    print("lightning bolts per cast (unchanged):", nova["bolts"])
    print("sound events per cast: cast theme(1) + orb pickup(1) + one dragon growl(1) = 3"
          "  (was 4 before the duplicate-growl fix)")


if __name__ == "__main__":
    main()
