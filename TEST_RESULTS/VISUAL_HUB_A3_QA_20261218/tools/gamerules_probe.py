#!/usr/bin/env python3
"""Read game rules from level.dat (read-only)."""
from __future__ import annotations

import gzip
import io
import sys
from pathlib import Path

import nbtlib


def main() -> int:
    with open(Path(sys.argv[1]) / "level.dat", "rb") as fh:
        data = nbtlib.File.parse(io.BytesIO(gzip.decompress(fh.read())))
    d = data["Data"]
    print("GameRules present:", "GameRules" in d)
    if "GameRules" in d:
        for k, v in sorted(d["GameRules"].items()):
            print(f"  {k} = {v}")
    print("DataPacks:", {k: [str(x) for x in v] for k, v in d.get("DataPacks", {}).items()})
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
