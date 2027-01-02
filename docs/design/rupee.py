"""Gives Rubik the rupee sign it doesn't have (Phase 30k; DESIGN.md §2.2).

Usage: python -I docs/design/rupee.py <Rubik-Regular.ttf> <Rubik-Bold.ttf> content/fonts
Writes Rubik-400.ttf and Rubik-700.ttf: Rubik's own outlines for the characters the game uses, and a rupee sign drawn
here from each weight's own strokes, its corners rounded as Rubik's are, and the space that no line breaks at. Rubik is under the SIL Open Font License 1.1,
which allows changed copies and reserves no name; the licence travels with them (content/fonts/OFL-Rubik.txt).
Afterwards, put the two files' SHA-256 in content/fonts/SHA256SUMS. Needs fontTools, numpy and cv2 (on the owner's PC).
"""
import sys

import cv2
import numpy as np
from fontTools import subset
from fontTools.pens.ttGlyphPen import TTGlyphPen
from fontTools.ttLib import TTFont

RUPEE = 0x20B9
TEXT = [*range(0x20, 0x7F), 0xA0, 0x2212, 0x2018, 0x2019, 0x201C, 0x201D, 0x2013, 0x2026]
K = 4  # pixels to a font unit while the shape is drawn
# For each weight: the sign's width, a stem, a bar, and how far down the second bar and the bowl's foot start
SHAPES = {400: (540, 96, 78, 158, 330), 700: (600, 158, 108, 172, 346)}


def draw(width, stem, bar, second, foot):
    """The sign as a picture of 0s and 1s, its baseline at row 720 of 760."""
    h, w = 760 * K, (width + 80) * K
    image = np.zeros((h, w), np.uint8)
    top = 20
    left, right = 40, width
    bend, reach = 250, width - 250 - 62

    def box(x0, y0, x1, y1):
        cv2.rectangle(image, (x0 * K, (top + y0) * K), (x1 * K - 1, (top + y1) * K - 1), 255, -1)

    half = (foot + bar) / 2  # the bowl runs from the top bar's top to the foot's bottom
    ring = np.zeros_like(image)
    centre = (bend * K, int((top + half) * K))
    cv2.ellipse(ring, centre, (reach * K, int(half * K)), 0, -90, 90, 255, -1, cv2.LINE_8)
    cv2.ellipse(ring, centre, ((reach - stem) * K, int((half - bar) * K)), 0, -90, 90, 0, -1, cv2.LINE_8)
    image = cv2.bitwise_or(image, ring)
    box(left, 0, right, bar)
    box(left, second, right, second + bar)
    box(left, foot, bend, foot + bar)
    lean = int(stem * 1.28)
    leg = np.array([[left + 62, foot + bar // 2], [left + 62 + lean, foot + bar // 2], [width - 52, 700],
                    [width - 52 - lean, 700]])
    cv2.fillPoly(image, [((leg + [0, top]) * K).astype(np.int32)], 255)
    soft = cv2.GaussianBlur(image, (0, 0), 7 * K)  # rounds the corners by about what Rubik's are
    return (soft > 127).astype(np.uint8), top


def outline(weight):
    image, top = draw(*SHAPES[weight])
    contours, tree = cv2.findContours(image, cv2.RETR_CCOMP, cv2.CHAIN_APPROX_NONE)
    pen = TTGlyphPen(None)
    for contour, place in zip(contours, tree[0]):
        points = cv2.approxPolyDP(contour, 0.45 * K, True)[:, 0, :] / K
        points = [(round(float(x)), round(700 + top - float(y))) for x, y in points]
        area = sum(a[0] * b[1] - b[0] * a[1] for a, b in zip(points, points[1:] + points[:1]))
        if (area > 0) != (place[3] >= 0):  # TrueType: the outside clockwise, a hole the other way
            points.reverse()
        pen.moveTo(points[0])
        for point in points[1:]:
            pen.lineTo(point)
        pen.closePath()
    return pen.glyph()


def make(source, weight, out):
    font = TTFont(source, recalcTimestamp=False)  # so the same file comes out each time
    options = subset.Options()
    options.layout_features = ['kern']
    options.name_IDs = ['*']
    options.hinting = False
    cut = subset.Subsetter(options)
    cut.populate(unicodes=TEXT)
    cut.subset(font)
    name = 'rupee'
    font.setGlyphOrder(font.getGlyphOrder() + [name])
    glyph = outline(weight)
    font['glyf'][name] = glyph
    glyph.recalcBounds(font['glyf'])
    font['hmtx'][name] = (SHAPES[weight][0] + 40, glyph.xMin)
    for table in font['cmap'].tables:
        if table.isUnicode():
            table.cmap[RUPEE] = name
            table.cmap[0xA0] = table.cmap[0x20]  # the space no line breaks at, which Rubik doesn't have either
    for record in font['name'].names:
        if record.nameID == 5:
            record.string = record.toUnicode() + '; Bazaar Boss: a subset, with a rupee sign added'
    path = f'{out}/Rubik-{weight}.ttf'
    font.save(path)
    print(path, len(font.getGlyphOrder()), 'glyphs')


if __name__ == '__main__':
    make(sys.argv[1], 400, sys.argv[3])
    make(sys.argv[2], 700, sys.argv[3])
