#!/usr/bin/env python3
"""Generates the KiddoDose icon (1024 master, Play 512, Android mipmaps) and Play feature graphic."""
import os
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

SS = 4  # supersample factor


def grad(size, c1, c2, diagonal=True):
    w, h = size
    if diagonal:
        yy, xx = np.mgrid[0:h, 0:w]
        t = (xx / w * 0.55 + yy / h * 0.45)
    else:
        t = np.linspace(0, 1, h)[:, None] * np.ones((1, w))
    arr = np.zeros((h, w, 3), dtype=np.float32)
    for i in range(3):
        arr[:, :, i] = c1[i] + (c2[i] - c1[i]) * t
    return Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8), "RGB").convert("RGBA")


def radial(size, center, radius, color, strength):
    w, h = size
    yy, xx = np.mgrid[0:h, 0:w]
    d = np.sqrt((xx - center[0]) ** 2 + (yy - center[1]) ** 2) / radius
    a = np.clip(1 - d, 0, 1) ** 2 * strength
    layer = np.zeros((h, w, 4), dtype=np.uint8)
    layer[:, :, 0], layer[:, :, 1], layer[:, :, 2] = color
    layer[:, :, 3] = (a * 255).astype(np.uint8)
    return Image.fromarray(layer, "RGBA")


def icon(size, transparent_bg=False, safe_scale=1.0):
    """Draw the KiddoDose mark at `size` px."""
    S = size * SS
    bg = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    if not transparent_bg:
        bg = grad((S, S), (23, 166, 152), (5, 96, 86))
        bg = Image.alpha_composite(bg, radial((S, S), (S * 0.22, S * 0.16), S * 0.9, (255, 255, 255), 0.16))
        bg = Image.alpha_composite(bg, radial((S, S), (S * 0.86, S * 0.92), S * 0.85, (2, 60, 54), 0.35))

    d = ImageDraw.Draw(bg)
    k = S / 1024.0 * safe_scale
    cx = S / 2

    def px(v):
        return v * k

    # bottle geometry (design coords out of 1024)
    body = [352, 436, 672, 818]        # l, t, r, b
    neck = [438, 372, 586, 440]
    cap = [400, 268, 624, 356]

    # soft shadow under the bottle
    sh = Image.new("L", (S, S), 0)
    ds = ImageDraw.Draw(sh)
    ds.rounded_rectangle([px(372), px(470), px(652), px(836)], radius=px(58), fill=85)
    sh = sh.filter(ImageFilter.GaussianBlur(px(26)))
    shadow = Image.new("RGBA", (S, S), (0, 40, 34, 0))
    shadow.putalpha(sh)
    off = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    off.paste(shadow, (int(px(8)), int(px(16))), shadow)
    bg = Image.alpha_composite(bg, off)

    d = ImageDraw.Draw(bg)
    # bottle body
    d.rounded_rectangle([px(body[0]), px(body[1]), px(body[2]), px(body[3])],
                        radius=px(64), fill=(255, 255, 255, 255))
    # neck + cap
    d.rounded_rectangle([px(neck[0]), px(neck[1]), px(neck[2]), px(neck[3])],
                        radius=px(16), fill=(255, 255, 255, 255))
    d.rounded_rectangle([px(cap[0]), px(cap[1]), px(cap[2]), px(cap[3])],
                        radius=px(38), fill=(255, 255, 255, 255))
    # label band
    d.rounded_rectangle([px(352), px(584), px(672), px(748)], radius=px(8), fill=(228, 246, 242, 255))
    for i, (yy, ww) in enumerate([(620, 210), (658, 160), (696, 120)]):
        d.rounded_rectangle([px(388), px(yy), px(388 + ww), px(yy + 20)],
                            radius=px(10), fill=(14, 140, 127, 120))

    # amber plus badge
    bx, by, br = px(702), px(752), px(136)
    d.ellipse([bx - br, by - br, bx + br, by + br], fill=(250, 176, 66, 255))
    # plus
    th = br * 0.34
    arm = br * 0.52
    d.rounded_rectangle([bx - arm, by - th / 2, bx + arm, by + th / 2], radius=th / 2,
                        fill=(255, 255, 255, 255))
    d.rounded_rectangle([bx - th / 2, by - arm, bx + th / 2, by + arm], radius=th / 2,
                        fill=(255, 255, 255, 255))

    return bg.resize((size, size), Image.LANCZOS)


def round_icon(size):
    im = icon(size)
    mask = Image.new("L", (size * 4, size * 4), 0)
    ImageDraw.Draw(mask).ellipse([0, 0, size * 4 - 1, size * 4 - 1], fill=255)
    mask = mask.resize((size, size), Image.LANCZOS)
    out = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    out.paste(im, (0, 0), mask)
    return out


def feature_graphic(path):
    W, H = 1024, 500
    img = grad((W, H), (18, 158, 145), (4, 88, 79))
    img = Image.alpha_composite(img, radial((W, H), (W * 0.16, H * 0.2), W * 0.7, (255, 255, 255), 0.14))
    img = Image.alpha_composite(img, radial((W, H), (W * 0.95, H * 1.0), W * 0.6, (0, 50, 45), 0.4))

    mark = icon(300, safe_scale=1.0)
    # rounded corners for the icon tile in the graphic
    mask = Image.new("L", (300, 300), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, 299, 299], radius=72, fill=255)
    img.paste(mark, (86, 100), mask)

    from PIL import ImageFont
    font_path = "/System/Library/Fonts/SFNS.ttf"

    def f(sz, weight):
        ft = ImageFont.truetype(font_path, sz)
        try:
            ft.set_variation_by_name(weight)
        except Exception:
            pass
        return ft

    d = ImageDraw.Draw(img)
    d.text((432, 150), "KiddoDose", font=f(88, "Bold"), fill=(255, 255, 255))
    d.text((436, 258), "Pediatric dosing for the ward", font=f(38, "Regular"), fill=(198, 240, 233))
    d.text((436, 320), "64 drugs  ·  ml + mg  ·  offline", font=f(32, "Medium"), fill=(150, 219, 209))
    img.convert("RGB").save(path, quality=95)


if __name__ == "__main__":
    out = "/tmp/kd/assets"
    os.makedirs(out, exist_ok=True)
    icon(1024).save(f"{out}/app_icon_1024.png")
    icon(512).save(f"{out}/play_icon_512.png")
    feature_graphic(f"{out}/play_feature_1024x500.png")

    # Android legacy mipmaps
    dens = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
    for name, sz in dens.items():
        os.makedirs(f"{out}/android/mipmap-{name}", exist_ok=True)
        icon(sz).save(f"{out}/android/mipmap-{name}/ic_launcher.png")
        round_icon(sz).save(f"{out}/android/mipmap-{name}/ic_launcher_round.png")
        # adaptive foreground: art inside a 108dp canvas, safe zone ~66dp
        fsz = int(sz * 108 / 48)
        fg = icon(fsz, transparent_bg=True, safe_scale=0.62)
        fg.save(f"{out}/android/mipmap-{name}/ic_launcher_foreground.png")

    # adaptive foreground for density buckets is above; also a 432px master
    icon(432, transparent_bg=True, safe_scale=0.62).save(f"{out}/android/ic_launcher_foreground_432.png")
    print("assets written to", out)
