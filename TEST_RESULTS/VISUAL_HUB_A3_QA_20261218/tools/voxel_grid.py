#!/usr/bin/env python3
"""Voxel grid + DDA raycast renderer for the TNTD Visual Hub QA (read-only).

Renders REAL saved block data so the hub can be inspected visually without a
GUI Minecraft session. OFFLINE block-data render, NOT an in-game screenshot.
"""
from __future__ import annotations

import math
import sys
from pathlib import Path

import numpy as np

sys.path.insert(0, str(Path(__file__).resolve().parent))
from region_probe import RegionWorld

AIR = ("minecraft:air", "minecraft:cave_air", "minecraft:void_air")

COLORS = {
    "quartz_block": (235, 229, 222), "quartz_bricks": (231, 225, 216),
    "quartz_pillar": (238, 232, 225), "quartz_stairs": (234, 228, 219),
    "calcite": (223, 224, 220), "gold_block": (246, 208, 62),
    "polished_andesite": (132, 134, 133), "andesite": (136, 136, 136),
    "stone_bricks": (122, 122, 122), "stone": (125, 125, 125),
    "sea_lantern": (172, 208, 196), "lantern": (243, 178, 90),
    "beacon": (120, 220, 230), "amethyst_block": (134, 94, 196),
    "prismarine_bricks": (99, 156, 140), "blackstone": (42, 36, 44),
    "nether_bricks": (46, 22, 28), "redstone_block": (170, 25, 15),
    "magma_block": (150, 60, 20), "iron_block": (205, 205, 205),
    "lapis_block": (30, 70, 180), "emerald_block": (40, 190, 90),
    "diamond_block": (100, 220, 215), "obsidian": (20, 18, 30),
    "bookshelf": (160, 120, 70), "crafting_table": (140, 100, 60),
    "barrel": (120, 90, 55), "lectern": (150, 110, 70),
    "smithing_table": (90, 80, 80), "oak_fence": (160, 130, 80),
    "dirt": (134, 96, 67), "water": (60, 90, 190),
    "grass_block": (90, 140, 60), "deepslate_tiles": (62, 62, 68),
    "oak_leaves": (60, 110, 45), "short_grass": (110, 160, 80),
}
DEFAULT = (110, 110, 110)


class Grid:
    def __init__(self, world: RegionWorld, x0, x1, y0, y1, z0, z1):
        self.x0, self.y0, self.z0 = x0, y0, z0
        self.nx, self.ny, self.nz = x1 - x0 + 1, y1 - y0 + 1, z1 - z0 + 1
        self.ids = np.zeros((self.nx, self.ny, self.nz), dtype=np.int16)
        self.names = ["air"]
        self.facing: dict[int, str] = {}
        self.rgb = np.zeros((1, 3), dtype=np.float32)
        index = {"air": 0}
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                for y in range(y0, y1 + 1):
                    name, props = world.get_block(x, y, z)
                    if name in AIR:
                        continue
                    short = name.replace("minecraft:", "")
                    if short not in index:
                        index[short] = len(self.names)
                        self.names.append(short)
                        self.rgb = np.vstack([self.rgb, np.array(
                            COLORS.get(short, DEFAULT), dtype=np.float32)])
                    bid = index[short]
                    if "facing" in props:
                        self.facing[bid] = props["facing"]
                    self.ids[x - x0, y - y0, z - z0] = bid
