# -*- coding: utf-8 -*-
import sys
from pathlib import Path

from PIL import Image

dest = Path(sys.argv[1])
if not dest.exists():
    print("FAIL missing")
    raise SystemExit(1)
raw = dest.read_bytes()
size = dest.stat().st_size
magic_ok = raw[:8] == b"\x89PNG\r\n\x1a\n"
im = Image.open(dest)
ok = magic_ok and size > 20 * 1024 and im.size == (750, 1050)
print(f"exists=True size={size} magic={magic_ok} wh={im.size[0]}x{im.size[1]} ok={ok}")
raise SystemExit(0 if ok else 1)
