package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.scenes.scene2d.utils.Layout;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;

/**
 * The layer the top screen is on, and how one screen gives way to the next (DESIGN §4; Phase 23a): the new one fades
 * in and grows from 0.95 in 220 ms, over the old one fading out in 150 ms. With "Remove animations" on, both only fade,
 * in 100 ms (DV-8). Nothing waits on it: the new screen takes taps from its first frame, the old one takes none, and a
 * change in the middle of another starts the next at once. A launch's first screen is simply there.
 */
public final class ScreenLayer extends WidgetGroup {

    private final Motion motion;
    /** The screen on top: this layer's last child. */
    private Actor current;
    /** Whether the player has seen it: one put on and replaced within a frame was never there. */
    private boolean seen;
    /** The screen fading out under it, or null. */
    private Leaving leaving;
    /** Since the change; {@link #enterFor} once the new screen is in place. */
    private float time;
    private float enterFor;
    private float leaveFor;
    private float enterScale = 1;

    public ScreenLayer(Motion motion) {
        this.motion = motion;
        setFillParent(true);
    }

    /** Whether this screen is on the top of the stack: not taken off, nor fading out. */
    public static boolean onTop(Actor screen) {
        return screen.getParent() != null && !(screen.getParent() instanceof Leaving);
    }

    /** This screen in place of the one that's up, if any. */
    public void change(Actor next) {
        if (current != null && seen) {
            stopLeaving();
            leaving = new Leaving(current);
            addActor(leaving);
        } else if (current != null) {
            settle(current);
            current.remove();
        }
        if (leaving != null && next.getParent() == leaving) {
            stopLeaving();
        }
        current = next;
        seen = false;
        addActor(next);
        time = 0;
        enterFor = leaving == null ? 0 : motion.fade(Motion.SCREEN_IN);
        leaveFor = motion.fade(Motion.CARD_OUT);
        enterScale = motion.enterScale();
        apply();
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (time < enterFor) {
            time = Math.min(enterFor, time + delta);
            if (time >= leaveFor) {
                stopLeaving();
            }
            apply();
            Gdx.graphics.requestRendering();
            if (time >= enterFor && current instanceof Layout) {
                // Laid out once more in its place: what a screen measures in screen pixels, as the haggle does its
                // slider for the back gesture, was measured while it was small.
                ((Layout) current).invalidate();
            }
        }
    }

    @Override
    public void layout() {
        if (current != null) {
            current.setOrigin(getWidth() / 2, getHeight() / 2);
        }
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
        seen = true;
    }

    /** The two screens as they look this far into the change. */
    private void apply() {
        float arrived = time >= enterFor ? 1 : Motion.IN.apply(time / enterFor);
        current.getColor().a = arrived;
        current.setScale(enterScale + (1 - enterScale) * arrived);
        if (leaving != null) {
            leaving.getColor().a = 1 - Motion.OUT.apply(Math.min(1, time / leaveFor));
        }
    }

    /** Whole and full size again, for when this screen comes back. */
    private static void settle(Actor screen) {
        screen.getColor().a = 1;
        screen.setScale(1);
    }

    /** The screen fading out is gone. */
    private void stopLeaving() {
        if (leaving != null) {
            settle(leaving.getChild(0));
            leaving.clearChildren();
            leaving.remove();
            leaving = null;
        }
    }

    /**
     * Holds the screen on its way out as the player last saw it, part way in if that's how far it was: it takes no
     * taps, and its time stands still.
     */
    private static final class Leaving extends WidgetGroup {

        Leaving(Actor screen) {
            setFillParent(true);
            setTouchable(Touchable.disabled);
            addActor(screen);
        }

        @Override
        public void act(float delta) {
            // Its screen's clocks, an auction's or the bag's, stopped when the next screen came.
        }
    }
}
