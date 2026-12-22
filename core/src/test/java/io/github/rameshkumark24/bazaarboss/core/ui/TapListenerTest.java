package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import org.junit.jupiter.api.Test;

/** A row's pressed look ends by itself, with frames drawn on demand (BUILD-PLAN K24; Phase 18). */
class TapListenerTest {

    private int taps;
    private int frames;
    private final TapListener listener = new TapListener(() -> taps++) {
        @Override
        void askForAFrame() {
            frames++;
        }
    };

    @Test
    void aQuickTap_asksForFrames_untilItsPressedLookEnds() throws InterruptedException {
        Actor row = new Actor();
        row.setSize(100, 72);
        InputEvent event = new InputEvent();
        event.setListenerActor(row);
        assertFalse(listener.isVisualPressed());
        listener.touchDown(event, 10, 10, 0, 0);
        assertTrue(listener.isVisualPressed());
        assertEquals(0, frames, "the finger's still down: its lifting draws the next frame");
        listener.touchUp(event, 10, 10, 0, 0);
        assertEquals(1, taps);
        assertTrue(listener.isVisualPressed(), "the look outlives a quick tap");
        assertEquals(1, frames);
        Thread.sleep(150);
        assertFalse(listener.isVisualPressed());
        assertEquals(1, frames, "and nothing's asked for once it's gone");
    }
}
