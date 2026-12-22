package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;

/**
 * The game's one motion moment (DESIGN §4; Phase 18): what it holds falls into its place, from 24 dp above it, 0.95
 * scale and transparent, in 280 ms with ease-out. With Android's animations off it only fades, in 100 ms. Its place
 * is laid out from the start, so nothing under it moves. {@link #finish} puts it there at once: no animation ever
 * holds up the next tap.
 */
public final class DropIn extends Container<Actor> {

    private final boolean moves;
    private final float duration;
    private float time;

    /** @param animatorScale Android's animator duration scale: 0 is "Remove animations" */
    public DropIn(Actor actor, float animatorScale) {
        super(actor);
        moves = animatorScale > 0;
        duration = moves ? Motion.REVEAL_ITEM : Motion.FADE_REDUCED;
        fillX();
        setTransform(true);
        apply();
    }

    /** In its place now. */
    public void finish() {
        time = duration;
        apply();
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (time < duration) {
            time = Math.min(duration, time + delta);
            apply();
            Gdx.graphics.requestRendering();
        }
    }

    @Override
    public void layout() {
        super.layout();
        setOrigin(getWidth() / 2, getHeight() / 2);
        apply();
    }

    private void apply() {
        float arrived = time >= duration ? 1 : Motion.IN.apply(time / duration);
        getColor().a = arrived;
        if (moves) {
            setScale(Motion.ENTER_SCALE + (1 - Motion.ENTER_SCALE) * arrived);
            getActor().setY((1 - arrived) * Motion.REVEAL_FALL);
        }
    }
}
