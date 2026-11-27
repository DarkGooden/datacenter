"""Renders documentation images from the mod textures: enlarged item icons, isometric block renders and a gallery.

Run from the project root:  python tools/render_icons.py
Output goes to docs/wiki/images/items and docs/wiki/images/gallery.png.
"""
import os

from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
TEX = os.path.join(ROOT, "src", "main", "resources", "assets", "datacenter", "textures")
OUT = os.path.join(ROOT, "docs", "wiki", "images", "items")
SIZE = 160


def tex(kind, name):
    img = Image.open(os.path.join(TEX, kind, name + ".png")).convert("RGBA")
    return img.crop((0, 0, 16, 16))  # first frame of animated textures


def shade(img, factor):
    px = img.copy()
    r, g, b, a = px.split()
    r = r.point(lambda v: int(v * factor))
    g = g.point(lambda v: int(v * factor))
    b = b.point(lambda v: int(v * factor))
    return Image.merge("RGBA", (r, g, b, a))


def iso_block(top, left, right, overlay_left=None, tall=1, size=SIZE, s=None):
    """Isometric box: top face, left (front) face and right (side) face. tall=2 for two-block blocks."""
    s = s or (16 * 4 + 6 if tall == 1 else 50)
    canvas = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    cx, cy = size // 2, 6
    w, h = s * 0.866, s * 0.5
    H = s * tall

    def warp(face, quad):
        fh = s if face.height == face.width else H
        big = face.resize((s, fh), Image.NEAREST)
        # PIL quad transform maps output quad corners back onto the source rectangle.
        xs = [p[0] for p in quad]
        ys = [p[1] for p in quad]
        x0, y0 = int(min(xs)), int(min(ys))
        bw, bh = int(max(xs)) - x0 + 1, int(max(ys)) - y0 + 1
        coeffs = _perspective(quad, x0, y0, s, fh)
        part = big.transform((bw, bh), Image.PERSPECTIVE, coeffs, Image.NEAREST)
        canvas.alpha_composite(part, (x0, y0))

    top_q = [(cx, cy), (cx + w, cy + h), (cx, cy + 2 * h), (cx - w, cy + h)]
    left_q = [(cx - w, cy + h), (cx, cy + 2 * h), (cx, cy + 2 * h + H), (cx - w, cy + h + H)]
    right_q = [(cx, cy + 2 * h), (cx + w, cy + h), (cx + w, cy + h + H), (cx, cy + 2 * h + H)]
    warp(top, top_q)
    warp(shade(left, 0.85), left_q)
    if overlay_left is not None:
        warp(shade(overlay_left, 0.85), left_q)
    warp(shade(right, 0.65), right_q)
    return canvas


def _perspective(quad, x0, y0, s, fh):
    # Solve the 8 coefficients that map output pixels (quad - offset) to source corners.
    import numpy as np
    src = [(0, 0), (s, 0), (s, fh), (0, fh)]
    dst = [(x - x0, y - y0) for x, y in [quad[0], quad[1], quad[2], quad[3]]]
    # quad order: top-left, top-right, bottom-right, bottom-left of the face
    a = []
    b = []
    for (x, y), (u, v) in zip(dst, src):
        a.append([x, y, 1, 0, 0, 0, -u * x, -u * y])
        a.append([0, 0, 0, x, y, 1, -v * x, -v * y])
        b.append(u)
        b.append(v)
    return list(np.linalg.solve(np.array(a, dtype=float), np.array(b, dtype=float)))


def tall_tex(name):
    out = Image.new("RGBA", (32, 64))
    out.paste(Image.open(os.path.join(TEX, "block", name + "_upper.png")).convert("RGBA"), (0, 0))
    out.paste(Image.open(os.path.join(TEX, "block", name + "_lower.png")).convert("RGBA"), (0, 32))
    return out


def populated_rack_front():
    """Cabinet front with servers and lit LEDs, as RackRenderer draws them (keep the layout in sync)."""
    front = tall_tex("rack_front")
    servers = Image.open(os.path.join(TEX, "block", "rack_servers.png")).convert("RGBA")
    bays = {0: [(2 + c * 5 + 3, 2 + r * 3) for r in range(2) for c in range(4)],
            1: [(2 + c * 3 + 1, 5) for c in range(7)],
            2: [(2 + c * 2, 5) for c in range(10)]}
    for slot, tier in enumerate([0, 1, 2, None, 0, 0, 1, 2]):
        if tier is None:
            continue
        y = 8 + slot * 6
        front.alpha_composite(servers.crop((0, tier * 6, 24, tier * 6 + 6)), (4, y))
        front.putpixel((4, y + 1), (47, 140, 255, 255))
        for k, (bx, by) in enumerate(bays[tier]):
            front.putpixel((4 + bx, y + by), (64, 255, 96, 255) if (k + slot) % 4 else (12, 48, 18, 255))
    for x in range(6, 22, 2):
        front.putpixel((x, 4), (64, 255, 96, 255))
    return front


def flat_item(name):
    canvas = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    icon = tex("item", name).resize((128, 128), Image.NEAREST)
    canvas.alpha_composite(icon, ((SIZE - 128) // 2, (SIZE - 128) // 2))
    return canvas


def cable_icon():
    canvas = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    d = ImageDraw.Draw(canvas)
    c = tex("block", "fiber_cable").resize((140, 30), Image.NEAREST)
    canvas.alpha_composite(c, (10, 65))
    core = tex("block", "fiber_cable_core").resize((44, 44), Image.NEAREST)
    canvas.alpha_composite(core, (58, 58))
    d.rectangle([10, 65, 150, 95], outline=(20, 120, 160, 255))
    return canvas


def main():
    os.makedirs(OUT, exist_ok=True)
    rack_top = Image.open(os.path.join(TEX, "block", "rack_top.png")).convert("RGBA")
    entries = [
        ("server_rack", "Server Rack", iso_block(rack_top, populated_rack_front(), tall_tex("rack_side"),
                                                 tall_tex("rack_glass"), tall=2)),
        ("controller", "Network Controller", iso_block(tex("block", "controller_on"), tex("block", "controller_on"), tex("block", "controller_on"))),
        ("terminal", "Storage Terminal", iso_block(tex("block", "terminal_side"), tex("block", "terminal_front"), tex("block", "terminal_side"))),
        ("cooling_fan", "Cooling Fan", iso_block(tex("block", "fan_side"), tex("block", "fan_front"), tex("block", "fan_side"))),
        ("fiber_cable", "Fiber Optic Cable", cable_icon()),
        ("creative_power", "Creative Power Supply", iso_block(tex("block", "creative_power"), tex("block", "creative_power"), tex("block", "creative_power"))),
        ("hdd_drive", "HDD Drive", flat_item("hdd_drive")),
        ("ssd_drive", "SSD Drive", flat_item("ssd_drive")),
        ("nvme_drive", "NVMe Drive", flat_item("nvme_drive")),
        ("circuit_board", "Circuit Board", flat_item("circuit_board")),
    ]
    for key, _, img in entries:
        img.save(os.path.join(OUT, key + ".png"))
    big = iso_block(rack_top, populated_rack_front(), tall_tex("rack_side"), tall_tex("rack_glass"),
                    tall=2, size=640, s=200)
    big.crop((0, 0, 640, 620)).save(os.path.join(OUT, "server_rack_large.png"))

    cols, cell_w, cell_h = 5, 200, 210
    rows = (len(entries) + cols - 1) // cols
    gallery = Image.new("RGBA", (cols * cell_w, rows * cell_h + 50), (28, 33, 40, 255))
    d = ImageDraw.Draw(gallery)
    try:
        font = ImageFont.truetype("segoeuib.ttf", 18)
        title = ImageFont.truetype("segoeuib.ttf", 24)
    except OSError:
        font = title = ImageFont.load_default()
    d.rectangle([0, 0, gallery.width, 3], fill=(47, 212, 255, 255))
    d.text((16, 12), "Datacenter v0.2 — blocks & items", font=title, fill=(227, 232, 238, 255))
    for i, (key, label, img) in enumerate(entries):
        x, y = (i % cols) * cell_w, (i // cols) * cell_h + 50
        d.rounded_rectangle([x + 8, y + 4, x + cell_w - 8, y + cell_h - 8], 10, fill=(16, 20, 25, 255))
        gallery.alpha_composite(img, (x + (cell_w - SIZE) // 2, y + 8))
        tw = d.textlength(label, font=font)
        d.text((x + (cell_w - tw) / 2, y + SIZE + 14), label, font=font, fill=(200, 210, 220, 255))
    gallery.save(os.path.join(ROOT, "docs", "wiki", "images", "gallery.png"))
    print("rendered", len(entries), "icons")


if __name__ == "__main__":
    main()
