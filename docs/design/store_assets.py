"""Google Play's pictures (PRD CR7; DESIGN §8): the icon, the feature graphic and the phone screenshots.

Usage: python -I docs/design/store_assets.py <repo> [<captures>]

Writes docs/store/pictures/:
  icon-512.png              the app icon, as Play asks for it: 32-bit, with alpha
  feature-1024x500.png      the icon's drawing, wider, with the name: no alpha
  screenshot-<n>-<name>.png one for each <captures>/<n>-<name>.png, if that folder is given

A capture is the release build's own screen, taken with adb at 1080 x 2046 and 420 dpi in gesture navigation. Its first
and last 63 pixels are Android's bars, which aren't ours to show, so what's left is 1080 x 1920: 9:16, the shape Google
asks games for. Nothing else in it changes. StoreListingTest holds the files to Play's sizes.
"""
import glob
import importlib.util
import os
import sys

from PIL import Image, ImageDraw, ImageFont

REPO = sys.argv[1]
OUT = os.path.join(REPO, 'docs', 'store', 'pictures')
spec = importlib.util.spec_from_file_location('app_icon', os.path.join(REPO, 'docs', 'design', 'app_icon.py'))
icon = importlib.util.module_from_spec(spec)
spec.loader.exec_module(icon)
PALETTE = icon.PALETTE
BAR = 63

WIDE, HIGH = 1024, 500
STRIPES = 15
AWNING_TO = 84
LEFT = 64


def font(name, size):
    return ImageFont.truetype(os.path.join(REPO, 'content', 'fonts', name), size)


def save(image, name):
    os.makedirs(OUT, exist_ok=True)
    image.save(os.path.join(OUT, name), optimize=True)
    print('docs/store/pictures/' + name, image.size, image.mode)


def feature():
    """Drawn four times as large and brought down, as the icon is."""
    k = 4
    image = Image.new('RGB', (WIDE * k, HIGH * k), PALETTE[icon.BACKGROUND])
    draw = ImageDraw.Draw(image)
    stripe = WIDE * k / STRIPES
    for i in range(STRIPES):
        fill = PALETTE[icon.RED if i % 2 == 0 else icon.PAPER]
        x = i * stripe
        draw.rectangle([x, 0, x + stripe, AWNING_TO * k], fill=fill)
        draw.ellipse([x, AWNING_TO * k - stripe / 2, x + stripe, AWNING_TO * k + stripe / 2], fill=fill)
    # The icon's own tag, its middle at the right third.
    size, cx, cy = 7.0 * k, 790 * k, 306 * k
    for shape in icon.DRAWING[-3:]:
        polygons = [[(cx + (x - icon.TAG['cx']) * size, cy + (y - icon.TAG['cy']) * size) for x, y in p]
                    for p in shape.polygons()]
        outer = max(polygons, key=lambda p: abs(icon.area(p)))
        for p in polygons:
            gap = icon.area(p) * icon.area(outer) < 0
            draw.polygon(p, fill=PALETTE[icon.PAPER if gap else shape.role])
    draw.text((LEFT * k, 300 * k), 'Bazaar Boss', font=font('RozhaOne-Regular.ttf', 92 * k), fill=PALETTE['text'],
              anchor='ls')
    draw.text((LEFT * k + 4 * k, 366 * k), 'Haggle Tycoon', font=font('Roboto-500.ttf', 46 * k),
              fill=PALETTE['text-muted'], anchor='ls')
    return image.resize((WIDE, HIGH), Image.LANCZOS)


save(icon.picture(512).convert('RGBA'), 'icon-512.png')
save(feature(), 'feature-1024x500.png')
if len(sys.argv) > 2:
    for path in sorted(glob.glob(os.path.join(sys.argv[2], '*.png'))):
        capture = Image.open(path).convert('RGB')
        if capture.size != (1080, 1920 + 2 * BAR):
            raise SystemExit('%s is %s x %s: capture at 1080 x %d' % ((path,) + capture.size + (1920 + 2 * BAR,)))
        save(capture.crop((0, BAR, 1080, BAR + 1920)), 'screenshot-' + os.path.basename(path))
