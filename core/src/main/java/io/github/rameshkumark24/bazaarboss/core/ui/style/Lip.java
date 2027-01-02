package io.github.rameshkumark24.bazaarboss.core.ui.style;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.utils.BaseDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;

/**
 * What a tap presses (DESIGN §2.4, "The lip"; Phase 30h): a radius-8 face that stands a little higher than its foot, so
 * the foot shows under it as a lip. Both are inside the bounds it's drawn in: nothing is bigger for having one.
 */
public final class Lip extends BaseDrawable {

    /** How much higher the face stands than its foot, in dp. */
    public static final float HIGH = Space.S4;

    private final Drawable face;
    /** Null where nothing shows under the face. */
    private final Drawable foot;
    private final float up;

    private Lip(Drawables drawables, Color face, Color foot, float up) {
        this.face = drawables.rounded(Radius.R8, face);
        this.foot = foot == null ? null : drawables.rounded(Radius.R8, foot);
        this.up = up;
    }

    /** The face, standing on its foot. */
    public static Lip standing(Drawables drawables, Color face, Color foot) {
        return new Lip(drawables, face, foot, HIGH);
    }

    /** The face, pressed down onto its foot: none of that shows. */
    public static Lip pressed(Drawables drawables, Color face) {
        return new Lip(drawables, face, null, 0);
    }

    /** The face where it stands, with nothing under it: a tap does nothing. */
    public static Lip alone(Drawables drawables, Color face) {
        return new Lip(drawables, face, null, HIGH);
    }

    @Override
    public void draw(Batch batch, float x, float y, float width, float height) {
        if (foot != null) {
            foot.draw(batch, x, y, width, height - HIGH);
        }
        face.draw(batch, x, y + up, width, height - HIGH);
    }
}
