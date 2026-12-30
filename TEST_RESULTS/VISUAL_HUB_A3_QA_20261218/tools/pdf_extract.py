#!/usr/bin/env python3
"""Extract design guidance text from the downloaded Minecraft Education PDFs."""
from __future__ import annotations

import re
import sys
from pathlib import Path

import fitz


def clean(text: str) -> str:
    return re.sub(r"\s+", " ", text).strip()


def main() -> int:
    path = Path(sys.argv[1])
    patterns = sys.argv[2:]
    doc = fitz.open(path)
    print(f"# {path.name}: {doc.page_count} pages")
    for i, page in enumerate(doc):
        text = clean(page.get_text())
        low = text.lower()
        for pat in patterns:
            if pat.lower() in low:
                print(f"--- page {i + 1} [{pat}] ---")
                print(text[:1400])
                break
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
