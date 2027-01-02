"""The app icon (PRD F20; DESIGN §8): the game's price tag under the stall's awning, as shapes in code.

Usage: python -I docs/design/app_icon.py <repo>

Writes, from one drawing:
  android/src/main/res/values/icon_colors.xml                 the colours it uses, from palette.json
  android/src/main/res/drawable/ic_launcher_foreground.xml    Android 8 and newer
  android/src/main/res/drawable/ic_launcher_monochrome.xml    themed icons, Android 13 and newer
  android/src/main/res/mipmap-anydpi-v26/ic_launcher.xml      puts those two together
  android/src/main/res/mipmap-<density>/ic_launcher.png       Android 7
  docs/design/app-icon-512.png                                Google Play's store listing
The files are committed, so a build needs no Python. Change the drawing here and run it again, never the files.

The grid is Android's own for an adaptive icon: 108 x 108, of which a launcher shows the middle 72 in a shape of its
choosing. Everything that matters stays in the middle circle of 66. The rupee sign is our own, in Rubik (SIL OFL 1.1).
"""
import json
import math
import os
import sys

from fontTools.misc.transform import Transform
from fontTools.pens.recordingPen import DecomposingRecordingPen
from fontTools.pens.transformPen import TransformPen
from fontTools.ttLib import TTFont
from PIL import Image, ImageDraw

REPO = sys.argv[1]
RES = os.path.join(REPO, 'android', 'src', 'main', 'res')
PALETTE = json.load(open(os.path.join(REPO, 'docs', 'design', 'palette.json'), encoding='utf-8'))
GRID = 108
BACKGROUND, RED, PAPER, INK = 'surface', 'scene-awning', 'scene-paper', 'scene-ink'

STRIPE = 14.4                       # five stripes across the 72 a launcher shows
AWNING_TO = 35.0                    # where the stripes end and their scallops begin
TAG = dict(cx=54.2, cy=63.8, w=46.0, h=30.0, cut=8.0, tilt=-9.0)
HOLE_R = 2.1
RUPEE_H = 21.0                      # the sign's height on the tag


def n(v):
    return ('%.2f' % v).rstrip('0').rstrip('.')


class Shape:
    """Closed contours of M, L and Q steps, in the grid's units."""

    def __init__(self, role, contours):
        self.role, self.contours = role, contours

    def path(self):
        out = []
        for contour in self.contours:
            for step, *points in contour:
                out.append(step + ' '.join('%s,%s' % (n(x), n(y)) for x, y in points))
            out.append('Z')
        return ''.join(out)

    def polygons(self):
        for contour in self.contours:
            flat = []
            for step, *points in contour:
                if step == 'Q':
                    (x0, y0), (x1, y1), (x2, y2) = flat[-1], points[0], points[1]
                    for i in range(1, 17):
                        t = i / 16
                        flat.append(((1 - t) ** 2 * x0 + 2 * t * (1 - t) * x1 + t * t * x2,
                                     (1 - t) ** 2 * y0 + 2 * t * (1 - t) * y1 + t * t * y2))
                else:
                    flat += points
            yield flat


def arc(cx, cy, r, start, end, steps):
    """Points of an arc as Q steps, close enough to a circle for a stripe's end or a hole."""
    out, d = [], (end - start) / steps
    for i in range(steps):
        a, b = start + i * d, start + (i + 1) * d
        k = r / math.cos(d / 2)
        out.append(('Q', (cx + k * math.cos((a + b) / 2), cy + k * math.sin((a + b) / 2)),
                    (cx + r * math.cos(b), cy + r * math.sin(b))))
    return out


def awning():
    shapes, r = [], STRIPE / 2
    for i in range(-4, 5):          # past both edges: a launcher may slide the picture a little
        x = GRID / 2 + i * STRIPE
        contour = [('M', (x - r, 0)), ('L', (x + r, 0)), ('L', (x + r, AWNING_TO))]
        contour += arc(x, AWNING_TO, r, 0, math.pi, 6)
        shapes.append(Shape(RED if i % 2 == 0 else PAPER, [contour]))
    return shapes


def tilted(x, y):
    a = math.radians(TAG['tilt'])
    return (TAG['cx'] + x * math.cos(a) - y * math.sin(a), TAG['cy'] + x * math.sin(a) + y * math.cos(a))


def moved(contour):
    return [(step, *[tilted(x, y) for x, y in points]) for step, *points in contour]


def tag():
    w, h, cut = TAG['w'] / 2, TAG['h'] / 2, TAG['cut']
    corners = [(-w + cut, -h), (w, -h), (w, h), (-w + cut, h), (-w, h - cut), (-w, -h + cut)]
    return [('M', corners[0])] + [('L', c) for c in corners[1:]]


def hole():
    x = -TAG['w'] / 2 + 6.2
    return [('M', (x + HOLE_R, 0))] + arc(x, 0, HOLE_R, 0, 2 * math.pi, 8)


def rupee():
    font = TTFont(os.path.join(REPO, 'content', 'fonts', 'Rubik-700.ttf'))
    glyphs = font.getGlyphSet()
    pen = DecomposingRecordingPen(glyphs)
    glyphs[font.getBestCmap()[0x20B9]].draw(pen)
    points = [p for _, args in pen.value for p in args if p]
    x0, x1 = min(p[0] for p in points), max(p[0] for p in points)
    y0, y1 = min(p[1] for p in points), max(p[1] for p in points)
    k = RUPEE_H / (y1 - y0)
    centre = TAG['cut'] / 2 + 1.0   # the middle of the tag beside its hole
    move = Transform(k, 0, 0, -k, centre - k * (x0 + x1) / 2, k * (y0 + y1) / 2)
    out = DecomposingRecordingPen(glyphs)
    pen.replay(TransformPen(out, move))
    contours, contour = [], []
    for op, args in out.value:
        if op == 'moveTo':
            contour = [('M', args[0])]
        elif op == 'lineTo':
            contour.append(('L', args[0]))
        elif op == 'qCurveTo':      # TrueType leaves out the points midway between two control points
            for i in range(len(args) - 1):
                last = i == len(args) - 2
                end = args[-1] if last else tuple((a + b) / 2 for a, b in zip(args[i], args[i + 1]))
                contour.append(('Q', args[i], end))
        elif op == 'closePath':
            contours.append(contour)
        else:
            raise SystemExit('the rupee sign has a step this script does not know: ' + op)
    return contours


def area(polygon):
    return sum(x0 * y1 - x1 * y0 for (x0, y0), (x1, y1) in zip(polygon, polygon[1:] + polygon[:1])) / 2


SIGN = [moved(c) for c in rupee()]
CORNERS = [math.hypot(x - GRID / 2, y - GRID / 2) for _, (x, y) in moved(tag())]
assert max(CORNERS) <= 33, 'the tag leaves the circle every launcher shows: %.1f' % max(CORNERS)
DRAWING = awning() + [Shape(PAPER, [moved(tag())]), Shape(INK, [moved(hole())]), Shape(INK, SIGN)]

NOTE = '<!-- Written by docs/design/app_icon.py: change the drawing there. -->\n'


def write(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8', newline='\r\n') as f:
        f.write(text)
    print(os.path.relpath(path, REPO).replace('\\', '/'))


def colour(role):
    return '@color/' + role.replace('-', '_')


def vector(paths, note):
    body = ''.join('    <path\n        android:fillColor="%s"\n%s        android:pathData="%s" />\n'
                   % (fill, '        android:fillType="%s"\n' % kind if kind else '', data) for fill, kind, data in paths)
    return ('<?xml version="1.0" encoding="utf-8"?>\n' + NOTE + note +
            '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
            '    android:width="108dp"\n    android:height="108dp"\n'
            '    android:viewportWidth="108"\n    android:viewportHeight="108">\n' + body + '</vector>\n')


def picture(size, window=72.0):
    """The middle of the grid, size x size, drawn four times as large and brought down."""
    big, origin = size * 4, (GRID - window) / 2
    image = Image.new('RGB', (big, big), PALETTE[BACKGROUND])
    draw = ImageDraw.Draw(image)
    k = big / window
    for shape in DRAWING:
        polygons = [[((x - origin) * k, (y - origin) * k) for x, y in p] for p in shape.polygons()]
        outer = max(polygons, key=lambda p: abs(area(p)))
        for p in polygons:          # a contour that turns the other way is a gap, showing the tag behind it
            gap = area(p) * area(outer) < 0
            draw.polygon(p, fill=PALETTE[PAPER if gap else shape.role])
    return image.resize((size, size), Image.LANCZOS)


def save(image, path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    image.save(path, optimize=True)
    print(os.path.relpath(path, REPO).replace('\\', '/'))


def main():
    used = sorted({BACKGROUND, *(s.role for s in DRAWING)})
    write(os.path.join(RES, 'values', 'icon_colors.xml'),
          '<?xml version="1.0" encoding="utf-8"?>\n' + NOTE +
          '<!-- palette.json\'s roles, for the icon and the launch screen; IconColoursTest holds them to it. -->\n<resources>\n' +
          ''.join('    <color name="%s">%s</color>\n' % (r.replace('-', '_'), PALETTE[r]) for r in used) + '</resources>\n')
    write(os.path.join(RES, 'drawable', 'ic_launcher_foreground.xml'),
          vector([(colour(s.role), None, s.path()) for s in DRAWING], ''))
    # One colour, which the launcher chooses: the red stripes stay, the paper ones are gaps, and the sign is cut out of the tag.
    cut = Shape(None, [moved(tag()), moved(hole())] + SIGN)
    write(os.path.join(RES, 'drawable', 'ic_launcher_monochrome.xml'),
          vector([('#FFFFFFFF', None, s.path()) for s in DRAWING if s.role == RED] + [('#FFFFFFFF', 'evenOdd', cut.path())],
                 '<!-- A launcher with themed icons (Android 13 and newer) colours this itself, so its white is never seen. -->\n'))
    write(os.path.join(RES, 'mipmap-anydpi-v26', 'ic_launcher.xml'),
          '<?xml version="1.0" encoding="utf-8"?>\n' + NOTE +
          '<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n'
          '    <background android:drawable="%s" />\n'
          '    <foreground android:drawable="@drawable/ic_launcher_foreground" />\n'
          '    <monochrome android:drawable="@drawable/ic_launcher_monochrome" />\n'
          '</adaptive-icon>\n' % colour(BACKGROUND))

    save(picture(512), os.path.join(REPO, 'docs', 'design', 'app-icon-512.png'))
    for density, px in (('mdpi', 48), ('hdpi', 72), ('xhdpi', 96), ('xxhdpi', 144), ('xxxhdpi', 192)):
        # Android 7 shows the picture as it is: a rounded square, with the space around it that its neighbours have.
        side = round(px * 42 / 48)
        mask = Image.new('L', (side * 4, side * 4), 0)
        ImageDraw.Draw(mask).rounded_rectangle([0, 0, side * 4 - 1, side * 4 - 1], radius=side * 4 * 0.2, fill=255)
        icon = Image.new('RGBA', (px, px), (0, 0, 0, 0))
        at = (px - side) // 2
        icon.paste(picture(side), (at, at), mask.resize((side, side), Image.LANCZOS))
        save(icon, os.path.join(RES, 'mipmap-' + density, 'ic_launcher.png'))


if __name__ == '__main__':
    main()
