# -*- coding: utf-8 -*-
import json
from pathlib import Path

data = json.loads(Path(r"C:\MVP\md\spell-skill-battle-manifest.json").read_text(encoding="utf-8"))
skills = [i for i in data if i.get("kind") == "skill" and i.get("hero_num") in (3, 4)]
out = []
for n, item in enumerate(skills, 1):
    dest = Path(item["dest"])
    rec = {
        "n": n,
        "hero_num": item["hero_num"],
        "file": item["file"],
        "dest": item["dest"],
        "portrait": item["portrait"],
        "hero_name": item.get("hero_name"),
        "prompt": item["prompt"],
        "dest_exists": dest.exists(),
        "portrait_exists": Path(item["portrait"]).exists(),
    }
    out.append(rec)
Path(r"C:\MVP\md\_tmp_h34_skills.json").write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")
print("wrote", len(out))
