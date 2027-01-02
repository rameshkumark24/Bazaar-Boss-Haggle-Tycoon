package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Lip;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Radius;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;

/**
 * A tile on the counter: a display slot, a voice, an item of a won lot. One that a tap does something to stands on a lip,
 * as a button does, and under the finger all of it goes down onto its foot (DESIGN §2.4; Phase 30h); one that takes no
 * tap lies flat. The chosen one has the selected item's border round its face. What's on it is its own.
 */
public abstract class TapTile extends Table {

    private final Motion motion;
    /** Taking no tap; on its lip; pressed, which the whole tile's going down puts on its foot; and pressed, kept up. */
    private final Drawable flat;
    private final Drawable standing;
    private final Drawable down;
    private final Drawable held;
    private final Drawable border;
    private TapListener tap;
    private boolean chosen;
    /** Whether it's drawn pressed, this frame. */
    private boolean pressed;

    protected TapTile(Styles styles, Color face, Color pressedFace) {
        motion = styles.motion;
        flat = styles.drawables.rounded(Radius.R8, face);
        standing = Lip.standing(styles.drawables, face, Palette.SURFACE_LIP);
        down = Lip.alone(styles.drawables, pressedFace);
        held = Lip.standing(styles.drawables, pressedFace, Palette.SURFACE_LIP);
        border = styles.drawables.border(Palette.TEXT);
        setTouchable(Touchable.disabled);
    }

    /** A tap on it is heard by this: from here on it stands on its lip. */
    protected final void taps(TapListener listener) {
        tap = listener;
        addListener(listener);
        setTouchable(Touchable.enabled);
    }

    /** With the selected item's border, or not. */
    protected final void choose(boolean chosen) {
        this.chosen = chosen;
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        pressed = tap != null && tap.isVisualPressed();
        float lower = pressed && motion.moves() ? Lip.HIGH : 0;
        moveBy(0, -lower);
        super.draw(batch, parentAlpha);
        moveBy(0, lower);
    }

    @Override
    protected final void drawBackground(Batch batch, float parentAlpha, float x, float y) {
        batch.setColor(getColor().r, getColor().g, getColor().b, getColor().a * parentAlpha);
        // With "Remove animations" a pressed tile stays up, in its pressed colour.
        Drawable now = tap == null ? flat : !pressed ? standing : motion.moves() ? down : held;
        now.draw(batch, x, y, getWidth(), getHeight());
        if (chosen) {
            float foot = tap == null ? 0 : Lip.HIGH;
            border.draw(batch, x, y + foot, getWidth(), getHeight() - foot);
        }
    }
}
