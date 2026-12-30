#!/usr/bin/env python3
"""Render offline evidence images of the hub from REAL saved block data."""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parent))
from region_probe import RegionWorld
from voxel_grid import AIR, COLORS, DEFAULT, Grid
from voxel_ray import raycast


def cross_section(world: RegionWorld, out: Path, plane: str, at: int, lo: int, hi: int,
                  y0: int, y1: int, scale: int = 20):
    span = hi - lo + 1
    width = span * scale
    height = (y1 - y0 + 1) * scale
    pad = 34
    img = Image.new("RGB", (width + pad, height + 16), (16, 16, 20))
    d = ImageDraw.Draw(img)
    for i in range(span):
        for j in range(y1 - y0 + 1):
            y = y1 - j
            coord = lo + i
            x, z = (at, coord) if plane == "x" else (coord, at)
            name, props = world.get_block(x, y, z)
            short = name.replace("minecraft:", "")
            if short in ("air", "cave_air", "void_air"):
                continue
            px, py = pad + i * scale, j * scale
            d.rectangle([px, py, px + scale - 1, py + scale - 1],
                        fill=COLORS.get(short, DEFAULT), outline=(20, 20, 24))
            if short == "quartz_stairs":
                face = props.get("facing", "north")
                cx, cy = px + scale // 2, py + scale // 2
                if face == "north":
                    d.polygon([(cx, py + 2), (px + 3, py + scale - 3),
                               (px + scale - 3, py + scale - 3)], fill=(190, 40, 40))
                elif face == "south":
                    d.polygon([(cx, py + scale - 2), (px + 3, py + 3),
                               (px + scale - 3, py + 3)], fill=(40, 90, 220))
                elif face == "east":
                    d.polygon([(px + scale - 2, cy), (px + 3, py + 3),
                               (px + 3, py + scale - 3)], fill=(40, 170, 70))
                else:
                    d.polygon([(px + 2, cy), (px + scale - 3, py + 3),
                               (px + scale - 3, py + scale - 3)], fill=(220, 190, 40))
            d.text((px + 2, py + 4), short[:3].upper(), fill=(25, 25, 25))
    for j in range(y1 - y0 + 1):
        d.text((2, j * scale + 4), str(y1 - j), fill=(190, 190, 190))
    label = f"{plane}={at}"
    d.text((4, height + 2), label, fill=(200, 200, 200))
    img.save(out)
    return out


VIEWS = [
    ("01_arrival_south", (0.5, 2.6, 13.5), (0.5, 7.5, -1.0), 760, 460),
    ("02_gate_eave_closeup", (0.5, 11.6, 8.0), (0.5, 11.4, -1.0), 760, 460),
    ("03_plaza_oblique_sw", (-14.5, 12.0, 14.5), (0.5, 6.5, 0.5), 760, 460),
    ("04_aerial_plaza", (0.5, 27.0, 18.0), (0.5, 5.0, 0.5), 760, 560),
    ("05_east_lane_to_portal", (10.5, 2.6, 0.5), (22.0, 4.0, 0.5), 760, 460),
    ("06_se_diagonal_lane", (8.5, 2.6, 8.5), (18.0, 3.0, 18.0), 760, 460),
    ("07_tower_cap", (4.5, 14.6, 7.5), (9.0, 12.6, 0.0), 760, 460),
    ("08_south_lane_portal", (0.5, 2.6, 10.5), (0.5, 3.4, 22.0), 760, 460),
    ("09_entry_from_road_north", (0.5, 3.0, -12.5), (0.5, 6.0, 1.0), 760, 460),
]


def main() -> int:
    world_dir = Path(sys.argv[1])
    cy = int(sys.argv[2])
    outdir = Path(sys.argv[3])
    tag = sys.argv[4] if len(sys.argv) > 4 else "hub"
    outdir.mkdir(parents=True, exist_ok=True)
    world = RegionWorld(world_dir)
    grid = Grid(world, -24, 24, cy - 4, cy + 18, -24, 24)

    for name, eye, target, w, h in VIEWS:
        e = (eye[0], cy + eye[1], eye[2])
        t = (target[0], cy + target[1], target[2])
        img = raycast(grid, e, t, w, h)
        Image.fromarray(img).save(outdir / f"{tag}_{name}.png")

    cross_section(world, outdir / f"{tag}_xsec_gate_x0.png", "x", 0, -8, 8, cy + 9, cy + 15)
    cross_section(world, outdir / f"{tag}_xsec_eave_z-2.png", "z", -2, -7, 7, cy + 10, cy + 15)
    cross_section(world, outdir / f"{tag}_xsec_tower_x9.png", "x", 9, -3, 3, cy + 9, cy + 16)
    print("grid blocks:", int((grid.ids != 0).sum()))
    print("images written:", outdir)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
