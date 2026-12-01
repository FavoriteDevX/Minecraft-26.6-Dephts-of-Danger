#!/usr/bin/env python3
"""
Builds the README images from the client test screenshots:
  docs/screenshots/*.jpg   (from build/run/clientGameTest/build/depths-of-danger-screenshots/*.png)
  docs/cover.png           (title card over a collage of gameplay shots)
  docs/thirst_bar.png      (zoom on the HUD: thirst droplets above the hunger bar)
  docs/textures.png        (every new item texture, enlarged)

Usage:  python3 tools/make_docs.py   (requires Pillow; run ./gradlew runClientGameTest first)
"""
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = Path(__file__).resolve().parent.parent
SHOTS = ROOT / "build/run/clientGameTest/build/depths-of-danger-screenshots"
DOCS = ROOT / "docs"
TEX = ROOT / "src/main/resources/assets/depthsofdanger/textures"
FONT = "/usr/share/fonts/opentype/inter/Inter-ExtraBold.otf"
FONT_TEXT = "/usr/share/fonts/opentype/inter/Inter-Bold.otf"


def font(path, size):
    try:
        return ImageFont.truetype(path, size)
    except OSError:
        return ImageFont.load_default()


def screenshots():
    out = DOCS / "screenshots"
    out.mkdir(parents=True, exist_ok=True)
    for png in sorted(SHOTS.glob("*.png")):
        Image.open(png).convert("RGB").save(out / (png.stem + ".jpg"), quality=88, optimize=True)


def cover():
    names = ["04_sandstorm", "11_phantom_bomber", "16_assault_rifle", "19_trapped_vault", "06_heatstroke_mirage", "09_gunpowder_fuse"]
    shots = [Image.open(SHOTS / f"{n}.png").convert("RGB") for n in names if (SHOTS / f"{n}.png").exists()]
    width, height = 1600, 900
    canvas = Image.new("RGB", (width, height), (20, 10, 8))
    cols, rows = 3, 2
    tw, th = width // cols, height // rows
    for i, shot in enumerate(shots[: cols * rows]):
        # Keep the upper 78% of each shot (no HUD), then scale it to cover the whole tile.
        view = shot.crop((0, 0, shot.width, int(shot.height * 0.78)))
        scale = max(tw / view.width, th / view.height)
        tile = view.resize((int(view.width * scale) + 1, int(view.height * scale) + 1))
        left, top = (tile.width - tw) // 2, (tile.height - th) // 2
        canvas.paste(tile.crop((left, top, left + tw, top + th)), ((i % cols) * tw, (i // cols) * th))
    canvas = canvas.filter(ImageFilter.GaussianBlur(1.2))
    shade = Image.new("RGBA", (width, height))
    draw = ImageDraw.Draw(shade)
    for y in range(height):
        a = int(150 + 70 * abs((y - height * 0.5) / (height * 0.5)) ** 0.7)
        draw.line([(0, y), (width, y)], fill=(25, 8, 4, min(235, a)))
    canvas = Image.alpha_composite(canvas.convert("RGBA"), shade)
    draw = ImageDraw.Draw(canvas)
    big, mid, small = font(FONT, 128), font(FONT_TEXT, 46), font(FONT_TEXT, 30)

    def centered(text, y, f, fill):
        w = draw.textlength(text, font=f)
        draw.text(((width - w) / 2 + 5, y + 5), text, font=f, fill=(0, 0, 0, 200))
        draw.text(((width - w) / 2, y), text, font=f, fill=fill)

    centered("MINECRAFT 26.6", 250, mid, (230, 200, 160, 255))
    centered("DEPTHS OF DANGER", 320, big, (255, 214, 120, 255))
    centered("The Survival & Challenge Update", 485, mid, (255, 255, 255, 255))
    centered("Thirst  •  Heatstroke  •  Sandstorms  •  Traps  •  Guns  •  Tamed Creepers", 580, small, (230, 230, 230, 255))
    icons = ["revolver", "green_apple", "dust_goggles", "bullet", "sun_hat", "sniper_rifle"]
    x = (width - len(icons) * 96) // 2
    for i, name in enumerate(icons):
        icon = Image.open(TEX / f"item/{name}.png").resize((80, 80), Image.NEAREST)
        canvas.alpha_composite(icon, (x + i * 96 + 8, 660))
    canvas.convert("RGB").save(DOCS / "cover.png", optimize=True)


def thirst_zoom():
    path = SHOTS / "03_thirst_bar.png"
    if not path.exists():
        return
    shot = Image.open(path).convert("RGB")
    w, h = shot.size
    # Right half of the status bars, just above the hotbar.
    box = (w // 2, h - int(h * 0.20), w // 2 + int(w * 0.30), h)
    crop = shot.crop(box)
    crop.resize((crop.width * 2, crop.height * 2), Image.NEAREST).save(DOCS / "thirst_bar.png")


def textures():
    files = sorted((TEX / "item").glob("*.png"))
    cell = 112
    sheet = Image.new("RGBA", (len(files) * cell, cell + 34), (34, 34, 40, 255))
    draw = ImageDraw.Draw(sheet)
    f = font(FONT_TEXT, 13)
    for i, file in enumerate(files):
        sheet.alpha_composite(Image.open(file).resize((96, 96), Image.NEAREST), (i * cell + 8, 8))
        label = file.stem.replace("_", " ")
        w = draw.textlength(label, font=f)
        draw.text((i * cell + (cell - w) / 2, cell + 6), label, font=f, fill=(220, 220, 220, 255))
    sheet.save(DOCS / "textures.png", optimize=True)


if __name__ == "__main__":
    DOCS.mkdir(exist_ok=True)
    screenshots()
    cover()
    thirst_zoom()
    textures()
    print("docs written to", DOCS)
