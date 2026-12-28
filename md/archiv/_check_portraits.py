import os, struct, hashlib, datetime

files = [
    "vampire-alaya-grafinya.png",
    "vampire-nochnoy-tsiryulnik.png",
    "demon-knyaz-ugley.png",
    "werewolf-seryy-sledopyt.png",
    "werewolf-zhritsa-polnoluniya.png",
    "orc-velikiy-kagan.png",
    "human-kapitan-stroya.png",
    "human-sestra-lazareta.png",
    "elf-tihaya-strela.png",
    "elf-tkach-tumanov.png",
    "undead-kostyanoy-ratnik.png",
    "undead-nekromant-prakha.png",
    "angel-vestnik-rassveta.png",
    "angel-khranitelnitsa-imen.png",
    "dragon-pepelnyy-vivern.png",
    "fairy-iskra-moroka.png",
    "fairy-koroleva-rosy.png",
    "kitsune-lisa-semi-khvostov.png",
    "kitsune-ten-fonarya.png",
    "golem-bazaltovyy-strazh.png",
]
roots = [
    ("healthy", r"C:\MVP\rpg-site\card-images"),
    ("wounded", r"C:\MVP\rpg-site\card-images\wounded"),
    ("dead", r"C:\MVP\rpg-site\card-images\dead"),
]
print("now", datetime.datetime.now().isoformat())
hashes = {}
for state, d in roots:
    print("===", state, d, "exists", os.path.isdir(d))
    if not os.path.isdir(d):
        continue
    print("dir listing count", len(os.listdir(d)))
    missing = []
    for f in files:
        p = os.path.join(d, f)
        if not os.path.exists(p):
            missing.append(f)
            continue
        data = open(p, "rb").read()
        w = h = None
        if data[:8] == b"\x89PNG\r\n\x1a\n" and len(data) >= 24:
            w, h = struct.unpack(">II", data[16:24])
        mtime = datetime.datetime.fromtimestamp(os.path.getmtime(p)).isoformat(timespec="seconds")
        digest = hashlib.sha256(data).hexdigest()
        hashes.setdefault(f, {})[state] = digest
        print(f"{state:7} {f:40} {os.path.getsize(p):8} {w}x{h} {mtime} {digest[:12]}")
    if missing:
        print("MISSING", missing)

print("=== uniqueness per hero ===")
for f in files:
    states = hashes.get(f, {})
    vals = list(states.values())
    unique = len(set(vals))
    print(f, "states", len(states), "unique", unique, "DUP" if unique < len(states) else "ok")
