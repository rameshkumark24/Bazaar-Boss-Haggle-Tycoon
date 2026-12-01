package io.github.rameshkumark24.bazaarboss.core.app;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** The stage acts on the real frame time, but an idle spell counts as one frame (LLD §5; U4). */
class RenderOnDemandTest {

    @Test
    void aSlowFrameKeepsItsTime() {
        assertEquals(0.016f, RenderOnDemand.actTime(0.016f), 1e-6);
        assertEquals(0.05f, RenderOnDemand.actTime(0.05f), 1e-6);
        assertEquals(0.1f, RenderOnDemand.actTime(0.1f), 1e-6);
    }

    @Test
    void anIdleSpellCountsAsOneFrame() {
        assertEquals(1 / 60f, RenderOnDemand.actTime(0.11f), 1e-6);
        assertEquals(1 / 60f, RenderOnDemand.actTime(9f), 1e-6);
    }

    @Test
    void timeNeverRunsBackwards() {
        assertEquals(0, RenderOnDemand.actTime(-0.5f), 1e-6);
    }
}
