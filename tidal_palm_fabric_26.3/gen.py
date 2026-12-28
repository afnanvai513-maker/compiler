"""Vanilla 26.3 oak JSON/PNG theke Tidewood file banay. Age theke thaka file overwrite kore na."""
import io, json, re, sys, urllib.request, zipfile
from pathlib import Path

RES = Path("src/main/resources")
PARTS = "log|wood|planks|stairs|slab|fence|fence_gate|door|trapdoor|button|pressure_plate|leaves|sapling"
BLOCK = rf"(stripped_oak_(log|wood)|oak_({PARTS}))"
MODEL = rf"(stripped_)?oak_({PARTS})(_(top|bottom|horizontal|inner|outer|post|side|inventory|open|wall|wall_open|pressed|down|on|off|left|right|hinge))*"

def get(url):
    return urllib.request.urlopen(url).read()

def client_jar():
    if len(sys.argv) > 1:
        return zipfile.ZipFile(sys.argv[1])
    manifest = json.loads(get("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"))
    url = next(v["url"] for v in manifest["versions"] if v["id"] == "26.3")
    return zipfile.ZipFile(io.BytesIO(get(json.loads(get(url))["downloads"]["client"]["url"])))

def rename(text):
    return re.sub(r"(?:minecraft:)?\b((?:block/|item/)?(?:stripped_)?)oak_([a-z_]+)", r"tidal:\1tidewood_\2", text)

def clean(node):
    """item tint, apple drop, sapling drop bad dey ."""
    if isinstance(node, dict):
        node.pop("tints", None)
        node = {k: clean(v) for k, v in node.items()}
        if "pools" in node:
            node["pools"] = [p for p in node["pools"] if p.get("entries")]
        return node
    if isinstance(node, list):
        return [clean(v) for v in node
                if not (isinstance(v, dict) and v.get("name") in ("minecraft:apple",))]
    return node

def write(path, data):
    if not path.exists():
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(data)

def write_json(path, obj):
    write(path, json.dumps(obj, indent=2).encode())

jar = client_jar()
rules = [
    ("assets", "blockstates", BLOCK, "json"),
    ("assets", "items", BLOCK, "json"),
    ("assets", "models/block", MODEL, "json"),
    ("assets", "models/item", BLOCK, "json"),
    ("assets", "textures/block", MODEL, "png"),
    ("assets", "textures/item", "oak_door", "png"),
    ("data", "loot_table/blocks", BLOCK, "json"),
    ("data", "recipe", BLOCK, "json"),
]
count = 0
for name in jar.namelist():
    for root, folder, pattern, ext in rules:
        m = re.fullmatch(rf"{root}/minecraft/{folder}/({pattern})\.{ext}", name)
        if not m:
            continue
        out = RES / root / "tidal" / folder / f"{m.group(1).replace('oak', 'tidewood')}.{ext}"
        data = jar.read(name)
        if ext == "json":
            data = rename(json.dumps(clean(json.loads(data)), indent=2)).encode()
        write(out, data)
        count += 1
if not count:
    sys.exit("Kono oak file paoa jayni")

names = [f"tidewood_{p}" for p in PARTS.split("|")] + ["stripped_tidewood_log", "stripped_tidewood_wood"]
full = lambda *n: [f"tidal:tidewood_{x}" for x in n]
logs = full("log", "wood") + ["tidal:stripped_tidewood_log", "tidal:stripped_tidewood_wood"]
tags = {
    "logs_that_burn": ["#tidal:tidewood_logs"],
    "planks": full("planks"),
    "wooden_stairs": full("stairs"),
    "wooden_slabs": full("slab"),
    "wooden_fences": full("fence"),
    "fence_gates": full("fence_gate"),
    "wooden_doors": full("door"),
    "wooden_trapdoors": full("trapdoor"),
    "wooden_buttons": full("button"),
    "wooden_pressure_plates": full("pressure_plate"),
    "leaves": full("leaves"),
    "saplings": full("sapling"),
}
for kind in ("block", "item"):
    write_json(RES / f"data/tidal/tags/{kind}/tidewood_logs.json", {"values": logs})
    for tag, values in tags.items():
        write_json(RES / f"data/minecraft/tags/{kind}/{tag}.json", {"values": values})
write_json(RES / "data/minecraft/tags/block/mineable/axe.json",
           {"values": logs + full("planks", "stairs", "slab", "fence", "fence_gate", "door",
                                  "trapdoor", "button", "pressure_plate") + ["tidal:coconut"]})
write_json(RES / "data/minecraft/tags/block/mineable/hoe.json", {"values": full("leaves")})

lang = {f"block.tidal.{n}": n.replace("_", " ").title() for n in names}
lang["itemGroup.tidal"] = "Tidal Ocean"
lang["block.tidal.coconut"] = "Coconut"

# coconut
face = {"texture": "#c"}
write_json(RES / "assets/tidal/models/block/coconut.json", {
    "parent": "minecraft:block/block",
    "textures": {"c": "tidal:block/coconut", "particle": "tidal:block/coconut"},
    "elements": [{"from": [4, 4, 4], "to": [12, 12, 12],
                  "faces": {d: face for d in ("up", "down", "north", "south", "east", "west")}}]})
write_json(RES / "assets/tidal/blockstates/coconut.json", {"variants": {"": {"model": "tidal:block/coconut"}}})
write_json(RES / "assets/tidal/items/coconut.json",
           {"model": {"type": "minecraft:model", "model": "tidal:block/coconut"}})
loot = jar.read("data/minecraft/loot_table/blocks/oak_planks.json").decode()
write(RES / "data/tidal/loot_table/blocks/coconut.json",
      loot.replace("minecraft:oak_planks", "tidal:coconut").replace("blocks/oak_planks", "blocks/coconut").encode())
write(RES / "assets/tidal/textures/block/coconut.png",
      jar.read("assets/minecraft/textures/block/brown_mushroom_block.png"))

# worldgen
write_json(RES / "data/tidal/worldgen/feature/palm.json", {"type": "tidal:palm"})
write_json(RES / "data/tidal/worldgen/placed_feature/palm.json", {"feature": "tidal:palm", "placement": []})
write_json(RES / "assets/tidal/lang/en_us.json", lang)
print("vanilla theke file:", count)
