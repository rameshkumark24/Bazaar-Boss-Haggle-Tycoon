package io.github.rameshkumark24.bazaarboss.core.art;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.graphics.Color;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.logic.game.TimeOfDay;
import java.util.EnumMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

/**
 * The light behind the screens (DESIGN §2.3; Phase 30h). {@code palette.py} proves the words against each hour's
 * {@code -light} colour: that's only worth anything if no point of the picture is ever lighter than it.
 */
class LightArtTest {

    /** A 411 × 914 dp phone's picture. */
    private static final int WIDTH = 69;
    private static final int HEIGHT = 153;

    private final Map<TimeOfDay, Color> lights = new EnumMap<>(TimeOfDay.class);

    @BeforeEach
    void theRoles() {
        lights.put(TimeOfDay.MORNING, Palette.MORNING_LIGHT);
        lights.put(TimeOfDay.DAY, Palette.DAY_LIGHT);
        lights.put(TimeOfDay.AFTERNOON, Palette.AFTERNOON_LIGHT);
        lights.put(TimeOfDay.DUSK, Palette.DUSK_LIGHT);
    }

    @Test
    void noPointIsLighterThanItsLight_andNoneIsTooBrightToHold() {
        Color pixel = new Color();
        for (TimeOfDay time : TimeOfDay.values()) {
            Canvas canvas = LightArt.draw(time, WIDTH, HEIGHT);
            double most = luminance(lights.get(time));
            double lightest = 0;
            for (int y = 0; y < HEIGHT; y++) {
                for (int x = 0; x < WIDTH; x++) {
                    canvas.color(x, y, pixel);
                    assertEquals(1, pixel.a, "opaque: nothing is under it");
                    assertTrue(Math.max(pixel.r, Math.max(pixel.g, pixel.b)) < 1, time + ": held brighter than a byte");
                    seen(pixel);
                    lightest = Math.max(lightest, luminance(pixel));
                }
            }
            assertTrue(lightest <= most + 1e-6, time + ": a point is lighter than its light");
            assertTrue(lightest > most * 0.8, time + ": its light is hardly there");
        }
    }

    /** Morning comes in from the left, the afternoon from the right, noon and the lamp from over the middle. */
    @Test
    void eachHoursLight_comesFromItsOwnSide() {
        assertTrue(brightest(TimeOfDay.MORNING) < WIDTH / 3);
        assertTrue(brightest(TimeOfDay.AFTERNOON) > 2 * WIDTH / 3);
        assertEquals(WIDTH / 2f, brightest(TimeOfDay.DAY), WIDTH / 6f);
        assertEquals(WIDTH / 2f, brightest(TimeOfDay.DUSK), WIDTH / 6f);
    }

    /** Down where the panel starts, every hour is the same night: nothing tells the panel's own colours apart. */
    @Test
    void theFloorIsTheSame_atEveryHour() {
        Color pixel = new Color();
        for (TimeOfDay time : TimeOfDay.values()) {
            LightArt.draw(time, WIDTH, HEIGHT).color(WIDTH / 2, HEIGHT - 1, pixel);
            seen(pixel);
            assertTrue(luminance(pixel) <= luminance(Palette.SURFACE) * 1.05, time + " lights the floor");
        }
    }

    /** The column of the lightest point in the top third, where the light falls. */
    private static int brightest(TimeOfDay time) {
        Canvas canvas = LightArt.draw(time, WIDTH, HEIGHT);
        Color pixel = new Color();
        int at = 0;
        double most = 0;
        for (int y = 0; y < HEIGHT / 3; y++) {
            for (int x = 0; x < WIDTH; x++) {
                double here = luminance(canvas.color(x, y, pixel));
                if (here > most) {
                    most = here;
                    at = x;
                }
            }
        }
        return at;
    }

    /** As the shader shows it. */
    private static void seen(Color pixel) {
        pixel.r /= LightArt.GAIN;
        pixel.g /= LightArt.GAIN;
        pixel.b /= LightArt.GAIN;
    }

    /** WCAG's relative luminance, as palette.py works it out. */
    private static double luminance(Color color) {
        return 0.2126 * linear(color.r) + 0.7152 * linear(color.g) + 0.0722 * linear(color.b);
    }

    private static double linear(double channel) {
        return channel <= 0.04045 ? channel / 12.92 : Math.pow((channel + 0.055) / 1.055, 2.4);
    }
}
