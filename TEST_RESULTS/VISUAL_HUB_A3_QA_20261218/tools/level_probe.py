#!/usr/bin/env python3
"""Read-only level.dat probe: prints spawn point and data pack settings."""
from __future__ import annotations

import sys
from pathlib import Path

import nbtlib


def main() -> int:
    level = Path(sys.argv[1]) / "level.dat"
    with open(level, "rb") as fh:
        raw = fh.read()
    import gzip
    import io
    data = nbtlib.File.parse(io.BytesIO(gzip.decompress(raw)))
    d = data["Data"]
    print("DataVersion:", d.get("DataVersion"))
    print("LevelName:", d.get("LevelName"))
    print("SpawnX:", d.get("SpawnX"), "SpawnY:", d.get("SpawnY"), "SpawnZ:", d.get("SpawnZ"))
    print("SpawnAngle:", d.get("SpawnAngle"))
    print("Difficulty:", d.get("Difficulty"))
    print("allowCommands:", d.get("allowCommands"))
    print("GameType:", d.get("GameType"))
    if "spawn" in d:
        print("spawn compound:", {k: str(v) for k, v in d["spawn"].items()})
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
