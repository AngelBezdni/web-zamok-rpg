# -*- coding: utf-8 -*-
import json
from pathlib import Path

from PIL import Image

with open(r"C:\MVP\md\spell-skill-battle-manifest.json", encoding="utf-8") as f:
    data = json.load(f)

items = [x for x in data if x.get("hero_num") in (9, 10) and x.get("kind") == "skill"]
out = Path(r"C:\MVP\md\_tmp_skills_9_10.json")
out.write_text(json.dumps(items, ensure_ascii=False, indent=2), encoding="utf-8")
print("count", len(items))
print("heroes", [x.get("hero_num") for x in items])
for i, x in enumerate(items, 1):
    dest = Path(x.get("dest", ""))
    exists = dest.exists()
    size = dest.stat().st_size if exists else 0
    skip = False
    wh = ""
    if exists and size > 20 * 1024:
        try:
            raw = dest.read_bytes()[:8]
            im = Image.open(dest)
            wh = f"{im.size[0]}x{im.size[1]} magic={raw.hex()}"
            if im.size == (750, 1050) and raw == b"\x89PNG\r\n\x1a\n":
                skip = True
        except Exception as e:
            wh = str(e)
    print(
        f"{i}|hero={x.get('hero_num')}|file={x.get('file')}|dest={x.get('dest')}|"
        f"portrait={x.get('portrait')}|exists={exists}|size={size}|wh={wh}|skip={skip}"
    )
    print(f"  portrait_exists={Path(x.get('portrait','')).exists()}")
    print(f"  prompt={x.get('prompt','')[:300]}")
