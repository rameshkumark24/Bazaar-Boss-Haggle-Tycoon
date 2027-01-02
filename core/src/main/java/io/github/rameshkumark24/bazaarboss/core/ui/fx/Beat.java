package io.github.rameshkumark24.bazaarboss.core.ui.fx;

import com.badlogic.gdx.Gdx;

/**
 * The time since something happened, which an effect draws itself from (PRD F23; Phase 30e). While it runs it asks for
 * the next frame; once it's over it asks for none, so nothing moves at rest (DV-5). An effect that mustn't move, with
 * "Remove animations" on, never starts one (DV-8).
 */
public final class Beat {

    private float time;
    private float length;

    /** From now, for this many seconds: again from the start if it was running. */
    public void start(float seconds) {
        time = 0;
        length = seconds;
        Gdx.graphics.requestRendering();
    }

    /** Over now, wherever it was. */
    public void end() {
        time = length;
    }

    public boolean running() {
        return time < length;
    }

    /** A frame went by. */
    public void pass(float delta) {
        if (running()) {
            time = Math.min(length, time + delta);
            Gdx.graphics.requestRendering();
        }
    }

    /** Seconds since it started. */
    public float seconds() {
        return time;
    }

    /** How much of it has gone, 0 to 1; 1 once it's over, or before it ever started. */
    public float share() {
        return length <= 0 ? 1 : time / length;
    }
}
