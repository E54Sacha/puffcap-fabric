"""Draws Puffcap's textures: 16 colours of spore caps, spore lamps and Puffcap blocks, the stew's soup and the mod icon.

Run from the repo root:  python tools/textures.py
Each texture is a 16x16 character map; every letter is a colour. Coloured parts use a ramp computed from the dye's base
colour (D shadow, M base, L light, H highlight, g glow), so all 16 colours share one drawing.
"""
import colorsys
import math
import random
from pathlib import Path

from PIL import Image

ASSETS = Path(__file__).resolve().parent.parent / "src/main/resources/assets/puffcap"

# Base colours close to Minecraft's 16 dyes. Names match net.minecraft.world.item.DyeColor.
DYES = {
    "white": (232, 232, 228), "light_gray": (160, 160, 156), "gray": (92, 96, 100), "black": (36, 36, 44),
    "brown": (130, 84, 50), "red": (196, 40, 36), "orange": (236, 120, 24), "yellow": (246, 200, 40),
    "lime": (122, 200, 40), "green": (76, 120, 32), "cyan": (22, 150, 156), "light_blue": (60, 176, 222),
    "blue": (54, 64, 170), "purple": (130, 50, 176), "magenta": (196, 72, 190), "pink": (240, 140, 176),
}

FIXED = {
    "S": (244, 238, 214), "s": (206, 194, 160),  # spots
    "W": (230, 220, 198), "w": (186, 172, 146),  # stem
    "F": (46, 40, 36), "f": (74, 64, 56), "B": (22, 18, 20),  # lamp frame and dark background
    "X": (255, 255, 255),  # spore specks
    "m": (54, 44, 40), "n": (72, 60, 52), "t": (104, 92, 80),  # carpet: dark mycelium mat and its threads
    # stew soup (drawn over vanilla's bowl): red broth with cream mushroom bits
    "O": (205, 64, 52), "o": (172, 44, 38), "r": (226, 98, 82), "c": (237, 220, 190),
}


def shade(rgb, amount):
    """Lighten (amount > 0) or darken (amount < 0) a colour, keeping its hue."""
    h, l, s = colorsys.rgb_to_hls(*(c / 255 for c in rgb))
    l = l + amount * (1 - l) if amount > 0 else l + amount * l
    return tuple(round(c * 255) for c in colorsys.hls_to_rgb(h, min(1, max(0, l)), s))


def palette(base):
    pal = dict(FIXED, D=shade(base, -0.38), M=base, L=shade(base, 0.22), H=shade(base, 0.45), g=shade(base, 0.72))
    if sum(base) > 600:  # on a white cap, cream spots would vanish: use soft grey ones
        pal["S"], pal["s"] = (176, 172, 164), (140, 136, 128)
    return pal


def draw(rows, pal):
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), rows
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".":
                img.putpixel((x, y), pal[ch] + (255,))
    return img


# Puffball cap, puffing glowing spores.
CAP = [
    "......g...g.....", "..g.......g..g..", "....g.g.........", ".....DDDDDD.....",
    "...DDMMHHMMDD...", "..DMMLHHLMSSMD..", ".DMMLLLMMMSsMMD.", ".DMSSMLLMMMMLMD.",
    ".DMSsMMMMSSMMMD.", ".DMMMMMMMSsMMMD.", "..DDMMMMMMMMDD..", "....DDDDDDDD....",
    ".....wWWWWw.....", "....wWWWWWWw....", ".....wwwwww.....", "................",
]

# Only the soup: the stew's model draws it over minecraft:item/bowl, in the pixels vanilla stews use.
STEW_SOUP = [
    "................", "................", "................", "................",
    "................", "................", ".....rrOrrr.....", "...OOcOOOrcOO...",
    "...oOOOcOOOOO...", ".....oOOoOo.o...", "..........oo....", "................",
    "................", "................", "................", "................",
]


def lamp_rows():
    """Spore orb: a glowing orb with a bright core and spore specks, held by stem tendrils in a dark frame."""
    specks = {(5, 6), (9, 5), (10, 9), (6, 10), (8, 8)}
    tendrils = {(1, 1), (2, 1), (1, 2), (2, 2), (3, 3), (3, 2), (2, 3)}
    rows = []
    for y in range(16):
        row = ""
        for x in range(16):
            mx, my = min(x, 15 - x), min(y, 15 - y)  # mirror into the top-left corner
            d = math.hypot(x - 7.5, y - 7.5)
            if x in (0, 15) or y in (0, 15):
                row += "f" if (x in (0, 15)) != (y in (0, 15)) and max(mx, my) >= 5 else "F"
            elif (mx, my) in tendrils:
                row += "W" if mx == my else "w"
            elif (x, y) in specks and d < 4.2:
                row += "X"
            else:
                row += "g" if d <= 2.2 else "H" if d <= 3.9 else "L" if d <= 5.3 else "D" if d <= 6.2 else "B"
        rows.append(row)
    return rows


def block_rows():
    """Mottled cap surface with clusters of spots."""
    rnd = random.Random(7)
    grid = [[rnd.choice("MMMMLLD") for _ in range(16)] for _ in range(16)]
    for sx, sy in [(2, 2), (9, 1), (12, 7), (4, 9), (10, 12), (1, 13), (7, 6)]:
        for i, (dx, dy) in enumerate([(0, 0), (1, 0), (0, 1), (1, 1)]):
            grid[(sy + dy) % 16][(sx + dx) % 16] = "s" if i == 3 else "S"
    return ["".join(r) for r in grid]


def carpet_rows():
    """A dark mycelium mat with pale threads, dotted with small glowing spores (bright centre, coloured rim)."""
    rnd = random.Random(11)
    grid = [[rnd.choice("mmmmnnt") for _ in range(16)] for _ in range(16)]
    for x, y in [(2, 3), (10, 1), (13, 9), (6, 8), (1, 12), (9, 13), (14, 4), (4, 15)]:
        for dx, dy in [(-1, 0), (1, 0), (0, -1), (0, 1)]:
            grid[(y + dy) % 16][(x + dx) % 16] = "L"
        grid[y][x] = "g"
    return ["".join(r) for r in grid]


def main():
    items, blocks = ASSETS / "textures/item", ASSETS / "textures/block"
    items.mkdir(parents=True, exist_ok=True)
    blocks.mkdir(parents=True, exist_ok=True)
    lamp, block, carpet = lamp_rows(), block_rows(), carpet_rows()
    for name, base in DYES.items():
        pal = palette(base)
        draw(CAP, pal).save(items / f"{name}_spore_cap.png")
        draw(lamp, pal).save(blocks / f"{name}_spore_lamp.png")
        draw(block, pal).save(blocks / f"{name}_puffcap_block.png")
        draw(carpet, pal).save(blocks / f"{name}_spore_carpet.png")
    draw(STEW_SOUP, FIXED).save(items / "puffcap_stew.png")

    # Mod icon: a red cap, 7x bigger, on a dark-forest green square.
    icon = Image.new("RGBA", (128, 128), (31, 46, 28, 255))
    icon.alpha_composite(draw(CAP, palette(DYES["red"])).resize((112, 112), Image.NEAREST), (8, 8))
    icon.save(ASSETS / "icon.png")
    print(f"wrote {len(DYES) * 4 + 2} textures to {ASSETS}")


if __name__ == "__main__":
    main()
