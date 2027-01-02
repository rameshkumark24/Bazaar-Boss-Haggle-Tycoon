package io.github.rameshkumark24.bazaarboss.core.ui.fx;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;

/**
 * One of several things that come one after another (DESIGN §4; Phase 30e): the parts of the day's accounts, the
 * customers waiting at the stall. It rises the last few dp into its place as it fades in. They share one {@link Beat},
 * so a screen drawn again halfway goes on from there. Its place, and every tap on it, is there from the start.
 */
public final class Arriving extends Container<Actor> {

    private final Beat beat;
    private final float after;

    /**
     * @param beat the time since the first of them came; its screen passes the frames on to it
     * @param after how long after that this one comes, in seconds
     */
    public Arriving(Actor actor, Beat beat, float after) {
        super(actor);
        this.beat = beat;
        this.after = after;
        fillX();
    }

    /** How long a beat must run for this many to come, this far apart. */
    public static float length(int count, float apart) {
        return Math.max(0, count - 1) * apart + Motion.ARRIVE;
    }

    /** How far it has come, 0 to 1. */
    float arrived() {
        if (!beat.running()) {
            return 1;
        }
        return Motion.IN.apply(Math.max(0, Math.min(1, (beat.seconds() - after) / Motion.ARRIVE)));
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        float arrived = arrived();
        if (arrived >= 1) {
            super.draw(batch, parentAlpha);
            return;
        }
        // Drawn lower than its place, which the layout never hears of.
        float place = getY();
        setY(place - (1 - arrived) * Motion.ARRIVE_RISE);
        super.draw(batch, parentAlpha * arrived);
        setY(place);
    }
}
