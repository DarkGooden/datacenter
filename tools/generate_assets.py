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
    for tier in (0, 1, 2, 3):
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
        elif tier == 3:  # compute node: blank drive fillers, vent strip
            for c in range(7):
                x = 2 + c * 3
                d.rectangle([x, oy + 1, x + 1, oy + 5], fill=rgba((28, 30, 33)))
            for x in range(3, 21, 2):
                img.putpixel((x, oy + 3), rgba((14, 15, 17)))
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


AQUA = (0, 168, 186)  # OM4 multimode fibre jacket


def tex_fiber_cable():
    """Aqua OM4 fibre jacket with printed length marks (32 px per block)."""
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), AQUA, 4, 70)
    d = ImageDraw.Draw(img)
    for x in range(0, 32, 8):  # printed marks along the jacket
        d.line([x, 13, x + 2, 13], fill=rgba((180, 240, 245)))
        d.line([x, 18, x + 2, 18], fill=rgba((180, 240, 245)))
    d.line([0, 15, 31, 15], fill=rgba((40, 205, 220)))  # sheen
    return img


def tex_fiber_item():
    """A coiled duplex patch cable with LC connectors."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.ellipse([2, 2, 13, 13], outline=rgba(AQUA))
    d.ellipse([3, 3, 12, 12], outline=rgba((0, 140, 156)))
    d.ellipse([4, 4, 11, 11], outline=rgba((40, 205, 220)))
    d.line([10, 12, 13, 15], fill=rgba(AQUA))
    d.line([12, 11, 15, 14], fill=rgba(AQUA))
    d.rectangle([13, 14, 15, 15], fill=rgba((40, 110, 210)))  # LC connectors
    d.rectangle([14, 12, 15, 13], fill=rgba((40, 110, 210)))
    d.line([0, 3, 3, 6], fill=rgba(AQUA))
    d.rectangle([0, 1, 1, 2], fill=rgba((225, 225, 215)))
    return img


def tex_controller_front():
    """Modular core switch / storage controller chassis: fan tray, 5 line cards, 4 PSUs."""
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), R_BLACK, 2, 80)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba(R_EDGE))
    # fan tray with slits
    d.rectangle([2, 2, 29, 5], fill=rgba((28, 30, 34)))
    for x in range(4, 28, 2):
        d.line([x, 3, x, 4], fill=rgba(R_HOLE))
    # line cards: status LED pad, two rows of RJ45/SFP ports, ejector handles
    for i in range(5):
        y = 7 + i * 4
        d.rectangle([2, y, 29, y + 3], fill=rgba((40, 43, 48)))
        d.line([2, y, 29, y], fill=rgba((60, 64, 70)))
        d.rectangle([3, y + 1, 4, y + 2], fill=rgba((26, 28, 31)))
        for x in range(7, 27, 2):
            img.putpixel((x, y + 1), rgba(R_HOLE))
            img.putpixel((x, y + 2), rgba(R_HOLE))
        img.putpixel((28, y + 1), rgba((120, 125, 132)))
        img.putpixel((28, y + 2), rgba((120, 125, 132)))
    # power supplies
    for i in range(4):
        x = 2 + i * 7
        d.rectangle([x, 27, x + 5, 29], fill=rgba((52, 55, 61)))
        d.line([x + 1, 28, x + 3, 28], fill=rgba(R_HOLE))
    return img


CONTROLLER_PORT_LEDS = [(x, 7 + i * 4 + 1) for i in range(5) for x in range(8, 27, 2)]


def tex_controller_leds():
    """Animated full-bright overlay: blinking link lights and module status LEDs (8 frames)."""
    frames = 8
    r = random.Random(81)
    out = Image.new("RGBA", (32, 32 * frames), (0, 0, 0, 0))
    always_on = {p for p in CONTROLLER_PORT_LEDS if r.random() < 0.75}
    for f in range(frames):
        oy = f * 32
        for (x, y) in CONTROLLER_PORT_LEDS:
            if (x, y) in always_on and r.random() > 0.3:
                out.putpixel((x, oy + y), rgba((64, 255, 96)) if r.random() > 0.08 else rgba((255, 170, 40)))
        for i in range(5):
            out.putpixel((3, oy + 8 + i * 4), rgba((47, 140, 255)))
            out.putpixel((4, oy + 8 + i * 4), rgba((64, 255, 96)))
        for i in range(4):
            out.putpixel((2 + i * 7 + 5, oy + 28), rgba((64, 255, 96)))
    return out


def tex_controller_side():
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), R_PANEL, 3, 82)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba(R_EDGE))
    for y in range(4, 28, 2):  # side intake perforation near the front
        for x in range(3 + (y // 2) % 2, 12, 2):
            img.putpixel((x, y), rgba(R_HOLE))
    d.rectangle([18, 22, 27, 26], fill=rgba((200, 202, 206)))  # asset label
    d.line([19, 24, 25, 24], fill=rgba((90, 94, 100)))
    return img


def tex_controller_top():
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), R_BLACK, 2, 83)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba(R_EDGE))
    d.line([0, 15, 31, 15], fill=rgba((14, 15, 17)))
    return img


def tex_terminal_screen():
    """KVM console display showing the storage UI (top 32x24 is the 4:3 screen)."""
    img = Image.new("RGBA", (32, 32), rgba((10, 16, 24)))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 2], fill=rgba((20, 90, 120)))
    d.line([1, 1, 8, 1], fill=rgba((180, 240, 255)))
    d.rectangle([20, 4, 30, 5], fill=rgba((30, 40, 52)))  # search box
    d.line([21, 4, 21, 5], fill=rgba((180, 240, 255)))
    colors = [(90, 200, 255), (230, 190, 60), (200, 205, 215), (120, 80, 40), (60, 220, 110), (220, 60, 60),
              (170, 71, 240), (140, 145, 152), (230, 230, 230), (40, 110, 210), (255, 154, 32), (60, 60, 64)]
    for i in range(18):
        x, y = 2 + (i % 6) * 5, 7 + (i // 6) * 5
        d.rectangle([x, y, x + 3, y + 3], fill=rgba((22, 30, 40)))
        d.rectangle([x + 1, y + 1, x + 2, y + 2], fill=rgba(colors[i % len(colors)]))
    d.rectangle([2, 22, 29, 22], fill=rgba((30, 40, 52)))  # capacity bar
    d.line([2, 22, 19, 22], fill=rgba((64, 220, 110)))
    grain(img, (0, 24, 31, 31), (24, 25, 28), 1, 90)
    return img


def tex_terminal_bezel():
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (26, 27, 30), 2, 91)
    return img


def tex_terminal_keyboard():
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (24, 25, 28), 1, 92)
    for y in range(3, 19, 3):
        for x in range(2, 30, 2):
            img.putpixel((x, y), rgba((70, 73, 80)))
            img.putpixel((x, y + 1), rgba((52, 55, 61)))
    ImageDraw.Draw(img).rectangle([10, 20, 21, 21], fill=rgba((70, 73, 80)))  # space bar
    ImageDraw.Draw(img).rectangle([11, 24, 20, 29], fill=rgba((40, 42, 47)))  # touchpad
    return img


COOLER_BODY = (196, 199, 204)


def tex_cooler_front():
    """In-row precision cooling unit: control panel with LCD, perforated door, fans behind it (4 frames)."""
    frames, scale = 4, 8
    out = Image.new("RGBA", (32, 32 * frames))
    for f in range(frames):
        # fans behind the door, drawn big then shrunk
        big = Image.new("RGBA", (32 * scale, 32 * scale), rgba((12, 13, 15)))
        bd = ImageDraw.Draw(big)
        for cy in (14, 24):
            c = (16 * scale, cy * scale)
            bd.ellipse([c[0] - 6 * scale, c[1] - 6 * scale, c[0] + 6 * scale, c[1] + 6 * scale], fill=rgba((20, 22, 25)))
            a0 = f * (math.pi / 2) / frames
            for b in range(5):
                a = a0 + b * 2 * math.pi / 5
                pts = [(c[0] + math.cos(a + t) * rr * scale, c[1] + math.sin(a + t) * rr * scale)
                       for t, rr in [(-0.3, 1.2), (0.3, 1.2), (0.5, 5.6), (-0.1, 5.8)]]
                bd.polygon(pts, fill=rgba((90, 96, 104)))
            bd.ellipse([c[0] - 1.4 * scale, c[1] - 1.4 * scale, c[0] + 1.4 * scale, c[1] + 1.4 * scale],
                       fill=rgba((60, 64, 70)))
        fans = big.resize((32, 32), Image.LANCZOS)
        img = Image.new("RGBA", (32, 32))
        grain(img, (0, 0, 31, 31), COOLER_BODY, 2, 100)
        px, fp = img.load(), fans.load()
        for y in range(9, 30):  # perforated door: holes show the fans
            for x in range(3, 29):
                px[x, y] = fp[x, y] if (x + y) % 2 == 0 else rgba((44, 46, 50))
        d = ImageDraw.Draw(img)
        d.rectangle([2, 8, 29, 30], outline=rgba((150, 154, 160)))
        # control panel: LCD with temperature, status LEDs
        d.rectangle([3, 2, 16, 6], fill=rgba((20, 34, 44)))
        d.line([5, 4, 10, 4], fill=rgba((90, 220, 255)))
        img.putpixel((12, 3), rgba((90, 220, 255)))
        img.putpixel((14, 5), rgba((64, 255, 96)))
        d.rectangle([20, 3, 21, 4], fill=rgba((64, 255, 96)))
        d.rectangle([24, 3, 25, 4], fill=rgba((47, 140, 255)))
        d.line([0, 0, 31, 0], fill=rgba((220, 222, 226)))
        d.line([0, 31, 31, 31], fill=rgba((120, 124, 130)))
        out.paste(img, (0, 32 * f))
    return out


def tex_cooler_side():
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), COOLER_BODY, 2, 101)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba((150, 154, 160)))
    d.line([15, 1, 15, 30], fill=rgba((170, 174, 180)))
    for y in range(24, 30, 2):  # louvres
        d.line([3, y, 28, y], fill=rgba((120, 124, 130)))
    d.rectangle([3, 3, 9, 4], fill=rgba((47, 140, 255)))  # brand-free accent stripe
    return img


def tex_cooler_top():
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), COOLER_BODY, 2, 102)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba((150, 154, 160)))
    for x, y in ((3, 3), (27, 3), (3, 27), (27, 27)):
        d.rectangle([x, y, x + 1, y + 1], fill=rgba((90, 94, 100)))
    return img


def tex_ups_front():
    """Creative UPS: tower UPS with an LCD showing a full battery and an infinite runtime."""
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), R_BLACK, 2, 110)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba(R_EDGE))
    d.rectangle([6, 4, 25, 13], fill=rgba((18, 40, 70)))  # LCD
    d.rectangle([8, 6, 17, 11], outline=rgba((140, 220, 255)))
    for x in range(9, 17, 2):
        d.line([x, 7, x, 10], fill=rgba((90, 220, 255)))
    d.line([18, 8, 18, 9], fill=rgba((140, 220, 255)))
    d.polygon([(22, 5), (20, 9), (22, 9), (21, 12), (24, 7), (22, 7)], fill=rgba((255, 220, 60)))
    for i, c in enumerate([(64, 255, 96), (64, 255, 96), (255, 170, 40)]):
        d.rectangle([8 + i * 4, 16, 9 + i * 4, 17], fill=rgba(c if i < 2 else (60, 40, 10)))
    d.rectangle([22, 15, 24, 17], fill=rgba((120, 125, 132)))  # power button
    for y in range(21, 29, 2):  # vents
        d.line([5, y, 26, y], fill=rgba(R_HOLE))
    d.line([0, 30, 31, 30], fill=rgba((170, 71, 240)))  # creative-only accent
    return img


def tex_ups_side():
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), R_PANEL, 2, 111)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba(R_EDGE))
    for x in range(4, 28, 3):
        d.line([x, 3, x, 28], fill=rgba((24, 25, 28)))
    d.line([0, 30, 31, 30], fill=rgba((170, 71, 240)))
    return img


def tex_cpu(ihs, accent):
    """Server CPU seen from the top: green substrate, nickel heat spreader, gold contacts, tier marking."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([1, 2, 14, 13], fill=rgba((40, 110, 60)), outline=rgba((20, 60, 30)))
    for x in range(2, 14, 2):
        img.putpixel((x, 2), rgba((230, 190, 60)))
        img.putpixel((x, 13), rgba((230, 190, 60)))
    d.rectangle([3, 4, 12, 11], fill=rgba(ihs), outline=rgba(tuple(max(0, c - 50) for c in ihs)))
    d.line([4, 5, 11, 5], fill=rgba(tuple(min(255, c + 25) for c in ihs)))
    d.rectangle([5, 8, 10, 9], fill=rgba(accent))
    img.putpixel((2, 3), rgba((230, 190, 60)))  # pin-1 triangle
    return img


def tex_ram(pcb, chips, label, ecc):
    """DIMM: long PCB with memory chips (9 for ECC), a label and the gold edge connector."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 4, 15, 11], fill=rgba(pcb), outline=rgba(tuple(max(0, c - 40) for c in pcb)))
    n = 5 if ecc else 4
    w = 14 // n
    for i in range(n):
        x = 1 + i * w
        d.rectangle([x, 5, x + w - 2, 7], fill=rgba(chips))
    d.rectangle([3, 8, 10, 9], fill=rgba(label))
    for x in range(1, 15):
        if x != 7:
            img.putpixel((x, 11), rgba((230, 190, 60)))
    img.putpixel((0, 6), (0, 0, 0, 0))
    img.putpixel((15, 6), (0, 0, 0, 0))
    return img


def tex_server_item():
    """A 2U server seen from the front-top: dark chassis, drive bays, health LED."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.polygon([(1, 6), (5, 3), (15, 3), (11, 6)], fill=rgba((58, 61, 67)))  # lid
    d.rectangle([1, 6, 11, 12], fill=rgba((34, 36, 40)))  # front bezel
    d.polygon([(11, 6), (15, 3), (15, 9), (11, 12)], fill=rgba((26, 27, 30)))  # side
    for x in range(2, 10, 2):
        d.line([x, 7, x, 11], fill=rgba((140, 145, 152)))
    img.putpixel((10, 7), rgba((47, 140, 255)))
    img.putpixel((10, 9), rgba((64, 255, 96)))
    d.line([1, 12, 11, 12], fill=rgba((14, 15, 17)))
    return img


def tex_noc_front():
    """NOC display bezel; the dashboard itself is drawn by NocDisplayRenderer."""
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (18, 19, 22), 1, 120)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba((40, 42, 47)))
    d.rectangle([1, 2, 30, 28], fill=rgba((6, 10, 14)))
    img.putpixel((15, 30), rgba((47, 140, 255)))
    return img


def tex_noc_side():
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (24, 25, 28), 1, 121)
    for y in range(4, 28, 3):
        ImageDraw.Draw(img).line([6, y, 25, y], fill=rgba((14, 15, 17)))
    return img



def tex_gpu(accent):
    """PCIe graphics card seen from the side: black shroud, two fans, gold edge connector, accent stripe."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 4, 15, 11], fill=rgba((28, 30, 34)), outline=rgba((12, 13, 15)))
    for cx in (4, 11):
        d.ellipse([cx - 3, 5, cx + 3, 11], fill=rgba((16, 17, 19)), outline=rgba((70, 74, 80)))
        img.putpixel((cx, 8), rgba((90, 96, 104)))
        d.line([cx - 2, 7, cx + 2, 9], fill=rgba((56, 60, 66)))
    d.line([0, 4, 15, 4], fill=rgba(accent))
    for x in range(3, 13):
        if x != 7:
            img.putpixel((x, 12), rgba((230, 190, 60)))
    d.rectangle([0, 3, 1, 12], fill=rgba((150, 155, 162)))  # bracket
    return img


def tex_io_body():
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (34, 36, 40), 2, 130)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba((52, 55, 61)))
    for y in range(6, 26, 3):
        d.line([6, y, 25, y], fill=rgba((22, 23, 26)))
    return img


def tex_io_front(accent):
    """Module face: two SFP cages with an aqua fibre plugged in, link LED and a coloured direction arrow."""
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (30, 32, 36), 2, 131)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba((58, 61, 67)))
    for x in (6, 18):
        d.rectangle([x, 8, x + 7, 14], fill=rgba((150, 155, 162)))
        d.rectangle([x + 1, 9, x + 6, 13], fill=rgba((12, 13, 15)))
    d.rectangle([7, 10, 12, 12], fill=rgba(AQUA))  # LC plug in the first cage
    img.putpixel((8, 18), rgba((64, 255, 96)))
    img.putpixel((20, 18), rgba((64, 255, 96)))
    d.rectangle([6, 22, 25, 26], fill=rgba(accent))
    d.polygon([(12, 23), (19, 23), (19, 22), (22, 24), (19, 26), (19, 25), (12, 25)], fill=rgba((235, 238, 242)))
    return img


def tex_io_plate():
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (60, 63, 68), 2, 132)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba((40, 42, 46)))
    for x, y in ((3, 3), (27, 3), (3, 27), (27, 27)):
        d.rectangle([x, y, x + 1, y + 1], fill=rgba((110, 115, 122)))
    return img


def tex_machine_front():
    """Industrial I/O gateway: DIN-rail modules with terminal blocks, status LEDs and an 'I/O' label."""
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (196, 199, 204), 2, 140)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba((140, 144, 150)))
    d.rectangle([3, 4, 28, 27], fill=rgba((40, 42, 47)))
    d.line([3, 15, 28, 15], fill=rgba((150, 155, 162)))  # DIN rail
    for i in range(5):
        x = 4 + i * 5
        d.rectangle([x, 6, x + 3, 25], fill=rgba((64, 120, 70) if i % 2 else (70, 74, 82)))
        for y in (7, 23):
            d.rectangle([x, y, x + 3, y + 1], fill=rgba((200, 160, 60)))
        img.putpixel((x + 1, 11), rgba((64, 255, 96)))
        img.putpixel((x + 2, 11), rgba((255, 170, 40) if i == 2 else (47, 140, 255)))
    d.rectangle([20, 28, 28, 30], fill=rgba((40, 110, 210)))
    return img


def tex_machine_side():
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), (196, 199, 204), 2, 141)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba((140, 144, 150)))
    for y in range(4, 28, 3):
        d.line([4, y, 27, y], fill=rgba((150, 154, 160)))
    d.rectangle([12, 13, 19, 18], fill=rgba((60, 63, 68)))  # cable gland
    d.ellipse([14, 14, 17, 17], fill=rgba(AQUA))
    return img



def tex_tape_front():
    """Tape library: window onto rows of LTO cartridges with a robot gripper, I/O station and status panel."""
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), R_BLACK, 2, 150)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba(R_EDGE))
    d.rectangle([2, 2, 29, 21], fill=rgba((14, 18, 24)))  # window
    labels = [(230, 230, 230), (90, 150, 230), (230, 230, 230), (110, 200, 120), (230, 230, 230), (230, 190, 60)]
    r = random.Random(151)
    for row in range(3):
        y = 4 + row * 6
        for i in range(8):
            x = 3 + i * 3
            if r.random() < 0.85:
                d.rectangle([x, y, x + 1, y + 3], fill=rgba((48, 50, 56)))
                img.putpixel((x, y), rgba(labels[(i + row) % len(labels)]))
                img.putpixel((x + 1, y), rgba(labels[(i + row) % len(labels)]))
    d.line([2, 10, 29, 10], fill=rgba((150, 155, 162)))  # robot rail
    d.rectangle([18, 9, 20, 12], fill=rgba((200, 160, 60)))  # gripper
    for x in range(3, 29, 6):  # glass reflections
        img.putpixel((x, 3), (200, 225, 245, 255))
    d.rectangle([3, 24, 12, 28], fill=rgba((40, 42, 47)))  # I/O station
    d.line([4, 26, 11, 26], fill=rgba(R_HOLE))
    d.rectangle([17, 24, 27, 27], fill=rgba((18, 40, 70)))  # LCD
    d.line([18, 25, 24, 25], fill=rgba((90, 220, 255)))
    img.putpixel((28, 29), rgba((64, 255, 96)))
    img.putpixel((26, 29), rgba((47, 140, 255)))
    return img


def tex_tape_side():
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), R_PANEL, 2, 152)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba(R_EDGE))
    for y in range(4, 28, 2):
        for x in range(5 + (y // 2) % 2, 27, 2):
            img.putpixel((x, y), rgba(R_HOLE))
    return img


def tex_lto():
    """LTO cartridge: dark grey shell, barcode label, blue write-protect tab."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([1, 2, 14, 13], fill=rgba((52, 55, 61)), outline=rgba((24, 26, 30)))
    d.rectangle([3, 4, 12, 7], fill=rgba((235, 236, 238)))
    for x in range(4, 12):
        if x % 2 == 0 or x == 7:
            d.line([x, 5, x, 6], fill=rgba((20, 20, 22)))
    d.rectangle([3, 10, 5, 11], fill=rgba((47, 120, 230)))  # write-protect tab
    d.line([8, 11, 12, 11], fill=rgba((30, 32, 36)))
    img.putpixel((13, 3), rgba((90, 94, 100)))
    return img



def tex_array_front(filled=False):
    """Storage array shelf: 4x3 3.5" drive bays, ears and a status strip. In the world the bays are empty and
    StorageArrayRenderer draws the sleds; the item texture (filled) shows them populated."""
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), R_BLACK, 2, 161)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba(R_EDGE))
    d.rectangle([1, 1, 30, 1], fill=rgba(R_PANEL))
    for c in range(4):
        for r in range(3):
            x, y = 2 + c * 7, 3 + r * 9
            d.rectangle([x, y, x + 5, y + 7], fill=rgba(R_HOLE))
            d.line([x, y + 7, x + 5, y + 7], fill=rgba((26, 28, 32)))  # bay rail
            if filled:
                d.rectangle([x, y, x + 5, y + 7], fill=rgba((43, 47, 53)))
                for vy in (y + 3, y + 5):
                    d.line([x + 1, vy, x + 4, vy], fill=rgba((22, 24, 28)))
                d.line([x + 1, y + 6, x + 4, y + 6], fill=rgba((106, 112, 120)))
                d.line([x, y + 7, x + 5, y + 7], fill=rgba((47, 127, 232) if r == 0 else (124, 133, 145)))
                img.putpixel((x + 1, y + 1), rgba((47, 140, 255)))
                img.putpixel((x + 4, y + 1), rgba((64, 255, 96)))
    d.rectangle([1, 29, 30, 30], fill=rgba(R_PANEL))
    d.line([3, 29, 9, 29], fill=rgba((90, 96, 104)))  # model label
    for x in range(12, 24, 2):
        img.putpixel((x, 30), rgba(R_HOLE))
    return img


def tex_array_side():
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), R_PANEL, 2, 162)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba(R_EDGE))
    d.line([1, 15, 30, 15], fill=rgba(R_EDGE))  # rail
    for y in range(4, 28, 3):
        if y in (13, 16):
            continue
        for x in range(4, 28, 3):
            img.putpixel((x, y), rgba(R_HOLE))
    return img


def tex_array_back():
    """Rear: two hot-swap PSUs and two controller modules with SAS ports."""
    img = Image.new("RGBA", (32, 32))
    grain(img, (0, 0, 31, 31), R_BLACK, 2, 163)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 31, 31], outline=rgba(R_EDGE))
    for i, x in enumerate((2, 17)):
        d.rectangle([x, 3, x + 12, 13], fill=rgba(R_PANEL), outline=rgba(R_EDGE))  # controller
        for px in range(x + 2, x + 10, 3):
            d.rectangle([px, 6, px + 1, 7], fill=rgba(R_HOLE))
        img.putpixel((x + 11, 5), rgba((64, 255, 96)))
        d.rectangle([x, 17, x + 12, 28], fill=rgba(R_PANEL), outline=rgba(R_EDGE))  # PSU
        for fy in range(19, 27, 2):
            d.line([x + 2, fy, x + 8, fy], fill=rgba(R_HOLE))
        img.putpixel((x + 11, 26), rgba((64, 255, 96)))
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
    save(tex_fiber_item(), "item", "fiber_cable")
    save(tex_controller_front(), "block", "controller_front")
    save(tex_controller_side(), "block", "controller_side")
    save(tex_controller_top(), "block", "controller_top")
    save(tex_controller_leds(), "block", "controller_leds")
    write_json(os.path.join(ASSETS, "textures", "block", "controller_leds.png.mcmeta"),
               {"animation": {"frametime": 3, "interpolate": False}})
    save(tex_terminal_screen(), "block", "terminal_screen")
    save(tex_terminal_bezel(), "block", "terminal_bezel")
    save(tex_terminal_keyboard(), "block", "terminal_keyboard")
    save(tex_cooler_front(), "block", "cooler_front")
    write_json(os.path.join(ASSETS, "textures", "block", "cooler_front.png.mcmeta"),
               {"animation": {"frametime": 1, "interpolate": False}})
    save(tex_cooler_side(), "block", "cooler_side")
    save(tex_cooler_top(), "block", "cooler_top")
    save(tex_ups_front(), "block", "ups_front")
    save(tex_ups_side(), "block", "ups_side")
    save(tex_hdd(), "item", "hdd_drive")
    save(tex_lto(), "item", "lto_tape")
    save(tex_tape_front(), "block", "tape_library_front")
    save(tex_tape_side(), "block", "tape_library_side")
    save(tex_array_front(), "block", "storage_array_front")
    save(tex_array_front(True), "block", "storage_array_front_full")
    save(tex_array_side(), "block", "storage_array_side")
    save(tex_array_back(), "block", "storage_array_back")
    save(tex_gpu((60, 220, 110)), "item", "gpu_basic")
    save(tex_gpu((220, 50, 60)), "item", "gpu_pro")
    save(tex_io_body(), "block", "io_bus_body")
    save(tex_io_plate(), "block", "io_bus_plate")
    save(tex_io_front((40, 150, 80)), "block", "import_bus_front")
    save(tex_io_front((210, 110, 30)), "block", "export_bus_front")
    save(tex_machine_front(), "block", "machine_interface_front")
    save(tex_machine_side(), "block", "machine_interface_side")
    save(tex_cpu((170, 175, 182), (47, 140, 255)), "item", "cpu_basic")
    save(tex_cpu((190, 195, 202), (255, 170, 40)), "item", "cpu_pro")
    save(tex_cpu((120, 124, 132), (220, 50, 60)), "item", "cpu_extreme")
    save(tex_ram((30, 110, 60), (20, 20, 24), (220, 222, 226), False), "item", "ram_16gb")
    save(tex_ram((24, 26, 30), (60, 62, 70), (230, 190, 60), False), "item", "ram_64gb")
    save(tex_ram((30, 110, 60), (20, 20, 24), (90, 200, 120), True), "item", "ram_16gb_ecc")
    save(tex_ram((24, 26, 30), (60, 62, 70), (90, 200, 120), True), "item", "ram_64gb_ecc")
    save(tex_noc_front(), "block", "noc_front")
    save(tex_noc_side(), "block", "noc_side")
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
    """Thin (2 px) aqua fibre; the core is the same thickness so straight runs look continuous."""
    tex = f"{MODID}:block/fiber_cable"
    lit = {"block_light": 8, "sky_light": 15}
    block_model("fiber_cable_core", {
        "parent": "minecraft:block/block",
        "textures": {"particle": tex, "cable": tex},
        "elements": [{"from": [7, 7, 7], "to": [9, 9, 9], "neoforge_data": lit,
                      "faces": faces("#cable", extra={"neoforge_data": lit})}]})
    block_model("fiber_cable_side", {
        "parent": "minecraft:block/block",
        "textures": {"particle": tex, "cable": tex},
        "elements": [{"from": [7, 7, 0], "to": [9, 9, 7], "neoforge_data": lit,
                      "faces": {f: {"texture": "#cable", "uv": [0, 7, 16, 9] if f in ("east", "west", "up", "down")
                                    else [7, 7, 9, 9], "neoforge_data": lit}
                                for f in ["north", "east", "west", "up", "down"]}}]})
    rotations = {"north": {}, "east": {"y": 90}, "south": {"y": 180}, "west": {"y": 270},
                 "up": {"x": 270}, "down": {"x": 90}}
    multipart = [{"apply": {"model": f"{MODID}:block/fiber_cable_core"}}]
    for d, rot in rotations.items():
        multipart.append({"when": {d: "true"}, "apply": dict({"model": f"{MODID}:block/fiber_cable_side"}, **rot)})
    blockstate("fiber_cable", {"multipart": multipart})
    item_model("fiber_cable", {"parent": "minecraft:item/generated",
                               "textures": {"layer0": f"{MODID}:item/fiber_cable"}})


def glowing_cube(texture):
    return {"parent": "minecraft:block/block",
            "textures": {"particle": texture, "all": texture},
            "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "neoforge_data": GLOW,
                          "faces": {f: {"texture": "#all", "cullface": f, "neoforge_data": GLOW}
                                    for f in ["north", "south", "east", "west", "up", "down"]}}]}


def chassis(front, side, top, back=None):
    return {"from": [0, 0, 0], "to": [16, 16, 16], "faces": {
        "north": {"texture": front, "cullface": "north"},
        "south": {"texture": back or side, "cullface": "south"},
        "east": {"texture": side, "cullface": "east"},
        "west": {"texture": side, "cullface": "west"},
        "up": {"texture": top, "cullface": "up"},
        "down": {"texture": top, "cullface": "down"}}}


def controller_models():
    textures_ = {"particle": f"{MODID}:block/controller_side", "front": f"{MODID}:block/controller_front",
                 "side": f"{MODID}:block/controller_side", "top": f"{MODID}:block/controller_top",
                 "leds": f"{MODID}:block/controller_leds"}
    body = chassis("#front", "#side", "#top")
    leds = {"from": [0, 0, -0.01], "to": [16, 16, -0.01], "shade": False, "neoforge_data": GLOW,
            "faces": {"north": {"texture": "#leds", "uv": [0, 0, 16, 16], "neoforge_data": GLOW}}}
    block_model("controller_off", {"parent": "minecraft:block/block", "render_type": "minecraft:cutout",
                                   "textures": textures_, "elements": [body]})
    block_model("controller_on", {"parent": "minecraft:block/block", "render_type": "minecraft:cutout",
                                  "textures": textures_, "elements": [body, leds]})
    variants = {}
    for facing, y in [("north", 0), ("east", 90), ("south", 180), ("west", 270)]:
        for active in ["false", "true"]:
            m = {"model": f"{MODID}:block/controller_" + ("on" if active == "true" else "off")}
            if y:
                m["y"] = y
            variants[f"active={active},facing={facing}"] = m
    blockstate("controller", {"variants": variants})
    item_model("controller", {"parent": f"{MODID}:block/controller_on"})


def horizontal_variants(model):
    return {"variants": {f"facing={f}": ({"model": model, "y": y} if y else {"model": model})
                         for f, y in [("north", 0), ("east", 90), ("south", 180), ("west", 270)]}}


# KVM console: keyboard tray in front, LCD monitor on a stand behind it. Keep in sync with TerminalBlock.SHAPES.
TERMINAL_BOXES = [([2, 0, 2], [14, 0.75, 7]), ([4, 0, 9], [12, 0.5, 14]), ([7, 0.5, 11.5], [9, 5, 12.5]),
                  ([1, 4, 10], [15, 14.5, 11.5])]


def terminal_models():
    bezel = "#bezel"
    elements = []
    for i, (a, b) in enumerate(TERMINAL_BOXES):
        f = {n: {"texture": bezel} for n in ["north", "south", "east", "west", "up", "down"]}
        if i == 0:
            f["up"] = {"texture": "#keyboard", "uv": [0, 0, 16, 7]}
        if i == 3:
            f["north"] = {"texture": "#screen", "uv": [0, 0, 16, 12], "neoforge_data": GLOW}
        elements.append({"from": a, "to": b, "faces": f})
    block_model("terminal", {
        "parent": "minecraft:block/block",
        "textures": {"particle": f"{MODID}:block/terminal_bezel", "bezel": f"{MODID}:block/terminal_bezel",
                     "screen": f"{MODID}:block/terminal_screen", "keyboard": f"{MODID}:block/terminal_keyboard"},
        "elements": elements})
    blockstate("terminal", horizontal_variants(f"{MODID}:block/terminal"))
    item_model("terminal", {"parent": f"{MODID}:block/terminal"})


def fan_models():
    block_model("cooling_fan", {"parent": "minecraft:block/block", "textures": {
        "particle": f"{MODID}:block/cooler_side", "front": f"{MODID}:block/cooler_front",
        "side": f"{MODID}:block/cooler_side", "top": f"{MODID}:block/cooler_top"},
        "elements": [chassis("#front", "#side", "#top", back="#front")]})
    blockstate("cooling_fan", horizontal_variants(f"{MODID}:block/cooling_fan"))
    item_model("cooling_fan", {"parent": f"{MODID}:block/cooling_fan"})


def misc_models():
    block_model("creative_power", {"parent": "minecraft:block/block", "textures": {
        "particle": f"{MODID}:block/ups_side", "front": f"{MODID}:block/ups_front",
        "side": f"{MODID}:block/ups_side", "top": f"{MODID}:block/rack_top"},
        "elements": [chassis("#front", "#side", "#top")]})
    blockstate("creative_power", horizontal_variants(f"{MODID}:block/creative_power"))
    item_model("creative_power", {"parent": f"{MODID}:block/creative_power"})
    block_model("noc_display", {"parent": "minecraft:block/block", "textures": {
        "particle": f"{MODID}:block/noc_side", "front": f"{MODID}:block/noc_front", "side": f"{MODID}:block/noc_side"},
        "elements": [{"from": [0, 1, 13], "to": [16, 15, 16], "faces": {
            "north": {"texture": "#front"}, "south": {"texture": "#side", "cullface": "south"},
            "east": {"texture": "#side", "uv": [13, 1, 16, 15]}, "west": {"texture": "#side", "uv": [0, 1, 3, 15]},
            "up": {"texture": "#side", "uv": [0, 13, 16, 16]}, "down": {"texture": "#side", "uv": [0, 13, 16, 16]}}}]})
    blockstate("noc_display", horizontal_variants(f"{MODID}:block/noc_display"))
    # import/export modules: model points north (target inventory at -z); plate against it, body sticking out
    six = {"north": {}, "south": {"y": 180}, "east": {"y": 90}, "west": {"y": 270}, "up": {"x": 270}, "down": {"x": 90}}
    for bus in ["import_bus", "export_bus"]:
        t = {"particle": f"{MODID}:block/io_bus_body", "body": f"{MODID}:block/io_bus_body",
             "plate": f"{MODID}:block/io_bus_plate", "front": f"{MODID}:block/{bus}_front"}
        block_model(bus, {"parent": "minecraft:block/block", "textures": t, "elements": [
            {"from": [2, 2, 0], "to": [14, 14, 1], "faces": {f: {"texture": "#plate"} for f in
                                                              ["north", "south", "east", "west", "up", "down"]}},
            {"from": [3, 3, 1], "to": [13, 13, 6], "faces": {
                "south": {"texture": "#front"}, "east": {"texture": "#body"}, "west": {"texture": "#body"},
                "up": {"texture": "#body"}, "down": {"texture": "#body"}}},
        ], "display": {"gui": {"rotation": [30, 160, 0], "scale": [0.8, 0.8, 0.8]}}})
        blockstate(bus, {"variants": {f"facing={f}": dict({"model": f"{MODID}:block/{bus}"}, **r) for f, r in six.items()}})
        item_model(bus, {"parent": f"{MODID}:block/{bus}"})
    block_model("machine_interface", {"parent": "minecraft:block/orientable", "textures": {
        "front": f"{MODID}:block/machine_interface_front", "side": f"{MODID}:block/machine_interface_side",
        "top": f"{MODID}:block/cooler_top"}})
    blockstate("machine_interface", horizontal_variants(f"{MODID}:block/machine_interface"))
    block_model("tape_library", {"parent": "minecraft:block/orientable", "textures": {
        "front": f"{MODID}:block/tape_library_front", "side": f"{MODID}:block/tape_library_side",
        "top": f"{MODID}:block/rack_top"}})
    blockstate("tape_library", horizontal_variants(f"{MODID}:block/tape_library"))
    item_model("tape_library", {"parent": f"{MODID}:block/tape_library"})
    block_model("storage_array", {"parent": "minecraft:block/cube", "textures": {
        "north": f"{MODID}:block/storage_array_front", "south": f"{MODID}:block/storage_array_back",
        "east": f"{MODID}:block/storage_array_side", "west": f"{MODID}:block/storage_array_side",
        "up": f"{MODID}:block/rack_top", "down": f"{MODID}:block/rack_top",
        "particle": f"{MODID}:block/storage_array_side"}})
    blockstate("storage_array", horizontal_variants(f"{MODID}:block/storage_array"))
    block_model("storage_array_full", {"parent": f"{MODID}:block/storage_array", "textures": {
        "north": f"{MODID}:block/storage_array_front_full"}})
    item_model("storage_array", {"parent": f"{MODID}:block/storage_array_full"})
    item_model("machine_interface", {"parent": f"{MODID}:block/machine_interface"})
    item_model("noc_display", {"parent": f"{MODID}:block/noc_display"})
    for item in ["hdd_drive", "ssd_drive", "nvme_drive", "circuit_board", "cpu_basic", "cpu_pro",
                 "cpu_extreme", "ram_16gb", "ram_64gb", "ram_16gb_ecc", "ram_64gb_ecc", "gpu_basic", "gpu_pro", "lto_tape"]:
        item_model(item, {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MODID}:item/{item}"}})


# ----------------------------------------------------------------------------- data

def loot_tables():
    for block in ["server_rack", "controller", "terminal", "fiber_cable", "cooling_fan", "noc_display",
                  "import_bus", "export_bus", "machine_interface", "tape_library"]:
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
                   f"{MODID}:cooling_fan", f"{MODID}:fiber_cable", f"{MODID}:noc_display",
                   f"{MODID}:import_bus", f"{MODID}:export_bus", f"{MODID}:machine_interface",
                   f"{MODID}:tape_library", f"{MODID}:storage_array"]})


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
    shaped("server_2u", ["III", "BCB", "III"], {
        "I": "minecraft:iron_ingot", "B": "minecraft:iron_bars", "C": board})
    shaped("cpu_basic", ["QGQ", "GCG", "QRQ"], {
        "Q": "minecraft:quartz", "G": "minecraft:gold_nugget", "C": board, "R": "minecraft:redstone"})
    shaped("cpu_pro", ["DGD", "GCG", "DGD"], {
        "D": "minecraft:diamond", "G": "minecraft:gold_ingot", "C": f"{MODID}:cpu_basic"})
    shaped("cpu_extreme", ["NAN", "ACA", "NAN"], {
        "N": "minecraft:netherite_scrap", "A": "minecraft:amethyst_shard", "C": f"{MODID}:cpu_pro"})
    shaped("ram_16gb", ["RRR", "ICI", "GGG"], {
        "R": "minecraft:redstone", "I": "minecraft:iron_nugget", "C": board, "G": "minecraft:gold_nugget"})
    shaped("ram_64gb", ["LRL", "RCR", "LRL"], {
        "L": "minecraft:lapis_lazuli", "R": f"{MODID}:ram_16gb", "C": board})
    shaped("ram_16gb_ecc", [" E ", "ERE", " E "], {"E": "minecraft:emerald", "R": f"{MODID}:ram_16gb"})
    shaped("ram_64gb_ecc", [" E ", "ERE", " E "], {"E": "minecraft:emerald", "R": f"{MODID}:ram_64gb"})
    shaped("gpu_basic", ["IGI", "CPC", "IGI"], {
        "I": "minecraft:iron_ingot", "G": "minecraft:gold_ingot", "C": board, "P": f"{MODID}:cpu_basic"})
    shaped("gpu_pro", ["DLD", "GPG", "DLD"], {
        "D": "minecraft:diamond", "L": "minecraft:glowstone_dust", "G": "minecraft:gold_ingot", "P": f"{MODID}:gpu_basic"})
    shaped("import_bus", ["ICI", "IHI"], {"I": "minecraft:iron_ingot", "C": board, "H": "minecraft:hopper"})
    shaped("export_bus", ["IHI", "ICI"], {"I": "minecraft:iron_ingot", "C": board, "H": "minecraft:hopper"})
    shaped("machine_interface", ["ICI", "RFR", "ICI"], {
        "I": "minecraft:iron_ingot", "C": board, "R": "minecraft:redstone", "F": "minecraft:furnace"})
    shaped("lto_tape", ["BIB", "SRS", "BIB"], {
        "B": "minecraft:black_dye", "I": "minecraft:iron_ingot", "S": "minecraft:string", "R": "minecraft:redstone"})
    shaped("storage_array", ["IHI", "CDC", "IRI"], {
        "I": "minecraft:iron_ingot", "H": f"{MODID}:hdd_drive", "C": board, "D": "minecraft:chest",
        "R": "minecraft:redstone"})
    shaped("tape_library", ["IGI", "CHC", "IRI"], {
        "I": "minecraft:iron_ingot", "G": "minecraft:glass_pane", "C": board, "H": "minecraft:chest",
        "R": "minecraft:redstone"})
    shaped("noc_display", ["GGG", "GSG", "ICI"], {
        "G": "minecraft:glass_pane", "S": "minecraft:glowstone_dust", "I": "minecraft:iron_ingot", "C": board})
    shaped("cooling_fan", ["IBI", "BRB", "IBI"], {
        "I": "minecraft:iron_ingot", "B": "minecraft:iron_bars", "R": "minecraft:redstone"})


# ----------------------------------------------------------------------------- lang

EN = {
    "itemGroup.datacenter": "Advanced Datacenter",
    "block.datacenter.server_rack": "Server Rack",
    "block.datacenter.controller": "Network Controller",
    "block.datacenter.terminal": "Storage Terminal",
    "block.datacenter.fiber_cable": "Fiber Optic Cable",
    "block.datacenter.cooling_fan": "In-Row Cooling Unit",
    "block.datacenter.creative_power": "Creative UPS",
    "item.datacenter.hdd_drive": "HDD Drive",
    "item.datacenter.ssd_drive": "SSD Drive",
    "item.datacenter.nvme_drive": "NVMe Drive",
    "item.datacenter.circuit_board": "Circuit Board",
    "tooltip.datacenter.drive.usage": "Stored: %s / %s items",
    "tooltip.datacenter.drive.types": "Types: %s / %s",
    "tooltip.datacenter.drive.factors": "Heat x%s · Power x%s",
    "gui.datacenter.search": "Search...",
    "gui.datacenter.offline": "NETWORK OFFLINE",
    "gui.datacenter.stats": "%s/%s · %s/%s",
    "gui.datacenter.energy": "%s / %s FE",
    "gui.datacenter.stored": "Stored: %s",
    "gui.datacenter.rack.status": "Status",
    "gui.datacenter.rack.temperature": "Temperature",
    "gui.datacenter.rack.fans": "Coolers: %s",
    "gui.datacenter.rack.hint": "Sneak + use: door",
    "message.datacenter.controller.pue": "PUE %s · IT %s FE/t · cooling %s FE/t",
    "gui.datacenter.rack.recirculation": "⚠ Hot air recirculation",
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
    "datacenter.configuration.coolingReference": "Cooling reference (degrees above ambient)",
    "datacenter.configuration.fanCooling": "Cooling per cooling unit",
    "datacenter.configuration.throttleTemperature": "Throttle temperature",
    "datacenter.configuration.criticalTemperature": "Critical temperature",
    "datacenter.configuration.corruptionChance": "Corruption chance (hardcore)",
}

PT = {
    "itemGroup.datacenter": "Advanced Datacenter",
    "block.datacenter.server_rack": "Rack de Servidores",
    "block.datacenter.controller": "Controlador de Rede",
    "block.datacenter.terminal": "Terminal de Armazenamento",
    "block.datacenter.fiber_cable": "Cabo de Fibra Ótica",
    "block.datacenter.cooling_fan": "Unidade de Refrigeração",
    "block.datacenter.creative_power": "UPS Criativa",
    "item.datacenter.hdd_drive": "Disco HDD",
    "item.datacenter.ssd_drive": "Disco SSD",
    "item.datacenter.nvme_drive": "Disco NVMe",
    "item.datacenter.circuit_board": "Placa de Circuito",
    "tooltip.datacenter.drive.usage": "Guardado: %s / %s itens",
    "tooltip.datacenter.drive.types": "Tipos: %s / %s",
    "tooltip.datacenter.drive.factors": "Calor x%s · Energia x%s",
    "gui.datacenter.search": "Pesquisar...",
    "gui.datacenter.offline": "REDE OFFLINE",
    "gui.datacenter.stats": "%s/%s · %s/%s",
    "gui.datacenter.energy": "%s / %s FE",
    "gui.datacenter.stored": "Guardado: %s",
    "gui.datacenter.rack.status": "Estado",
    "gui.datacenter.rack.temperature": "Temperatura",
    "gui.datacenter.rack.fans": "Refrigeração: %s",
    "gui.datacenter.rack.hint": "Agachar + usar: porta",
    "message.datacenter.controller.pue": "PUE %s · TI %s FE/t · refrigeração %s FE/t",
    "gui.datacenter.rack.recirculation": "⚠ Recirculação de ar quente",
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
    "datacenter.configuration.coolingReference": "Referência do arrefecimento (graus acima do ambiente)",
    "datacenter.configuration.fanCooling": "Arrefecimento por unidade",
    "datacenter.configuration.throttleTemperature": "Temperatura de limitação",
    "datacenter.configuration.criticalTemperature": "Temperatura crítica",
    "datacenter.configuration.corruptionChance": "Probabilidade de corrupção (hardcore)",
}


EN.update({'item.datacenter.server': '2U Server', 'item.datacenter.cpu_basic': '8-Core CPU', 'item.datacenter.cpu_pro': '16-Core CPU', 'item.datacenter.cpu_extreme': '64-Core CPU', 'item.datacenter.ram_16gb': '16 GB RAM', 'item.datacenter.ram_64gb': '64 GB RAM', 'item.datacenter.ram_16gb_ecc': '16 GB ECC RAM', 'item.datacenter.ram_64gb_ecc': '64 GB ECC RAM', 'block.datacenter.noc_display': 'NOC Display', 'tooltip.datacenter.cpu.cores': '%s cores', 'tooltip.datacenter.cpu.throughput': 'Throughput: %s items/tick', 'tooltip.datacenter.ram.size': '%s GB', 'tooltip.datacenter.ram.ecc': "ECC: protects the server's drives from corruption (hardcore)", 'tooltip.datacenter.server.cpu': 'CPU: %s (%s cores)', 'tooltip.datacenter.server.ram': 'RAM: %s GB', 'tooltip.datacenter.server.ram_ecc': 'RAM: %s GB ECC', 'tooltip.datacenter.server.drives': 'Drives: %s / %s', 'tooltip.datacenter.server.overclock': 'Overclocked', 'tooltip.datacenter.server.no_boot': 'Needs a CPU and RAM to boot', 'gui.datacenter.rack.configure': 'Configure server', 'gui.datacenter.server.title': 'Server %s', 'gui.datacenter.server.overclock_hint': 'Overclock: x1.5 throughput, x2 CPU heat and power. In hardcore, CPUs can burn out while the rack is critical.', 'gui.datacenter.server.overclock_on': 'OC ON', 'gui.datacenter.server.overclock_off': 'OC off', 'gui.datacenter.server.back': 'Back', 'gui.datacenter.server.drives': 'Drives', 'gui.datacenter.server.booted': 'Booted', 'gui.datacenter.server.no_boot': 'No CPU / RAM', 'gui.datacenter.server.spec': '%s cores · %s GB', 'gui.datacenter.server.spec_ecc': '%s cores · %s GB ECC', 'gui.datacenter.no_compute': 'NO COMPUTE (CPU + RAM + OS COMPUTE)', 'gui.datacenter.busy': 'Busy: add RAM', 'gui.datacenter.compute': '%sc · %sG', 'gui.datacenter.tab.craft': 'Autocrafting', 'gui.datacenter.tab.storage': 'Storage', 'gui.datacenter.craft.hint': 'Left: %s · Right: %s · Shift: %s', 'gui.datacenter.craft.cancel': 'Cancel all jobs', 'gui.datacenter.craft.idle': 'No jobs', 'gui.datacenter.craft.jobs': 'Jobs: %s · %s%%', 'gui.datacenter.noc.energy': 'Energy', 'gui.datacenter.noc.storage': 'Storage', 'gui.datacenter.noc.cpu': 'CPU', 'gui.datacenter.noc.racks': 'Racks', 'gui.datacenter.noc.servers': 'Servers', 'gui.datacenter.noc.items': 'Items', 'gui.datacenter.noc.jobs': 'Jobs', 'gui.datacenter.noc.cpu_history': 'CPU load', 'message.datacenter.no_compute': 'No compute cores: a server needs a CPU, RAM and a Compute OS (a Storage OS gives no cores)', 'message.datacenter.craft.offline': 'Network offline', 'message.datacenter.craft.no_cpu': 'No CPU to run crafting jobs', 'message.datacenter.craft.queue_full': 'Job queue is full', 'message.datacenter.craft.no_recipe': 'No recipe for %s', 'message.datacenter.craft.missing': 'Missing: %s', 'message.datacenter.craft.no_ram': 'Needs %s GB of RAM (network has %s GB)', 'message.datacenter.craft.queued': 'Crafting %s × %s (%s steps)', 'message.datacenter.craft.cancelled': 'Crafting jobs cancelled', 'datacenter.configuration.compute': 'Compute', 'datacenter.configuration.itemsPerCore': 'Items per CPU core (per tick)', 'datacenter.configuration.cpuHeat': 'Heat per CPU', 'datacenter.configuration.cpuUsage': 'CPU usage (FE/t)', 'datacenter.configuration.ramHeat': 'Heat per RAM module', 'datacenter.configuration.ramUsage': 'RAM usage (FE/t)', 'datacenter.configuration.cacheTypesPerGb': 'Cache types per GB', 'datacenter.configuration.gbPerSession': 'GB per terminal session', 'datacenter.configuration.craftItemsPerGb': 'Crafting items per GB', 'datacenter.configuration.coresPerCraft': 'Cores per craft', 'datacenter.configuration.overclockSpeed': 'Overclock speed', 'datacenter.configuration.overclockHeat': 'Overclock heat', 'datacenter.configuration.cpuBurnChance': 'CPU burn chance (hardcore)'})
PT.update({'item.datacenter.server': 'Servidor 2U', 'item.datacenter.cpu_basic': 'CPU de 8 núcleos', 'item.datacenter.cpu_pro': 'CPU de 16 núcleos', 'item.datacenter.cpu_extreme': 'CPU de 64 núcleos', 'item.datacenter.ram_16gb': 'RAM 16 GB', 'item.datacenter.ram_64gb': 'RAM 64 GB', 'item.datacenter.ram_16gb_ecc': 'RAM ECC 16 GB', 'item.datacenter.ram_64gb_ecc': 'RAM ECC 64 GB', 'block.datacenter.noc_display': 'Ecrã NOC', 'tooltip.datacenter.cpu.cores': '%s núcleos', 'tooltip.datacenter.cpu.throughput': 'Débito: %s itens/tick', 'tooltip.datacenter.ram.size': '%s GB', 'tooltip.datacenter.ram.ecc': 'ECC: protege os discos do servidor da corrupção (hardcore)', 'tooltip.datacenter.server.cpu': 'CPU: %s (%s núcleos)', 'tooltip.datacenter.server.ram': 'RAM: %s GB', 'tooltip.datacenter.server.ram_ecc': 'RAM: %s GB ECC', 'tooltip.datacenter.server.drives': 'Discos: %s / %s', 'tooltip.datacenter.server.overclock': 'Em overclock', 'tooltip.datacenter.server.no_boot': 'Precisa de CPU e RAM para arrancar', 'gui.datacenter.rack.configure': 'Configurar servidor', 'gui.datacenter.server.title': 'Servidor %s', 'gui.datacenter.server.overclock_hint': 'Overclock: débito x1.5, calor e energia do CPU x2. Em hardcore os CPUs podem queimar com o rack em crítico.', 'gui.datacenter.server.overclock_on': 'OC LIGADO', 'gui.datacenter.server.overclock_off': 'OC deslig.', 'gui.datacenter.server.back': 'Voltar', 'gui.datacenter.server.drives': 'Discos', 'gui.datacenter.server.booted': 'Arrancado', 'gui.datacenter.server.no_boot': 'Sem CPU / RAM', 'gui.datacenter.server.spec': '%s núcleos · %s GB', 'gui.datacenter.server.spec_ecc': '%s núcleos · %s GB ECC', 'gui.datacenter.no_compute': 'SEM COMPUTAÇÃO (CPU + RAM + SO COMPUTE)', 'gui.datacenter.busy': 'Ocupado: mais RAM', 'gui.datacenter.compute': '%sc · %sG', 'gui.datacenter.tab.craft': 'Autocrafting', 'gui.datacenter.tab.storage': 'Armazenamento', 'gui.datacenter.craft.hint': 'Esq.: %s · Dir.: %s · Shift: %s', 'gui.datacenter.craft.cancel': 'Cancelar todas as tarefas', 'gui.datacenter.craft.idle': 'Sem tarefas', 'gui.datacenter.craft.jobs': 'Tarefas: %s · %s%%', 'gui.datacenter.noc.energy': 'Energia', 'gui.datacenter.noc.storage': 'Disco', 'gui.datacenter.noc.cpu': 'CPU', 'gui.datacenter.noc.racks': 'Racks', 'gui.datacenter.noc.servers': 'Servidores', 'gui.datacenter.noc.items': 'Itens', 'gui.datacenter.noc.jobs': 'Tarefas', 'gui.datacenter.noc.cpu_history': 'Carga CPU', 'message.datacenter.no_compute': 'Sem núcleos de computação: um servidor precisa de CPU, RAM e um SO Compute (o SO de storage não dá núcleos)', 'message.datacenter.craft.offline': 'Rede offline', 'message.datacenter.craft.no_cpu': 'Sem CPU para correr tarefas de crafting', 'message.datacenter.craft.queue_full': 'A fila de tarefas está cheia', 'message.datacenter.craft.no_recipe': 'Não há receita para %s', 'message.datacenter.craft.missing': 'Falta: %s', 'message.datacenter.craft.no_ram': 'Precisa de %s GB de RAM (a rede tem %s GB)', 'message.datacenter.craft.queued': 'A fabricar %s × %s (%s passos)', 'message.datacenter.craft.cancelled': 'Tarefas de crafting canceladas', 'datacenter.configuration.compute': 'Computação', 'datacenter.configuration.itemsPerCore': 'Itens por núcleo (por tick)', 'datacenter.configuration.cpuHeat': 'Calor por CPU', 'datacenter.configuration.cpuUsage': 'Consumo por CPU (FE/t)', 'datacenter.configuration.ramHeat': 'Calor por módulo de RAM', 'datacenter.configuration.ramUsage': 'Consumo por RAM (FE/t)', 'datacenter.configuration.cacheTypesPerGb': 'Tipos em cache por GB', 'datacenter.configuration.gbPerSession': 'GB por sessão de terminal', 'datacenter.configuration.craftItemsPerGb': 'Itens de crafting por GB', 'datacenter.configuration.coresPerCraft': 'Núcleos por craft', 'datacenter.configuration.overclockSpeed': 'Velocidade do overclock', 'datacenter.configuration.overclockHeat': 'Calor do overclock', 'datacenter.configuration.cpuBurnChance': 'Probabilidade de queimar CPU (hardcore)'})


EN.update({'item.datacenter.gpu_basic': 'GPU', 'item.datacenter.gpu_pro': 'Pro GPU', 'block.datacenter.import_bus': 'Import Module', 'block.datacenter.export_bus': 'Export Module', 'block.datacenter.machine_interface': 'Machine Interface', 'tooltip.datacenter.gpu.crafts': '+%s crafts per tick (autocrafting)', 'tooltip.datacenter.server.gpu': 'GPU: +%s crafts/tick', 'gui.datacenter.io.filter': 'Filter', 'gui.datacenter.io.import_hint': 'Pulls items from the inventory in front into the network. Empty filter = everything.', 'gui.datacenter.io.export_hint': 'Pushes the filtered items from the network into the inventory in front.', 'datacenter.configuration.io': 'Import / export', 'datacenter.configuration.ioInterval': 'Ticks between operations', 'datacenter.configuration.ioItemsPerOperation': 'Items per operation'})
PT.update({'item.datacenter.gpu_basic': 'GPU', 'item.datacenter.gpu_pro': 'GPU Pro', 'block.datacenter.import_bus': 'Módulo de Importação', 'block.datacenter.export_bus': 'Módulo de Exportação', 'block.datacenter.machine_interface': 'Interface de Máquinas', 'tooltip.datacenter.gpu.crafts': '+%s crafts por tick (autocrafting)', 'tooltip.datacenter.server.gpu': 'GPU: +%s crafts/tick', 'gui.datacenter.io.filter': 'Filtro', 'gui.datacenter.io.import_hint': 'Puxa itens do inventário à frente para a rede. Filtro vazio = tudo.', 'gui.datacenter.io.export_hint': 'Envia os itens do filtro da rede para o inventário à frente.', 'datacenter.configuration.io': 'Importação / exportação', 'datacenter.configuration.ioInterval': 'Ticks entre operações', 'datacenter.configuration.ioItemsPerOperation': 'Itens por operação'})


EN.update({'block.datacenter.tape_library': 'Tape Library', 'item.datacenter.lto_tape': 'LTO Tape Cartridge', 'gui.datacenter.tape.busy': 'Robot moving tapes...', 'gui.datacenter.tape.idle': 'Online · idle', 'gui.datacenter.tape.rate': 'Robot: %s items/s (archive storage)', 'gui.datacenter.server.raid_hint': 'RAID 1: the second drive mirrors the first. A failed or removed drive loses nothing; a blank drive of the same tier is rebuilt automatically. Needs two drives of the same tier, the second empty.', 'message.datacenter.raid.needs': 'RAID 1 needs two drives of the same tier; the second must be empty', 'gui.datacenter.sort.0': 'Sort: amount', 'gui.datacenter.sort.1': 'Sort: name', 'gui.datacenter.sort.2': 'Sort: mod', 'datacenter.configuration.tape': 'Tape library', 'datacenter.configuration.tapeItemsPerTick': 'Items per tick (robot)', 'datacenter.configuration.tapeUsage': 'Tape library usage (FE/t)'})
PT.update({'block.datacenter.tape_library': 'Biblioteca de Fitas', 'item.datacenter.lto_tape': 'Cartucho de Fita LTO', 'gui.datacenter.tape.busy': 'Robô a mover fitas...', 'gui.datacenter.tape.idle': 'Online · parada', 'gui.datacenter.tape.rate': 'Robô: %s itens/s (arquivo)', 'gui.datacenter.server.raid_hint': 'RAID 1: o segundo disco espelha o primeiro. Um disco avariado ou retirado não perde nada; um disco vazio do mesmo tipo é reconstruído sozinho. Precisa de dois discos do mesmo tipo, o segundo vazio.', 'message.datacenter.raid.needs': 'RAID 1 precisa de dois discos do mesmo tipo; o segundo tem de estar vazio', 'gui.datacenter.sort.0': 'Ordenar: quantidade', 'gui.datacenter.sort.1': 'Ordenar: nome', 'gui.datacenter.sort.2': 'Ordenar: mod', 'datacenter.configuration.tape': 'Biblioteca de fitas', 'datacenter.configuration.tapeItemsPerTick': 'Itens por tick (robô)', 'datacenter.configuration.tapeUsage': 'Consumo da biblioteca (FE/t)'})


EN.update({'block.datacenter.storage_array': 'Storage Array', 'tooltip.datacenter.drive.member': '%s array member · disk %s', 'message.datacenter.array.not_empty': 'Empty the array before changing its RAID level', 'gui.datacenter.array.level_hint': 'Click to change (only while the array is empty)', 'gui.datacenter.array.bay_hint': 'Empty drive bay: insert a blank HDD/SSD/NVMe', 'gui.datacenter.array.members': '%s disks (%s data)', 'gui.datacenter.array.tolerance': 'Survives %s failure(s)', 'gui.datacenter.array.min': 'Needs %s+ drives', 'gui.datacenter.array.usage': '%s / %s items · %s/%s types', 'gui.datacenter.array.status.offline': 'Offline', 'gui.datacenter.array.status.no_array': 'No array: not enough drives', 'gui.datacenter.array.status.optimal': 'Optimal', 'gui.datacenter.array.status.degraded': 'DEGRADED: %s disk(s) missing', 'gui.datacenter.array.status.rebuilding': 'Rebuilding... %s%%', 'gui.datacenter.array.status.failed': 'FAILED: too many disks missing', 'gui.datacenter.array.status.critical': 'CRITICAL TEMPERATURE', 'gui.datacenter.array.bay.0': 'Empty', 'gui.datacenter.array.bay.1': 'Member · online', 'gui.datacenter.array.bay.2': 'Member · rebuilding', 'gui.datacenter.array.bay.3': 'Hot spare', 'gui.datacenter.array.bay.4': 'Not usable here (other array or too small)', 'gui.datacenter.array.desc.raid0': 'RAID 0 (stripe): all the space and the fastest writes, but one failed disk loses everything.', 'gui.datacenter.array.desc.raid1': 'RAID 1 (mirror): every disk holds a copy. Space of one disk; survives all but one failure.', 'gui.datacenter.array.desc.raid5': 'RAID 5 (parity): space of n-1 disks, survives 1 failure. Slower writes; slow reads while degraded.', 'gui.datacenter.array.desc.raid6': 'RAID 6 (double parity): space of n-2 disks, survives 2 failures. Slowest writes.', 'gui.datacenter.array.desc.raid10': 'RAID 10 (striped mirrors): half the space, fast, survives one failure per mirror pair.', 'datacenter.configuration.array': 'Storage array', 'datacenter.configuration.arrayItemsPerDrive': 'Items per tick per drive', 'datacenter.configuration.arrayRebuildSeconds': 'Rebuild time (s)', 'datacenter.configuration.arrayIdleUsage': 'Shelf usage (FE/t)', 'datacenter.configuration.arrayRebuildUsage': 'Rebuild usage (FE/t)'})
PT.update({'block.datacenter.storage_array': 'Storage Array', 'tooltip.datacenter.drive.member': 'Membro de array %s · disco %s', 'message.datacenter.array.not_empty': 'Esvazia o array antes de mudar o nível de RAID', 'gui.datacenter.array.level_hint': 'Clica para mudar (só com o array vazio)', 'gui.datacenter.array.bay_hint': 'Baía vazia: põe um HDD/SSD/NVMe vazio', 'gui.datacenter.array.members': '%s discos (%s dados)', 'gui.datacenter.array.tolerance': 'Aguenta %s falha(s)', 'gui.datacenter.array.min': 'Precisa de %s+ discos', 'gui.datacenter.array.usage': '%s / %s itens · %s/%s tipos', 'gui.datacenter.array.status.offline': 'Offline', 'gui.datacenter.array.status.no_array': 'Sem array: discos insuficientes', 'gui.datacenter.array.status.optimal': 'Ótimo', 'gui.datacenter.array.status.degraded': 'DEGRADADO: faltam %s disco(s)', 'gui.datacenter.array.status.rebuilding': 'A reconstruir... %s%%', 'gui.datacenter.array.status.failed': 'FALHOU: faltam discos demais', 'gui.datacenter.array.status.critical': 'TEMPERATURA CRÍTICA', 'gui.datacenter.array.bay.0': 'Vazia', 'gui.datacenter.array.bay.1': 'Membro · online', 'gui.datacenter.array.bay.2': 'Membro · a reconstruir', 'gui.datacenter.array.bay.3': 'Hot spare (reserva)', 'gui.datacenter.array.bay.4': 'Não serve aqui (outro array ou pequeno demais)', 'gui.datacenter.array.desc.raid0': 'RAID 0 (stripe): todo o espaço e as escritas mais rápidas, mas um disco avariado perde tudo.', 'gui.datacenter.array.desc.raid1': 'RAID 1 (espelho): cada disco tem uma cópia. Espaço de um disco; aguenta todas as falhas menos uma.', 'gui.datacenter.array.desc.raid5': 'RAID 5 (paridade): espaço de n-1 discos, aguenta 1 falha. Escritas mais lentas; leituras lentas quando degradado.', 'gui.datacenter.array.desc.raid6': 'RAID 6 (paridade dupla): espaço de n-2 discos, aguenta 2 falhas. Escritas mais lentas de todas.', 'gui.datacenter.array.desc.raid10': 'RAID 10 (espelhos em stripe): metade do espaço, rápido, aguenta uma falha por par.', 'datacenter.configuration.array': 'Storage array', 'datacenter.configuration.arrayItemsPerDrive': 'Itens por tick por disco', 'datacenter.configuration.arrayRebuildSeconds': 'Tempo de reconstrução (s)', 'datacenter.configuration.arrayIdleUsage': 'Consumo da prateleira (FE/t)', 'datacenter.configuration.arrayRebuildUsage': 'Consumo a reconstruir (FE/t)'})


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
    import sys
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    import gen_production
    gen_production.run(sys.modules[__name__])
    EN.update({"guide.datacenter.title": "Advanced Datacenter Guide",
               "guide.datacenter.tooltip": "How to build a datacenter that never goes down"})
    PT.update({"guide.datacenter.title": "Guia do Advanced Datacenter",
               "guide.datacenter.tooltip": "Como construir um datacenter que nunca vai abaixo"})
    lang()
    import gen_guide
    gen_guide.main()
    print("assets generated in", os.path.normpath(ROOT))
