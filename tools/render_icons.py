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


def trophy_icon():
    """Uptime Award: a gold cup with handles on a dark base, drawn from the trophy's textures."""
    gold = tex("block", "uptime_award_gold").resize((SIZE, SIZE), Image.NEAREST)
    base = tex("block", "uptime_award_base").resize((SIZE, SIZE), Image.NEAREST)
    mask = Image.new("L", (SIZE, SIZE))
    d = ImageDraw.Draw(mask)
    u = SIZE / 16
    d.rectangle([4 * u, 1 * u, 12 * u, 8 * u], fill=255)
    d.pieslice([4 * u, 4 * u, 12 * u, 11 * u], 0, 180, fill=255)
    d.rectangle([7 * u, 10 * u, 9 * u, 13 * u], fill=255)
    for x in (2, 12):
        d.rectangle([x * u, 2.5 * u, (x + 2) * u, 6.5 * u], outline=255, width=int(u))
    img = Image.new("RGBA", (SIZE, SIZE))
    img.paste(gold, (0, 0), mask)
    bm = Image.new("L", (SIZE, SIZE))
    ImageDraw.Draw(bm).rectangle([3 * u, 13 * u, 13 * u, 15.5 * u], fill=255)
    img.paste(base, (0, 0), bm)
    return img


def tex(kind, name):
    img = Image.open(os.path.join(TEX, kind, name + ".png")).convert("RGBA")
    return img.crop((0, 0, img.width, img.width))  # first frame of animated textures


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


def iso_model(elements, size=SIZE, s=70):
    """Renders axis-aligned model boxes (block pixels, facing north) in the same view as iso_block.

    elements: list of (from, to, {"up"|"north"|"west": (texture, (u0, v0, u1, v1), glow)}).
    Visible faces: up, north (drawn on the left) and west (on the right).
    """
    canvas = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    cx, cy = size // 2, 6
    w, h = s * 0.866, s * 0.5

    def P(x, y, z):
        return (cx + (z - x) * w / 16, cy + 2 * h + s - (x + z) * h / 16 - y * s / 16)

    def draw(texture, uv, quad, shade_f):
        tw = texture.width / 16
        u0, v0, u1, v1 = uv
        crop = texture.crop((int(round(u0 * tw)), int(round(v0 * tw)), max(int(round(u1 * tw)), int(round(u0 * tw)) + 1),
                             max(int(round(v1 * tw)), int(round(v0 * tw)) + 1)))
        k = 8
        src = crop.resize((crop.width * k, crop.height * k), Image.NEAREST)
        if shade_f != 1:
            src = shade(src, shade_f)
        xs, ys = [q[0] for q in quad], [q[1] for q in quad]
        x0, y0 = int(min(xs)), int(min(ys))
        bw, bh = int(max(xs)) - x0 + 1, int(max(ys)) - y0 + 1
        coeffs = _perspective(quad, x0, y0, src.width, src.height)
        canvas.alpha_composite(src.transform((bw, bh), Image.PERSPECTIVE, coeffs, Image.NEAREST), (x0, y0))

    order = sorted(elements, key=lambda e: (-(e[0][0] + e[1][0] + e[0][2] + e[1][2]), e[0][1]))
    for (a, b, faces) in order:
        x0, y0, z0 = a
        x1, y1, z1 = b
        if "west" in faces:
            t, uv, glow = faces["west"]
            draw(t, uv, [P(x0, y1, z0), P(x0, y1, z1), P(x0, y0, z1), P(x0, y0, z0)], 1 if glow else 0.65)
        if "north" in faces:
            t, uv, glow = faces["north"]
            draw(t, uv, [P(x1, y1, z0), P(x0, y1, z0), P(x0, y0, z0), P(x1, y0, z0)], 1 if glow else 0.85)
        if "up" in faces:
            t, uv, glow = faces["up"]
            draw(t, uv, [P(x1, y1, z1), P(x0, y1, z1), P(x0, y1, z0), P(x1, y1, z0)], 1)
    return canvas


def terminal_icon(screen_name="terminal_screen"):
    bezel, screen, keys = tex("block", "terminal_bezel"), tex("block", screen_name), tex("block", "terminal_keyboard")
    boxes = [([2, 0, 2], [14, 0.75, 7]), ([4, 0, 9], [12, 0.5, 14]), ([7, 0.5, 11.5], [9, 5, 12.5]),
             ([1, 4, 10], [15, 14.5, 11.5])]
    elements = []
    for i, (a, b) in enumerate(boxes):
        f = {"west": (bezel, (a[2], 16 - b[1], b[2], 16 - a[1]), False),
             "north": (bezel, (16 - b[0], 16 - b[1], 16 - a[0], 16 - a[1]), False),
             "up": (bezel, (a[0], a[2], b[0], b[2]), False)}
        if i == 0:
            f["up"] = (keys, (0, 0, 16, 7), False)
        if i == 3:
            f["north"] = (screen, (0, 0, 16, 12), True)
        elements.append((a, b, f))
    return iso_model(elements, s=80)


def noc_icon():
    """NOC display with a fake dashboard drawn on the bezel (the real one is rendered live in game)."""
    front = tex("block", "noc_front").copy()
    d = ImageDraw.Draw(front)
    d.line([2, 4, 12, 4], fill=(47, 212, 255, 255))
    for i, (w, c) in enumerate([(9, (224, 194, 63)), (4, (47, 212, 255)), (7, (64, 255, 96)), (11, (176, 112, 255))]):
        d.line([2, 8 + i * 4, 2 + w, 8 + i * 4], fill=c + (255,))
    for i, h in enumerate([3, 5, 4, 7, 6, 9, 8, 10, 7, 9, 11, 10]):
        d.line([17 + i, 26 - h, 17 + i, 26], fill=(255, 154, 32, 255))
    side = tex("block", "noc_side")
    box = ([0, 1, 13], [16, 15, 16])
    faces = {"north": (front, (0, 0, 16, 16), True), "west": (side, (13, 1, 16, 15), False),
             "up": (side, (0, 13, 16, 16), False)}
    return iso_model([(box[0], box[1], faces)], s=80)


def bus_icon(front_name):
    """Import/export module seen with its plate against a (hidden) inventory, face toward the viewer."""
    body, plate, front = tex("block", "io_bus_body"), tex("block", "io_bus_plate"), tex("block", front_name)
    # model points north; show it rotated so the module face is the visible north side
    elements = [([2, 2, 15], [14, 14, 16], {"north": (plate, (0, 0, 16, 16), False), "west": (plate, (0, 0, 1, 16), False),
                                             "up": (plate, (0, 0, 16, 1), False)}),
                ([3, 3, 10], [13, 13, 15], {"north": (front, (0, 0, 16, 16), True), "west": (body, (0, 0, 16, 16), False),
                                             "up": (body, (0, 0, 16, 16), False)})]
    return iso_model(elements, s=90)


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
        ("controller", "Network Controller", iso_block(tex("block", "controller_top"), tex("block", "controller_front"),
                                                       tex("block", "controller_side"), tex("block", "controller_leds"))),
        ("terminal", "Storage Terminal", terminal_icon()),
        ("cooling_fan", "In-Row Cooling Unit", iso_block(tex("block", "cooler_top"), tex("block", "cooler_front"),
                                                         tex("block", "cooler_side"))),
        ("fiber_cable", "Fiber Optic Cable", flat_item("fiber_cable")),
        ("creative_power", "Creative UPS", iso_block(tex("block", "rack_top"), tex("block", "ups_front"),
                                                     tex("block", "ups_side"))),
        ("hdd_drive", "HDD Drive", flat_item("hdd_drive")),
        ("ssd_drive", "SSD Drive", flat_item("ssd_drive")),
        ("nvme_drive", "NVMe Drive", flat_item("nvme_drive")),
        ("circuit_board", "Circuit Board", flat_item("circuit_board")),
        ("noc_display", "NOC Display", noc_icon()),
        ("server_2u", "2U Server", flat_item("server_2u")),
        ("cpu_basic", "8-Core CPU", flat_item("cpu_basic")),
        ("cpu_pro", "16-Core CPU", flat_item("cpu_pro")),
        ("cpu_extreme", "64-Core CPU", flat_item("cpu_extreme")),
        ("ram_16gb", "16 GB RAM", flat_item("ram_16gb")),
        ("ram_64gb", "64 GB RAM", flat_item("ram_64gb")),
        ("ram_16gb_ecc", "16 GB ECC RAM", flat_item("ram_16gb_ecc")),
        ("ram_64gb_ecc", "64 GB ECC RAM", flat_item("ram_64gb_ecc")),
        ("gpu_basic", "GPU", flat_item("gpu_basic")),
        ("gpu_pro", "Pro GPU", flat_item("gpu_pro")),
        ("import_bus", "Import Module", bus_icon("import_bus_front")),
        ("export_bus", "Export Module", bus_icon("export_bus_front")),
        ("tape_library", "Tape Library", iso_block(tex("block", "rack_top"), tex("block", "tape_library_front"),
                                                   tex("block", "tape_library_side"))),
        ("lto_tape", "LTO Tape", flat_item("lto_tape")),
        ("storage_array", "Storage Array", iso_block(tex("block", "rack_top"), tex("block", "storage_array_front_full"),
                                                     tex("block", "storage_array_side"))),
        ("san_console", "SAN Console", iso_block(tex("block", "rack_top"), tex("block", "san_console_front"),
                                                 tex("block", "storage_array_side"))),
        ("machine_interface", "Machine Interface", iso_block(tex("block", "cooler_top"), tex("block", "machine_interface_front"),
                                                             tex("block", "machine_interface_side"))),
        ("access_port", "Access Port", iso_block(tex("block", "rack_top"), tex("block", "access_port_front"),
                                                 tex("block", "storage_array_side"))),
        ("level_emitter", "Level Emitter", iso_block(tex("block", "rack_top"), tex("block", "level_emitter_front_on"),
                                                     tex("block", "storage_array_side"))),
        ("stock_keeper", "Stock Keeper", iso_block(tex("block", "rack_top"), tex("block", "stock_keeper_front"),
                                                   tex("block", "storage_array_side"))),
        ("cloud_gateway", "Cloud Gateway", iso_block(tex("block", "rack_top"), tex("block", "cloud_gateway_front_on"),
                                                     tex("block", "storage_array_side"))),
        ("cloud_terminal", "Cloud Terminal", terminal_icon("cloud_terminal_screen")),
        ("cloud_link_card", "Cloud Link Card", flat_item("cloud_link_card")),
        ("wireless_terminal", "Wireless Terminal", flat_item("wireless_terminal")),
        ("manual", "Datacenter Manual", flat_item("manual")),
        ("containment_panel", "Containment Panel", iso_block(tex("block", "containment_panel"), tex("block", "containment_panel"),
                                                             tex("block", "containment_panel"))),
        ("billing_console", "Billing Console", iso_block(tex("block", "rack_top"), tex("block", "billing_console_front"),
                                                         tex("block", "storage_array_side"))),
        ("hardware_supplier", "Hardware Supplier", iso_block(tex("block", "rack_top"), tex("block", "hardware_supplier_front"),
                                                             tex("block", "storage_array_side"))),
        ("pattern_provider", "Pattern Provider", iso_block(tex("block", "pattern_provider_side"), tex("block", "pattern_provider_front"),
                                                           tex("block", "pattern_provider_side"))),
        ("processing_pattern", "Processing Pattern", flat_item("processing_pattern")),
        ("contract_enterprise", "Hosting Contract", flat_item("contract_enterprise")),
        ("exascale_mainframe", "Exascale Mainframe", iso_block(tex("block", "rack_top"), tex("block", "exascale_mainframe_front_on"),
                                                               tex("block", "storage_array_side"))),
        ("uptime_award", "Uptime Award", trophy_icon()),
        ("crypto_console", "Crypto Console", iso_block(tex("block", "rack_top"), tex("block", "crypto_console_front"),
                                                       tex("block", "storage_array_side"))),
        ("datacoin", "DataCoin", flat_item("datacoin")),
        ("wallet", "Wallet", flat_item("wallet")),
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
    d.text((16, 12), "Advanced Datacenter v0.8 — blocks & items", font=title, fill=(227, 232, 238, 255))
    for i, (key, label, img) in enumerate(entries):
        x, y = (i % cols) * cell_w, (i // cols) * cell_h + 50
        d.rounded_rectangle([x + 8, y + 4, x + cell_w - 8, y + cell_h - 8], 10, fill=(16, 20, 25, 255))
        gallery.alpha_composite(img, (x + (cell_w - SIZE) // 2, y + 8))
        tw = d.textlength(label, font=font)
        d.text((x + (cell_w - tw) / 2, y + SIZE + 14), label, font=font, fill=(200, 210, 220, 255))
    gallery.save(os.path.join(ROOT, "docs", "wiki", "images", "gallery.png"))
    print("rendered", len(entries), "icons")


def production_entries():
    """Machines, multiblock parts, power blocks, materials and chip-chain items (second gallery)."""
    import gen_production as gp
    top, side = tex("block", "machine_top"), tex("block", "machine_side")
    out = []
    out.append(("chiller", iso_block(tex("block", "cooler_top"), tex("block", "chiller_front_on"), tex("block", "cooler_side"))))
    out.append(("immersion_tank", iso_block(tex("block", "immersion_tank_top"), tex("block", "immersion_tank_front_on"),
                                            tex("block", "machine_side"))))
    out.append(("cooling_tower_controller", iso_block(tex("block", "tower_casing"), tex("block", "cooling_tower_front_on"),
                                                      tex("block", "tower_casing"))))
    out.append(("tower_fan", iso_block(tex("block", "tower_fan"), tex("block", "tower_casing"), tex("block", "tower_casing"))))
    for kind in gp.MACHINES + gp.MULTIBLOCKS + ["generator", "battery"]:
        block = {"generator": "combustion_generator", "battery": "battery_bank"}.get(kind, kind)
        if kind in gp.MULTIBLOCKS:
            block += "_controller"
        out.append((block, iso_block(top, tex("block", kind + "_front_on"), side)))
    for c in gp.CASINGS + [m + "_ore" for m in gp.ORE_METALS]:
        t = tex("block", c)
        out.append((c, iso_block(t, t, t)))
    flat = (["server_1u", "server_2u", "server_4u", "motherboard_single", "motherboard_dual", "os_compute", "os_storage",
             "os_hypervisor"] + ["raw_" + m for m in gp.ORE_METALS] + [m + "_ingot" for m in gp.INGOTS] + [m + "_plate" for m in ("steel", "aluminum")]
            + ["copper_wire", "gold_wire"] + gp.INTERMEDIATES[:6] + ["photomask_cpu", "exposed_wafer_cpu", "etched_wafer_cpu",
            "cpu_die", "cpu_package", "dram_chip", "nand_chip", "controller_chip", "gpu_core_pro"])
    for n in flat:
        out.append((n, flat_item(n)))
    return out


def production_gallery():
    import sys
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    entries = production_entries()
    for key, img in entries:
        img.save(os.path.join(OUT, key + ".png"))
    cols, cell = 8, 170
    rows = (len(entries) + cols - 1) // cols
    gallery = Image.new("RGBA", (cols * cell, rows * cell + 50), (28, 33, 40, 255))
    d = ImageDraw.Draw(gallery)
    try:
        title = ImageFont.truetype("segoeuib.ttf", 24)
    except OSError:
        title = ImageFont.load_default()
    d.rectangle([0, 0, gallery.width, 3], fill=(47, 212, 255, 255))
    d.text((16, 12), "Advanced Datacenter v0.6 — production chains", font=title, fill=(227, 232, 238, 255))
    for i, (key, img) in enumerate(entries):
        x, y = (i % cols) * cell, (i // cols) * cell + 50
        d.rounded_rectangle([x + 6, y + 4, x + cell - 6, y + cell - 6], 10, fill=(16, 20, 25, 255))
        gallery.alpha_composite(img.resize((150, 150), Image.LANCZOS), (x + 10, y + 8))
    gallery.save(os.path.join(ROOT, "docs", "wiki", "images", "gallery_production.png"))
    print("rendered", len(entries), "production icons")


if __name__ == "__main__":
    main()
    production_gallery()
