#!/usr/bin/env python3
"""Generate Qodora Root Toolkit logo (original artwork, PIL, supersampled)."""
import math, os
from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
LOGO_DIR = os.path.join(ROOT, "logo")
OUT_DIR = os.path.expanduser("~/workspace/your_files/qodora-root-toolkit")
SS = 4  # supersampling factor

NAVY_TOP = (4, 10, 26)
NAVY_MID = (7, 27, 54)
NAVY_BOT = (4, 42, 58)
TEAL = (45, 226, 197)
CYAN = (56, 189, 248)
WHITE = (240, 249, 255)
MUTED = (148, 184, 205)


def lerp(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def gradient_bg(w, h):
    img = Image.new("RGB", (w, h))
    px = img.load()
    for y in range(h):
        t = y / max(h - 1, 1)
        c = lerp(NAVY_TOP, NAVY_MID, t * 2) if t < 0.5 else lerp(NAVY_MID, NAVY_BOT, (t - 0.5) * 2)
        for x in range(0, w, 4):
            cc = lerp(c, (6, 60, 72), (x / w) * 0.35)
            for dx in range(4):
                if x + dx < w:
                    px[x + dx, y] = cc
    return img.convert("RGBA")


def shield_points(cx, cy, w, h, n=140):
    """Smooth shield outline via parametric-ish sampling of bezier segments."""
    # Control polygon (relative), top edge slightly dipped, sides curve to bottom point.
    pts_rel = [
        (0.00, -0.50), (0.30, -0.42), (0.46, -0.38), (0.47, -0.10),
        (0.44, 0.16), (0.32, 0.36), (0.00, 0.52), (-0.32, 0.36),
        (-0.44, 0.16), (-0.47, -0.10), (-0.46, -0.38), (-0.30, -0.42),
    ]
    pts = [(cx + x * w, cy + y * h) for x, y in pts_rel]
    # Catmull-Rom smoothing (closed)
    out = []
    m = len(pts)
    for i in range(m):
        p0, p1, p2, p3 = pts[i - 1], pts[i], pts[(i + 1) % m], pts[(i + 2) % m]
        for j in range(n // m):
            t = j / (n // m)
            t2, t3 = t * t, t * t * t
            out.append(tuple(
                0.5 * ((2 * p1[k]) + (-p0[k] + p2[k]) * t +
                       (2 * p0[k] - 5 * p1[k] + 4 * p2[k] - p3[k]) * t2 +
                       (-p0[k] + 3 * p1[k] - 3 * p2[k] + p3[k]) * t3)
                for k in range(2)))
    return out


def draw_logo(size):
    """Draw icon at `size` px (already supersampled by caller scale)."""
    S = size
    img = gradient_bg(S, S)
    d = ImageDraw.Draw(img, "RGBA")
    u = S / 1024.0

    # subtle dot grid
    for gy in range(9):
        for gx in range(9):
            x, y = (110 + gx * 100) * u, (110 + gy * 100) * u
            r = 4.5 * u
            d.ellipse([x - r, y - r, x + r, y + r], fill=(120, 200, 220, 13))

    # radial glow behind shield
    glow = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)
    gd.ellipse([S * 0.16, S * 0.14, S * 0.84, S * 0.86], fill=(20, 184, 196, 90))
    img.alpha_composite(glow.filter(ImageFilter.GaussianBlur(70 * u)))
    d = ImageDraw.Draw(img, "RGBA")

    cx, cy = S / 2, S * 0.505
    # glow ring
    ring_r = 372 * u
    for width, alpha in [(26, 60), (13, 120)]:
        d.ellipse([cx - ring_r, cy - ring_r, cx + ring_r, cy + ring_r],
                  outline=TEAL + (alpha,), width=int(width * u))
    d.ellipse([cx - ring_r, cy - ring_r, cx + ring_r, cy + ring_r],
              outline=(140, 245, 225, 235), width=max(2, int(7 * u)))
    # ring accent arc (top-right, cyan)
    d.arc([cx - ring_r, cy - ring_r, cx + ring_r, cy + ring_r],
          start=-72, end=18, fill=CYAN + (255,), width=max(2, int(15 * u)))

    # shield fill + outline
    pts = shield_points(cx, cy, 560 * u, 640 * u)
    d.polygon(pts, fill=(8, 34, 62, 235))
    # inner top highlight
    inner = shield_points(cx, cy - 6 * u, 500 * u, 578 * u)
    d.line(inner + [inner[0]], fill=(90, 200, 225, 70), width=max(2, int(4 * u)), joint="curve")
    d.line(pts + [pts[0]], fill=TEAL + (255,), width=int(30 * u), joint="curve")
    d.line(pts + [pts[0]], fill=(190, 255, 242, 255), width=max(2, int(8 * u)), joint="curve")

    # terminal prompt ">_" — bold, readable at 48px
    # chevron
    ch = [(cx - 150 * u, cy - 118 * u), (cx - 28 * u, cy - 6 * u), (cx - 150 * u, cy + 106 * u)]
    d.line(ch, fill=CYAN + (255,), width=int(58 * u), joint="curve")
    for (x, y) in (ch[0], ch[2]):
        r = 29 * u
        d.ellipse([x - r, y - r, x + r, y + r], fill=CYAN + (255,))
    r = 29 * u
    d.ellipse([ch[1][0] - r, ch[1][1] - r, ch[1][0] + r, ch[1][1] + r], fill=CYAN + (255,))
    # underscore bar
    bx0, bx1, by = cx + 42 * u, cx + 182 * u, cy + 96 * u
    d.rounded_rectangle([bx0, by - 27 * u, bx1, by + 27 * u], radius=27 * u, fill=WHITE + (255,))

    # root-branch accent: stem + two nodes under prompt (small, inside shield)
    sx, sy = cx - 6 * u, cy + 168 * u
    d.line([(sx, sy), (sx, sy + 52 * u)], fill=TEAL + (255,), width=int(13 * u))
    d.line([(sx, sy + 52 * u), (sx - 52 * u, sy + 92 * u)], fill=TEAL + (255,), width=int(13 * u))
    d.line([(sx, sy + 52 * u), (sx + 52 * u, sy + 92 * u)], fill=TEAL + (255,), width=int(13 * u))
    for (x, y) in [(sx, sy), (sx - 58 * u, sy + 98 * u), (sx + 58 * u, sy + 98 * u)]:
        r = 17 * u
        d.ellipse([x - r, y - r, x + r, y + r], fill=TEAL + (255,))
        r2 = 7 * u
        d.ellipse([x - r2, y - r2, x + r2, y + r2], fill=(6, 30, 48, 255))
    return img


def font(name, size):
    for base in ("/usr/share/fonts/truetype/noto/", "/usr/share/fonts/truetype/dejavu/",
                 "/usr/share/fonts/truetype/liberation/"):
        p = os.path.join(base, name)
        if os.path.exists(p):
            return ImageFont.truetype(p, size)
    return ImageFont.load_default()


def draw_banner():
    W, H = 1280 * SS, 640 * SS
    img = gradient_bg(W, H)
    d = ImageDraw.Draw(img, "RGBA")
    u = SS
    for gy in range(6):
        for gx in range(13):
            x, y = (70 + gx * 100) * u, (70 + gy * 100) * u
            r = 4 * u
            d.ellipse([x - r, y - r, x + r, y + r], fill=(120, 200, 220, 11))
    logo = draw_logo(460 * SS).resize((460 * SS, 460 * SS), Image.LANCZOS)
    # rounded-corner mask for banner logo tile
    mask = Image.new("L", logo.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, logo.size[0], logo.size[1]],
                                           radius=92 * SS, fill=255)
    img.paste(logo, (78 * SS, 90 * SS), mask)
    d.rounded_rectangle([78 * SS, 90 * SS, (78 + 460) * SS, (90 + 460) * SS],
                        radius=92 * SS, outline=TEAL + (200,), width=5 * SS)
    tx = 610 * SS
    d.text((tx, 128 * SS), "Qodora", font=font("NotoSans-ExtraBold.ttf", 104 * SS), fill=WHITE)
    d.text((tx, 244 * SS), "Root Toolkit", font=font("NotoSans-ExtraBold.ttf", 104 * SS), fill=TEAL)
    d.rounded_rectangle([tx, 382 * SS, tx + 120 * SS, 392 * SS], radius=5 * SS, fill=CYAN)
    d.text((tx, 416 * SS), "Universal Android Root Utility",
           font=font("NotoSans-SemiBold.ttf", 44 * SS), fill=(205, 230, 242))
    d.text((tx, 486 * SS), "Developed by Shiboshree Roy",
           font=font("NotoSans-Regular.ttf", 38 * SS), fill=MUTED)
    return img.resize((1280, 640), Image.LANCZOS)


def main():
    os.makedirs(LOGO_DIR, exist_ok=True)
    os.makedirs(OUT_DIR, exist_ok=True)
    master = draw_logo(1024 * SS).resize((1024, 1024), Image.LANCZOS)
    master.save(os.path.join(LOGO_DIR, "qodora-root-toolkit-logo-1024.png"))
    master.resize((512, 512), Image.LANCZOS).save(
        os.path.join(OUT_DIR, "logo-preview-512.png"))
    master.resize((48, 48), Image.LANCZOS).save("/tmp/logo-48.png")
    # 48px shown enlarged (nearest) for honest small-size inspection
    master.resize((48, 48), Image.LANCZOS).resize((384, 384), Image.NEAREST).save("/tmp/logo-48-zoom.png")
    for density, px in [("mdpi", 48), ("hdpi", 72), ("xhdpi", 96),
                        ("xxhdpi", 144), ("xxxhdpi", 192)]:
        path = os.path.join(ROOT, "res", f"mipmap-{density}", "ic_launcher.png")
        master.resize((px, px), Image.LANCZOS).save(path)
        print("icon", density, px, path)
    banner = draw_banner()
    banner.save(os.path.join(LOGO_DIR, "banner-1280x640.png"))
    print("master/banner/preview done")


if __name__ == "__main__":
    main()
