"""Production chains (GregTech-style): materials, ores and worldgen, machines, multiblock parts, power blocks,
silicon/wafer/chip items, and all their recipes, tags, loot tables, models, textures and translations.

Called by generate_assets.py (run(g) receives that module, to reuse its helpers and its EN/PT dictionaries).
Keep the lists in sync with registry/ModMaterials.java and machine/MachineType.java.
"""
import math
import os
import random

from PIL import Image, ImageDraw

MODID = "datacenter"

ORE_METALS = ["tin", "silver", "bauxite"]
INGOTS = ["tin", "silver", "aluminum", "bronze", "steel", "electrum", "solder"]
DUSTS = ["tin", "silver", "aluminum", "copper", "iron", "gold", "bronze", "electrum", "bauxite", "coal", "quartz",
         "sulfur", "obsidian"]
PLATES = ["tin", "silver", "aluminum", "copper", "iron", "gold", "bronze", "steel", "electrum"]
WIRES = ["copper", "gold", "silver", "aluminum"]
STORAGE_BLOCKS = ["tin", "silver", "aluminum", "bronze", "steel", "electrum"]
CHIPS = ["cpu", "gpu", "dram", "nand"]
INTERMEDIATES = ["metallurgical_silicon", "polysilicon", "silicon_boule", "silicon_wafer", "silicon_scrap",
                 "sulfuric_acid", "photoresist", "fiberglass_sheet", "copper_clad_board", "blank_photomask",
                 "heatsink", "fan_module", "psu_module", "hdd_platter", "hdd_motor", "dielectric_coolant"]
PACKAGES = ["cpu_package", "gpu_package", "dram_chip", "dram_chip_ecc", "nand_chip", "controller_chip",
            "gpu_core_basic", "gpu_core_pro"]
MACHINES = ["crusher", "alloy_furnace", "metal_press", "wiremill", "assembler", "chemical_reactor", "wafer_saw",
            "chip_tester"]
MULTIBLOCKS = ["arc_furnace", "crystal_puller", "lithography"]
CASINGS = ["machine_casing", "heatproof_casing", "heating_coil", "graphite_electrode", "quartz_crucible",
           "cleanroom_casing", "cleanroom_glass", "hepa_filter", "duv_lens", "euv_lens"]

COLORS = {
    "tin": (196, 202, 212), "silver": (226, 232, 242), "aluminum": (186, 198, 212), "bronze": (205, 127, 50),
    "steel": (112, 118, 128), "electrum": (232, 210, 110), "solder": (158, 164, 170), "copper": (224, 122, 80),
    "iron": (214, 214, 214), "gold": (250, 214, 70), "bauxite": (176, 88, 48), "coal": (44, 44, 48),
    "quartz": (236, 230, 224), "sulfur": (230, 218, 60), "obsidian": (52, 32, 78),
}
VANILLA_INGOT = {"copper": "minecraft:copper_ingot", "iron": "minecraft:iron_ingot", "gold": "minecraft:gold_ingot"}

EN_NAMES = {
    "tin": "Tin", "silver": "Silver", "aluminum": "Aluminium", "bronze": "Bronze", "steel": "Steel",
    "electrum": "Electrum", "solder": "Solder (SAC)", "copper": "Copper", "iron": "Iron", "gold": "Gold",
    "bauxite": "Bauxite", "coal": "Coal", "quartz": "Quartz", "sulfur": "Sulfur", "obsidian": "Obsidian",
}
PT_NAMES = {
    "tin": "Estanho", "silver": "Prata", "aluminum": "Alumínio", "bronze": "Bronze", "steel": "Aço",
    "electrum": "Electrum", "solder": "Solda (SAC)", "copper": "Cobre", "iron": "Ferro", "gold": "Ouro",
    "bauxite": "Bauxite", "coal": "Carvão", "quartz": "Quartzo", "sulfur": "Enxofre", "obsidian": "Obsidiana",
}
CHIP_EN = {"cpu": "CPU", "gpu": "GPU", "dram": "DRAM", "nand": "NAND Flash"}

g = None  # generate_assets module


def rgba(c, a=255):
    return tuple(int(v) for v in c) + (a,)


def shade(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c)


def tex_path(kind, name):
    return os.path.join(g.ASSETS, "textures", kind, name + ".png")


# ----------------------------------------------------------------------------- item textures (16 px)

def t_ingot(c):
    img = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(img)
    d.polygon([(2, 10), (5, 5), (14, 5), (13, 10)], fill=rgba(shade(c, 1.15)))
    d.polygon([(2, 10), (13, 10), (13, 12), (2, 12)], fill=rgba(shade(c, 0.8)))
    d.polygon([(13, 10), (14, 5), (14, 7), (13, 12)], fill=rgba(shade(c, 0.6)))
    d.line([(6, 6), (12, 6)], fill=rgba(shade(c, 1.4)))
    d.line([(2, 12), (13, 12)], fill=rgba(shade(c, 0.45)))
    return img


def t_dust(c, seed):
    img = Image.new("RGBA", (16, 16))
    r = random.Random(seed)
    for y in range(6, 14):
        half = int((y - 5) * 0.9) + 1
        for x in range(8 - half, 8 + half):
            if 0 <= x < 16:
                img.putpixel((x, y), rgba(shade(c, r.uniform(0.7, 1.25))))
    return img


def t_plate(c):
    img = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(img)
    d.rectangle([2, 3, 13, 12], fill=rgba(c))
    d.line([(2, 3), (13, 3)], fill=rgba(shade(c, 1.35)))
    d.line([(2, 3), (2, 12)], fill=rgba(shade(c, 1.2)))
    d.line([(3, 12), (13, 12)], fill=rgba(shade(c, 0.55)))
    d.line([(13, 4), (13, 12)], fill=rgba(shade(c, 0.65)))
    d.line([(5, 6), (8, 6)], fill=rgba(shade(c, 1.25)))
    return img


def t_wire(c):
    img = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(img)
    d.rectangle([3, 2, 12, 3], fill=rgba((90, 70, 50)))
    d.rectangle([3, 12, 12, 13], fill=rgba((90, 70, 50)))
    for i, y in enumerate(range(4, 12)):
        d.line([(4, y), (11, y)], fill=rgba(shade(c, 1.2 if i % 2 else 0.85)))
    d.line([(11, 8), (14, 10)], fill=rgba(c))
    return img


def t_raw(c, seed):
    img = Image.new("RGBA", (16, 16))
    r = random.Random(seed)
    d = ImageDraw.Draw(img)
    d.ellipse([3, 4, 12, 12], fill=rgba(shade(c, 0.85)))
    d.ellipse([6, 3, 13, 10], fill=rgba(c))
    for _ in range(10):
        img.putpixel((r.randint(5, 11), r.randint(5, 10)), rgba(shade(c, r.uniform(0.6, 1.3))))
    return img


def stone(seed, deep=False):
    base = (70, 70, 78) if deep else (125, 125, 125)
    img = Image.new("RGBA", (16, 16))
    r = random.Random(seed)
    for y in range(16):
        for x in range(16):
            v = r.randint(-12, 12)
            img.putpixel((x, y), rgba([b + v for b in base]))
    if deep:
        for y in range(0, 16, 4):
            for x in range(16):
                img.putpixel((x, y), rgba(shade(base, 0.8)))
    return img


def t_ore(c, seed, deep):
    img = stone(seed, deep)
    r = random.Random(seed + 7)
    for _ in range(6):
        x, y = r.randint(1, 13), r.randint(1, 13)
        for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1)):
            if r.random() < 0.85:
                img.putpixel((x + dx, y + dy), rgba(shade(c, r.uniform(0.8, 1.2))))
    return img


def t_storage(c):
    img = Image.new("RGBA", (16, 16), rgba(c))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=rgba(shade(c, 0.6)))
    d.rectangle([1, 1, 14, 14], outline=rgba(shade(c, 1.2)))
    d.line([(1, 7), (14, 7)], fill=rgba(shade(c, 0.85)))
    d.line([(7, 1), (7, 14)], fill=rgba(shade(c, 0.85)))
    return img


def t_wafer(tint=None, grid=None, seed=0):
    img = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(img)
    d.ellipse([1, 1, 14, 14], fill=rgba((150, 155, 170)), outline=rgba((95, 100, 112)))
    r = random.Random(seed)
    for y in range(2, 14):
        for x in range(2, 14):
            if (x - 7.5) ** 2 + (y - 7.5) ** 2 < 36:
                hue = (x + y) / 26
                base = (140 + 60 * math.sin(hue * 6), 150 + 50 * math.sin(hue * 6 + 2), 175 + 50 * math.sin(hue * 6 + 4))
                if tint:
                    base = [(a + b * 2) / 3 for a, b in zip(base, tint)]
                img.putpixel((x, y), rgba(shade(base, r.uniform(0.92, 1.05))))
    if grid:
        for y in range(3, 13, grid):
            for x in range(3, 13):
                if (x - 7.5) ** 2 + (y - 7.5) ** 2 < 30:
                    img.putpixel((x, y), rgba((60, 64, 72)))
        for x in range(3, 13, grid):
            for y in range(3, 13):
                if (x - 7.5) ** 2 + (y - 7.5) ** 2 < 30:
                    img.putpixel((x, y), rgba((60, 64, 72)))
    d.line([(6, 14), (9, 14)], fill=(0, 0, 0, 0))  # flat (notch)
    return img


def t_die(tint):
    img = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(img)
    d.rectangle([4, 4, 11, 11], fill=rgba((120, 125, 140)), outline=rgba((70, 74, 84)))
    for i in range(5, 11, 2):
        d.line([(5, i), (10, i)], fill=rgba(tint))
    d.rectangle([7, 7, 8, 8], fill=rgba(shade(tint, 1.3)))
    return img


def t_package(ihs, accent, chip_kind="cpu"):
    img = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(img)
    if chip_kind == "tsop":
        d.rectangle([3, 5, 12, 10], fill=rgba((24, 24, 28)))
        for x in range(3, 13, 2):
            img.putpixel((x, 4), rgba((200, 200, 205)))
            img.putpixel((x, 11), rgba((200, 200, 205)))
        img.putpixel((4, 6), rgba(accent))
        return img
    d.rectangle([2, 2, 13, 13], fill=rgba((30, 100, 60)), outline=rgba((15, 60, 30)))
    d.rectangle([4, 4, 11, 11], fill=rgba(ihs), outline=rgba(shade(ihs, 0.6)))
    d.line([(5, 5), (9, 5)], fill=rgba(shade(ihs, 1.25)))
    img.putpixel((10, 10), rgba(accent))
    return img


def t_bottle(liquid):
    img = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(img)
    d.rectangle([6, 1, 9, 3], fill=rgba((140, 100, 60)))
    d.rectangle([6, 4, 9, 5], fill=rgba((200, 220, 230), 200))
    d.ellipse([3, 5, 12, 14], fill=rgba((200, 220, 230), 160), outline=rgba((230, 240, 245)))
    d.ellipse([4, 8, 11, 13], fill=rgba(liquid))
    img.putpixel((5, 7), rgba((255, 255, 255)))
    return img


def item_texture(name):
    if name == "metallurgical_silicon":
        return t_raw((110, 112, 120), 11)
    if name == "polysilicon":
        img = t_raw((150, 155, 170), 12)
        img.putpixel((9, 5), rgba((230, 235, 245)))
        return img
    if name == "silicon_boule":
        img = Image.new("RGBA", (16, 16))
        d = ImageDraw.Draw(img)
        d.rectangle([5, 2, 10, 13], fill=rgba((120, 126, 140)))
        d.line([(6, 2), (6, 13)], fill=rgba((190, 196, 210)))
        d.polygon([(5, 13), (10, 13), (7, 15)], fill=rgba((100, 104, 115)))
        d.line([(7, 0), (7, 2)], fill=rgba((80, 80, 90)))
        return img
    if name == "silicon_wafer":
        return t_wafer(seed=3)
    if name == "silicon_scrap":
        img = t_dust((120, 124, 136), 13)
        return img
    if name == "sulfuric_acid":
        return t_bottle((230, 220, 70))
    if name == "photoresist":
        return t_bottle((200, 90, 40))
    if name == "dielectric_coolant":
        return t_bottle((150, 220, 200))
    if name == "fiberglass_sheet":
        img = t_plate((210, 205, 170))
        for x in range(3, 13, 2):
            img.putpixel((x, 8), rgba((180, 175, 140)))
        return img
    if name == "copper_clad_board":
        img = t_plate((214, 120, 70))
        ImageDraw.Draw(img).line([(2, 12), (13, 12)], fill=rgba((40, 110, 60)))
        return img
    if name == "blank_photomask":
        img = Image.new("RGBA", (16, 16))
        d = ImageDraw.Draw(img)
        d.rectangle([2, 2, 13, 13], fill=rgba((200, 225, 235), 200), outline=rgba((150, 160, 170)))
        d.rectangle([4, 4, 11, 11], fill=rgba((110, 116, 126)))
        return img
    if name.startswith("photomask_"):
        tint = {"cpu": (47, 140, 255), "gpu": (60, 220, 110), "dram": (40, 90, 200), "nand": (170, 90, 220)}[name[10:]]
        img = Image.open(tex_path("item", "blank_photomask")).convert("RGBA")
        for y in range(4, 12):
            for x in range(4, 12):
                if (x + y) % 3 == 0 or x % 4 == 0:
                    img.putpixel((x, y), rgba(tint))
        return img
    if name.startswith("exposed_wafer_") or name.startswith("etched_wafer_"):
        kind = name.split("_")[-1]
        tint = {"cpu": (47, 140, 255), "gpu": (60, 220, 110), "dram": (40, 90, 200), "nand": (170, 90, 220)}[kind]
        if name.startswith("exposed"):
            return t_wafer(tint=shade(tint, 0.9), seed=4)
        return t_wafer(tint=tint, grid=3 if kind in ("cpu", "gpu") else 2, seed=5)
    if name.endswith("_die"):
        tint = {"cpu": (47, 140, 255), "gpu": (60, 220, 110), "dram": (40, 90, 200), "nand": (170, 90, 220)}[name[:-4]]
        return t_die(tint)
    if name == "cpu_package":
        return t_package((170, 175, 182), (120, 120, 120))
    if name == "gpu_package":
        return t_package((60, 62, 68), (120, 120, 120))
    if name == "gpu_core_basic":
        return t_package((60, 62, 68), (60, 220, 110))
    if name == "gpu_core_pro":
        return t_package((60, 62, 68), (220, 50, 60))
    if name == "dram_chip":
        return t_package(None, (200, 200, 200), "tsop")
    if name == "dram_chip_ecc":
        return t_package(None, (90, 200, 120), "tsop")
    if name == "nand_chip":
        return t_package(None, (170, 90, 220), "tsop")
    if name == "controller_chip":
        img = t_package((40, 42, 48), (47, 212, 255))
        return img
    if name == "heatsink":
        img = Image.new("RGBA", (16, 16))
        d = ImageDraw.Draw(img)
        d.rectangle([2, 11, 13, 13], fill=rgba((214, 120, 70)))
        for x in range(2, 14, 2):
            d.line([(x, 3), (x, 11)], fill=rgba((190, 200, 212)))
        return img
    if name == "fan_module":
        img = Image.new("RGBA", (16, 16))
        d = ImageDraw.Draw(img)
        d.rectangle([1, 1, 14, 14], fill=rgba((40, 42, 46)), outline=rgba((70, 74, 80)))
        d.ellipse([3, 3, 12, 12], fill=rgba((24, 25, 28)))
        for a in range(0, 360, 72):
            x = 7.5 + 4 * math.cos(math.radians(a))
            y = 7.5 + 4 * math.sin(math.radians(a))
            d.line([(7.5, 7.5), (x, y)], fill=rgba((120, 125, 132)))
        d.ellipse([6, 6, 9, 9], fill=rgba((90, 94, 100)))
        return img
    if name == "psu_module":
        img = Image.new("RGBA", (16, 16))
        d = ImageDraw.Draw(img)
        d.rectangle([1, 3, 14, 12], fill=rgba((52, 55, 60)), outline=rgba((80, 84, 90)))
        for x in range(3, 9, 2):
            d.line([(x, 5), (x, 10)], fill=rgba((30, 32, 35)))
        d.rectangle([10, 5, 12, 7], fill=rgba((20, 20, 22)))
        img.putpixel((11, 9), rgba((64, 255, 96)))
        return img
    if name == "hdd_platter":
        img = Image.new("RGBA", (16, 16))
        d = ImageDraw.Draw(img)
        d.ellipse([1, 1, 14, 14], fill=rgba((200, 205, 215)), outline=rgba((140, 145, 155)))
        d.ellipse([4, 4, 11, 11], outline=rgba((170, 175, 185)))
        d.ellipse([6, 6, 9, 9], fill=rgba((90, 94, 100)))
        return img
    if name == "hdd_motor":
        img = Image.new("RGBA", (16, 16))
        d = ImageDraw.Draw(img)
        d.ellipse([3, 3, 12, 12], fill=rgba((90, 94, 100)), outline=rgba((60, 62, 66)))
        d.ellipse([5, 5, 10, 10], fill=rgba((214, 120, 70)))
        d.ellipse([7, 7, 8, 8], fill=rgba((200, 200, 205)))
        return img
    raise KeyError(name)


# ----------------------------------------------------------------------------- block textures (32 px)

PANEL = (184, 188, 194)
DARK = (40, 42, 47)


def grain(img, box, base, amount=3, seed=0):
    g.grain(img, box, base, amount, seed)


def machine_side(seed=500):
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), PANEL, 2, seed)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba((120, 124, 130)))
    d.rectangle([1, 1, 30, 30], outline=rgba((205, 208, 213)))
    for y in range(6, 26, 3):
        d.line([(6, y), (25, y)], fill=rgba((130, 134, 140)))
        d.line([(6, y + 1), (25, y + 1)], fill=rgba((60, 62, 66)))
    for x, y in ((3, 3), (28, 3), (3, 28), (28, 28)):
        img.putpixel((x, y), rgba((100, 104, 110)))
    return img


def machine_top(seed=501):
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), shade(PANEL, 0.92), 2, seed)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba((120, 124, 130)))
    d.rectangle([8, 8, 23, 23], outline=rgba((140, 144, 150)))
    d.ellipse([12, 12, 19, 19], fill=rgba((70, 74, 80)))
    for a in range(0, 360, 60):
        x = 15.5 + 3.5 * math.cos(math.radians(a))
        y = 15.5 + 3.5 * math.sin(math.radians(a))
        d.line([(15.5, 15.5), (x, y)], fill=rgba((40, 42, 46)))
    return img


def window(d, box):
    d.rectangle(box, fill=rgba((24, 26, 30)), outline=rgba((90, 94, 100)))


def machine_front(kind, on, seed=600):
    img = machine_side(seed)
    d = ImageDraw.Draw(img)
    d.rectangle([4, 3, 27, 28], fill=rgba(PANEL))
    d.rectangle([4, 3, 27, 28], outline=rgba((120, 124, 130)))
    glow = (255, 150, 40) if on else (70, 40, 30)
    led = (64, 255, 96) if on else (40, 60, 44)
    if kind == "crusher":
        window(d, [7, 6, 24, 19])
        for cx in (11, 20):
            d.ellipse([cx - 4, 8, cx + 4, 16], fill=rgba((120, 124, 132)), outline=rgba((70, 72, 78)))
            for a in range(0, 360, 45):
                x = cx + 4 * math.cos(math.radians(a + (20 if on else 0)))
                y = 12 + 4 * math.sin(math.radians(a + (20 if on else 0)))
                img.putpixel((int(x), int(y)), rgba((200, 204, 210)))
        d.polygon([(10, 19), (21, 19), (18, 24), (13, 24)], fill=rgba((60, 62, 66)))
    elif kind == "alloy_furnace":
        d.rectangle([7, 6, 24, 21], fill=rgba((120, 50, 38)))
        for y in range(6, 22, 3):
            d.line([(7, y), (24, y)], fill=rgba((90, 36, 28)))
        d.rectangle([10, 12, 21, 20], fill=rgba(glow))
        if on:
            d.rectangle([12, 14, 19, 18], fill=rgba((255, 220, 120)))
    elif kind == "metal_press":
        window(d, [7, 5, 24, 21])
        d.rectangle([13, 6, 18, 12 if not on else 14], fill=rgba((150, 155, 162)))
        d.rectangle([9, 12 if not on else 14, 22, 14 if not on else 16], fill=rgba((110, 114, 120)))
        d.rectangle([9, 18, 22, 20], fill=rgba((80, 84, 90)))
    elif kind == "wiremill":
        window(d, [7, 6, 24, 21])
        d.ellipse([9, 9, 16, 16], fill=rgba((214, 120, 70)), outline=rgba((120, 60, 30)))
        d.rectangle([18, 11, 22, 14], fill=rgba((150, 155, 162)))
        d.line([(16, 12), (24, 12)], fill=rgba((230, 140, 90)))
    elif kind == "assembler":
        window(d, [6, 5, 25, 21])
        d.line([(9, 20), (13, 12), (19, 10)], fill=rgba((230, 150, 40)), width=2)
        d.rectangle([18, 9, 21, 12], fill=rgba((90, 94, 100)))
        d.rectangle([10, 18, 22, 20], fill=rgba((40, 110, 60)))
    elif kind == "chemical_reactor":
        d.rectangle([9, 5, 22, 21], fill=rgba((200, 225, 235)), outline=rgba((120, 130, 140)))
        d.rectangle([10, 11, 21, 20], fill=rgba((220, 200, 60) if on else (150, 140, 60)))
        if on:
            for x, y in ((12, 13), (17, 15), (14, 17)):
                img.putpixel((x, y), rgba((255, 255, 200)))
    elif kind == "wafer_saw":
        window(d, [6, 5, 25, 21])
        d.ellipse([10, 7, 21, 18], fill=rgba((170, 175, 182)), outline=rgba((90, 94, 100)))
        for a in range(0, 360, 30):
            x = 15.5 + 6 * math.cos(math.radians(a))
            y = 12.5 + 6 * math.sin(math.radians(a))
            img.putpixel((int(x), int(y)), rgba((230, 232, 236)))
        d.ellipse([14, 11, 17, 14], fill=rgba((60, 62, 66)))
    elif kind == "chip_tester":
        d.rectangle([7, 5, 24, 13], fill=rgba((10, 30, 20)))
        for i, x in enumerate(range(9, 23, 3)):
            d.line([(x, 12 - (i * 2 + 2) % 6), (x, 12)], fill=rgba((64, 255, 96) if on else (30, 90, 50)))
        d.rectangle([10, 15, 21, 21], fill=rgba((30, 100, 60)))
        d.rectangle([13, 16, 18, 20], fill=rgba((170, 175, 182)))
    elif kind in ("arc_furnace", "crystal_puller", "lithography"):
        screen = {"arc_furnace": (255, 120, 40), "crystal_puller": (47, 140, 255), "lithography": (170, 90, 220)}[kind]
        d.rectangle([6, 5, 25, 17], fill=rgba((12, 16, 22)))
        if on:
            for y in range(7, 16, 2):
                d.line([(8, y), (8 + (y * 7) % 14 + 3, y)], fill=rgba(screen))
        else:
            d.line([(8, 11), (12, 11)], fill=rgba(shade(screen, 0.4)))
        for i in range(4):
            d.rectangle([7 + i * 5, 20, 9 + i * 5, 22], fill=rgba((200, 60, 50) if i == 0 else (70, 74, 80)))
    elif kind == "generator":
        d.rectangle([6, 5, 25, 18], fill=rgba((30, 32, 36)))
        for y in range(6, 18, 2):
            d.line([(7, y), (24, y)], fill=rgba((70, 74, 80)))
        d.rectangle([10, 20, 21, 25], fill=rgba(glow))
    elif kind == "battery":
        d.rectangle([7, 5, 24, 11], fill=rgba((20, 60, 70)))
        d.line([(9, 8), (19, 8)], fill=rgba((47, 212, 255)))
        for i in range(5):
            d.rectangle([8 + i * 3, 14, 9 + i * 3, 22], fill=rgba((64, 255, 96) if i < 4 else (40, 60, 44)))
        d.rectangle([24, 14, 25, 16], fill=rgba(led if on else (255, 170, 40)))
    # status LED, bottom right
    d.rectangle([23, 25, 25, 26], fill=rgba(led))
    return img


def casing_tex(name):
    img = Image.new("RGBA", (32, 32))
    d = ImageDraw.Draw(img)
    if name == "machine_casing":
        grain(img, (0, 0, 31, 31), (112, 118, 128), 3, 700)
        d.rectangle([0, 0, 31, 31], outline=rgba((70, 74, 82)))
        d.rectangle([2, 2, 29, 29], outline=rgba((150, 156, 166)))
        for x, y in ((4, 4), (27, 4), (4, 27), (27, 27)):
            d.rectangle([x - 1, y - 1, x, y], fill=rgba((60, 64, 70)))
    elif name == "heatproof_casing":
        grain(img, (0, 0, 31, 31), (130, 60, 44), 6, 701)
        for y in range(0, 32, 8):
            d.line([(0, y), (31, y)], fill=rgba((80, 36, 28)))
            off = 0 if (y // 8) % 2 else 8
            for x in range(off, 32, 16):
                d.line([(x, y), (x, y + 7)], fill=rgba((80, 36, 28)))
        d.rectangle([0, 0, 31, 31], outline=rgba((90, 94, 100)), width=2)
    elif name == "heating_coil":
        grain(img, (0, 0, 31, 31), (60, 40, 30), 3, 702)
        for y in range(3, 30, 4):
            d.line([(2, y), (29, y)], fill=rgba((230, 130, 60)), width=2)
        d.rectangle([0, 0, 31, 31], outline=rgba((90, 94, 100)), width=2)
    elif name == "graphite_electrode":
        grain(img, (0, 0, 31, 31), (38, 38, 42), 5, 703)
        d.rectangle([10, 0, 21, 31], fill=rgba((52, 52, 58)))
        d.line([(12, 0), (12, 31)], fill=rgba((80, 80, 88)))
    elif name == "quartz_crucible":
        grain(img, (0, 0, 31, 31), (232, 228, 222), 4, 704)
        d.rectangle([0, 0, 31, 31], outline=rgba((190, 186, 180)), width=2)
        d.ellipse([8, 8, 23, 23], outline=rgba((200, 196, 190)))
    elif name == "cleanroom_casing":
        grain(img, (0, 0, 31, 31), (232, 236, 240), 2, 705)
        d.rectangle([0, 0, 31, 31], outline=rgba((170, 176, 184)))
        d.line([(0, 15), (31, 15)], fill=rgba((200, 205, 212)))
        d.line([(15, 0), (15, 31)], fill=rgba((200, 205, 212)))
    elif name == "cleanroom_glass":
        d.rectangle([0, 0, 31, 31], outline=rgba((220, 224, 230)), width=2)
        d.rectangle([2, 2, 29, 29], fill=(200, 230, 240, 50))
        d.line([(5, 26), (12, 19)], fill=(255, 255, 255, 140))
    elif name == "hepa_filter":
        grain(img, (0, 0, 31, 31), (236, 238, 240), 2, 706)
        d.rectangle([0, 0, 31, 31], outline=rgba((170, 176, 184)), width=2)
        for x in range(4, 28, 2):
            d.line([(x, 4), (x, 27)], fill=rgba((205, 210, 216)))
    elif name in ("duv_lens", "euv_lens"):
        c = (150, 90, 230) if name == "duv_lens" else (47, 212, 255)
        grain(img, (0, 0, 31, 31), (60, 64, 72), 3, 707)
        d.rectangle([0, 0, 31, 31], outline=rgba((120, 124, 130)), width=2)
        d.ellipse([6, 6, 25, 25], fill=rgba(shade(c, 0.6)), outline=rgba((170, 175, 182)), width=2)
        d.ellipse([11, 11, 20, 20], fill=rgba(c))
        d.ellipse([13, 12, 15, 14], fill=rgba((255, 255, 255)))
    return img


def cable_tex():
    img = Image.new("RGBA", (16, 16), rgba((26, 26, 28)))
    for x in range(16):
        img.putpixel((x, 6), rgba((44, 44, 48)))
    for y in range(16):
        for x in range(16):
            if 6 <= x <= 9 and 6 <= y <= 9:
                img.putpixel((x, y), rgba((214, 120, 70)))
    return img


# ----------------------------------------------------------------------------- data helpers

def ing(s):
    if isinstance(s, (list, tuple)):  # any of these
        return [ing(x) for x in s]
    return {"tag": s[1:]} if s.startswith("#") else {"item": s}


def ingot_ref(m):
    return f"#c:ingots/{m}"


def recipe_path(name):
    return os.path.join(g.DATA, MODID, "recipe", name + ".json")


def write_recipe(name, obj, mode=None):
    if mode:
        obj = dict(obj)
        obj["neoforge:conditions"] = [{"type": f"{MODID}:mode", "mode": mode}]
    g.write_json(recipe_path(name), obj)


def shaped(name, pattern, key, result=None, count=1, mode=None):
    write_recipe(name, {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern,
                        "key": {k: ing(v) for k, v in key.items()},
                        "result": {"id": result or f"{MODID}:{name}", "count": count}}, mode)


def smelt(name, inp, out, xp=0.3, blast=True):
    for kind, time in [("smelting", 200)] + ([("blasting", 100)] if blast else []):
        write_recipe(f"{name}_{kind}", {"type": f"minecraft:{kind}", "category": "misc", "ingredient": ing(inp),
                                         "result": {"id": out}, "experience": xp, "cookingtime": time})


def proc(name, machine, inputs, outputs, time=100, energy=16, tool=None, mode=None, **flags):
    obj = {"type": f"{MODID}:processing", "machine": machine, "time": time, "energy": energy,
           "inputs": [{"ingredient": ing(i), "count": c} for i, c in inputs],
           "outputs": []}
    for o in outputs:
        item, count = o[0], o[1]
        e = {"item": {"id": item, "count": count}}
        if len(o) > 2 and o[2] != 1:
            e["chance"] = o[2]
        if len(o) > 3:
            e["weight"] = o[3]
            e["bonus"] = o[4]
        obj["outputs"].append(e)
    if tool:
        obj["tool"] = ing(tool)
    for k, v in flags.items():
        obj[k] = v
    write_recipe(f"{machine}/{name}", obj, mode)


def dc(n):
    return f"{MODID}:{n}"


# ----------------------------------------------------------------------------- generation

def textures():
    for m in INGOTS:
        g.save(t_ingot(COLORS[m]), "item", m + "_ingot")
    for i, m in enumerate(DUSTS):
        g.save(t_dust(COLORS[m], 100 + i), "item", m + "_dust")
    for m in PLATES:
        g.save(t_plate(COLORS[m]), "item", m + "_plate")
    for m in WIRES:
        g.save(t_wire(COLORS[m]), "item", m + "_wire")
    for i, m in enumerate(ORE_METALS):
        g.save(t_raw(COLORS[m], 200 + i), "item", "raw_" + m)
        g.save(t_ore(COLORS[m], 300 + i, False), "block", m + "_ore")
        g.save(t_ore(COLORS[m], 310 + i, True), "block", "deepslate_" + m + "_ore")
    for m in STORAGE_BLOCKS:
        g.save(t_storage(COLORS[m]), "block", m + "_block")
    for n in INTERMEDIATES:
        g.save(item_texture(n), "item", n)
    for c in CHIPS:
        for n in (f"photomask_{c}", f"exposed_wafer_{c}", f"etched_wafer_{c}", f"{c}_die"):
            g.save(item_texture(n), "item", n)
    for n in PACKAGES:
        g.save(item_texture(n), "item", n)
    g.save(machine_side(), "block", "machine_side")
    g.save(machine_top(), "block", "machine_top")
    for i, kind in enumerate(MACHINES + MULTIBLOCKS + ["generator", "battery"]):
        g.save(machine_front(kind, False, 600 + i), "block", f"{kind}_front")
        g.save(machine_front(kind, True, 600 + i), "block", f"{kind}_front_on")
    for n in CASINGS:
        g.save(casing_tex(n), "block", n)
    g.save(cable_tex(), "block", "power_cable")


def models():
    gen_items = ([m + "_ingot" for m in INGOTS] + [m + "_dust" for m in DUSTS] + [m + "_plate" for m in PLATES]
                 + [m + "_wire" for m in WIRES] + ["raw_" + m for m in ORE_METALS] + INTERMEDIATES + PACKAGES
                 + [f"{p}_{c}" for c in CHIPS for p in ("photomask", "exposed_wafer", "etched_wafer")]
                 + [f"{c}_die" for c in CHIPS])
    for n in gen_items:
        g.item_model(n, {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MODID}:item/{n}"}})
    simple_blocks = ([f"{m}_ore" for m in ORE_METALS] + [f"deepslate_{m}_ore" for m in ORE_METALS]
                     + [f"{m}_block" for m in STORAGE_BLOCKS] + CASINGS)
    for n in simple_blocks:
        model = {"parent": "minecraft:block/cube_all", "textures": {"all": f"{MODID}:block/{n}"}}
        if n == "cleanroom_glass":
            model["render_type"] = "minecraft:cutout"
        if n == "graphite_electrode":
            model = {"parent": "minecraft:block/cube_column", "textures": {
                "side": f"{MODID}:block/graphite_electrode", "end": f"{MODID}:block/machine_casing"}}
        g.block_model(n, model)
        g.blockstate(n, {"variants": {"": {"model": f"{MODID}:block/{n}"}}})
        g.item_model(n, {"parent": f"{MODID}:block/{n}"})
    # machines, multiblock controllers, generator and battery: orientable with an "on" front
    for kind in MACHINES + MULTIBLOCKS + ["generator", "battery"]:
        block = {"generator": "combustion_generator", "battery": "battery_bank"}.get(kind, kind)
        if kind in MULTIBLOCKS:
            block = kind + "_controller"
        for suffix in ("", "_on"):
            g.block_model(block + suffix, {"parent": "minecraft:block/orientable", "textures": {
                "front": f"{MODID}:block/{kind}_front{suffix}", "side": f"{MODID}:block/machine_side",
                "top": f"{MODID}:block/machine_top"}})
        variants = {}
        for facing, y in [("north", 0), ("east", 90), ("south", 180), ("west", 270)]:
            for active in ("false", "true"):
                v = {"model": f"{MODID}:block/{block}" + ("_on" if active == "true" else "")}
                if y:
                    v["y"] = y
                variants[f"active={active},facing={facing}"] = v
        g.blockstate(block, {"variants": variants})
        g.item_model(block, {"parent": f"{MODID}:block/{block}"})
    # power cable (4 px, black jacket with copper core)
    tex = f"{MODID}:block/power_cable"
    g.block_model("power_cable_core", {"parent": "minecraft:block/block", "textures": {"particle": tex, "c": tex},
                                       "elements": [{"from": [6, 6, 6], "to": [10, 10, 10], "faces": g.faces("#c")}]})
    g.block_model("power_cable_side", {"parent": "minecraft:block/block", "textures": {"particle": tex, "c": tex},
                                       "elements": [{"from": [6, 6, 0], "to": [10, 10, 6], "faces": {
                                           f: {"texture": "#c", "uv": [0, 0, 16, 4] if f != "north" else [6, 6, 10, 10]}
                                           for f in ["north", "east", "west", "up", "down"]}}]})
    rotations = {"north": {}, "east": {"y": 90}, "south": {"y": 180}, "west": {"y": 270},
                 "up": {"x": 270}, "down": {"x": 90}}
    parts = [{"apply": {"model": f"{MODID}:block/power_cable_core"}}]
    for d, rot in rotations.items():
        parts.append({"when": {d: "true"}, "apply": dict({"model": f"{MODID}:block/power_cable_side"}, **rot)})
    g.blockstate("power_cable", {"multipart": parts})
    g.item_model("power_cable", {"parent": "minecraft:item/generated", "textures": {"layer0": tex}})


def block_ids():
    return ([f"{m}_ore" for m in ORE_METALS] + [f"deepslate_{m}_ore" for m in ORE_METALS]
            + [f"{m}_block" for m in STORAGE_BLOCKS] + CASINGS + MACHINES + [m + "_controller" for m in MULTIBLOCKS]
            + ["combustion_generator", "battery_bank", "power_cable"])


def loot_and_tags():
    for b in block_ids():
        entry = {"type": "minecraft:item", "name": dc(b)}
        if b.endswith("_ore"):
            metal = b.replace("deepslate_", "").replace("_ore", "")
            entry = {"type": "minecraft:alternatives", "children": [
                {"type": "minecraft:item", "name": dc(b), "conditions": [{"condition": "minecraft:match_tool", "predicate": {
                    "predicates": {"minecraft:enchantments": [{"enchantments": "minecraft:silk_touch",
                                                               "levels": {"min": 1}}]}}}]},
                {"type": "minecraft:item", "name": dc("raw_" + metal), "functions": [
                    {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"},
                    {"function": "minecraft:explosion_decay"}]}]}
            pool = {"rolls": 1, "bonus_rolls": 0, "entries": [entry]}
        else:
            pool = {"rolls": 1, "bonus_rolls": 0, "entries": [entry], "conditions": [{"condition": "minecraft:survives_explosion"}]}
        g.write_json(os.path.join(g.DATA, MODID, "loot_table", "blocks", b + ".json"),
                     {"type": "minecraft:block", "pools": [pool]})
    # mineable
    p = os.path.join(g.DATA, "minecraft", "tags", "block", "mineable", "pickaxe.json")
    import json
    cur = json.load(open(p, encoding="utf-8"))["values"]
    g.write_json(p, {"values": cur + [dc(b) for b in block_ids() if b != "power_cable"]})
    g.write_json(os.path.join(g.DATA, "minecraft", "tags", "block", "needs_stone_tool.json"),
                 {"values": [dc(f"{p}{m}_ore") for m in ("tin", "bauxite") for p in ("", "deepslate_")]})
    g.write_json(os.path.join(g.DATA, "minecraft", "tags", "block", "needs_iron_tool.json"),
                 {"values": [dc(f"{p}silver_ore") for p in ("", "deepslate_")]})

    def tag(kind, path, values):
        g.write_json(os.path.join(g.DATA, "c", "tags", kind, path + ".json"), {"values": values})

    for m in ORE_METALS:
        ores = [dc(f"{m}_ore"), dc(f"deepslate_{m}_ore")]
        for kind in ("block", "item"):
            tag(kind, f"ores/{m}", ores)
        tag("item", f"raw_materials/{m}", [dc("raw_" + m)])
    for kind in ("block", "item"):
        tag(kind, "ores", [f"#c:ores/{m}" for m in ORE_METALS])
    tag("item", "raw_materials", [f"#c:raw_materials/{m}" for m in ORE_METALS])
    for m in INGOTS:
        tag("item", f"ingots/{m}", [dc(m + "_ingot")])
    tag("item", "ingots", [f"#c:ingots/{m}" for m in INGOTS])
    for m in DUSTS:
        tag("item", f"dusts/{m}", [dc(m + "_dust")])
    tag("item", "dusts", [f"#c:dusts/{m}" for m in DUSTS])
    for m in PLATES:
        tag("item", f"plates/{m}", [dc(m + "_plate")])
    tag("item", "plates", [f"#c:plates/{m}" for m in PLATES])
    for m in WIRES:
        tag("item", f"wires/{m}", [dc(m + "_wire")])
    tag("item", "wires", [f"#c:wires/{m}" for m in WIRES])
    for m in STORAGE_BLOCKS:
        for kind in ("block", "item"):
            tag(kind, f"storage_blocks/{m}", [dc(m + "_block")])
    for kind in ("block", "item"):
        tag(kind, "storage_blocks", [f"#c:storage_blocks/{m}" for m in STORAGE_BLOCKS])


def worldgen():
    ores = {"tin": (9, 12, {"type": "minecraft:trapezoid", "min_inclusive": {"absolute": -24}, "max_inclusive": {"absolute": 96}}),
            "silver": (7, 4, {"type": "minecraft:trapezoid", "min_inclusive": {"absolute": -64}, "max_inclusive": {"absolute": 32}}),
            "bauxite": (12, 6, {"type": "minecraft:uniform", "min_inclusive": {"absolute": 32}, "max_inclusive": {"absolute": 128}})}
    wg = os.path.join(g.DATA, MODID, "worldgen")
    for m, (size, count, height) in ores.items():
        g.write_json(os.path.join(wg, "configured_feature", f"ore_{m}.json"), {
            "type": "minecraft:ore", "config": {"size": size, "discard_chance_on_air_exposure": 0.0, "targets": [
                {"target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:stone_ore_replaceables"},
                 "state": {"Name": dc(f"{m}_ore")}},
                {"target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:deepslate_ore_replaceables"},
                 "state": {"Name": dc(f"deepslate_{m}_ore")}}]}})
        g.write_json(os.path.join(wg, "placed_feature", f"ore_{m}.json"), {
            "feature": dc(f"ore_{m}"), "placement": [
                {"type": "minecraft:count", "count": count}, {"type": "minecraft:in_square"},
                {"type": "minecraft:height_range", "height": height}, {"type": "minecraft:biome"}]})
        g.write_json(os.path.join(g.DATA, MODID, "neoforge", "biome_modifier", f"ore_{m}.json"), {
            "type": "neoforge:add_features", "biomes": "#minecraft:is_overworld", "features": dc(f"ore_{m}"),
            "step": "underground_ores"})


def recipes():
    # ---- smelting: ores, raw metal and dusts (aluminium needs the arc furnace)
    for m in ("tin", "silver"):
        smelt(f"{m}_ingot_from_raw", dc("raw_" + m), dc(m + "_ingot"), 0.7)
        smelt(f"{m}_ingot_from_ore", f"#c:ores/{m}", dc(m + "_ingot"), 0.7)
    for m in ("tin", "silver", "bronze", "electrum"):
        smelt(f"{m}_ingot_from_dust", f"#c:dusts/{m}", dc(m + "_ingot"), 0.1)
    for m in ("copper", "iron", "gold"):
        smelt(f"{m}_ingot_from_dust", f"#c:dusts/{m}", VANILLA_INGOT[m], 0.1)
    # ---- storage blocks
    for m in STORAGE_BLOCKS:
        shaped(f"{m}_block", ["###", "###", "###"], {"#": ingot_ref(m)})
        write_recipe(f"{m}_ingot_from_block", {"type": "minecraft:crafting_shapeless", "category": "misc",
                                               "ingredients": [ing(f"#c:storage_blocks/{m}")],
                                               "result": {"id": dc(m + "_ingot"), "count": 9}})

    # ---- machines (crafted by hand in both modes: this is how the production chain bootstraps)
    shaped("machine_casing", ["ITI", "T T", "ITI"], {"I": "minecraft:iron_ingot", "T": ingot_ref("tin")}, count=2)
    shaped("combustion_generator", ["III", "CFC", "IMI"], {"I": "minecraft:iron_ingot", "C": ingot_ref("copper"),
                                                           "F": "minecraft:furnace", "M": dc("machine_casing")})
    # insulation: dried kelp or wool (an ocean can be far from spawn)
    shaped("power_cable", ["KKK", "CCC", "KKK"], {"K": ["minecraft:dried_kelp", "#minecraft:wool"], "C": ingot_ref("copper")}, count=12)
    # early-game alternatives without far-away materials (playtest 2026-12-14): prismarine needs guardians and quartz the
    # Nether, so copper fiber (half the yield), copper-clad boards (half the yield) and amethyst CPUs work from day one
    shaped("fiber_cable_copper", ["GGG", "CSC", "GGG"], {"G": "minecraft:glass_pane", "C": ingot_ref("copper"),
                                                         "S": "minecraft:string"}, result=dc("fiber_cable"), count=4)
    shaped("circuit_board_copper", ["NRN", "CIC"], {"N": "minecraft:gold_nugget", "R": "minecraft:redstone",
                                                    "C": ingot_ref("copper"), "I": "minecraft:iron_ingot"},
           result=dc("circuit_board"), count=1, mode="simple")
    shaped("cpu_basic_amethyst", ["AGA", "GCG", "ARA"], {"A": "minecraft:amethyst_shard", "G": "minecraft:gold_nugget",
                                                        "C": dc("circuit_board"), "R": "minecraft:redstone"},
           result=dc("cpu_basic"), count=1, mode="simple")
    shaped("battery_bank", ["TRT", "RMR", "TCT"], {"T": ingot_ref("tin"), "R": "minecraft:redstone_block",
                                                   "M": dc("machine_casing"), "C": ingot_ref("copper")})
    shaped("crusher", ["FFF", "PMP", "CRC"], {"F": "minecraft:flint", "P": "minecraft:piston", "M": dc("machine_casing"),
                                              "C": ingot_ref("copper"), "R": "minecraft:redstone"})
    shaped("alloy_furnace", ["BBB", "FMF", "CRC"], {"B": "minecraft:bricks", "F": "minecraft:furnace",
                                                    "M": dc("machine_casing"), "C": ingot_ref("copper"), "R": "minecraft:redstone"})
    shaped("metal_press", ["IAI", "PMP", "CRC"], {"I": "minecraft:iron_ingot", "A": "minecraft:anvil", "P": "minecraft:piston",
                                                  "M": dc("machine_casing"), "C": ingot_ref("copper"), "R": "minecraft:redstone"})
    shaped("wiremill", ["ISI", "BMB", "CRC"], {"I": "minecraft:iron_ingot", "S": "minecraft:shears", "B": "minecraft:iron_bars",
                                               "M": dc("machine_casing"), "C": ingot_ref("copper"), "R": "minecraft:redstone"})
    shaped("assembler", ["BXB", "PMP", "BRB"], {"B": ingot_ref("bronze"), "X": "minecraft:crafter", "P": "minecraft:piston",
                                                "M": dc("machine_casing"), "R": "minecraft:redstone"})
    shaped("chemical_reactor", ["GCG", "BMB", "TRT"], {"G": "minecraft:glass", "C": "minecraft:cauldron",
                                                       "B": "minecraft:brewing_stand", "M": dc("machine_casing"),
                                                       "T": ingot_ref("bronze"), "R": "minecraft:redstone"})
    shaped("wafer_saw", ["DSD", "PMP", "TRT"], {"D": "minecraft:diamond", "S": "minecraft:stonecutter", "P": "#c:plates/steel",
                                                "M": dc("machine_casing"), "T": ingot_ref("bronze"), "R": "minecraft:redstone"})
    shaped("chip_tester", ["GOG", "EME", "TCT"], {"G": "#c:plates/gold", "O": "minecraft:observer", "E": "#c:wires/gold",
                                                  "M": dc("machine_casing"), "T": ingot_ref("bronze"), "C": "minecraft:comparator"})
    shaped("arc_furnace_controller", ["SGS", "EME", "SRS"], {"S": "#c:plates/steel", "G": "minecraft:observer",
                                                              "E": dc("graphite_electrode"), "M": dc("machine_casing"),
                                                              "R": "minecraft:redstone_block"})
    shaped("crystal_puller_controller", ["SQS", "KMK", "SRS"], {"S": "#c:plates/steel", "Q": dc("quartz_crucible"),
                                                                "K": dc("heating_coil"), "M": dc("machine_casing"),
                                                                "R": "minecraft:comparator"})
    shaped("lithography_controller", ["ALA", "BMB", "AXA"], {"A": "#c:plates/aluminum", "L": dc("duv_lens"),
                                                             "B": dc("circuit_board"), "M": dc("machine_casing"),
                                                             "X": "minecraft:comparator"})
    # ---- multiblock parts
    shaped("heatproof_casing", ["BSB", "S S", "BSB"], {"B": "minecraft:nether_bricks", "S": "#c:plates/steel"}, count=4)
    shaped("heating_coil", ["WWW", "W W", "WWW"], {"W": "#c:wires/copper"})
    shaped("graphite_electrode", ["D", "S", "D"], {"D": "#c:dusts/coal", "S": ingot_ref("steel")})
    shaped("quartz_crucible", ["Q Q", "Q Q", "QQQ"], {"Q": "minecraft:quartz_block"})
    shaped("cleanroom_casing", ["AWA", "W W", "AWA"], {"A": "#c:plates/aluminum", "W": "minecraft:white_concrete"}, count=8)
    shaped("cleanroom_glass", ["AGA", "G G", "AGA"], {"A": "#c:plates/aluminum", "G": "minecraft:glass"}, count=8)
    shaped("hepa_filter", ["AWA", "WFW", "AWA"], {"A": "#c:plates/aluminum", "W": "minecraft:white_wool",
                                                  "F": dc("fan_module")}, count=2)

    # ---- crusher
    C = "crusher"
    for m in ("tin", "silver", "bauxite"):
        extra = [(dc("silver_dust"), 1, 0.1)] if m == "tin" else []
        proc(f"raw_{m}", C, [(f"#c:raw_materials/{m}", 1)], [(dc(m + "_dust"), 2)] + extra)
        proc(f"{m}_ore", C, [(f"#c:ores/{m}", 1)], [(dc(m + "_dust"), 2)] + extra)
    proc("raw_iron", C, [("#c:raw_materials/iron", 1)], [(dc("iron_dust"), 2), (dc("tin_dust"), 1, 0.1)])
    proc("raw_copper", C, [("#c:raw_materials/copper", 1)], [(dc("copper_dust"), 2), (dc("gold_dust"), 1, 0.1)])
    proc("raw_gold", C, [("#c:raw_materials/gold", 1)], [(dc("gold_dust"), 2), (dc("silver_dust"), 1, 0.15)])
    for m in ("tin", "silver", "aluminum", "copper", "iron", "gold", "bronze", "electrum"):
        proc(f"{m}_ingot", C, [(ingot_ref(m), 1)], [(dc(m + "_dust"), 1)], time=60)
    proc("coal", C, [("minecraft:coal", 1)], [(dc("coal_dust"), 1), (dc("sulfur_dust"), 1, 0.15)])
    proc("charcoal", C, [("minecraft:charcoal", 1)], [(dc("coal_dust"), 1)])
    proc("quartz", C, [("minecraft:quartz", 1)], [(dc("quartz_dust"), 1)], time=60)
    proc("gunpowder", C, [("minecraft:gunpowder", 1)], [(dc("sulfur_dust"), 1), (dc("coal_dust"), 1, 0.25)])
    proc("obsidian", C, [("minecraft:obsidian", 1)], [(dc("obsidian_dust"), 4)], time=200, energy=32)
    proc("cobblestone", C, [("minecraft:cobblestone", 1)], [("minecraft:gravel", 1)], time=60)
    proc("gravel", C, [("minecraft:gravel", 1)], [("minecraft:sand", 1), ("minecraft:flint", 1, 0.1)], time=60)
    proc("silicon_scrap", C, [(dc("silicon_scrap"), 4)], [(dc("metallurgical_silicon"), 1)], time=100)

    # ---- alloy furnace
    A = "alloy_furnace"
    for src in ("ingots", "dusts"):
        proc(f"bronze_{src}", A, [(f"#c:{src}/copper", 3), (f"#c:{src}/tin", 1)], [(dc("bronze_ingot"), 4)], time=160, energy=24)
        proc(f"electrum_{src}", A, [(f"#c:{src}/gold", 1), (f"#c:{src}/silver", 1)], [(dc("electrum_ingot"), 2)], time=160, energy=24)
        proc(f"solder_{src}", A, [(f"#c:{src}/tin", 3), (f"#c:{src}/silver", 1), (f"#c:{src}/copper", 1)],
             [(dc("solder_ingot"), 5)], time=160, energy=24)
    proc("steel", A, [(ingot_ref("iron"), 1), ("#c:dusts/coal", 2)], [(dc("steel_ingot"), 1)], time=300, energy=32)
    proc("fiberglass", A, [("minecraft:sand", 2), ("#c:dusts/quartz", 1)], [(dc("fiberglass_sheet"), 2)], time=160, energy=24)

    # ---- press and wiremill
    for m in PLATES:
        proc(m, "metal_press", [(ingot_ref(m), 1)], [(dc(m + "_plate"), 1)], time=60, energy=20)
    for m in WIRES:
        proc(m, "wiremill", [(ingot_ref(m), 1)], [(dc(m + "_wire"), 2)], time=80, energy=16)

    # ---- arc furnace (multiblock)
    R = "arc_furnace"
    proc("metallurgical_silicon", R, [("#c:dusts/quartz", 2), ("#c:dusts/coal", 2)], [(dc("metallurgical_silicon"), 1)],
         time=400, energy=120)
    proc("aluminum", R, [("#c:dusts/bauxite", 2), ("#c:dusts/coal", 1)], [(dc("aluminum_ingot"), 1)], time=300, energy=120)
    proc("steel", R, [("#c:dusts/iron", 4), ("#c:dusts/coal", 1)], [(dc("steel_ingot"), 4)], time=300, energy=120)

    # ---- chemical reactor
    X = "chemical_reactor"
    proc("sulfuric_acid", X, [("#c:dusts/sulfur", 1), ("minecraft:glass_bottle", 1)], [(dc("sulfuric_acid"), 1)], time=160, energy=30)
    proc("polysilicon", X, [(dc("metallurgical_silicon"), 2), (dc("sulfuric_acid"), 1)],
         [(dc("polysilicon"), 2), ("minecraft:glass_bottle", 1)], time=240, energy=30)
    proc("photoresist", X, [("minecraft:slime_ball", 1), ("#c:dusts/coal", 1), ("minecraft:glass_bottle", 1)],
         [(dc("photoresist"), 2)], time=200, energy=30)
    proc("circuit_board", X, [(dc("copper_clad_board"), 1), (dc("sulfuric_acid"), 1)],
         [(dc("circuit_board"), 2), ("minecraft:glass_bottle", 1)], time=200, energy=30)
    for c in CHIPS:
        proc(f"etch_{c}", X, [(dc(f"exposed_wafer_{c}"), 1), (dc("sulfuric_acid"), 1)],
             [(dc(f"etched_wafer_{c}"), 1), ("minecraft:glass_bottle", 1)], time=200, energy=40, carry_quality=True)
    proc("hdd_platter", X, [("#c:plates/aluminum", 1), ("#c:dusts/iron", 1)], [(dc("hdd_platter"), 1)], time=160, energy=30)

    # ---- crystal puller and lithography (multiblocks)
    proc("silicon_boule", "crystal_puller", [(dc("polysilicon"), 8), ("minecraft:redstone", 1)], [(dc("silicon_boule"), 1)],
         time=1200, energy=200)
    masks = {"cpu": ("minecraft:redstone", "#c:wires/gold"), "gpu": ("minecraft:glowstone_dust", "#c:wires/gold"),
             "dram": ("minecraft:lapis_lazuli", "#c:wires/copper"), "nand": ("minecraft:amethyst_shard", "#c:wires/copper")}
    for c, (pattern, wire) in masks.items():
        proc(f"photomask_{c}", "assembler", [(dc("blank_photomask"), 1), (pattern, 4), (wire, 2)], [(dc(f"photomask_{c}"), 1)],
             time=300, energy=32)
        proc(c, "lithography", [(dc("silicon_wafer"), 1), (dc("photoresist"), 1)], [(dc(f"exposed_wafer_{c}"), 1)],
             tool=dc(f"photomask_{c}"), time=600, energy=400, stamp_quality=True)

    # ---- wafer saw
    W = "wafer_saw"
    proc("silicon_boule", W, [(dc("silicon_boule"), 1)], [(dc("silicon_wafer"), 8), (dc("silicon_scrap"), 2, 0.5)],
         time=240, energy=24)
    for c, n in {"cpu": 4, "gpu": 2, "dram": 8, "nand": 8}.items():
        proc(f"dice_{c}", W, [(dc(f"etched_wafer_{c}"), 1)], [(dc(f"{c}_die"), n), (dc("silicon_scrap"), 1, 0.5)],
             time=160, energy=24, carry_quality=True)

    # ---- assembler
    S = "assembler"
    proc("copper_clad_board", S, [(dc("fiberglass_sheet"), 1), ("#c:plates/copper", 1)], [(dc("copper_clad_board"), 1)],
         time=100, energy=24)
    proc("blank_photomask", S, [("minecraft:glass", 1), ("#c:plates/silver", 1)], [(dc("blank_photomask"), 1)], time=160, energy=32)
    proc("cpu_package", S, [(dc("cpu_die"), 1), (dc("circuit_board"), 1), ("#c:wires/gold", 2), ("#c:ingots/solder", 1),
                            ("#c:plates/copper", 1)], [(dc("cpu_package"), 1)], time=200, energy=32, carry_quality=True)
    proc("gpu_package", S, [(dc("gpu_die"), 1), (dc("circuit_board"), 1), ("#c:wires/gold", 2), ("#c:ingots/solder", 1),
                            ("#c:plates/copper", 1)], [(dc("gpu_package"), 1)], time=200, energy=32, carry_quality=True)
    proc("heatsink", S, [("#c:plates/aluminum", 3), ("#c:plates/copper", 1)], [(dc("heatsink"), 2)], time=100, energy=24)
    proc("fan_module", S, [("#c:plates/aluminum", 2), ("#c:wires/copper", 2), ("#c:ingots/steel", 1)], [(dc("fan_module"), 1)],
         time=120, energy=24)
    proc("psu_module", S, [("#c:wires/copper", 4), (dc("circuit_board"), 1), ("#c:plates/steel", 2), (dc("fan_module"), 1)],
         [(dc("psu_module"), 1)], time=200, energy=32)
    proc("hdd_motor", S, [("#c:wires/copper", 4), ("#c:plates/steel", 1), ("minecraft:iron_ingot", 1)], [(dc("hdd_motor"), 1)],
         time=120, energy=24)
    proc("duv_lens", S, [("minecraft:glass", 4), ("minecraft:amethyst_shard", 4), ("#c:plates/silver", 2),
                         ("#c:plates/steel", 2)], [(dc("duv_lens"), 1)], time=600, energy=64)
    proc("euv_lens", S, [(dc("duv_lens"), 1), ("minecraft:echo_shard", 2), ("#c:plates/electrum", 4),
                         ("minecraft:ender_eye", 2), ("#c:dusts/obsidian", 4)], [(dc("euv_lens"), 1)], time=1200, energy=128)
    # components (REALISTIC mode replaces the crafting-table recipes with these; they also work in SIMPLE mode)
    proc("ram_16gb", S, [(dc("dram_chip"), 8), (dc("circuit_board"), 1), ("#c:wires/gold", 1)], [(dc("ram_16gb"), 1)],
         time=200, energy=32)
    proc("ram_16gb_ecc", S, [(dc("dram_chip_ecc"), 9), (dc("circuit_board"), 1), ("#c:wires/gold", 1)],
         [(dc("ram_16gb_ecc"), 1)], time=200, energy=32)
    proc("ram_64gb", S, [(dc("dram_chip"), 32), (dc("circuit_board"), 1), ("#c:wires/gold", 2), ("#c:ingots/solder", 1)],
         [(dc("ram_64gb"), 1)], time=300, energy=32)
    proc("ram_64gb_ecc", S, [(dc("dram_chip_ecc"), 36), (dc("circuit_board"), 1), ("#c:wires/gold", 2), ("#c:ingots/solder", 1)],
         [(dc("ram_64gb_ecc"), 1)], time=300, energy=32)
    for tier in ("basic", "pro"):
        proc(f"gpu_{tier}", S, [(dc(f"gpu_core_{tier}"), 1), (dc("circuit_board"), 1), (dc("dram_chip"), 8),
                                (dc("fan_module"), 1 if tier == "basic" else 2), (dc("heatsink"), 1)], [(dc(f"gpu_{tier}"), 1)],
             time=300, energy=48)
    proc("hdd_drive", S, [(dc("hdd_platter"), 3), (dc("hdd_motor"), 1), (dc("controller_chip"), 1), ("#c:plates/aluminum", 2)],
         [(dc("hdd_drive"), 1)], time=240, energy=32)
    proc("ssd_drive", S, [(dc("nand_chip"), 4), (dc("controller_chip"), 1), (dc("circuit_board"), 1), ("#c:plates/aluminum", 1)],
         [(dc("ssd_drive"), 1)], time=200, energy=32)
    proc("nvme_drive", S, [(dc("nand_chip"), 16), (dc("controller_chip"), 1), (dc("circuit_board"), 1), (dc("heatsink"), 1),
                           ("#c:wires/gold", 2)], [(dc("nvme_drive"), 1)], time=300, energy=48)
    proc("nand_chip", S, [(dc("nand_die"), 1), ("#c:wires/gold", 1)], [(dc("nand_chip"), 1)], time=80, energy=24)
    proc("lto_tape", S, [("#c:dusts/iron", 2), ("minecraft:string", 4), ("minecraft:black_dye", 1), (dc("controller_chip"), 1)],
         [(dc("lto_tape"), 1)], time=160, energy=24)

    # ---- chip tester: binning by lithography quality (weight + bonus * quality / 100)
    T = "chip_tester"
    proc("cpu", T, [(dc("cpu_package"), 1)], [
        (dc("silicon_scrap"), 1, 1, 30, -25), (dc("controller_chip"), 2, 1, 20, -15), (dc("cpu_basic"), 1, 1, 40, -20),
        (dc("cpu_pro"), 1, 1, 10, 30), (dc("cpu_extreme"), 1, 1, 1, 20)], time=160, energy=20, binning=True)
    proc("gpu", T, [(dc("gpu_package"), 1)], [
        (dc("silicon_scrap"), 1, 1, 30, -25), (dc("gpu_core_basic"), 1, 1, 55, -20), (dc("gpu_core_pro"), 1, 1, 15, 45)],
         time=160, energy=20, binning=True)
    proc("dram", T, [(dc("dram_die"), 1)], [
        (dc("silicon_scrap"), 1, 1, 20, -15), (dc("dram_chip"), 1, 1, 65, -20), (dc("dram_chip_ecc"), 1, 1, 15, 40)],
         time=60, energy=20, binning=True)


def lang():
    EN, PT = g.EN, g.PT
    for m in ORE_METALS:
        n_en, n_pt = EN_NAMES[m], PT_NAMES[m]
        if m == "bauxite":
            EN[f"block.{MODID}.bauxite_ore"], PT[f"block.{MODID}.bauxite_ore"] = "Bauxite Ore", "Minério de Bauxite"
            EN[f"block.{MODID}.deepslate_bauxite_ore"] = "Deepslate Bauxite Ore"
            PT[f"block.{MODID}.deepslate_bauxite_ore"] = "Minério de Bauxite de Ardósia"
            EN[f"item.{MODID}.raw_bauxite"], PT[f"item.{MODID}.raw_bauxite"] = "Raw Bauxite", "Bauxite em Bruto"
            continue
        EN[f"block.{MODID}.{m}_ore"], PT[f"block.{MODID}.{m}_ore"] = f"{n_en} Ore", f"Minério de {n_pt}"
        EN[f"block.{MODID}.deepslate_{m}_ore"] = f"Deepslate {n_en} Ore"
        PT[f"block.{MODID}.deepslate_{m}_ore"] = f"Minério de {n_pt} de Ardósia"
        EN[f"item.{MODID}.raw_{m}"], PT[f"item.{MODID}.raw_{m}"] = f"Raw {n_en}", f"{n_pt} em Bruto"
    for m in INGOTS:
        EN[f"item.{MODID}.{m}_ingot"], PT[f"item.{MODID}.{m}_ingot"] = f"{EN_NAMES[m]} Ingot", f"Lingote de {PT_NAMES[m]}"
    for m in DUSTS:
        EN[f"item.{MODID}.{m}_dust"], PT[f"item.{MODID}.{m}_dust"] = f"{EN_NAMES[m]} Dust", f"Pó de {PT_NAMES[m]}"
    for m in PLATES:
        EN[f"item.{MODID}.{m}_plate"], PT[f"item.{MODID}.{m}_plate"] = f"{EN_NAMES[m]} Plate", f"Chapa de {PT_NAMES[m]}"
    for m in WIRES:
        EN[f"item.{MODID}.{m}_wire"], PT[f"item.{MODID}.{m}_wire"] = f"{EN_NAMES[m]} Wire", f"Fio de {PT_NAMES[m]}"
    for m in STORAGE_BLOCKS:
        EN[f"block.{MODID}.{m}_block"], PT[f"block.{MODID}.{m}_block"] = f"Block of {EN_NAMES[m]}", f"Bloco de {PT_NAMES[m]}"
    items_en = {
        "metallurgical_silicon": "Metallurgical Silicon", "polysilicon": "Polysilicon", "silicon_boule": "Monocrystalline Silicon Boule",
        "silicon_wafer": "Silicon Wafer", "silicon_scrap": "Silicon Scrap", "sulfuric_acid": "Sulfuric Acid",
        "photoresist": "Photoresist", "fiberglass_sheet": "Fiberglass Sheet (FR-4)", "copper_clad_board": "Copper-Clad Board",
        "blank_photomask": "Blank Photomask", "heatsink": "Heatsink", "fan_module": "Fan Module", "psu_module": "PSU Module",
        "hdd_platter": "HDD Platter", "hdd_motor": "HDD Spindle Motor", "cpu_package": "CPU Package (untested)",
        "gpu_package": "GPU Package (untested)", "dram_chip": "DRAM Chip", "dram_chip_ecc": "DRAM Chip (ECC grade)",
        "nand_chip": "NAND Flash Chip", "controller_chip": "Embedded Controller", "gpu_core_basic": "GPU Core",
        "gpu_core_pro": "GPU Core (Pro bin)"}
    items_pt = {
        "metallurgical_silicon": "Silício Metalúrgico", "polysilicon": "Polissilício", "silicon_boule": "Lingote de Silício Monocristalino",
        "silicon_wafer": "Wafer de Silício", "silicon_scrap": "Sucata de Silício", "sulfuric_acid": "Ácido Sulfúrico",
        "photoresist": "Fotorresiste", "fiberglass_sheet": "Folha de Fibra de Vidro (FR-4)", "copper_clad_board": "Placa Revestida a Cobre",
        "blank_photomask": "Fotomáscara Virgem", "heatsink": "Dissipador", "fan_module": "Módulo de Ventilação", "psu_module": "Fonte de Alimentação",
        "hdd_platter": "Prato de HDD", "hdd_motor": "Motor de HDD", "cpu_package": "Encapsulamento de CPU (por testar)",
        "gpu_package": "Encapsulamento de GPU (por testar)", "dram_chip": "Chip DRAM", "dram_chip_ecc": "Chip DRAM (grau ECC)",
        "nand_chip": "Chip NAND Flash", "controller_chip": "Controlador Embebido", "gpu_core_basic": "Núcleo de GPU",
        "gpu_core_pro": "Núcleo de GPU (bin Pro)"}
    chip_pt = {"cpu": "CPU", "gpu": "GPU", "dram": "DRAM", "nand": "NAND Flash"}
    for c in CHIPS:
        items_en[f"photomask_{c}"], items_pt[f"photomask_{c}"] = f"Photomask: {CHIP_EN[c]}", f"Fotomáscara: {chip_pt[c]}"
        items_en[f"exposed_wafer_{c}"], items_pt[f"exposed_wafer_{c}"] = f"Exposed Wafer ({CHIP_EN[c]})", f"Wafer Exposto ({chip_pt[c]})"
        items_en[f"etched_wafer_{c}"], items_pt[f"etched_wafer_{c}"] = f"Etched Wafer ({CHIP_EN[c]})", f"Wafer Gravado ({chip_pt[c]})"
        items_en[f"{c}_die"], items_pt[f"{c}_die"] = f"{CHIP_EN[c]} Die", f"Die de {chip_pt[c]}"
    for k, v in items_en.items():
        EN[f"item.{MODID}.{k}"] = v
        PT[f"item.{MODID}.{k}"] = items_pt[k]
    blocks_en = {
        "crusher": "Crusher", "alloy_furnace": "Electric Alloy Furnace", "metal_press": "Metal Press", "wiremill": "Wiremill",
        "assembler": "Assembler", "chemical_reactor": "Chemical Reactor", "wafer_saw": "Wafer Saw", "chip_tester": "Chip Tester",
        "arc_furnace_controller": "Electric Arc Furnace Controller", "crystal_puller_controller": "Crystal Puller Controller",
        "lithography_controller": "Lithography Cleanroom Controller", "combustion_generator": "Combustion Generator",
        "battery_bank": "Battery Bank (UPS)", "power_cable": "Copper Power Cable", "machine_casing": "Machine Casing",
        "heatproof_casing": "Heat-Proof Casing", "heating_coil": "Heating Coil", "graphite_electrode": "Graphite Electrode",
        "quartz_crucible": "Quartz Crucible", "cleanroom_casing": "Cleanroom Panel", "cleanroom_glass": "Cleanroom Glass",
        "hepa_filter": "HEPA Filter Unit", "duv_lens": "DUV Projection Lens", "euv_lens": "EUV Projection Optics"}
    blocks_pt = {
        "crusher": "Triturador", "alloy_furnace": "Forno de Ligas Elétrico", "metal_press": "Prensa", "wiremill": "Trefiladora",
        "assembler": "Montadora", "chemical_reactor": "Reator Químico", "wafer_saw": "Serra de Wafers", "chip_tester": "Testador de Chips",
        "arc_furnace_controller": "Controlador do Forno de Arco Elétrico", "crystal_puller_controller": "Controlador do Puxador de Cristais",
        "lithography_controller": "Controlador da Sala Limpa de Litografia", "combustion_generator": "Gerador a Combustão",
        "battery_bank": "Banco de Baterias (UPS)", "power_cable": "Cabo de Energia de Cobre", "machine_casing": "Carcaça de Máquina",
        "heatproof_casing": "Carcaça Refratária", "heating_coil": "Bobina de Aquecimento", "graphite_electrode": "Elétrodo de Grafite",
        "quartz_crucible": "Cadinho de Quartzo", "cleanroom_casing": "Painel de Sala Limpa", "cleanroom_glass": "Vidro de Sala Limpa",
        "hepa_filter": "Unidade de Filtro HEPA", "duv_lens": "Lente de Projeção DUV", "euv_lens": "Ótica de Projeção EUV"}
    for k, v in blocks_en.items():
        EN[f"block.{MODID}.{k}"] = v
        PT[f"block.{MODID}.{k}"] = blocks_pt[k]
    tips_en = {
        "crusher": "Ores to 2x dust, ingots to dust, coal to coal dust",
        "alloy_furnace": "Bronze, electrum, SAC solder, steel and fiberglass",
        "metal_press": "Ingots to plates", "wiremill": "Ingots to 2x wire",
        "assembler": "Up to 6 ingredients: boards, chip packages, RAM, drives, GPUs, photomasks",
        "chemical_reactor": "Acids, polysilicon, photoresist, PCB and wafer etching",
        "wafer_saw": "Slices boules into wafers and dices wafers into dies",
        "chip_tester": "Bins packaged chips into tiers (better lithography, better bins)",
        "arc_furnace": "Metallurgical silicon, aluminium and steel",
        "crystal_puller": "Grows monocrystalline silicon boules (Czochralski)",
        "lithography": "Exposes wafers through a photomask"}
    tips_pt = {
        "crusher": "Minérios para 2x pó, lingotes para pó, carvão para pó de carvão",
        "alloy_furnace": "Bronze, electrum, solda SAC, aço e fibra de vidro",
        "metal_press": "Lingotes para chapas", "wiremill": "Lingotes para 2x fio",
        "assembler": "Até 6 ingredientes: placas, encapsulamentos, RAM, discos, GPUs, fotomáscaras",
        "chemical_reactor": "Ácidos, polissilício, fotorresiste, PCB e gravação de wafers",
        "wafer_saw": "Corta lingotes em wafers e wafers em dies",
        "chip_tester": "Classifica os chips por tier (melhor litografia, melhores bins)",
        "arc_furnace": "Silício metalúrgico, alumínio e aço",
        "crystal_puller": "Faz crescer lingotes de silício monocristalino (Czochralski)",
        "lithography": "Expõe wafers através de uma fotomáscara"}
    for k in tips_en:
        EN[f"tooltip.{MODID}.machine.{k}"] = tips_en[k]
        PT[f"tooltip.{MODID}.machine.{k}"] = tips_pt[k]
    EN.update({
        "tooltip.datacenter.multiblock": "Multiblock controller · %sx%sx%s structure",
        "tooltip.datacenter.chip.quality": "Lithography quality: %s%% (%s)",
        "gui.datacenter.machine.energy": "%s / %s FE",
        "gui.datacenter.machine.usage": "Draws %s FE/t while running",
        "gui.datacenter.machine.tool": "Mask",
        "gui.datacenter.machine.tool_hint": "Photomask slot (worn by each exposure)",
        "gui.datacenter.machine.state.idle": "Idle: no matching recipe",
        "gui.datacenter.machine.state.running": "Running · %s%%",
        "gui.datacenter.machine.state.no_power": "No power (needs %s FE/t)",
        "gui.datacenter.machine.state.output_full": "Output full",
        "gui.datacenter.machine.state.incomplete": "Structure incomplete",
        "gui.datacenter.machine.quality": "Process: %s%% quality (%s)",
        "gui.datacenter.multiblock.missing": "%s: layer %s, row %s, col %s",
        "gui.datacenter.multiblock.air": "Air",
        "gui.datacenter.multiblock.wall": "Cleanroom wall/glass/door",
        "gui.datacenter.multiblock.lens": "DUV or EUV lens",
        "gui.datacenter.power.stored": "Stored: %s / %s FE",
        "gui.datacenter.power.fuel": "Fuel",
        "gui.datacenter.power.burning": "Burning",
        "gui.datacenter.power.no_fuel": "No fuel",
        "gui.datacenter.power.in": "Charging: %s FE/t",
        "gui.datacenter.power.out": "Output: %s FE/t",
        "datacenter.configuration.recipeMode": "Recipe mode",
        "datacenter.configuration.power": "Power",
        "datacenter.configuration.generatorOutput": "Generator output (FE/t)",
        "datacenter.configuration.generatorCapacity": "Generator buffer (FE)",
        "datacenter.configuration.batteryCapacity": "Battery capacity (FE)",
        "datacenter.configuration.batteryTransfer": "Battery transfer (FE/t)",
        "datacenter.configuration.cableRange": "Cable search range",
        "datacenter.configuration.machines": "Machines",
        "datacenter.configuration.machineCapacity": "Machine buffer (FE)",
        "datacenter.configuration.machineSpeed": "Machine speed",
        "datacenter.configuration.duvQuality": "DUV lithography quality",
        "datacenter.configuration.euvQuality": "EUV lithography quality",
    })
    PT.update({
        "tooltip.datacenter.multiblock": "Controlador de multibloco · estrutura %sx%sx%s",
        "tooltip.datacenter.chip.quality": "Qualidade de litografia: %s%% (%s)",
        "gui.datacenter.machine.energy": "%s / %s FE",
        "gui.datacenter.machine.usage": "Consome %s FE/t a trabalhar",
        "gui.datacenter.machine.tool": "Máscara",
        "gui.datacenter.machine.tool_hint": "Ranhura da fotomáscara (gasta-se a cada exposição)",
        "gui.datacenter.machine.state.idle": "Parada: sem receita",
        "gui.datacenter.machine.state.running": "A trabalhar · %s%%",
        "gui.datacenter.machine.state.no_power": "Sem energia (precisa de %s FE/t)",
        "gui.datacenter.machine.state.output_full": "Saída cheia",
        "gui.datacenter.machine.state.incomplete": "Estrutura incompleta",
        "gui.datacenter.machine.quality": "Processo: qualidade %s%% (%s)",
        "gui.datacenter.multiblock.missing": "%s: camada %s, linha %s, coluna %s",
        "gui.datacenter.multiblock.air": "Ar",
        "gui.datacenter.multiblock.wall": "Parede/vidro/porta de sala limpa",
        "gui.datacenter.multiblock.lens": "Lente DUV ou EUV",
        "gui.datacenter.power.stored": "Armazenado: %s / %s FE",
        "gui.datacenter.power.fuel": "Combustível",
        "gui.datacenter.power.burning": "A queimar",
        "gui.datacenter.power.no_fuel": "Sem combustível",
        "gui.datacenter.power.in": "A carregar: %s FE/t",
        "gui.datacenter.power.out": "Saída: %s FE/t",
        "datacenter.configuration.recipeMode": "Modo de receitas",
        "datacenter.configuration.power": "Energia",
        "datacenter.configuration.generatorOutput": "Produção do gerador (FE/t)",
        "datacenter.configuration.generatorCapacity": "Buffer do gerador (FE)",
        "datacenter.configuration.batteryCapacity": "Capacidade da bateria (FE)",
        "datacenter.configuration.batteryTransfer": "Transferência da bateria (FE/t)",
        "datacenter.configuration.cableRange": "Alcance da pesquisa de cabos",
        "datacenter.configuration.machines": "Máquinas",
        "datacenter.configuration.machineCapacity": "Buffer das máquinas (FE)",
        "datacenter.configuration.machineSpeed": "Velocidade das máquinas",
        "datacenter.configuration.duvQuality": "Qualidade da litografia DUV",
        "datacenter.configuration.euvQuality": "Qualidade da litografia EUV",
    })


SIMPLE_ONLY = ["server_2u", "circuit_board", "hdd_drive", "ssd_drive", "nvme_drive", "cpu_basic", "cpu_pro", "cpu_extreme", "ram_16gb",
               "ram_64gb", "ram_16gb_ecc", "ram_64gb_ecc", "gpu_basic", "gpu_pro", "lto_tape"]


def restrict_simple():
    """The old crafting-table recipes of components only exist in SIMPLE mode."""
    import json
    for name in SIMPLE_ONLY:
        p = recipe_path(name)
        obj = json.load(open(p, encoding="utf-8"))
        obj["neoforge:conditions"] = [{"type": f"{MODID}:mode", "mode": "simple"}]
        g.write_json(p, obj)


# ----------------------------------------------------------------------------- bare-metal servers

SERVERS = {"server_1u": 1, "server_2u": 2, "server_4u": 4}
OS_MEDIA = {"os_compute": (47, 140, 255), "os_storage": (64, 200, 110), "os_hypervisor": (170, 90, 220)}


def t_server(units):
    """Chassis seen from the front-top; height grows with the rack units."""
    img = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(img)
    h = {1: 2, 2: 4, 4: 8}[units]
    top = 12 - h - 3
    d.polygon([(0, top + 3), (4, top), (15, top), (11, top + 3)], fill=rgba((58, 61, 67)))
    d.rectangle([0, top + 3, 11, top + 3 + h], fill=rgba((34, 36, 40)))
    d.polygon([(11, top + 3), (15, top), (15, top + h), (11, top + 3 + h)], fill=rgba((26, 27, 30)))
    rows = max(1, h // 2)
    for r in range(rows):
        y = top + 4 + r * 2
        for x in range(1, 9, 2):
            d.line([x, y, x, y], fill=rgba((150, 155, 162)))
    img.putpixel((10, top + 4), rgba((47, 140, 255)))
    img.putpixel((10, top + 2 + h), rgba((64, 255, 96)))
    d.text((0, 0), "", fill=(0, 0, 0, 0))
    return img


def t_board(sockets):
    img = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(img)
    d.rectangle([1, 1, 14, 14], fill=rgba((26, 96, 56)), outline=rgba((14, 58, 32)))
    for i in range(sockets):
        x = 3 + i * 6
        d.rectangle([x, 3, x + 4, 7], fill=rgba((170, 175, 182)), outline=rgba((90, 94, 100)))
    for i in range(4 if sockets == 1 else 8):
        x = 3 + i * (10 // (4 if sockets == 1 else 8) + 1)
        d.line([x, 9, x, 13], fill=rgba((24, 24, 28)))
    img.putpixel((13, 3), rgba((47, 212, 255)))  # BMC
    return img


def t_usb(color):
    img = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(img)
    d.rectangle([5, 1, 10, 4], fill=rgba((200, 202, 206)))
    d.rectangle([6, 2, 6, 2], fill=rgba((40, 40, 44)))
    d.rectangle([9, 2, 9, 2], fill=rgba((40, 40, 44)))
    d.rectangle([4, 5, 11, 14], fill=rgba((30, 32, 36)), outline=rgba((60, 62, 68)))
    d.rectangle([5, 7, 10, 11], fill=rgba(color))
    img.putpixel((7, 13), rgba((64, 255, 96)))
    return img


def baremetal():
    for n, u in SERVERS.items():
        g.save(t_server(u), "item", n)
    g.save(t_board(1), "item", "motherboard_single")
    g.save(t_board(2), "item", "motherboard_dual")
    for n, c in OS_MEDIA.items():
        g.save(t_usb(c), "item", n)
    for n in list(SERVERS) + ["motherboard_single", "motherboard_dual"] + list(OS_MEDIA):
        g.item_model(n, {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MODID}:item/{n}"}})
    # chassis: realistic uses steel plates, fan modules and a PSU; SIMPLE keeps an iron recipe for the 2U
    shaped("server_1u", ["SSS", "FPF"], {"S": "#c:plates/steel", "F": dc("fan_module"), "P": dc("psu_module")}, mode="realistic")
    shaped("server_2u_realistic", ["SSS", "FPF", "SSS"], {"S": "#c:plates/steel", "F": dc("fan_module"), "P": dc("psu_module")},
           result=dc("server_2u"), mode="realistic")
    shaped("server_4u", ["SSS", "FPF", "SFS"], {"S": "#c:plates/steel", "F": dc("fan_module"), "P": dc("psu_module")}, mode="realistic")
    shaped("server_1u_simple", ["III", "BCB"], {"I": "minecraft:iron_ingot", "B": "minecraft:iron_bars", "C": dc("circuit_board")},
           result=dc("server_1u"), mode="simple")
    shaped("server_4u_simple", ["III", "BCB", "IBI"], {"I": "minecraft:iron_ingot", "B": "minecraft:iron_bars",
                                                       "C": dc("circuit_board")}, result=dc("server_4u"), mode="simple")
    # motherboards and OS media
    S = "assembler"
    proc("motherboard_single", S, [(dc("circuit_board"), 2), ("#c:wires/copper", 4), ("#c:ingots/solder", 1),
                                   (dc("controller_chip"), 1)], [(dc("motherboard_single"), 1)], time=240, energy=32)
    proc("motherboard_dual", S, [(dc("circuit_board"), 3), ("#c:wires/copper", 8), ("#c:ingots/solder", 2),
                                 (dc("controller_chip"), 1), ("#c:wires/gold", 2)], [(dc("motherboard_dual"), 1)], time=300, energy=32)
    markers = {"os_compute": "minecraft:redstone", "os_storage": "minecraft:chest", "os_hypervisor": "minecraft:ender_pearl"}
    for n, marker in markers.items():
        proc(n, S, [(dc("nand_chip"), 1), (dc("controller_chip"), 1), ("#c:plates/aluminum", 1), (marker, 1)],
             [(dc(n), 1)], time=160, energy=24)
        shaped(n + "_simple", ["ICI", "RMR"], {"I": "minecraft:iron_ingot", "C": dc("circuit_board"), "R": "minecraft:redstone",
                                               "M": marker}, result=dc(n), mode="simple")
    shaped("motherboard_single_simple", ["CRC", "GIG"], {"C": dc("circuit_board"), "R": "minecraft:redstone",
                                                         "G": "minecraft:gold_nugget", "I": "minecraft:iron_ingot"},
           result=dc("motherboard_single"), mode="simple")
    shaped("motherboard_dual_simple", ["CRC", "GMG"], {"C": dc("circuit_board"), "R": "minecraft:redstone",
                                                       "G": "minecraft:gold_ingot", "M": dc("motherboard_single")},
           result=dc("motherboard_dual"), mode="simple")


def baremetal_lang():
    EN, PT = g.EN, g.PT
    EN.update({
        "item.datacenter.server_1u": "1U Server", "item.datacenter.server_2u": "2U Server", "item.datacenter.server_4u": "4U Server",
        "item.datacenter.motherboard_single": "Single-Socket Motherboard", "item.datacenter.motherboard_dual": "Dual-Socket Motherboard",
        "item.datacenter.os_compute": "Install Media: Compute OS", "item.datacenter.os_storage": "Install Media: Storage OS",
        "item.datacenter.os_hypervisor": "Install Media: Hypervisor",
        "tooltip.datacenter.motherboard": "%s CPU socket(s) · %s DIMM slots",
        "tooltip.datacenter.server.chassis": "%s chassis · %s drive bays · %s PCIe",
        "tooltip.datacenter.os.compute": "Gives CPU, RAM and GPUs to autocrafting; does not export its drives",
        "tooltip.datacenter.os.storage": "Serves its data drives to the network",
        "tooltip.datacenter.os.hypervisor": "Does both, with virtualisation overhead",
        "tooltip.datacenter.os.install": "Put it in a server's media slot and press Install",
        "tooltip.datacenter.drive.os": "Boot drive · %s",
        "gui.datacenter.os.compute": "Compute OS", "gui.datacenter.os.storage": "Storage OS", "gui.datacenter.os.hypervisor": "Hypervisor",
        "gui.datacenter.server.title": "Server %s (%s)",
        "gui.datacenter.server.board": "MB", "gui.datacenter.server.cores": "%s cores",
        "gui.datacenter.server.dimms": "Memory · %s GB",
        "gui.datacenter.server.bays": "Data bays (%s)",
        "gui.datacenter.server.install": "Install OS",
        "gui.datacenter.server.installing_short": "Installing",
        "gui.datacenter.server.install_hint": "Installs the OS of the media in the media slot onto the boot drive. The server must be powered, with a board, CPU and RAM.",
        "gui.datacenter.server.spec": "%s cores · %s GB",
        "gui.datacenter.server.state.no_board": "No motherboard",
        "gui.datacenter.server.state.no_cpu": "No CPU in a socket",
        "gui.datacenter.server.state.no_ram": "No RAM: POST failed",
        "gui.datacenter.server.state.no_boot_drive": "No bootable device",
        "gui.datacenter.server.state.no_os": "No operating system",
        "gui.datacenter.server.state.installing": "Installing OS... %s%%",
        "gui.datacenter.server.state.running": "Running · %s",
        "gui.datacenter.server.slot.cpu": "CPU socket", "gui.datacenter.server.slot.ram": "DIMM slot",
        "gui.datacenter.server.slot.drive": "Data drive bay", "gui.datacenter.server.slot.pcie": "PCIe slot (GPU)",
        "gui.datacenter.server.slot.board": "Motherboard", "gui.datacenter.server.slot.boot": "Boot drive (blank HDD/SSD/NVMe)",
        "gui.datacenter.server.slot.media": "OS install media (USB)",
        "message.datacenter.os.started": "OS installation started",
        "message.datacenter.os.no_server": "No server in this slot",
        "message.datacenter.os.busy": "Already installing",
        "message.datacenter.os.no_hardware": "The server needs a motherboard, a CPU and RAM to run the installer",
        "message.datacenter.os.no_boot": "Put a blank drive in the boot slot",
        "message.datacenter.os.no_media": "Put install media in the media slot",
        "message.datacenter.os.no_power": "The rack is offline",
        "message.datacenter.os.overheated": "The rack is critical (overheated): cool it below 70 °C first",
        "datacenter.configuration.osInstallSeconds": "OS install time (s)",
        "datacenter.configuration.osInstallUsage": "OS install usage (FE/t)",
        "datacenter.configuration.hypervisorEfficiency": "Hypervisor efficiency",
    })
    PT.update({
        "item.datacenter.server_1u": "Servidor 1U", "item.datacenter.server_2u": "Servidor 2U", "item.datacenter.server_4u": "Servidor 4U",
        "item.datacenter.motherboard_single": "Placa-Mãe Single-Socket", "item.datacenter.motherboard_dual": "Placa-Mãe Dual-Socket",
        "item.datacenter.os_compute": "Media de Instalação: SO de Computação", "item.datacenter.os_storage": "Media de Instalação: SO de Armazenamento",
        "item.datacenter.os_hypervisor": "Media de Instalação: Hipervisor",
        "tooltip.datacenter.motherboard": "%s socket(s) de CPU · %s slots DIMM",
        "tooltip.datacenter.server.chassis": "Chassis %s · %s baías de disco · %s PCIe",
        "tooltip.datacenter.os.compute": "Dá CPU, RAM e GPUs ao autocrafting; não exporta os discos",
        "tooltip.datacenter.os.storage": "Serve os discos de dados à rede",
        "tooltip.datacenter.os.hypervisor": "Faz as duas coisas, com perdas de virtualização",
        "tooltip.datacenter.os.install": "Põe-na na ranhura de media de um servidor e carrega em Instalar",
        "tooltip.datacenter.drive.os": "Disco de arranque · %s",
        "gui.datacenter.os.compute": "SO de Computação", "gui.datacenter.os.storage": "SO de Armazenamento", "gui.datacenter.os.hypervisor": "Hipervisor",
        "gui.datacenter.server.title": "Servidor %s (%s)",
        "gui.datacenter.server.board": "MB", "gui.datacenter.server.cores": "%s núcleos",
        "gui.datacenter.server.dimms": "Memória · %s GB",
        "gui.datacenter.server.bays": "Baías de dados (%s)",
        "gui.datacenter.server.install": "Instalar SO",
        "gui.datacenter.server.installing_short": "A instalar",
        "gui.datacenter.server.install_hint": "Instala o SO da media (ranhura de media) no disco de arranque. O servidor tem de estar ligado, com placa, CPU e RAM.",
        "gui.datacenter.server.spec": "%s núcleos · %s GB",
        "gui.datacenter.server.state.no_board": "Sem placa-mãe",
        "gui.datacenter.server.state.no_cpu": "Sem CPU no socket",
        "gui.datacenter.server.state.no_ram": "Sem RAM: falha no POST",
        "gui.datacenter.server.state.no_boot_drive": "Sem dispositivo de arranque",
        "gui.datacenter.server.state.no_os": "Sem sistema operativo",
        "gui.datacenter.server.state.installing": "A instalar o SO... %s%%",
        "gui.datacenter.server.state.running": "Ligado · %s",
        "gui.datacenter.server.slot.cpu": "Socket de CPU", "gui.datacenter.server.slot.ram": "Slot DIMM",
        "gui.datacenter.server.slot.drive": "Baía de disco de dados", "gui.datacenter.server.slot.pcie": "Slot PCIe (GPU)",
        "gui.datacenter.server.slot.board": "Placa-mãe", "gui.datacenter.server.slot.boot": "Disco de arranque (HDD/SSD/NVMe vazio)",
        "gui.datacenter.server.slot.media": "Media de instalação do SO (USB)",
        "message.datacenter.os.started": "Instalação do SO iniciada",
        "message.datacenter.os.no_server": "Não há servidor neste slot",
        "message.datacenter.os.busy": "Já está a instalar",
        "message.datacenter.os.no_hardware": "O servidor precisa de placa-mãe, CPU e RAM para correr o instalador",
        "message.datacenter.os.no_boot": "Põe um disco vazio na ranhura de arranque",
        "message.datacenter.os.no_media": "Põe uma media de instalação na ranhura de media",
        "message.datacenter.os.no_power": "O rack está offline",
        "message.datacenter.os.overheated": "O rack está crítico (sobreaquecido): arrefece-o abaixo de 70 °C primeiro",
        "datacenter.configuration.osInstallSeconds": "Tempo de instalação do SO (s)",
        "datacenter.configuration.osInstallUsage": "Consumo da instalação (FE/t)",
        "datacenter.configuration.hypervisorEfficiency": "Eficiência do hipervisor",
    })


# ----------------------------------------------------------------------------- SAN console

def t_san_front():
    """Rack-mount SAN management appliance: LCD with eight coloured LUN usage bars, status LEDs, FC ports."""
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (34, 36, 40), 2, 900)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba((60, 63, 69)))
    d.rectangle([3, 4, 28, 19], fill=rgba((8, 14, 20)), outline=rgba((80, 84, 90)))
    colors = [(47, 212, 255), (63, 212, 106), (224, 194, 63), (255, 138, 47), (200, 107, 255), (255, 92, 138),
              (127, 168, 255), (176, 184, 192)]
    fills = [10, 6, 12, 3, 8, 0, 5, 2]
    for i, (c, f) in enumerate(zip(colors, fills)):
        y = 6 + i * 1.6
        d.line([(5, int(y)), (5 + f + 2, int(y))], fill=rgba(c))
    d.text((0, 0), "", fill=(0, 0, 0, 0))
    for i in range(6):
        d.rectangle([4 + i * 4, 23, 6 + i * 4, 25], fill=rgba((12, 13, 15)))
        img.putpixel((5 + i * 4, 22), rgba((64, 255, 96) if i % 3 else (255, 170, 40)))
    d.rectangle([4, 28, 27, 29], fill=rgba((44, 46, 50)))
    return img


def san_lang_late():
    """Chiller, backup generator, UPS autonomy and JEI strings."""
    g.EN.update({
        "block.datacenter.chiller": "Water-Cooled Chiller",
        "gui.datacenter.chiller.water": "Water: %s / %s mB",
        "gui.datacenter.chiller.cooling": "Cooling %s racks / arrays",
        "gui.datacenter.chiller.idle": "Idle: needs FE, water and racks in range",
        "gui.datacenter.power.mode_always": "Mode: always",
        "gui.datacenter.power.mode_backup": "Mode: backup",
        "gui.datacenter.power.mode_hint": "Backup: only starts when a battery bank on its grid drops below 30 % and stops at 90 % (diesel backup). Always: burns whenever its buffer has room.",
        "gui.datacenter.power.autonomy": "On battery · autonomy %s",
        "gui.datacenter.power.charging": "Charging",
        "gui.datacenter.power.standby": "Standby",
        "tooltip.datacenter.machine.chiller": "Cools every rack and storage array within 8 blocks (needs FE and water)",
        "datacenter.configuration.chillerUsage": "Chiller usage (FE/t)",
        "datacenter.configuration.chillerCooling": "Chiller cooling (°/tick, shared)",
        "datacenter.configuration.chillerRange": "Chiller range (blocks)",
        "datacenter.configuration.chillerWater": "Chiller water use (mB/t)",
        "jei.datacenter.tool": "Not consumed: loses 1 durability",
        "jei.datacenter.chance": "Chance: %s%%",
        "jei.datacenter.bin": "Bin chance: %s (DUV) · %s (EUV)",
        "jei.datacenter.energy": "%s FE/t · %s FE",
        "jei.datacenter.binning": "One output, picked by chip quality",
        "jei.datacenter.stamp": "Wafer gets the lens quality",
        "jei.datacenter.multiblock": "Multiblock: see the controller's info",
        "jei.datacenter.info.arc_furnace": "3x3x3 multiblock. Layer 1: 9 heat-proof casings. Layer 2: casings around an empty centre, controller in the middle of the front. Layer 3: casings front and back, 3 graphite electrodes across the middle row.",
        "jei.datacenter.info.crystal_puller": "3x4x3 multiblock. Layer 1: heat-proof casings. Layer 2: heating coils around a quartz crucible, controller front-centre. Layer 3: casing corners, cleanroom glass on the sides, empty centre. Layer 4: heat-proof casings.",
        "jei.datacenter.info.lithography": "5x4x5 cleanroom. Floor: cleanroom panels. Walls (2 high): panels, cleanroom glass or doors, controller in the middle of the front wall. Ceiling: panels with a 3x3 of HEPA filters. Inside, centre of the floor level: a DUV lens (45 nm, 40 % quality) or EUV optics (7 nm, 85 %).",
        "jei.datacenter.info.san": "Assign each storage server, array and tape library to a LUN, and map LUNs to terminals, I/O modules and the autocrafting engine. Unmapped storage is invisible.",
        "jei.datacenter.info.chiller": "Shares 0.6 °/tick of cooling between every rack and storage array within 8 blocks while it has FE (80 FE/t) and water. A water source next to it refills the tank; buckets and pipes work too.",
        "jei.datacenter.info.os": "Put it in a server's media slot (next to a blank boot drive) and press Install OS. The media is not used up.",
        "jei.datacenter.info.server": "Bare metal: add a motherboard, CPUs, RAM and a boot drive, then install an OS from USB media. The OS sets the server's role.",
    })
    g.PT.update({
        "block.datacenter.chiller": "Chiller Arrefecido a Água",
        "gui.datacenter.chiller.water": "Água: %s / %s mB",
        "gui.datacenter.chiller.cooling": "A arrefecer %s racks / arrays",
        "gui.datacenter.chiller.idle": "Parado: precisa de FE, água e racks por perto",
        "gui.datacenter.power.mode_always": "Modo: contínuo",
        "gui.datacenter.power.mode_backup": "Modo: backup",
        "gui.datacenter.power.mode_hint": "Backup: só arranca quando um banco de baterias da rede desce abaixo de 30 % e pára aos 90 % (gerador diesel de emergência). Contínuo: queima sempre que o buffer tem espaço.",
        "gui.datacenter.power.autonomy": "Em bateria · autonomia %s",
        "gui.datacenter.power.charging": "A carregar",
        "gui.datacenter.power.standby": "Em espera",
        "tooltip.datacenter.machine.chiller": "Arrefece todos os racks e storage arrays num raio de 8 blocos (precisa de FE e água)",
        "datacenter.configuration.chillerUsage": "Consumo do chiller (FE/t)",
        "datacenter.configuration.chillerCooling": "Arrefecimento do chiller (°/tick, partilhado)",
        "datacenter.configuration.chillerRange": "Alcance do chiller (blocos)",
        "datacenter.configuration.chillerWater": "Consumo de água do chiller (mB/t)",
        "jei.datacenter.tool": "Não se gasta: perde 1 de durabilidade",
        "jei.datacenter.chance": "Probabilidade: %s%%",
        "jei.datacenter.bin": "Probabilidade do bin: %s (DUV) · %s (EUV)",
        "jei.datacenter.energy": "%s FE/t · %s FE",
        "jei.datacenter.binning": "Uma saída, escolhida pela qualidade",
        "jei.datacenter.stamp": "O wafer fica com a qualidade da lente",
        "jei.datacenter.multiblock": "Multibloco: vê a info do controlador",
        "jei.datacenter.info.arc_furnace": "Multibloco 3x3x3. Camada 1: 9 carcaças refratárias. Camada 2: carcaças à volta de um centro vazio, controlador no meio da frente. Camada 3: carcaças à frente e atrás, 3 elétrodos de grafite na linha do meio.",
        "jei.datacenter.info.crystal_puller": "Multibloco 3x4x3. Camada 1: carcaças refratárias. Camada 2: bobinas à volta de um cadinho de quartzo, controlador ao centro da frente. Camada 3: carcaças nos cantos, vidro de sala limpa nos lados, centro vazio. Camada 4: carcaças refratárias.",
        "jei.datacenter.info.lithography": "Sala limpa 5x4x5. Chão: painéis de sala limpa. Paredes (2 de altura): painéis, vidro de sala limpa ou portas, controlador no meio da parede da frente. Teto: painéis com 3x3 filtros HEPA. Dentro, ao centro: lente DUV (45 nm, qualidade 40 %) ou ótica EUV (7 nm, 85 %).",
        "jei.datacenter.info.san": "Atribui cada servidor de armazenamento, array e biblioteca de fitas a um LUN e mapeia os LUNs aos terminais, módulos e ao motor de autocrafting. O que não está mapeado não se vê.",
        "jei.datacenter.info.chiller": "Reparte 0.6 °/tick de arrefecimento por todos os racks e storage arrays num raio de 8 blocos enquanto tiver FE (80 FE/t) e água. Uma fonte de água ao lado enche o tanque; baldes e tubos também.",
        "jei.datacenter.info.os": "Põe-na na ranhura de media de um servidor (ao lado de um disco de arranque vazio) e carrega em Instalar SO. A media não se gasta.",
        "jei.datacenter.info.server": "Bare metal: põe placa-mãe, CPUs, RAM e um disco de arranque, e instala um SO a partir de uma pen USB. O SO define a função do servidor.",
    })


def t_chiller_front(on):
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (196, 199, 204), 2, 950)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba((140, 144, 150)))
    for cx in (9, 22):
        d.ellipse([cx - 7, 4, cx + 7, 18], fill=rgba((30, 32, 36)), outline=rgba((90, 94, 100)))
        for a in range(0, 360, 60):
            ang = math.radians(a + (25 if on else 0))
            d.line([(cx, 11), (cx + 6 * math.cos(ang), 11 + 6 * math.sin(ang))], fill=rgba((140, 146, 152)))
        d.ellipse([cx - 2, 9, cx + 2, 13], fill=rgba((80, 84, 90)))
    d.rectangle([3, 21, 28, 25], fill=rgba((40, 90, 190) if on else (40, 60, 90)))  # chilled water header
    d.rectangle([3, 27, 12, 29], fill=rgba((12, 20, 30)))
    d.line([(4, 28), (9, 28)], fill=rgba((47, 212, 255) if on else (30, 80, 100)))
    d.rectangle([24, 27, 26, 28], fill=rgba((64, 255, 96) if on else (255, 170, 40)))
    return img


def t_immersion_front(on):
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (60, 64, 70), 2, 960)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba((110, 114, 120)))
    d.rectangle([3, 3, 28, 24], fill=rgba((150, 210, 190) if on else (110, 150, 140)), outline=rgba((200, 205, 212)))
    for x in range(6, 27, 4):  # submerged server blades
        d.rectangle([x, 8, x + 2, 23], fill=rgba((30, 32, 36)))
        img.putpixel((x + 1, 10), rgba((64, 255, 96) if on else (40, 60, 44)))
    if on:
        for x, y in ((8, 6), (15, 5), (21, 7), (12, 6)):
            img.putpixel((x, y), rgba((230, 255, 245)))
    d.rectangle([4, 27, 27, 29], fill=rgba((30, 32, 36)))
    d.rectangle([24, 27, 26, 28], fill=rgba((64, 255, 96) if on else (255, 170, 40)))
    return img


def t_immersion_top():
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (60, 64, 70), 2, 961)
    d = ImageDraw.Draw(img)
    d.rectangle([2, 2, 29, 29], fill=rgba((150, 210, 190)), outline=rgba((200, 205, 212)))
    for x in range(5, 28, 4):
        d.line([(x, 4), (x, 27)], fill=rgba((40, 44, 50)))
    return img


def t_tower_casing():
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (150, 150, 146), 4, 970)
    d = ImageDraw.Draw(img)
    for y in range(3, 30, 4):  # louvres
        d.line([(2, y), (29, y)], fill=rgba((96, 98, 96)))
        d.line([(2, y + 1), (29, y + 1)], fill=rgba((184, 184, 180)))
    d.rectangle([0, 0, 31, 31], outline=rgba((110, 110, 106)))
    return img


def t_tower_fan():
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (112, 118, 128), 3, 971)
    d = ImageDraw.Draw(img)
    d.ellipse([2, 2, 29, 29], fill=rgba((30, 32, 36)), outline=rgba((170, 175, 182)), width=2)
    for a in range(0, 360, 45):
        ang = math.radians(a)
        d.line([(15.5, 15.5), (15.5 + 12 * math.cos(ang), 15.5 + 12 * math.sin(ang))], fill=rgba((150, 156, 164)), width=2)
    d.ellipse([12, 12, 19, 19], fill=rgba((90, 94, 100)))
    return img


def t_tower_front(on):
    img = t_tower_casing()
    d = ImageDraw.Draw(img)
    d.rectangle([6, 6, 25, 20], fill=rgba((12, 16, 22)), outline=rgba((90, 94, 100)))
    if on:
        for y in range(8, 19, 3):
            d.line([(8, y), (8 + (y * 5) % 12 + 4, y)], fill=rgba((47, 212, 255)))
    d.rectangle([22, 23, 24, 25], fill=rgba((64, 255, 96) if on else (255, 170, 40)))
    return img


def cooling3():
    g.save(t_immersion_front(False), "block", "immersion_tank_front")
    g.save(t_immersion_front(True), "block", "immersion_tank_front_on")
    g.save(t_immersion_top(), "block", "immersion_tank_top")
    g.save(t_tower_casing(), "block", "tower_casing")
    g.save(t_tower_fan(), "block", "tower_fan")
    g.save(t_tower_front(False), "block", "cooling_tower_front")
    g.save(t_tower_front(True), "block", "cooling_tower_front_on")
    for block, front, side, top in [("immersion_tank", "immersion_tank_front", "machine_side", "immersion_tank_top"),
                                    ("cooling_tower_controller", "cooling_tower_front", "tower_casing", "tower_casing")]:
        for suffix in ("", "_on"):
            g.block_model(block + suffix, {"parent": "minecraft:block/orientable", "textures": {
                "front": f"{MODID}:block/{front}{suffix}", "side": f"{MODID}:block/{side}", "top": f"{MODID}:block/{top}"}})
        variants = {}
        for facing, y in [("north", 0), ("east", 90), ("south", 180), ("west", 270)]:
            for active in ("false", "true"):
                v = {"model": f"{MODID}:block/{block}" + ("_on" if active == "true" else "")}
                if y:
                    v["y"] = y
                variants[f"active={active},facing={facing}"] = v
        g.blockstate(block, {"variants": variants})
        g.item_model(block, {"parent": f"{MODID}:block/{block}"})
    g.block_model("tower_casing", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{MODID}:block/tower_casing"}})
    g.block_model("tower_fan", {"parent": "minecraft:block/cube_column", "textures": {
        "end": f"{MODID}:block/tower_fan", "side": f"{MODID}:block/tower_casing"}})
    for b in ("tower_casing", "tower_fan"):
        g.blockstate(b, {"variants": {"": {"model": f"{MODID}:block/{b}"}}})
        g.item_model(b, {"parent": f"{MODID}:block/{b}"})
    import json
    for b in ("immersion_tank", "cooling_tower_controller", "tower_casing", "tower_fan"):
        g.write_json(os.path.join(g.DATA, MODID, "loot_table", "blocks", b + ".json"), {
            "type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
                                                  "entries": [{"type": "minecraft:item", "name": dc(b)}],
                                                  "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    p = os.path.join(g.DATA, "minecraft", "tags", "block", "mineable", "pickaxe.json")
    cur = json.load(open(p, encoding="utf-8"))["values"]
    g.write_json(p, {"values": cur + [dc(b) for b in ("immersion_tank", "cooling_tower_controller", "tower_casing", "tower_fan")]})
    # recipes (both modes: they use the production intermediates, which SIMPLE players can also make)
    shaped("immersion_tank", ["GGG", "GHG", "SPS"], {"G": "minecraft:glass", "H": dc("heatsink"), "S": "#c:plates/steel",
                                                     "P": dc("fan_module")})
    shaped("tower_casing", ["SCS", "CBC", "SCS"], {"S": "#c:plates/steel", "C": "minecraft:gray_concrete",
                                                   "B": "minecraft:iron_bars"}, count=8)
    shaped("tower_fan", ["FFF", "FMF", "FFF"], {"F": dc("fan_module"), "M": dc("hdd_motor")})
    shaped("cooling_tower_controller", ["TCT", "BMB", "TRT"], {"T": dc("tower_casing"), "C": dc("circuit_board"),
                                                               "B": "minecraft:water_bucket", "M": dc("machine_casing"),
                                                               "R": "minecraft:comparator"})
    # coal oil only: the slimeball is what tells photoresist (slime + coal dust + bottle) apart in the same reactor
    proc("dielectric_coolant", "chemical_reactor", [("#c:dusts/coal", 2), ("minecraft:glass_bottle", 2)],
         [(dc("dielectric_coolant"), 2)], time=200, energy=30)
    shaped("dielectric_coolant_simple", ["CSC", " B "], {"C": "minecraft:coal", "S": "minecraft:slime_ball",
                                                         "B": "minecraft:glass_bottle"}, result=dc("dielectric_coolant"), mode="simple")
    g.EN.update({
        "block.datacenter.immersion_tank": "Immersion Cooling Tank",
        "block.datacenter.cooling_tower_controller": "Cooling Tower Controller",
        "block.datacenter.tower_casing": "Cooling Tower Casing",
        "block.datacenter.tower_fan": "Cooling Tower Fan",
        "item.datacenter.dielectric_coolant": "Dielectric Coolant",
        "tooltip.datacenter.machine.cooling_tower": "Serves every chiller within 16 blocks: x2 cooling, no water from their tanks",
        "gui.datacenter.multiblock.water": "Water source (basin)",
        "gui.datacenter.immersion.coolant": "Coolant: %s / %s mB",
        "gui.datacenter.immersion.cooling": "Cooling %s racks / arrays",
        "gui.datacenter.immersion.idle": "Idle: needs FE, coolant and a touching rack",
        "gui.datacenter.tower.serving": "Serving %s chiller(s)",
        "gui.datacenter.chiller.tower": "Cooling tower",
        "jei.datacenter.info.immersion": "Touching racks and storage arrays are submerged in dielectric coolant: each loses 0.25 °/tick (5 in-row units) for a 10 FE/t pump. The coolant degrades slowly; refill it with Dielectric Coolant bottles (right-click or hopper).",
        "jei.datacenter.info.cooling_tower": "3x5x3 multiblock of cooling tower casings. Layer 2: controller in the middle of the front, water source block in the centre (the basin). Layers 3-4: hollow centre. Layer 5: a cooling tower fan in the centre of the roof. With 100 FE/t it serves every chiller within 16 blocks: they cool twice as hard and use no water of their own.",
        "jei.datacenter.transfer.no_result": "This recipe has no result to craft",
        "datacenter.configuration.immersionCooling": "Immersion cooling (°/tick each)",
        "datacenter.configuration.immersionUsage": "Immersion pump (FE/t)",
        "datacenter.configuration.immersionWear": "Coolant wear (mB/t)",
        "datacenter.configuration.towerUsage": "Cooling tower fan (FE/t)",
        "datacenter.configuration.towerBoost": "Cooling tower boost",
        "datacenter.configuration.towerRange": "Cooling tower range",
    })
    g.PT.update({
        "block.datacenter.immersion_tank": "Tanque de Refrigeração por Imersão",
        "block.datacenter.cooling_tower_controller": "Controlador da Torre de Arrefecimento",
        "block.datacenter.tower_casing": "Carcaça de Torre de Arrefecimento",
        "block.datacenter.tower_fan": "Ventilador de Torre de Arrefecimento",
        "item.datacenter.dielectric_coolant": "Fluido Dielétrico",
        "tooltip.datacenter.machine.cooling_tower": "Serve todos os chillers num raio de 16 blocos: arrefecimento x2, sem gastar a água deles",
        "gui.datacenter.multiblock.water": "Fonte de água (bacia)",
        "gui.datacenter.immersion.coolant": "Fluido: %s / %s mB",
        "gui.datacenter.immersion.cooling": "A arrefecer %s racks / arrays",
        "gui.datacenter.immersion.idle": "Parado: precisa de FE, fluido e um rack encostado",
        "gui.datacenter.tower.serving": "A servir %s chiller(s)",
        "gui.datacenter.chiller.tower": "Torre de arrefecimento",
        "jei.datacenter.info.immersion": "Os racks e storage arrays encostados ficam submersos em fluido dielétrico: cada um perde 0.25 °/tick (5 unidades in-row) por 10 FE/t de bomba. O fluido degrada-se devagar; repõe com frascos de Fluido Dielétrico (clique direito ou funil).",
        "jei.datacenter.info.cooling_tower": "Multibloco 3x5x3 de carcaças de torre. Camada 2: controlador no meio da frente, fonte de água no centro (a bacia). Camadas 3-4: centro vazio. Camada 5: ventilador no centro do telhado. Com 100 FE/t serve todos os chillers num raio de 16 blocos: arrefecem o dobro e não gastam água própria.",
        "jei.datacenter.transfer.no_result": "Esta receita não tem resultado para fabricar",
        "datacenter.configuration.immersionCooling": "Arrefecimento por imersão (°/tick cada)",
        "datacenter.configuration.immersionUsage": "Bomba de imersão (FE/t)",
        "datacenter.configuration.immersionWear": "Desgaste do fluido (mB/t)",
        "datacenter.configuration.towerUsage": "Ventilador da torre (FE/t)",
        "datacenter.configuration.towerBoost": "Reforço da torre",
        "datacenter.configuration.towerRange": "Alcance da torre",
    })


def chiller():
    g.save(t_chiller_front(False), "block", "chiller_front")
    g.save(t_chiller_front(True), "block", "chiller_front_on")
    for suffix in ("", "_on"):
        g.block_model("chiller" + suffix, {"parent": "minecraft:block/orientable", "textures": {
            "front": f"{MODID}:block/chiller_front{suffix}", "side": f"{MODID}:block/cooler_side",
            "top": f"{MODID}:block/cooler_top"}})
    variants = {}
    for facing, y in [("north", 0), ("east", 90), ("south", 180), ("west", 270)]:
        for active in ("false", "true"):
            v = {"model": f"{MODID}:block/chiller" + ("_on" if active == "true" else "")}
            if y:
                v["y"] = y
            variants[f"active={active},facing={facing}"] = v
    g.blockstate("chiller", {"variants": variants})
    g.item_model("chiller", {"parent": f"{MODID}:block/chiller"})
    shaped("chiller", ["AFA", "HMH", "CBC"], {"A": "#c:plates/aluminum", "F": dc("fan_module"), "H": dc("heatsink"),
                                              "M": dc("machine_casing"), "C": "#c:plates/copper", "B": "minecraft:water_bucket"},
           mode="realistic")
    shaped("chiller_simple", ["IFI", "BMB", "IRI"], {"I": "minecraft:iron_ingot", "F": dc("cooling_fan"), "B": "minecraft:water_bucket",
                                                     "M": dc("machine_casing"), "R": "minecraft:redstone"},
           result=dc("chiller"), mode="simple")
    g.write_json(os.path.join(g.DATA, MODID, "loot_table", "blocks", "chiller.json"), {
        "type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
                                              "entries": [{"type": "minecraft:item", "name": dc("chiller")}],
                                              "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    import json
    p = os.path.join(g.DATA, "minecraft", "tags", "block", "mineable", "pickaxe.json")
    cur = json.load(open(p, encoding="utf-8"))["values"]
    g.write_json(p, {"values": cur + [dc("chiller")]})


def san():
    g.save(t_san_front(), "block", "san_console_front")
    g.block_model("san_console", {"parent": "minecraft:block/orientable", "textures": {
        "front": f"{MODID}:block/san_console_front", "side": f"{MODID}:block/storage_array_side",
        "top": f"{MODID}:block/rack_top"}})
    g.blockstate("san_console", g.horizontal_variants(f"{MODID}:block/san_console"))
    g.item_model("san_console", {"parent": f"{MODID}:block/san_console"})
    shaped("san_console", ["GGG", "CNC", "IRI"], {"G": "minecraft:glass_pane", "C": dc("circuit_board"),
                                                  "N": "minecraft:comparator", "I": "minecraft:iron_ingot",
                                                  "R": "minecraft:redstone"})
    g.write_json(os.path.join(g.DATA, MODID, "loot_table", "blocks", "san_console.json"), {
        "type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
                                              "entries": [{"type": "minecraft:item", "name": dc("san_console")}],
                                              "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    import json
    p = os.path.join(g.DATA, "minecraft", "tags", "block", "mineable", "pickaxe.json")
    cur = json.load(open(p, encoding="utf-8"))["values"]
    g.write_json(p, {"values": cur + [dc("san_console")]})
    g.EN.update({
        "block.datacenter.san_console": "SAN Console",
        "gui.datacenter.san.tab.volumes": "Volumes", "gui.datacenter.san.tab.storage": "Storage", "gui.datacenter.san.tab.hosts": "Hosts",
        "gui.datacenter.san.lun_info": "%s · %s dev · %s hosts",
        "gui.datacenter.san.dev.server": "Server %s (%s) · %s",
        "gui.datacenter.san.dev.array": "Storage Array %s · %s",
        "gui.datacenter.san.dev.tape": "Tape Library · %s",
        "gui.datacenter.san.host.terminal": "Storage Terminal", "gui.datacenter.san.host.import": "Import Module",
        "gui.datacenter.san.host.export": "Export Module", "gui.datacenter.san.host.crafting": "Autocrafting engine",
        "gui.datacenter.san.unmapped": "no LUN",
        "gui.datacenter.san.lun_hint": "Left click: next LUN · right click: previous · — = unassigned",
        "gui.datacenter.san.host_hint": "Click a LUN to map or unmap it for this host",
        "gui.datacenter.san.rename_hint": "Click to rename the volume",
        "gui.datacenter.san.offline": "Not linked to a network controller",
        "gui.datacenter.san.empty.volumes": "No volumes",
        "gui.datacenter.san.empty.storage": "No storage servers, arrays or tape libraries",
        "gui.datacenter.san.empty.hosts": "No hosts",
        "gui.datacenter.san.footer.volumes": "Assign devices in Storage, then map hosts in Hosts",
        "gui.datacenter.san.footer.storage": "Unassigned devices (—) are invisible to every host",
        "gui.datacenter.san.footer.hosts": "A host only sees and writes to its mapped LUNs",
        "gui.datacenter.san.mapping_off": "Mapping disabled (config): every host sees everything",
        "message.datacenter.san.unmapped": "No SAN volume mapped to this terminal: map one in a SAN Console",
        "datacenter.configuration.san": "SAN",
        "datacenter.configuration.requireMapping": "Require LUN mapping",
    })
    g.PT.update({
        "block.datacenter.san_console": "Consola SAN",
        "gui.datacenter.san.tab.volumes": "Volumes", "gui.datacenter.san.tab.storage": "Discos", "gui.datacenter.san.tab.hosts": "Hosts",
        "gui.datacenter.san.lun_info": "%s · %s disp. · %s hosts",
        "gui.datacenter.san.dev.server": "Servidor %s (%s) · %s",
        "gui.datacenter.san.dev.array": "Storage Array %s · %s",
        "gui.datacenter.san.dev.tape": "Biblioteca de Fitas · %s",
        "gui.datacenter.san.host.terminal": "Terminal de Armazenamento", "gui.datacenter.san.host.import": "Módulo de Importação",
        "gui.datacenter.san.host.export": "Módulo de Exportação", "gui.datacenter.san.host.crafting": "Motor de autocrafting",
        "gui.datacenter.san.unmapped": "sem LUN",
        "gui.datacenter.san.lun_hint": "Clique esquerdo: LUN seguinte · direito: anterior · — = sem volume",
        "gui.datacenter.san.host_hint": "Clica num LUN para o mapear ou desmapear neste host",
        "gui.datacenter.san.rename_hint": "Clica para mudar o nome do volume",
        "gui.datacenter.san.offline": "Sem ligação a um controlador de rede",
        "gui.datacenter.san.empty.volumes": "Sem volumes",
        "gui.datacenter.san.empty.storage": "Sem servidores de armazenamento, arrays ou bibliotecas",
        "gui.datacenter.san.empty.hosts": "Sem hosts",
        "gui.datacenter.san.footer.volumes": "Atribui dispositivos em Armazenamento e mapeia hosts em Hosts",
        "gui.datacenter.san.footer.storage": "Dispositivos sem volume (—) não são vistos por nenhum host",
        "gui.datacenter.san.footer.hosts": "Um host só vê e escreve nos LUNs mapeados",
        "gui.datacenter.san.mapping_off": "Mapeamento desligado (config): todos veem tudo",
        "message.datacenter.san.unmapped": "Nenhum volume SAN mapeado neste terminal: mapeia um numa Consola SAN",
        "datacenter.configuration.san": "SAN",
        "datacenter.configuration.requireMapping": "Exigir mapeamento de LUNs",
    })


def t_cloud_screen():
    """Cloud terminal display: the storage UI with a cloud badge and a latency bar."""
    img = Image.new("RGBA", (32, 32), rgba((10, 14, 28)))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 2], fill=rgba((70, 60, 170)))
    d.line([1, 1, 8, 1], fill=rgba((220, 220, 255)))
    # cloud badge
    for cx, cy, r in ((24, 7, 3), (27, 6, 2), (21, 8, 2)):
        d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=rgba((180, 200, 255)))
    d.rectangle([19, 8, 29, 9], fill=rgba((180, 200, 255)))
    colors = [(90, 200, 255), (230, 190, 60), (200, 205, 215), (60, 220, 110), (220, 60, 60), (170, 71, 240)]
    for i in range(12):
        x, y = 2 + (i % 3) * 5, 5 + (i // 3) * 4
        d.rectangle([x, y, x + 3, y + 2], fill=rgba((22, 26, 44)))
        d.rectangle([x + 1, y + 1, x + 2, y + 1], fill=rgba(colors[i % len(colors)]))
    d.rectangle([2, 22, 29, 22], fill=rgba((30, 34, 60)))  # round-trip bar
    for x in range(2, 30, 3):
        img.putpixel((x, 22), rgba((150, 130, 255)))
    grain(img, (0, 24, 31, 31), (24, 25, 28), 1, 990)
    return img


def t_gateway_front(on):
    """1U-style edge router: SFP cages with link LEDs, a cloud logo and status lights."""
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (34, 36, 40), 2, 991)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba((70, 73, 80)))
    for row, y in enumerate((5, 17)):
        d.rectangle([2, y, 29, y + 8], fill=rgba((20, 21, 24)), outline=rgba((60, 62, 68)))
        for i in range(6):
            x = 4 + i * 4
            d.rectangle([x, y + 2, x + 2, y + 6], fill=rgba((8, 9, 10)), outline=rgba((120, 124, 130)))
            lit = on and (i + row) % 3 != 2
            img.putpixel((x + 1, y + 1), rgba((64, 255, 96) if lit else (30, 50, 34)))
    # cloud logo
    col = (150, 130, 255) if on else (70, 66, 100)
    for cx, cy, r in ((6, 2, 1), (9, 2, 2), (12, 2, 1)):
        d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=rgba(col))
    d.rectangle([26, 27, 28, 28], fill=rgba((64, 255, 96) if on else (255, 170, 40)))
    d.rectangle([22, 27, 24, 28], fill=rgba((150, 130, 255) if on else (40, 40, 60)))
    return img


def t_link_card():
    img = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([1, 3, 14, 12], radius=1, fill=rgba((60, 54, 140)), outline=rgba((30, 26, 80)))
    d.rectangle([3, 5, 6, 8], fill=rgba((220, 190, 90)))  # chip
    d.line([(4, 5), (4, 8)], fill=rgba((170, 140, 60)))
    for cx, cy, r in ((10, 7, 1), (12, 6, 1), (11, 8, 1)):
        d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=rgba((200, 215, 255)))
    d.line([(8, 10), (13, 10)], fill=rgba((150, 140, 220)))
    return img


def t_wireless_terminal():
    """A handheld terminal: dark body, cyan screen with item cells, antenna."""
    img = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(img)
    d.line([(11, 0), (11, 3)], fill=rgba((150, 160, 170)))
    d.point((11, 0), fill=rgba((255, 90, 80)))
    d.rounded_rectangle([3, 3, 13, 15], radius=1, fill=rgba((44, 50, 58)), outline=rgba((20, 24, 30)))
    d.rectangle([4, 4, 12, 10], fill=rgba((12, 26, 34)))
    for i, c in enumerate([(47, 212, 255), (63, 212, 106), (224, 194, 63), (255, 138, 47), (200, 107, 255), (127, 168, 255)]):
        x, y = 5 + (i % 3) * 3, 5 + (i // 3) * 3
        d.rectangle([x, y, x + 1, y + 1], fill=rgba(c))
    d.line([(5, 12), (11, 12)], fill=rgba((90, 100, 112)))
    d.line([(5, 14), (8, 14)], fill=rgba((47, 212, 255)))
    return img


def cloud():
    g.save(t_wireless_terminal(), "item", "wireless_terminal")
    g.item_model("wireless_terminal", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MODID}:item/wireless_terminal"}})
    g.save(t_cloud_screen(), "block", "cloud_terminal_screen")
    g.save(t_gateway_front(False), "block", "cloud_gateway_front")
    g.save(t_gateway_front(True), "block", "cloud_gateway_front_on")
    g.save(t_link_card(), "item", "cloud_link_card")
    g.block_model("cloud_terminal", {"parent": f"{MODID}:block/terminal", "textures": {
        "particle": f"{MODID}:block/terminal_bezel", "screen": f"{MODID}:block/cloud_terminal_screen"}})
    g.blockstate("cloud_terminal", g.horizontal_variants(f"{MODID}:block/cloud_terminal"))
    g.item_model("cloud_terminal", {"parent": f"{MODID}:block/cloud_terminal"})
    g.block_model("cloud_gateway", {"parent": "minecraft:block/orientable", "textures": {
        "front": f"{MODID}:block/cloud_gateway_front_on", "side": f"{MODID}:block/storage_array_side",
        "top": f"{MODID}:block/rack_top"}})
    g.blockstate("cloud_gateway", g.horizontal_variants(f"{MODID}:block/cloud_gateway"))
    g.item_model("cloud_gateway", {"parent": f"{MODID}:block/cloud_gateway"})
    g.item_model("cloud_link_card", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MODID}:item/cloud_link_card"}})
    import json
    for b in ("cloud_terminal", "cloud_gateway"):
        g.write_json(os.path.join(g.DATA, MODID, "loot_table", "blocks", b + ".json"), {
            "type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
                                                  "entries": [{"type": "minecraft:item", "name": dc(b)}],
                                                  "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    p = os.path.join(g.DATA, "minecraft", "tags", "block", "mineable", "pickaxe.json")
    cur = json.load(open(p, encoding="utf-8"))["values"]
    g.write_json(p, {"values": cur + [dc("cloud_terminal"), dc("cloud_gateway")]})
    shaped("cloud_gateway", ["EFE", "CMC", "IRI"], {"E": "minecraft:ender_pearl", "F": dc("fiber_cable"), "C": dc("circuit_board"),
                                                    "M": dc("controller_chip"), "I": "minecraft:iron_ingot", "R": "minecraft:redstone"},
           mode="realistic")
    shaped("cloud_gateway_simple", ["EFE", "CRC", "III"], {"E": "minecraft:ender_pearl", "F": dc("fiber_cable"),
                                                           "C": dc("circuit_board"), "I": "minecraft:iron_ingot",
                                                           "R": "minecraft:redstone"}, result=dc("cloud_gateway"), mode="simple")
    shaped("cloud_terminal", [" E ", "CTC"], {"E": "minecraft:ender_eye", "C": dc("circuit_board"), "T": dc("terminal")})
    shaped("cloud_link_card", ["PCP"], {"P": "minecraft:paper", "C": dc("circuit_board")})
    shaped("wireless_terminal", [" A ", "ITI", " B "], {"A": "minecraft:lightning_rod", "I": "minecraft:iron_ingot",
                                                       "T": dc("terminal"), "B": dc("cloud_link_card")})
    g.EN.update({
        "block.datacenter.cloud_gateway": "Cloud Gateway",
        "block.datacenter.cloud_terminal": "Cloud Terminal",
        "item.datacenter.cloud_link_card": "Cloud Link Card",
        "tooltip.datacenter.cloud_card.empty": "Use on a Cloud Gateway, then on Cloud Terminals",
        "tooltip.datacenter.cloud_card.linked": "Gateway: %s %s, %s, %s",
        "message.datacenter.cloud.card_set": "Link card set to the gateway at %s, %s, %s",
        "message.datacenter.cloud.card_empty": "This card is not linked: use it on a Cloud Gateway first",
        "message.datacenter.cloud.paired": "Paired with the gateway in %s at %s, %s, %s · latency %s ms",
        "message.datacenter.cloud.unpaired": "Cloud Terminal not paired",
        "message.datacenter.cloud.pair_hint": "Pair it: use a Cloud Link Card on a gateway, then on this terminal",
        "message.datacenter.cloud.unreachable": "Gateway unreachable: is its network loaded and online?",
        "message.datacenter.cloud.no_energy": "Not enough FE on the network for the cloud round trip",
        "message.datacenter.cloud.gateway_online": "Cloud Gateway online: map its LUNs in a SAN Console (host \"Cloud Gateway\")",
        "message.datacenter.cloud.gateway_offline": "Cloud Gateway not on an online network",
        "gui.datacenter.san.host.cloud": "Cloud Gateway",
        "datacenter.configuration.cloud": "Cloud",
        "datacenter.configuration.latency": "Latency (ticks)",
        "datacenter.configuration.dimensionLatency": "Latency across dimensions (ticks)",
        "datacenter.configuration.operationCost": "FE per cloud action",
        "datacenter.configuration.gatewayUsage": "Gateway usage (FE/t)",
        "datacenter.configuration.chunkLoad": "Gateway keeps its chunk loaded",
        "datacenter.configuration.craftMachines": "Other mods' machines (block=recipe type)",
        "datacenter.configuration.aisleSideCooling": "Cooling unit side-on",
        "datacenter.configuration.aisleWrongCooling": "Cooling unit facing the hot aisle",
        "datacenter.configuration.recirculationHeat": "Recirculation heat",
        "datacenter.configuration.pueRadius": "PUE radius",
        "jei.datacenter.info.machine_interface": "Autocrafting drives every machine touching a Machine Interface: furnaces, blast furnaces and smokers, this mod's machines (crusher, alloy furnace, assembler... deterministic recipes; put the photomask in the lithography tool slot yourself) and other mods' machines listed in craftMachines (\"block=recipe type\"). It sends the inputs in and takes the results and by-products back.",
        "jei.datacenter.info.cloud": "Cloud Gateway joins a network (40 FE/t) and keeps its chunk loaded. Use a Cloud Link Card on it, then on a Cloud Terminal placed anywhere, even in another dimension. The terminal sees the LUNs mapped to the gateway; every action waits for the round trip (0.3 s, 1 s across dimensions) and costs 200 FE.",
    })
    g.PT.update({
        "block.datacenter.cloud_gateway": "Gateway Cloud",
        "block.datacenter.cloud_terminal": "Terminal Cloud",
        "item.datacenter.cloud_link_card": "Cartão de Ligação Cloud",
        "tooltip.datacenter.cloud_card.empty": "Usa num Gateway Cloud e depois em Terminais Cloud",
        "tooltip.datacenter.cloud_card.linked": "Gateway: %s %s, %s, %s",
        "message.datacenter.cloud.card_set": "Cartão ligado ao gateway em %s, %s, %s",
        "message.datacenter.cloud.card_empty": "Este cartão não está ligado: usa-o primeiro num Gateway Cloud",
        "message.datacenter.cloud.paired": "Emparelhado com o gateway em %s (%s, %s, %s) · latência %s ms",
        "message.datacenter.cloud.unpaired": "Terminal Cloud não emparelhado",
        "message.datacenter.cloud.pair_hint": "Emparelha-o: usa um Cartão de Ligação Cloud num gateway e depois neste terminal",
        "message.datacenter.cloud.unreachable": "Gateway inacessível: a rede dele está carregada e online?",
        "message.datacenter.cloud.no_energy": "A rede não tem FE para a ida e volta à cloud",
        "message.datacenter.cloud.gateway_online": "Gateway Cloud online: mapeia os LUNs dele numa Consola SAN (host \"Gateway Cloud\")",
        "message.datacenter.cloud.gateway_offline": "Gateway Cloud fora de uma rede online",
        "gui.datacenter.san.host.cloud": "Gateway Cloud",
        "datacenter.configuration.cloud": "Cloud",
        "datacenter.configuration.latency": "Latência (ticks)",
        "datacenter.configuration.dimensionLatency": "Latência entre dimensões (ticks)",
        "datacenter.configuration.operationCost": "FE por ação na cloud",
        "datacenter.configuration.gatewayUsage": "Consumo do gateway (FE/t)",
        "datacenter.configuration.chunkLoad": "Gateway mantém o chunk carregado",
        "datacenter.configuration.craftMachines": "Máquinas de outros mods (bloco=tipo de receita)",
        "datacenter.configuration.aisleSideCooling": "Unidade de refrigeração de lado",
        "datacenter.configuration.aisleWrongCooling": "Unidade virada para o corredor quente",
        "datacenter.configuration.recirculationHeat": "Calor por recirculação",
        "datacenter.configuration.pueRadius": "Raio do PUE",
        "jei.datacenter.info.machine_interface": "O autocrafting usa todas as máquinas encostadas a uma Interface de Máquinas: fornalhas, altos-fornos e defumadores, as máquinas do mod (britadeira, forno de ligas, montadora... receitas determinísticas; a fotomáscara da litografia pões tu no slot da ferramenta) e máquinas de outros mods listadas em craftMachines (\"bloco=tipo de receita\"). Envia os ingredientes e recolhe os resultados e subprodutos.",
        "jei.datacenter.info.cloud": "O Gateway Cloud junta-se a uma rede (40 FE/t) e mantém o chunk carregado. Usa um Cartão de Ligação Cloud nele e depois num Terminal Cloud posto em qualquer sítio, até noutra dimensão. O terminal vê os LUNs mapeados no gateway; cada ação espera pela ida e volta (0.3 s, 1 s entre dimensões) e custa 200 FE.",
    })


def t_port_front():
    """Patch panel: a label strip over two rows of ports with link LEDs."""
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (34, 36, 40), 2, 995)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba((70, 73, 80)))
    d.rectangle([2, 3, 29, 8], fill=rgba((200, 204, 210)))
    for x in range(4, 28, 7):
        d.line([x, 5, x + 3, 5], fill=rgba((60, 64, 72)))
    d.polygon([(25, 4), (28, 6), (25, 7)], fill=rgba((40, 110, 210)))
    for row, y in enumerate((11, 20)):
        for i in range(4):
            x = 2 + i * 7
            d.rectangle([x, y, x + 6, y + 7], fill=rgba((12, 13, 15)), outline=rgba((120, 124, 130)))
            d.rectangle([x + 2, y + 4, x + 4, y + 6], fill=rgba((200, 160, 60)))
            img.putpixel((x + 1, y + 1), rgba((64, 255, 96) if (i + row) % 2 == 0 else (255, 170, 40)))
            img.putpixel((x + 5, y + 1), rgba((47, 140, 255)))
    d.rectangle([26, 29, 28, 30], fill=rgba((64, 255, 96)))
    return img


def access_port():
    """Access Port (0.6.1) plus the labels of the options added with it."""
    import json
    g.save(t_port_front(), "block", "access_port_front")
    g.block_model("access_port", {"parent": "minecraft:block/orientable", "textures": {
        "front": f"{MODID}:block/access_port_front", "side": f"{MODID}:block/storage_array_side",
        "top": f"{MODID}:block/rack_top"}})
    g.blockstate("access_port", g.horizontal_variants(f"{MODID}:block/access_port"))
    g.item_model("access_port", {"parent": f"{MODID}:block/access_port"})
    g.write_json(os.path.join(g.DATA, MODID, "loot_table", "blocks", "access_port.json"), {
        "type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
                                              "entries": [{"type": "minecraft:item", "name": dc("access_port")}],
                                              "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    p = os.path.join(g.DATA, "minecraft", "tags", "block", "mineable", "pickaxe.json")
    cur = json.load(open(p, encoding="utf-8"))["values"]
    g.write_json(p, {"values": cur + [dc("access_port")]})
    shaped("access_port", ["IHI", "CFC", "IHI"], {"I": "minecraft:iron_ingot", "H": "minecraft:hopper",
                                                  "C": dc("circuit_board"), "F": dc("fiber_cable")})
    g.EN.update({
        "block.datacenter.access_port": "Access Port",
        "message.datacenter.access_port.online": "Access Port online, %s LUN(s) mapped. Map them in a SAN Console (host \"Access Port\")",
        "message.datacenter.access_port.offline": "Access Port not on an online network",
        "gui.datacenter.san.host.port": "Access Port",
        "jei.datacenter.info.access_port": "Shows the network to pipes, hoppers and other mods' machines as one big inventory, on every side: they can put items in and take any stored item out. It is a SAN host: map its LUNs in a SAN Console. Transfers use the network's CPU budget and energy like a terminal.",
        "datacenter.configuration.restartReserveTicks": "Restart reserve (ticks of usage)",
        "datacenter.configuration.craftStallTimeout": "Stalled job timeout (s)",
        "datacenter.configuration.chunkLoad": "Network with a gateway keeps its chunks loaded",
    })
    g.PT.update({
        "block.datacenter.access_port": "Porta de Acesso",
        "message.datacenter.access_port.online": "Porta de Acesso online, %s LUN(s) mapeado(s). Mapeia-os numa Consola SAN (host \"Porta de Acesso\")",
        "message.datacenter.access_port.offline": "Porta de Acesso fora de uma rede online",
        "gui.datacenter.san.host.port": "Porta de Acesso",
        "jei.datacenter.info.access_port": "Mostra a rede a tubos, funis e máquinas de outros mods como um inventário grande, em todos os lados: podem pôr itens e tirar qualquer item guardado. É um host SAN: mapeia os LUNs dela numa Consola SAN. As transferências usam o orçamento de CPU e a energia da rede, como um terminal.",
        "datacenter.configuration.restartReserveTicks": "Reserva para religar (ticks de consumo)",
        "datacenter.configuration.craftStallTimeout": "Tempo limite de tarefa parada (s)",
        "datacenter.configuration.chunkLoad": "Rede com gateway mantém os chunks carregados",
    })
    g.EN["jei.datacenter.info.cloud"] = g.EN["jei.datacenter.info.cloud"].replace(
        "keeps its chunk loaded", "keeps the chunks of its network loaded")
    g.PT["jei.datacenter.info.cloud"] = g.PT["jei.datacenter.info.cloud"].replace(
        "mantém o chunk carregado", "mantém carregados os chunks da rede")


def logistics_lang():
    """Job list in the terminal and the import/export module filters (0.6.1)."""
    g.EN.update({
        "gui.datacenter.craft.list": "Job queue",
        "gui.datacenter.craft.back": "Back to the recipes",
        "gui.datacenter.craft.queue": "Job queue",
        "gui.datacenter.craft.job": "Job %s · %s items · %s%%",
        "gui.datacenter.craft.job_waiting": "Waiting for ingredients or a machine",
        "gui.datacenter.craft.job_running": "Running",
        "gui.datacenter.craft.job_hint": "Click: cancel this job · Shift+click: cancel all",
        "message.datacenter.craft.job_cancelled": "Job cancelled: %s",
        "gui.datacenter.io.mode_item": "Match: exact item",
        "gui.datacenter.io.mode_tag": "Match: by tag",
        "gui.datacenter.io.mode_hint": "By tag, a filter item also matches every item that shares one of its tags",
        "gui.datacenter.io.whitelist": "Whitelist: only the filter items",
        "gui.datacenter.io.blacklist": "Blacklist: everything but the filter items",
        "gui.datacenter.io.list_hint": "Click to switch",
        "gui.datacenter.io.filter_blacklist": "Never import",
        "gui.datacenter.io.amount_off_export": "No limit: fills the inventory",
        "gui.datacenter.io.amount_off_import": "No limit: takes them all",
        "gui.datacenter.io.amount_export": "Keeps %s in the inventory",
        "gui.datacenter.io.amount_import": "Leaves %s in the inventory",
        "gui.datacenter.io.amount_hint": "Scroll: ±1 · Shift+scroll: ±64",
        "gui.datacenter.io.import_hint": "Pulls items into the network. Empty filter: everything.",
        "item.datacenter.wireless_terminal": "Wireless Terminal",
        "tooltip.datacenter.wireless.unlinked": "Not linked: use it on a Cloud Gateway",
        "tooltip.datacenter.wireless.linked": "Linked to the gateway in %s at %s, %s, %s",
        "tooltip.datacenter.wireless.range": "Direct within %s blocks of the gateway; farther away through the cloud",
        "message.datacenter.wireless.linked": "Wireless Terminal linked to the gateway at %s, %s, %s",
        "message.datacenter.wireless.unlinked": "Use the Wireless Terminal on a Cloud Gateway first",
        "message.datacenter.wireless.out_of_range": "Out of range: get within %s blocks of the gateway",
        "jei.datacenter.info.wireless_terminal": "A Storage Terminal in your hand. Use it on a Cloud Gateway to link it, then use it anywhere. Within range of the gateway (64 blocks) every action costs 20 FE; farther away, or in another dimension, it works through the cloud with the Cloud Terminal latency and cost. It sees the LUNs mapped to the gateway.",
        "datacenter.configuration.wireless": "Wireless Terminal",
        "datacenter.configuration.range": "Range (blocks)",
        "datacenter.configuration.throughCloud": "Through the cloud out of range",
        "gui.datacenter.san.tab.access": "Access",
        "gui.datacenter.san.no_owner": "Nobody owns this network",
        "gui.datacenter.san.claim": "Claim",
        "gui.datacenter.san.role_owner": "owner",
        "gui.datacenter.san.role_member": "member",
        "gui.datacenter.san.member_hint": "Player name",
        "gui.datacenter.san.member_add": "Add",
        "gui.datacenter.san.member_add_hint": "Adds the player as a member (Enter also works)",
        "gui.datacenter.san.member_remove": "Remove this member",
        "gui.datacenter.san.footer.access_unowned": "Claim the network to choose its members",
        "gui.datacenter.san.footer.access_member": "Only the owner adds and removes members",
        "message.datacenter.security.denied": "This network belongs to %s: ask to be added as a member",
        "message.datacenter.security.owner": "Owner: %s · %s members",
        "message.datacenter.security.no_owner": "Nobody owns this network: claim it in a SAN Console",
        "message.datacenter.security.claimed": "You own this network now",
        "message.datacenter.security.claim_first": "Claim the network first",
        "message.datacenter.security.added": "%s is a member now",
        "message.datacenter.security.removed": "%s is no longer a member",
        "message.datacenter.security.not_member": "%s is not a member",
        "message.datacenter.security.already": "%s is already a member",
        "message.datacenter.security.unknown": "Unknown player: %s",
        "message.datacenter.security.is_owner": "%s owns the network",
        "message.datacenter.security.full": "At most %s members",
        "datacenter.configuration.networkSecurity": "Network owner and members",
        "gui.datacenter.io.export_hint": "Pushes the filter items into the inventory in front.",
    })
    g.PT.update({
        "gui.datacenter.craft.list": "Fila de tarefas",
        "gui.datacenter.craft.back": "Voltar às receitas",
        "gui.datacenter.craft.queue": "Fila de tarefas",
        "gui.datacenter.craft.job": "Tarefa %s · %s itens · %s%%",
        "gui.datacenter.craft.job_waiting": "À espera de ingredientes ou de uma máquina",
        "gui.datacenter.craft.job_running": "A correr",
        "gui.datacenter.craft.job_hint": "Clique: cancela esta tarefa · Shift+clique: cancela todas",
        "message.datacenter.craft.job_cancelled": "Tarefa cancelada: %s",
        "gui.datacenter.io.mode_item": "Correspondência: item exato",
        "gui.datacenter.io.mode_tag": "Correspondência: por tag",
        "gui.datacenter.io.mode_hint": "Por tag, um item do filtro também apanha todos os itens que partilham uma tag com ele",
        "gui.datacenter.io.whitelist": "Lista branca: só os itens do filtro",
        "gui.datacenter.io.blacklist": "Lista negra: tudo menos os itens do filtro",
        "gui.datacenter.io.list_hint": "Clica para trocar",
        "gui.datacenter.io.filter_blacklist": "Nunca importar",
        "gui.datacenter.io.amount_off_export": "Sem limite: enche o inventário",
        "gui.datacenter.io.amount_off_import": "Sem limite: tira tudo",
        "gui.datacenter.io.amount_export": "Mantém %s no inventário",
        "gui.datacenter.io.amount_import": "Deixa %s no inventário",
        "gui.datacenter.io.amount_hint": "Roda: ±1 · Shift+roda: ±64",
        "gui.datacenter.io.import_hint": "Puxa itens para a rede. Filtro vazio: tudo.",
        "item.datacenter.wireless_terminal": "Terminal sem Fios",
        "tooltip.datacenter.wireless.unlinked": "Sem ligação: usa-o num Gateway Cloud",
        "tooltip.datacenter.wireless.linked": "Ligado ao gateway em %s, %s, %s, %s",
        "tooltip.datacenter.wireless.range": "Direto até %s blocos do gateway; mais longe, pela cloud",
        "message.datacenter.wireless.linked": "Terminal sem Fios ligado ao gateway em %s, %s, %s",
        "message.datacenter.wireless.unlinked": "Usa primeiro o Terminal sem Fios num Gateway Cloud",
        "message.datacenter.wireless.out_of_range": "Fora de alcance: aproxima-te até %s blocos do gateway",
        "jei.datacenter.info.wireless_terminal": "Um Terminal de Armazenamento na mão. Usa-o num Gateway Cloud para o ligar e depois usa-o em qualquer lado. Ao alcance do gateway (64 blocos) cada ação custa 20 FE; mais longe, ou noutra dimensão, funciona pela cloud com a latência e o custo do Terminal Cloud. Vê os LUNs mapeados no gateway.",
        "datacenter.configuration.wireless": "Terminal sem Fios",
        "datacenter.configuration.range": "Alcance (blocos)",
        "datacenter.configuration.throughCloud": "Pela cloud fora de alcance",
        "gui.datacenter.san.tab.access": "Acesso",
        "gui.datacenter.san.no_owner": "Esta rede não tem dono",
        "gui.datacenter.san.claim": "Reclamar",
        "gui.datacenter.san.role_owner": "dono",
        "gui.datacenter.san.role_member": "membro",
        "gui.datacenter.san.member_hint": "Nome do jogador",
        "gui.datacenter.san.member_add": "Juntar",
        "gui.datacenter.san.member_add_hint": "Junta o jogador como membro (também com Enter)",
        "gui.datacenter.san.member_remove": "Retirar este membro",
        "gui.datacenter.san.footer.access_unowned": "Reclama a rede para escolheres os membros",
        "gui.datacenter.san.footer.access_member": "Só o dono junta e retira membros",
        "message.datacenter.security.denied": "Esta rede é de %s: pede para te juntar como membro",
        "message.datacenter.security.owner": "Dono: %s · %s membros",
        "message.datacenter.security.no_owner": "Esta rede não tem dono: reclama-a numa Consola SAN",
        "message.datacenter.security.claimed": "Agora és o dono desta rede",
        "message.datacenter.security.claim_first": "Reclama a rede primeiro",
        "message.datacenter.security.added": "%s agora é membro",
        "message.datacenter.security.removed": "%s já não é membro",
        "message.datacenter.security.not_member": "%s não é membro",
        "message.datacenter.security.already": "%s já é membro",
        "message.datacenter.security.unknown": "Jogador desconhecido: %s",
        "message.datacenter.security.is_owner": "%s é o dono da rede",
        "message.datacenter.security.full": "No máximo %s membros",
        "datacenter.configuration.networkSecurity": "Dono e membros da rede",
        "gui.datacenter.io.export_hint": "Envia os itens do filtro para o inventário à frente.",
    })


def t_emitter_front(on):
    """Level Emitter: a bar gauge with a threshold mark and a redstone lamp."""
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (34, 36, 40), 2, 1101)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba((70, 73, 80)))
    d.rectangle([3, 4, 18, 27], fill=rgba((12, 13, 15)), outline=rgba((120, 124, 130)))
    for i, h in enumerate((6, 10, 15, 19)):
        x = 5 + i * 3
        d.rectangle([x, 26 - h, x + 1, 25], fill=rgba((47, 212, 255) if i < 3 else (63, 212, 106)))
    d.line([4, 12, 17, 12], fill=rgba((255, 90, 80)))
    lamp = (255, 60, 50) if on else (70, 20, 18)
    d.ellipse([21, 6, 28, 13], fill=rgba(lamp), outline=rgba((20, 20, 22)))
    if on:
        img.putpixel((23, 8), rgba((255, 200, 190)))
    d.rectangle([21, 17, 28, 19], fill=rgba((200, 204, 210)))
    d.rectangle([21, 22, 28, 24], fill=rgba((200, 204, 210)))
    d.polygon([(22, 18), (24, 17), (24, 19)], fill=rgba((40, 110, 210)))
    return img


def t_stock_front():
    """Stock Keeper: shelves of boxes with a gear and a status LED."""
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (34, 36, 40), 2, 1103)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba((70, 73, 80)))
    d.rectangle([2, 3, 29, 8], fill=rgba((200, 204, 210)))
    d.line([4, 5, 16, 5], fill=rgba((60, 64, 72)))
    d.polygon([(25, 4), (28, 6), (25, 7)], fill=rgba((40, 110, 210)))
    colors = [(224, 194, 63), (255, 138, 47), (63, 212, 106), (127, 168, 255), (200, 107, 255), (47, 212, 255)]
    for row, y in enumerate((11, 20)):
        d.line([2, y + 8, 18, y + 8], fill=rgba((120, 124, 130)))
        for i in range(3):
            x = 3 + i * 5
            c = colors[row * 3 + i]
            d.rectangle([x, y + 2, x + 3, y + 7], fill=rgba(c), outline=rgba(tuple(v // 2 for v in c)))
    cx, cy = 25, 20
    for dx, dy in ((0, -5), (0, 5), (-5, 0), (5, 0), (-4, -4), (4, 4), (-4, 4), (4, -4)):
        d.rectangle([cx + dx - 1, cy + dy - 1, cx + dx + 1, cy + dy + 1], fill=rgba((150, 156, 166)))
    d.ellipse([cx - 4, cy - 4, cx + 4, cy + 4], fill=rgba((150, 156, 166)))
    d.ellipse([cx - 1, cy - 1, cx + 1, cy + 1], fill=rgba((34, 36, 40)))
    d.rectangle([26, 29, 28, 30], fill=rgba((64, 255, 96)))
    return img


def automation():
    """Level Emitter, Stock Keeper and the redstone switch of the modules (0.7)."""
    import json
    g.save(t_emitter_front(False), "block", "level_emitter_front")
    g.save(t_emitter_front(True), "block", "level_emitter_front_on")
    g.save(t_stock_front(), "block", "stock_keeper_front")
    side = {"side": f"{MODID}:block/storage_array_side", "top": f"{MODID}:block/rack_top"}
    g.block_model("level_emitter", {"parent": "minecraft:block/orientable",
                                    "textures": dict(side, front=f"{MODID}:block/level_emitter_front")})
    g.block_model("level_emitter_on", {"parent": "minecraft:block/orientable",
                                       "textures": dict(side, front=f"{MODID}:block/level_emitter_front_on")})
    g.block_model("stock_keeper", {"parent": "minecraft:block/orientable",
                                   "textures": dict(side, front=f"{MODID}:block/stock_keeper_front")})
    rot = [("north", 0), ("east", 90), ("south", 180), ("west", 270)]

    def variants(model_off, model_on):
        out = {}
        for f, y in rot:
            for powered, m in (("false", model_off), ("true", model_on)):
                v = {"model": f"{MODID}:block/{m}"}
                if y:
                    v["y"] = y
                out[f"facing={f},powered={powered}"] = v
        return {"variants": out}

    g.blockstate("level_emitter", variants("level_emitter", "level_emitter_on"))
    g.blockstate("stock_keeper", variants("stock_keeper", "stock_keeper"))
    p = os.path.join(g.DATA, "minecraft", "tags", "block", "mineable", "pickaxe.json")
    cur = json.load(open(p, encoding="utf-8"))["values"]
    for name in ("level_emitter", "stock_keeper"):
        g.item_model(name, {"parent": f"{MODID}:block/{name}"})
        g.write_json(os.path.join(g.DATA, MODID, "loot_table", "blocks", f"{name}.json"), {
            "type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
                                                  "entries": [{"type": "minecraft:item", "name": dc(name)}],
                                                  "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
        cur = cur + [dc(name)]
    g.write_json(p, {"values": cur})
    shaped("level_emitter", ["IRI", "CXC", "IFI"], {"I": "minecraft:iron_ingot", "R": "minecraft:redstone_torch",
                                                    "C": dc("circuit_board"), "X": "minecraft:comparator",
                                                    "F": dc("fiber_cable")})
    shaped("stock_keeper", ["ICI", "TXT", "IFI"], {"I": "minecraft:iron_ingot", "C": "minecraft:crafter",
                                                   "T": dc("circuit_board"), "X": "minecraft:comparator",
                                                   "F": dc("fiber_cable")})
    g.EN.update({
        "block.datacenter.level_emitter": "Level Emitter",
        "block.datacenter.stock_keeper": "Stock Keeper",
        "gui.datacenter.san.host.emitter": "Level Emitter",
        "gui.datacenter.redstone.0": "Redstone: ignored",
        "gui.datacenter.redstone.1": "Redstone: works only with a signal",
        "gui.datacenter.redstone.2": "Redstone: works only without a signal",
        "gui.datacenter.redstone.hint": "Click to switch. The signal is read on this block",
        "gui.datacenter.emitter.at_least": "Signal when the network holds at least the amount",
        "gui.datacenter.emitter.below": "Signal when the network holds less than the amount",
        "gui.datacenter.emitter.amount_at_least": "Signal from %s",
        "gui.datacenter.emitter.amount_below": "Signal below %s",
        "gui.datacenter.emitter.item": "Watched item",
        "gui.datacenter.emitter.rule_at_least": "Signal at ≥ %s",
        "gui.datacenter.emitter.rule_below": "Signal at < %s",
        "gui.datacenter.emitter.now": "Now: %s",
        "gui.datacenter.emitter.hint": "Redstone signal from how many its LUNs hold.",
        "gui.datacenter.stock.items": "Items to keep in stock",
        "gui.datacenter.stock.amount": "Keeps %s in stock",
        "gui.datacenter.stock.amount_off": "No amount: ignored",
        "gui.datacenter.stock.hint": "Crafts more when the network holds less.",
        "gui.datacenter.io.amount_hint": "Scroll: ±1 · Shift: ±64 · Ctrl: ±1000",
        "jei.datacenter.info.level_emitter": "Emits a redstone signal (strength 15) from how many of one item the network holds: from an amount up, or below it. By tag, every item sharing a tag with it counts. No signal while the network is offline. It is a SAN host: map its LUNs in a SAN Console.",
        "jade.datacenter.owner": "Owner: %s",
        "jade.datacenter.cpu": "CPU: %s%% of %s cores",
        "jade.datacenter.jobs": "Crafting jobs: %s",
        "jade.datacenter.luns": "LUNs mapped: %s",
        "jade.datacenter.paused": "Paused by redstone",
        "jade.datacenter.temperature": "Temperature: %s °C",
        "config.jade.plugin_datacenter.network": "Advanced Datacenter: network status",
        "jei.datacenter.info.stock_keeper": "Keeps up to 9 items in stock through autocrafting: whenever the network holds fewer than the amount set for an item (counting queued jobs), it queues a job for the rest. Needs CPU cores or a GPU in the network. Redstone can pause it.",
    })
    g.PT.update({
        "block.datacenter.level_emitter": "Emissor de Nível",
        "block.datacenter.stock_keeper": "Gestor de Stock",
        "gui.datacenter.san.host.emitter": "Emissor de Nível",
        "gui.datacenter.redstone.0": "Redstone: ignorado",
        "gui.datacenter.redstone.1": "Redstone: só funciona com sinal",
        "gui.datacenter.redstone.2": "Redstone: só funciona sem sinal",
        "gui.datacenter.redstone.hint": "Clica para trocar. O sinal é lido neste bloco",
        "gui.datacenter.emitter.at_least": "Sinal quando a rede tem pelo menos a quantidade",
        "gui.datacenter.emitter.below": "Sinal quando a rede tem menos que a quantidade",
        "gui.datacenter.emitter.amount_at_least": "Sinal a partir de %s",
        "gui.datacenter.emitter.amount_below": "Sinal abaixo de %s",
        "gui.datacenter.emitter.item": "Item vigiado",
        "gui.datacenter.emitter.rule_at_least": "Sinal com ≥ %s",
        "gui.datacenter.emitter.rule_below": "Sinal com < %s",
        "gui.datacenter.emitter.now": "Agora: %s",
        "gui.datacenter.emitter.hint": "Sinal de redstone conforme o stock nos LUNs.",
        "gui.datacenter.stock.items": "Itens a manter em stock",
        "gui.datacenter.stock.amount": "Mantém %s em stock",
        "gui.datacenter.stock.amount_off": "Sem quantidade: ignorado",
        "gui.datacenter.stock.hint": "Fabrica mais quando a rede tem menos.",
        "gui.datacenter.io.amount_hint": "Roda: ±1 · Shift: ±64 · Ctrl: ±1000",
        "jei.datacenter.info.level_emitter": "Emite um sinal de redstone (força 15) conforme quantos itens de um tipo a rede tem: a partir de uma quantidade, ou abaixo dela. Por tag, contam todos os itens que partilham uma tag com ele. Sem sinal com a rede offline. É um host SAN: mapeia os LUNs dele numa Consola SAN.",
        "jade.datacenter.owner": "Dono: %s",
        "jade.datacenter.cpu": "CPU: %s%% de %s núcleos",
        "jade.datacenter.jobs": "Tarefas de autocrafting: %s",
        "jade.datacenter.luns": "LUNs mapeados: %s",
        "jade.datacenter.paused": "Em pausa pelo redstone",
        "jade.datacenter.temperature": "Temperatura: %s °C",
        "config.jade.plugin_datacenter.network": "Advanced Datacenter: estado da rede",
        "jei.datacenter.info.stock_keeper": "Mantém até 9 itens em stock com autocrafting: sempre que a rede tem menos que a quantidade definida para um item (contando as tarefas na fila), põe uma tarefa na fila para o resto. Precisa de núcleos de CPU ou de uma GPU na rede. O redstone pode pausá-lo.",
    })


# (name, parent, icon, items that unlock it, frame, EN title, EN description, PT title, PT description)
ADVANCEMENTS = [
    ("root", None, "controller", ["controller"], "task",
     "Advanced Datacenter", "Get a Network Controller: the heart of a datacenter",
     "Advanced Datacenter", "Arranja um Controlador de Rede: o coração de um datacenter"),
    ("bare_metal", "root", "server_2u", ["server_1u", "server_2u", "server_4u"], "task",
     "Bare Metal", "Assemble a server chassis",
     "Bare Metal", "Monta um chassis de servidor"),
    ("single_pane", "root", "terminal", ["terminal"], "task",
     "Single Pane of Glass", "Make a Storage Terminal to see the whole network",
     "Painel Único", "Faz um Terminal de Armazenamento para ver a rede toda"),
    ("redundancy", "bare_metal", "storage_array", ["storage_array"], "task",
     "Redundant Array", "Build a Storage Array: RAID keeps your items when a disk dies",
     "Redundância", "Constrói um Storage Array: o RAID guarda os itens quando um disco morre"),
    ("cold_storage", "redundancy", "lto_tape", ["lto_tape"], "task",
     "Cold Storage", "Make an LTO tape for the Tape Library",
     "Armazenamento a Frio", "Faz uma fita LTO para a Biblioteca de Fitas"),
    ("keep_cool", "bare_metal", "chiller", ["chiller", "immersion_tank", "cooling_tower_controller"], "task",
     "Keep It Cool", "Get a chiller, an immersion tank or a cooling tower",
     "Sangue Frio", "Arranja um chiller, um tanque de imersão ou uma torre de arrefecimento"),
    ("fab", "root", "cpu_die", ["cpu_die", "dram_die", "nand_die", "gpu_die"], "task",
     "Fab Life", "Cut your first die from a wafer",
     "Vida de Fábrica", "Corta o teu primeiro die de uma wafer"),
    ("euv", "fab", "euv_lens", ["euv_lens"], "goal",
     "Extreme Ultraviolet", "Make EUV optics for the lithography machine",
     "Ultravioleta Extremo", "Faz a ótica EUV para a máquina de litografia"),
    ("top_bin", "euv", "cpu_extreme", ["cpu_extreme", "gpu_pro"], "challenge",
     "Top Bin", "Get an Extreme CPU or a Pro GPU",
     "Topo de Gama", "Arranja um CPU Extreme ou uma GPU Pro"),
    ("cloud", "single_pane", "cloud_gateway", ["cloud_gateway"], "task",
     "Head in the Cloud", "Build a Cloud Gateway",
     "Cabeça nas Nuvens", "Constrói um Gateway Cloud"),
    ("untethered", "cloud", "wireless_terminal", ["wireless_terminal"], "goal",
     "Untethered", "Make a Wireless Terminal",
     "Sem Fios", "Faz um Terminal sem Fios"),
    ("just_in_time", "single_pane", "stock_keeper", ["stock_keeper", "level_emitter"], "goal",
     "Just in Time", "Automate the network with a Stock Keeper or a Level Emitter",
     "Just in Time", "Automatiza a rede com um Gestor de Stock ou um Emissor de Nível"),
]


def advancements(entries=None):
    """Advancements (0.7): one per milestone, unlocked by having the item."""
    for name, parent, icon, items, frame, en_t, en_d, pt_t, pt_d in (entries or ADVANCEMENTS):
        display = {"icon": {"id": dc(icon)},
                   "title": {"translate": f"advancements.datacenter.{name}.title"},
                   "description": {"translate": f"advancements.datacenter.{name}.description"},
                   "frame": frame, "show_toast": True, "announce_to_chat": parent is not None, "hidden": False}
        adv = {}
        if parent is None:
            display["background"] = "minecraft:textures/block/gray_concrete.png"
        else:
            adv["parent"] = dc(parent)
        adv["display"] = display
        adv["criteria"] = {"has_item": {"trigger": "minecraft:inventory_changed",
                                        "conditions": {"items": [{"items": [dc(i) for i in items]}]}}}
        g.write_json(os.path.join(g.DATA, MODID, "advancement", f"{name}.json"), adv)
        g.EN[f"advancements.datacenter.{name}.title"] = en_t
        g.EN[f"advancements.datacenter.{name}.description"] = en_d
        g.PT[f"advancements.datacenter.{name}.title"] = pt_t
        g.PT[f"advancements.datacenter.{name}.description"] = pt_d


def sounds():
    """The mod's sounds (0.7): sounds.json, subtitles and the .ogg files from gen_sounds.py."""
    import gen_sounds
    gen_sounds.run(os.path.join(g.ASSETS, "sounds"))
    g.write_json(os.path.join(g.ASSETS, "sounds.json"), {
        name: {"sounds": [f"{MODID}:{name}"], "subtitle": f"subtitles.{MODID}.{name}"} for name in gen_sounds.SOUNDS})
    for name, (en, pt) in gen_sounds.SOUNDS.items():
        g.EN[f"subtitles.{MODID}.{name}"] = en
        g.PT[f"subtitles.{MODID}.{name}"] = pt
    g.EN["datacenter.configuration.sounds"] = "Network sounds"
    g.PT["datacenter.configuration.sounds"] = "Sons da rede"


def t_manual():
    """The Datacenter Manual: a dark-blue book with a small rack and a cyan link on the cover."""
    img = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(img)
    d.rectangle([3, 1, 13, 14], fill=rgba((26, 46, 78)), outline=rgba((12, 20, 36)))
    d.rectangle([2, 1, 3, 14], fill=rgba((16, 28, 50)))
    d.line([(4, 15), (13, 15)], fill=rgba((220, 220, 210)))
    d.rectangle([6, 4, 10, 10], fill=rgba((30, 32, 36)), outline=rgba((120, 124, 130)))
    for y in (5, 7, 9):
        d.line([(7, y), (9, y)], fill=rgba((64, 255, 96) if y != 7 else (47, 212, 255)))
    d.line([(6, 12), (11, 12)], fill=rgba((47, 212, 255)))
    return img


# Manual pages (EN, PT): a vanilla book page holds about 14 short lines.
MANUAL = [
    ("§lAdvanced Datacenter§r\n\nBuild a datacenter: servers, storage, cooling and automation.\n\nThis manual covers the basics. The full guide is the mod's wiki.",
     "§lAdvanced Datacenter§r\n\nConstrói um datacenter: servidores, armazenamento, refrigeração e automação.\n\nEste manual tem o essencial. O guia completo é a wiki do mod."),
    ("§l1. Power§r\n\nPlace a Network Controller and give it power: a Combustion Generator, a Battery Bank or any FE source, through Power Cable.",
     "§l1. Energia§r\n\nColoca um Controlador de Rede e dá-lhe energia: um Gerador a Combustão, um Banco de Baterias ou outra fonte de FE, com Cabo de Energia."),
    ("§l2. Network§r\n\nConnect the controller, racks and terminals with Fiber Optic Cable. Network blocks also connect when they touch.\n\nOnly one controller per network!",
     "§l2. Rede§r\n\nLiga o controlador, os racks e os terminais com Cabo de Fibra Ótica. Os blocos da rede também ligam quando se tocam.\n\nSó um controlador por rede!"),
    ("§l3. Servers§r\n\nPut server chassis in a Server Rack. Each one needs a motherboard, a CPU, RAM, a boot drive and an OS. Data drives hold the items.",
     "§l3. Servidores§r\n\nPõe chassis de servidor num Rack. Cada um precisa de motherboard, CPU, RAM, disco de arranque e SO. Os discos de dados guardam os itens."),
    ("§l4. SAN§r\n\nIn the SAN Console, map the storage (LUNs) to each host: terminals, modules, the autocrafting engine.\n\nA host with no LUNs sees nothing.",
     "§l4. SAN§r\n\nNa Consola SAN, mapeia o armazenamento (LUNs) a cada host: terminais, módulos, o motor de autocrafting.\n\nUm host sem LUNs não vê nada."),
    ("§l5. Terminal§r\n\nThe Storage Terminal shows every item: click to take, Shift-click to store.\n\n⚒ opens autocrafting: any crafting recipe, with the missing parts made too.",
     "§l5. Terminal§r\n\nO Terminal de Armazenamento mostra todos os itens: clica para tirar, Shift+clique para guardar.\n\n⚒ abre o autocrafting: qualquer receita, e as peças em falta."),
    ("§l6. Heat§r\n\nServers heat up. Cool them with Cooling Fans, a Chiller, Immersion Tanks or a Cooling Tower.\n\nHot racks slow down, then shut down.",
     "§l6. Calor§r\n\nOs servidores aquecem. Arrefece-os com Ventoinhas, um Chiller, Tanques de Imersão ou uma Torre de Arrefecimento.\n\nRacks quentes abrandam e depois desligam."),
    ("§l7. Storage§r\n\nA Storage Array joins drives in RAID; a spare drive rebuilds a dead one.\n\nA Tape Library keeps cold data cheaply on LTO tapes.",
     "§l7. Armazenamento§r\n\nUm Storage Array junta discos em RAID; um disco de reserva reconstrói um que morra.\n\nUma Biblioteca de Fitas guarda dados frios em fitas LTO."),
    ("§l8. Logistics§r\n\nImport and Export Modules move items to and from inventories. The Access Port opens the network to pipes. The Machine Interface lends furnaces and machines to autocrafting.",
     "§l8. Logística§r\n\nOs Módulos de Importação e Exportação movem itens de e para inventários. A Porta de Acesso abre a rede a tubos. A Interface de Máquinas empresta máquinas ao autocrafting."),
    ("§l9. Automation§r\n\nLevel Emitter: a redstone signal from a stored amount.\n\nStock Keeper: keeps items crafted.\n\nModules can run only with, or only without, a signal.",
     "§l9. Automação§r\n\nEmissor de Nível: sinal de redstone conforme o stock.\n\nGestor de Stock: mantém itens fabricados.\n\nOs módulos podem trabalhar só com sinal ou só sem sinal."),
    ("§l10. Cloud§r\n\nA Cloud Gateway lets Cloud Terminals and the Wireless Terminal reach the network from anywhere, even other dimensions.",
     "§l10. Cloud§r\n\nUm Gateway Cloud deixa os Terminais Cloud e o Terminal sem Fios chegar à rede de qualquer lado, até de outras dimensões."),
    ("§l11. Multiplayer§r\n\nWhoever places the controller owns the network. Add members in the SAN Console, Access tab.\n\nOthers cannot open, break or extend it.",
     "§l11. Multijogador§r\n\nQuem coloca o controlador é o dono da rede. Junta membros na Consola SAN, separador Acesso.\n\nOs outros não a abrem, partem nem ligam blocos."),
    ("§l12. Chips§r\n\nIn realistic mode, CPUs, GPUs, RAM and drives come from the fab: crystal puller, lithography cleanroom, wafer saw and chip tester.\n\nJEI shows every step.",
     "§l12. Chips§r\n\nNo modo realista, CPUs, GPUs, RAM e discos saem da fábrica: puxador de cristais, sala limpa de litografia, serra de wafers e testador.\n\nO JEI mostra cada passo."),
    ("§l13. Fluids§r\n\nThe network stores fluids too: a bucket takes the room of one item.\n\nIn the terminal, right-click with a full bucket to pour, click a fluid with an empty one to fill.",
     "§l13. Fluidos§r\n\nA rede também guarda fluidos: um balde ocupa o espaço de um item.\n\nNo terminal, clique direito com um balde cheio despeja; clique num fluido com um vazio enche."),
]


def manual():
    """Datacenter Manual (0.7): an item that opens a book with the basics."""
    g.save(t_manual(), "item", "manual")
    g.item_model("manual", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MODID}:item/manual"}})
    write_recipe("manual", {"type": "minecraft:crafting_shapeless", "category": "misc",
                            "ingredients": [ing("minecraft:book"), ing(dc("fiber_cable"))],
                            "result": {"id": dc("manual"), "count": 1}})
    g.EN["item.datacenter.manual"] = "Datacenter Manual"
    g.PT["item.datacenter.manual"] = "Manual do Datacenter"
    g.EN["jei.datacenter.info.manual"] = "Use it to read the basics of the mod: power, network, servers, SAN, heat, storage, logistics, automation, cloud, multiplayer, chips and fluids."
    g.PT["jei.datacenter.info.manual"] = "Usa-o para ler o essencial do mod: energia, rede, servidores, SAN, calor, armazenamento, logística, automação, cloud, multijogador, chips e fluidos."
    for i, (en, pt) in enumerate(MANUAL, 1):
        g.EN[f"guide.datacenter.page.{i}"] = en
        g.PT[f"guide.datacenter.page.{i}"] = pt


def t_fluid_drop(highlight):
    """A drop: layer 0 is a light-grey body the fluid's colour tints, layer 1 an untinted outline and shine."""
    img = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(img)
    body = [(8, 1), (9, 3), (11, 6), (12, 9), (12, 11), (11, 13), (9, 14), (7, 14), (5, 13), (4, 11), (4, 9), (5, 6), (7, 3)]
    if not highlight:
        d.polygon(body, fill=rgba((235, 235, 235)))
        d.ellipse([5, 8, 11, 14], fill=rgba((205, 205, 205)))
    else:
        d.line(body + [body[0]], fill=rgba((20, 24, 30), 200))
        d.line([(6, 9), (6, 11)], fill=rgba((255, 255, 255), 220))
        d.point((7, 7), fill=rgba((255, 255, 255), 200))
    return img


def fluids():
    """Fluids in the network (0.7): the hidden fluid drop item and its strings."""
    g.save(t_fluid_drop(False), "item", "fluid_drop")
    g.save(t_fluid_drop(True), "item", "fluid_drop_overlay")
    g.item_model("fluid_drop", {"parent": "minecraft:item/generated", "textures": {
        "layer0": f"{MODID}:item/fluid_drop", "layer1": f"{MODID}:item/fluid_drop_overlay"}})
    g.EN.update({
        "item.datacenter.fluid_drop": "Fluid",
        "tooltip.datacenter.fluid": "Fluid in the network: amounts in mB (1000 mB = 1 bucket)",
        "tooltip.datacenter.fluid_hint": "Click it holding an empty bucket or tank to fill it; right-click the grid with a full one to pour it in",
        "datacenter.configuration.ioFluidPerOperation": "Fluid per operation (mB)",
    })
    g.PT.update({
        "item.datacenter.fluid_drop": "Fluido",
        "tooltip.datacenter.fluid": "Fluido na rede: quantidades em mB (1000 mB = 1 balde)",
        "tooltip.datacenter.fluid_hint": "Clica nele com um balde ou tanque vazio para o encher; clique direito na grelha com um cheio para o despejar",
        "datacenter.configuration.ioFluidPerOperation": "Fluido por operação (mB)",
    })
    g.EN["gui.datacenter.io.import_hint"] = "Pulls items and fluids into the network. Empty filter: everything."
    g.PT["gui.datacenter.io.import_hint"] = "Puxa itens e fluidos para a rede. Filtro vazio: tudo."
    g.EN["gui.datacenter.io.export_hint"] = "Pushes the filter items, or a bucket's fluid, into the block in front."
    g.PT["gui.datacenter.io.export_hint"] = "Envia os itens do filtro, ou o fluido de um balde, para o bloco à frente."
    # the modules and the Access Port now also move fluids
    g.EN["jei.datacenter.info.access_port"] += " Fluid pipes can fill and drain the network's fluids too."
    g.PT["jei.datacenter.info.access_port"] += " Os tubos de fluidos também enchem e esvaziam os fluidos da rede."



def t_containment():
    """Containment Panel: a dark frame around tinted, see-through glass."""
    img = Image.new("RGBA", (16, 16), rgba((150, 205, 230), 70))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=rgba((52, 56, 62)))
    d.rectangle([1, 1, 14, 14], outline=rgba((92, 98, 108), 230))
    d.line([(3, 12), (12, 3)], fill=rgba((235, 250, 255), 110))
    d.line([(6, 13), (13, 6)], fill=rgba((235, 250, 255), 70))
    return img


def t_billing_front():
    """Billing Console: a screen with an uptime graph, a coin slot and a receipt."""
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (34, 36, 40), 2, 1107)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba((70, 73, 80)))
    d.rectangle([3, 3, 28, 17], fill=rgba((10, 14, 18)), outline=rgba((120, 124, 130)))
    pts = [(5, 13), (9, 12), (12, 13), (15, 8), (18, 9), (21, 6), (26, 6)]
    d.line(pts, fill=rgba((63, 212, 106)))
    d.line([(5, 7), (26, 7)], fill=rgba((255, 138, 47)))
    d.rectangle([4, 21, 15, 23], fill=rgba((20, 22, 26)), outline=rgba((150, 156, 166)))
    d.ellipse([20, 20, 27, 27], fill=rgba((63, 212, 106)), outline=rgba((20, 110, 50)))
    d.line([(23, 21), (23, 26)], fill=rgba((20, 110, 50)))
    d.rectangle([5, 25, 14, 30], fill=rgba((230, 230, 222)))
    for y in (27, 29):
        d.line([(6, y), (12, y)], fill=rgba((120, 124, 130)))
    return img


def t_provider(front):
    """Pattern Provider: a grid of pattern cards; the front is the port that faces the machine."""
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (34, 36, 40), 2, 1109 if front else 1111)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba((70, 73, 80)))
    if front:
        d.rectangle([6, 6, 25, 25], fill=rgba((16, 18, 22)), outline=rgba((150, 156, 166)))
        d.rectangle([10, 10, 21, 21], fill=rgba((40, 110, 210)), outline=rgba((47, 212, 255)))
        d.rectangle([14, 14, 17, 17], fill=rgba((180, 230, 255)))
        for x, y in ((3, 3), (27, 3), (3, 27), (27, 27)):
            d.rectangle([x, y, x + 1, y + 1], fill=rgba((150, 156, 166)))
    else:
        for i in range(3):
            for j in range(3):
                x, y = 4 + i * 9, 4 + j * 9
                d.rectangle([x, y, x + 6, y + 6], fill=rgba((40, 70, 120)), outline=rgba((120, 160, 220)))
                d.line([(x + 2, y + 3), (x + 4, y + 3)], fill=rgba((47, 212, 255)))
    return img


def t_pattern():
    """Processing Pattern: a blue card with an input -> output trace."""
    img = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(img)
    d.rectangle([2, 2, 13, 13], fill=rgba((34, 62, 110)), outline=rgba((14, 24, 44)))
    d.rectangle([3, 3, 12, 12], outline=rgba((90, 140, 210)))
    d.rectangle([4, 5, 6, 7], fill=rgba((224, 194, 63)))
    d.rectangle([4, 9, 6, 10], fill=rgba((47, 140, 255)))
    d.line([(7, 7), (9, 7)], fill=rgba((220, 230, 240)))
    d.point((9, 6), fill=rgba((220, 230, 240)))
    d.point((9, 8), fill=rgba((220, 230, 240)))
    d.rectangle([10, 6, 11, 8], fill=rgba((63, 212, 106)))
    return img


def t_contract(seal):
    """Customer contract: a paper sheet with lines and a coloured seal."""
    img = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(img)
    d.rectangle([3, 1, 12, 14], fill=rgba((236, 232, 218)), outline=rgba((150, 140, 120)))
    for y in (3, 5, 7, 9):
        d.line([(5, y), (10 if y != 9 else 8, y)], fill=rgba((110, 110, 120)))
    d.ellipse([8, 10, 13, 15], fill=rgba(seal), outline=rgba(tuple(v // 2 for v in seal)))
    d.point((10, 12), fill=rgba(tuple(min(255, v + 70) for v in seal)))
    return img


def ops():
    """0.7: aisle containment, customer contracts and billing, Processing Patterns and the Pattern Provider."""
    import json
    # -- blocks
    g.save(t_containment(), "block", "containment_panel")
    g.block_model("containment_panel", {"parent": "minecraft:block/cube_all", "render_type": "minecraft:translucent",
                                        "textures": {"all": f"{MODID}:block/containment_panel"}})
    g.blockstate("containment_panel", {"variants": {"": {"model": f"{MODID}:block/containment_panel"}}})
    g.save(t_billing_front(), "block", "billing_console_front")
    side = {"side": f"{MODID}:block/storage_array_side", "top": f"{MODID}:block/rack_top"}
    g.block_model("billing_console", {"parent": "minecraft:block/orientable",
                                      "textures": dict(side, front=f"{MODID}:block/billing_console_front")})
    g.blockstate("billing_console", {"variants": {
        f"facing={f}": ({"model": f"{MODID}:block/billing_console", "y": y} if y else {"model": f"{MODID}:block/billing_console"})
        for f, y in [("north", 0), ("east", 90), ("south", 180), ("west", 270)]}})
    g.save(t_provider(True), "block", "pattern_provider_front")
    g.save(t_provider(False), "block", "pattern_provider_side")
    g.block_model("pattern_provider", {"parent": "minecraft:block/orientable_with_bottom", "textures": {
        "front": f"{MODID}:block/pattern_provider_front", "side": f"{MODID}:block/pattern_provider_side",
        "top": f"{MODID}:block/pattern_provider_side", "bottom": f"{MODID}:block/pattern_provider_side"}})
    rots = {"north": {}, "east": {"y": 90}, "south": {"y": 180}, "west": {"y": 270}, "up": {"x": 270}, "down": {"x": 90}}
    g.blockstate("pattern_provider", {"variants": {f"facing={f}": dict({"model": f"{MODID}:block/pattern_provider"}, **r)
                                                   for f, r in rots.items()}})
    p = os.path.join(g.DATA, "minecraft", "tags", "block", "mineable", "pickaxe.json")
    cur = json.load(open(p, encoding="utf-8"))["values"]
    for name in ("containment_panel", "billing_console", "pattern_provider"):
        g.item_model(name, {"parent": f"{MODID}:block/{name}"})
        g.write_json(os.path.join(g.DATA, MODID, "loot_table", "blocks", f"{name}.json"), {
            "type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
                                                  "entries": [{"type": "minecraft:item", "name": dc(name)}],
                                                  "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
        if dc(name) not in cur:
            cur = cur + [dc(name)]
    g.write_json(p, {"values": cur})
    # -- items
    g.save(t_pattern(), "item", "processing_pattern")
    g.item_model("processing_pattern", {"parent": "minecraft:item/generated",
                                        "textures": {"layer0": f"{MODID}:item/processing_pattern"}})
    for tier, seal in (("basic", (205, 127, 50)), ("business", (200, 204, 210)), ("enterprise", (240, 200, 60))):
        g.save(t_contract(seal), "item", f"contract_{tier}")
        g.item_model(f"contract_{tier}", {"parent": "minecraft:item/generated",
                                          "textures": {"layer0": f"{MODID}:item/contract_{tier}"}})
    # -- recipes
    shaped("containment_panel", ["GGG", "I I", "GGG"], {"G": "minecraft:glass", "I": "minecraft:iron_ingot"}, count=8)
    shaped("billing_console", ["IPI", "CXC", "IFI"], {"I": "minecraft:iron_ingot", "P": "minecraft:paper",
                                                      "C": dc("circuit_board"), "X": "minecraft:emerald",
                                                      "F": dc("fiber_cable")})
    shaped("pattern_provider", ["IHI", "CXC", "IFI"], {"I": "minecraft:iron_ingot", "H": "minecraft:hopper",
                                                       "C": dc("circuit_board"), "X": dc("machine_interface"),
                                                       "F": dc("fiber_cable")})

    def shapeless(name, items, count=1):
        write_recipe(name, {"type": "minecraft:crafting_shapeless", "category": "misc",
                            "ingredients": [ing(i) for i in items], "result": {"id": dc(name), "count": count}})

    shapeless("processing_pattern", ["minecraft:paper", "minecraft:paper", "minecraft:redstone", "minecraft:lapis_lazuli"])
    quill = ["minecraft:paper", "minecraft:ink_sac", "minecraft:feather"]
    shapeless("contract_basic", quill + ["minecraft:emerald"])
    shapeless("contract_business", quill + ["minecraft:gold_ingot", "minecraft:emerald", "minecraft:emerald"])
    shapeless("contract_enterprise", quill + ["minecraft:diamond", "minecraft:emerald_block"])
    # -- strings
    g.EN.update({
        "block.datacenter.containment_panel": "Containment Panel",
        "block.datacenter.billing_console": "Billing Console",
        "block.datacenter.pattern_provider": "Pattern Provider",
        "item.datacenter.processing_pattern": "Processing Pattern",
        "item.datacenter.processing_pattern.encoded": "Pattern: %s",
        "item.datacenter.contract_basic": "Basic Hosting Contract",
        "item.datacenter.contract_business": "Business Hosting Contract",
        "item.datacenter.contract_enterprise": "Enterprise Hosting Contract",
        "gui.datacenter.rack.contained.1": "Cold aisle contained",
        "gui.datacenter.rack.contained.2": "Hot aisle contained",
        "gui.datacenter.rack.contained.3": "Hot and cold aisles contained",
        "tooltip.datacenter.contract.terms": "Rents %s CPU cores · SLA %s%%",
        "tooltip.datacenter.contract.pay": "Pays %s × %s every %s min",
        "tooltip.datacenter.contract.idle": "Put it in a Billing Console on the network",
        "tooltip.datacenter.contract.cycle": "Cycle %s%% · uptime %s%%",
        "tooltip.datacenter.contract.last_met": "Last cycle: %s%% ✔ paid",
        "tooltip.datacenter.contract.last_missed": "Last cycle: %s%% ✘ SLA missed",
        "tooltip.datacenter.contract.billed": "Paid: %s · owed: %s",
        "tooltip.datacenter.contract.breaches": "SLA breaches: %s of %s",
        "tooltip.datacenter.contract.cancelled": "Cancelled by the customer",
        "tooltip.datacenter.pattern.blank": "Blank: use it to set inputs and outputs",
        "tooltip.datacenter.pattern.inputs": "Takes:",
        "tooltip.datacenter.pattern.outputs": "Gives:",
        "tooltip.datacenter.pattern.incomplete": "Needs an input and an output",
        "gui.datacenter.pattern.input_hint": "Input: click with an item (right-click: one)",
        "gui.datacenter.pattern.fluid_hint": "Fluid input: click with a bucket or tank",
        "gui.datacenter.pattern.output_hint": "Output: click with an item. The first one is what autocrafting plans",
        "gui.datacenter.pattern.amount_hint": "Scroll: ±1 · Shift: ±16 · empty hand clears",
        "gui.datacenter.pattern.fluid_amount_hint": "Scroll: ±100 mB · Shift: ±1000 mB · empty hand clears",
        "jei.datacenter.info.containment_panel": "Roof a cold or hot aisle with these panels, right above the racks and storage arrays (up to 3 blocks over them): each contained aisle makes their cooling units and chillers 25% more effective.",
        "jei.datacenter.info.billing_console": "Holds up to 9 customer contracts. Every second it checks the service: network online, enough CPU cores for all contracts and no critical rack or array. At the end of each cycle the customer pays into the network, or half when the uptime fell below the SLA; after 3 missed cycles they cancel.",
        "jei.datacenter.info.pattern_provider": "Place it against a machine and put Processing Patterns in it: autocrafting then makes their outputs by sending the items and fluids into the machine and taking the results back. Works with any machine that has item or fluid capabilities.",
        "jei.datacenter.info.processing_pattern": "Use it to set what one machine run takes (up to 9 items and 3 fluids) and gives (up to 3 items and 3 fluids). Sneak + use clears it. Put it in a Pattern Provider facing the machine.",
        "jei.datacenter.info.contract_basic": "A customer renting 8 CPU cores with a 95% SLA. Paid in emeralds every cycle in a Billing Console.",
        "jei.datacenter.info.contract_business": "A customer renting 32 CPU cores with a 99% SLA. Paid in emeralds every cycle in a Billing Console.",
        "jei.datacenter.info.contract_enterprise": "A customer renting 128 CPU cores with a 99.9% SLA. Paid in emeralds every cycle in a Billing Console.",
        "datacenter.configuration.containmentBonus": "Containment bonus",
        "datacenter.configuration.contracts": "Contracts",
        "datacenter.configuration.contractCycle": "Billing cycle (s)",
        "datacenter.configuration.contractBreaches": "Breaches before cancelling",
        "datacenter.configuration.contractForgive": "Clean cycles wipe breaches",
        "datacenter.configuration.contractPenalty": "Penalty below SLA",
        "datacenter.configuration.contractCurrency": "Currency item",
        "datacenter.configuration.contractBasicCores": "Basic: cores",
        "datacenter.configuration.contractBasicSla": "Basic: SLA (%)",
        "datacenter.configuration.contractBasicPay": "Basic: pay",
        "datacenter.configuration.contractBusinessCores": "Business: cores",
        "datacenter.configuration.contractBusinessSla": "Business: SLA (%)",
        "datacenter.configuration.contractBusinessPay": "Business: pay",
        "datacenter.configuration.contractEnterpriseCores": "Enterprise: cores",
        "datacenter.configuration.contractEnterpriseSla": "Enterprise: SLA (%)",
        "datacenter.configuration.contractEnterprisePay": "Enterprise: pay",
    })
    g.PT.update({
        "block.datacenter.containment_panel": "Painel de Contenção",
        "block.datacenter.billing_console": "Consola de Faturação",
        "block.datacenter.pattern_provider": "Fornecedor de Padrões",
        "item.datacenter.processing_pattern": "Padrão de Processamento",
        "item.datacenter.processing_pattern.encoded": "Padrão: %s",
        "item.datacenter.contract_basic": "Contrato de Alojamento Básico",
        "item.datacenter.contract_business": "Contrato de Alojamento Empresarial",
        "item.datacenter.contract_enterprise": "Contrato de Alojamento Corporativo",
        "gui.datacenter.rack.contained.1": "Corredor frio contido",
        "gui.datacenter.rack.contained.2": "Corredor quente contido",
        "gui.datacenter.rack.contained.3": "Corredores frio e quente contidos",
        "tooltip.datacenter.contract.terms": "Aluga %s núcleos de CPU · SLA %s%%",
        "tooltip.datacenter.contract.pay": "Paga %s × %s a cada %s min",
        "tooltip.datacenter.contract.idle": "Põe-no numa Consola de Faturação da rede",
        "tooltip.datacenter.contract.cycle": "Ciclo %s%% · uptime %s%%",
        "tooltip.datacenter.contract.last_met": "Último ciclo: %s%% ✔ pago",
        "tooltip.datacenter.contract.last_missed": "Último ciclo: %s%% ✘ SLA falhado",
        "tooltip.datacenter.contract.billed": "Pago: %s · em dívida: %s",
        "tooltip.datacenter.contract.breaches": "Falhas de SLA: %s de %s",
        "tooltip.datacenter.contract.cancelled": "Rescindido pelo cliente",
        "tooltip.datacenter.pattern.blank": "Em branco: usa-o para definir entradas e saídas",
        "tooltip.datacenter.pattern.inputs": "Recebe:",
        "tooltip.datacenter.pattern.outputs": "Dá:",
        "tooltip.datacenter.pattern.incomplete": "Precisa de uma entrada e de uma saída",
        "gui.datacenter.pattern.input_hint": "Entrada: clica com um item (direito: um)",
        "gui.datacenter.pattern.fluid_hint": "Fluido de entrada: clica com um balde ou tanque",
        "gui.datacenter.pattern.output_hint": "Saída: clica com um item. A primeira é a que o autocrafting planeia",
        "gui.datacenter.pattern.amount_hint": "Roda: ±1 · Shift: ±16 · mão vazia limpa",
        "gui.datacenter.pattern.fluid_amount_hint": "Roda: ±100 mB · Shift: ±1000 mB · mão vazia limpa",
        "jei.datacenter.info.containment_panel": "Cobre um corredor frio ou quente com estes painéis, logo acima dos racks e storage arrays (até 3 blocos acima): cada corredor contido torna as unidades de refrigeração e os chillers 25% mais eficazes.",
        "jei.datacenter.info.billing_console": "Leva até 9 contratos de clientes. A cada segundo verifica o serviço: rede online, núcleos de CPU para todos os contratos e nenhum rack ou array crítico. No fim de cada ciclo o cliente paga para a rede, ou metade se o uptime ficou abaixo do SLA; ao fim de 3 ciclos falhados rescinde.",
        "jei.datacenter.info.pattern_provider": "Encosta-o a uma máquina e põe-lhe Padrões de Processamento: o autocrafting passa a fabricar as saídas, enviando os itens e fluidos para a máquina e recolhendo os resultados. Funciona com qualquer máquina com capabilities de itens ou fluidos.",
        "jei.datacenter.info.processing_pattern": "Usa-o para definir o que uma execução da máquina recebe (até 9 itens e 3 fluidos) e dá (até 3 itens e 3 fluidos). Agachar + usar limpa-o. Põe-no num Fornecedor de Padrões virado para a máquina.",
        "jei.datacenter.info.contract_basic": "Um cliente que aluga 8 núcleos de CPU com SLA de 95%. Paga em esmeraldas a cada ciclo numa Consola de Faturação.",
        "jei.datacenter.info.contract_business": "Um cliente que aluga 32 núcleos de CPU com SLA de 99%. Paga em esmeraldas a cada ciclo numa Consola de Faturação.",
        "jei.datacenter.info.contract_enterprise": "Um cliente que aluga 128 núcleos de CPU com SLA de 99,9%. Paga em esmeraldas a cada ciclo numa Consola de Faturação.",
        "datacenter.configuration.containmentBonus": "Bónus de contenção",
        "datacenter.configuration.contracts": "Contratos",
        "datacenter.configuration.contractCycle": "Ciclo de faturação (s)",
        "datacenter.configuration.contractBreaches": "Falhas até rescindir",
        "datacenter.configuration.contractForgive": "Ciclos limpos apagam falhas",
        "datacenter.configuration.contractPenalty": "Penalização abaixo do SLA",
        "datacenter.configuration.contractCurrency": "Item da moeda",
        "datacenter.configuration.contractBasicCores": "Básico: núcleos",
        "datacenter.configuration.contractBasicSla": "Básico: SLA (%)",
        "datacenter.configuration.contractBasicPay": "Básico: pagamento",
        "datacenter.configuration.contractBusinessCores": "Empresarial: núcleos",
        "datacenter.configuration.contractBusinessSla": "Empresarial: SLA (%)",
        "datacenter.configuration.contractBusinessPay": "Empresarial: pagamento",
        "datacenter.configuration.contractEnterpriseCores": "Corporativo: núcleos",
        "datacenter.configuration.contractEnterpriseSla": "Corporativo: SLA (%)",
        "datacenter.configuration.contractEnterprisePay": "Corporativo: pagamento",
    })
    for i, (en, pt) in enumerate(OPS_PAGES, len(MANUAL) + 1):
        g.EN[f"guide.datacenter.page.{i}"] = en
        g.PT[f"guide.datacenter.page.{i}"] = pt


def t_crypto_front():
    """Crypto Console: a trading screen with candlesticks over a DataCoin."""
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (34, 36, 40), 2, 1113)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba((70, 73, 80)))
    d.rectangle([3, 3, 28, 19], fill=rgba((10, 14, 18)), outline=rgba((120, 124, 130)))
    candles = [(6, 12, 15, True), (9, 10, 14, True), (12, 11, 16, False), (15, 8, 12, True), (18, 9, 13, False),
               (21, 6, 10, True), (24, 5, 9, True)]
    for x, top, bottom, up in candles:
        col = rgba((63, 212, 106)) if up else rgba((255, 69, 69))
        d.line([(x, top - 1), (x, bottom + 1)], fill=col)
        d.rectangle([x - 1, top, x + 1, bottom], fill=col)
    d.ellipse([10, 21, 21, 30], fill=rgba((232, 178, 48)), outline=rgba((140, 96, 20)))
    d.line([(14, 23), (14, 28)], fill=rgba((120, 80, 15)))
    d.line([(14, 23), (16, 23)], fill=rgba((120, 80, 15)))
    d.line([(14, 28), (16, 28)], fill=rgba((120, 80, 15)))
    d.line([(17, 24), (17, 27)], fill=rgba((120, 80, 15)))
    d.point((12, 23), fill=rgba((255, 236, 160)))
    for x in (4, 25):
        d.rectangle([x, 24, x + 2, 26], fill=rgba((47, 212, 255)))
    return img


def t_datacoin():
    """DataCoin: a gold coin with a "D" and circuit traces."""
    img = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(img)
    d.ellipse([1, 1, 14, 14], fill=rgba((140, 96, 20)))
    d.ellipse([1, 1, 13, 13], fill=rgba((232, 178, 48)))
    d.ellipse([3, 3, 11, 11], outline=rgba((190, 135, 30)))
    d.line([(5, 4), (5, 10)], fill=rgba((110, 72, 12)))
    d.line([(5, 4), (7, 4)], fill=rgba((110, 72, 12)))
    d.line([(5, 10), (7, 10)], fill=rgba((110, 72, 12)))
    d.line([(8, 5), (8, 9)], fill=rgba((110, 72, 12)))
    d.point((3, 4), fill=rgba((255, 240, 170)))
    d.point((4, 3), fill=rgba((255, 240, 170)))
    d.point((10, 7), fill=rgba((47, 212, 255)))
    return img


def t_wallet():
    """Wallet: a folded leather wallet with a gold clasp."""
    img = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(img)
    d.rectangle([1, 4, 14, 13], fill=rgba((110, 62, 32)), outline=rgba((58, 30, 14)))
    d.rectangle([1, 4, 14, 7], fill=rgba((134, 78, 42)), outline=rgba((58, 30, 14)))
    d.line([(2, 10), (13, 10)], fill=rgba((92, 50, 24)))
    d.rectangle([10, 6, 13, 9], fill=rgba((232, 178, 48)), outline=rgba((140, 96, 20)))
    d.point((11, 7), fill=rgba((255, 240, 170)))
    d.rectangle([3, 2, 8, 4], fill=rgba((63, 160, 90)), outline=rgba((30, 90, 50)))
    return img



def clients():
    """0.8: more customers: storage rental (free storage instead of cores) and burst (load spikes)."""
    for tier, seal in (("storage", (90, 160, 220)), ("burst", (190, 90, 210))):
        g.save(t_contract(seal), "item", f"contract_{tier}")
        g.item_model(f"contract_{tier}", {"parent": "minecraft:item/generated",
                                          "textures": {"layer0": f"{MODID}:item/contract_{tier}"}})
    quill = ["minecraft:paper", "minecraft:ink_sac", "minecraft:feather"]
    for name, extra in (("contract_storage", ["minecraft:chest", "minecraft:emerald"]),
                        ("contract_burst", ["minecraft:redstone", "minecraft:emerald", "minecraft:emerald"])):
        write_recipe(name, {"type": "minecraft:crafting_shapeless", "category": "misc",
                            "ingredients": [ing(i) for i in quill + extra], "result": {"id": dc(name), "count": 1}})
    g.EN.update({
        "item.datacenter.contract_storage": "Storage Rental Contract",
        "item.datacenter.contract_burst": "Burst Hosting Contract",
        "tooltip.datacenter.contract.terms_storage": "Rents %s items of free storage · SLA %s%%",
        "tooltip.datacenter.contract.terms_burst": "Rents %s CPU cores, %s during load spikes · SLA %s%%",
        "tooltip.datacenter.contract.spike": "Load spike: %s s left",
        "jei.datacenter.info.contract_storage": "A customer renting free storage: the network must keep 262,144 items (two NVMe drives) (1000 mB of a fluid = 1) of room free. Uses no CPU cores. 99% SLA, paid in emeralds every cycle in a Billing Console.",
        "jei.datacenter.info.contract_burst": "A customer renting 16 CPU cores who now and then has a load spike (about every 5 minutes, for a minute) and needs 64 cores while it lasts. 97% SLA, paid in emeralds every cycle in a Billing Console.",
        "datacenter.configuration.contractStorageItems": "Storage: free room",
        "datacenter.configuration.contractStorageSla": "Storage: SLA (%)",
        "datacenter.configuration.contractStoragePay": "Storage: pay",
        "datacenter.configuration.contractBurstCores": "Burst: cores",
        "datacenter.configuration.contractBurstSpikeCores": "Burst: extra cores in a spike",
        "datacenter.configuration.contractBurstEvery": "Burst: seconds between spikes",
        "datacenter.configuration.contractBurstLength": "Burst: spike length (s)",
        "datacenter.configuration.contractBurstSla": "Burst: SLA (%)",
        "datacenter.configuration.contractBurstPay": "Burst: pay",
    })
    g.PT.update({
        "item.datacenter.contract_storage": "Contrato de Aluguer de Armazenamento",
        "item.datacenter.contract_burst": "Contrato de Alojamento com Picos",
        "tooltip.datacenter.contract.terms_storage": "Aluga %s itens de armazenamento livre · SLA %s%%",
        "tooltip.datacenter.contract.terms_burst": "Aluga %s núcleos de CPU, %s nos picos de carga · SLA %s%%",
        "tooltip.datacenter.contract.spike": "Pico de carga: faltam %s s",
        "jei.datacenter.info.contract_storage": "Um cliente que aluga armazenamento: a rede tem de manter 262 144 itens (dois discos NVMe) (1000 mB de fluido = 1) de espaço livre. Não usa núcleos de CPU. SLA de 99%, paga em esmeraldas a cada ciclo numa Consola de Faturação.",
        "jei.datacenter.info.contract_burst": "Um cliente que aluga 16 núcleos de CPU e de vez em quando tem um pico de carga (cerca de 5 em 5 minutos, durante um minuto) em que precisa de 64 núcleos. SLA de 97%, paga em esmeraldas a cada ciclo numa Consola de Faturação.",
        "datacenter.configuration.contractStorageItems": "Armazenamento: espaço livre",
        "datacenter.configuration.contractStorageSla": "Armazenamento: SLA (%)",
        "datacenter.configuration.contractStoragePay": "Armazenamento: pagamento",
        "datacenter.configuration.contractBurstCores": "Picos: núcleos",
        "datacenter.configuration.contractBurstSpikeCores": "Picos: núcleos extra num pico",
        "datacenter.configuration.contractBurstEvery": "Picos: segundos entre picos",
        "datacenter.configuration.contractBurstLength": "Picos: duração do pico (s)",
        "datacenter.configuration.contractBurstSla": "Picos: SLA (%)",
        "datacenter.configuration.contractBurstPay": "Picos: pagamento",
    })

# Crypto is switched off from 0.9 (Features.CRYPTO in the mod): textures, models and translations stay, but no recipes,
# loot table, mining tag, advancement or manual page. Their 0.8 data files wait in src/main/disabled/crypto.
CRYPTO = False


def crypto():
    """0.8: DataCoin mining, the network balance, wallets, the market and the shop (Crypto Console)."""
    import json
    g.save(t_crypto_front(), "block", "crypto_console_front")
    side = {"side": f"{MODID}:block/storage_array_side", "top": f"{MODID}:block/rack_top"}
    g.block_model("crypto_console", {"parent": "minecraft:block/orientable",
                                     "textures": dict(side, front=f"{MODID}:block/crypto_console_front")})
    g.blockstate("crypto_console", {"variants": {
        f"facing={f}": ({"model": f"{MODID}:block/crypto_console", "y": y} if y else {"model": f"{MODID}:block/crypto_console"})
        for f, y in [("north", 0), ("east", 90), ("south", 180), ("west", 270)]}})
    g.item_model("crypto_console", {"parent": f"{MODID}:block/crypto_console"})
    if CRYPTO:
        crypto_data()
    for name, tex in (("datacoin", t_datacoin()), ("wallet", t_wallet())):
        g.save(tex, "item", name)
        g.item_model(name, {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MODID}:item/{name}"}})
    crypto_lang()


def crypto_data():
    import json
    g.write_json(os.path.join(g.DATA, MODID, "loot_table", "blocks", "crypto_console.json"), {
        "type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
                                              "entries": [{"type": "minecraft:item", "name": dc("crypto_console")}],
                                              "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    p = os.path.join(g.DATA, "minecraft", "tags", "block", "mineable", "pickaxe.json")
    cur = json.load(open(p, encoding="utf-8"))["values"]
    if dc("crypto_console") not in cur:
        g.write_json(p, {"values": cur + [dc("crypto_console")]})
    shaped("crypto_console", ["IGI", "CXC", "IFI"], {"I": "minecraft:iron_ingot", "G": dc("gpu_basic"),
                                                     "C": dc("circuit_board"), "X": "minecraft:gold_ingot",
                                                     "F": dc("fiber_cable")})
    write_recipe("wallet", {"type": "minecraft:crafting_shapeless", "category": "misc",
                            "ingredients": [ing(i) for i in ["minecraft:leather", "minecraft:leather", "minecraft:gold_ingot",
                                                             "minecraft:redstone"]],
                            "result": {"id": dc("wallet"), "count": 1}})


def crypto_lang():
    g.EN.update({
        "block.datacenter.crypto_console": "Crypto Console",
        "item.datacenter.datacoin": "DataCoin",
        "item.datacenter.wallet": "Wallet",
        "message.datacenter.wallet.bound": "This wallet is yours now",
        "message.datacenter.wallet.balance": "%s's wallet: %s DC",
        "tooltip.datacenter.wallet.owner": "Owner: %s",
        "tooltip.datacenter.wallet.unbound": "Use it to make it yours",
        "tooltip.datacenter.wallet.balance": "%s DC",
        "gui.datacenter.crypto.take_1": "Take 1",
        "gui.datacenter.crypto.take_10": "Take 10",
        "gui.datacenter.crypto.deposit": "Deposit",
        "gui.datacenter.crypto.sell_1": "Sell 1",
        "gui.datacenter.crypto.sell_10": "Sell 10",
        "gui.datacenter.crypto.buy_1": "Buy 1",
        "gui.datacenter.crypto.buy_10": "Buy 10",
        "gui.datacenter.crypto.to_wallet": "→ Wallet",
        "gui.datacenter.crypto.from_wallet": "← Wallet",
        "gui.datacenter.crypto.share": "Mining: %s%% of the GPUs",
        "gui.datacenter.crypto.offline": "Network offline",
        "gui.datacenter.crypto.balance": "Balance: %s DC",
        "gui.datacenter.crypto.price": "1 DC = %s %s",
        "gui.datacenter.crypto.shop": "Shop (click to buy)",
        "gui.datacenter.crypto.share_hint": "Share of the compute GPUs that mine DataCoin. Mining GPUs leave autocrafting and run up to %s× hotter and hungrier.",
        "gui.datacenter.crypto.take_hint": "Take %s DataCoin out of the balance, as items in the network",
        "gui.datacenter.crypto.deposit_hint": "Put the DataCoin items in the network into the balance",
        "gui.datacenter.crypto.sell_hint": "Sell %s DC for %s × %s (into the network)",
        "gui.datacenter.crypto.buy_hint": "Buy %s DC for %s × %s (taken from the network)",
        "gui.datacenter.crypto.to_wallet_hint": "Pay 10 DC from the balance into the wallet",
        "gui.datacenter.crypto.from_wallet_hint": "Move the whole wallet into the balance (its owner only)",
        "gui.datacenter.crypto.cloud": "Cloud",
        "gui.datacenter.crypto.cloud_hint": "Rent cloud compute: %s DC for %s more CPU cores during %s minutes (for autocrafting and customer contracts)",
        "gui.datacenter.crypto.cloud_hint_on": "Rent cloud compute: %s DC for %s more CPU cores during %s more minutes. Running: %s:%s left",
        "datacenter.configuration.cryptoCloudPrice": "Cloud rental: price (DC)",
        "datacenter.configuration.cryptoCloudCores": "Cloud rental: cores",
        "datacenter.configuration.cryptoCloudMinutes": "Cloud rental: minutes",
        "gui.datacenter.crypto.wallet_hint": "Wallet",
        "gui.datacenter.crypto.offer_price": "Price: %s DC",
        "gui.datacenter.crypto.offer_buy": "Click to buy one into the network",
        "gui.datacenter.crypto.offer_poor": "Not enough DataCoin",
        "jei.datacenter.info.crypto_console": "Sets how much of the network's compute GPUs mine DataCoin, and shows the balance and the price. Takes coins out as items, deposits them back, sells or buys them for emeralds, pays a wallet and buys components in the shop. Mining GPUs leave autocrafting and run hotter.",
        "jei.datacenter.info.datacoin": "The datacenter's coin. Mined by GPUs with a Crypto Console; the reward halves every 1000 coins mined in the world. Spend it in the console's shop, trade it with other players or sell it for emeralds.",
        "jei.datacenter.info.wallet": "Holds DataCoin as a balance. The first player to use it owns it. Put it in a Crypto Console to pay into it or, for its owner, to empty it into the network.",
        "datacenter.configuration.crypto": "DataCoin",
        "datacenter.configuration.cryptoReward": "Reward per hash (DC/s)",
        "datacenter.configuration.cryptoHalving": "Coins between halvings",
        "datacenter.configuration.cryptoMiningHeat": "Mining heat multiplier",
        "datacenter.configuration.cryptoBasePrice": "Base price",
        "datacenter.configuration.cryptoVolatility": "Price volatility",
        "datacenter.configuration.cryptoPriceInterval": "Seconds between price steps",
        "datacenter.configuration.cryptoSpread": "Market fee",
        "datacenter.configuration.cryptoShop": "Shop offers",
    })
    g.PT.update({
        "block.datacenter.crypto_console": "Consola Cripto",
        "item.datacenter.datacoin": "DataCoin",
        "item.datacenter.wallet": "Carteira",
        "message.datacenter.wallet.bound": "Esta carteira passou a ser tua",
        "message.datacenter.wallet.balance": "Carteira de %s: %s DC",
        "tooltip.datacenter.wallet.owner": "Dono: %s",
        "tooltip.datacenter.wallet.unbound": "Usa-a para ficar tua",
        "tooltip.datacenter.wallet.balance": "%s DC",
        "gui.datacenter.crypto.take_1": "Tirar 1",
        "gui.datacenter.crypto.take_10": "Tirar 10",
        "gui.datacenter.crypto.deposit": "Depositar",
        "gui.datacenter.crypto.sell_1": "Vender 1",
        "gui.datacenter.crypto.sell_10": "Vender 10",
        "gui.datacenter.crypto.buy_1": "Comprar 1",
        "gui.datacenter.crypto.buy_10": "Comprar 10",
        "gui.datacenter.crypto.to_wallet": "→ Carteira",
        "gui.datacenter.crypto.from_wallet": "← Carteira",
        "gui.datacenter.crypto.share": "Mineração: %s%% das GPUs",
        "gui.datacenter.crypto.offline": "Rede offline",
        "gui.datacenter.crypto.balance": "Saldo: %s DC",
        "gui.datacenter.crypto.price": "1 DC = %s %s",
        "gui.datacenter.crypto.shop": "Loja (clica para comprar)",
        "gui.datacenter.crypto.share_hint": "Parte das GPUs de computação que minera DataCoin. As GPUs a minerar saem do autocrafting e aquecem e gastam até %s× mais.",
        "gui.datacenter.crypto.take_hint": "Tira %s DataCoin do saldo, como itens na rede",
        "gui.datacenter.crypto.deposit_hint": "Põe no saldo os DataCoin que estão na rede como itens",
        "gui.datacenter.crypto.sell_hint": "Vende %s DC por %s × %s (para a rede)",
        "gui.datacenter.crypto.buy_hint": "Compra %s DC por %s × %s (tirados da rede)",
        "gui.datacenter.crypto.to_wallet_hint": "Paga 10 DC do saldo para a carteira",
        "gui.datacenter.crypto.from_wallet_hint": "Passa a carteira toda para o saldo (só o dono)",
        "gui.datacenter.crypto.cloud": "Cloud",
        "gui.datacenter.crypto.cloud_hint": "Aluga computação na cloud: %s DC por mais %s núcleos de CPU durante %s minutos (para o autocrafting e os contratos de clientes)",
        "gui.datacenter.crypto.cloud_hint_on": "Aluga computação na cloud: %s DC por mais %s núcleos de CPU durante mais %s minutos. A correr: faltam %s:%s",
        "datacenter.configuration.cryptoCloudPrice": "Aluguer de cloud: preço (DC)",
        "datacenter.configuration.cryptoCloudCores": "Aluguer de cloud: núcleos",
        "datacenter.configuration.cryptoCloudMinutes": "Aluguer de cloud: minutos",
        "gui.datacenter.crypto.wallet_hint": "Carteira",
        "gui.datacenter.crypto.offer_price": "Preço: %s DC",
        "gui.datacenter.crypto.offer_buy": "Clica para comprar um para a rede",
        "gui.datacenter.crypto.offer_poor": "DataCoin insuficientes",
        "jei.datacenter.info.crypto_console": "Escolhe quanto das GPUs de computação da rede minera DataCoin e mostra o saldo e o preço. Tira moedas como itens, volta a depositá-las, vende-as ou compra-as por esmeraldas, paga uma carteira e compra componentes na loja. As GPUs a minerar saem do autocrafting e aquecem mais.",
        "jei.datacenter.info.datacoin": "A moeda do datacenter. Minerada pelas GPUs com uma Consola Cripto; a recompensa cai para metade a cada 1000 moedas mineradas no mundo. Gasta-a na loja da consola, troca-a com outros jogadores ou vende-a por esmeraldas.",
        "jei.datacenter.info.wallet": "Guarda DataCoin como saldo. O primeiro jogador a usá-la fica dono. Põe-na numa Consola Cripto para lhe pagar ou, se fores o dono, para a esvaziar para a rede.",
        "datacenter.configuration.crypto": "DataCoin",
        "datacenter.configuration.cryptoReward": "Recompensa por hash (DC/s)",
        "datacenter.configuration.cryptoHalving": "Moedas entre halvings",
        "datacenter.configuration.cryptoMiningHeat": "Multiplicador de calor a minerar",
        "datacenter.configuration.cryptoBasePrice": "Preço base",
        "datacenter.configuration.cryptoVolatility": "Volatilidade do preço",
        "datacenter.configuration.cryptoPriceInterval": "Segundos entre mudanças de preço",
        "datacenter.configuration.cryptoSpread": "Comissão do mercado",
        "datacenter.configuration.cryptoShop": "Ofertas da loja",
    })
    advancements([
        ("uptime", "single_pane", "contract_business", ["contract_basic", "contract_business", "contract_enterprise", "contract_storage", "contract_burst"], "task",
         "Five Nines", "Get a hosting contract for a customer", "Cinco Noves", "Arranja um contrato de alojamento para um cliente"),
        ("recipe_book", "just_in_time", "processing_pattern", ["processing_pattern"], "task",
         "Teach the Machines", "Make a Processing Pattern", "Ensinar as Máquinas", "Faz um Padrão de Processamento"),
    ] + ([
        ("proof_of_work", "bare_metal", "datacoin", ["datacoin"], "goal",
         "Proof of Work", "Mine DataCoin and take one out as a coin", "Prova de Trabalho", "Minera DataCoin e tira uma moeda"),
    ] if CRYPTO else []))
    g.EN["gui.datacenter.pattern.fluid_output_hint"] = "Fluid output: click with a bucket or tank. Collected from the machine; a pattern that gives a fluid also makes it when another recipe needs it"
    g.PT["gui.datacenter.pattern.fluid_output_hint"] = "Fluido de saída: clica com um balde ou tanque. É recolhido da máquina; um padrão que dá um fluido também o faz quando outra receita precisa dele"
    g.EN.update({"jade.datacenter.contracts": "Contracts running: %s", "jade.datacenter.balance": "Balance: %s DC",
                 "jade.datacenter.mining": "Mining: %s%% of the GPUs · %s H/s"})
    g.PT.update({"jade.datacenter.contracts": "Contratos ativos: %s", "jade.datacenter.balance": "Saldo: %s DC",
                 "jade.datacenter.mining": "Mineração: %s%% das GPUs · %s H/s"})
    i = len(MANUAL) + len(OPS_PAGES) + 1
    if not CRYPTO:
        return
    g.EN[f"guide.datacenter.page.{i}"] = ("§l17. DataCoin§r\n\nA Crypto Console sets how much of the GPUs mine DataCoin. Mining GPUs leave autocrafting and run hotter.\n\n"
                                          "Spend coins in the shop or on cloud cores, sell them for emeralds or keep them in a Wallet.")
    g.PT[f"guide.datacenter.page.{i}"] = ("§l17. DataCoin§r\n\nA Consola Cripto escolhe quanto das GPUs minera DataCoin. As GPUs a minerar saem do autocrafting e aquecem mais.\n\n"
                                          "Gasta as moedas na loja ou em núcleos na cloud, vende-as por esmeraldas ou guarda-as numa Carteira.")


def t_mainframe_front(on):
    """Exascale Mainframe: a tall cabinet face full of blade servers, with a status bar; blue LEDs when online."""
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (26, 28, 32), 2, 1301)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba((92, 98, 108)))
    d.rectangle([2, 2, 29, 5], fill=rgba((12, 14, 18)), outline=rgba((70, 74, 82)))
    bar = (47, 140, 255) if on else (90, 60, 30)
    d.line([(4, 3), (4 + (22 if on else 6), 3)], fill=rgba(bar))
    d.line([(4, 4), (4 + (16 if on else 3), 4)], fill=rgba((63, 212, 106) if on else (80, 40, 30)))
    for col in range(4):
        for row in range(6):
            x, y = 3 + col * 7, 8 + row * 4
            d.rectangle([x, y, x + 5, y + 2], fill=rgba((40, 43, 50)), outline=rgba((16, 18, 22)))
            led = ((47, 212, 255) if (col + row) % 3 else (63, 212, 106)) if on else (55, 58, 64)
            d.point((x + 1, y + 1), fill=rgba(led))
            d.point((x + 3, y + 1), fill=rgba(((240, 160, 48) if on and (col * 6 + row) % 7 == 3 else (30, 32, 36))))
    return img


def t_award(part):
    """Uptime Award: polished gold for the cup, dark marble for the base."""
    img = Image.new("RGBA", (16, 16))
    if part == "gold":
        grain(img, (0, 0, 15, 15), (232, 188, 64), 4, 1311)
        d = ImageDraw.Draw(img)
        d.line([(2, 2), (2, 13)], fill=rgba((255, 236, 150)))
        d.line([(13, 2), (13, 13)], fill=rgba((176, 128, 30)))
    else:
        grain(img, (0, 0, 15, 15), (30, 34, 40), 3, 1313)
        d = ImageDraw.Draw(img)
        d.line([(0, 0), (15, 0)], fill=rgba((94, 107, 120)))
        d.rectangle([4, 6, 11, 9], fill=rgba((47, 140, 255)))
        d.line([(5, 7), (10, 7)], fill=rgba((227, 232, 238)))
    return img


def endgame():
    """0.10: the Exascale Mainframe, the five nines goal and the Uptime Award trophy."""
    import json
    for on in (False, True):
        suffix = "_on" if on else ""
        g.save(t_mainframe_front(on), "block", "exascale_mainframe_front" + suffix)
        g.block_model("exascale_mainframe" + suffix, {"parent": "minecraft:block/orientable", "textures": {
            "side": f"{MODID}:block/storage_array_side", "top": f"{MODID}:block/rack_top",
            "front": f"{MODID}:block/exascale_mainframe_front{suffix}"}})
    g.blockstate("exascale_mainframe", {"variants": {
        f"facing={f},online={o}": dict({"model": f"{MODID}:block/exascale_mainframe{'_on' if o == 'true' else ''}"}, **({"y": y} if y else {}))
        for f, y in [("north", 0), ("east", 90), ("south", 180), ("west", 270)] for o in ("false", "true")}})
    g.item_model("exascale_mainframe", {"parent": f"{MODID}:block/exascale_mainframe_on"})
    g.save(t_award("gold"), "block", "uptime_award_gold")
    g.save(t_award("base"), "block", "uptime_award_base")

    def box(fr, to, tex):
        return {"from": fr, "to": to, "faces": {f: {"texture": tex} for f in ("north", "south", "east", "west", "up", "down")}}
    g.block_model("uptime_award", {"parent": "minecraft:block/block", "textures": {
        "particle": f"{MODID}:block/uptime_award_gold", "gold": f"{MODID}:block/uptime_award_gold",
        "base": f"{MODID}:block/uptime_award_base"}, "elements": [
        box([3, 0, 3], [13, 3, 13], "#base"), box([6, 3, 6], [10, 8, 10], "#gold"), box([4, 8, 4], [12, 15, 12], "#gold"),
        box([2, 10, 7], [4, 14, 9], "#gold"), box([12, 10, 7], [14, 14, 9], "#gold")]})
    g.blockstate("uptime_award", {"variants": {
        f"facing={f}": dict({"model": f"{MODID}:block/uptime_award"}, **({"y": y} if y else {}))
        for f, y in [("north", 0), ("east", 90), ("south", 180), ("west", 270)]}})
    g.item_model("uptime_award", {"parent": f"{MODID}:block/uptime_award"})
    p = os.path.join(g.DATA, "minecraft", "tags", "block", "mineable", "pickaxe.json")
    cur = json.load(open(p, encoding="utf-8"))["values"]
    for name in ("exascale_mainframe", "uptime_award"):
        g.write_json(os.path.join(g.DATA, MODID, "loot_table", "blocks", f"{name}.json"), {
            "type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
                                                  "entries": [{"type": "minecraft:item", "name": dc(name)}],
                                                  "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
        if dc(name) not in cur:
            cur = cur + [dc(name)]
    g.write_json(p, {"values": cur})
    # no recipe for the award: it is the reward of the goal
    shaped("exascale_mainframe", ["RCR", "GXG", "RCR"], {"R": dc("server_rack"), "C": dc("cpu_extreme"),
                                                         "G": dc("gpu_pro"), "X": "minecraft:netherite_ingot"})
    for name, frame, en_t, en_d, pt_t, pt_d in (
            ("exascale", "challenge", "Exascale", "Bring an Exascale Mainframe online",
             "Exascale", "Põe um Mainframe Exascale online"),
            ("five_nines_day", "challenge", "Five Nines, For Real",
             "Keep the Exascale Mainframe online with 3 Enterprise contracts and not one second of downtime for a whole day",
             "Cinco Noves a Sério",
             "Mantém o Mainframe Exascale online com 3 contratos Enterprise e nem um segundo em baixo durante um dia inteiro")):
        g.write_json(os.path.join(g.DATA, MODID, "advancement", f"{name}.json"), {
            "parent": dc("uptime" if name == "exascale" else "exascale"),
            "display": {"icon": {"id": dc("exascale_mainframe" if name == "exascale" else "uptime_award")},
                        "title": {"translate": f"advancements.datacenter.{name}.title"},
                        "description": {"translate": f"advancements.datacenter.{name}.description"},
                        "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False},
            "criteria": {"done": {"trigger": "minecraft:impossible"}}})
        g.EN[f"advancements.datacenter.{name}.title"] = en_t
        g.EN[f"advancements.datacenter.{name}.description"] = en_d
        g.PT[f"advancements.datacenter.{name}.title"] = pt_t
        g.PT[f"advancements.datacenter.{name}.description"] = pt_d
    # incidents: hidden advancements a quest book can turn into post-mortems (incident/Incidents.java awards them)
    for name, icon, en_t, en_d, pt_t, pt_d in (
            ("overheat", "cooling_fan", "Thermal Runaway", "A rack or storage array went critical (100 °C)",
             "Fuga Térmica", "Um rack ou storage array ficou crítico (100 °C)"),
            ("blackout", "battery_bank", "Lights Out", "Your network ran out of power",
             "Apagão", "A tua rede ficou sem energia"),
            ("breach", "billing_console", "SLA Breach", "A contract ended a cycle below its SLA",
             "Falha de SLA", "Um contrato acabou um ciclo abaixo do SLA"),
            ("cancelled", "contract_basic", "Churn", "A customer cancelled after too many breaches",
             "Cliente Perdido", "Um cliente cancelou depois de falhas a mais"),
            ("no_cores", "cpu_basic", "Oversold", "Your contracts reserve more cores than your network has",
             "Vendido a Mais", "Os teus contratos reservam mais núcleos do que a rede tem"),
            ("spare", "hdd_drive", "Hot Spare", "A drive added to an array that holds data became a spare, not more space",
             "Disco de Reserva", "Um disco num array com dados ficou de reserva, não deu mais espaço")):
        g.write_json(os.path.join(g.DATA, MODID, "advancement", f"incident_{name}.json"), {
            "parent": dc("root"),
            "display": {"icon": {"id": dc(icon)},
                        "title": {"translate": f"advancements.datacenter.incident_{name}.title"},
                        "description": {"translate": f"advancements.datacenter.incident_{name}.description"},
                        "frame": "task", "show_toast": True, "announce_to_chat": False, "hidden": True},
            "criteria": {"done": {"trigger": "minecraft:impossible"}}})
        g.EN[f"advancements.datacenter.incident_{name}.title"] = "Incident: " + en_t
        g.EN[f"advancements.datacenter.incident_{name}.description"] = en_d
        g.PT[f"advancements.datacenter.incident_{name}.title"] = "Incidente: " + pt_t
        g.PT[f"advancements.datacenter.incident_{name}.description"] = pt_d
    g.EN.update({
        "block.datacenter.exascale_mainframe": "Exascale Mainframe",
        "block.datacenter.uptime_award": "Uptime Award",
        "message.datacenter.mainframe.online": "ONLINE",
        "message.datacenter.mainframe.offline": "not enough cores",
        "message.datacenter.mainframe.no_network": "no network",
        "message.datacenter.mainframe.status": "Exascale Mainframe: %s · cores %s/%s · Enterprise contracts %s/%s · five nines %s/%s (best %s)",
        "jei.datacenter.info.exascale_mainframe": "The end goal of a datacenter. Connect it to the network with fiber: it is online while the network has the cores the contracts reserve plus 256 more. Then keep 3 Enterprise contracts running with the service up for a whole day (20 minutes) in a row; one second down starts over. Use it to see how far you are.",
        "jei.datacenter.info.uptime_award": "A trophy for keeping five nines for a whole day. It cannot be crafted.",
    })
    g.PT.update({
        "block.datacenter.exascale_mainframe": "Mainframe Exascale",
        "block.datacenter.uptime_award": "Prémio Uptime",
        "message.datacenter.mainframe.online": "ONLINE",
        "message.datacenter.mainframe.offline": "faltam núcleos",
        "message.datacenter.mainframe.no_network": "sem rede",
        "message.datacenter.mainframe.status": "Mainframe Exascale: %s · núcleos %s/%s · contratos Enterprise %s/%s · cinco noves %s/%s (melhor %s)",
        "jei.datacenter.info.exascale_mainframe": "O objetivo final de um datacenter. Liga-o à rede com fibra: fica online quando a rede tem os núcleos que os contratos reservam e mais 256. Depois mantém 3 contratos Enterprise a correr, com o serviço em cima, durante um dia inteiro (20 minutos) seguido; um segundo em baixo recomeça a contagem. Usa-o para ver quanto falta.",
        "jei.datacenter.info.uptime_award": "Um troféu por manter cinco noves durante um dia inteiro. Não se faz na mesa.",
    })


OPS_PAGES = [
    ("§l14. Containment§r\n\nRoof the cold aisle (in front of the racks) or the hot aisle (behind) with Containment Panels.\n\nEach contained aisle: +25% air cooling.",
     "§l14. Contenção§r\n\nCobre o corredor frio (à frente dos racks) ou o quente (atrás) com Painéis de Contenção.\n\nCada corredor contido: +25% de arrefecimento a ar."),
    ("§l15. Customers§r\n\nPut hosting contracts in a Billing Console. They rent CPU cores or storage and pay emeralds every cycle the uptime meets the SLA.\n\nOutages cost money!",
     "§l15. Clientes§r\n\nPõe contratos de alojamento numa Consola de Faturação. Alugam núcleos de CPU ou armazenamento e pagam esmeraldas em cada ciclo que cumpra o SLA.\n\nFalhas custam dinheiro!"),
    ("§l16. Patterns§r\n\nSet a Processing Pattern (items and fluids in and out) and put it in a Pattern Provider placed against any machine.\n\nAutocrafting runs it.",
     "§l16. Padrões§r\n\nDefine um Padrão de Processamento (itens e fluidos para dentro e para fora) e põe-no num Fornecedor de Padrões encostado a uma máquina.\n\nO autocrafting usa-o."),
]



def t_supplier_front():
    """Hardware Supplier: an order screen with a parts box and a price tag."""
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (34, 36, 40), 2, 1113)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba((70, 73, 80)))
    d.rectangle([3, 3, 28, 19], fill=rgba((10, 14, 18)), outline=rgba((120, 124, 130)))
    # a cardboard box on the screen
    d.rectangle([7, 9, 17, 17], fill=rgba((176, 128, 72)), outline=rgba((110, 76, 40)))
    d.line([(7, 12), (17, 12)], fill=rgba((110, 76, 40)))
    d.line([(12, 9), (12, 12)], fill=rgba((236, 220, 180)))
    # price tag with an emerald
    d.polygon([(19, 6), (26, 6), (26, 12), (19, 12), (17, 9)], fill=rgba((236, 232, 218)), outline=rgba((150, 140, 120)))
    d.rectangle([21, 8, 23, 10], fill=rgba((63, 212, 106)))
    # card reader and keypad
    d.rectangle([4, 22, 13, 29], fill=rgba((20, 22, 26)), outline=rgba((150, 156, 166)))
    d.line([(5, 25), (12, 25)], fill=rgba((47, 212, 255)))
    for x in (17, 21, 25):
        for y in (22, 26):
            d.rectangle([x, y, x + 2, y + 2], fill=rgba((90, 96, 106)))
    return img


def company():
    """0.11: incident tickets, company stages, the Hardware Supplier, the leaderboard and off-world datacenters."""
    import json
    g.save(t_supplier_front(), "block", "hardware_supplier_front")
    g.block_model("hardware_supplier", {"parent": "minecraft:block/orientable", "textures": {
        "side": f"{MODID}:block/storage_array_side", "top": f"{MODID}:block/rack_top",
        "front": f"{MODID}:block/hardware_supplier_front"}})
    g.blockstate("hardware_supplier", {"variants": {
        f"facing={f}": ({"model": f"{MODID}:block/hardware_supplier", "y": y} if y else {"model": f"{MODID}:block/hardware_supplier"})
        for f, y in [("north", 0), ("east", 90), ("south", 180), ("west", 270)]}})
    g.item_model("hardware_supplier", {"parent": f"{MODID}:block/hardware_supplier"})
    g.write_json(os.path.join(g.DATA, MODID, "loot_table", "blocks", "hardware_supplier.json"), {
        "type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
                                              "entries": [{"type": "minecraft:item", "name": dc("hardware_supplier")}],
                                              "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    p = os.path.join(g.DATA, "minecraft", "tags", "block", "mineable", "pickaxe.json")
    cur = json.load(open(p, encoding="utf-8"))["values"]
    if dc("hardware_supplier") not in cur:
        g.write_json(p, {"values": cur + [dc("hardware_supplier")]})
    shaped("hardware_supplier", ["IPI", "CXC", "IBI"], {"I": "minecraft:iron_ingot", "P": "minecraft:paper",
                                                        "C": dc("circuit_board"), "X": "minecraft:emerald",
                                                        "B": "minecraft:barrel"})
    # incident tickets: hidden advancements like the other incidents (post-mortems in the Uptime packs)
    for name, icon, en_t, en_d, pt_t, pt_d in (
            ("heat_wave", "chiller", "Heat Wave", "A heat wave pushed up the air temperature around your racks",
             "Onda de Calor", "Uma onda de calor subiu a temperatura do ar à volta dos racks"),
            ("grid_fault", "battery_bank", "Generator Trip", "Your generators tripped: only the battery banks fed the network",
             "Disparo dos Geradores", "Os geradores dispararam: só as baterias alimentaram a rede"),
            ("psu_fault", "psu_module", "Dead PSU", "A server's power supply failed",
             "Fonte Avariada", "A fonte de alimentação de um servidor avariou"),
            ("fiber_cut", "fiber_cable", "Backhoe Fade", "Something cut one of your fibre cables",
             "Fibra Cortada", "Alguma coisa cortou um dos teus cabos de fibra")):
        g.write_json(os.path.join(g.DATA, MODID, "advancement", f"incident_{name}.json"), {
            "parent": dc("root"),
            "display": {"icon": {"id": dc(icon)},
                        "title": {"translate": f"advancements.datacenter.incident_{name}.title"},
                        "description": {"translate": f"advancements.datacenter.incident_{name}.description"},
                        "frame": "task", "show_toast": True, "announce_to_chat": False, "hidden": True},
            "criteria": {"done": {"trigger": "minecraft:impossible"}}})
        g.EN[f"advancements.datacenter.incident_{name}.title"] = "Incident: " + en_t
        g.EN[f"advancements.datacenter.incident_{name}.description"] = en_d
        g.PT[f"advancements.datacenter.incident_{name}.title"] = "Incidente: " + pt_t
        g.PT[f"advancements.datacenter.incident_{name}.description"] = pt_d
    # company stages and the off-world datacenter
    for name, parent, icon, frame, en_t, en_d, pt_t, pt_d in (
            ("stage_colocation", "uptime", "hardware_supplier", "goal", "Colocation Provider",
             "Grow your company out of the garage: your customers paid enough to make it a colocation provider",
             "Fornecedor de Colocation", "A tua empresa saiu da garagem: os clientes pagaram o bastante para seres um fornecedor de colocation"),
            ("stage_hyperscaler", "stage_colocation", "exascale_mainframe", "challenge", "Hyperscaler",
             "Your customers paid enough to make your company a hyperscaler",
             "Hyperscaler", "Os clientes pagaram o bastante para a tua empresa ser um hyperscaler"),
            ("offworld", "uptime", "cooling_fan", "challenge", "Off-World Uptime",
             "Meet a contract's SLA for a whole cycle with a Billing Console outside the Overworld",
             "Uptime Fora da Terra", "Cumpre o SLA de um contrato durante um ciclo inteiro com uma Consola de Faturação fora do Overworld")):
        g.write_json(os.path.join(g.DATA, MODID, "advancement", f"{name}.json"), {
            "parent": dc(parent),
            "display": {"icon": {"id": dc(icon)},
                        "title": {"translate": f"advancements.datacenter.{name}.title"},
                        "description": {"translate": f"advancements.datacenter.{name}.description"},
                        "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False},
            "criteria": {"done": {"trigger": "minecraft:impossible"}}})
        g.EN[f"advancements.datacenter.{name}.title"] = en_t
        g.EN[f"advancements.datacenter.{name}.description"] = en_d
        g.PT[f"advancements.datacenter.{name}.title"] = pt_t
        g.PT[f"advancements.datacenter.{name}.description"] = pt_d
    g.EN.update({
        "block.datacenter.hardware_supplier": "Hardware Supplier",
        "jei.datacenter.info.hardware_supplier": "A vendor's order terminal: buy parts with the emeralds your customers pay. Your company sees more offers as it grows: Garage, then Colocation, then Hyperscaler. Needs no network.",
        "gui.datacenter.supplier.title": "Hardware Supplier · %s",
        "message.datacenter.supplier.next": "%s unlocks at %2$s/%3$s paid by your customers",
        "company.datacenter.stage.garage": "Garage",
        "company.datacenter.stage.colocation": "Colocation",
        "company.datacenter.stage.hyperscaler": "Hyperscaler",
        "message.datacenter.company.stage_up": "%s's datacenter company is now: %s!",
        "message.datacenter.company.none": "You have no company yet: own a network controller and run a customer contract.",
        "message.datacenter.company.header": "%s · %s",
        "message.datacenter.company.figures": "Revenue %s · uptime %s%% · SLA met %s/%s cycles · tickets met %s, missed %s",
        "message.datacenter.company.place": "Leaderboard: #%s of %s",
        "message.datacenter.company.empty": "No datacenter company has billed a customer yet.",
        "message.datacenter.company.top": "Datacenter leaderboard (revenue, uptime, tickets met)",
        "message.datacenter.company.row": "#%s %s (%s): %s · %s%% · tickets %s/%s",
        "message.datacenter.company.season": "New season: the figures of %s companies were reset",
        "scoreboard.datacenter.revenue": "Revenue",
        "scoreboard.datacenter.sla": "Uptime ‰",
        "tooltip.datacenter.contract.held": "On hold: the customer wants a Colocation provider",
        "gui.datacenter.server.state.psu_fault": "Power supply failed: use a PSU module on the rack",
        "message.datacenter.psu_replaced": "Power supply replaced: the server boots again",
        "ticket.datacenter.kind.heat_wave": "Heat wave",
        "ticket.datacenter.kind.grid_fault": "Generator trip",
        "ticket.datacenter.kind.psu_fault": "Failed power supply",
        "ticket.datacenter.kind.fiber_cut": "Cut fibre",
        "message.datacenter.ticket.open.heat_wave": "[Ticket #%s] Heat wave at %s: the air around your racks is 15 °C hotter for %s s. Keep every rack and array below critical.",
        "message.datacenter.ticket.open.grid_fault": "[Ticket #%s] Generator trip at %s: for %s s only your battery banks feed the network. Stay online.",
        "message.datacenter.ticket.open.psu_fault": "[Ticket #%s] Server %4$s's power supply failed in the rack at %2$s. Use a PSU module on the rack within %3$s s.",
        "message.datacenter.ticket.open.fiber_cut": "[Ticket #%s] Something chewed through the fibre at %s. Put a cable back within %s s.",
        "message.datacenter.ticket.met": "[Ticket #%s] %s: closed in time (%s:%s). SLA protected.",
        "message.datacenter.ticket.missed": "[Ticket #%s] %s: missed (%s:%s). The customers noticed.",
        "message.datacenter.ticket.row": "#%s %s at %s · %s s left",
        "message.datacenter.ticket.none": "No open tickets. All systems nominal.",
    })
    g.PT.update({
        "block.datacenter.hardware_supplier": "Fornecedor de Hardware",
        "jei.datacenter.info.hardware_supplier": "O terminal de encomendas de um fornecedor: compra peças com as esmeraldas que os clientes pagam. A tua empresa vê mais ofertas à medida que cresce: Garagem, depois Colocation, depois Hyperscaler. Não precisa de rede.",
        "gui.datacenter.supplier.title": "Fornecedor de Hardware · %s",
        "message.datacenter.supplier.next": "%s desbloqueia com %2$s/%3$s pagos pelos clientes",
        "company.datacenter.stage.garage": "Garagem",
        "company.datacenter.stage.colocation": "Colocation",
        "company.datacenter.stage.hyperscaler": "Hyperscaler",
        "message.datacenter.company.stage_up": "A empresa de datacenter de %s é agora: %s!",
        "message.datacenter.company.none": "Ainda não tens empresa: sê dono de um controlador de rede e corre um contrato de cliente.",
        "message.datacenter.company.header": "%s · %s",
        "message.datacenter.company.figures": "Faturação %s · uptime %s%% · SLA cumprido %s/%s ciclos · tickets resolvidos %s, falhados %s",
        "message.datacenter.company.place": "Classificação: #%s de %s",
        "message.datacenter.company.empty": "Nenhuma empresa de datacenter faturou um cliente ainda.",
        "message.datacenter.company.top": "Classificação dos datacenters (faturação, uptime, tickets resolvidos)",
        "message.datacenter.company.row": "#%s %s (%s): %s · %s%% · tickets %s/%s",
        "message.datacenter.company.season": "Nova temporada: os números de %s empresas voltaram a zero",
        "scoreboard.datacenter.revenue": "Faturação",
        "scoreboard.datacenter.sla": "Uptime ‰",
        "tooltip.datacenter.contract.held": "Em espera: o cliente quer um fornecedor de Colocation",
        "gui.datacenter.server.state.psu_fault": "Fonte avariada: usa um módulo PSU no rack",
        "message.datacenter.psu_replaced": "Fonte substituída: o servidor volta a arrancar",
        "ticket.datacenter.kind.heat_wave": "Onda de calor",
        "ticket.datacenter.kind.grid_fault": "Disparo dos geradores",
        "ticket.datacenter.kind.psu_fault": "Fonte avariada",
        "ticket.datacenter.kind.fiber_cut": "Fibra cortada",
        "message.datacenter.ticket.open.heat_wave": "[Ticket #%s] Onda de calor em %s: o ar à volta dos racks está 15 °C mais quente durante %s s. Mantém todos os racks e arrays abaixo do crítico.",
        "message.datacenter.ticket.open.grid_fault": "[Ticket #%s] Disparo dos geradores em %s: durante %s s só as baterias alimentam a rede. Mantém-te online.",
        "message.datacenter.ticket.open.psu_fault": "[Ticket #%s] A fonte do servidor %4$s avariou no rack em %2$s. Usa um módulo PSU no rack em %3$s s.",
        "message.datacenter.ticket.open.fiber_cut": "[Ticket #%s] Alguma coisa roeu a fibra em %s. Volta a pôr um cabo em %s s.",
        "message.datacenter.ticket.met": "[Ticket #%s] %s: resolvido a tempo (%s:%s). SLA protegido.",
        "message.datacenter.ticket.missed": "[Ticket #%s] %s: falhado (%s:%s). Os clientes repararam.",
        "message.datacenter.ticket.row": "#%s %s em %s · faltam %s s",
        "message.datacenter.ticket.none": "Sem tickets abertos. Tudo a funcionar.",
    })


def run(module):
    global g
    g = module
    textures()
    models()
    loot_and_tags()
    worldgen()
    recipes()
    baremetal()
    san()
    chiller()
    cooling3()
    cloud()
    access_port()
    logistics_lang()
    restrict_simple()
    lang()
    baremetal_lang()
    san_lang_late()
    automation()
    advancements()
    sounds()
    manual()
    fluids()
    ops()
    crypto()
    clients()
    endgame()
    company()
