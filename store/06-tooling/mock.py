#!/usr/bin/env python3
"""KiddoDose store-screenshot composer.

Builds marketing screenshots (device frame + headline) from real app captures.
"""
import os
from PIL import Image, ImageDraw, ImageFilter, ImageFont
import numpy as np

FONT = "/System/Library/Fonts/SFNS.ttf"

INK = (6, 42, 37)
INK_SOFT = (72, 96, 90)
TEAL = (14, 140, 127)
AMBER = (240, 166, 60)


def font(size, weight="Regular"):
    f = ImageFont.truetype(FONT, size)
    try:
        f.set_variation_by_name(weight)
    except Exception:
        pass
    return f


def vertical_gradient(size, top, bottom):
    w, h = size
    t = np.linspace(0, 1, h)[:, None]
    arr = np.zeros((h, w, 3), dtype=np.float32)
    for i in range(3):
        arr[:, :, i] = top[i] + (bottom[i] - top[i]) * t
    return Image.fromarray(arr.astype(np.uint8), "RGB").convert("RGBA")


def glow(size, center, radius, color, strength, falloff=2.0):
    """Radial glow layer (RGBA) with transparent outside."""
    w, h = size
    yy, xx = np.mgrid[0:h, 0:w]
    d = np.sqrt((xx - center[0]) ** 2 + (yy - center[1]) ** 2) / radius
    a = np.clip(1 - d, 0, 1) ** falloff * strength
    layer = np.zeros((h, w, 4), dtype=np.uint8)
    layer[:, :, 0] = color[0]
    layer[:, :, 1] = color[1]
    layer[:, :, 2] = color[2]
    layer[:, :, 3] = (a * 255).astype(np.uint8)
    return Image.fromarray(layer, "RGBA")


def rounded_mask(size, radius, ss=4):
    w, h = size
    m = Image.new("L", (w * ss, h * ss), 0)
    d = ImageDraw.Draw(m)
    d.rounded_rectangle([0, 0, w * ss - 1, h * ss - 1], radius=radius * ss, fill=255)
    return m.resize((w, h), Image.LANCZOS)


def drop_shadow(canvas_size, box, radius, blur, offset, alpha):
    layer = Image.new("L", canvas_size, 0)
    d = ImageDraw.Draw(layer)
    x0, y0, x1, y1 = box
    d.rounded_rectangle([x0, y0 + offset, x1, y1 + offset], radius=radius, fill=alpha)
    layer = layer.filter(ImageFilter.GaussianBlur(blur))
    shadow = Image.new("RGBA", canvas_size, (10, 40, 36, 0))
    shadow.putalpha(layer)
    return shadow


def text_width(draw, s, f):
    return draw.textlength(s, font=f)


def draw_tracked(draw, xy, s, f, fill, tracking):
    x, y = xy
    for ch in s:
        draw.text((x, y), ch, font=f, fill=fill)
        x += draw.textlength(ch, font=f) + tracking


def draw_paragraph(draw, xy, lines, f, fill, line_height, tracking=0):
    x, y = xy
    for line in lines:
        if tracking:
            draw_tracked(draw, (x, y), line, f, fill, tracking)
        else:
            draw.text((x, y), line, font=f, fill=fill)
        y += line_height
    return y


def paste_rounded(base, img, box, radius):
    """Paste img into box with rounded corners."""
    x0, y0, x1, y1 = box
    w, h = int(x1 - x0), int(y1 - y0)
    im = img.resize((w, h), Image.LANCZOS)
    mask = rounded_mask((w, h), radius)
    base.paste(im, (int(x0), int(y0)), mask)


def build(
    out_path,
    shot,
    canvas,
    headline,
    sub,
    badges=(),
    margin=None,
    headline_size=112,
    sub_size=42,
    device_width=None,
    device_top=None,
    device_kind="iphone",
    eyebrow="KIDDODOSE",
    dark_bg=False,
):
    W, H = canvas
    margin = margin or int(W * 0.078)

    if dark_bg:
        base = vertical_gradient((W, H), (11, 30, 27), (5, 18, 16))
        head_color, sub_color = (236, 250, 246), (150, 176, 169)
    else:
        base = vertical_gradient((W, H), (247, 252, 251), (226, 244, 239))
        head_color, sub_color = INK, INK_SOFT

    # ambient glows
    base = Image.alpha_composite(
        base,
        glow((W, H), (W * 0.92, H * 0.06), W * 0.85, TEAL, 0.16 if not dark_bg else 0.35),
    )
    base = Image.alpha_composite(
        base,
        glow((W, H), (W * 0.05, H * 0.62), W * 0.75, AMBER, 0.10 if not dark_bg else 0.14),
    )

    d = ImageDraw.Draw(base)

    # header text
    y = int(H * 0.055)
    f_eyebrow = font(int(headline_size * 0.27), "Semibold")
    draw_tracked(d, (margin, y), eyebrow, f_eyebrow,
                 TEAL if not dark_bg else (107, 217, 202), int(headline_size * 0.075))
    y += int(headline_size * 0.62)

    f_head = font(headline_size, "Bold")
    y = draw_paragraph(d, (margin - 4, y), headline, f_head, head_color,
                       int(headline_size * 1.12))
    y += int(headline_size * 0.30)

    f_sub = font(sub_size, "Regular")
    y = draw_paragraph(d, (margin, y), sub, f_sub, sub_color, int(sub_size * 1.38))

    # badges
    if badges:
        y += int(sub_size * 0.7)
        f_b = font(int(sub_size * 0.7), "Semibold")
        x = margin
        pad_x, pad_y = int(sub_size * 0.55), int(sub_size * 0.3)
        for b in badges:
            tw = d.textlength(b, font=f_b)
            h = pad_y * 2 + int(sub_size * 0.7) * 1.35
            box = [x, y, x + tw + pad_x * 2, y + h]
            if dark_bg:
                d.rounded_rectangle(box, radius=h // 2, fill=(25, 52, 47, 255),
                                    outline=(48, 82, 75, 255), width=2)
                tcol = (150, 220, 208)
            else:
                d.rounded_rectangle(box, radius=h // 2, fill=(255, 255, 255, 235),
                                    outline=(190, 219, 213, 255), width=2)
                tcol = INK_SOFT
            d.text((x + pad_x, y + pad_y - int(sub_size * 0.06)), b, font=f_b, fill=tcol)
            x += tw + pad_x * 2 + int(sub_size * 0.35)
        y += h

    # device
    shot_img = Image.open(shot).convert("RGB")
    sw, sh = shot_img.size
    dw = device_width or int(W * 0.79)
    dh = int(dw * sh / sw)
    top = device_top if device_top is not None else max(int(H * 0.34), y + int(H * 0.045))
    left = (W - dw) // 2

    radius = int(dw * 0.115) if device_kind != "ipad" else int(dw * 0.055)
    bezel = int(dw * 0.017) if device_kind != "ipad" else int(dw * 0.022)

    frame_box = [left, top, left + dw, top + dh]

    if dark_bg:
        base = Image.alpha_composite(
            base,
            glow((W, H), (left + dw / 2, top + dh * 0.22), dw * 0.95, (120, 230, 210), 0.13),
        )
        d = ImageDraw.Draw(base)
    base = Image.alpha_composite(
        base,
        drop_shadow((W, H), frame_box, radius, int(dw * 0.06), int(dh * 0.02), 90),
    )

    d = ImageDraw.Draw(base)
    frame_fill = (28, 45, 41, 255) if dark_bg else (12, 26, 24, 255)
    d.rounded_rectangle(frame_box, radius=radius, fill=frame_fill)
    # inner highlight edge
    d.rounded_rectangle(frame_box, radius=radius, outline=(255, 255, 255, 70 if dark_bg else 40), width=2)

    screen_box = [left + bezel, top + bezel, left + dw - bezel, top + dh - bezel]
    paste_rounded(base, shot_img, screen_box, radius - bezel)

    # dynamic island / punch hole
    d = ImageDraw.Draw(base)
    if device_kind == "iphone":
        iw = int(dw * 0.185)
        ih = int(iw * 0.30)
        ix = left + (dw - iw) // 2
        iy = top + bezel + int(dh * 0.012)
        d.rounded_rectangle([ix, iy, ix + iw, iy + ih], radius=ih // 2, fill=(8, 8, 9, 255))
    elif device_kind == "android":
        r = int(dw * 0.014)
        cx = left + dw // 2
        cy = top + bezel + int(dh * 0.019)
        d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=(6, 6, 6, 255))

    base.convert("RGB").save(out_path, quality=95)
    return out_path
