"""Renders the 15 s vertical ad for the Meta test, frame by frame.

Deterministic: every frame is a pure function of its time, drawn with PIL and
piped into ffmpeg. Usage (from the repo root):

    python -I marketing/meta-ads/video.py es            ->  out/basta_ad_es_hook1.mp4
    python -I marketing/meta-ads/video.py es --hook 3   ->  out/basta_ad_es_hook3.mp4 (see HOOKS)
"""
import math
import os
import random
import subprocess
import sys

from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
OUT_DIR = os.path.join(ROOT, "marketing", "meta-ads", "out")
SPRITES = os.path.join(ROOT, "app", "src", "main", "res", "drawable-nodpi")
W, H, FPS, DURATION = 1080, 1920, 30, 15.0

NAVY = (26, 26, 46)
INK = (18, 18, 28)
RED = (220, 38, 38)
WHITE = (255, 255, 255)
ORANGE = (255, 166, 77)
MUTED = (190, 190, 210)

FONT_BOLD = "C:/Windows/Fonts/segoeuib.ttf"
FONT_REG = "C:/Windows/Fonts/segoeui.ttf"

COPY = {
    "es": {
        "hook": "Solo iba a mirar\nun mensaje…",
        "kick": "Basta! te saca\nde los Reels. Solo.",
        "pill": "Reel bloqueado · 12 hoy",
        "grow": "Cada día sin scroll,\ntu mascota crece",
        "days": "días",
        "day": "día",
        "apps": "Instagram · YouTube Shorts · TikTok",
        "tag": "Bloquea Reels y Shorts",
        "promise": "Gratis · Sin anuncios · Sin datos",
        "cta": "Disponible en Google Play",
        "math_big": "15 días",
        "math_small": "al año en Reels, con 1 hora al día",
        "math_payoff": "Basta! te los devuelve.",
        "collect": "Colecciona 5 especies.\nNuevas en 2027.",
    },
}
COPY["mx"] = dict(COPY["es"])
COPY["en"] = {
    "hook": "I only opened it\nto reply to a message…",
    "kick": "Basta! kicks you out\nof Reels. Instantly.",
    "pill": "Reel blocked · 12 today",
    "grow": "Every day without scrolling,\nyour mascot grows",
    "days": "days",
    "day": "day",
    "apps": "Instagram · YouTube Shorts · TikTok",
    "tag": "Block Reels and Shorts",
    "promise": "Free · No ads · No data",
    "cta": "Get it on Google Play",
    "math_big": "15 days",
    "math_small": "a year on Reels, at 1 hour a day",
    "math_payoff": "Basta! gives them back.",
    "collect": "Collect 5 species.\nNew ones in 2027.",
    # No English screenshot of the app yet: show the species row instead.
    "no_screen": True,
}

# Alternative first captions (see plan.md, "Alternative video hooks").
# "{n}" counts down 3, 2, 1 to the moment Basta! fires Back at 3.4 s.
HOOKS = {
    "es": [
        "Solo iba a mirar\nun mensaje…",
        "1 hora al día\n= 15 días al año",
        "¿Cuánto llevas aquí?",
        "Instagram sin Reels.\nPor fin.",
        "Este Reel se cierra\nsolo en {n}…",
    ],
    "en": [
        "I only opened it\nto reply to a message…",
        "1 hour a day\n= 15 days a year",
        "How long have\nyou been here?",
        "Instagram without Reels.\nFinally.",
        "This Reel closes\nitself in {n}…",
    ],
}
HOOKS["mx"] = HOOKS["es"]


def font(path, size, _cache={}):
    key = (path, size)
    if key not in _cache:
        _cache[key] = ImageFont.truetype(path, size)
    return _cache[key]


def clamp(x, lo=0.0, hi=1.0):
    return max(lo, min(hi, x))


def ease_out(x):
    x = clamp(x)
    return 1 - (1 - x) ** 3


def ease_in_out(x):
    x = clamp(x)
    return 4 * x ** 3 if x < 0.5 else 1 - (-2 * x + 2) ** 3 / 2


def pop(x):
    """0 → overshoot → 1, for scale-in animations."""
    x = clamp(x)
    c1, c3 = 1.70158, 2.70158
    return 1 + c3 * (x - 1) ** 3 + c1 * (x - 1) ** 2


def load(name):
    return Image.open(os.path.join(SPRITES, name + ".webp")).convert("RGBA")


SPRITE = {lvl: load(f"mascot_clasica_{lvl}") for lvl in ("egg", "cracking", "hatchling", "adult")}
ICON = Image.open(os.path.join(ROOT, "docs", "store-icon-512.png")).convert("RGBA")
SCREEN = Image.open(os.path.join(ROOT, "marketing", "raw", "11_bestiario_5de5.png")).convert("RGB")


def paste_center(canvas, img, cx, cy, scale=1.0, alpha=1.0):
    if scale <= 0.01 or alpha <= 0.01:
        return
    w, h = max(1, int(img.width * scale)), max(1, int(img.height * scale))
    im = img.resize((w, h), Image.LANCZOS)
    if alpha < 1:
        a = im.getchannel("A").point(lambda v: int(v * alpha))
        im.putalpha(a)
    canvas.alpha_composite(im, (int(cx - w / 2), int(cy - h / 2)))


def caption(canvas, text, cy, alpha=1.0, size=78, color=WHITE):
    """Centered multi-line caption on a dark rounded plate (readable muted)."""
    if alpha <= 0.01:
        return
    f = font(FONT_BOLD, size)
    lines = text.split("\n")
    d = ImageDraw.Draw(canvas)
    widths = [d.textlength(l, font=f) for l in lines]
    lh = int(size * 1.22)
    bw, bh = int(max(widths)) + 90, lh * len(lines) + 60
    layer = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    ld = ImageDraw.Draw(layer)
    x0, y0 = (W - bw) // 2, int(cy - bh / 2)
    ld.rounded_rectangle((x0, y0, x0 + bw, y0 + bh), radius=36, fill=(10, 10, 18, int(200 * alpha)))
    for i, l in enumerate(lines):
        ld.text((W / 2, y0 + 30 + i * lh + lh / 2), l, font=f, anchor="mm",
                fill=color + (int(255 * alpha),))
    canvas.alpha_composite(layer)


# ---------------------------------------------------------------- feed (0–3.4 s)

def feed_card(i):
    """A fake short-video card: saturated gradient + soft blobs, seeded by index."""
    rnd = random.Random(i * 7919)
    hues = [(255, 94, 98), (255, 153, 102), (86, 204, 242), (47, 128, 237), (155, 81, 224),
            (39, 174, 96), (242, 201, 76), (235, 87, 87), (111, 207, 151)]
    a, b = rnd.sample(hues, 2)
    card = Image.new("RGB", (W, H))
    px = ImageDraw.Draw(card)
    for y in range(0, H, 8):
        k = y / H
        px.rectangle((0, y, W, y + 8), fill=tuple(int(a[j] * (1 - k) + b[j] * k) for j in range(3)))
    blobs = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    bd = ImageDraw.Draw(blobs)
    for _ in range(5):
        r = rnd.randint(140, 360)
        x, y = rnd.randint(0, W), rnd.randint(200, H - 300)
        bd.ellipse((x - r, y - r, x + r, y + r), fill=(255, 255, 255, rnd.randint(40, 90)))
    blobs = blobs.filter(ImageFilter.GaussianBlur(60))
    card = card.convert("RGBA")
    card.alpha_composite(blobs)
    # Reels-like chrome: side action column and caption bars.
    cd = ImageDraw.Draw(card)
    for k in range(4):
        cy = 1080 + k * 150
        cd.ellipse((960, cy, 1040, cy + 80), fill=(255, 255, 255, 230))
    cd.rounded_rectangle((60, 1560, 520, 1600), radius=20, fill=(255, 255, 255, 220))
    cd.rounded_rectangle((60, 1630, 760, 1660), radius=15, fill=(255, 255, 255, 160))
    return card


CARDS = [feed_card(i) for i in range(10)]


def feed_offset(t):
    """Swipe every 0.45 s with an ease, like a thumb flicking through Reels."""
    step = 0.45
    n = int(t / step)
    return (n + ease_in_out((t - n * step) / 0.22)) * H


def draw_feed(canvas, t, dx=0):
    off = feed_offset(t)
    first = int(off // H)
    for k in range(2):
        idx = first + k
        y = int(idx * H - off)
        canvas.alpha_composite(CARDS[idx % len(CARDS)], (int(dx), y))


def timer_pill(canvas, t, alpha):
    minutes = 38 + int(t * 1.6)
    seconds = int((t * 97) % 60)
    f = font(FONT_BOLD, 54)
    layer = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    d.rounded_rectangle((340, 300, 740, 400), radius=50, fill=(0, 0, 0, int(170 * alpha)))
    d.text((W / 2, 350), f"{minutes:02d}:{seconds:02d}", font=f, anchor="mm", fill=(255, 255, 255, int(255 * alpha)))
    canvas.alpha_composite(layer)


# ---------------------------------------------------------------- scenes

def scene_feed(canvas, t, c):
    draw_feed(canvas, t)
    timer_pill(canvas, t, 1.0)
    ImageDraw.Draw(canvas).text((60, 330), "Reels", font=font(FONT_BOLD, 64), anchor="lm", fill=WHITE)
    n = 3 - int(clamp((t - 0.4) / 1.0, 0, 2.99))
    caption(canvas, c["hook"].replace("{n}", str(n)), 640, alpha=ease_out((t - 0.2) / 0.4))


def scene_kick(canvas, t, c):
    """3.4–6.0 s: Basta! fires Back — the Reel slides away, the block pill drops in."""
    lt = t - 3.4
    canvas.paste(NAVY + (255,), (0, 0, W, H))
    slide = ease_in_out(lt / 0.35) * W * 1.05
    if slide < W:
        draw_feed(canvas, 3.4, dx=slide)
    # Red "!" flash behind everything once the feed is gone.
    flash = clamp((lt - 0.25) / 0.2) * (1 - clamp((lt - 0.9) / 0.6))
    if flash > 0:
        glow = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
        ImageDraw.Draw(glow).ellipse((W / 2 - 420, 780 - 420, W / 2 + 420, 780 + 420),
                                     fill=RED + (int(150 * flash),))
        canvas.alpha_composite(glow.filter(ImageFilter.GaussianBlur(90)))
    paste_center(canvas, ICON, W / 2, 780, scale=0.8 * pop((lt - 0.3) / 0.45))
    # Block pill (mirrors the in-app BlockBubble): mascot + today's count.
    py = -160 + 460 * ease_out((lt - 0.7) / 0.4)
    pill = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(pill)
    d.rounded_rectangle((150, py, 930, py + 140), radius=70, fill=(40, 40, 62, 245))
    pill.alpha_composite(SPRITE["adult"].resize((120, 120), Image.LANCZOS), (175, int(py + 10)))
    d.text((320, py + 70), c["pill"], font=font(FONT_BOLD, 48), anchor="lm", fill=WHITE)
    canvas.alpha_composite(pill)
    caption(canvas, c["kick"], 1110, alpha=ease_out((lt - 0.9) / 0.4))


def ring(canvas, cx, cy, r, frac, width=26):
    layer = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    box = (cx - r, cy - r, cx + r, cy + r)
    d.arc(box, 0, 360, fill=(255, 255, 255, 40), width=width)
    if frac > 0:
        d.arc(box, -90, -90 + 360 * frac, fill=ORANGE + (255,), width=width)
    canvas.alpha_composite(layer)


def scene_grow(canvas, t, c):
    """6.0–10.0 s: day counter 0→21, the mascot evolves at 3 / 8 / 21."""
    lt = t - 6.0
    canvas.paste(NAVY + (255,), (0, 0, W, H))
    day = int(round(21 * ease_in_out(lt / 3.2)))
    cx, cy = W / 2, 830
    ring(canvas, cx, cy, 280, day / 21)
    level = "egg" if day < 3 else "cracking" if day < 8 else "hatchling" if day < 21 else "adult"
    since = {"egg": 0, "cracking": 3, "hatchling": 8, "adult": 21}[level]
    # Time at which the counter reached this level's first day, for the pop.
    reach = 0.0
    for k in range(400):
        if int(round(21 * ease_in_out(k / 400 * 3.2 / 3.2))) >= since:
            reach = k / 400 * 3.2
            break
    s = 0.9 * (pop((lt - reach) / 0.35) if since else 1.0)
    paste_center(canvas, SPRITE[level], cx, cy, scale=s)
    d = ImageDraw.Draw(canvas)
    d.text((W / 2 - 20, 1185), str(day), font=font(FONT_BOLD, 150), anchor="rm", fill=WHITE)
    d.text((W / 2 + 10, 1205), c["day"] if day == 1 else c["days"], font=font(FONT_BOLD, 70), anchor="lm", fill=MUTED)
    caption(canvas, c["grow"], 405, alpha=ease_out(lt / 0.4))


def phone(canvas, img, cx, top, width):
    h = int(img.height * width / img.width)
    shot = img.resize((width, h), Image.LANCZOS).convert("RGBA")
    mask = Image.new("L", shot.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, width, h), radius=56, fill=255)
    frame = Image.new("RGBA", (width + 28, h + 28), (0, 0, 0, 0))
    ImageDraw.Draw(frame).rounded_rectangle((0, 0, width + 27, h + 27), radius=70, fill=(8, 8, 12, 255))
    frame.paste(shot, (14, 14), mask)
    canvas.alpha_composite(frame, (int(cx - frame.width / 2), int(top)))


def scene_app(canvas, t, c):
    """10.0–12.6 s: the real Bestiary screen slides up inside a phone."""
    lt = t - 10.0
    canvas.paste(NAVY + (255,), (0, 0, W, H))
    if c.get("no_screen"):
        for k, (name, x, s) in enumerate((("tortuga", 125, 0.40), ("dragon", 330, 0.44), ("clasica", 540, 0.50),
                                          ("lobo", 750, 0.44), ("buho", 955, 0.40))):
            paste_center(canvas, load(f"mascot_{name}_adult"), x, 860, scale=s * pop((lt - 0.12 * k) / 0.4))
    else:
        top = 1920 - 1420 * ease_out(lt / 0.6)
        phone(canvas, SCREEN, W / 2, top, 700)
    caption(canvas, c["apps"], 340, alpha=ease_out((lt - 0.3) / 0.4), size=56)


def scene_end(canvas, t, c):
    """12.6–15 s: end card."""
    lt = t - 12.6
    canvas.paste(INK + (255,), (0, 0, W, H))
    paste_center(canvas, ICON, W / 2, 520, scale=0.62 * pop(lt / 0.45))
    d = ImageDraw.Draw(canvas)
    a = int(255 * ease_out((lt - 0.25) / 0.35))
    layer = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    ld = ImageDraw.Draw(layer)
    ld.text((W / 2, 860), "Basta!", font=font(FONT_BOLD, 150), anchor="mm", fill=WHITE + (a,))
    ld.text((W / 2, 985), c["tag"], font=font(FONT_BOLD, 64), anchor="mm", fill=ORANGE + (a,))
    ld.text((W / 2, 1075), c["promise"], font=font(FONT_REG, 50), anchor="mm", fill=MUTED + (a,))
    b = int(255 * ease_out((lt - 0.6) / 0.35))
    ld.rounded_rectangle((210, 1140, 870, 1250), radius=60, fill=WHITE + (b,))
    ld.text((W / 2, 1195), c["cta"], font=font(FONT_BOLD, 50), anchor="mm", fill=INK + (b,))
    canvas.alpha_composite(layer)


def frame(t, c):
    canvas = Image.new("RGBA", (W, H), NAVY + (255,))
    if t < 3.4:
        scene_feed(canvas, t, c)
    elif t < 6.0:
        scene_kick(canvas, t, c)
    elif t < 10.0:
        scene_grow(canvas, t, c)
    elif t < 12.6:
        scene_app(canvas, t, c)
    else:
        scene_end(canvas, t, c)
    return canvas.convert("RGB")


def static_math(c):
    """Image ad: the time-math angle."""
    canvas = Image.new("RGBA", (W, H), INK + (255,))
    d = ImageDraw.Draw(canvas)
    d.text((W / 2, 520), c["math_big"], font=font(FONT_BOLD, 230), anchor="mm", fill=ORANGE)
    d.text((W / 2, 690), c["math_small"], font=font(FONT_BOLD, 58), anchor="mm", fill=WHITE)
    paste_center(canvas, SPRITE["adult"], W / 2, 960, scale=0.62)
    d.text((W / 2, 1170), c["math_payoff"], font=font(FONT_BOLD, 64), anchor="mm", fill=WHITE)
    return canvas.convert("RGB")


def static_collection(c):
    """Image ad: the collection angle, with the 2027 species teaser."""
    canvas = Image.new("RGBA", (W, H), NAVY + (255,))
    caption(canvas, c["collect"], 400)
    for name, x, s in (("tortuga", 125, 0.40), ("dragon", 330, 0.44), ("clasica", 540, 0.50),
                       ("lobo", 750, 0.44), ("buho", 955, 0.40)):
        paste_center(canvas, load(f"mascot_{name}_adult"), x, 860, scale=s)
    ImageDraw.Draw(canvas).text((W / 2, 1120), c["promise"], font=font(FONT_REG, 50), anchor="mm", fill=MUTED)
    return canvas.convert("RGB")


def statics(c, market):
    """Four 9:16 image ads: two video key frames and two dedicated layouts."""
    shots = {
        "kick": frame(5.9, c),
        "grow": frame(9.95, c),
        "math": static_math(c),
        "collection": static_collection(c),
    }
    for name, im in shots.items():
        im.save(os.path.join(OUT_DIR, f"basta_static_{market}_{name}.png"))


def main():
    market = sys.argv[1] if len(sys.argv) > 1 else "es"
    c = dict(COPY[market])
    hook = 1
    if "--hook" in sys.argv:
        hook = int(sys.argv[sys.argv.index("--hook") + 1])
        c["hook"] = HOOKS[market][hook - 1]
    os.makedirs(OUT_DIR, exist_ok=True)
    if "--statics" in sys.argv:
        statics(c, market)
        return
    if "--stills" in sys.argv:
        for t in (1.5, 4.6, 8.0, 11.5, 14.0):
            frame(t, c).save(os.path.join(OUT_DIR, f"still_{market}_{t:04.1f}.png"))
        return
    out = os.path.join(OUT_DIR, f"basta_ad_{market}_hook{hook}.mp4")
    ff = subprocess.Popen(
        ["ffmpeg", "-y", "-loglevel", "error", "-f", "rawvideo", "-pix_fmt", "rgb24",
         "-s", f"{W}x{H}", "-r", str(FPS), "-i", "-", "-c:v", "libx264", "-preset", "medium",
         "-crf", "20", "-pix_fmt", "yuv420p", "-movflags", "+faststart", out],
        stdin=subprocess.PIPE)
    for i in range(int(DURATION * FPS)):
        ff.stdin.write(frame(i / FPS, c).tobytes())
    ff.stdin.close()
    ff.wait()
    print(out)


if __name__ == "__main__":
    main()
