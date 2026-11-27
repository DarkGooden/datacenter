"""Generates textures, models, blockstates, recipes, loot tables, tags and lang files for the Datacenter mod.

Run from the project root:  python tools/generate_assets.py
Everything it writes lives under src/main/resources and can be regenerated at any time.
"""
import json
import math
import os
import random

from PIL import Image, ImageDraw

MODID = "datacenter"
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")
ASSETS = os.path.join(ROOT, "assets", MODID)
DATA = os.path.join(ROOT, "data")


def write_json(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")


def save(img, kind, name):
    path = os.path.join(ASSETS, "textures", kind, name + ".png")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)


# ----------------------------------------------------------------------------- textures

rng = random.Random(1337)


def noisy(base, amount=8, size=16):
    img = Image.new("RGBA", (size, size))
    px = img.load()
    for y in range(size):
        for x in range(size):
            d = rng.randint(-amount, amount)
            px[x, y] = tuple(max(0, min(255, c + d)) for c in base) + (255,)
    return img


def border(img, color, inset=0):
    d = ImageDraw.Draw(img)
    s = img.size[0] - 1 - inset
    d.rectangle([inset, inset, s, s], outline=color)
    return img


METAL = (43, 48, 56)
METAL_DARK = (24, 27, 32)
EDGE = (70, 78, 90)
CYAN = (47, 212, 255)


def tex_rack_side():
    img = noisy(METAL, 5)
    d = ImageDraw.Draw(img)
    for y in range(3, 13, 2):
        d.line([3, y, 12, y], fill=METAL_DARK + (255,))
    border(img, EDGE + (255,))
    return img


def tex_rack_top():
    img = noisy(METAL, 5)
    px = img.load()
    for y in range(2, 14, 3):
        for x in range(2, 14, 3):
            px[x, y] = (12, 14, 17, 255)
    border(img, EDGE + (255,))
    return img


def tex_rack_front():
    img = noisy((20, 23, 28), 3)
    d = ImageDraw.Draw(img)
    for i in range(4):
        top = round(16 - (14.5 - i * 3.5))
        d.rectangle([2, top, 13, top + 2], fill=(10, 12, 14, 255))
        d.line([2, top + 2, 13, top + 2], fill=(34, 39, 46, 255))
    border(img, EDGE + (255,))
    return img


def tex_rack_glass():
    img = Image.new("RGBA", (16, 16), (150, 205, 235, 45))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=(58, 64, 72, 255))
    for i in range(16):
        x, y = 3 + i // 2, 12 - i
        if 1 <= x <= 14 and 1 <= y <= 14:
            img.putpixel((x, y), (220, 240, 255, 90))
            if x + 1 <= 14:
                img.putpixel((x + 1, y), (200, 230, 250, 70))
    # handle
    d.line([13, 6, 13, 9], fill=(150, 158, 168, 255))
    return img


def tex_led():
    return Image.new("RGBA", (16, 16), (255, 255, 255, 255))


def tex_fiber_cable():
    img = Image.new("RGBA", (16, 16), (24, 150, 190, 255))
    px = img.load()
    for y in range(16):
        for x in range(16):
            c = 0.5 + 0.5 * math.sin((x + y) * 0.9)
            px[x, y] = (int(30 + 40 * c), int(170 + 60 * c), int(210 + 40 * c), 255)
    return img


def tex_fiber_core():
    img = Image.new("RGBA", (16, 16), (28, 33, 40, 255))
    d = ImageDraw.Draw(img)
    d.rectangle([4, 4, 11, 11], fill=(40, 190, 230, 255))
    d.rectangle([6, 6, 9, 9], fill=(190, 248, 255, 255))
    d.rectangle([0, 0, 15, 15], outline=(60, 68, 80, 255))
    return img


def tex_controller(on):
    img = noisy(METAL, 4)
    d = ImageDraw.Draw(img)
    d.rectangle([2, 2, 13, 13], fill=(14, 17, 21, 255))
    for y in range(3, 13, 3):
        for x in range(3, 13, 3):
            if on:
                c = CYAN if (x + y) % 2 == 0 else (120, 240, 255)
            else:
                c = (20, 60, 72)
            d.rectangle([x, y, x + 1, y + 1], fill=c + (255,))
    border(img, EDGE + (255,))
    return img


def tex_terminal_front():
    img = noisy(METAL, 4)
    d = ImageDraw.Draw(img)
    d.rectangle([1, 1, 14, 11], fill=(8, 22, 34, 255))
    for i, w in enumerate([9, 6, 10, 4]):
        d.line([3, 3 + i * 2, 3 + w, 3 + i * 2], fill=CYAN + (255,))
    d.rectangle([3, 13, 5, 14], fill=(60, 220, 110, 255))
    d.rectangle([10, 13, 12, 14], fill=(30, 36, 44, 255))
    border(img, EDGE + (255,))
    return img


def tex_terminal_side():
    img = noisy(METAL, 5)
    border(img, EDGE + (255,))
    return img


def tex_fan_side():
    img = noisy(METAL, 5)
    d = ImageDraw.Draw(img)
    for x in range(3, 13, 2):
        d.line([x, 3, x, 12], fill=METAL_DARK + (255,))
    border(img, EDGE + (255,))
    return img


def tex_fan_front():
    frames = 4
    scale = 8
    out = Image.new("RGBA", (16, 16 * frames))
    for f in range(frames):
        big = Image.new("RGBA", (16 * scale, 16 * scale), METAL + (255,))
        d = ImageDraw.Draw(big)
        c = 8 * scale
        d.ellipse([1 * scale, 1 * scale, 15 * scale, 15 * scale], fill=(12, 14, 17, 255))
        angle0 = f * (math.pi / 2) / frames
        for b in range(4):
            a = angle0 + b * math.pi / 2
            pts = []
            for t, r in [(-0.35, 1.5), (0.35, 1.5), (0.55, 6.3), (-0.05, 6.6)]:
                pts.append((c + math.cos(a + t) * r * scale, c + math.sin(a + t) * r * scale))
            d.polygon(pts, fill=(120, 130, 142, 255))
        d.ellipse([6 * scale, 6 * scale, 10 * scale, 10 * scale], fill=(70, 78, 90, 255))
        d.ellipse([7 * scale, 7 * scale, 9 * scale, 9 * scale], fill=CYAN + (255,))
        small = big.resize((16, 16), Image.LANCZOS)
        border(small, EDGE + (255,))
        out.paste(small, (0, 16 * f))
    return out


def tex_creative_power():
    img = noisy((70, 30, 100), 6)
    d = ImageDraw.Draw(img)
    d.polygon([(9, 1), (4, 9), (8, 9), (6, 15), (12, 6), (8, 6), (10, 1)], fill=(255, 220, 60, 255))
    border(img, (140, 80, 190, 255))
    return img


def tex_drive(body, label, accent):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([2, 3, 13, 12], fill=body + (255,), outline=(20, 22, 26, 255))
    d.rectangle([4, 5, 11, 8], fill=label + (255,))
    d.rectangle([11, 10, 12, 11], fill=accent + (255,))
    d.line([3, 12, 12, 12], fill=(30, 32, 38, 255))
    return img


def tex_nvme():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([1, 6, 14, 10], fill=(30, 90, 50, 255), outline=(15, 40, 25, 255))
    d.rectangle([3, 7, 6, 9], fill=(25, 25, 30, 255))
    d.rectangle([8, 7, 11, 9], fill=(25, 25, 30, 255))
    d.rectangle([12, 7, 12, 9], fill=(170, 71, 240, 255))
    for x in range(2, 14, 2):
        img.putpixel((x, 11), (230, 190, 60, 255))
    return img


def tex_circuit():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([1, 2, 14, 13], fill=(30, 110, 60, 255), outline=(15, 60, 30, 255))
    gold = (230, 190, 60, 255)
    d.line([3, 4, 8, 4], fill=gold)
    d.line([8, 4, 8, 9], fill=gold)
    d.line([3, 11, 12, 11], fill=gold)
    d.line([12, 6, 12, 11], fill=gold)
    d.rectangle([5, 6, 7, 9], fill=(25, 25, 30, 255))
    d.rectangle([10, 3, 12, 4], fill=(25, 25, 30, 255))
    return img


def textures():
    save(tex_rack_side(), "block", "rack_side")
    save(tex_rack_top(), "block", "rack_top")
    save(tex_rack_front(), "block", "rack_front")
    save(tex_rack_glass(), "block", "rack_glass")
    save(tex_led(), "block", "led")
    save(tex_fiber_cable(), "block", "fiber_cable")
    save(tex_fiber_core(), "block", "fiber_cable_core")
    save(tex_controller(False), "block", "controller_off")
    save(tex_controller(True), "block", "controller_on")
    save(tex_terminal_front(), "block", "terminal_front")
    save(tex_terminal_side(), "block", "terminal_side")
    save(tex_fan_side(), "block", "fan_side")
    save(tex_fan_front(), "block", "fan_front")
    write_json(os.path.join(ASSETS, "textures", "block", "fan_front.png.mcmeta"),
               {"animation": {"frametime": 1, "interpolate": False}})
    save(tex_creative_power(), "block", "creative_power")
    save(tex_drive((120, 128, 140), (200, 205, 215), (60, 220, 110)), "item", "hdd_drive")
    save(tex_drive((40, 110, 210), (210, 225, 245), (60, 220, 110)), "item", "ssd_drive")
    save(tex_nvme(), "item", "nvme_drive")
    save(tex_circuit(), "item", "circuit_board")


# ----------------------------------------------------------------------------- models & blockstates

GLOW = {"block_light": 15, "sky_light": 15}


def block_model(name, obj):
    write_json(os.path.join(ASSETS, "models", "block", name + ".json"), obj)


def item_model(name, obj):
    write_json(os.path.join(ASSETS, "models", "item", name + ".json"), obj)


def blockstate(name, obj):
    write_json(os.path.join(ASSETS, "blockstates", name + ".json"), obj)


def faces(texture, skip=(), extra=None):
    out = {}
    for f in ["north", "south", "east", "west", "up", "down"]:
        if f in skip:
            continue
        out[f] = {"texture": texture}
        if extra:
            out[f].update(extra)
    return out


def rack_models():
    textures_ = {
        "particle": f"{MODID}:block/rack_side",
        "side": f"{MODID}:block/rack_side",
        "top": f"{MODID}:block/rack_top",
        "front": f"{MODID}:block/rack_front",
        "glass": f"{MODID}:block/rack_glass",
    }
    body = {"from": [0, 0, 1], "to": [16, 16, 16], "faces": {
        "north": {"uv": [0, 0, 16, 16], "texture": "#front"},
        "south": {"texture": "#side", "cullface": "south"},
        "east": {"texture": "#side", "cullface": "east"},
        "west": {"texture": "#side", "cullface": "west"},
        "up": {"texture": "#top", "cullface": "up"},
        "down": {"texture": "#top", "cullface": "down"},
    }}
    frame = {"from": [0, 0, 0], "to": [16, 16, 1], "faces": {
        "east": {"texture": "#side", "cullface": "east"},
        "west": {"texture": "#side", "cullface": "west"},
        "up": {"texture": "#top", "cullface": "up"},
        "down": {"texture": "#top", "cullface": "down"},
    }}
    glass_closed = {"from": [0, 0, 0.25], "to": [16, 16, 0.25], "faces": {
        "north": {"uv": [0, 0, 16, 16], "texture": "#glass"},
    }}
    glass_open = {"from": [0, 0, -15], "to": [0.5, 16, 0], "faces": {
        "east": {"uv": [0, 0, 16, 16], "texture": "#glass"},
        "west": {"uv": [16, 0, 0, 16], "texture": "#glass"},
        "north": {"uv": [0, 0, 1, 16], "texture": "#side"},
        "up": {"uv": [0, 0, 1, 15], "texture": "#side"},
        "down": {"uv": [0, 0, 1, 15], "texture": "#side"},
    }}
    for name, glass in [("server_rack", glass_closed), ("server_rack_open", glass_open)]:
        block_model(name, {"parent": "minecraft:block/block", "render_type": "minecraft:translucent",
                           "textures": textures_, "elements": [body, frame, glass]})
    variants = {}
    for facing, y in [("north", 0), ("east", 90), ("south", 180), ("west", 270)]:
        for open_ in ["false", "true"]:
            m = {"model": f"{MODID}:block/server_rack" + ("_open" if open_ == "true" else "")}
            if y:
                m["y"] = y
            variants[f"facing={facing},open={open_}"] = m
    blockstate("server_rack", {"variants": variants})
    item_model("server_rack", {"parent": f"{MODID}:block/server_rack"})


def cable_models():
    core = {"from": [6, 6, 6], "to": [10, 10, 10], "shade": False, "neoforge_data": GLOW,
            "faces": faces("#core", extra={"neoforge_data": GLOW})}
    block_model("fiber_cable_core", {
        "parent": "minecraft:block/block",
        "textures": {"particle": f"{MODID}:block/fiber_cable_core", "core": f"{MODID}:block/fiber_cable_core"},
        "elements": [core]})
    arm = {"from": [6.5, 6.5, 0], "to": [9.5, 9.5, 6], "shade": False, "neoforge_data": GLOW,
           "faces": faces("#cable", skip=("south",), extra={"neoforge_data": GLOW})}
    block_model("fiber_cable_side", {
        "parent": "minecraft:block/block",
        "textures": {"particle": f"{MODID}:block/fiber_cable", "cable": f"{MODID}:block/fiber_cable"},
        "elements": [arm]})
    rotations = {"north": {}, "east": {"y": 90}, "south": {"y": 180}, "west": {"y": 270},
                 "up": {"x": 270}, "down": {"x": 90}}
    multipart = [{"apply": {"model": f"{MODID}:block/fiber_cable_core"}}]
    for d, rot in rotations.items():
        multipart.append({"when": {d: "true"}, "apply": dict({"model": f"{MODID}:block/fiber_cable_side"}, **rot)})
    blockstate("fiber_cable", {"multipart": multipart})
    item_model("fiber_cable", {
        "parent": "minecraft:block/block",
        "textures": {"particle": f"{MODID}:block/fiber_cable", "cable": f"{MODID}:block/fiber_cable",
                     "core": f"{MODID}:block/fiber_cable_core"},
        "display": {"gui": {"rotation": [30, 225, 0], "scale": [0.9, 0.9, 0.9]}},
        "elements": [
            {"from": [0, 6.5, 6.5], "to": [16, 9.5, 9.5], "shade": False, "faces": faces("#cable")},
            {"from": [6, 6, 6], "to": [10, 10, 10], "shade": False, "faces": faces("#core")},
        ]})


def glowing_cube(texture):
    return {"parent": "minecraft:block/block",
            "textures": {"particle": texture, "all": texture},
            "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "neoforge_data": GLOW,
                          "faces": {f: {"texture": "#all", "cullface": f, "neoforge_data": GLOW}
                                    for f in ["north", "south", "east", "west", "up", "down"]}}]}


def controller_models():
    block_model("controller_off", {"parent": "minecraft:block/cube_all",
                                   "textures": {"all": f"{MODID}:block/controller_off"}})
    block_model("controller_on", glowing_cube(f"{MODID}:block/controller_on"))
    blockstate("controller", {"variants": {
        "active=false": {"model": f"{MODID}:block/controller_off"},
        "active=true": {"model": f"{MODID}:block/controller_on"}}})
    item_model("controller", {"parent": f"{MODID}:block/controller_on"})


def horizontal_variants(model):
    return {"variants": {f"facing={f}": ({"model": model, "y": y} if y else {"model": model})
                         for f, y in [("north", 0), ("east", 90), ("south", 180), ("west", 270)]}}


def terminal_models():
    side = f"{MODID}:block/terminal_side"
    block_model("terminal", {
        "parent": "minecraft:block/block",
        "textures": {"particle": side, "side": side, "front": f"{MODID}:block/terminal_front"},
        "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": {
            "north": {"texture": "#front", "cullface": "north", "neoforge_data": GLOW},
            "south": {"texture": "#side", "cullface": "south"},
            "east": {"texture": "#side", "cullface": "east"},
            "west": {"texture": "#side", "cullface": "west"},
            "up": {"texture": "#side", "cullface": "up"},
            "down": {"texture": "#side", "cullface": "down"},
        }}]})
    blockstate("terminal", horizontal_variants(f"{MODID}:block/terminal"))
    item_model("terminal", {"parent": f"{MODID}:block/terminal"})


def fan_models():
    block_model("cooling_fan", {"parent": "minecraft:block/orientable", "textures": {
        "front": f"{MODID}:block/fan_front", "side": f"{MODID}:block/fan_side", "top": f"{MODID}:block/fan_side"}})
    blockstate("cooling_fan", horizontal_variants(f"{MODID}:block/cooling_fan"))
    item_model("cooling_fan", {"parent": f"{MODID}:block/cooling_fan"})


def misc_models():
    block_model("creative_power", {"parent": "minecraft:block/cube_all",
                                   "textures": {"all": f"{MODID}:block/creative_power"}})
    blockstate("creative_power", {"variants": {"": {"model": f"{MODID}:block/creative_power"}}})
    item_model("creative_power", {"parent": f"{MODID}:block/creative_power"})
    for item in ["hdd_drive", "ssd_drive", "nvme_drive", "circuit_board"]:
        item_model(item, {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MODID}:item/{item}"}})


# ----------------------------------------------------------------------------- data

def loot_tables():
    for block in ["server_rack", "controller", "terminal", "fiber_cable", "cooling_fan"]:
        write_json(os.path.join(DATA, MODID, "loot_table", "blocks", block + ".json"), {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "bonus_rolls": 0,
                       "entries": [{"type": "minecraft:item", "name": f"{MODID}:{block}"}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def tags():
    write_json(os.path.join(DATA, "minecraft", "tags", "block", "mineable", "pickaxe.json"), {
        "values": [f"{MODID}:server_rack", f"{MODID}:controller", f"{MODID}:terminal",
                   f"{MODID}:cooling_fan", f"{MODID}:fiber_cable"]})


def shaped(name, pattern, key, count=1):
    write_json(os.path.join(DATA, MODID, "recipe", name + ".json"), {
        "type": "minecraft:crafting_shaped",
        "category": "misc",
        "pattern": pattern,
        "key": {k: {"item": v} for k, v in key.items()},
        "result": {"id": f"{MODID}:{name}", "count": count}})


def recipes():
    board = f"{MODID}:circuit_board"
    shaped("circuit_board", ["NRN", "QIQ"], {
        "N": "minecraft:gold_nugget", "R": "minecraft:redstone", "Q": "minecraft:quartz",
        "I": "minecraft:iron_ingot"}, 2)
    shaped("hdd_drive", ["III", "ICI", "IRI"], {
        "I": "minecraft:iron_ingot", "C": board, "R": "minecraft:redstone"})
    shaped("ssd_drive", ["GCG", "CRC", "GCG"], {
        "G": "minecraft:gold_ingot", "C": board, "R": "minecraft:redstone_block"})
    shaped("nvme_drive", ["DCD", "CEC", "DCD"], {
        "D": "minecraft:diamond", "C": board, "E": "minecraft:emerald"})
    shaped("server_rack", ["IGI", "BCB", "IGI"], {
        "I": "minecraft:iron_ingot", "G": "minecraft:glass_pane", "B": "minecraft:iron_bars", "C": board})
    shaped("fiber_cable", ["GGG", "PSP", "GGG"], {
        "G": "minecraft:glass_pane", "P": "minecraft:prismarine_crystals", "S": "minecraft:string"}, 8)
    shaped("controller", ["ICI", "CDC", "ICI"], {
        "I": "minecraft:iron_ingot", "C": board, "D": "minecraft:diamond"})
    shaped("terminal", ["GGG", "ICI", "IRI"], {
        "G": "minecraft:glass_pane", "I": "minecraft:iron_ingot", "C": board, "R": "minecraft:redstone"})
    shaped("cooling_fan", ["IBI", "BRB", "IBI"], {
        "I": "minecraft:iron_ingot", "B": "minecraft:iron_bars", "R": "minecraft:redstone"})


# ----------------------------------------------------------------------------- lang

EN = {
    "itemGroup.datacenter": "Datacenter",
    "block.datacenter.server_rack": "Server Rack",
    "block.datacenter.controller": "Network Controller",
    "block.datacenter.terminal": "Storage Terminal",
    "block.datacenter.fiber_cable": "Fiber Optic Cable",
    "block.datacenter.cooling_fan": "Cooling Fan",
    "block.datacenter.creative_power": "Creative Power Supply",
    "item.datacenter.hdd_drive": "HDD Drive",
    "item.datacenter.ssd_drive": "SSD Drive",
    "item.datacenter.nvme_drive": "NVMe Drive",
    "item.datacenter.circuit_board": "Circuit Board",
    "tooltip.datacenter.drive.usage": "Stored: %s / %s items",
    "tooltip.datacenter.drive.types": "Types: %s / %s",
    "tooltip.datacenter.drive.factors": "Heat x%s · Power x%s",
    "gui.datacenter.search": "Search...",
    "gui.datacenter.offline": "NETWORK OFFLINE",
    "gui.datacenter.stats": "%s / %s items · %s/%s types",
    "gui.datacenter.energy": "%s / %s FE",
    "gui.datacenter.stored": "Stored: %s",
    "gui.datacenter.rack.status": "Status",
    "gui.datacenter.rack.temperature": "Temperature",
    "gui.datacenter.rack.fans": "Fans: %s",
    "gui.datacenter.rack.hint": "Sneak + use: door",
    "gui.datacenter.status.offline": "Offline",
    "gui.datacenter.status.online": "Online",
    "gui.datacenter.status.throttled": "Throttled",
    "gui.datacenter.status.critical": "CRITICAL",
    "message.datacenter.terminal_offline": "This terminal is not connected to an online network",
    "message.datacenter.controller.conflict": "More than one controller on this network! Only one is allowed.",
    "message.datacenter.controller.status": "Network %s · Racks: %s · Storage: %s/%s items · Energy: %s/%s FE (%s FE/t)",
    "datacenter.configuration.title": "Datacenter Configuration",
    "datacenter.configuration.difficulty": "Difficulty",
    "datacenter.configuration.energy": "Energy",
    "datacenter.configuration.heat": "Heat",
    "datacenter.configuration.requireEnergy": "Require energy",
    "datacenter.configuration.controllerCapacity": "Controller FE capacity",
    "datacenter.configuration.controllerIdleUsage": "Controller usage (FE/t)",
    "datacenter.configuration.rackIdleUsage": "Rack usage (FE/t)",
    "datacenter.configuration.driveUsage": "Drive usage (FE/t)",
    "datacenter.configuration.operationCost": "FE per operation",
    "datacenter.configuration.heatPerDrive": "Heat per drive",
    "datacenter.configuration.activityHeat": "Heat per operation",
    "datacenter.configuration.passiveCooling": "Passive cooling",
    "datacenter.configuration.fanCooling": "Cooling per fan",
    "datacenter.configuration.throttleTemperature": "Throttle temperature",
    "datacenter.configuration.criticalTemperature": "Critical temperature",
    "datacenter.configuration.corruptionChance": "Corruption chance (hardcore)",
}

PT = {
    "itemGroup.datacenter": "Datacenter",
    "block.datacenter.server_rack": "Rack de Servidores",
    "block.datacenter.controller": "Controlador de Rede",
    "block.datacenter.terminal": "Terminal de Armazenamento",
    "block.datacenter.fiber_cable": "Cabo de Fibra Ótica",
    "block.datacenter.cooling_fan": "Ventoinha de Refrigeração",
    "block.datacenter.creative_power": "Fonte de Energia Criativa",
    "item.datacenter.hdd_drive": "Disco HDD",
    "item.datacenter.ssd_drive": "Disco SSD",
    "item.datacenter.nvme_drive": "Disco NVMe",
    "item.datacenter.circuit_board": "Placa de Circuito",
    "tooltip.datacenter.drive.usage": "Guardado: %s / %s itens",
    "tooltip.datacenter.drive.types": "Tipos: %s / %s",
    "tooltip.datacenter.drive.factors": "Calor x%s · Energia x%s",
    "gui.datacenter.search": "Pesquisar...",
    "gui.datacenter.offline": "REDE OFFLINE",
    "gui.datacenter.stats": "%s / %s itens · %s/%s tipos",
    "gui.datacenter.energy": "%s / %s FE",
    "gui.datacenter.stored": "Guardado: %s",
    "gui.datacenter.rack.status": "Estado",
    "gui.datacenter.rack.temperature": "Temperatura",
    "gui.datacenter.rack.fans": "Ventoinhas: %s",
    "gui.datacenter.rack.hint": "Agachar + usar: porta",
    "gui.datacenter.status.offline": "Offline",
    "gui.datacenter.status.online": "Online",
    "gui.datacenter.status.throttled": "Limitado",
    "gui.datacenter.status.critical": "CRÍTICO",
    "message.datacenter.terminal_offline": "Este terminal não está ligado a uma rede online",
    "message.datacenter.controller.conflict": "Há mais de um controlador nesta rede! Só é permitido um.",
    "message.datacenter.controller.status": "Rede %s · Racks: %s · Armazenamento: %s/%s itens · Energia: %s/%s FE (%s FE/t)",
    "datacenter.configuration.title": "Configuração do Datacenter",
    "datacenter.configuration.difficulty": "Dificuldade",
    "datacenter.configuration.energy": "Energia",
    "datacenter.configuration.heat": "Calor",
    "datacenter.configuration.requireEnergy": "Exigir energia",
    "datacenter.configuration.controllerCapacity": "Capacidade FE do controlador",
    "datacenter.configuration.controllerIdleUsage": "Consumo do controlador (FE/t)",
    "datacenter.configuration.rackIdleUsage": "Consumo por rack (FE/t)",
    "datacenter.configuration.driveUsage": "Consumo por disco (FE/t)",
    "datacenter.configuration.operationCost": "FE por operação",
    "datacenter.configuration.heatPerDrive": "Calor por disco",
    "datacenter.configuration.activityHeat": "Calor por operação",
    "datacenter.configuration.passiveCooling": "Arrefecimento passivo",
    "datacenter.configuration.fanCooling": "Arrefecimento por ventoinha",
    "datacenter.configuration.throttleTemperature": "Temperatura de limitação",
    "datacenter.configuration.criticalTemperature": "Temperatura crítica",
    "datacenter.configuration.corruptionChance": "Probabilidade de corrupção (hardcore)",
}


def lang():
    write_json(os.path.join(ASSETS, "lang", "en_us.json"), EN)
    for code in ["pt_br", "pt_pt"]:
        write_json(os.path.join(ASSETS, "lang", code + ".json"), PT)


if __name__ == "__main__":
    textures()
    rack_models()
    cable_models()
    controller_models()
    terminal_models()
    fan_models()
    misc_models()
    loot_tables()
    tags()
    recipes()
    lang()
    print("assets generated in", os.path.normpath(ROOT))
