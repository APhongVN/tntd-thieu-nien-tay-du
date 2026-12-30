#!/usr/bin/env python3
"""Fail-closed resource-pack validator for TNTD (Paper 1.21.11 / pack_format 75).

Usage:
    python SCRIPTS/validate_pack.py [--pack path/to/tntd_resourcepack.zip]

If --pack is omitted, checks TNTD_PACK_ZIP or repository-relative build candidates.
A missing/invalid pack always exits non-zero so CI cannot pass without an artifact.
"""
from __future__ import annotations

import argparse
import json
import os
import sys
import zipfile
from pathlib import Path


def find_pack(repo_root: Path, explicit: str | None) -> Path | None:
    if explicit:
        return Path(explicit)
    env_path = os.environ.get("TNTD_PACK_ZIP")
    if env_path:
        return Path(env_path)
    candidates = [
        repo_root / "PROJECTS" / "PhongOps" / "build" / "resourcepack" / "tntd_resourcepack.zip",
        repo_root / "STAGING" / "P27_TEST_READY" / "plugins" / "PhongOps" / "resourcepack" / "tntd_resourcepack.zip",
    ]
    return next((p for p in candidates if p.is_file()), candidates[0])


def validate(path: Path) -> list[str]:
    if not path.is_file():
        return [f"missing pack zip: {path}"]
    errs: list[str] = []
    try:
        with zipfile.ZipFile(path) as z:
            bad = z.testzip()
            if bad is not None:
                errs.append(f"corrupt zip entry: {bad}")
            names = z.namelist()
            if len(names) != len(set(names)):
                errs.append("duplicate zip entries")
            for n in names:
                p = Path(n)
                if p.is_absolute() or ".." in p.parts:
                    errs.append(f"unsafe entry path: {n}")
            if "pack.mcmeta" not in names:
                errs.append("missing pack.mcmeta")
            else:
                meta = json.loads(z.read("pack.mcmeta").decode("utf-8-sig"))
                pack = meta.get("pack", {})
                if pack.get("pack_format") != 75:
                    errs.append("pack_format != 75")
                if pack.get("min_format") != [75, 0]:
                    errs.append("min_format != [75,0]")
                if pack.get("max_format") != [75, 255]:
                    errs.append("max_format != [75,255]")
            for n in names:
                if n.startswith("assets/minecraft/"):
                    errs.append("overrides vanilla: " + n)
                if n.endswith(".json"):
                    try:
                        json.loads(z.read(n).decode("utf-8-sig"))
                    except Exception as exc:
                        errs.append(f"invalid json {n}: {exc}")
            if not any(n.startswith("assets/tntd/") for n in names):
                errs.append("no assets/tntd entries")
            if not any(n.startswith("assets/tntd/items/") and n.endswith(".json") for n in names):
                errs.append("no assets/tntd item definitions")
    except (OSError, zipfile.BadZipFile, UnicodeDecodeError, json.JSONDecodeError) as exc:
        errs.append(f"cannot read pack: {exc}")
    return errs


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--pack", help="path to resource pack zip")
    parser.add_argument("--repo-root", default=str(Path(__file__).resolve().parent.parent))
    args = parser.parse_args()
    path = find_pack(Path(args.repo_root).resolve(), args.pack)
    errs = validate(path)
    if errs:
        print("FAIL validate_pack:", errs)
        return 1
    with zipfile.ZipFile(path) as z:
        count = len(z.namelist())
    print(f"PASS validate_pack: {count} entries, pack_format 75, namespace tntd, 0 vanilla override ({path})")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
