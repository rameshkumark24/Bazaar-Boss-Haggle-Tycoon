"""Interim Play store assets for the internal track (Phase 7): shapes in code, palette colours, OFL fonts.

Usage: python -I docs/design/store_interim.py <repo> <out-dir>. Phase 30 replaces these with the real listing.
"""
import json, sys
from PIL import Image, ImageDraw, ImageFont
repo, out = sys.argv[1], sys.argv[2]
P = json.load(open(repo + "/docs/design/palette.json"))
def c(role): return P[role]
rozha = repo + "/content/fonts/RozhaOne-Regular.ttf"
roboto = repo + "/content/fonts/Roboto-500.ttf"

def tag(d, x, y, w, h, notch, fill):
    # The game's price tag: a card with its left corners cut, and a hole.
    d.polygon([(x + notch, y), (x + w, y), (x + w, y + h), (x + notch, y + h), (x, y + h - notch), (x, y + notch)], fill=fill)

def price_tag_layer(w, h, text, size):
    layer = Image.new("RGBA", (w + 40, h + 40), (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    tag(d, 20, 20, w, h, h // 4, c("scene-paper"))
    d.ellipse([20 + h // 5 - 9, 20 + h // 2 - 9, 20 + h // 5 + 9, 20 + h // 2 + 9], fill=c("scene-ink"))
    f = ImageFont.truetype(rozha, size)
    tw = d.textlength(text, font=f)
    d.text((20 + h // 3 + (w - h // 3 - tw) / 2, 20 + h / 2), text, font=f, fill=c("scene-ink"), anchor="lm")
    return layer

# 512 x 512 icon (Play masks the corners itself)
icon = Image.new("RGBA", (512, 512), c("surface"))
d = ImageDraw.Draw(icon)
d.ellipse([56, 56, 456, 456], fill=c("surface-raised"))
t = price_tag_layer(330, 200, "₹", 190).rotate(-12, resample=Image.BICUBIC, expand=True)
icon.alpha_composite(t, ((512 - t.width) // 2 + 6, (512 - t.height) // 2))
d = ImageDraw.Draw(icon)
d.rounded_rectangle([96, 404, 416, 420], radius=8, fill=c("accent"))
icon.save(out + "/icon-512.png")

# 1024 x 500 feature graphic (no alpha)
fg = Image.new("RGBA", (1024, 500), c("surface"))
d = ImageDraw.Draw(fg)
d.text((64, 190), "Bazaar Boss", font=ImageFont.truetype(rozha, 92), fill=c("text"), anchor="ls")
d.text((68, 268), "Haggle Tycoon", font=ImageFont.truetype(roboto, 52), fill=c("accent"), anchor="ls")
d.text((68, 360), "Read the mood. Name your price.", font=ImageFont.truetype(roboto, 34), fill=c("text-muted"), anchor="ls")
t = price_tag_layer(280, 140, "₹545", 76).rotate(8, resample=Image.BICUBIC, expand=True)
fg.alpha_composite(t, (1024 - t.width - 40, (500 - t.height) // 2))
fg.convert("RGB").save(out + "/feature-1024x500.png")

# Phone screenshots: the release build's, without the status and navigation bars (1080 x 2160, 2:1)
for name, src in [("screenshot-1-haggle", "p07-signed-before-kill"), ("screenshot-2-deal", "p07-r8-deal-card")]:
    Image.open(repo + "/shots/" + src + ".png").convert("RGB").crop((0, 80, 1080, 2240)).save(out + "/" + name + ".png")
print("ok")
