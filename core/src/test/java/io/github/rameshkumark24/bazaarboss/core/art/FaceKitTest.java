package io.github.rameshkumark24.bazaarboss.core.art;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.badlogic.gdx.graphics.Color;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * The face kit (DESIGN §2.7, component 5): a look comes from the visit's seed and the customer's gender, the same
 * every time; women and men have their own parts; every colour is the palette's; each mood is its own face. On
 * the float canvas: no GL or natives needed.
 */
class FaceKitTest {

    /** One grid unit per pixel. */
    private static final int PIXELS = 120;
    private static final int SEEDS = 2_000;

    @Test
    void theSameSeedAndGender_giveTheSameLook_andTheSameFace() {
        for (long seed = 0; seed < 100; seed++) {
            for (boolean woman : new boolean[] {false, true}) {
                assertEquals(parts(FaceKit.Look.of(seed, woman)), parts(FaceKit.Look.of(seed, woman)));
            }
        }
        Canvas once = FaceKit.draw(FaceKit.Look.of(7, true), FaceKit.Mood.FIRM, 96);
        Canvas again = FaceKit.draw(FaceKit.Look.of(7, true), FaceKit.Mood.FIRM, 96);
        assertEquals(0, differing(once, again));
    }

    @Test
    void womenNeverGetAMoustacheOrACap_andMenNeverABindiEarringsOrASaree() {
        for (long seed = 0; seed < SEEDS; seed++) {
            FaceKit.Look woman = FaceKit.Look.of(seed, true);
            assertTrue(woman.woman);
            assertFalse(woman.moustache() || woman.cap(), "seed " + seed);
            FaceKit.Look man = FaceKit.Look.of(seed, false);
            assertFalse(man.woman);
            assertFalse(man.bindi() || man.earrings() || man.saree(), "seed " + seed);
        }
    }

    /** Over a few weeks of customers, every part of the kit turns up, each option both worn and not. */
    @Test
    void overManyVisits_everyPartOfTheKitIsSeen() {
        Set<String> seen = new HashSet<>();
        for (long seed = 0; seed < SEEDS; seed++) {
            seen.addAll(parts(FaceKit.Look.of(seed, true)));
            seen.addAll(parts(FaceKit.Look.of(seed, false)));
        }
        for (String gender : new String[] {"w", "m"}) {
            for (int i = 0; i < 3; i++) {
                assertTrue(seen.contains(gender + " shape " + i), gender + " shape " + i);
                assertTrue(seen.contains(gender + " hair " + i), gender + " hair " + i);
                assertTrue(seen.contains(gender + " clothes " + i), gender + " clothes " + i);
            }
            for (int tone = 1; tone <= 5; tone++) {
                assertTrue(seen.contains(gender + " skin " + tone), gender + " skin " + tone);
            }
            for (boolean on : new boolean[] {false, true}) {
                assertTrue(seen.contains(gender + " glasses " + on), gender + " glasses " + on);
            }
        }
        for (boolean on : new boolean[] {false, true}) {
            for (String part : new String[] {"w bindi ", "w earrings ", "w saree ", "m moustache ", "m cap "}) {
                assertTrue(seen.contains(part + on), part + on);
            }
        }
    }

    /** A cheek, clear of every feature on every face shape, is exactly the look's skin role. */
    @Test
    void theFaceIsInTheLooksSkinTone() {
        Set<Integer> tones = new HashSet<>();
        Color cheek = new Color();
        for (long seed = 0; seed < 200; seed++) {
            for (boolean woman : new boolean[] {false, true}) {
                FaceKit.Look look = FaceKit.Look.of(seed, woman);
                Canvas face = FaceKit.draw(look, FaceKit.Mood.PLEASED, PIXELS);
                face.color(44, 70, cheek);
                assertSame(FaceKit.skin(look.skin()), cheek, "seed " + seed);
                tones.add(look.skin());
            }
        }
        assertEquals(5, tones.size());
    }

    /**
     * Every solid pixel is one of the palette's colours (CLAUDE.md: colours come only from palette.py). Only the
     * edges, a pixel and its neighbours differing, blend two of them.
     */
    @Test
    void everySolidPixel_isAPaletteColour() throws IllegalAccessException {
        List<Color> palette = palette();
        Color pixel = new Color();
        Color next = new Color();
        for (long seed = 0; seed < 40; seed++) {
            for (boolean woman : new boolean[] {false, true}) {
                for (FaceKit.Mood mood : FaceKit.Mood.values()) {
                    Canvas face = FaceKit.draw(FaceKit.Look.of(seed, woman), mood, PIXELS);
                    for (int y = 1; y < PIXELS - 1; y++) {
                        for (int x = 1; x < PIXELS - 1; x++) {
                            if (face.alpha(x, y) < 1 || !solid(face, x, y, pixel, next)) {
                                continue;
                            }
                            if (!inPalette(pixel, palette)) {
                                fail("seed " + seed + " " + mood + " at " + x + "," + y + ": " + pixel);
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    void eachMood_isItsOwnFace() {
        for (boolean woman : new boolean[] {false, true}) {
            FaceKit.Look look = FaceKit.Look.of(3, woman);
            FaceKit.Mood[] moods = FaceKit.Mood.values();
            Canvas[] faces = new Canvas[moods.length];
            for (FaceKit.Mood mood : moods) {
                faces[mood.ordinal()] = FaceKit.draw(look, mood, PIXELS);
            }
            for (int a = 0; a < moods.length; a++) {
                for (int b = a + 1; b < moods.length; b++) {
                    assertTrue(differing(faces[a], faces[b]) > 20, moods[a] + " and " + moods[b]);
                }
            }
        }
    }

    private static Set<String> parts(FaceKit.Look look) {
        String g = look.woman ? "w " : "m ";
        Set<String> parts = new HashSet<>();
        parts.add(g + "shape " + look.shape);
        parts.add(g + "skin " + look.skin());
        parts.add(g + "hair " + look.hair);
        parts.add(g + "clothes " + look.clothes);
        parts.add(g + "glasses " + look.glasses());
        if (look.woman) {
            parts.add(g + "bindi " + look.bindi());
            parts.add(g + "earrings " + look.earrings());
            parts.add(g + "saree " + look.saree());
        } else {
            parts.add(g + "moustache " + look.moustache());
            parts.add(g + "cap " + look.cap());
        }
        return parts;
    }

    /** Whether this pixel and its four neighbours are one colour; {@code pixel} gets this one's. */
    private static boolean solid(Canvas canvas, int x, int y, Color pixel, Color next) {
        canvas.color(x, y, pixel);
        int[][] around = {{x - 1, y}, {x + 1, y}, {x, y - 1}, {x, y + 1}};
        for (int[] at : around) {
            canvas.color(at[0], at[1], next);
            if (next.a < 1 || !near(pixel, next)) {
                return false;
            }
        }
        return true;
    }

    private static boolean inPalette(Color pixel, List<Color> palette) {
        for (Color color : palette) {
            if (near(pixel, color)) {
                return true;
            }
        }
        return false;
    }

    private static boolean near(Color a, Color b) {
        float e = 0.5f / 255;
        return Math.abs(a.r - b.r) <= e && Math.abs(a.g - b.g) <= e && Math.abs(a.b - b.b) <= e;
    }

    private static void assertSame(Color expected, Color actual, String message) {
        assertTrue(near(expected, actual), message + ": " + actual + " is not " + expected);
    }

    private static int differing(Canvas a, Canvas b) {
        Color one = new Color();
        Color two = new Color();
        int count = 0;
        for (int y = 0; y < a.height; y++) {
            for (int x = 0; x < a.width; x++) {
                a.color(x, y, one);
                b.color(x, y, two);
                if (!one.equals(two)) {
                    count++;
                }
            }
        }
        return count;
    }

    private static List<Color> palette() throws IllegalAccessException {
        List<Color> colors = new ArrayList<>();
        for (Field field : Palette.class.getFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType() == Color.class) {
                colors.add((Color) field.get(null));
            }
        }
        return colors;
    }
}
