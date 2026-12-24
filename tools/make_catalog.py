"""Builds docs/Advanced-Datacenter-Catalog.pdf (English): chapters on each part of the mod (how it works, key facts, a
screenshot), then every block and item with its icon, description, uses and recipes; clickable contents and PDF bookmarks.

Run from the project root after generate_assets.py and render_icons.py:  python tools/make_catalog.py
Needs reportlab (pip install reportlab) and the vanilla textures from the moddev client-extra jar (./gradlew build).
"""
import glob
import io
import json
import os
import re
import sys
import zipfile

from PIL import Image, ImageDraw, ImageFont
from reportlab.lib import colors
from reportlab.lib.pagesizes import A4
from reportlab.lib.units import mm
from reportlab.lib.utils import ImageReader
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.pdfgen import canvas

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, ".."))
sys.path.insert(0, HERE)
import gen_production as gp  # noqa: E402
import render_icons as ri  # noqa: E402

RES = os.path.join(ROOT, "src", "main", "resources")
ASSETS = os.path.join(RES, "assets", "datacenter")
DATA = os.path.join(RES, "data")
ICONS = os.path.join(ROOT, "docs", "wiki", "images", "items")
OUTS = {"en": os.path.join(ROOT, "docs", "Advanced-Datacenter-Catalog.pdf"),
        "pt": os.path.join(ROOT, "docs", "Advanced-Datacenter-Catalogo.pdf")}
# arguments: [version] [--lang en|pt|all]. The version printed on the catalogue (e.g. 0.7, for a release not yet bumped)
# defaults to gradle.properties; both languages are built unless --lang picks one.
_args = [a for a in sys.argv[1:]]
LANGS = ["en", "pt"]
if "--lang" in _args:
    _i = _args.index("--lang")
    LANGS = LANGS if _args[_i + 1] == "all" else [_args[_i + 1]]
    del _args[_i:_i + 2]
VERSION = _args[0] if _args else ".".join(re.search(r"^mod_version=(\S+)", open(os.path.join(ROOT, "gradle.properties"),
    encoding="utf-8").read(), re.M).group(1).split(".")[:2])
MC_JAR = glob.glob(os.path.join(ROOT, "build", "moddev", "artifacts", "*client-extra*.jar"))

LANG = json.load(open(os.path.join(ASSETS, "lang", "en_us.json"), encoding="utf-8"))
EN = json.load(open(os.path.join(ASSETS, "lang", "en_us.json"), encoding="utf-8"))
mc = zipfile.ZipFile(MC_JAR[0]) if MC_JAR else None
MC_LANG = json.loads(mc.read("assets/minecraft/lang/en_us.json")) if mc else {}
MC_LANG_EN = MC_LANG


def mc_lang(code):
    """Vanilla names in another language: the client jar only has en_us, the rest is in the downloaded asset index."""
    props = os.path.join(ROOT, "build", "moddev", "minecraft_assets.properties")
    try:
        txt = open(props, encoding="utf-8").read()
        root = re.search(r"^assets_root=(.*)$", txt, re.M).group(1).replace("\\\\", "/").replace("\\:", ":").replace("\\", "/")
        index = re.search(r"^asset_index=(.*)$", txt, re.M).group(1).strip()
        objs = json.load(open(os.path.join(root, "indexes", index + ".json"), encoding="utf-8"))["objects"]
        h = objs[f"minecraft/lang/{code}.json"]["hash"]
        return json.load(open(os.path.join(root, "objects", h[:2], h), encoding="utf-8"))
    except (OSError, KeyError, AttributeError) as e:
        print(f"WARNING: no vanilla {code} names ({e}); using English")
        return MC_LANG_EN

pdfmetrics.registerFont(TTFont("Segoe", "C:/Windows/Fonts/segoeui.ttf"))
pdfmetrics.registerFont(TTFont("SegoeB", "C:/Windows/Fonts/segoeuib.ttf"))
pdfmetrics.registerFont(TTFont("SegoeI", "C:/Windows/Fonts/segoeuii.ttf"))
PIL_FONT = ImageFont.truetype("C:/Windows/Fonts/segoeuib.ttf", 13)
PIL_SMALL = ImageFont.truetype("C:/Windows/Fonts/segoeui.ttf", 11)

ACCENT = colors.HexColor("#1F9FC4")
DARK = colors.HexColor("#1C2128")
DIM = colors.HexColor("#5E6B78")

# ----------------------------------------------------------------------------- texts of the page itself

UI_EN = {
    "doc_title": "Advanced Datacenter — Catalog of blocks, items and recipes",
    "footer": "Advanced Datacenter — catalog v{v}",
    "subtitle": "Catalog of blocks, items, recipes and machines",
    "byline": "by ZetrixPT · Minecraft 1.21.1 / NeoForge · version {v}",
    "cover": "Cover",
    "contents": "Contents",
    "chapter": "CHAPTER {n}",
    "key_facts": "Key facts",
    "used_in": "Used in: ",
    "and_more": "and {n} more",
    "no_recipe": "No recipe of its own: obtained as a by-product, by binning or from another machine.",
    "crafting": "Crafting table",
    "smelting": "Furnace / blast furnace",
    "binning": " — binning (DUV / EUV)",
    "simple_only": "[SIMPLE mode only]",
    "realistic_only": "[REALISTIC mode only]",
    "any": " (any)",
    "or": " or ",
    "tool": "tool",
    "blueprints": "Blueprints",
    "blueprints_hint": "Layer 1 is the bottom one; the top row of each layer is the front (where the controller C faces). "
                       "The controller's screen points out the first missing block.",
    "layer": "Layer {n}",
    "reference": "Appendix: quick reference",
    "quick_reference": "Quick reference",
    "intro": ("Advanced Datacenter is a digital storage mod built like a real datacenter: racks of bare-metal servers with a "
              "motherboard, CPUs, RAM and an operating system; storage arrays with RAID; tape libraries; a SAN with volumes and "
              "mapping; hot/cold aisles, chillers, immersion and the PUE metric; cloud terminals in any dimension. Everything is "
              "produced through GregTech-style production chains, from tin ore to a CPU binned in a lithography cleanroom."),
    "how_to_read": ("How to read this catalog: each chapter opens with how that part of the mod works and its key numbers, then "
                    "lists its blocks and items. Every entry shows the icon, the name and registry id, a description, what it is "
                    "used in and every recipe that makes it. Recipes marked [SIMPLE mode only] or [REALISTIC mode only] depend on "
                    "the recipeMode option; machine recipes show time and FE."),
}
UI = UI_EN


def tx(key, **kw):
    return UI[key].format(**kw) if kw else UI[key]


# ----------------------------------------------------------------------------- names


def name(item_id):
    ns, path = item_id.split(":", 1)
    if ns == "datacenter":
        for k in (f"item.datacenter.{path}", f"block.datacenter.{path}"):
            if k in LANG:
                return LANG[k]
        return path
    for k in (f"item.minecraft.{path}", f"block.minecraft.{path}"):
        if k in MC_LANG:
            return MC_LANG[k]
    return path.replace("_", " ").title()


def en_name(path):
    for k in (f"item.datacenter.{path}", f"block.datacenter.{path}"):
        if k in EN:
            return EN[k]
    return ""


# ----------------------------------------------------------------------------- icons

_icon_cache = {}


def mc_tex(path):
    if mc is None:
        return None
    try:
        return Image.open(io.BytesIO(mc.read(f"assets/minecraft/textures/{path}.png"))).convert("RGBA")
    except KeyError:
        return None


def first_frame(img):
    return img.crop((0, 0, img.width, img.width)) if img.height > img.width else img


def iso(top, front, side):
    return ri.iso_block(first_frame(top), first_frame(front), first_frame(side))


def dc_tex(kind, n):
    p = os.path.join(ASSETS, "textures", kind, n + ".png")
    return Image.open(p).convert("RGBA") if os.path.exists(p) else None


def dc_icon(path):
    p = os.path.join(ICONS, path + ".png")
    if os.path.exists(p):
        return Image.open(p).convert("RGBA")
    mp = os.path.join(ASSETS, "models", "item", path + ".json")
    if os.path.exists(mp):
        m = json.load(open(mp, encoding="utf-8"))
        if m.get("parent") == "minecraft:item/generated":
            t = m["textures"]["layer0"].split(":", 1)[1]
            img = Image.open(os.path.join(ASSETS, "textures", t + ".png")).convert("RGBA")
            return first_frame(img).resize((128, 128), Image.NEAREST)
        parent = m.get("parent", "")
        if parent.startswith("datacenter:block/"):
            bm = json.load(open(os.path.join(ASSETS, "models", "block", parent.split("/", 1)[1] + ".json"), encoding="utf-8"))
            tx = {k: v.split(":", 1)[1] for k, v in bm.get("textures", {}).items() if ":" in v}
            load = lambda t: Image.open(os.path.join(ASSETS, "textures", t + ".png")).convert("RGBA")
            if "all" in tx:
                return iso(load(tx["all"]), load(tx["all"]), load(tx["all"]))
            if "front" in tx:
                return iso(load(tx["top"]), load(tx["front"]), load(tx["side"]))
            if "side" in tx and "end" in tx:
                return iso(load(tx["end"]), load(tx["side"]), load(tx["side"]))
    return None


def mc_icon(path):
    img = mc_tex(f"item/{path}")
    if img is not None:
        return first_frame(img).resize((128, 128), Image.NEAREST)
    # blocks: try the usual texture names
    cands = {
        "front": [f"block/{path}_front", f"block/{path}_front_on", f"block/{path}", f"block/{path}_side"],
        "side": [f"block/{path}_side", f"block/{path}", f"block/{path}_front"],
        "top": [f"block/{path}_top", f"block/{path}", f"block/{path}_side"],
    }
    special = {"bricks": "bricks", "nether_bricks": "nether_bricks", "quartz_block": "quartz_block_side",
               "white_concrete": "white_concrete", "white_wool": "white_wool", "glass": "glass", "chest": None,
               "crafter": None, "redstone_block": "redstone_block", "coal_block": "coal_block", "anvil": "anvil",
               "obsidian": "obsidian", "cobblestone": "cobblestone", "gravel": "gravel", "sand": "sand"}
    if path in special and special[path]:
        t = mc_tex(f"block/{special[path]}")
        return iso(t, t, t)
    got = {}
    for face, names in cands.items():
        for n in names:
            t = mc_tex(n)
            if t is not None:
                got[face] = t
                break
    if path == "chest":
        t = mc_tex("block/oak_planks")
        return iso(t, t, t)
    if path == "crafter":
        got = {"front": mc_tex("block/crafter_north"), "side": mc_tex("block/crafter_east"), "top": mc_tex("block/crafter_top")}
    if len(got) == 3 and all(got.values()):
        return iso(got["top"], got["front"], got["side"])
    return None


def icon(item_id):
    if item_id in _icon_cache:
        return _icon_cache[item_id]
    ns, path = item_id.split(":", 1)
    img = dc_icon(path) if ns == "datacenter" else mc_icon(path)
    if img is None:
        img = Image.new("RGBA", (128, 128), (60, 66, 74, 255))
        ImageDraw.Draw(img).text((10, 50), path[:10], fill=(255, 255, 255, 255), font=PIL_SMALL)
    _icon_cache[item_id] = img
    return img


# ----------------------------------------------------------------------------- ingredients

TAG_FALLBACK = {"raw_materials": "raw_{m}", "ingots": "{m}_ingot", "ores": "{m}_ore", "dusts": "{m}_dust",
                "plates": "{m}_plate", "wires": "{m}_wire", "storage_blocks": "{m}_block"}


def tag_item(tag):
    """First item of a tag (our c: tags or a sensible vanilla guess)."""
    ns, path = tag.split(":", 1)
    f = os.path.join(DATA, ns, "tags", "item", path + ".json")
    if os.path.exists(f):
        v = json.load(open(f, encoding="utf-8"))["values"][0]
        return tag_item(v[1:]) if v.startswith("#") else v
    parts = path.split("/")
    if len(parts) == 2 and parts[0] in TAG_FALLBACK:
        return "minecraft:" + TAG_FALLBACK[parts[0]].format(m=parts[1])
    return "minecraft:barrier"


def ing_item(ing):
    if isinstance(ing, list):
        ing = ing[0]
    if "item" in ing:
        return ing["item"], None
    return tag_item(ing["tag"]), "#" + ing["tag"]


# ----------------------------------------------------------------------------- recipe images

SLOT = 36


def slot(img, x, y, item_id=None, count=None, note=None):
    d = ImageDraw.Draw(img)
    d.rectangle([x, y, x + SLOT - 1, y + SLOT - 1], fill=(139, 139, 139, 255), outline=(55, 55, 55, 255))
    d.line([(x, y + SLOT - 1), (x + SLOT - 1, y + SLOT - 1)], fill=(255, 255, 255, 255))
    d.line([(x + SLOT - 1, y), (x + SLOT - 1, y + SLOT - 1)], fill=(255, 255, 255, 255))
    if item_id:
        ic = icon(item_id).resize((SLOT - 6, SLOT - 6), Image.LANCZOS)
        img.alpha_composite(ic, (x + 3, y + 3))
    if count and count > 1:
        t = str(count)
        tw = d.textlength(t, font=PIL_FONT)
        d.text((x + SLOT - 3 - tw + 1, y + SLOT - 17 + 1), t, font=PIL_FONT, fill=(40, 40, 40, 255))
        d.text((x + SLOT - 3 - tw, y + SLOT - 17), t, font=PIL_FONT, fill=(255, 255, 255, 255))
    if note:
        d.text((x + 2, y + 1), note, font=PIL_SMALL, fill=(255, 235, 120, 255))


def arrow(img, x, y, label=None):
    d = ImageDraw.Draw(img)
    d.rectangle([x, y + 14, x + 26, y + 21], fill=(120, 120, 120, 255))
    d.polygon([(x + 26, y + 8), (x + 38, y + 17), (x + 26, y + 27)], fill=(120, 120, 120, 255))
    if label:
        tw = d.textlength(label, font=PIL_SMALL)
        d.text((x + 19 - tw / 2, y + 30), label, font=PIL_SMALL, fill=(80, 80, 80, 255))


def crafting_image(r):
    img = Image.new("RGBA", (3 * SLOT + 60 + SLOT + 8, 3 * SLOT + 4), (198, 198, 198, 255))
    if r["type"] == "minecraft:crafting_shaped":
        pat = r["pattern"]
        for row, line in enumerate(pat):
            for col, ch in enumerate(line):
                item = ing_item(r["key"][ch])[0] if ch != " " else None
                slot(img, 2 + col * SLOT, 2 + row * SLOT, item)
        for row in range(len(pat), 3):
            for col in range(3):
                slot(img, 2 + col * SLOT, 2 + row * SLOT)
        for row, line in enumerate(pat):
            for col in range(len(line), 3):
                slot(img, 2 + col * SLOT, 2 + row * SLOT)
    else:
        ings = r["ingredients"]
        for i in range(9):
            slot(img, 2 + (i % 3) * SLOT, 2 + (i // 3) * SLOT, ing_item(ings[i])[0] if i < len(ings) else None)
    arrow(img, 3 * SLOT + 12, SLOT + 2)
    slot(img, 3 * SLOT + 56, SLOT + 2, r["result"]["id"], r["result"].get("count", 1))
    return img


def smelting_image(r):
    img = Image.new("RGBA", (SLOT * 2 + 70, SLOT + 4), (198, 198, 198, 255))
    slot(img, 2, 2, ing_item(r["ingredient"])[0])
    arrow(img, SLOT + 10, 2)
    slot(img, SLOT + 56, 2, r["result"]["id"], r["result"].get("count", 1))
    return img


def processing_image(r):
    ins, outs = r["inputs"], r["outputs"]
    rows_in = (len(ins) + 2) // 3
    rows_out = (len(outs) + 2) // 3
    cols_in = min(3, len(ins))
    w = cols_in * SLOT + 74 + min(3, len(outs)) * SLOT + 8 + 40
    h = max(max(rows_in, rows_out, 1) * SLOT + 4 + (SLOT + 2 if r.get("tool") else 0), 64)
    img = Image.new("RGBA", (w, h), (198, 198, 198, 255))
    for i, e in enumerate(ins):
        item, tag = ing_item(e["ingredient"])
        slot(img, 2 + (i % 3) * SLOT, 2 + (i // 3) * SLOT, item, e.get("count", 1))
    x_arrow = cols_in * SLOT + 8
    machine_id = "datacenter:" + (r["machine"] + "_controller" if r["machine"] in gp.MULTIBLOCKS else r["machine"])
    mi = icon(machine_id).resize((26, 26), Image.LANCZOS)
    img.alpha_composite(mi, (x_arrow + 18, 0))
    arrow(img, x_arrow + 8, 16, "%.0fs · %d FE/t" % (r.get("time", 100) / 20, r.get("energy", 16)))
    if r.get("tool"):
        slot(img, 2, rows_in * SLOT + 4, ing_item(r["tool"])[0], None, "mask")
    ox = x_arrow + 70
    total40 = sum(max(0, o.get("weight", 0) + o.get("bonus", 0) * 40 // 100) for o in outs) or 1
    total85 = sum(max(0, o.get("weight", 0) + o.get("bonus", 0) * 85 // 100) for o in outs) or 1
    d = ImageDraw.Draw(img)
    for i, o in enumerate(outs):
        x, y = ox + (i % 3) * SLOT, 2 + (i // 3) * SLOT
        slot(img, x, y, o["item"]["id"], o["item"].get("count", 1))
        if o.get("chance", 1) < 1 and not r.get("binning"):
            d.text((x + 3, y + SLOT - 2), f"{round(o['chance'] * 100)}%", font=PIL_SMALL, fill=(30, 80, 140, 255))
    return img


# ----------------------------------------------------------------------------- recipe index

RECIPES = {}  # output id -> list of (kind, mode, recipe)
for f in glob.glob(os.path.join(DATA, "datacenter", "recipe", "**", "*.json"), recursive=True):
    r = json.load(open(f, encoding="utf-8"))
    mode = None
    for c in r.get("neoforge:conditions", []):
        if c.get("type") == "datacenter:mode":
            mode = c["mode"]
    t = r["type"]
    if t == "datacenter:processing":
        for o in r["outputs"]:
            RECIPES.setdefault(o["item"]["id"], []).append(("proc", mode, r))
    elif t in ("minecraft:crafting_shaped", "minecraft:crafting_shapeless"):
        RECIPES.setdefault(r["result"]["id"], []).append(("craft", mode, r))
    elif t in ("minecraft:smelting",):
        RECIPES.setdefault(r["result"]["id"], []).append(("smelt", mode, r))


def ing_label(ing, count=1):
    item, tag = ing_item(ing)
    n = name(item)
    if tag:
        n += tx("any")
    return f"{count}× {n}" if count > 1 else n


def summary(kind, r):
    if kind == "craft":
        counts = {}
        if r["type"] == "minecraft:crafting_shaped":
            for line in r["pattern"]:
                for ch in line:
                    if ch != " ":
                        counts[ch] = counts.get(ch, 0) + 1
            parts = [ing_label(r["key"][k], c) for k, c in counts.items()]
        else:
            parts = [ing_label(i) for i in r["ingredients"]]
        res = r["result"]
        return " + ".join(parts) + f"  →  {res.get('count', 1)}× {name(res['id'])}"
    if kind == "smelt":
        return f"{ing_label(r['ingredient'])}  →  {name(r['result']['id'])}"
    ins = " + ".join(ing_label(e["ingredient"], e.get("count", 1)) for e in r["inputs"])
    if r.get("tool"):
        ins += f"   [{tx('tool')}: {ing_label(r['tool'])}]"
    outs = []
    for o in r["outputs"]:
        t = f"{o['item'].get('count', 1)}× {name(o['item']['id'])}"
        if r.get("binning"):
            def w(q):
                return max(0, o.get("weight", 0) + int(o.get("bonus", 0) * q / 100))
            def tot(q):
                return sum(max(0, x.get("weight", 0) + int(x.get("bonus", 0) * q / 100)) for x in r["outputs"]) or 1
            t += f" (DUV {100 * w(40) // tot(40)}% / EUV {100 * w(85) // tot(85)}%)"
        elif o.get("chance", 1) < 1:
            t += f" ({round(o['chance'] * 100)}%)"
        outs.append(t)
    sep = tx("or") if r.get("binning") else " + "
    total = r.get("time", 100) * r.get("energy", 16)
    return f"{ins}  →  {sep.join(outs)}   ·   {r.get('time', 100) / 20:.0f} s, {total:,} FE".replace(",", " ")


def recipe_images(item_id):
    out = []
    seen = set()
    for kind, mode, r in RECIPES.get(item_id, []):
        key = json.dumps(r, sort_keys=True)
        if key in seen:
            continue
        seen.add(key)
        if kind == "craft":
            img, label = crafting_image(r), tx("crafting")
        elif kind == "smelt":
            img, label = smelting_image(r), tx("smelting")
        else:
            m = r["machine"]
            label = name("datacenter:" + (m + "_controller" if m in gp.MULTIBLOCKS else m))
            if r.get("binning"):
                label += tx("binning")
            img = processing_image(r)
        if mode:
            label += "  " + tx("simple_only" if mode == "simple" else "realistic_only")
        out.append((label, img, summary(kind, r)))
    return out


# ----------------------------------------------------------------------------- catalogue content

D = {
    "server_rack": "Two-block cabinet with 8 server slots, a glass door and per-bay LEDs. Heats up with its drives, CPUs and GPUs.",
    "controller": "Brain of the network: takes FE, discovers connected blocks, runs the RAM cache, the I/O budget and autocrafting. One per network.",
    "terminal": "KVM console to browse, store and take items from its mapped LUNs; autocrafting tab.",
    "fiber_cable": "OM4 fibre-optic cable that links network blocks (carries no power).",
    "cooling_fan": "In-row cooling unit: removes 0.05 °/tick from every rack or array it touches (100 % facing like the rack, 75 % side-on, 50 % facing the hot aisle).",
    "noc_display": "Wall display with the network status: power, PUE, storage, CPU, RAM, cache and jobs.",
    "import_bus": "Pulls items, and fluids from tanks, from the block it is mounted on into the network (filterable; redstone control).",
    "export_bus": "Pushes the filtered items, or a bucket's fluid, from the network into the block it is mounted on (redstone control).",
    "machine_interface": "Lets autocrafting drive the adjacent furnaces, this mod's machines and other mods' machines (craftMachines).",
    "level_emitter": "Emits a redstone signal from how many of one item the network holds: at least N, or below N, by item or by tag.",
    "stock_keeper": "Keeps up to 9 items in stock: queues autocrafting jobs whenever the network holds fewer than the set amount.",
    "access_port": "Shows the network to pipes, hoppers and other mods' machines as one inventory (SAN host): items and fluids in and out on every side.",
    "cloud_gateway": "Publishes the network to Cloud Terminals anywhere (SAN host, 40 FE/t, keeps the network's chunks loaded).",
    "cloud_terminal": "Storage Terminal that reaches a Cloud Gateway from any dimension: 0.3 s round trip (1 s across dimensions), 200 FE per action.",
    "cloud_link_card": "Use on a Cloud Gateway, then on Cloud Terminals, to pair them.",
    "wireless_terminal": "A Storage Terminal in your hand, linked to a Cloud Gateway.",
    "manual": "A book with the basics of the mod in 18 pages: power, network, servers, SAN, heat, storage, automation, cloud, chips, fluids, containment, customers, patterns and DataCoin.",
    "crypto_console": "Sets how much of the compute GPUs mine DataCoin; shows the balance and price, and moves coins to items, wallets, emeralds and the shop.",
    "datacoin": "The datacenter's coin, mined by GPUs. The reward halves every 1000 coins mined in the world. Not craftable.",
    "wallet": "Holds DataCoin as a balance. The first player to use it owns it; anyone may pay into it, only the owner empties it.",
    "containment_panel": "Framed glass to close an aisle: roofing the cold or the hot aisle gives the racks and arrays on it +25 % air cooling each.",
    "billing_console": "Runs up to 9 customer contracts: checks the service every second and pays the customers' emeralds into the network every cycle.",
    "hardware_supplier": "Sells parts for the emeralds your customers pay; more offers as your company grows from Garage to Colocation and Hyperscaler.",
    "contract_basic": "A customer renting 8 CPU cores with a 95 % SLA; pays 2 emeralds per 20-minute cycle in a Billing Console.",
    "contract_business": "A customer renting 32 CPU cores with a 99 % SLA; pays 8 emeralds per cycle.",
    "contract_enterprise": "A customer renting 128 CPU cores with a 99.9 % SLA; pays 32 emeralds per cycle.",
    "contract_burst": "A customer renting 16 CPU cores who needs 64 during load spikes (a minute about every 5); 97 % SLA, 12 emeralds per cycle.",
    "contract_storage": "A customer renting free storage: the network keeps 262,144 items of room free; 99 % SLA, 8 emeralds per cycle.",
    "pattern_provider": "Placed against any machine, holds up to 9 Processing Patterns and lets autocrafting run them there, items and fluids.",
    "processing_pattern": "A machine recipe you set yourself: up to 9 items and 3 fluids in, up to 3 items and 3 fluids out. Use it to edit; sneak + use clears it.",
    "tape_library": "Cold archive with 6 LTO cartridges: huge capacity, no heat, slow robot.",
    "storage_array": "12-drive shelf forming one RAID 0/1/5/6/10 volume with hot spares and rebuilds.",
    "san_console": "SAN management: names of the 8 LUNs, device assignment and host mapping.",
    "creative_power": "Infinite FE source (creative only).",
    "combustion_generator": "Burns furnace fuel for 60 FE/t. Backup mode: only starts when the batteries drop below 30 %.",
    "battery_bank": "2 M FE UPS, in and out up to 2000 FE/t; shows its autonomy while discharging.",
    "power_cable": "Carries FE from generators and batteries to machines and the controller.",
    "chiller": "Cools every rack and array within 8 blocks (0.6 °/tick shared) while it has FE and water; x2 with a cooling tower.",
    "immersion_tank": "Submerges the touching racks and arrays in dielectric coolant: 0.25 °/tick each for a 10 FE/t pump.",
    "cooling_tower_controller": "3x5x3 multiblock: serves every chiller within 16 blocks (x2 cooling, no water from their tanks). 100 FE/t.",
    "tower_casing": "Louvred casing of the cooling tower.",
    "tower_fan": "Roof fan of the cooling tower.",
    "dielectric_coolant": "Coolant for immersion tanks (1000 mB per bottle).",
    "server_1u": "1U chassis: 2 data bays, no PCIe, runs ×1.3 hotter.",
    "server_2u": "2U chassis: 4 data bays, 1 PCIe slot.",
    "server_4u": "4U chassis: 8 data bays, 2 PCIe slots, runs ×0.8 cooler.",
    "motherboard_single": "1 CPU socket and 4 DIMM slots.",
    "motherboard_dual": "2 CPU sockets and 8 DIMM slots.",
    "os_compute": "Installs the Compute OS: CPU, RAM and GPUs for autocrafting; does not export drives.",
    "os_storage": "Installs the Storage OS: serves its data drives to the network.",
    "os_hypervisor": "Installs the Hypervisor: storage and compute at 75 %.",
    "cpu_basic": "8 cores. Network throughput and autocrafting speed.",
    "cpu_pro": "16 cores, heat and power ×2.",
    "cpu_extreme": "64 cores, heat ×5, power ×4.",
    "ram_16gb": "16 GB: cache, terminal sessions and job size.",
    "ram_64gb": "64 GB.",
    "ram_16gb_ecc": "16 GB ECC: protects the server's drives from corruption in HARDCORE.",
    "ram_64gb_ecc": "64 GB ECC.",
    "gpu_basic": "+4 crafts per tick for autocrafting.",
    "gpu_pro": "+16 crafts per tick; runs very hot.",
    "hdd_drive": "8,192 items, 32 types. Cheap and cool.",
    "ssd_drive": "32,768 items, 63 types.",
    "nvme_drive": "131,072 items, 63 types; almost 3× the heat of an SSD.",
    "lto_tape": "Tape cartridge for the library: 1 M items.",
    "circuit_board": "Printed circuit board, the base of almost every component.",
}
for k in gp.MACHINES + [m + "_controller" for m in gp.MULTIBLOCKS]:
    key = "tooltip.datacenter.machine." + k.replace("_controller", "")
    if key in LANG:
        D[k] = LANG[key]

MB_INFO = {
    "arc_furnace": ("Electric Arc Furnace (3×3×3)", [["HHH", "HHH", "HHH"], ["HCH", "H.H", "HHH"], ["HHH", "EEE", "HHH"]],
                    "H = Heat-Proof Casing · E = Graphite Electrode · C = controller · . = air"),
    "crystal_puller": ("Crystal Puller (3×4×3)", [["HHH", "HHH", "HHH"], ["KCK", "KQK", "KKK"], ["HGH", "G.G", "HGH"], ["HHH", "HHH", "HHH"]],
                       "H = Heat-Proof Casing · K = Heating Coil · Q = Quartz Crucible · G = Cleanroom Glass · C = controller · . = air"),
    "lithography": ("Lithography Cleanroom (5×4×5)",
                    [["RRRRR"] * 5, ["WWCWW", "W   W", "W L W", "W   W", "WWWWW"], ["WWWWW", "W   W", "W   W", "W   W", "WWWWW"],
                     ["RRRRR", "RFFFR", "RFFFR", "RFFFR", "RRRRR"]],
                    "R = Cleanroom Panel · W = panel, cleanroom glass or door · F = HEPA Filter · L = DUV/EUV lens · C = controller"),
    "cooling_tower": ("Cooling Tower (3×5×3)", [["TTT", "TTT", "TTT"], ["TCT", "TBT", "TTT"], ["TTT", "T.T", "TTT"], ["TTT", "T.T", "TTT"],
                                                 ["TTT", "TFT", "TTT"]],
                      "T = Cooling Tower Casing · B = water source (basin) · F = Cooling Tower Fan · C = controller · . = air"),
}

D.update({
    # multiblock parts
    "machine_casing": "Steel frame shared by the machines, the generator, the battery bank, the chiller and every multiblock controller.",
    "heatproof_casing": "Walls of the Electric Arc Furnace and the Crystal Puller: takes the heat of molten silicon.",
    "heating_coil": "The ring of coils in the Crystal Puller that keeps the crucible molten.",
    "graphite_electrode": "Three of them in the arc furnace strike the arc that reduces quartz to silicon.",
    "quartz_crucible": "Holds the molten silicon in the centre of the Crystal Puller.",
    "cleanroom_casing": "Floor, walls and ceiling panels of the Lithography Cleanroom.",
    "cleanroom_glass": "Windows for the cleanroom walls and the sides of the Crystal Puller.",
    "hepa_filter": "The 3×3 filtered ceiling of the cleanroom that keeps dust off the wafers.",
    "duv_lens": "Deep-UV lens for the cleanroom: wafers come out at 40 % quality, so most chips bin low.",
    "euv_lens": "Extreme-UV lens, built from a DUV lens: 85 % quality, much better binning odds.",
    # silicon and chemicals
    "metallurgical_silicon": "98 % silicon from quartz and coal dust in the arc furnace (or recycled scrap in the crusher). Start of the chip chain.",
    "polysilicon": "Silicon purified with sulfuric acid in the chemical reactor; the crystal puller grows it into a boule.",
    "silicon_boule": "A single-crystal ingot from the Crystal Puller; the wafer saw slices it into 8 wafers.",
    "silicon_wafer": "A blank wafer, ready to be exposed in the cleanroom.",
    "silicon_scrap": "Saw offcuts and chips that failed testing; the crusher turns it back into metallurgical silicon.",
    "sulfuric_acid": "Made from sulfur dust in the chemical reactor: purifies silicon and etches wafers and circuit boards.",
    "photoresist": "Light-sensitive coating spent on every wafer exposure.",
    "fiberglass_sheet": "FR-4 glass-fibre sheet from the alloy furnace: the base of every circuit board.",
    "copper_clad_board": "Fibreglass with a copper plate, etched into circuit boards with sulfuric acid.",
    "blank_photomask": "Glass and a silver plate: the assembler patterns it into a CPU, GPU, DRAM or NAND photomask.",
    # hardware parts
    "heatsink": "Aluminium fins for GPUs, NVMe drives and the cooling blocks.",
    "fan_module": "A small fan for server chassis, GPUs, power supplies and the cooling blocks.",
    "psu_module": "Server power supply: every chassis needs one.",
    "hdd_platter": "Magnetic disc for hard drives.",
    "hdd_motor": "Spindle motor for hard drives and the cooling tower fan.",
    # chips
    "dram_chip": "A memory chip that passed testing: RAM sticks and GPUs.",
    "dram_chip_ecc": "The best DRAM bins, good enough for ECC memory.",
    "nand_chip": "Flash memory for SSDs, NVMe drives and OS install media.",
    "controller_chip": "Embedded controller binned from weaker CPU packages: drives, tapes, motherboards, OS media and the cloud gateway.",
    "cpu_package": "A CPU die on its substrate. The chip tester bins it by quality into 8, 16 or 64-core CPUs, a controller chip or scrap.",
    "gpu_package": "A GPU die on its substrate. The chip tester bins it into a GPU or GPU Pro core, or scrap.",
    "gpu_core_basic": "A GPU core that binned as the basic model.",
    "gpu_core_pro": "A top-binned GPU core for the GPU Pro.",
})
CHIP_NAMES = {"cpu": "CPU", "gpu": "GPU", "dram": "DRAM", "nand": "NAND flash"}
for _c, _n in CHIP_NAMES.items():
    D[f"photomask_{_c}"] = f"The {_n} pattern. Sits in the cleanroom's tool slot: not used up, it takes 1 damage per wafer."
    D[f"exposed_wafer_{_c}"] = f"A {_n} wafer after lithography. Carries the lens quality, which decides how its chips bin later."
    D[f"etched_wafer_{_c}"] = f"A {_n} wafer etched in the chemical reactor; the wafer saw cuts it into dies."
    D[f"{_c}_die"] = f"One {_n} chip cut from the wafer, still bare; the assembler packages it."
ORE_INFO = {"tin": ("-24 to 96", "stone"), "silver": ("-64 to 32", "iron"), "bauxite": ("32 to 128", "stone")}
for _m, (_h, _p) in ORE_INFO.items():
    D[f"{_m}_ore"] = f"Generates from Y {_h}. Needs {'an' if _p == 'iron' else 'a'} {_p} pickaxe and drops raw {_m}."
    D[f"deepslate_{_m}_ore"] = f"Deepslate variant of {_m} ore, deeper underground. Same drops."
    D[f"raw_{_m}"] = (f"Crush it into 2 dusts (ore doubling) or smelt it for one ingot." if _m != "bauxite"
                      else "Aluminium ore: crush it into bauxite dust; only the arc furnace reduces it to aluminium.")
METAL_NOTE = {"tin": "smelted from tin ore, raw tin or tin dust", "silver": "smelted from silver ore, raw silver or silver dust",
              "bronze": "an alloy of copper and tin from the alloy furnace", "steel": "iron and coal hardened in the alloy or arc furnace",
              "electrum": "an alloy of gold and silver", "solder": "a tin and silver alloy for chip packaging",
              "aluminum": "reduced from bauxite in the arc furnace"}
for _m in gp.INGOTS:
    D.setdefault(f"{_m}_ingot", f"{_m.replace('aluminum', 'aluminium').capitalize()} ingot" + (f": {METAL_NOTE[_m]}." if _m in METAL_NOTE else "."))
for _m in gp.DUSTS:
    D.setdefault(f"{_m}_dust", "Ground in the crusher." + (" Smelts back into an ingot." if _m in gp.INGOTS or _m in ("iron", "gold", "copper") else ""))
for _m in gp.PLATES:
    D.setdefault(f"{_m}_plate", "Pressed from an ingot in the metal press.")
for _m in gp.WIRES:
    D.setdefault(f"{_m}_wire", "Drawn from an ingot in the wiremill.")
for _m in gp.STORAGE_BLOCKS:
    D.setdefault(f"{_m}_block", "Nine ingots in one block, for storage; crafts back into ingots.")

# ----------------------------------------------------------------------------- "used in" index (ingredients, tools and item tags)

TAGS = {}  # item id -> {tag}
for f in glob.glob(os.path.join(DATA, "*", "tags", "item", "**", "*.json"), recursive=True):
    rel = os.path.relpath(f, DATA).replace("\\", "/")
    ns, _, _, *rest = rel.split("/")
    tag = ns + ":" + "/".join(rest)[:-5]
    for v in json.load(open(f, encoding="utf-8")).get("values", []):
        if isinstance(v, str) and not v.startswith("#"):
            TAGS.setdefault(v, set()).add(tag)


def _ids(x):
    if isinstance(x, dict):
        for k, v in x.items():
            if k in ("item", "id") and isinstance(v, str):
                yield v
            elif k == "tag":
                yield "#" + v
            else:
                yield from _ids(v)
    elif isinstance(x, list):
        for v in x:
            yield from _ids(v)


USES = {}
for _out, _lst in RECIPES.items():
    if not _out.startswith("datacenter:"):
        continue
    for _k, _mode, _r in _lst:
        _ins = _r.get("key") or _r.get("ingredients") or _r.get("ingredient") or _r.get("inputs")
        for _i in set(_ids(_ins)) | (set(_ids(_r["tool"])) if _r.get("tool") else set()):
            USES.setdefault(_i, set()).add(_out)


def used_in(item_id):
    outs = set(USES.get(item_id, set()))
    for t in TAGS.get(item_id, ()):
        outs |= USES.get("#" + t, set())
    outs.discard(item_id)
    return sorted(name(o) for o in outs)


# ----------------------------------------------------------------------------- chapters

SHOTS = os.path.join(ROOT, "docs", "wiki", "images", "screenshots")

CHAPTERS = [
    {"title": "Getting started", "image": ("gui_terminal.png", "The Storage Terminal of a running network"),
     "intro": ["A working network needs five things: power, a controller, a server that serves drives, a terminal, and cooling. "
               "This chapter is the short path from an empty room to your first stored stack; the chapters after it describe every "
               "block and item in detail."],
     "steps": [
         ("1. Power", "Place a Combustion Generator (or a Creative Power source) and run Copper Power Cable to the controller. "
                      "Add a Battery Bank so the network stays up when the fuel runs out."),
         ("2. Controller", "One Network Controller per network. It goes online with power and at least one server; "
                           "clicking it shows its owner and members."),
         ("3. Fibre", "Link the server rack, the terminal and every other network block to the controller with Fiber Optic Cable."),
         ("4. Server", "In the rack, build a server: chassis, motherboard, 1 CPU and 1 RAM. Put an empty drive in the OS slot and the "
                       "Storage OS media beside it, press Install OS and wait 20 s. Then add data drives to the bays below."),
         ("5. SAN mapping", "In the SAN Console, put the server's storage in LUN 0 (Storage tab) and tick 0 for your terminal and the "
                            "autocrafting engine (Hosts tab). Until a host is mapped it sees nothing."),
         ("6. Terminal", "Open the Storage Terminal: shift-click to store, click to take, search with the text box. "
                         "A bucket pours fluids in, an empty bucket fills from them."),
         ("7. Cooling", "Racks heat up with their drives and CPUs. Put Cooling Fans next to them, facing the same way as the rack, "
                        "and keep the hot backs of the racks out of each other's fronts."),
     ],
     "facts": ["The Datacenter Manual (book + fibre cable) carries this guide in game.",
               "Jade, if installed, shows the state of every network block when you look at it.",
               "Advancements track the way from the first controller to a lithography cleanroom."],
     "subs": []},
    {"title": "Network core", "image": ("shot_noc.png", "NOC display with the live status of the network"),
     "intro": ["The controller is the heart of the network: it takes FE, discovers every block linked to it by fibre, runs the RAM "
               "cache, shares out the I/O budget and runs autocrafting. Everything the network does goes through it, so a network "
               "has exactly one."],
     "facts": ["Controller draw: 10 FE/t, plus 5 FE/t per rack and 2–5 FE/t per drive; 20 FE per store or take.",
               "Throughput: 16 items per tick for every CPU core of the online servers.",
               "The owner adds and removes members; nobody else can open, break or connect to the network."],
     "subs": [
         ("Controller and cabling", "", ["controller", "fiber_cable"]),
         ("Consoles and displays", "Where players use and watch the network.", ["terminal", "noc_display", "manual"]),
     ]},
    {"title": "Servers and compute", "image": ("gui_server.png", "A bare-metal server: chassis, motherboard, CPUs, RAM and drives"),
     "intro": ["Storage and computing power come from bare-metal servers inside a Server Rack. Each server is built from a chassis, "
               "a motherboard, CPUs, RAM and an operating system installed from USB media; GPUs go in the PCIe slots.",
               "The operating system decides the server's job: a Storage OS serves its data drives, a Compute OS lends CPU, RAM and "
               "GPUs to autocrafting, and a Hypervisor does both at 75 %."],
     "facts": ["No online server means no item moves: the terminal shows NO SERVERS.",
               "CPU cores set throughput and autocrafting speed (cores / 8 crafts per tick); each GPU adds 4 or 16.",
               "RAM limits terminal sessions, the cache and the size of a crafting job (256 items per GB).",
               "Overclocking a server doubles the heat of its CPUs.",
               "Customers rent cores and pay emeralds every cycle the service meets their SLA; rented cores are not used for crafting."],
     "subs": [
         ("Rack and chassis", "A rack holds 8 servers. Bigger chassis hold more drives and run cooler.",
          ["server_rack", "server_1u", "server_2u", "server_4u"]),
         ("Motherboards and operating systems", "", ["motherboard_single", "motherboard_dual", "os_storage", "os_compute", "os_hypervisor"]),
         ("CPUs, memory and GPUs", "", ["cpu_basic", "cpu_pro", "cpu_extreme", "ram_16gb", "ram_64gb", "ram_16gb_ecc", "ram_64gb_ecc",
                                        "gpu_basic", "gpu_pro"]),
         ("Customers and billing", "A cycle below the SLA pays half and counts a breach; after 3 breaches the customer leaves.",
          ["billing_console", "contract_basic", "contract_business", "contract_enterprise", "contract_burst", "contract_storage", "hardware_supplier"]),
         ("DataCoin", "Mining GPUs leave autocrafting and run up to 1.5x hotter; coins sell for emeralds or buy parts in the shop.",
          ["crypto_console", "datacoin", "wallet"]),
     ]},
    {"title": "Storage", "image": ("gui_array.png", "A Storage Array running RAID 5"),
     "intro": ["Items and fluids live inside the drives themselves, so a drive keeps its contents when it leaves the rack. "
               "There are three places to put drives: the data bays of a server, a Storage Array that joins 12 drives into one RAID "
               "volume, and a Tape Library for cold archive.",
               "Fluids are stored like items: 1000 mB of a fluid take the room of one item."],
     "facts": ["HDD: 8 192 items, 32 types · SSD: 32 768, 63 types · NVMe: 131 072, 63 types · LTO tape: 1 M items.",
               "RAID 0, 1, 5, 6 and 10 with hot spares and automatic rebuilds; a degraded array runs at half speed.",
               "A failed array loses nothing while you can give its original drives back.",
               "Tapes do not heat up, but the library's robot is slow."],
     "subs": [
         ("Drives", "Faster drives hold more and run hotter.", ["hdd_drive", "ssd_drive", "nvme_drive"]),
         ("Storage Array", "", ["storage_array"]),
         ("Tape archive", "", ["tape_library", "lto_tape"]),
     ]},
    {"title": "SAN and access control", "image": ("gui_san_hosts.png", "SAN Console: which host sees which LUN"),
     "intro": ["The SAN decides who sees what. Storage devices (servers, arrays, tape libraries) are placed in up to 8 LUNs; hosts "
               "(terminals, modules, the Access Port, the Level Emitter, the cloud gateway and the autocrafting engine) are mapped to "
               "the LUNs they may use.",
               "The same console holds the network's owner and members: only they can open, break or connect to the network's blocks."],
     "facts": ["requireMapping = false (config) lets every host see everything, as in simpler storage mods.",
               "Keep a vault: a LUN the autocrafting engine is not mapped to is never spent on crafts.",
               "Operators (permission level 2) always pass; networks without an owner are open until someone claims them."],
     "subs": [("SAN Console", "", ["san_console"])]},
    {"title": "Logistics and automation", "image": ("gui_craft.png", "Autocrafting tab of the terminal"),
     "intro": ["Modules move items and fluids between the network and the block they are mounted on; the Access Port opens the "
               "whole network to pipes and other mods. Every module has a 9-slot filter (by item or by tag, whitelist or blacklist) "
               "with an amount per slot, and can follow a redstone signal.",
               "Autocrafting plans whole recipe trees, runs crafting-table recipes on CPU and GPU time, and drives furnaces, this "
               "mod's machines and other mods' machines through a Machine Interface."],
     "facts": ["Import: an amount leaves that many items in the source. Export: an amount keeps that many in the target.",
               "Up to ioItemsPerOperation items (64) and ioFluidPerOperation mB (1000) per operation.",
               "Autocrafting recurses 12 levels and picks the recipe whose ingredients you have.",
               "The Stock Keeper counts queued jobs, so it never over-orders.",
               "Processing Patterns teach autocrafting any machine recipe, fluids included, through a Pattern Provider."],
     "subs": [
         ("Moving items and fluids", "", ["import_bus", "export_bus", "access_port"]),
         ("Redstone", "", ["level_emitter"]),
         ("Autocrafting", "", ["machine_interface", "stock_keeper", "pattern_provider", "processing_pattern"]),
     ]},
    {"title": "Cloud and wireless", "image": ("gui_wireless.png", "The Wireless Terminal in hand"),
     "intro": ["A Cloud Gateway publishes the network so terminals can reach it from anywhere, other dimensions included. "
               "Each action waits for a round trip and costs FE, so the cloud is for reaching the network, not for moving bulk."],
     "facts": ["Cloud action: 0.3 s in the same dimension, 1 s across dimensions, 200 FE each.",
               "Wireless Terminal within 64 blocks of the gateway: no wait and 20 FE per action.",
               "With a gateway, the network keeps the chunks of all its blocks loaded."],
     "subs": [("Gateway and terminals", "", ["cloud_gateway", "cloud_terminal", "cloud_link_card", "wireless_terminal"])]},
    {"title": "Power", "image": None,
     "intro": ["Network blocks and machines run on FE. The mod brings its own generator, cable and UPS so it plays without an energy "
               "mod, and it takes FE from any other mod's cables too."],
     "facts": ["A Combustion Generator makes 60 FE/t; one coal is 96 000 FE.",
               "Generators feed machines and controllers first; only the surplus charges the batteries.",
               "Without power the network goes offline: items stay safe on the drives but are not visible."],
     "subs": [("Generation and storage", "", ["combustion_generator", "battery_bank", "power_cable", "creative_power"])]},
    {"title": "Cooling", "image": ("shot_hot_aisle.png", "Hot aisle between two rows of racks"),
     "intro": ["Every drive, CPU and RAM stick heats its rack or array. Above 70 °C a rack stops taking new items; at 100 °C it goes "
               "critical (in HARDCORE, drives corrupt and CPUs burn). Lay racks out in hot and cold aisles like a real datacenter: "
               "a rack that breathes another rack's exhaust runs 25 % hotter.",
               "Cooling scales from in-row fans to chillers, a cooling tower and immersion tanks. Containment Panels over the "
               "aisles make air cooling 25 % better per contained aisle."],
     "facts": ["A Cooling Fan removes 0.05 °/tick at full strength (facing the same way as the rack).",
               "8 servers with an 8-core CPU, 16 GB and 2 HDDs reach 70 °C in ~27 s without cooling; 2 fans keep them stable.",
               "The NOC display shows the PUE: total power over IT power."],
     "subs": [
         ("Air", "", ["cooling_fan", "containment_panel"]),
         ("Chillers and the cooling tower", "", ["chiller", "cooling_tower_controller", "tower_casing", "tower_fan"]),
         ("Immersion", "", ["immersion_tank", "dielectric_coolant"]),
     ]},
    {"title": "Production machines", "image": ("shot_machines.png", "A row of production machines"),
     "intro": ["Single-block machines turn ores into the metals, plates, wires and parts of the hardware. Each takes FE, has its "
               "own GUI with progress and by-product slots, and can be driven by autocrafting through a Machine Interface."],
     "facts": ["Draw from 16 FE/t (crusher) to 128 FE/t (assembler, for the hardest recipes).",
               "machineSpeed (config) speeds up every machine.",
               "In SIMPLE recipe mode, components are crafted on the crafting table and the chip chain is optional."],
     "subs": [("Machines", "", gp.MACHINES)]},
    {"title": "Multiblocks", "image": ("shot_multiblocks.png", "Arc furnace and lithography cleanroom"),
     "intro": ["The heavy steps of the chip chain need structures: the Electric Arc Furnace, the Crystal Puller and the Lithography "
               "Cleanroom. The Cooling Tower is a multiblock too. Build the structure around its controller; the controller's screen "
               "points to the first missing block. The blueprints are at the end of this chapter."],
     "facts": ["Arc furnace 120 FE/t · Crystal puller 200 FE/t · Cleanroom 400 FE/t · Cooling tower 100 FE/t.",
               "The cleanroom's lens (DUV or EUV) sets the quality of every wafer it exposes."],
     "subs": [
         ("Controllers", "", [m + "_controller" for m in gp.MULTIBLOCKS]),
         ("Structure blocks", "", gp.CASINGS),
     ], "blueprints": True},
    {"title": "Chip fabrication", "image": ("gui_lithography.png", "The lithography cleanroom exposing a wafer"),
     "intro": ["In REALISTIC mode (the default) every CPU, GPU, memory and flash chip comes out of a semiconductor fab you build: "
               "quartz becomes silicon, silicon becomes a single crystal, the crystal is sliced into wafers, wafers are exposed, "
               "etched, cut into dies, packaged and finally tested.",
               "Testing is binning: the same package can come out as a 64-core CPU or as scrap. The odds follow the quality the "
               "wafer got from the lens, 40 % with DUV and 85 % with EUV."],
     "steps": [
         ("Silicon", "Quartz + coal dust → arc furnace → metallurgical silicon → reactor → polysilicon → crystal puller → boule → saw → 8 wafers."),
         ("Lithography", "Wafer + photoresist in the cleanroom, with the chip's photomask in the tool slot → exposed wafer."),
         ("Etch and cut", "Chemical reactor with sulfuric acid → etched wafer → wafer saw → dies (some become scrap)."),
         ("Package and test", "Assembler: die + circuit board + gold wire + solder → package. Chip tester: binning."),
     ],
     "facts": [], "subs": [
         ("Silicon", "", ["metallurgical_silicon", "polysilicon", "silicon_boule", "silicon_wafer", "silicon_scrap"]),
         ("Chemicals", "", ["sulfuric_acid", "photoresist"]),
         ("Photomasks", "One per chip family, made from a blank photomask.", ["blank_photomask"] + [f"photomask_{c}" for c in gp.CHIPS]),
         ("Wafers", "Exposed in the cleanroom, then etched in the chemical reactor.",
          [f"{p}_{c}" for c in gp.CHIPS for p in ("exposed_wafer", "etched_wafer")]),
         ("Dies", "", [f"{c}_die" for c in gp.CHIPS]),
         ("Packages and tested chips", "", gp.PACKAGES),
     ]},
    {"title": "Components", "image": None,
     "intro": ["The parts that go into servers, drives and cooling blocks, made in the alloy furnace, the chemical reactor and the "
               "assembler."],
     "facts": [], "subs": [
         ("Circuit boards", "", ["fiberglass_sheet", "copper_clad_board", "circuit_board"]),
         ("Hardware parts", "", ["heatsink", "fan_module", "psu_module", "hdd_platter", "hdd_motor"]),
     ]},
    {"title": "Ores and metals", "image": None,
     "intro": ["Three new ores generate in the world: tin, silver and bauxite. The crusher doubles every ore into dust; the alloy "
               "furnace makes bronze, steel, electrum and solder; the metal press and the wiremill shape the metals. All items carry "
               "the common c: tags, so other mods' metals work in these recipes too."],
     "facts": ["Tin: Y -24 to 96, stone pickaxe · Silver: Y -64 to 32, iron pickaxe · Bauxite: Y 32 to 128, stone pickaxe.",
               "Aluminium only comes from the arc furnace."],
     "subs": [
         ("Ores", "", [f"{m}_ore" for m in gp.ORE_METALS] + [f"deepslate_{m}_ore" for m in gp.ORE_METALS]),
         ("Raw materials", "", ["raw_" + m for m in gp.ORE_METALS]),
         ("Ingots", "", [m + "_ingot" for m in gp.INGOTS]),
         ("Dusts", "", [m + "_dust" for m in gp.DUSTS]),
         ("Plates", "", [m + "_plate" for m in gp.PLATES]),
         ("Wires", "", [m + "_wire" for m in gp.WIRES]),
         ("Storage blocks", "", [m + "_block" for m in gp.STORAGE_BLOCKS]),
     ]},
]

# ----------------------------------------------------------------------------- PDF


def wrap(c, s, font, size, width):
    lines, line = [], ""
    for w in s.split():
        t = (line + " " + w).strip()
        if c.stringWidth(t, font, size) > width and line:
            lines.append(line)
            line = w
        else:
            line = t
    if line:
        lines.append(line)
    return lines


class Doc:
    def __init__(self, path, pages=None):
        self.c = canvas.Canvas(path, pagesize=A4)
        self.c.setTitle(tx("doc_title"))
        self.c.setAuthor("ZetrixPT")
        self.W, self.H = A4
        self.M = 16 * mm
        self.y = 0
        self.page = 0
        self.section = ""
        self.known = pages or {}  # bookmark key -> page, from the first pass
        self.pages = {}

    def new_page(self):
        if self.page:
            self.c.showPage()
        self.page += 1
        c = self.c
        c.setFillColor(ACCENT)
        c.rect(0, self.H - 4, self.W, 4, stroke=0, fill=1)
        c.setFont("Segoe", 8)
        c.setFillColor(DIM)
        c.drawString(self.M, 10 * mm, tx("footer", v=VERSION))
        c.drawRightString(self.W - self.M, 10 * mm, f"{self.section}   ·   {self.page}")
        self.y = self.H - self.M

    def mark(self, key, title, level):
        """A PDF bookmark (outline entry) here, remembered for the contents page."""
        self.c.bookmarkHorizontal(key, 0, self.y + 10)
        self.c.addOutlineEntry(title, key, level)
        self.pages[key] = self.page

    def need(self, h):
        if self.y - h < 18 * mm:
            self.new_page()

    def img(self, pil, x, y_top, w):
        h = w * pil.height / pil.width
        self.c.drawImage(ImageReader(pil), x, y_top - h, w, h, mask="auto")
        return h

    def text(self, s, x, size=10, font="Segoe", color=DARK, width=None, leading=1.35):
        """Wrapped text from self.y downwards; advances y."""
        c = self.c
        width = width or (self.W - self.M - x)
        for line in wrap(c, s, font, size, width):
            self.need(size * 1.4)
            c.setFont(font, size)
            c.setFillColor(color)
            c.drawString(x, self.y - size, line)
            self.y -= size * leading


def cover(doc):
    doc.section = tx("cover")
    doc.new_page()
    c = doc.c
    c.setFillColor(DARK)
    c.rect(0, doc.H - 95 * mm, doc.W, 95 * mm - 4, stroke=0, fill=1)
    c.setFillColor(colors.white)
    c.setFont("SegoeB", 34)
    c.drawString(doc.M, doc.H - 40 * mm, "Advanced Datacenter")
    c.setFont("Segoe", 15)
    c.drawString(doc.M, doc.H - 52 * mm, tx("subtitle"))
    c.setFont("Segoe", 10)
    c.setFillColor(colors.HexColor("#8D9AA8"))
    c.drawString(doc.M, doc.H - 62 * mm, tx("byline", v=VERSION))
    shot = os.path.join(SHOTS, "shot_front_day.png")
    if os.path.exists(shot):
        doc.img(Image.open(shot).convert("RGB"), doc.M, doc.H - 100 * mm, doc.W - 2 * doc.M)
    doc.y = doc.H - 100 * mm - (doc.W - 2 * doc.M) * 900 / 1600 - 8 * mm
    doc.text(tx("intro"), doc.M, 11)
    doc.y -= 4 * mm
    doc.text(tx("how_to_read"), doc.M, 9.5, color=DIM)


def toc(doc):
    doc.section = tx("contents")
    doc.new_page()
    c = doc.c
    c.setFont("SegoeB", 20)
    c.setFillColor(DARK)
    c.drawString(doc.M, doc.y - 20, tx("contents"))
    doc.y -= 38

    def row(key, label, size, font, color, indent):
        doc.need(size * 1.6)
        page = doc.known.get(key)
        x = doc.M + indent
        c.setFont(font, size)
        c.setFillColor(color)
        c.drawString(x, doc.y - size, label)
        if page:
            ps = str(page)
            c.drawRightString(doc.W - doc.M, doc.y - size, ps)
            # dotted leader
            x0 = x + c.stringWidth(label, font, size) + 4
            x1 = doc.W - doc.M - c.stringWidth(ps, font, size) - 4
            c.setFillColor(colors.HexColor("#B8C1CA"))
            c.setFont("Segoe", size)
            dots = "." * max(0, int((x1 - x0) / c.stringWidth(".", "Segoe", size)))
            c.drawRightString(x1, doc.y - size, dots)
            c.linkRect("", key, (doc.M, doc.y - size - 2, doc.W - doc.M, doc.y + 2), relative=0, thickness=0)
        doc.y -= size * 1.5

    for i, ch in enumerate(CHAPTERS, 1):
        doc.need(40)
        doc.y -= 2
        row(f"ch{i}", f"{i}.  {ch['title']}", 11, "SegoeB", DARK, 0)
        for j, (sub, _, items) in enumerate(ch["subs"], 1):
            row(f"ch{i}s{j}", f"{sub}  ({len(items)})", 8.5, "Segoe", DIM, 8 * mm)
        if ch.get("blueprints"):
            row(f"ch{i}bp", tx("blueprints"), 8.5, "Segoe", DIM, 8 * mm)
    doc.y -= 3
    row("ref", tx("reference"), 11, "SegoeB", DARK, 0)


def chapter_header(doc, i, ch):
    doc.section = ch["title"]
    doc.new_page()
    c = doc.c
    band = 26 * mm
    c.setFillColor(DARK)
    c.rect(0, doc.H - 4 - band, doc.W, band, stroke=0, fill=1)
    c.setFillColor(ACCENT)
    c.setFont("SegoeB", 11)
    c.drawString(doc.M, doc.H - 4 - 10 * mm, tx("chapter", n=i))
    c.setFillColor(colors.white)
    c.setFont("SegoeB", 24)
    c.drawString(doc.M, doc.H - 4 - 20 * mm, ch["title"])
    doc.y = doc.H - 4 - band
    doc.mark(f"ch{i}", f"{i}. {ch['title']}", 0)
    doc.y -= 8 * mm
    for p in ch["intro"]:
        doc.text(p, doc.M, 10.5, leading=1.42)
        doc.y -= 3 * mm
    label_w = max([c.stringWidth(st, "SegoeB", 10) for st, _ in ch.get("steps", [])] + [0]) + 5 * mm
    for t, s in ch.get("steps", []):
        doc.need(26)
        top = doc.y
        c.setFont("SegoeB", 10)
        c.setFillColor(ACCENT)
        c.drawString(doc.M, doc.y - 10, t)
        doc.text(s, doc.M + label_w, 9.5)
        doc.y = min(doc.y, top - 14) - 4
    if ch.get("steps"):
        doc.y -= 2 * mm
    if ch["facts"]:
        width = doc.W - 2 * doc.M
        lines = [wrap(c, f, "Segoe", 9.5, width - 14 * mm) for f in ch["facts"]]
        h = 12 * mm + sum(len(l) for l in lines) * 9.5 * 1.38 + len(lines) * 2
        doc.need(h + 4)
        top = doc.y
        c.setFillColor(colors.HexColor("#EAF4F8"))
        c.rect(doc.M, top - h, width, h, stroke=0, fill=1)
        c.setFillColor(ACCENT)
        c.rect(doc.M, top - h, 1.2 * mm, h, stroke=0, fill=1)
        c.setFont("SegoeB", 10)
        c.setFillColor(DARK)
        c.drawString(doc.M + 6 * mm, top - 7 * mm, tx("key_facts"))
        y = top - 11 * mm
        for ls in lines:
            for k, line in enumerate(ls):
                c.setFont("Segoe", 9.5)
                c.setFillColor(DARK)
                if k == 0:
                    c.setFillColor(ACCENT)
                    c.drawString(doc.M + 6 * mm, y - 9.5, "•")
                    c.setFillColor(DARK)
                c.drawString(doc.M + 10 * mm, y - 9.5, line)
                y -= 9.5 * 1.38
            y -= 2
        doc.y = top - h - 6 * mm
    if ch.get("image"):
        f, caption = ch["image"]
        p = os.path.join(SHOTS, f)
        if os.path.exists(p):
            pil = Image.open(p).convert("RGB")
            w = doc.W - 2 * doc.M
            h = w * pil.height / pil.width
            if doc.y - h - 12 < 18 * mm:  # shrink to fit the page rather than leave it half empty
                h = max(50 * mm, doc.y - 12 - 18 * mm)
                w = h * pil.width / pil.height
            if doc.y - h - 12 >= 18 * mm:
                x = doc.M + (doc.W - 2 * doc.M - w) / 2
                doc.img(pil, x, doc.y, w)
                doc.y -= h + 2
                c.setFont("SegoeI", 8.5)
                c.setFillColor(DIM)
                c.drawCentredString(doc.W / 2, doc.y - 9, caption)
                doc.y -= 18


def sub_header(doc, i, j, title, intro):
    doc.need(48 * mm)
    c = doc.c
    doc.y -= 2 * mm
    c.setFillColor(ACCENT)
    c.rect(doc.M, doc.y - 15, 1.2 * mm, 15, stroke=0, fill=1)
    c.setFont("SegoeB", 14)
    c.setFillColor(DARK)
    c.drawString(doc.M + 4 * mm, doc.y - 13, title)
    doc.mark(f"ch{i}s{j}", title, 1)
    doc.y -= 22
    if intro:
        doc.text(intro, doc.M, 9.5, "SegoeI", DIM)
        doc.y -= 2 * mm
    c.setStrokeColor(colors.HexColor("#D5DAE0"))
    c.line(doc.M, doc.y, doc.W - doc.M, doc.y)
    doc.y -= 8


def entry(doc, path):
    item_id = "datacenter:" + path
    recipes = recipe_images(item_id)
    c = doc.c
    # keep the header, the description and the first recipe on one page
    width = doc.W - 2 * doc.M - 20 * mm
    head = 30 + len(wrap(c, D.get(path, ""), "Segoe", 9.5, width)) * 9.5 * 1.35
    uses = used_in(item_id)
    if uses:
        head += 1 + len(wrap(c, tx("used_in") + ", ".join(uses[:9]), "Segoe", 8.5, width)) * 8.5 * 1.35
    first = recipes[0][1].height * 0.6 + 30 if recipes else 0
    doc.need(max(17 * mm, head) + first + 6)
    top = doc.y
    doc.img(icon(item_id), doc.M, top, 16 * mm)
    c.setFont("SegoeB", 12)
    c.setFillColor(DARK)
    c.drawString(doc.M + 20 * mm, top - 13, name(item_id))
    c.setFont("SegoeI", 8.5)
    c.setFillColor(DIM)
    c.drawString(doc.M + 20 * mm, top - 24, item_id)
    doc.y = top - 30
    desc = D.get(path)
    if desc:
        doc.text(desc, doc.M + 20 * mm, 9.5)
    if uses:
        shown = uses if len(uses) <= 8 else uses[:8] + [tx("and_more", n=len(uses) - 8)]
        doc.y -= 1
        doc.text(tx("used_in") + ", ".join(shown), doc.M + 20 * mm, 8.5, color=ACCENT)
    doc.y = min(doc.y, top - 17 * mm) - 2
    if not recipes and path not in ("creative_power",) and not path.endswith("_ore"):
        doc.text(tx("no_recipe"), doc.M + 20 * mm, 8.5, "SegoeI", DIM)
    for label, img, text in recipes:
        scale = 0.6
        w = img.width * scale
        h = img.height * scale
        doc.need(h + 30)
        c.setFont("Segoe", 8)
        c.setFillColor(ACCENT)
        c.drawString(doc.M + 20 * mm, doc.y - 8, label)
        doc.y -= 11
        doc.img(img, doc.M + 20 * mm, doc.y, w)
        doc.y -= h + 2
        doc.text(text, doc.M + 20 * mm, 7.5, color=DIM)
        doc.y -= 4
    c.setStrokeColor(colors.HexColor("#E3E7EB"))
    c.line(doc.M + 20 * mm, doc.y - 2, doc.W - doc.M, doc.y - 2)
    doc.y -= 10


def blueprints(doc, key):
    doc.need(80 * mm)
    c = doc.c
    doc.y -= 2 * mm
    c.setFillColor(ACCENT)
    c.rect(doc.M, doc.y - 15, 1.2 * mm, 15, stroke=0, fill=1)
    c.setFont("SegoeB", 14)
    c.setFillColor(DARK)
    c.drawString(doc.M + 4 * mm, doc.y - 13, tx("blueprints"))
    doc.mark(key, tx("blueprints"), 1)
    doc.y -= 22
    doc.text(tx("blueprints_hint"), doc.M, 9.5, "SegoeI", DIM)
    doc.y -= 6
    cell = 5.2 * mm
    colours = {"H": "#8A3A2A", "E": "#202024", "C": "#2FD4FF", ".": "#FFFFFF", "K": "#E08040", "Q": "#EFEAE0",
               "G": "#BEE3EE", "R": "#E8ECF0", "W": "#C9D3DC", "F": "#F4F6F8", "L": "#9A5CE6", " ": "#FFFFFF", "T": "#9A9A96", "B": "#3F76E4"}
    for key_mb, (title, layers, legend) in MB_INFO.items():
        title, legend = MB_TEXT.get(key_mb, (title, legend))
        size = len(layers[0]) * cell
        doc.need(size + 40)
        c.setFont("SegoeB", 12)
        c.setFillColor(DARK)
        c.drawString(doc.M, doc.y - 12, title)
        doc.y -= 20
        x = doc.M
        for li, layer in enumerate(layers):
            c.setFont("Segoe", 8)
            c.setFillColor(DIM)
            c.drawString(x, doc.y - 8, tx("layer", n=li + 1))
            for r, row in enumerate(layer):
                for col, ch in enumerate(row):
                    c.setFillColor(colors.HexColor(colours.get(ch, "#FFFFFF")))
                    c.setStrokeColor(colors.HexColor("#9AA4AE"))
                    c.rect(x + col * cell, doc.y - 12 - (r + 1) * cell, cell, cell, stroke=1, fill=1)
                    if ch.strip() and ch != ".":
                        c.setFillColor(colors.white if ch in "HEC" else DARK)
                        c.setFont("SegoeB", 7)
                        c.drawCentredString(x + col * cell + cell / 2, doc.y - 12 - (r + 1) * cell + 1.6 * mm, ch)
            x += size + 7 * mm
        doc.y -= 12 + len(layers[0]) * cell + 4
        doc.text(legend, doc.M, 8.5, color=DIM)
        doc.y -= 8


REFERENCE_EN = [
    ("Drives", [["Drive", "Items", "Types", "Heat", "FE/t"],
                ["HDD", "8 192", "32", "x1.0", "2"], ["SSD", "32 768", "63", "x0.6", "3"],
                ["NVMe", "131 072", "63", "x1.8", "5"], ["LTO tape", "1 000 000", "—", "none", "—"]], [40, 34, 26, 26, 26]),
    ("RAID levels (Storage Array)", [["Level", "Min. drives", "Usable", "Survives", "Write speed"],
                                     ["RAID 0", "2", "n", "0 failures", "n"], ["RAID 1", "2", "1", "n-1", "1"],
                                     ["RAID 5", "3", "n-1", "1", "n/4"], ["RAID 6", "4", "n-2", "2", "n/6"],
                                     ["RAID 10", "4 (even)", "n/2", "1 per pair", "n/2"]], [30, 30, 30, 40, 48]),
    ("Servers", [["Chassis", "Bays", "PCIe", "Heat", "Motherboard", "CPU", "DIMM"],
                 ["1U", "2", "0", "x1.3", "Single-socket", "1", "4"], ["2U", "4", "1", "x1.0", "Dual-socket", "2", "8"],
                 ["4U", "8", "2", "x0.8", "", "", ""]], [22, 18, 16, 18, 40, 18, 18]),
    (None, [["CPU", "Cores", "Heat", "Power", "Operating system", "Role"],
            ["8-core", "8", "x1", "x1", "Storage", "serves its data drives"],
            ["16-core", "16", "x2", "x2", "Compute", "CPU, RAM and GPU for crafting"],
            ["64-core", "64", "x5", "x4", "Hypervisor", "both, at 75 %"]], [22, 16, 16, 16, 34, 74]),
    ("Heat states", [["State", "When", "Effect"],
                     ["Online", "< 70 °C", "normal"],
                     ["Throttled", ">= 70 °C", "takes no new items; still readable"],
                     ["Critical", ">= 100 °C", "CASUAL: shuts down · HARDCORE: drives corrupt, CPUs burn"]], [30, 30, 118]),
    ("Machines (power draw)", [["Machine", "FE/t", "Machine", "FE/t"],
                               ["Crusher / Wiremill", "16", "Arc Furnace", "120"],
                               ["Metal Press / Chip Tester", "20", "Crystal Puller", "200"],
                               ["Alloy Furnace / Wafer Saw", "24", "Lithography Cleanroom", "400"],
                               ["Chemical Reactor", "30-40", "Chiller", "80"],
                               ["Immersion Tank", "10", "Cooling Tower", "100"],
                               ["Assembler", "24-128", "Generator (produces)", "60"]], [55, 25, 55, 25]),
    ("Main options (config/datacenter-common.toml)", [["Option", "Default", "Effect"],
        ["recipeMode", "REALISTIC", "SIMPLE brings back crafting-table recipes for components"],
        ["[san] requireMapping", "true", "false: every host sees all storage"],
        ["difficulty", "CASUAL", "HARDCORE: overheating corrupts drives and burns CPUs"],
        ["[machines] machineSpeed", "1.0", "machine speed multiplier"],
        ["[machines] duv/euvQuality", "40 / 85", "lithography quality (decides binning)"],
        ["[compute] osInstallSeconds", "20", "OS install time"],
        ["ioItemsPerOperation", "64", "items a module moves per operation"],
        ["ioFluidPerOperation", "1000", "fluid (mB) a module moves per operation"],
        ["sounds", "true", "the mod's own sounds (alarms, job done)"]], [52, 24, 102]),
]
REFERENCE = REFERENCE_EN


def reference(doc):
    doc.section = tx("quick_reference")
    doc.new_page()
    c = doc.c
    doc.mark("ref", tx("reference"), 0)

    def h(title):
        doc.need(40)
        c.setFont("SegoeB", 13)
        c.setFillColor(DARK)
        c.drawString(doc.M, doc.y - 13, title)
        doc.y -= 20

    def table(rows, widths):
        for i, row in enumerate(rows):
            doc.need(14)
            x = doc.M
            if i == 0 or i % 2 == 0:
                c.setFillColor(colors.HexColor("#E8EEF3" if i == 0 else "#F6F8FA"))
                c.rect(doc.M, doc.y - 12, sum(widths), 13, stroke=0, fill=1)
            for cell, wdt in zip(row, widths):
                c.setFont("SegoeB" if i == 0 else "Segoe", 8.5)
                c.setFillColor(DARK)
                c.drawString(x + 3, doc.y - 9, str(cell))
                x += wdt
            doc.y -= 13
        doc.y -= 8

    c.setFont("SegoeB", 20)
    c.setFillColor(DARK)
    c.drawString(doc.M, doc.y - 20, tx("reference"))
    doc.y -= 36
    for title, rows, widths in REFERENCE:
        if title:
            h(title)
        table(rows, [w * mm for w in widths])


CHAPTERS_EN = CHAPTERS
D_EN = D
MB_TEXT = {}


def use(lang):
    """Points every text the page uses at one language."""
    global LANG, MC_LANG, D, CHAPTERS, UI, REFERENCE, MB_TEXT
    if lang == "en":
        LANG, MC_LANG, D, CHAPTERS, UI, REFERENCE, MB_TEXT = EN, MC_LANG_EN, D_EN, CHAPTERS_EN, UI_EN, REFERENCE_EN, {}
        return
    import catalog_pt as pt
    LANG = json.load(open(os.path.join(ASSETS, "lang", "pt_pt.json"), encoding="utf-8"))
    MC_LANG = mc_lang("pt_pt")
    D = dict(pt.D)
    for k in gp.MACHINES + [m + "_controller" for m in gp.MULTIBLOCKS]:
        key = "tooltip.datacenter.machine." + k.replace("_controller", "")
        if key in LANG:
            D[k] = LANG[key]
    pt.families(gp, D)
    missing = sorted({p for ch in CHAPTERS_EN for _, _, items in ch["subs"] for p in items if p in D_EN and p not in D})
    if missing:
        print("WARNING: no Portuguese description for", missing)
    if len(pt.CHAPTERS) != len(CHAPTERS_EN):
        raise SystemExit("catalog_pt.CHAPTERS must have one entry per chapter")
    CHAPTERS = []
    for en, tr in zip(CHAPTERS_EN, pt.CHAPTERS):
        if len(tr["subs"]) != len(en["subs"]):
            raise SystemExit(f"catalog_pt: chapter {tr['title']} needs {len(en['subs'])} subsections")
        ch = dict(en, title=tr["title"], intro=tr["intro"], facts=tr["facts"], steps=tr.get("steps", []),
                  subs=[(st, si, items) for (st, si), (_, _, items) in zip(tr["subs"], en["subs"])])
        if en.get("image"):
            ch["image"] = (en["image"][0], tr["caption"])
        CHAPTERS.append(ch)
    UI, REFERENCE, MB_TEXT = pt.UI, pt.REFERENCE, pt.MULTIBLOCKS


def build(path, known=None):
    doc = Doc(path, known)
    cover(doc)
    toc(doc)
    for i, ch in enumerate(CHAPTERS, 1):
        chapter_header(doc, i, ch)
        for j, (sub, intro, items) in enumerate(ch["subs"], 1):
            sub_header(doc, i, j, sub, intro)
            for p in items:
                entry(doc, p)
        if ch.get("blueprints"):
            blueprints(doc, f"ch{i}bp")
    reference(doc)
    doc.c.showOutline()
    doc.c.save()
    return doc


def main():
    listed = [p for ch in CHAPTERS for _, _, items in ch["subs"] for p in items]
    dup = sorted({p for p in listed if listed.count(p) > 1})
    if dup:
        raise SystemExit(f"listed twice: {dup}")
    models = {os.path.basename(f)[:-5] for f in glob.glob(os.path.join(ASSETS, "models", "item", "*.json"))}
    hidden = {"fluid_drop"}
    missing = sorted(models - set(listed) - hidden)
    if missing:
        print("WARNING: items missing from the catalogue:", missing)
    for lang in LANGS:
        use(lang)
        first = build(io.BytesIO())             # first pass: find the page of every chapter and section
        doc = build(OUTS[lang], first.pages)    # second pass: the contents page shows them
        print("catalogue written:", OUTS[lang], doc.page, "pages")


if __name__ == "__main__":
    main()
