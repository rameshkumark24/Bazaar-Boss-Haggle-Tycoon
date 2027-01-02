package io.github.rameshkumark24.bazaarboss.core.art;

import com.badlogic.gdx.graphics.Color;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.logic.game.TimeOfDay;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * The light on the stall's back wall at one hour of the market day (PRD F23; DESIGN §2.3, §2.4; Phase 30h): one soft
 * pool, from a source off the screen by day and a lamp over the customer at dusk. Daylight has faint shafts in it, as
 * through cloth. Below, the wall falls away to {@code surface}, and the edges are darker. Every point is a mix of the
 * hour's light, its wall, {@code surface} and {@code scene-edge}, so none is lighter than the light itself, which is
 * what {@code palette.py} checks the words against.
 *
 * <p>It's drawn small, a pixel for about {@link #DP} dp, and stretched: light holds nothing finer. But a colour this
 * dark takes many of the screen's pixels to move one step of its 255, and stretched as it is those steps show as bands.
 * So the picture holds every colour {@link #GAIN} times as bright, which is as many more steps, and what draws it turns
 * it down again, with a grain of under one step ({@code core.ui.Backdrop}; TRD TD-42).
 */
public final class LightArt {

    /** One pixel of the picture stands for about this many dp. */
    public static final int DP = 6;
    /** How many times as bright as it's seen: the lightest channel of the four lights is 0.37. */
    public static final float GAIN = 2.5f;

    /** The wall has become {@code surface} this far down. */
    private static final float FLOOR = 0.85f;
    /** The dark edges: an oval round the middle, this far across and down, from here to there, at most this much. */
    private static final float EDGE_ACROSS = 0.72f;
    private static final float EDGE_DOWN = 0.78f;
    private static final float EDGE_FROM = 0.55f;
    private static final float EDGE_TO = 1.25f;
    private static final float EDGE_MOST = 0.7f;

    private LightArt() {
    }

    /** One hour's colours, where its pool falls, and the shafts in it; all in shares of the screen, from its top left. */
    private static final class Hour {
        final Color light;
        final Color wall;
        final float x;
        final float y;
        final float wide;
        final float high;
        /** Where the shafts come from, how many there are, and how much of the light is gone between them. */
        private float fromX;
        private float fromY;
        private float shafts;
        private float between;

        Hour(Color light, Color wall, float x, float y, float wide, float high) {
            this.light = light;
            this.wall = wall;
            this.x = x;
            this.y = y;
            this.wide = wide;
            this.high = high;
        }

        Hour shafts(float fromX, float fromY, float shafts, float between) {
            this.fromX = fromX;
            this.fromY = fromY;
            this.shafts = shafts;
            this.between = between;
            return this;
        }

        /** How much of the light falls here, 0 to 1. */
        float falls(float across, float down, float tall) {
            float dx = (across - x) / wide;
            float dy = (down - y) / high;
            double pool = Math.exp(-(dx * dx + dy * dy));
            if (between > 0) {
                double angle = Math.atan2((down - fromY) * tall, across - fromX);
                // Two waves that don't keep step: no shaft is as wide as the next.
                double shaft = 0.5 + 0.5 * Math.sin(angle * shafts) * Math.sin(angle * shafts * 0.37 + 1.3);
                pool *= 1 - between * (1 - shaft);
            }
            return (float) pool;
        }
    }

    private static Hour hour(TimeOfDay time) {
        switch (time) {
            case MORNING:
                return new Hour(Palette.MORNING_LIGHT, Palette.MORNING_WALL, 0.14f, 0.14f, 0.80f, 0.36f)
                        .shafts(-0.25f, -0.05f, 26, 0.35f);
            case DAY:
                return new Hour(Palette.DAY_LIGHT, Palette.DAY_WALL, 0.50f, 0.12f, 0.85f, 0.38f)
                        .shafts(0.50f, -0.25f, 22, 0.25f);
            case AFTERNOON:
                return new Hour(Palette.AFTERNOON_LIGHT, Palette.AFTERNOON_WALL, 0.88f, 0.17f, 0.80f, 0.36f)
                        .shafts(1.25f, -0.05f, 26, 0.35f);
            case DUSK:
                return new Hour(Palette.DUSK_LIGHT, Palette.DUSK_WALL, 0.50f, 0.17f, 0.55f, 0.22f);
            default:
                throw new IllegalArgumentException("no light for " + time);
        }
    }


    /** The picture, this many pixels, every colour {@link #GAIN} times as bright as it's seen. */
    public static Canvas draw(TimeOfDay time, int width, int height) {
        Check.arg(width > 1 && height > 1, "too small to hold a light: " + width + " × " + height);
        Hour hour = hour(time);
        float tall = (float) height / width;
        return new Canvas(width, height).paint((across, down, out) -> {
            out[0] = hour.wall.r;
            out[1] = hour.wall.g;
            out[2] = hour.wall.b;
            mix(out, Palette.SURFACE, smooth(0, FLOOR, down));
            mix(out, hour.light, hour.falls(across, down, tall));
            double dx = (across - 0.5) / EDGE_ACROSS;
            double dy = (down - 0.42) / EDGE_DOWN;
            mix(out, Palette.SCENE_EDGE, EDGE_MOST * smooth(EDGE_FROM, EDGE_TO, (float) Math.sqrt(dx * dx + dy * dy)));
            for (int i = 0; i < 3; i++) {
                out[i] *= GAIN;
            }
        });
    }

    private static void mix(float[] color, Color toward, float share) {
        color[0] += (toward.r - color[0]) * share;
        color[1] += (toward.g - color[1]) * share;
        color[2] += (toward.b - color[2]) * share;
    }

    /** From 0 at {@code from} to 1 at {@code to}, with no corner at either. */
    private static float smooth(float from, float to, float at) {
        float t = Math.max(0, Math.min(1, (at - from) / (to - from)));
        return t * t * (3 - 2 * t);
    }
}
