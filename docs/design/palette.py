"""Bazaar Boss palette (DESIGN.md §2.3): OKLCH roles -> gamut-mapped hex, and WCAG contrast checks.

Usage: python -I docs/design/palette.py [--json] [--java PATH]
  --json       also writes docs/design/palette.json: each role's hex (LLD L-8, read by the palette guard)
  --java PATH  also writes the game's Palette class to PATH (core.ui.style.Palette), from the same values
Change a colour here first, re-run, then copy the values into DESIGN.md. Never pick a colour by eye.
Conversion: Bjorn Ottosson's OKLab matrices. Out-of-gamut colours keep L and h and lose chroma.
"""
import math
import sys

sys.stdout.reconfigure(encoding="utf-8")


def oklch_to_linear(L, C, h):
    a, b = C * math.cos(math.radians(h)), C * math.sin(math.radians(h))
    l_ = L + 0.3963377774 * a + 0.2158037573 * b
    m_ = L - 0.1055613458 * a - 0.0638541728 * b
    s_ = L - 0.0894841775 * a - 1.2914855480 * b
    l, m, s = l_ ** 3, m_ ** 3, s_ ** 3
    return (4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s,
            -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s,
            -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s)


def in_gamut(rgb):
    return all(-1e-6 <= x <= 1 + 1e-6 for x in rgb)


def fit(L, C, h):
    """Largest chroma <= C that is inside sRGB."""
    if in_gamut(oklch_to_linear(L, C, h)):
        return C
    lo, hi = 0.0, C
    for _ in range(40):
        mid = (lo + hi) / 2
        lo, hi = (mid, hi) if in_gamut(oklch_to_linear(L, mid, h)) else (lo, mid)
    return lo


def encode(x):
    x = min(max(x, 0.0), 1.0)
    return 12.92 * x if x <= 0.0031308 else 1.055 * x ** (1 / 2.4) - 0.055


def hexval(L, C, h):
    return "#" + "".join(f"{round(encode(v) * 255):02x}" for v in oklch_to_linear(L, C, h))


def lum(L, C, h):
    r, g, b = (min(max(v, 0.0), 1.0) for v in oklch_to_linear(L, C, h))
    return 0.2126 * r + 0.7152 * g + 0.0722 * b


def contrast(c1, c2):
    a, b = lum(*c1), lum(*c2)
    return (max(a, b) + 0.05) / (min(a, b) + 0.05)


ROLES = {
    # UI roles: "Festival evening" (Phase 30k), one fixed palette: silk plum, temple gold and ivory
    "surface":               (0.205, 0.055, 312),
    "surface-raised":        (0.275, 0.072, 314),
    "surface-tonal":         (0.360, 0.085, 315),
    "surface-tonal-pressed": (0.420, 0.090, 315),
    "divider":               (0.400, 0.060, 315),
    "text":                  (0.965, 0.018, 85),
    "text-muted":            (0.820, 0.032, 320),
    "text-disabled":         (0.640, 0.032, 318),
    "accent":                (0.830, 0.155, 82),
    "accent-pressed":        (0.750, 0.145, 76),
    "on-accent":             (0.240, 0.070, 312),
    "profit":                (0.830, 0.135, 165),
    "loss":                  (0.770, 0.140, 8),
    # Two colours to keep the gold company: a card's ribbon and a chapter's (rani), water, glass and night (peacock)
    "rani":                  (0.600, 0.205, 2),
    "peacock":               (0.600, 0.105, 200),
    # Scene roles: illustration only, never UI chrome
    "scene-awning":          (0.66, 0.150, 40),
    "scene-paper":           (0.950, 0.032, 86),
    "scene-ink":             (0.250, 0.065, 312),
    "scene-counter":         (0.44, 0.070, 55),
    "scene-counter-edge":    (0.52, 0.070, 55),
    "scene-brass":           (0.74, 0.120, 85),
    "skin-1": (0.82, 0.060, 62), "skin-2": (0.72, 0.075, 58), "skin-3": (0.64, 0.090, 55),
    "skin-4": (0.55, 0.085, 52), "skin-5": (0.45, 0.070, 48), "hair": (0.25, 0.020, 60),
    # Item materials (Phase 15, the item kit; DESIGN §2.7, component 14). Brass, paper and red cloth use
    # scene-brass, scene-paper and scene-awning; tin and stone are drawn in steel, blue cloth in indigo
    "scene-copper":          (0.66, 0.110, 55),
    "scene-steel":           (0.82, 0.015, 240),
    "scene-wood":            (0.64, 0.070, 70),
    "scene-dark":            (0.20, 0.015, 60),
    "scene-glass":           (0.86, 0.050, 195),
    "scene-indigo":          (0.63, 0.110, 272),
    "scene-green":           (0.68, 0.120, 150),
    # The genie (Phase 30d): lamp smoke, a green teal, so nothing like the well-known blue one (CR4)
    "genie":                 (0.82, 0.110, 178),
    "genie-shade":           (0.68, 0.105, 186),
    # The marigolds a deal earns and their petals (Phase 30e; DESIGN §2.7, components 16 and 17): a drawing's colours,
    # redder than the accent, so the one marigold-coloured button still stands alone
    "marigold":              (0.74, 0.180, 58),
    "marigold-deep":         (0.63, 0.190, 42),
    "marigold-light":        (0.86, 0.150, 88),
    # The offer slider's track (Phase 30e; component 3): profit and loss turned down, under the bar that says how much
    "profit-track":          (0.40, 0.060, 150),
    "loss-track":            (0.40, 0.080, 28),
    # Painted lettering (Phase 30g; DESIGN §2.2): the shade under a title or an amount in `text`, and the shop sign's board.
    # An amount in profit or loss stands on its own track's colour, ink on paper on the awning's, the sign's on marigold-deep
    "sign-shade":            (0.430, 0.120, 18),
    "sign-board":            (0.340, 0.075, 230),
    # The light behind the scene (Phase 30h; DESIGN §2.4): for each time of the market day, the wall where the light
    # falls and the wall beside it. Every point of it is a mix of these, `surface` and `scene-edge`, so none is lighter
    # than the time's own light, and a colour that reads there reads everywhere on it
    "morning-light":         (0.345, 0.095, 52),
    "morning-wall":          (0.275, 0.075, 355),
    "day-light":             (0.340, 0.062, 215),
    "day-wall":              (0.280, 0.070, 285),
    "afternoon-light":       (0.345, 0.105, 36),
    "afternoon-wall":        (0.275, 0.085, 350),
    "dusk-light":            (0.338, 0.090, 62),
    "dusk-wall":             (0.235, 0.085, 295),
    "scene-edge":            (0.150, 0.045, 308),
    # The lip a button or a tile stands on (Phase 30h; DESIGN §2.4): under the gold face, and under a tonal one
    "accent-lip":            (0.580, 0.125, 62),
    "surface-lip":           (0.175, 0.050, 312),
    # Effect roles: never a fill, a border or text. shadow-raised is this at 35% (DESIGN §2.4)
    "shadow":                (0.00, 0.000, 0),
}

PAIRS = [  # (foreground, background, minimum ratio)
    ("text", "surface", 4.5), ("text-muted", "surface", 4.5), ("text", "surface-raised", 4.5),
    ("text-muted", "surface-raised", 4.5), ("text", "surface-tonal", 4.5), ("text", "surface-tonal-pressed", 4.5),
    ("text-muted", "surface-tonal", 4.5), ("text-disabled", "surface-raised", 3.0), ("on-accent", "accent", 4.5),
    ("on-accent", "accent-pressed", 4.5), ("profit", "surface-raised", 4.5), ("loss", "surface-raised", 4.5),
    ("scene-ink", "scene-paper", 4.5), ("accent", "surface", 3.0), ("text-muted", "divider", 3.0),
    ("text-muted", "surface-tonal-pressed", 4.5),  # a display slot's caption while pressed (Phase 14)
    ("loss", "surface", 4.5),  # a found-out fake's line, on the haggle and Inspect (Phase 15)
    ("profit", "surface", 4.5),  # the day's profit and each deal's, on the kanakku (Phase 19)
    ("profit", "surface-tonal", 4.5), ("loss", "surface-tonal", 4.5),  # what Accept gains or loses (Phase 30i)
    ("text", "rani", 3.0), ("text", "peacock", 3.0),  # a ribbon's title, in `title` or larger (Phase 30k)
    ("rani", "surface", 3.0), ("peacock", "surface", 3.0),
]
# An item stands on a surface-tonal disc, as a face does. Every material but dark reads against it at 3:1,
# and its ink details against it. A dark item is a near-black body (1.7:1, like the faces' hair) whose
# steel and brass parts carry its shape (Phase 15)
ITEM_MATERIALS = ["scene-brass", "scene-paper", "scene-awning", "scene-copper", "scene-steel", "scene-wood",
                  "scene-glass", "scene-indigo", "scene-green"]
PAIRS += [(m, "surface-tonal", 3.0) for m in ITEM_MATERIALS] + [("scene-ink", m, 3.0) for m in ITEM_MATERIALS]
PAIRS += [("scene-steel", "scene-dark", 3.0), ("scene-brass", "scene-dark", 3.0)]
# The genie floats with no disc, on the page, the panel, a card or a banner; its features are ink (Phase 30d)
PAIRS += [(part, on, 3.0) for part in ["genie", "genie-shade"] for on in ["surface", "surface-raised", "surface-tonal"]]
PAIRS += [("scene-ink", "genie", 4.5)]
# The marigolds are drawn on a card, the kanakku's page and a tonal banner; the slider's bar on its own track (Phase 30e)
PAIRS += [(part, on, 3.0) for part in ["marigold", "marigold-deep", "marigold-light"] for on in ["surface", "surface-raised"]]
PAIRS += [("profit", "profit-track", 3.0), ("loss", "loss-track", 3.0)]

# A painted letter reads apart from its own shade, and the sign's name from its board (Phase 30g)
PAIRS += [("text", "sign-shade", 4.5), ("scene-ink", "scene-awning", 3.0), ("marigold-light", "sign-board", 4.5)]

# Whatever a screen puts straight on the wall reads at the lightest point of the light, at every time of day (Phase 30h)
TIMES = ["morning", "day", "afternoon", "dusk"]
for time in TIMES:
    PAIRS += [(words, f"{time}-light", 4.5) for words in ["text", "text-muted", "profit", "loss"]]
    PAIRS += [(part, f"{time}-light", 3.0) for part in ["text-disabled", "marigold", "marigold-deep", "marigold-light",
                                                         "genie", "genie-shade"]]

fitted = {}
for role, (L, C, h) in ROLES.items():
    c = fit(L, C, h)
    fitted[role] = (L, c, h)
    print(f"{role:22} oklch({L:.2f} {c:.3f} {h:>3})  {hexval(L, c, h)}")
print()
print("contrast")
bad = 0
for fg, bg, need in PAIRS:
    r = contrast(fitted[fg], fitted[bg])
    bad += r < need
    print(f"  {fg:15} on {bg:22} {r:5.2f}:1  need {need}  {'ok' if r >= need else 'LOW'}")
print()
print("the light behind the scene: each time's own light is the lightest colour mixed into it")
for time in TIMES:
    mixed = [f"{time}-light", f"{time}-wall", "surface", "scene-edge"]
    lightest = max(mixed, key=lambda role: lum(*fitted[role]))
    bad += lightest != mixed[0]
    print(f"  {time:10} {' '.join(f'{role} {lum(*fitted[role]):.4f}' for role in mixed)}  "
          f"{'ok' if lightest == mixed[0] else 'LOW: ' + lightest + ' is lighter'}")
print()
print("neutral ramp (hue 314):", " ".join(hexval(L, fit(L, 0.060, 314), 314) for L in [0.98, 0.92, 0.84, 0.72, 0.60, 0.48, 0.38, 0.28, 0.20]))
print("accent ramp  (hue 82): ", " ".join(hexval(L, fit(L, 0.155, 82), 82) for L in [0.95, 0.88, 0.80, 0.70, 0.60, 0.50, 0.42, 0.34, 0.26]))
if "--json" in sys.argv:
    import json, os
    out = os.path.join(os.path.dirname(os.path.abspath(__file__)), "palette.json")
    with open(out, "w", encoding="utf-8", newline="\n") as f:
        json.dump({role: hexval(*fitted[role]) for role in ROLES}, f, indent=2)
        f.write("\n")
    print("wrote", out)
if "--java" in sys.argv:
    path = sys.argv[sys.argv.index("--java") + 1]
    lines = [
        "package io.github.rameshkumark24.bazaarboss.core.ui.style;",
        "",
        "import com.badlogic.gdx.graphics.Color;",
        "",
        "/**",
        " * The colour roles of DESIGN.md §2.3. Generated by {@code python -I docs/design/palette.py --java},",
        " * from the same values as docs/design/palette.json; a guard test compares the two. Never edit by hand,",
        " * and never mutate a constant: copy it first ({@code new Color(Palette.TEXT)}).",
        " */",
        "public final class Palette {",
        "",
    ]
    for role in ROLES:
        name = role.upper().replace("-", "_")
        lines.append(f"    public static final Color {name} = rgb(0x{hexval(*fitted[role])[1:]}); // {role}")
    lines += [
        "",
        "    private Palette() {",
        "    }",
        "",
        "    private static Color rgb(int rgb) {",
        "        return new Color((rgb << 8) | 0xff);",
        "    }",
        "}",
        "",
    ]
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(lines))
    print("wrote", path)
sys.exit(1 if bad else 0)
