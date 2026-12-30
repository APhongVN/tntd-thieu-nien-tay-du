#!/usr/bin/env python3
"""A4 audit (Prompt 2) — recompute the Wukong ultimate particle-call budget from source.

This expands the REAL loop counts of every Fx helper called on the Tôn Ngộ Không slot-4
ultimate path (SkillEngine.nova + WukongUltimateVfx.cast/impact) at Fx.quality = 2
(dens = 1.0, so Fx.n(base) == base). It is a SOURCE COUNT, not a TPS/FPS measurement.
"""
from __future__ import annotations

import re
from pathlib import Path

ROOT = Path(r"C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\PROJECTS\ThieuNienTayDu\src\main\java\A_TNTD\rpg")
DENS = 1.0  # Fx.quality == 2


def n(base: int) -> int:
    return max(1, round(base * DENS))


def ring_calls(points: int) -> int:
    return points                      # one p() per point


def waves_calls(points: int, ticks: int) -> int:
    """Fx.waves: per tick t=1..ticks, pts = max(8, int(points*(0.4+0.6*t/ticks)))."""
    total = 0
    for t in range(1, ticks + 1):
        pts = max(8, int(points * (0.4 + 0.6 * t / ticks)))
        total += pts
    return total


def implode_calls(points: int, ticks: int) -> int:
    """Fx.implode: per tick, pts = max(4, points // max(2, ticks//2))."""
    per = max(4, points // max(2, ticks // 2))
    return per * ticks


def star3d_calls(r: float, layers: int) -> int:
    """Fx.star3D: layers * 5 * (steps+1), steps = max(6, int(r*4))."""
    steps = max(6, int(r * 4))
    return layers * 5 * (steps + 1)


def main() -> int:
    # ---- shared NOVA cascade (SkillEngine.nova, runs for EVERY NOVA, signature or not)
    shared = {
        "Fx.sphere(26)": n(26),
        "Fx.waves(main, pts=44, ticks=9)": waves_calls(n(44), 9),
        "Fx.waves(trail, pts=30, ticks=9)": waves_calls(n(30), 9),
        "Fx.waves(accent, pts=22, ticks=8)": waves_calls(n(22), 8),
        "Fx.shoot(48)": n(48),
        "Fx.column(18)": n(18),
        "Fx.p(EXPLOSION, 1)": 1,
        "Fx.dome(60)": n(60),
        "Fx.shatter(18)": n(18),
        "Fx.implode(pts=18, ticks=5)": implode_calls(n(18), 5),
        "Fx.residualAura(30)": n(30),
    }
    # ---- generic ultimate EXTRAS, skipped only when the signature owns the stage
    r_ult = 36                     # Balance.ultRadius(12) = 12 * 3
    generic = {
        "Fx.star3D(r=21.6, layers=3)": star3d_calls(r_ult * 0.6, 3),
        "Fx.p(EXPLOSION_EMITTER, 1)": 1,
        "Fx.helix(pts=60)": n(60),
    }
    # ---- signature pilot (WukongUltimateVfx.cast + impact)
    signature = {
        "cast Fx.ring(2.0, 24)": ring_calls(n(24)),
        "cast Fx.helix(0.9, 2.3, 2.0, 20)": n(20),
        "impact Fx.ring(8.0, 28)": ring_calls(n(28)),
        "impact Fx.crossBurst(len=4.5, pts=8)": n(8) * 6,   # 4 diagonals + up/down per step
    }

    s_shared, s_generic, s_sig = sum(shared.values()), sum(generic.values()), sum(signature.values())
    print("=== shared NOVA cascade (always runs) ===")
    for k, v in shared.items():
        print(f"  {k:38s} {v:5d}")
    print(f"  {'TOTAL':38s} {s_shared:5d}")
    print("\n=== generic ultimate extras (SKIPPED for the signature pilot) ===")
    for k, v in generic.items():
        print(f"  {k:38s} {v:5d}")
    print(f"  {'TOTAL':38s} {s_generic:5d}")
    print("\n=== signature pilot (cast + impact) ===")
    for k, v in signature.items():
        print(f"  {k:38s} {v:5d}")
    print(f"  {'TOTAL':38s} {s_sig:5d}")
    print()
    print(f"particle calls per cast WITH the signature:    {s_shared + s_sig}")
    print(f"particle calls per cast WITHOUT it (generic):  {s_shared + s_generic}")
    print(f"reduction: {(s_shared + s_sig) / (s_shared + s_generic):.1%} of the generic total")
    print(f"signature share of the remaining calls: {s_sig / (s_shared + s_sig):.2%}")
    print()
    # lightning bolts are entities, not particles: report them separately
    bolts = max(4, int(r_ult * 0.8))
    print(f"cosmetic lightning entities per cast (s.lightning, pre-existing): {bolts}")
    print("NOTE: source call counts only — NOT a TPS/FPS measurement.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
