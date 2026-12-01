package io.github.rameshkumark24.bazaarboss.core.art;

import com.badlogic.gdx.graphics.Color;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Radius;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Surfaces;

/**
 * The paper price tag (DESIGN §2.7, component 4): scene-paper, its left corners cut to a notch with a hole
 * for the string, the right corners at radius 4, casting shadow-raised. Drawn whole, shadow included, at the
 * tag's own size: a stretched tag would stretch its hole.
 */
public final class TagArt {

    /** How deep the notch cuts into each left corner, in dp. */
    public static final float NOTCH = 16;
    /** The string's hole, in dp: its radius, and how far in from the tip its centre sits. */
    static final float HOLE = 3;
    static final float HOLE_IN = 12;

    private TagArt() {
    }

    /** How far the drawing reaches past the tag on every side, in dp: the shadow's blur and its drop. */
    public static float margin(float sigma) {
        return 3 * sigma + Surfaces.SHADOW_Y;
    }

    /**
     * The tag, {@code width} × {@code height} dp, with its shadow around it: the canvas is the tag grown by
     * {@link #margin} on every side, in pixels at this density.
     */
    public static Canvas draw(float width, float height, float density, float sigma) {
        float margin = margin(sigma);
        int pixelsWide = (int) Math.ceil((width + 2 * margin) * density);
        int pixelsHigh = (int) Math.ceil((height + 2 * margin) * density);
        Canvas canvas = new Canvas(pixelsWide, pixelsHigh).units(density);
        Color shadow = new Color(Palette.SHADOW);
        shadow.a = Surfaces.SHADOW_ALPHA;
        canvas.fill(shape(margin, margin + Surfaces.SHADOW_Y, width, height), shadow).blur(sigma);
        canvas.fill(shape(margin, margin, width, height), Palette.SCENE_PAPER);
        return canvas;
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
