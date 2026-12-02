"""Builds docs/Advanced-Datacenter-Catalog.pdf (English): every block and item of the mod with its icon, description and recipes.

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
OUT = os.path.join(ROOT, "docs", "Advanced-Datacenter-Catalog.pdf")
# the version printed on the catalogue: the first argument (e.g. 0.7, for a release not yet bumped), else gradle.properties
VERSION = sys.argv[1] if len(sys.argv) > 1 else ".".join(re.search(r"^mod_version=(\S+)", open(os.path.join(ROOT, "gradle.properties"),
    encoding="utf-8").read(), re.M).group(1).split(".")[:2])
MC_JAR = glob.glob(os.path.join(ROOT, "build", "moddev", "artifacts", "*client-extra*.jar"))

LANG = json.load(open(os.path.join(ASSETS, "lang", "en_us.json"), encoding="utf-8"))
EN = json.load(open(os.path.join(ASSETS, "lang", "en_us.json"), encoding="utf-8"))
mc = zipfile.ZipFile(MC_JAR[0]) if MC_JAR else None
MC_LANG = json.loads(mc.read("assets/minecraft/lang/en_us.json")) if mc else {}

pdfmetrics.registerFont(TTFont("Segoe", "C:/Windows/Fonts/segoeui.ttf"))
pdfmetrics.registerFont(TTFont("SegoeB", "C:/Windows/Fonts/segoeuib.ttf"))
pdfmetrics.registerFont(TTFont("SegoeI", "C:/Windows/Fonts/segoeuii.ttf"))
PIL_FONT = ImageFont.truetype("C:/Windows/Fonts/segoeuib.ttf", 13)
PIL_SMALL = ImageFont.truetype("C:/Windows/Fonts/segoeui.ttf", 11)

ACCENT = colors.HexColor("#1F9FC4")
DARK = colors.HexColor("#1C2128")
DIM = colors.HexColor("#5E6B78")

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
        n += " (any)"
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
        ins += f"   [tool: {ing_label(r['tool'])}]"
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
    sep = " or " if r.get("binning") else " + "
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
            img, label = crafting_image(r), "Crafting table"
        elif kind == "smelt":
            img, label = smelting_image(r), "Furnace / blast furnace"
        else:
            m = r["machine"]
            label = name("datacenter:" + (m + "_controller" if m in gp.MULTIBLOCKS else m))
            if r.get("binning"):
                label += " — binning (DUV / EUV)"
            img = processing_image(r)
        if mode:
            label += "  [" + ("SIMPLE" if mode == "simple" else "REALISTIC") + " mode only]"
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
    "manual": "A book with the basics of the mod: power, network, servers, SAN, heat, storage, automation and more.",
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

SECTIONS = [
    ("Network and storage", ["controller", "fiber_cable", "terminal", "server_rack", "storage_array", "tape_library",
                              "san_console", "noc_display", "import_bus", "export_bus", "machine_interface", "access_port", "level_emitter", "stock_keeper", "cloud_gateway",
                              "cloud_terminal", "cloud_link_card", "wireless_terminal", "manual", "cooling_fan",
                              "creative_power"]),
    ("Servers and components", ["server_1u", "server_2u", "server_4u", "motherboard_single", "motherboard_dual", "os_compute",
                                  "os_storage", "os_hypervisor", "cpu_basic", "cpu_pro", "cpu_extreme", "ram_16gb", "ram_64gb",
                                  "ram_16gb_ecc", "ram_64gb_ecc", "gpu_basic", "gpu_pro", "hdd_drive", "ssd_drive",
                                  "nvme_drive", "lto_tape", "circuit_board"]),
    ("Power and cooling", ["combustion_generator", "battery_bank", "power_cable", "chiller", "immersion_tank",
                           "cooling_tower_controller", "tower_casing", "tower_fan", "dielectric_coolant"]),
    ("Machines", gp.MACHINES),
    ("Multiblocks", [m + "_controller" for m in gp.MULTIBLOCKS] + gp.CASINGS),
    ("Chip fabrication", gp.INTERMEDIATES + [f"{p}_{c}" for c in gp.CHIPS for p in ("photomask", "exposed_wafer", "etched_wafer")]
     + [f"{c}_die" for c in gp.CHIPS] + gp.PACKAGES),
    ("Ores and metals", [f"{m}_ore" for m in gp.ORE_METALS] + [f"deepslate_{m}_ore" for m in gp.ORE_METALS]
     + ["raw_" + m for m in gp.ORE_METALS] + [m + "_ingot" for m in gp.INGOTS] + [m + "_dust" for m in gp.DUSTS]
     + [m + "_plate" for m in gp.PLATES] + [m + "_wire" for m in gp.WIRES] + [m + "_block" for m in gp.STORAGE_BLOCKS]),
]

# ----------------------------------------------------------------------------- PDF


class Doc:
    def __init__(self, path):
        self.c = canvas.Canvas(path, pagesize=A4)
        self.c.setTitle("Advanced Datacenter — Catalog of blocks, items and recipes")
        self.c.setAuthor("ZetrixPT")
        self.W, self.H = A4
        self.M = 16 * mm
        self.y = 0
        self.page = 0
        self.section = ""

    def new_page(self):
        if self.page:
            self.c.showPage()
        self.page += 1
        c = self.c
        c.setFillColor(ACCENT)
        c.rect(0, self.H - 4, self.W, 4, stroke=0, fill=1)
        c.setFont("Segoe", 8)
        c.setFillColor(DIM)
        c.drawString(self.M, 10 * mm, f"Advanced Datacenter — catalog v{VERSION}")
        c.drawRightString(self.W - self.M, 10 * mm, f"{self.section}   ·   {self.page}")
        self.y = self.H - self.M

    def need(self, h):
        if self.y - h < 18 * mm:
            self.new_page()

    def img(self, pil, x, y_top, w):
        h = w * pil.height / pil.width
        self.c.drawImage(ImageReader(pil), x, y_top - h, w, h, mask="auto")
        return h

    def text(self, s, x, size=10, font="Segoe", color=DARK, width=None):
        """Wrapped text from self.y downwards; returns nothing, advances y."""
        c = self.c
        c.setFont(font, size)
        c.setFillColor(color)
        width = width or (self.W - self.M - x)
        words = s.split()
        line = ""
        for w in words:
            t = (line + " " + w).strip()
            if c.stringWidth(t, font, size) > width and line:
                self.need(size * 1.4)
                c.drawString(x, self.y - size, line)
                self.y -= size * 1.35
                line = w
            else:
                line = t
        if line:
            self.need(size * 1.4)
            c.drawString(x, self.y - size, line)
            self.y -= size * 1.35


def cover(doc):
    doc.section = "Cover"
    doc.new_page()
    c = doc.c
    c.setFillColor(DARK)
    c.rect(0, doc.H - 95 * mm, doc.W, 95 * mm - 4, stroke=0, fill=1)
    c.setFillColor(colors.white)
    c.setFont("SegoeB", 34)
    c.drawString(doc.M, doc.H - 40 * mm, "Advanced Datacenter")
    c.setFont("Segoe", 15)
    c.drawString(doc.M, doc.H - 52 * mm, "Catalog of blocks, items, recipes and machines")
    c.setFont("Segoe", 10)
    c.setFillColor(colors.HexColor("#8D9AA8"))
    c.drawString(doc.M, doc.H - 62 * mm, f"by ZetrixPT · Minecraft 1.21.1 / NeoForge · version {VERSION}")
    shot = os.path.join(ROOT, "docs", "wiki", "images", "screenshots", "shot_front_day.png")
    if os.path.exists(shot):
        doc.img(Image.open(shot).convert("RGB"), doc.M, doc.H - 100 * mm, doc.W - 2 * doc.M)
    doc.y = doc.H - 100 * mm - (doc.W - 2 * doc.M) * 900 / 1600 - 8 * mm
    intro = ("Advanced Datacenter is a digital storage mod built like a real datacenter: racks of bare-metal servers with a "
             "motherboard, CPUs, RAM and an operating system; storage arrays with RAID; tape libraries; a SAN with volumes and "
             "mapping; hot/cold aisles, chillers, immersion and the PUE metric; cloud terminals in any dimension. Everything is produced through GregTech-style production chains, from tin ore "
             "to a CPU binned in a lithography cleanroom.")
    doc.text(intro, doc.M, 11)
    doc.y -= 4 * mm
    doc.text("How to read this catalog: every entry shows the icon, the name and registry id, a description and every recipe "
             "that makes it. Recipes marked [SIMPLE mode only] or [REALISTIC mode only] depend on the recipeMode option. Machine "
             "recipes show time and FE/t; the line under each recipe lists the ingredients, and for binning the odds with a "
             "DUV / EUV lens.", doc.M, 9.5, color=DIM)


def overview(doc):
    doc.section = "Overview"
    doc.new_page()
    c = doc.c
    c.setFont("SegoeB", 18)
    c.setFillColor(DARK)
    c.drawString(doc.M, doc.y - 18, "Overview")
    doc.y -= 30
    pages = [
        ("Machine hall", "shot_production.png"), ("Multiblocks: arc furnace and cleanroom", "shot_multiblocks.png"),
        ("Bare-metal server", "gui_server.png"), ("SAN console", "gui_san.png"),
    ]
    w = (doc.W - 2 * doc.M - 6 * mm) / 2
    for i, (label, f) in enumerate(pages):
        p = os.path.join(ROOT, "docs", "wiki", "images", "screenshots", f)
        if not os.path.exists(p):
            continue
        x = doc.M + (i % 2) * (w + 6 * mm)
        if i % 2 == 0 and i:
            doc.y -= h + 12 * mm
        h = doc.img(Image.open(p).convert("RGB"), x, doc.y, w)
        c.setFont("Segoe", 9)
        c.setFillColor(DIM)
        c.drawString(x, doc.y - h - 11, label)
    doc.y -= h + 16 * mm
    chain = [
        ("1. Ores", "Tin, silver and bauxite generate in the world; the crusher doubles every ore into dust."),
        ("2. Alloys and shapes", "Alloy furnace: bronze, steel, electrum, solder. Metal press: plates. Wiremill: wires."),
        ("3. Silicon", "Arc furnace: metallurgical silicon. Chemical reactor: polysilicon. Crystal puller: boule. Wafer saw: wafers."),
        ("4. Lithography", "Cleanroom with a photomask: exposed wafer (quality 40 % DUV or 85 % EUV). Reactor: etching. Saw: dies."),
        ("5. Package and test", "Assembler: packaging. Chip tester: binning into 8/16/64-core CPUs, embedded controllers or scrap."),
        ("6. Build the server", "Chassis + motherboard + CPU + RAM + boot drive, install the OS from USB media, map its LUN in the SAN console."),
    ]
    for t, s in chain:
        doc.need(30)
        c.setFont("SegoeB", 10)
        c.setFillColor(ACCENT)
        c.drawString(doc.M, doc.y - 10, t)
        doc.y -= 2
        save = doc.y
        doc.text(s, doc.M + 42 * mm, 9.5)
        doc.y = min(doc.y, save - 12) - 3


def entry(doc, path):
    item_id = "datacenter:" + path
    recipes = recipe_images(item_id)
    pt = name(item_id)
    en = en_name(path)
    # estimate height for keeping the header with the first recipe
    doc.need(70 if not recipes else 70 + 40)
    c = doc.c
    top = doc.y
    doc.img(icon(item_id), doc.M, top, 16 * mm)
    c.setFont("SegoeB", 12)
    c.setFillColor(DARK)
    c.drawString(doc.M + 20 * mm, top - 13, pt)
    if False:
        pass
    else:
        c.setFont("SegoeI", 8.5)
        c.setFillColor(DIM)
        c.drawString(doc.M + 20 * mm, top - 24, "datacenter:" + path)
    doc.y = top - 30
    desc = D.get(path)
    if desc:
        doc.text(desc, doc.M + 20 * mm, 9.5)
    doc.y = min(doc.y, top - 17 * mm) - 2
    if not recipes and path not in ("creative_power",) and not path.endswith("_ore"):
        doc.text("No recipe of its own: obtained as a by-product, by binning or from another machine.",
                 doc.M + 20 * mm, 8.5, "SegoeI", DIM)
    if path.endswith("_ore"):
        doc.text("Generates in the world (see Ores). Needs a " + ("iron" if "silver" in path else "stone") + " pickaxe; drops raw ore.",
                 doc.M + 20 * mm, 8.5, "SegoeI", DIM)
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
    c.setStrokeColor(colors.HexColor("#D5DAE0"))
    c.line(doc.M, doc.y - 2, doc.W - doc.M, doc.y - 2)
    doc.y -= 10


def multiblock_page(doc):
    doc.section = "Multiblock blueprints"
    doc.new_page()
    c = doc.c
    c.setFont("SegoeB", 18)
    c.setFillColor(DARK)
    c.drawString(doc.M, doc.y - 18, "Multiblock blueprints")
    doc.y -= 30
    doc.text("Layer 1 is the bottom one; the top row of each layer is the front (where the controller C faces). "
             "The controller's screen points out the first missing block.", doc.M, 9.5, color=DIM)
    doc.y -= 6
    cell = 5.2 * mm
    colours = {"H": "#8A3A2A", "E": "#202024", "C": "#2FD4FF", ".": "#FFFFFF", "K": "#E08040", "Q": "#EFEAE0",
               "G": "#BEE3EE", "R": "#E8ECF0", "W": "#C9D3DC", "F": "#F4F6F8", "L": "#9A5CE6", " ": "#FFFFFF", "T": "#9A9A96", "B": "#3F76E4"}
    for key, (title, layers, legend) in MB_INFO.items():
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
            c.drawString(x, doc.y - 8, f"Layer {li + 1}")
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


def reference(doc):
    doc.section = "Quick reference"
    doc.new_page()
    c = doc.c

    def h(t):
        doc.need(30)
        c.setFont("SegoeB", 13)
        c.setFillColor(DARK)
        c.drawString(doc.M, doc.y - 13, t)
        doc.y -= 20

    def table(rows, widths):
        for i, row in enumerate(rows):
            doc.need(14)
            x = doc.M
            if i == 0:
                c.setFillColor(colors.HexColor("#E8EEF3"))
                c.rect(doc.M, doc.y - 12, sum(widths), 13, stroke=0, fill=1)
            for cell, wdt in zip(row, widths):
                c.setFont("SegoeB" if i == 0 else "Segoe", 8.5)
                c.setFillColor(DARK)
                c.drawString(x + 3, doc.y - 9, str(cell))
                x += wdt
            doc.y -= 13
        doc.y -= 6

    c.setFont("SegoeB", 18)
    c.setFillColor(DARK)
    c.drawString(doc.M, doc.y - 18, "Quick reference")
    doc.y -= 32
    h("Ores")
    table([["Ore", "Height", "Pickaxe", "Used for"],
           ["Tin", "-24 to 96", "stone", "bronze, solder, casings"],
           ["Silver", "-64 to 32", "iron", "electrum, solder, photomasks, lenses"],
           ["Bauxite", "32 to 128", "stone", "aluminium (arc furnace only)"]], [35 * mm, 30 * mm, 25 * mm, 88 * mm])
    h("Machines (power draw)")
    table([["Machine", "FE/t", "Machine", "FE/t"],
           ["Crusher / Wiremill", "16", "Arc Furnace", "120"],
           ["Metal Press / Chip Tester", "20", "Crystal Puller", "200"],
           ["Alloy Furnace / Wafer Saw", "24", "Lithography Cleanroom", "400"],
           ["Chemical Reactor", "30-40", "Chiller", "80"],
           ["Immersion Tank", "10", "Cooling Tower", "100"],
           ["Assembler", "24-128", "Generator (produces)", "60"]], [55 * mm, 25 * mm, 55 * mm, 25 * mm])
    h("Servers")
    table([["Chassis", "Bays", "PCIe", "Heat", "Motherboard", "CPU", "DIMM"],
           ["1U", "2", "0", "x1.3", "Single-socket", "1", "4"],
           ["2U", "4", "1", "x1.0", "Dual-socket", "2", "8"],
           ["4U", "8", "2", "x0.8", "", "", ""]], [22 * mm, 18 * mm, 16 * mm, 18 * mm, 40 * mm, 18 * mm, 18 * mm])
    table([["Operating system", "Role"],
           ["Compute", "CPU, RAM and GPU for autocrafting; does not export drives"],
           ["Storage", "serves its data drives to the network"],
           ["Hypervisor", "both, at 75 %"]], [45 * mm, 133 * mm])
    h("Main options (config/datacenter-common.toml)")
    table([["Option", "Default", "Effect"],
           ["recipeMode", "REALISTIC", "SIMPLE brings back crafting-table recipes for components"],
           ["[san] requireMapping", "true", "false: every host sees all storage"],
           ["difficulty", "CASUAL", "HARDCORE: overheating corrupts drives and burns CPUs"],
           ["[machines] machineSpeed", "1.0", "machine speed multiplier"],
           ["[machines] duv/euvQuality", "40 / 85", "lithography quality (decides binning)"],
           ["[compute] osInstallSeconds", "20", "OS install time"]], [52 * mm, 24 * mm, 102 * mm])


def toc(doc):
    doc.section = "Contents"
    doc.new_page()
    c = doc.c
    c.setFont("SegoeB", 18)
    c.setFillColor(DARK)
    c.drawString(doc.M, doc.y - 18, "Contents")
    doc.y -= 34
    for title, items in SECTIONS:
        c.setFont("SegoeB", 11)
        c.setFillColor(ACCENT)
        c.drawString(doc.M, doc.y - 11, f"{title}  ({len(items)})")
        doc.y -= 16
        names = ", ".join(name("datacenter:" + p) for p in items)
        doc.text(names, doc.M + 4 * mm, 8.5, color=DIM)
        doc.y -= 6


def main():
    doc = Doc(OUT)
    cover(doc)
    toc(doc)
    overview(doc)
    reference(doc)
    multiblock_page(doc)
    for title, items in SECTIONS:
        doc.section = title
        doc.new_page()
        c = doc.c
        c.setFont("SegoeB", 20)
        c.setFillColor(DARK)
        c.drawString(doc.M, doc.y - 20, title)
        doc.y -= 34
        for p in items:
            entry(doc, p)
    doc.c.save()
    print("catalogue written:", OUT, doc.page, "pages")


if __name__ == "__main__":
    main()
