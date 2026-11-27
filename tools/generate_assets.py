"""Generates textures, models, blockstates, recipes, loot tables, tags and lang files for the Datacenter mod.

Run from the project root:  python tools/generate_assets.py
Everything it writes lives under src/main/resources and can be regenerated at any time.
"""
import json
import math
import os
import random

from PIL import Image, ImageDraw, ImageOps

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


# --- Server rack: a real-world style 2-block-tall cabinet, textures at 32 px per block -----------------
# Layout of the 32x64 front (y from the top of the upper block). Keep in sync with RackRenderer.
#   0-2 top cap | 3-6 1U switch | 7 gap | 8-55 eight 6px server slots | 56-59 1U cable manager | 60-63 plinth
# Server faces are 24x6 and start at x = 4 (between the mounting rails).
RACK_RES = 32
R_BLACK = (20, 21, 24)
R_PANEL = (30, 32, 36)
R_EDGE = (50, 53, 59)
R_RAIL = (66, 70, 77)
R_HOLE = (7, 8, 10)
R_VOID = (11, 12, 14)
SERVER_Y0, SERVER_H, SERVER_X0, SERVER_W = 8, 6, 4, 24


def rgba(c, a=255):
    return tuple(c) + (a,)


def grain(img, box, base, amount=3, seed=0):
    """Fills box with a subtle powder-coat grain."""
    r = random.Random(seed)
    px = img.load()
    x0, y0, x1, y1 = box
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            d = r.randint(-amount, amount)
            px[x, y] = tuple(max(0, min(255, c + d)) for c in base) + (255,)


def split_tall(img):
    return img.crop((0, 0, RACK_RES, RACK_RES)), img.crop((0, RACK_RES, RACK_RES, 2 * RACK_RES))


def tex_rack_front_tall():
    """Inside of the cabinet: mounting rails, a top-of-rack switch and blanking panels in the empty slots."""
    img = Image.new("RGBA", (32, 64), rgba(R_VOID))
    d = ImageDraw.Draw(img)
    grain(img, (0, 0, 1, 63), R_BLACK, 2, 1)
    grain(img, (30, 0, 31, 63), R_BLACK, 2, 2)
    # mounting rails with square holes
    for x in (2, 3, 28, 29):
        d.line([x, 3, x, 59], fill=rgba(R_RAIL))
    for y in range(3, 60, 2):
        img.putpixel((3, y), rgba(R_HOLE))
        img.putpixel((28, y), rgba(R_HOLE))
    # top cap and plinth
    grain(img, (0, 0, 31, 2), R_BLACK, 2, 3)
    d.line([0, 2, 31, 2], fill=rgba(R_EDGE))
    grain(img, (0, 60, 31, 63), R_BLACK, 2, 4)
    d.line([0, 60, 31, 60], fill=rgba(R_EDGE))
    # 1U top-of-rack switch: two rows of ports, last four are fibre uplinks
    d.rectangle([4, 3, 27, 6], fill=rgba((34, 36, 40)))
    d.line([4, 3, 27, 3], fill=rgba((58, 61, 67)))
    for x in range(6, 22, 2):
        img.putpixel((x, 4), rgba(R_HOLE))
        img.putpixel((x, 5), rgba(R_HOLE))
    for x in (23, 25):
        img.putpixel((x, 4), rgba((30, 150, 190)))
        img.putpixel((x, 5), rgba((30, 150, 190)))
    img.putpixel((5, 5), rgba((80, 84, 90)))
    # blanking panels in every server slot (servers are drawn over them by the renderer)
    for i in range(8):
        y = SERVER_Y0 + i * SERVER_H
        grain(img, (4, y, 27, y + SERVER_H - 1), (26, 27, 30), 2, 10 + i)
        d.line([4, y, 27, y], fill=rgba((40, 42, 47)))
        img.putpixel((4, y + 3), rgba((78, 82, 88)))
        img.putpixel((27, y + 3), rgba((78, 82, 88)))
    # 1U brush cable manager
    d.rectangle([4, 56, 27, 59], fill=rgba((24, 25, 28)))
    d.line([5, 57, 26, 57], fill=rgba((44, 46, 50)))
    d.line([5, 58, 26, 58], fill=rgba((14, 15, 17)))
    return img


def tex_server_faces():
    """Server bezels, one 24x6 row per drive tier: HDD (3.5\" LFF), SSD (2.5\" SFF), NVMe (U.2)."""
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    for tier in range(3):
        oy = tier * SERVER_H
        d.rectangle([0, oy, 23, oy + 5], fill=rgba((34, 36, 40)))
        d.line([0, oy, 23, oy], fill=rgba((62, 66, 72)))
        # rack ears: power button left, pull handle right
        d.rectangle([0, oy + 1, 1, oy + 5], fill=rgba((46, 49, 54)))
        img.putpixel((1, oy + 4), rgba((90, 95, 102)))
        d.rectangle([22, oy + 1, 23, oy + 5], fill=rgba((46, 49, 54)))
        d.line([23, oy + 2, 23, oy + 4], fill=rgba((110, 115, 122)))
        if tier == 0:  # 2 rows x 4 large silver caddies
            for r in range(2):
                for c in range(4):
                    x, y = 2 + c * 5, oy + 1 + r * 3
                    d.rectangle([x, y, x + 3, y + 1], fill=rgba((140, 145, 152)))
                    img.putpixel((x, y), rgba((100, 104, 112)))
                    img.putpixel((x, y + 1), rgba((100, 104, 112)))
        elif tier == 1:  # 7 vertical 2.5" caddies with blue release tabs
            for c in range(7):
                x = 2 + c * 3
                d.rectangle([x, oy + 1, x + 1, oy + 5], fill=rgba((58, 61, 67)))
                d.line([x, oy + 1, x + 1, oy + 1], fill=rgba((40, 110, 210)))
                img.putpixel((x, oy + 3), rgba((84, 88, 95)))
        else:  # 10 slim U.2 NVMe caddies with purple tabs
            for c in range(10):
                x = 2 + c * 2
                d.line([x, oy + 1, x, oy + 5], fill=rgba((70, 73, 80)))
                img.putpixel((x, oy + 1), rgba((170, 71, 240)))
    return img


def tex_rack_glass_tall():
    """Smoked tempered-glass door in a steel frame, with a swing handle and lock on the right stile."""
    img = Image.new("RGBA", (32, 64), (36, 48, 58, 70))
    d = ImageDraw.Draw(img)
    for i in range(0, 90, 1):
        for k in (0, 1, 2):
            x, y = 6 + k + i // 3, 50 - i
            if 2 <= x <= 28 and 2 <= y <= 61:
                img.putpixel((x, y), (200, 225, 245, 40 if k == 1 else 26))
    grain(img, (0, 0, 31, 1), R_BLACK, 2, 20)
    grain(img, (0, 62, 31, 63), R_BLACK, 2, 21)
    grain(img, (0, 0, 1, 63), R_BLACK, 2, 22)
    grain(img, (29, 0, 31, 63), R_BLACK, 2, 23)
    d.line([2, 2, 28, 2], fill=rgba(R_EDGE))
    d.line([2, 2, 2, 61], fill=rgba(R_EDGE))
    # swing handle with key lock, crossing the joint between the two blocks
    d.rectangle([30, 25, 30, 39], fill=rgba((150, 156, 164)))
    img.putpixel((30, 25), rgba((190, 196, 204)))
    img.putpixel((30, 32), rgba((60, 62, 66)))
    # hinges
    for y in (6, 57):
        d.line([0, y, 0, y + 2], fill=rgba((90, 94, 100)))
    # drawn with the handle on the right; on a north face image-left is east, and the hinge is on the west edge
    return ImageOps.mirror(img)


def tex_rack_side_tall():
    img = Image.new("RGBA", (32, 64))
    grain(img, (0, 0, 31, 63), R_PANEL, 3, 30)
    d = ImageDraw.Draw(img)
    grain(img, (0, 0, 31, 2), R_BLACK, 2, 31)
    grain(img, (0, 60, 31, 63), R_BLACK, 2, 32)
    d.line([0, 3, 31, 3], fill=rgba(R_EDGE))
    d.line([0, 59, 31, 59], fill=rgba((18, 19, 21)))
    d.line([1, 3, 1, 59], fill=rgba(R_EDGE))
    d.line([30, 3, 30, 59], fill=rgba((18, 19, 21)))
    # recessed panel latch near the top
    d.rectangle([13, 8, 18, 9], fill=rgba(R_HOLE))
    d.line([14, 9, 17, 9], fill=rgba((70, 74, 80)))
    return img


def tex_rack_back_tall():
    """Rear door: perforated steel for airflow."""
    img = Image.new("RGBA", (32, 64))
    grain(img, (0, 0, 31, 63), R_PANEL, 2, 40)
    for y in range(5, 58, 2):
        for x in range(4 + (y // 2) % 2, 28, 2):
            img.putpixel((x, y), rgba(R_HOLE))
    grain(img, (0, 0, 31, 2), R_BLACK, 2, 41)
    grain(img, (0, 60, 31, 63), R_BLACK, 2, 42)
    grain(img, (0, 0, 1, 63), R_BLACK, 2, 43)
    grain(img, (30, 0, 31, 63), R_BLACK, 2, 44)
    d = ImageDraw.Draw(img)
    d.rectangle([3, 28, 3, 36], fill=rgba((120, 125, 132)))
    return img


def tex_rack_top():
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), R_BLACK, 2, 50)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba(R_EDGE))
    for y in range(6, 20, 3):  # vent slots
        d.line([7, y, 24, y], fill=rgba(R_HOLE))
    d.rectangle([7, 23, 24, 26], fill=rgba((12, 12, 14)))  # brush cable entry
    for x in range(8, 24, 2):
        img.putpixel((x, 24), rgba((40, 42, 46)))
    return img


def tex_rack_bottom():
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (16, 17, 19), 2, 60)
    d = ImageDraw.Draw(img)
    for x, y in ((2, 2), (26, 2), (2, 26), (26, 26)):
        d.rectangle([x, y, x + 3, y + 3], fill=rgba((60, 63, 68)))
    return img


def tex_rack_item():
    """Inventory sprite (like vanilla doors): the full cabinet seen from the front."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([3, 0, 12, 15], fill=rgba(R_BLACK))
    d.line([3, 0, 12, 0], fill=rgba(R_EDGE))
    d.rectangle([4, 1, 11, 14], fill=rgba(R_VOID))
    d.line([5, 2, 10, 2], fill=rgba((40, 42, 47)))
    img.putpixel((10, 2), rgba((30, 150, 190)))
    rows = [(4, (140, 145, 152), (64, 255, 96)), (6, (40, 110, 210), (64, 255, 96)),
            (8, (30, 31, 34), None), (10, (170, 71, 240), (47, 212, 255)), (12, (140, 145, 152), (64, 255, 96))]
    for y, c, led in rows:
        d.line([5, y, 9, y], fill=rgba(c))
        d.line([5, y + 1, 10, y + 1], fill=rgba((34, 36, 40)))
        if led:
            img.putpixel((10, y), rgba(led))
    d.line([4, 6, 4, 9], fill=rgba((150, 156, 164)))  # door handle
    img.putpixel((7, 3), rgba((200, 225, 245)))
    img.putpixel((8, 7), rgba((200, 225, 245)))
    d.line([3, 15, 12, 15], fill=rgba((12, 12, 14)))
    return img


def tex_hdd():
    """3.5\" hard drive seen from the top: aluminium lid, label, screws, SATA connector."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([2, 1, 13, 14], fill=rgba((150, 155, 162)), outline=rgba((90, 94, 100)))
    d.rectangle([3, 2, 12, 13], fill=rgba((176, 181, 188)))
    d.ellipse([4, 3, 11, 10], outline=rgba((158, 163, 170)))
    d.rectangle([4, 9, 11, 12], fill=rgba((232, 234, 238)))
    d.line([5, 10, 9, 10], fill=rgba((120, 124, 130)))
    d.line([5, 11, 8, 11], fill=rgba((160, 164, 170)))
    for p in ((3, 2), (12, 2), (3, 13), (12, 13), (7, 6)):
        img.putpixel(p, rgba((70, 74, 80)))
    d.line([5, 14, 10, 14], fill=rgba((25, 26, 28)))
    img.putpixel((11, 12), rgba((64, 220, 110)))
    return img


def tex_ssd():
    """2.5\" SATA SSD: dark enclosure with a blue label."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([3, 2, 12, 14], fill=rgba((52, 55, 61)), outline=rgba((28, 30, 34)))
    d.rectangle([4, 4, 11, 10], fill=rgba((40, 110, 210)))
    d.line([5, 6, 10, 6], fill=rgba((210, 225, 245)))
    d.line([5, 8, 8, 8], fill=rgba((150, 185, 235)))
    for p in ((4, 3), (11, 3), (4, 13), (11, 13)):
        img.putpixel(p, rgba((80, 84, 90)))
    d.line([5, 14, 10, 14], fill=rgba((18, 18, 20)))
    d.line([6, 12, 9, 12], fill=rgba((70, 74, 80)))
    return img


def tex_nvme():
    """M.2 2280 NVMe stick: black PCB, controller, NAND, gold fingers and a purple label."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([1, 5, 14, 10], fill=rgba((24, 26, 30)), outline=rgba((12, 13, 15)))
    for y in range(6, 10):  # gold edge connector with key notch
        if y != 8:
            img.putpixel((0, y), rgba((232, 192, 64)))
            img.putpixel((1, y), rgba((200, 160, 50)))
    img.putpixel((15, 7), rgba((120, 124, 130)))
    img.putpixel((15, 8), rgba((120, 124, 130)))
    d.rectangle([3, 6, 5, 9], fill=rgba((96, 100, 108)))  # controller
    d.rectangle([7, 6, 9, 9], fill=rgba((10, 10, 12)))  # NAND
    d.rectangle([11, 6, 13, 9], fill=rgba((10, 10, 12)))
    d.line([11, 9, 13, 9], fill=rgba((170, 71, 240)))  # tier label
    for x in (4, 8, 12):
        img.putpixel((x, 10), rgba((150, 120, 40)))  # SMD parts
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
    for name, tall in [("rack_front", tex_rack_front_tall()), ("rack_glass", tex_rack_glass_tall()),
                       ("rack_side", tex_rack_side_tall()), ("rack_back", tex_rack_back_tall())]:
        upper, lower = split_tall(tall)
        save(upper, "block", name + "_upper")
        save(lower, "block", name + "_lower")
    save(tex_rack_top(), "block", "rack_top")
    save(tex_rack_bottom(), "block", "rack_bottom")
    save(tex_server_faces(), "block", "rack_servers")
    save(tex_rack_item(), "item", "server_rack")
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
    save(tex_hdd(), "item", "hdd_drive")
    save(tex_ssd(), "item", "ssd_drive")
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
    """Two-block cabinet: half=lower holds the block entity, half=upper is the top of the cabinet."""
    for half in ["lower", "upper"]:
        t = lambda n: f"{MODID}:block/{n}_{half}"
        textures_ = {"particle": t("rack_side"), "side": t("rack_side"), "front": t("rack_front"),
                     "back": t("rack_back"), "glass": t("rack_glass"),
                     "top": f"{MODID}:block/rack_top", "bottom": f"{MODID}:block/rack_bottom"}
        cap = "up" if half == "upper" else "down"
        cap_face = {"texture": "#top" if half == "upper" else "#bottom", "cullface": cap}
        body = {"from": [0, 0, 1], "to": [16, 16, 16], "faces": {
            "north": {"uv": [0, 0, 16, 16], "texture": "#front"},
            "south": {"texture": "#back", "cullface": "south"},
            "east": {"texture": "#side", "cullface": "east"},
            "west": {"texture": "#side", "cullface": "west"},
            cap: cap_face,
        }}
        frame = {"from": [0, 0, 0], "to": [16, 16, 1], "faces": {
            "east": {"uv": [15, 0, 16, 16], "texture": "#side", "cullface": "east"},
            "west": {"uv": [0, 0, 1, 16], "texture": "#side", "cullface": "west"},
            cap: dict(cap_face, uv=[0, 0, 16, 1]),
        }}
        glass_closed = {"from": [0, 0, 0.25], "to": [16, 16, 0.25], "faces": {
            "north": {"uv": [0, 0, 16, 16], "texture": "#glass"},
        }}
        # opened 90 degrees around the hinge on the west edge
        glass_open = {"from": [0, 0, -15], "to": [0.5, 16, 0], "faces": {
            "east": {"uv": [0, 0, 16, 16], "texture": "#glass"},
            "west": {"uv": [16, 0, 0, 16], "texture": "#glass"},
            "north": {"uv": [0, 0, 1, 16], "texture": "#side"},
            cap: {"uv": [0, 0, 1, 15], "texture": "#side"},
        }}
        for suffix, glass in [("", glass_closed), ("_open", glass_open)]:
            block_model(f"server_rack_{half}{suffix}", {
                "parent": "minecraft:block/block", "render_type": "minecraft:translucent",
                "textures": textures_, "elements": [body, frame, glass]})
    variants = {}
    for facing, y in [("north", 0), ("east", 90), ("south", 180), ("west", 270)]:
        for half in ["lower", "upper"]:
            for open_ in ["false", "true"]:
                m = {"model": f"{MODID}:block/server_rack_{half}" + ("_open" if open_ == "true" else "")}
                if y:
                    m["y"] = y
                variants[f"facing={facing},half={half},open={open_}"] = m
    blockstate("server_rack", {"variants": variants})
    item_model("server_rack", {"parent": "minecraft:item/generated",
                               "textures": {"layer0": f"{MODID}:item/server_rack"}})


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
        conditions = [{"condition": "minecraft:survives_explosion"}]
        if block == "server_rack":  # two-block cabinet: only the lower half drops
            conditions.append({"condition": "minecraft:block_state_property", "block": f"{MODID}:{block}",
                               "properties": {"half": "lower"}})
        write_json(os.path.join(DATA, MODID, "loot_table", "blocks", block + ".json"), {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "bonus_rolls": 0,
                       "entries": [{"type": "minecraft:item", "name": f"{MODID}:{block}"}],
                       "conditions": conditions}]})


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
