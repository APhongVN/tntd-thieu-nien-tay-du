#!/usr/bin/env python3
"""A3 acceptance probe: checks each A3 change against real baked blocks."""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from region_probe import RegionWorld

AIR = ("minecraft:air", "minecraft:cave_air", "minecraft:void_air")


def s(n: str) -> str:
    return n.replace("minecraft:", "")[:14]


def nibble(arr, index):
    b = int(arr[index >> 1]) & 0xFF
    return (b >> 4) if index & 1 else (b & 0x0F)


def main() -> int:
    w = RegionWorld(Path(sys.argv[1]))
    cy = int(sys.argv[2])

    print("A1. Spawn pad (0, cz+4):")
    for dz in (-1, 0, 1):
        row = [s(w.get_block(dx, cy, 4 + dz)[0]) for dx in (-1, 0, 1)]
        print(f"    z={4 + dz}: {row}")
    print("    spawn cell (0,cy+1,4):", w.get_block(0, cy + 1, 4)[0])

    print("A2. Race pad centres visible at cy+1 (must be AIR) and mineral at cy:")
    for row_ in range(2):
        for col in range(4):
            px, pz = -12 + col * 8, 8 + row_ * 5
            print(f"    pad({px:>3},{pz:>3}) cy={s(w.get_block(px, cy, pz)[0]):<15} "
                  f"cy+1={s(w.get_block(px, cy + 1, pz)[0])} "
                  f"corner(px+1,cy+1,pz+1)={s(w.get_block(px + 1, cy + 1, pz + 1)[0])}")

    print("A3. Lane-mouth bollards (quartz pillar + lantern):")
    for label, cells in [
        ("north", [(w2, -14) for w2 in (-2, 2)]),
        ("east", [(14, w2) for w2 in (-2, 2)]),
        ("south", [(w2, 14) for w2 in (-2, 2)]),
        ("west", [(-14, w2) for w2 in (-2, 2)]),
    ]:
        for (x, z) in cells:
            col = [(dy, s(w.get_block(x, cy + dy, z)[0])) for dy in (1, 2, 3, 4)]
            print(f"    {label} ({x:>3},{z:>3}): {col}")

    print("A4. Tower outer-face lanterns (dy=11):")
    for px in (-9, 9):
        cells = [(px - 2, 0), (px + 2, 0), (px, -2), (px, 2)]
        print(f"    tower x={px:>3}: "
              f"{[(c, s(w.get_block(c[0], cy + 11, c[1])[0])) for c in cells]}")

    print("A5. Diagonal lane end and SE corner (must be clear):")
    for t in range(9, 15):
        print(f"    t={t:>2} (t,t) cy={s(w.get_block(t, cy, t)[0]):<15} "
              f"cy+1={s(w.get_block(t, cy + 1, t)[0])}")

    print("A6. Realm gateway openings (cy+1..cy+5 at portal axis):")
    for name, dx, dz in [("thienDinh", 0, -19), ("linhSon", 19, 0), ("longCung", 0, 19),
                         ("diaPhu", -19, 0)]:
        col = [s(w.get_block(dx, cy + h, dz)[0]) for h in range(1, 7)]
        print(f"    {name:>9} ({dx:>3},{dz:>3}): {col}")
    print("    yeuVuc (19,19):",
          [s(w.get_block(19, cy + h, 19)[0]) for h in range(1, 7)])

    print("A7. Block light histogram (walkable plaza cells, x,z in -16..16):")
    sec_cache = {}

    def light_at(x, y, z):
        key = (x >> 4, y >> 4, z >> 4)
        if key not in sec_cache:
            chunk = w._load_chunk(x >> 4, z >> 4)
            found = None
            if chunk is not None:
                for sec in chunk["sections"]:
                    if int(sec["Y"]) == (y >> 4):
                        found = sec
                        break
            sec_cache[key] = found
        sec = sec_cache[key]
        if sec is None or "BlockLight" not in sec:
            return None
        idx = ((y & 15) << 8) | ((z & 15) << 4) | (x & 15)
        return nibble(sec["BlockLight"], idx)

    hist = {}
    zero = []
    for x in range(-16, 17):
        for z in range(-16, 17):
            if (w.get_block(x, cy + 1, z)[0] in AIR and w.get_block(x, cy + 2, z)[0] in AIR
                    and w.get_block(x, cy, z)[0] not in AIR):
                lv = light_at(x, cy + 1, z)
                if lv is not None:
                    hist[lv] = hist.get(lv, 0) + 1
                    if lv == 0:
                        zero.append((x, z))
    print("    histogram:", dict(sorted(hist.items())))
    print("    light==0 cells:", len(zero), zero[:20])
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
