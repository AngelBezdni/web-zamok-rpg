# -*- coding: utf-8 -*-
"""Remove a near-uniform studio background and save a 1050px-tall RGBA sprite."""
import sys
from collections import deque
from pathlib import Path

from PIL import Image

TARGET_H = 1050
TOLERANCE = 38


def color_dist(a, b):
    return abs(a[0] - b[0]) + abs(a[1] - b[1]) + abs(a[2] - b[2])


def sample_bg(px, w, h):
    samples = [
        px[0, 0],
        px[w - 1, 0],
        px[0, h - 1],
        px[w - 1, h - 1],
        px[w // 2, 0],
        px[w // 2, h - 1],
        px[0, h // 2],
        px[w - 1, h // 2],
    ]
    rs = sorted(s[0] for s in samples)
    gs = sorted(s[1] for s in samples)
    bs = sorted(s[2] for s in samples)
    mid = len(samples) // 2
    return (rs[mid], gs[mid], bs[mid])


def remove_background(img):
    rgba = img.convert("RGBA")
    w, h = rgba.size
    px = rgba.load()
    bg = sample_bg(px, w, h)
    visited = bytearray(w * h)
    q = deque()

    def try_push(x, y):
        idx = y * w + x
        if visited[idx]:
            return
        r, g, b, a = px[x, y]
        if color_dist((r, g, b), bg) <= TOLERANCE * 3:
            visited[idx] = 1
            q.append((x, y))
        else:
            visited[idx] = 1

    for x in range(w):
        try_push(x, 0)
        try_push(x, h - 1)
    for y in range(h):
        try_push(0, y)
        try_push(w - 1, y)

    while q:
        x, y = q.popleft()
        px[x, y] = (0, 0, 0, 0)
        for nx, ny in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)):
            if 0 <= nx < w and 0 <= ny < h:
                idx = ny * w + nx
                if visited[idx]:
                    continue
                r, g, b, a = px[nx, ny]
                visited[idx] = 1
                if color_dist((r, g, b), bg) <= TOLERANCE * 3:
                    q.append((nx, ny))
    return rgba


def crop_alpha(img, pad=12):
    bbox = img.getbbox()
    if not bbox:
        return img
    l, t, r, b = bbox
    l = max(0, l - pad)
    t = max(0, t - pad)
    r = min(img.width, r + pad)
    b = min(img.height, b + pad)
    return img.crop((l, t, r, b))


def main():
    if len(sys.argv) != 3:
        raise SystemExit("usage: save-sprite-png.py <src> <dest>")
    src = Path(sys.argv[1])
    dest = Path(sys.argv[2])
    dest.parent.mkdir(parents=True, exist_ok=True)
    img = remove_background(Image.open(src))
    img = crop_alpha(img)
    if img.height != TARGET_H:
        new_w = max(1, int(round(img.width * (TARGET_H / img.height))))
        img = img.resize((new_w, TARGET_H), Image.Resampling.LANCZOS)
    img.save(dest, "PNG")
    print(f"saved {dest} {dest.stat().st_size} {img.size[0]}x{img.size[1]}")


if __name__ == "__main__":
    main()
