#!/usr/bin/env python3
"""
Texture generator for Depths of Danger.

All art here is ORIGINAL and drawn pixel by pixel by code: no Mojang PNG is copied, edited or
redistributed (oxidized copper armor reuses the game's own copper textures at runtime, tinted
by data). What follows the game is the *style*:

  * 16x16 items and blocks, 64x32 equipment layers, 9x9 HUD icons, 18x18 effect icons;
  * short palettes ramped with light from the top left;
  * a 1 px outline in the material's darkest tone;
  * binary (cut-out) transparency.

Usage:  python3 tools/generate_textures.py      (requires Pillow)
Output: src/main/resources/assets/depthsofdanger/textures/... and icon.png
"""
from __future__ import annotations

import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/depthsofdanger"
TEX = ASSETS / "textures"
CLEAR = (0, 0, 0, 0)


def hexc(value: str, alpha: int = 255) -> tuple[int, int, int, int]:
    value = value.lstrip("#")
    return (int(value[0:2], 16), int(value[2:4], 16), int(value[4:6], 16), alpha)


def sprite(rows: list[str], palette: dict[str, str]) -> Image.Image:
    """Builds an image from an ASCII map ('.' = transparent)."""
    h, w = len(rows), max(len(r) for r in rows)
    im = Image.new("RGBA", (w, h), CLEAR)
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != "." and ch != " ":
                im.putpixel((x, y), hexc(palette[ch]))
    return im


def save(im: Image.Image, rel: str) -> None:
    path = TEX / rel
    path.parent.mkdir(parents=True, exist_ok=True)
    im.save(path)


# =========================================================================== items

GREEN_APPLE = [
    "................",
    "..........s.....",
    ".........s......",
    "......kksLLk....",
    "....kkGGsLlkk...",
    "...kGWHGGGGGGk..",
    "..kGHWHGGGGGGgk.",
    "..kGHHGGGGGGGgk.",
    "..kGHGGGGGGGggk.",
    "..kGGGGGGGGGggk.",
    "..kgGGGGGGGgggk.",
    "...kgGGGGGgggdk.",
    "...kdggggggddk..",
    "....kddgdgddk...",
    ".....kkk.kkk....",
    "................",
]
GREEN_APPLE_PAL = {"k": "#1b5e14", "G": "#3fc92e", "g": "#2c9f22", "d": "#1f7a17", "H": "#8af26e", "W": "#d8ffc4",
                   "s": "#6b4423", "L": "#58c43c", "l": "#2f8a22"}

FRIED_EGG = [
    "................",
    "................",
    ".....cccccc.....",
    "...ccWWWWWWcc...",
    "..cWWWWWWWWWWc..",
    ".cWWWWWWWWwWWWc.",
    ".cWWWWyyyyWWWWc.",
    ".cWWWyYYyyoWWWc.",
    ".cWWWyYyyyoWwWc.",
    "..cWWyyyyooWWWc.",
    "..cWwWoooWWWWc..",
    "...cWWWWWWWWWc..",
    "....ccWWwWWcc...",
    "......cccc......",
    "................",
    "................",
]
FRIED_EGG_PAL = {"c": "#c79a55", "W": "#fbf6ea", "w": "#e3d9c2", "y": "#f4b81c", "Y": "#ffe27a", "o": "#d78a10"}

BULLET = [
    "................",
    "................",
    "................",
    "...........kk...",
    "..........kCck..",
    ".........kCCck..",
    "........kbCck...",
    ".......kbBbk....",
    "......kbYBbk....",
    ".....kbYBbk.....",
    "....kbYBbk......",
    "...kbYBbk.......",
    "...kdBbk........",
    "....kdk.........",
    ".....k..........",
    "................",
]
BULLET_PAL = {"k": "#3a2a12", "C": "#d9824e", "c": "#a85a33", "B": "#d4a537", "b": "#a67c22", "Y": "#f6dc7a", "d": "#7a5a18"}

DEMOLITION_ORDERS = [
    "................",
    "..kkkkkkkkkkk...",
    "..kPPPPPPPPPpk..",
    "..kPgggPPPPPpk..",
    "..kPgdgPPPPPPk..",
    "..kPgggPPPPPpk..",
    "..kPPPPPPPPPPk..",
    "..kPlllllllPpk..",
    "..kPPPPPrPPrPk..",
    "..kPllllPrrPpk..",
    "..kPPPPPPrrPPk..",
    "..kPlllPrPPrpk..",
    "..kPPPPPPPPPpk..",
    "..kpPpPpPpPpk...",
    "...kkkkkkkkk....",
    "................",
]
DEMOLITION_PAL = {"k": "#6b5d3e", "P": "#f3ecd6", "p": "#d6caa8", "g": "#4caf3b", "d": "#1d3d16", "l": "#8b8370", "r": "#c62f24"}

SUN_HAT = [
    "................",
    "................",
    "................",
    "................",
    "......kkkk......",
    ".....kSSsSk.....",
    "....kSSSSsSk....",
    "....kSSsSSSk....",
    "....kSSSSSsk....",
    "....kRRRRRRk....",
    "..kkSSSsSSSSkk..",
    ".kSSsSSSSSsSSSk.",
    "kSSSSSsSSSSSSsSk",
    ".kkSSSSSSSSSskk.",
    "...kkkkkkkkkk...",
    "................",
]
SUN_HAT_PAL = {"k": "#8a6a22", "S": "#ecd27a", "s": "#c9a94a", "R": "#c23a2b"}

DUST_GOGGLES = [
    "................",
    "................",
    "................",
    "................",
    "...ccc....ccc...",
    "..cGGGc..cGGGc..",
    ".cGWGGGccGWGGGc.",
    "scGGLGGccGGLGGcs",
    "scGGGLGccGGGLGcs",
    "ssLGGGcssLGGGcss",
    "..cccc....cccc..",
    "................",
    "................",
    "................",
    "................",
    "................",
]
GOGGLES_PAL = {"c": "#b0683a", "G": "#86c9d6", "L": "#5aa3b3", "W": "#e9fbff", "s": "#4a3020"}

TURTLE_CHEST = [
    "................",
    "..kkk......kkk..",
    ".kGGGk....kGHGk.",
    ".kGHGGkkkkGGGGk.",
    ".kGGGGGGGGGGGgk.",
    "..kggGYYYYGGgk..",
    "...kGYyYYyYGk...",
    "...kGYYyyYYGk...",
    "...kGYyYYyYgk...",
    "...kGGYYYYGgk...",
    "...kgGGGGGggk...",
    "....kkkkkkkk....",
    "................",
    "................",
    "................",
    "................",
]
TURTLE_LEGS = [
    "................",
    "...kkkkkkkkkk...",
    "...kGHGGGGGGk...",
    "...kGYYyYYGgk...",
    "...kGGGkkGGgk...",
    "...kGGk..kGgk...",
    "...kGGk..kGgk...",
    "...kGHk..kGgk...",
    "...kGGk..kggk...",
    "...kGGk..kGgk...",
    "...kggk..kggk...",
    "...kkkk..kkkk...",
    "................",
    "................",
    "................",
    "................",
]
TURTLE_BOOTS = [
    "................",
    "................",
    "................",
    "................",
    "................",
    "...kkkk..kkkk...",
    "...kGHk..kGGk...",
    "...kGGk..kGgk...",
    "...kGGk..kGgk...",
    "..kGGGk..kGGgk..",
    "..kYYyk..kYYyk..",
    "..kkkkk..kkkkk..",
    "................",
    "................",
    "................",
    "................",
]
TURTLE_PAL = {"k": "#1e3d1a", "G": "#4c9a3c", "g": "#356f2b", "H": "#79c862", "Y": "#c9c46a", "y": "#9c9442"}

# Guns: muzzle to the top right, grip down-right of the receiver (held barrel-forward by models/item/gun.json).
REVOLVER = [
    "................",
    "...........kk...",
    "..........kLLk..",
    ".........kLLDk..",
    "........kLLDk...",
    ".......kLLDk....",
    "....kkkLLDk.....",
    "...kLLMMDDk.....",
    "..kLMMMMDDk.....",
    "..kLMMMMDk......",
    "..kkDMMDDk......",
    "...kkkDkWWk.....",
    "....kDkkWwWk....",
    ".....kk.kWwWk...",
    ".........kWWk...",
    "..........kk....",
]
REVOLVER_PAL = {"k": "#1c1c20", "L": "#a4a6ae", "D": "#5b5d66", "M": "#7b7d87", "W": "#6e4520", "w": "#a06a32"}

PISTOL = [
    "................",
    "...........kk...",
    "..........kHSk..",
    ".........kHSSSk.",
    "........kHSSSk..",
    ".......kHSSSk...",
    "......kHSSSk....",
    ".....kHSSSk.....",
    "....kHSSSSk.....",
    "...kSSSSSGk.....",
    "...kkSSkGGGk....",
    "....kSkkGGGGk...",
    ".....kk.kGGGGk..",
    "........kGGGGk..",
    ".........kGGk...",
    "..........kk....",
]
PISTOL_PAL = {"k": "#0e0e10", "S": "#3a3b41", "H": "#62646c", "G": "#24252a"}

ASSAULT_RIFLE = [
    "..............kk",
    ".............kHk",
    "............kHBk",
    "...........kHBk.",
    "..........kHBBk.",
    ".......kk.kHBk..",
    "......kHkkHBBk..",
    ".....kHBBHBRBk..",
    "....kHBBBBBBk...",
    "...kHBBkkMMBk...",
    "..kHBBk.kMMk....",
    ".kSSSk..kMMk....",
    "kSSSk....kMMk...",
    "kSSk......kk....",
    "kSk.............",
    "kk..............",
]
ASSAULT_PAL = {"k": "#0b0b0d", "B": "#2c2d32", "H": "#50525a", "R": "#e02a1e", "M": "#1d1e22", "S": "#3c3d43"}

SNIPER_RIFLE = [
    "..............kk",
    ".............kHk",
    "............kHk.",
    "...........kHk..",
    ".......kkk.kHk..",
    "......kssLkHk...",
    ".....kssskHBk...",
    "....kssskHBBk...",
    "...kHkkkHBBk....",
    "..kHBBBHBBBk....",
    ".kSSBBkBBMk.....",
    "kSSSkkk.kMk.....",
    "kSSk.....kk.....",
    "kSSk............",
    "kSk.............",
    "kk..............",
]
SNIPER_PAL = {"k": "#08080a", "B": "#2a2b30", "H": "#5a5c64", "s": "#1b1c20", "L": "#3dff63", "M": "#1f2024", "S": "#34353b"}


def items():
    for name, rows, pal in (
        ("green_apple", GREEN_APPLE, GREEN_APPLE_PAL),
        ("fried_egg", FRIED_EGG, FRIED_EGG_PAL),
        ("bullet", BULLET, BULLET_PAL),
        ("demolition_orders", DEMOLITION_ORDERS, DEMOLITION_PAL),
        ("sun_hat", SUN_HAT, SUN_HAT_PAL),
        ("dust_goggles", DUST_GOGGLES, GOGGLES_PAL),
        ("turtle_shell_chestplate", TURTLE_CHEST, TURTLE_PAL),
        ("turtle_shell_leggings", TURTLE_LEGS, TURTLE_PAL),
        ("turtle_shell_boots", TURTLE_BOOTS, TURTLE_PAL),
        ("revolver", REVOLVER, REVOLVER_PAL),
        ("pistol", PISTOL, PISTOL_PAL),
        ("assault_rifle", ASSAULT_RIFLE, ASSAULT_PAL),
        ("sniper_rifle", SNIPER_RIFLE, SNIPER_PAL),
    ):
        save(sprite(rows, pal), f"item/{name}.png")


# =========================================================================== gunpowder trail

def gunpowder_trail():
    rnd = random.Random(26)
    for lit in (False, True):
        pal = [hexc(c) for c in (("#141414", "#242424", "#363636", "#4d4d4d") if not lit else ("#8a2a06", "#d4500c", "#ff8c1a", "#ffe07a"))]
        dot = Image.new("RGBA", (16, 16), CLEAR)
        arm = Image.new("RGBA", (16, 16), CLEAR)
        for _ in range(120):
            x, y = int(rnd.gauss(7.5, 1.6)), int(rnd.gauss(7.5, 1.6))
            if 4 <= x <= 11 and 4 <= y <= 11:
                dot.putpixel((x, y), pal[rnd.randrange(4)])
        for y in range(0, 9):
            for x in range(6, 10):
                if rnd.random() < 0.85:
                    arm.putpixel((x + rnd.choice((-1, 0, 0, 1)), y), pal[rnd.randrange(4)])
        suffix = "_lit" if lit else ""
        save(dot, f"block/gunpowder_trail_dot{suffix}.png")
        save(arm, f"block/gunpowder_trail_arm{suffix}.png")


# =========================================================================== equipment layers (64x32)

def box_regions(u, v, w, h, d):
    """UV rectangles of a Minecraft box (top, bottom, right, front, left, back)."""
    return {
        "top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d),
        "right": (u, v + d, d, h), "front": (u + d, v + d, w, h),
        "left": (u + d + w, v + d, d, h), "back": (u + d + w + d, v + d, w, h),
    }


def fill(im, rect, func):
    x0, y0, w, h = rect
    for y in range(h):
        for x in range(w):
            c = func(x, y, w, h)
            if c:
                im.putpixel((x0 + x, y0 + y), c)


def turtle_layers():
    g = [hexc(c) for c in ("#1e3d1a", "#356f2b", "#4c9a3c", "#79c862")]
    yel = [hexc(c) for c in ("#7d7735", "#9c9442", "#c9c46a")]
    rnd = random.Random(7)

    def scutes(x, y, w, h):
        # hexagon-ish plates: darker seams every 4 px, offset per row of plates
        row = y // 4
        seam = (y % 4 == 0) or ((x + (2 if row % 2 else 0)) % 4 == 0)
        if seam:
            return g[0] if rnd.random() < 0.8 else g[1]
        return g[3] if (x % 4 == 1 and y % 4 == 1) else g[2] if rnd.random() < 0.8 else g[1]

    def plastron(x, y, w, h):
        if y % 3 == 0 or x == w // 2:
            return yel[0]
        return yel[2] if rnd.random() < 0.75 else yel[1]

    main = Image.new("RGBA", (64, 32), CLEAR)
    body = box_regions(16, 16, 8, 12, 4)
    fill(main, body["front"], plastron)
    for face in ("back", "right", "left", "top", "bottom"):
        fill(main, body[face], scutes)
    arm = box_regions(40, 16, 4, 12, 4)
    for face, rect in arm.items():
        fill(main, rect, lambda x, y, w, h: (scutes(x, y, w, h) if y < 6 or face in ("top",) else None))
    leg = box_regions(0, 16, 4, 12, 4)
    for face, rect in leg.items():
        # boots: the lower 5 rows of the legs
        fill(main, rect, lambda x, y, w, h, f=face: (g[1] if y == h - 1 else scutes(x, y, w, h)) if (y >= 7 or f in ("bottom",)) else None)
    save(main, "entity/equipment/humanoid/turtle_shell.png")

    legs = Image.new("RGBA", (64, 32), CLEAR)
    for face, rect in box_regions(16, 16, 8, 12, 4).items():
        fill(legs, rect, lambda x, y, w, h: (yel[1] if y in (7, 8) else scutes(x, y, w, h)) if y >= 7 or face == "bottom" else None)
    for face, rect in box_regions(0, 16, 4, 12, 4).items():
        fill(legs, rect, lambda x, y, w, h: scutes(x, y, w, h) if y < 9 or face == "top" else None)
    save(legs, "entity/equipment/humanoid_leggings/turtle_shell.png")


def head_layers():
    # Sun hat: straw crown with a red band, worn on the outer "hat" layer.
    straw = [hexc(c) for c in ("#8a6a22", "#c9a94a", "#ecd27a", "#f6e3a0")]
    red = hexc("#c23a2b")
    rnd = random.Random(3)
    hat = Image.new("RGBA", (64, 32), CLEAR)
    for face, rect in box_regions(32, 0, 8, 8, 8).items():
        def f(x, y, w, h, face=face):
            if face == "top":
                ring = max(abs(x - 3.5), abs(y - 3.5))
                return straw[1] if int(ring) % 2 else straw[2] if (x + y) % 4 else straw[3]
            if face == "bottom":
                return None
            if y < 3:
                return straw[1] if y == 1 else straw[2] if (x + y) % 3 else straw[3]
            if y == 3:
                return red
            if y == 4:
                return straw[0]
            return None
        fill(hat, rect, f)
    save(hat, "entity/equipment/humanoid/sun_hat.png")

    # Dust goggles: leather strap around the head at eye height, two lenses on the face.
    strap, rim = hexc("#4a3020"), hexc("#b0683a")
    glass, shine = hexc("#86c9d6"), hexc("#e9fbff")
    gog = Image.new("RGBA", (64, 32), CLEAR)
    for face, rect in box_regions(32, 0, 8, 8, 8).items():
        if face in ("top", "bottom"):
            continue

        def f(x, y, w, h, face=face):
            if face == "front":
                if 2 <= y <= 5:
                    lens = x in (1, 2) or x in (5, 6)
                    edge = y in (2, 5) or x in (0, 3, 4, 7)
                    if lens and not edge:
                        return shine if (x in (1, 5) and y == 3) else glass
                    return rim
                return None
            return strap if y in (3, 4) else None
        fill(gog, rect, f)
    save(gog, "entity/equipment/humanoid/dust_goggles.png")


def copper_patina():
    """Verdigris specks laid over the game's copper armor, denser at each oxidation stage."""
    teal = [hexc(c) for c in ("#2f7a66", "#3f9a80", "#57b597", "#7fd1b4")]
    for stage, coverage in ((1, 0.22), (2, 0.5), (3, 0.85)):
        rnd = random.Random(100 + stage)

        def speck(x, y, w, h):
            # blotchy: neighbours share a seed so the patina grows in patches
            patch = random.Random((x // 2) * 7919 + (y // 2) * 104729 + stage).random()
            if patch < coverage or rnd.random() < coverage * 0.25:
                return teal[min(3, int(rnd.random() * 4))]
            return None

        main = Image.new("RGBA", (64, 32), CLEAR)
        for u, v, w, h, d in ((0, 0, 8, 8, 8), (16, 16, 8, 12, 4), (40, 16, 4, 12, 4), (0, 16, 4, 12, 4)):
            for rect in box_regions(u, v, w, h, d).values():
                fill(main, rect, speck)
        save(main, f"entity/equipment/humanoid/copper_patina_{stage}.png")
        legs = Image.new("RGBA", (64, 32), CLEAR)
        for u, v, w, h, d in ((16, 16, 8, 12, 4), (0, 16, 4, 12, 4)):
            for rect in box_regions(u, v, w, h, d).values():
                fill(legs, rect, speck)
        save(legs, f"entity/equipment/humanoid_leggings/copper_patina_{stage}.png")


# =========================================================================== HUD (thirst droplets)

DROP = [
    "....K....",
    "...KBK...",
    "..KBLBK..",
    ".KBLWBBK.",
    "KBLWBBBBK",
    "KBLBBBBDK",
    "KBBBBBDDK",
    ".KBBBDDK.",
    "..KKKKK..",
]


def hud():
    def drop(fill_rows, palette, empty_fill=None):
        im = Image.new("RGBA", (9, 9), CLEAR)
        for y, row in enumerate(DROP):
            for x, ch in enumerate(row):
                if ch == ".":
                    continue
                if ch == "K":
                    if palette.get("K"):
                        im.putpixel((x, y), hexc(palette["K"]))
                    continue
                if y >= fill_rows:
                    im.putpixel((x, y), hexc(palette[ch]))
                elif empty_fill:
                    im.putpixel((x, y), hexc(empty_fill, 200))
        return im

    water = {"K": "#000000", "B": "#3c49ff", "L": "#7d8aff", "W": "#ffffff", "D": "#2433c8"}
    murky = {"K": "#000000", "B": "#8ea83a", "L": "#bccf6a", "W": "#eef2c8", "D": "#5f7a22"}
    save(drop(0, {"K": "#000000", "B": "#1c1c28", "L": "#1c1c28", "W": "#1c1c28", "D": "#1c1c28"}), "gui/sprites/hud/thirst_empty.png")
    no_outline = {k: v for k, v in water.items() if k != "K"}
    no_outline_murky = {k: v for k, v in murky.items() if k != "K"}
    save(drop(0, no_outline), "gui/sprites/hud/thirst_full.png")
    save(drop(5, no_outline), "gui/sprites/hud/thirst_half.png")
    save(drop(0, no_outline_murky), "gui/sprites/hud/thirst_full_heatstroke.png")
    save(drop(5, no_outline_murky), "gui/sprites/hud/thirst_half_heatstroke.png")
    # Hydration: yellow outline (full and right half).
    yellow = hexc("#e3d400")
    full = Image.new("RGBA", (9, 9), CLEAR)
    half = Image.new("RGBA", (9, 9), CLEAR)
    for y, row in enumerate(DROP):
        for x, ch in enumerate(row):
            if ch == "K":
                full.putpixel((x, y), yellow)
                if x >= 4:
                    half.putpixel((x, y), yellow)
    save(full, "gui/sprites/hud/thirst_hydration.png")
    save(half, "gui/sprites/hud/thirst_hydration_half.png")


# =========================================================================== effect icons (18x18)

HEATSTROKE_ICON = [
    "..................",
    "........y.........",
    "...y....y....y....",
    "....y..ooo..y.....",
    ".....ooOOOoo......",
    "....oOOYYYOOo.....",
    "....oOYYYYYOo.....",
    ".yyoOYYYYYYYOoyy..",
    "....oOYYYYYOo.....",
    "....oOOYYYOOo.....",
    ".....ooOOOoo..rr..",
    "....y..ooo..yrWWr.",
    "...y....y....rWRr.",
    "........y....rWRr.",
    ".............rWRr.",
    "............rRRRRr",
    "............rRRRRr",
    ".............rrrr.",
]
SANDBLIND_ICON = [
    "..................",
    "..s.......s....s..",
    ".....s.........s..",
    "...kkkkkkkkkkk....",
    "..kWWWWWWWWWWWk...",
    ".kWWWWbbbbWWWWWk..",
    "kWWWWbbBBbbWWWWWk.",
    "kWWWbbBkkBbbWWWWk.",
    "kWWWbbBkkBbbWWWWk.",
    ".kWWWbbBBbbWWWWk..",
    "..kWWWbbbbWWWWk...",
    "...kkkkkkkkkkkk...",
    ".s.....s......s...",
    "....s......s......",
    "..s....ss.....s...",
    ".......s..s.......",
    "...s.........s....",
    "..................",
]
CALM_ICON = [
    "..................",
    "...........zzz....",
    ".............z....",
    "............z.....",
    "...........zzz....",
    "..kkkkkkkk........",
    "..kMMMMMMk........",
    "..kWWWWWWk........",
    "..kWWWWWWk........",
    "..kWWWWWWkkk......",
    "..kWWWWWWk.k......",
    "..kWWWWWWk.k......",
    "..kWWWWWWkkk......",
    "..kWWWWWWk........",
    "..kWWWWWWk........",
    "..kkkkkkkk........",
    "..................",
    "..................",
]
ALLERGIES_ICON = [
    "..................",
    "...........aaa....",
    "..........a.a.a...",
    ".....yy...aa.aa...",
    "....yPPy...aaa....",
    "...yPPPPy.........",
    "...yPPOPPy........",
    "...yPOOOPy........",
    "....yPPPy.........",
    ".....yPy..........",
    "......G...........",
    "......G..GG.......",
    "...GG.G.G.........",
    ".....GGG..........",
    "......G...........",
    "......G...........",
    "......G...........",
    "..................",
]
EFFECT_PAL = {"y": "#ffb21f", "o": "#e0661a", "O": "#ff8f1f", "Y": "#ffe066", "r": "#5a1010", "R": "#e0302a",
              "W": "#ffffff", "s": "#d8b06a", "k": "#3a2a14", "b": "#c99a4a", "B": "#7a5a2a", "M": "#bcb4a6",
              "z": "#9db8ff", "a": "#e8f4ff", "P": "#ffd84a", "G": "#3a8a2a"}


def effects():
    for name, rows in (("heatstroke", HEATSTROKE_ICON), ("sandblind", SANDBLIND_ICON), ("calm", CALM_ICON), ("allergies", ALLERGIES_ICON)):
        save(sprite(rows, EFFECT_PAL), f"mob_effect/{name}.png")


# =========================================================================== particles and icon

def particles():
    shapes = [
        ["..........", "...ss.....", "..sSSs....", "...ss.....", ".........."],
        ["........", ".sSSs...", "..sSSss.", "........"],
        ["......", "..s...", ".sSs..", "..s...", "......"],
    ]
    for i, rows in enumerate(shapes):
        save(sprite(rows, {"s": "#c9a46a", "S": "#e8cf98"}), f"particle/sand_gust_{i}.png")


def icon():
    size = 128
    im = Image.new("RGBA", (size, size))
    for y in range(size):
        for x in range(size):
            t = y / size
            im.putpixel((x, y), (int(70 + 60 * t), int(18 + 10 * t), int(14 + 8 * t), 255))
    gun = sprite(REVOLVER, REVOLVER_PAL).resize((96, 96), Image.NEAREST)
    drop = sprite(DROP, {"K": "#000000", "B": "#3c49ff", "L": "#7d8aff", "W": "#ffffff", "D": "#2433c8"}).resize((36, 36), Image.NEAREST)
    im.alpha_composite(gun, (16, 18))
    im.alpha_composite(drop, (8, 84))
    ASSETS.mkdir(parents=True, exist_ok=True)
    im.save(ASSETS / "icon.png")


def preview(out: Path):
    """A zoomed contact sheet of every 16x16 item (for reviewing the art)."""
    files = sorted((TEX / "item").glob("*.png")) + sorted((TEX / "block").glob("*.png"))
    sheet = Image.new("RGBA", (len(files) * 136, 136), (60, 60, 70, 255))
    for i, f in enumerate(files):
        sheet.alpha_composite(Image.open(f).resize((128, 128), Image.NEAREST), (i * 136 + 4, 4))
    sheet.save(out)


def main():
    items()
    gunpowder_trail()
    turtle_layers()
    head_layers()
    copper_patina()
    hud()
    effects()
    particles()
    icon()
    print("Textures written to", TEX)


if __name__ == "__main__":
    import sys
    main()
    if len(sys.argv) > 1:
        preview(Path(sys.argv[1]))
