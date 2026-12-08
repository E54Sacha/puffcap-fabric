"""Draws Puffcap's textures: 16 colours of spore caps, Puffcap blocks, lamps, carpets, lanterns and bombs, the mob,
the stew's soup and the mod icon.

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


def lantern_block_rows():
    """The lantern's block texture: small areas the 3D model picks from (see template_spore_lantern*.json).
    Pod side u0-6 v0-7, pod top u6-12 v0-6, stem side u12-14 v0-2, stem end u14-16 v0-2, fibre u12-13 v2-5."""
    grid = [["."] * 16 for _ in range(16)]

    def put(u, v, rows):
        for dy, row in enumerate(rows):
            for dx, ch in enumerate(row):
                grid[v + dy][u + dx] = ch

    put(0, 0, ["DMLLMD", "MLHHLM", "LHggHL", "LHgXHL", "LHggHL", "MLHHLM", "DMLLMD"])  # glowing pod, bright core
    put(6, 0, ["DMMMMD", "MLLLLM", "MLHHLM", "MLHHLM", "MLLLLM", "DMMMMD"])
    put(12, 0, ["Ww", "ww"])
    put(14, 0, ["WW", "Ww"])
    put(12, 2, ["w", "W", "w"])
    return ["".join(r) for r in grid]


# The swaying hanging lantern (SporeLanternModel.java): name -> (texture u, v, width, height, depth). Texture 32x32.
LANTERN_BOXES = {"pod": (0, 0, 6, 7, 6), "stem": (0, 16, 2, 2, 2), "fibre": (8, 16, 1, 3, 1), "tip": (16, 16, 2, 1, 2)}
POD_SIDE = ["DMLLMD", "MLHHLM", "LHggHL", "LHgXHL", "LHggHL", "MLHHLM", "DMLLMD"]
POD_END = ["DMMMMD", "MLLLLM", "MLHHLM", "MLHHLM", "MLLLLM", "DMMMMD"]


def lantern_entity_texture(pal):
    """Same drawing as the block texture, unfolded box by box for the swaying model."""
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))

    def fill(rect, pick):
        x0, y0, w, h = rect
        for y in range(h):
            for x in range(w):
                img.putpixel((x0 + x, y0 + y), pal[pick(x, y)] + (255,))

    pod = box_faces(*LANTERN_BOXES["pod"])
    for name in ("side_left", "front", "side_right", "back"):
        fill(pod[name], lambda x, y: POD_SIDE[y][x])
    for name in ("top", "bottom"):
        fill(pod[name], lambda x, y: POD_END[y][x])
    for box in ("stem", "fibre", "tip"):
        for rect in box_faces(*LANTERN_BOXES[box]).values():
            fill(rect, lambda x, y: "W" if (x + y) % 2 else "w")
    return img


# The lantern in the inventory: the pod hanging from its fibre.
LANTERN_ITEM = [
    ".......w........", ".......W........", ".......w........", "......wWw.......",
    "......WWW.......", ".....DMMMD......", "....DLHHHLD.....", "....MHgggHM.....",
    "....LHgXgHL.....", "....LHgggHL.....", "....MHgggHM.....", "....DLHHHLD.....",
    ".....DMMMD......", "......DwD.......", "................", "................",
]

# Spore Bomb: a puffball tied at the top, already leaking a few spores.
SPORE_BOMB = [
    "........g.......", "......g...g.....", ".......WWg......", "......wWWw......",
    ".......ww.......", ".....DDMMDD.....", "...DDMLHHLMDD...", "..DMLHHLLMSSMD..",
    "..DMLHLMMMSsMD..", ".DMMLLMMMMMMMMD.", ".DMSSMMMMMMLMMD.", ".DMSsMMMMMMMMMD.",
    "..DMMMMMMSSMMD..", "..DDMMMMMSsMDD..", "....DDDDDDDD....", "................",
]


# --- The Puffcap mob -------------------------------------------------------------------------------------------
# Boxes of the model (same numbers as PuffcapModel.java): name -> (texture u, v, width, height, depth).
MOB_BOXES = {"cap_bottom": (0, 0, 12, 4, 12), "cap_top": (0, 16, 8, 2, 8), "stem": (32, 16, 6, 6, 6)}

MOB_FIXED = {"e": (58, 36, 30), "p": (242, 150, 160), "m": (196, 104, 104)}  # eyelids, blush, mouth

# The stem's front: sleepy closed eyes, pink cheeks, a tiny mouth. Shadow from the cap on the top row.
FACE = ["wwwwww", "WWWWWW", "WeWWeW", "pWWWWp", "WWmmWW", "WWWWWW"]

SPAWN_EGG = [
    "................", "......DDDD......", ".....DMMMMD.....", "....DMLLMMMD....",
    "....DMLSMMMD....", "...DMLMMMSMMD...", "...DMMMMMMMMD...", "...DMSMMMMSMD...",
    "...DMMMMMMMMD...", "...DMMMSMMMMD...", "...DMMMMMMSMD...", "....DMMMMMMD....",
    "....DwWWWWwD....", ".....DWWWWD.....", "......DDDD......", "................",
]


def box_faces(u, v, w, h, d):
    """Where each face of a box sits on the texture (Minecraft's unfolded-box layout): name -> (x, y, width, height)."""
    return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d),
            "side_left": (u, v + d, d, h), "front": (u + d, v + d, w, h),
            "side_right": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h)}


def mob_texture(pal):
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    rnd = random.Random(5)

    def fill(rect, pick):
        x0, y0, w, h = rect
        for y in range(h):
            for x in range(w):
                img.putpixel((x0 + x, y0 + y), pal[pick(x, y, w, h)] + (255,))

    def cap_surface(x, y, w, h):
        return rnd.choice("MMMMMML")

    def cap_side(x, y, w, h):
        return "D" if y == h - 1 else cap_surface(x, y, w, h)

    def spots(rect, count, size=2):
        """Stamp a few cream spots (size×size, shaded corner) at random places on a face."""
        x0, y0, w, h = rect
        for _ in range(count):
            sx, sy = rnd.randrange(0, max(1, w - size + 1)), rnd.randrange(0, max(1, h - size + 1))
            for dy in range(min(size, h)):
                for dx in range(size):
                    img.putpixel((x0 + sx + dx, y0 + sy + dy), pal["s" if (dx, dy) == (size - 1, size - 1) else "S"] + (255,))

    lower, top, stem = (box_faces(*MOB_BOXES[k]) for k in ("cap_bottom", "cap_top", "stem"))
    for name in ("side_left", "front", "side_right", "back"):
        fill(lower[name], cap_side)
        fill(top[name], lambda x, y, w, h: cap_surface(x, y, w, h) if y else rnd.choice("LH"))
        x0, y0, w, h = lower[name]
        spots((x0, y0, w, h - 1), 2)   # keep the dark bottom edge clean
    fill(lower["top"], cap_surface)
    spots(lower["top"], 7)
    fill(top["top"], lambda x, y, w, h: "H" if 2 <= x <= 3 and 2 <= y <= 3 else cap_surface(x, y, w, h))
    spots(top["top"], 2)
    # Underside of the cap: gills, lines running out from the middle.
    fill(lower["bottom"], lambda x, y, w, h: "w" if (x + y) % 3 == 0 or (x - y) % 3 == 0 else "W")
    for name in ("side_left", "side_right", "back"):
        fill(stem[name], lambda x, y, w, h: "w" if y in (0, h - 1) else "W")
    fill(stem["front"], lambda x, y, w, h: FACE[y][x])
    fill(stem["bottom"], lambda x, y, w, h: "w")
    fill(stem["top"], lambda x, y, w, h: "w")
    return img


def write_bbmodel(texture_png, path):
    """A Blockbench project of the same model, to open, tweak and render in Blockbench."""
    import base64
    import io
    import json
    import uuid

    # Blockbench measures y upwards from the ground and mirrors x; Java boxes (PuffcapModel) converted here.
    cubes = {  # name -> (Java x1, y1, z1 in absolute pixels, size w, h, d, texture u, v)
        "stem": (-3, 18, -3, 6, 6, 6, 32, 16),
        "cap_bottom": (-6, 14, -6, 12, 4, 12, 0, 0),
        "cap_top": (-4, 12, -4, 8, 2, 8, 0, 16),
    }
    elements, ids = [], {}
    for name, (x, y, z, w, h, d, u, v) in cubes.items():
        ids[name] = str(uuid.uuid5(uuid.NAMESPACE_URL, "puffcap/" + name))
        elements.append({
            "name": name, "box_uv": True, "rescale": False, "locked": False, "render_order": "default",
            "from": [-(x + w), 24 - (y + h), z], "to": [-x, 24 - y, z + d], "autouv": 0, "color": 0,
            "origin": [0, 0, 0], "uv_offset": [u, v], "type": "cube", "uuid": ids[name],
            "faces": {
                "north": {"uv": [u + d, v + d, u + d + w, v + d + h], "texture": 0},
                "east": {"uv": [u, v + d, u + d, v + d + h], "texture": 0},
                "south": {"uv": [u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h], "texture": 0},
                "west": {"uv": [u + d + w, v + d, u + 2 * d + w, v + d + h], "texture": 0},
                "up": {"uv": [u + d + w, v + d, u + d, v], "texture": 0},
                "down": {"uv": [u + d + 2 * w, v, u + d + w, v + d], "texture": 0},
            },
        })
    buf = io.BytesIO()
    texture_png.save(buf, "PNG")
    model = {
        "meta": {"format_version": "4.10", "model_format": "modded_entity", "box_uv": True},
        "name": "puffcap", "model_identifier": "puffcap", "modded_entity_version": "Fabric 1.17+",
        "visible_box": [1, 1, 0], "resolution": {"width": 64, "height": 32},
        "elements": elements,
        "outliner": [{
            "name": "body", "origin": [0, 0, 0], "uuid": str(uuid.uuid5(uuid.NAMESPACE_URL, "puffcap/body")), "export": True,
            "isOpen": True, "visibility": True,
            "children": [ids["stem"], {
                "name": "cap", "origin": [0, 6, 0], "uuid": str(uuid.uuid5(uuid.NAMESPACE_URL, "puffcap/cap")),
                "export": True, "isOpen": True, "visibility": True, "children": [ids["cap_bottom"], ids["cap_top"]],
            }],
        }],
        "textures": [{
            "path": "", "name": "red.png", "folder": "", "namespace": "", "id": "0", "width": 64, "height": 32,
            "uv_width": 64, "uv_height": 32, "particle": False, "render_mode": "default", "visible": True,
            "uuid": str(uuid.uuid5(uuid.NAMESPACE_URL, "puffcap/texture")),
            "source": "data:image/png;base64," + base64.b64encode(buf.getvalue()).decode(),
        }],
    }
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(model, indent=1), encoding="utf-8")


def main():
    items, blocks = ASSETS / "textures/item", ASSETS / "textures/block"
    items.mkdir(parents=True, exist_ok=True)
    blocks.mkdir(parents=True, exist_ok=True)
    lamp, block, carpet, lantern = lamp_rows(), block_rows(), carpet_rows(), lantern_block_rows()
    for name, base in DYES.items():
        pal = palette(base)
        draw(CAP, pal).save(items / f"{name}_spore_cap.png")
        draw(lamp, pal).save(blocks / f"{name}_spore_lamp.png")
        draw(block, pal).save(blocks / f"{name}_puffcap_block.png")
        draw(carpet, pal).save(blocks / f"{name}_spore_carpet.png")
        draw(lantern, pal).save(blocks / f"{name}_spore_lantern.png")
        draw(LANTERN_ITEM, pal).save(items / f"{name}_spore_lantern.png")
        draw(SPORE_BOMB, pal).save(items / f"{name}_spore_bomb.png")
    draw(STEW_SOUP, FIXED).save(items / "puffcap_stew.png")

    # The mob: one texture per colour, the spawn egg (red), and the Blockbench project (with the red texture).
    entity = ASSETS / "textures/entity/puffcap"
    entity.mkdir(parents=True, exist_ok=True)
    swaying = ASSETS / "textures/entity/spore_lantern"
    swaying.mkdir(parents=True, exist_ok=True)
    for name, base in DYES.items():
        mob_texture(dict(palette(base), **MOB_FIXED)).save(entity / f"{name}.png")
        lantern_entity_texture(palette(base)).save(swaying / f"{name}.png")
    draw(SPAWN_EGG, palette(DYES["red"])).save(items / "puffcap_spawn_egg.png")
    write_bbmodel(mob_texture(dict(palette(DYES["red"]), **MOB_FIXED)), ASSETS.parents[4] / "models/puffcap.bbmodel")

    # Mod icon: a red cap, 7x bigger, on a dark-forest green square.
    icon = Image.new("RGBA", (128, 128), (31, 46, 28, 255))
    icon.alpha_composite(draw(CAP, palette(DYES["red"])).resize((112, 112), Image.NEAREST), (8, 8))
    icon.save(ASSETS / "icon.png")
    print(f"wrote {len(DYES) * 9 + 3} textures to {ASSETS}, and models/puffcap.bbmodel")


if __name__ == "__main__":
    main()
