"""Discord teaser images: picks showcase screenshots and stamps the 'Advanced Datacenter' watermark on top.

Run from the project root after tools/showcase.sh:  python tools/make_teasers.py
Output: docs/teaser/*.png
"""
import os

from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
SHOTS = os.path.join(ROOT, "docs", "wiki", "images", "screenshots")
OUT = os.path.join(ROOT, "docs", "teaser")

TITLE = "ADVANCED DATACENTER"
AUTHOR = "by ZetrixPT"
SUB = "Minecraft 1.21.1 · NeoForge"
ACCENT = (47, 212, 255)

PICKS = [
    ("01_racks_night", "shot_front_night.png", "Server racks at night"),
    ("02_racks_day", "shot_front_day.png", "Real-world style server hall"),
    ("03_close_up", "shot_close_night.png", "Per-drive LEDs and glass doors"),
    ("04_hot_aisle", "shot_hot_aisle.png", "Hot aisle and in-row cooling"),
    ("05_noc", "shot_noc.png", "NOC wall display"),
    ("06_storage_arrays", "shot_array.png", "RAID storage arrays and tape library"),
    ("07_production", "shot_production.png", "GregTech-style production line"),
    ("08_multiblocks", "shot_multiblocks.png", "Arc furnace and lithography cleanroom"),
    ("09_san_console", "gui_san.png", "SAN console: volumes and LUN mapping"),
    ("10_server_gui", "gui_server.png", "Bare-metal servers: install the OS yourself"),
]


def font(name, size):
    try:
        return ImageFont.truetype(f"C:/Windows/Fonts/{name}", size)
    except OSError:
        return ImageFont.load_default()


def watermark(img, caption):
    img = img.convert("RGBA")
    w, h = img.size
    s = w / 1600  # scale everything to the image width
    band_h = int(118 * s)

    # dark gradient band on top so the text reads on any background
    band = Image.new("RGBA", (w, band_h), (0, 0, 0, 0))
    bd = ImageDraw.Draw(band)
    for y in range(band_h):
        a = int(200 * (1 - y / band_h) ** 1.3)
        bd.line([(0, y), (w, y)], fill=(8, 12, 18, a))
    img.alpha_composite(band, (0, 0))

    d = ImageDraw.Draw(img)
    x0, y0 = int(36 * s), int(22 * s)
    # logo: a tiny rack glyph
    lw, lh = int(30 * s), int(52 * s)
    d.rounded_rectangle([x0, y0, x0 + lw, y0 + lh], radius=int(4 * s), fill=(20, 22, 26, 255), outline=ACCENT + (255,), width=max(1, int(2 * s)))
    for i in range(5):
        yy = y0 + int((8 + i * 8) * s)
        d.rectangle([x0 + int(5 * s), yy, x0 + lw - int(5 * s), yy + int(4 * s)], fill=(44, 48, 54, 255))
        d.rectangle([x0 + lw - int(10 * s), yy + int(1 * s), x0 + lw - int(7 * s), yy + int(3 * s)],
                    fill=((64, 255, 96) if i % 2 == 0 else ACCENT) + (255,))

    tx = x0 + lw + int(18 * s)
    f_title = font("segoeuib.ttf", int(44 * s))
    f_author = font("segoeuisb.ttf", int(22 * s)) if os.path.exists("C:/Windows/Fonts/segoeuisb.ttf") else font("segoeuib.ttf", int(22 * s))
    f_sub = font("segoeui.ttf", int(18 * s))
    # soft shadow
    shadow = Image.new("RGBA", img.size, (0, 0, 0, 0))
    sd = ImageDraw.Draw(shadow)
    sd.text((tx + 2, y0 - int(6 * s) + 2), TITLE, font=f_title, fill=(0, 0, 0, 200))
    img.alpha_composite(shadow.filter(ImageFilter.GaussianBlur(3 * s)))
    d = ImageDraw.Draw(img)
    d.text((tx, y0 - int(6 * s)), TITLE, font=f_title, fill=(240, 245, 250, 255))
    tw = d.textlength(TITLE, font=f_title)
    d.rectangle([tx, y0 + int(48 * s), tx + tw, y0 + int(51 * s)], fill=ACCENT + (255,))
    d.text((tx, y0 + int(55 * s)), AUTHOR, font=f_author, fill=ACCENT + (255,))
    aw = d.textlength(AUTHOR, font=f_author)
    d.text((tx + aw + int(14 * s), y0 + int(58 * s)), SUB, font=f_sub, fill=(170, 182, 194, 255))

    # caption + small repeat of the mark bottom-right
    if caption:
        f_cap = font("segoeuib.ttf", int(24 * s))
        cw = d.textlength(caption, font=f_cap)
        pad = int(14 * s)
        bx1, by1 = w - int(30 * s), h - int(30 * s)
        bx0, by0 = bx1 - cw - 2 * pad, by1 - int(24 * s) - 2 * pad + int(4 * s)
        box = Image.new("RGBA", img.size, (0, 0, 0, 0))
        ImageDraw.Draw(box).rounded_rectangle([bx0, by0, bx1, by1], radius=int(10 * s), fill=(8, 12, 18, 175))
        img.alpha_composite(box)
        d = ImageDraw.Draw(img)
        d.rectangle([bx0, by0 + int(8 * s), bx0 + int(4 * s), by1 - int(8 * s)], fill=ACCENT + (255,))
        d.text((bx0 + pad + int(4 * s), by0 + pad - int(4 * s)), caption, font=f_cap, fill=(235, 240, 245, 255))

    # faint diagonal tiled mark so crops still carry the name
    tile = Image.new("RGBA", img.size, (0, 0, 0, 0))
    td = ImageDraw.Draw(tile)
    f_tile = font("segoeuib.ttf", int(26 * s))
    mark = "ADVANCED DATACENTER · ZetrixPT"
    mw = int(td.textlength(mark, font=f_tile))
    for row, y in enumerate(range(int(220 * s), h, int(260 * s))):
        for x in range(-mw + (row % 2) * mw // 2, w, mw + int(220 * s)):
            td.text((x, y), mark, font=f_tile, fill=(255, 255, 255, 16))
    tile = tile.rotate(18, resample=Image.BICUBIC, center=(w / 2, h / 2))
    img.alpha_composite(tile)
    return img.convert("RGB")


def main():
    os.makedirs(OUT, exist_ok=True)
    made = []
    for key, src, caption in PICKS:
        p = os.path.join(SHOTS, src)
        if not os.path.exists(p):
            continue
        out = os.path.join(OUT, f"advanced_datacenter_{key}.png")
        watermark(Image.open(p), caption).save(out, optimize=True)
        made.append(out)
    print("\n".join(made))


if __name__ == "__main__":
    main()
