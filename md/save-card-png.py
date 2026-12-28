# -*- coding: utf-8 -*-
"""Convert a generated image into a 750x1050 PNG playing card."""
import sys
from pathlib import Path

from PIL import Image

TARGET_W, TARGET_H = 750, 1050
TARGET_RATIO = TARGET_W / TARGET_H


def main():
    if len(sys.argv) != 3:
        raise SystemExit("usage: save-card-png.py <src> <dest>")
    src = Path(sys.argv[1])
    dest = Path(sys.argv[2])
    dest.parent.mkdir(parents=True, exist_ok=True)
    img = Image.open(src).convert("RGB")
    w, h = img.size
    ratio = w / h
    if abs(ratio - TARGET_RATIO) > 0.01:
        if ratio > TARGET_RATIO:
            new_w = int(round(h * TARGET_RATIO))
            left = max(0, (w - new_w) // 2)
            img = img.crop((left, 0, left + new_w, h))
        else:
            new_h = int(round(w / TARGET_RATIO))
            top = max(0, (h - new_h) // 2)
            img = img.crop((0, top, w, top + new_h))
    img = img.resize((TARGET_W, TARGET_H), Image.Resampling.LANCZOS)
    img.save(dest, "PNG", optimize=True)
    print(f"saved {dest} {dest.stat().st_size}")


if __name__ == "__main__":
    main()
