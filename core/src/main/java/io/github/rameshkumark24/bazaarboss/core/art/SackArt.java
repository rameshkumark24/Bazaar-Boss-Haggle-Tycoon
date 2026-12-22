package io.github.rameshkumark24.bazaarboss.core.art;

import com.badlogic.gdx.graphics.Color;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;

/**
 * The gunny bag a lot comes in (DESIGN §4, the one motion moment; Phase 18), in the item kit's 120-unit grid with no
 * disc behind it: full and tied, half empty, or empty and slumped. Its cloth is scene-wood, the palette's jute; the
 * weave, the folds and the mouth are scene-counter; the string is scene-paper. {@link ItemKit#draw} draws it by its
 * kit, so a screen shows it as it shows an item.
 */
public final class SackArt {

    public static final String FULL = "sack:full";
    public static final String HALF = "sack:half";
    public static final String EMPTY = "sack:empty";

    private static final Color CLOTH = Palette.SCENE_WOOD;
    private static final Color FOLD = Palette.SCENE_COUNTER;

    private SackArt() {
    }

    /** Whether this kit is one of the bag's, not an item's: content never uses it. */
    static boolean knows(String kit) {
        return FULL.equals(kit) || HALF.equals(kit) || EMPTY.equals(kit);
    }

    /** Which bag to show with this many of the lot's items still inside. */
    public static String kit(int left, int lotSize) {
        if (left <= 0) {
            return EMPTY;
        }
        return left * 2 <= lotSize ? HALF : FULL;
    }

    static Canvas draw(String kit, int pixels) {
        Canvas canvas = new Canvas(pixels, pixels).units(pixels / ItemKit.GRID);
        if (FULL.equals(kit)) {
            full(canvas);
        } else if (HALF.equals(kit)) {
            half(canvas);
        } else {
            empty(canvas);
        }
        return canvas;
    }

    /** Tied at the neck and bulging, its two top corners standing up like ears. */
    private static void full(Canvas c) {
        c.fill(Shapes.polygon(Path.from(50, 34).quad(30, 26, 24, 8).quad(44, 14, 60, 18).quad(76, 14, 96, 8)
                .quad(90, 26, 70, 34).points()), CLOTH);
        c.fill(Shapes.polygon(Path.from(50, 32).quad(8, 50, 10, 92).quad(12, 112, 30, 114).line(90, 114)
                .quad(108, 112, 110, 92).quad(112, 50, 70, 32).points()), CLOTH);
        weave(c, 24, 64, 96, 100);
        c.fill(Shapes.stroke(2.4f, Path.from(46, 44).quad(36, 54, 32, 68).points()), FOLD);
        c.fill(Shapes.stroke(2.4f, Path.from(74, 44).quad(84, 54, 88, 68).points()), FOLD);
        c.fill(Shapes.roundRect(46, 30, 74, 37, 3), Palette.SCENE_PAPER);
        c.fill(Shapes.stroke(2.4f, Path.from(70, 34).quad(80, 40, 78, 50).points()), Palette.SCENE_PAPER);
    }

    /** Open, its neck rolled down and its sides fallen in. */
    private static void half(Canvas c) {
        c.fill(Shapes.polygon(Path.from(30, 56).quad(12, 76, 14, 98).quad(16, 112, 32, 114).line(88, 114)
                .quad(104, 112, 106, 98).quad(108, 76, 90, 56).points()), CLOTH);
        weave(c, 28, 78, 92, 104);
        c.fill(Shapes.ellipse(60, 56, 33, 10), CLOTH);
        c.fill(Shapes.ellipse(60, 55, 26, 6), FOLD);
        c.fill(Shapes.stroke(2.4f, Path.from(34, 68).quad(30, 76, 30, 86).points()), FOLD);
        c.fill(Shapes.stroke(2.4f, Path.from(86, 68).quad(90, 76, 90, 86).points()), FOLD);
    }

    /** Flat on the floor, its mouth open and nothing in it. */
    private static void empty(Canvas c) {
        c.fill(Shapes.polygon(Path.from(22, 90).quad(6, 100, 12, 114).line(108, 114).quad(114, 100, 98, 90)
                .points()), CLOTH);
        c.fill(Shapes.ellipse(60, 90, 40, 9), CLOTH);
        c.fill(Shapes.ellipse(60, 89, 33, 5.5f), FOLD);
        c.fill(Shapes.stroke(2.4f, Path.from(26, 104).quad(48, 100, 60, 106).points()), FOLD);
        c.fill(Shapes.stroke(2.4f, Path.from(74, 107).quad(86, 102, 98, 105).points()), FOLD);
    }

    /** The jute's weave: a few short threads each way, inside this box. */
    private static void weave(Canvas c, float left, float top, float right, float bottom) {
        for (float y = top; y <= bottom; y += 12) {
            for (float x = left; x <= right - 8; x += 16) {
                float shift = ((int) ((y - top) / 12) & 1) * 8;
                if (x + shift + 7 <= right) {
                    c.fill(Shapes.stroke(1.4f, x + shift, y, x + shift + 7, y), FOLD);
                }
            }
        }
    }
}
