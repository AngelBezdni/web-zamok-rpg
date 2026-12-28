# -*- coding: utf-8 -*-
import json
import sys
from pathlib import Path

print("python ok", sys.executable, sys.version, flush=True)

p = Path(r"C:\MVP\md\spell-skill-battle-manifest.json")
data = json.loads(p.read_text(encoding="utf-8"))
spells = [x for x in data if x.get("kind") == "spell"]
print("total", len(data), "spells", len(spells), flush=True)
for i, s in enumerate(spells):
    dest = Path(s["dest"])
    exists = dest.exists()
    size = dest.stat().st_size if exists else 0
    dims = None
    magic = None
    if exists:
        magic = dest.read_bytes()[:8].hex()
        try:
            import struct
            data_b = dest.read_bytes()
            if data_b[:8] == b"\x89PNG\r\n\x1a\n" and len(data_b) >= 24:
                w, h = struct.unpack(">II", data_b[16:24])
                dims = (w, h)
        except Exception as e:
            dims = str(e)
    print(f"{i}|file={s.get('file')}|dest={s['dest']}|exists={exists}|size={size}|dims={dims}|magic={magic}", flush=True)

assets = Path(r"C:\Users\servo\.grok\agent-host-daemon\projects\C-MVP\assets")
print("assets exists", assets.exists(), flush=True)
if assets.exists():
    files = sorted(assets.iterdir(), key=lambda x: x.stat().st_mtime, reverse=True)
    print("asset count", len(files), flush=True)
    for f in files[:40]:
        print("asset", f.name, f.stat().st_size, flush=True)

spells_dir = Path(r"C:\MVP\rpg-site\card-images\spells")
print("spells_dir exists", spells_dir.exists(), flush=True)
if spells_dir.exists():
    for f in sorted(spells_dir.glob("*")):
        print("existing", f.name, f.stat().st_size, flush=True)
