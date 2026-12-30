#!/usr/bin/env python3
"""VFX budget audit for Wukong ultimate (read-only arithmetic from source constants).

Counts spawnParticles() CALLS (each call = 1 particle packet to each tracking
client) for the generic nova() cascade plus the signature pilot, using the
same formulas as Fx.java at Fx.quality=2 (dens=1.0, so Fx.n(x)=x).
"""
from __future__ import annotations

QUALITY = 2
DENS = {1: 0.5, 2: 1.0, 3: 1.6}[QUALITY]


def n(base: int) -> int:
    return max(1, round(base * DENS))


def ring_emits(points: int) -> int:
    # Fx.ring -> one Fx.p(...) per point
    return points


def waves_emits(max_r: float, ticks: int, points: int) -> int:
    total = 0
    for t in range(1, ticks + 1):
        pts = max(8, int(points * (0.4 + 0.6 * t / ticks)))
        total += ring_emits(pts)
    return total


def implode_emits(start_r: float, ticks: int, points: int) -> int:
    pts = max(4, points // max(2, ticks // 2))
    return pts * ticks


def star3d_emits(r: float, layers: int) -> int:
    steps = max(6, int(r * 4))
    return layers * 5 * (steps + 1)


def nova_emits(radius: float, ult: bool) -> dict:
    out = {}
    out["sphere"] = ring_emits(n(26))
    out["waves_main"] = waves_emits(radius, 9, n(44))
    out["waves_trail"] = waves_emits(radius * 0.85, 9, n(30))
    out["waves_accent"] = waves_emits(radius * 0.65, 8, n(22))
    out["shoot"] = n(48)
    out["column"] = n(18)
    out["explosion"] = 1
    out["dome"] = n(60)
    out["shatter"] = n(18)
    out["implode"] = implode_emits(radius * 1.3, 5, n(18))
    out["residual"] = n(30)
    if ult:
        out["star3d"] = star3d_emits(radius * 0.6, 3)
        out["explosion_emitter"] = 1
        out["helix"] = n(60)
        out["bolts"] = max(4, int(radius * 0.8))
    return out


def pilot_emits() -> dict:
    return {"ring": ring_emits(n(24)), "helix": ring_emits(n(20)), "displays": 29}


def main() -> int:
    base_radius = 12.0     # SkillBook: Đại Náo Thiên Cung .area(12, 0)
    ult_mul = 3.0          # Balance.ULT_RADIUS_MUL
    r = base_radius * ult_mul
    nova = nova_emits(r, True)
    pilot = pilot_emits()
    total_nova = sum(v for k, v in nova.items() if k != "bolts")
    total_pilot = sum(v for k, v in pilot.items() if k != "displays")
    print(f"Wukong ult: base radius {base_radius} x {ult_mul} = {r}")
    print("nova() generic emits per cast:")
    for k, v in nova.items():
        print(f"   {k:>20}: {v}")
    print(f"   {'TOTAL emits':>20}: {total_nova}")
    print(f"   {'lightning bolts':>20}: {nova['bolts']}")
    print(f"signature pilot emits per cast: {pilot} (sum {total_pilot})")
    print()
    print(f"signature share of particle emits: {100.0 * total_pilot / (total_pilot + total_nova):.2f}%")
    print(f"star3d share of the generic cascade: {100.0 * nova['star3d'] / total_nova:.1f}%")
    print()
    print("star3d emits vs radius (ult radius = base*3):")
    for base in (7, 8, 9, 10, 12, 13, 16):
        rr = base * ult_mul
        print(f"   base {base:>2} -> r={rr:>5}  star3d={star3d_emits(rr * 0.6, 3):>5}  bolts={max(4, int(rr * 0.8)):>3}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
