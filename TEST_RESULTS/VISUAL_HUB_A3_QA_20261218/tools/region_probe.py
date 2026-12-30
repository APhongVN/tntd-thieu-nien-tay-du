#!/usr/bin/env python3
"""Read-only Minecraft (1.21.x, Anvil) region probe used for Visual Hub QA.

Loads a single chunk out of a region file and exposes block lookups so the hub
geometry can be checked against REAL saved block data instead of assumptions.
Never writes to the world directory.
"""
from __future__ import annotations

import math
import sys
import zlib
from pathlib import Path

import nbtlib


class RegionWorld:
    def __init__(self, world_dir: Path):
        self.world_dir = Path(world_dir)
        self.region_dir = self.world_dir / "region"
        self._chunks: dict[tuple[int, int], object] = {}

    @staticmethod
    def _chunk_coords(x: int, z: int) -> tuple[int, int, int, int]:
        cx, cz = x >> 4, z >> 4
        lx, lz = x & 15, z & 15
        return cx, cz, lx, lz

    def _load_chunk(self, cx: int, cz: int):
        key = (cx, cz)
        if key in self._chunks:
            return self._chunks[key]
        rx, rz = cx >> 5, cz >> 5
        path = self.region_dir / f"r.{rx}.{rz}.mca"
        chunk = None
        if path.exists():
            with open(path, "rb") as fh:
                header = fh.read(4096)
                idx = (cx & 31) + (cz & 31) * 32
                entry = header[idx * 4: idx * 4 + 4]
                offset = int.from_bytes(entry[:3], "big")
                count = entry[3]
                if offset and count:
                    fh.seek(offset * 4096)
                    raw = fh.read(5)
                    if len(raw) == 5:
                        length = int.from_bytes(raw[:4], "big")
                        comp = raw[4]
                        body = fh.read(length - 1)
                        if comp == 2:
                            body = zlib.decompress(body)
                        elif comp == 1:
                            import gzip
                            body = gzip.decompress(body)
                        elif comp == 4:
                            raise RuntimeError("lz4 chunk compression not supported")
                        import io
                        chunk = nbtlib.File.parse(io.BytesIO(body))
        self._chunks[key] = chunk
        return chunk

    def get_block(self, x: int, y: int, z: int) -> tuple[str, dict]:
        cx, cz, lx, lz = self._chunk_coords(x, z)
        chunk = self._load_chunk(cx, cz)
        if chunk is None:
            return ("<no chunk>", {})
        sections = chunk.get("sections")
        if sections is None:
            return ("<no sections>", {})
        for sec in sections:
            if int(sec.get("Y", 999)) != y >> 4:
                continue
            states = sec.get("block_states")
            if states is None:
                return ("minecraft:air", {})
            palette = list(states.get("palette", []))
            data = states.get("data")
            if data is None or len(palette) == 1:
                entry = palette[0]
            else:
                bits = max(4, math.ceil(math.log2(len(palette))))
                per_long = 64 // bits
                mask = (1 << bits) - 1
                index = (((y & 15) << 8) | (lz << 4) | lx)
                long_index = index // per_long
                shift = (index % per_long) * bits
                word = int(data[long_index]) & 0xFFFFFFFFFFFFFFFF
                entry = palette[(word >> shift) & mask]
            name = str(entry.get("Name"))
            props = {str(k): str(v) for k, v in entry.get("Properties", {}).items()}
            return (name, props)
        return ("minecraft:air", {})

    def top_solid(self, x: int, z: int, y_min: int = 60, y_max: int = 200) -> int:
        for y in range(y_max, y_min - 1, -1):
            name, _ = self.get_block(x, y, z)
            if name not in ("minecraft:air", "minecraft:cave_air", "minecraft:void_air"):
                return y
        return y_min - 1


if __name__ == "__main__":
    world = RegionWorld(Path(sys.argv[1]))
    x, z = int(sys.argv[2]), int(sys.argv[3])
    y0, y1 = int(sys.argv[4]), int(sys.argv[5])
    for y in range(y1, y0 - 1, -1):
        name, props = world.get_block(x, y, z)
        if name not in ("minecraft:air", "minecraft:cave_air"):
            print(f"y={y} {name} {props}")
