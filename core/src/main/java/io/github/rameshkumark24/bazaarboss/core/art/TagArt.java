package io.github.rameshkumark24.bazaarboss.core.art;

import com.badlogic.gdx.graphics.Color;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Radius;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Surfaces;

/**
 * The paper price tag (DESIGN §2.7, component 4): scene-paper, its left corners cut to a notch with a hole
 * for the string, the right corners at radius 4, casting shadow-raised. The paper is drawn at the screen's
 * density, the shadow at the shadows' own.
 */
public final class TagArt {

    /** How deep the notch cuts into each left corner, in dp. */
    public static final float NOTCH = 16;
    /** The string's hole, in dp: its radius, and how far in from the tip its centre sits. */
    static final float HOLE = 3;
    public static final float HOLE_IN = 12;

    private TagArt() {
    }

    /** How far the shadow's drawing reaches past the tag on every side, in dp: its blur and its drop. */
    public static float margin(float sigma) {
        return 3 * sigma + Surfaces.SHADOW_Y;
    }

    /**
     * The paper, {@code width} × {@code height} dp at this density, inside a one-pixel border that holds its
     * edge's ramp. Drawn whole, never stretched: a stretched tag would stretch its hole.
     */
    public static Canvas paper(float width, float height, float density) {
        float border = 1 / density;
        Canvas canvas = new Canvas((int) Math.ceil(width * density) + 2, (int) Math.ceil(height * density) + 2)
                .units(density);
        return canvas.fill(shape(border, border, width, height), Palette.SCENE_PAPER);
    }

    /**
     * Its shadow, shadow-raised: the same outline dropped 8 dp and blurred, with {@link #margin} all round, at
     * a few pixels per dp; a blur this soft holds nothing finer.
     */
    public static Canvas shadow(float width, float height, float pixelsPerDp, float sigma) {
        float margin = margin(sigma);
        Canvas canvas = new Canvas((int) Math.ceil((width + 2 * margin) * pixelsPerDp),
                (int) Math.ceil((height + 2 * margin) * pixelsPerDp)).units(pixelsPerDp);
        Color shadow = new Color(Palette.SHADOW);
        shadow.a = Surfaces.SHADOW_ALPHA;
        return canvas.fill(shape(margin, margin + Surfaces.SHADOW_Y, width, height), shadow).blurAlpha(sigma, shadow);
    }

    /** The tag's outline with its top left corner here: notched on the left, rounded on the right, holed. */
    static Shape shape(float left, float top, float width, float height) {
        float notch = Math.min(NOTCH, height / 2);
        float right = left + width;
        float bottom = top + height;
        Shape body = Shapes.both(Shapes.roundRect(left, top, right, bottom, Radius.R4),
                Shapes.polygon(left + notch, top, right, top, right, bottom, left + notch, bottom, left,
                        bottom - notch, left, top + notch));
        return Shapes.minus(body, Shapes.circle(left + HOLE_IN, top + height / 2, HOLE));
    }
}
