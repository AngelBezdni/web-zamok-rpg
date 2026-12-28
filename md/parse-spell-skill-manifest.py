# -*- coding: utf-8 -*-
import json
import re
from pathlib import Path

md_path = Path(r"C:\MVP\md\karty-zaklinaniya-i-navyki-prompty.md")
out_path = Path(r"C:\MVP\md\spell-skill-battle-manifest.json")
md = md_path.read_text(encoding="utf-8")

block_re = re.compile(
    r"- Куда положить: `([^`]+)`\s*\n- Промпт:\s*\n\s*```\s*\n(.*?)\n```",
    re.S,
)
hero_re = re.compile(
    r"###\s+(\d+)\.\s+(.+?)\n.*?Портрет для сверки лица: `([^`]+)`",
    re.S,
)

heroes = []
for m in hero_re.finditer(md):
    heroes.append(
        {
            "num": int(m.group(1)),
            "name": m.group(2).strip(),
            "portrait": m.group(3).strip(),
            "start": m.start(),
        }
    )

def hero_for(pos):
    current = None
    for h in heroes:
        if h["start"] <= pos:
            current = h
        else:
            break
    return current

items = []
for m in block_re.finditer(md):
    dest = m.group(1).strip()
    prompt = m.group(2).strip()
    dest_norm = dest.replace("/", "\\")
    if "\\spells\\" in dest_norm:
        kind = "spell"
        hero = None
        portrait = None
    elif "\\skills\\" in dest_norm:
        kind = "skill"
        hero = hero_for(m.start())
        portrait = hero["portrait"] if hero else None
    elif "\\battle\\" in dest_norm:
        kind = "battle"
        hero = hero_for(m.start())
        portrait = hero["portrait"] if hero else None
    else:
        kind = "other"
        hero = None
        portrait = None
    file_name = Path(dest_norm).name
    items.append(
        {
            "kind": kind,
            "file": file_name,
            "dest": dest_norm,
            "prompt": prompt,
            "hero_num": hero["num"] if hero else None,
            "hero_name": hero["name"] if hero else None,
            "portrait": portrait,
        }
    )

out_path.write_text(json.dumps(items, ensure_ascii=False, indent=2), encoding="utf-8")
kinds = {}
for it in items:
    kinds[it["kind"]] = kinds.get(it["kind"], 0) + 1
print("items", len(items))
print("kinds", kinds)
print("heroes", len(heroes))
missing_hero = [it["file"] for it in items if it["kind"] in ("skill", "battle") and not it["portrait"]]
print("missing_hero", len(missing_hero), missing_hero[:10])
print("first", items[0]["dest"] if items else None)
print("last", items[-1]["dest"] if items else None)
