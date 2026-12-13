package io.github.rameshkumark24.bazaarboss.core.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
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

    /**
     * A wrapped line that finds its second line mid-frame invalidates its parents, and libGDX leaves the retry to
     * the parent, which drew first and won't lay out again this frame. Drawing on demand, nothing else may ask for
     * one, so the game must (code review 2026-12-10, finding 2: the history's collapse waited for a touch).
     */
    @Test
    void aLayoutLeftUnsettled_asksForAnotherFrame_untilItSettles() {
        Group root = new Group();
        WidgetGroup app = new WidgetGroup();
        WidgetGroup screens = new WidgetGroup();
        Wrapping screen = new Wrapping();
        root.addActor(app);
        app.addActor(screens);
        screens.addActor(screen);
        frame(app, screens, screen);
        assertFalse(screen.settled, "the retry was left to a parent that had already laid out");
        assertTrue(RenderOnDemand.needsAnotherFrame(app), "so the game asks for another frame");
        frame(app, screens, screen);
        assertTrue(screen.settled);
        assertFalse(RenderOnDemand.needsAnotherFrame(app), "and stops asking once it's settled");
    }

    /**
     * A dev overlay sits on the stage's root, a plain Group, and lays out its content inside its own layout, as
     * DevScreen and the dev menu do. A line that wraps there is retried by libGDX within the same frame, so the
     * overlay needs no extra frame (code review 2026-12-13, finding 3: checked, not a bug).
     */
    @Test
    void anOverlayOnTheRoot_settlesWithinItsOwnFrame() {
        Group root = new Group();
        Wrapping content = new Wrapping();
        WidgetGroup overlay = new WidgetGroup() {
            @Override
            public void layout() {
                content.validate();
            }
        };
        root.addActor(overlay);
        overlay.addActor(content);
        overlay.validate();
        assertTrue(content.settled, "the root isn't a WidgetGroup, so the overlay retried at once");
        assertFalse(RenderOnDemand.needsAnotherFrame(overlay));
    }

    /** One frame's layout, in draw order: each group validates before drawing its children. */
    private static void frame(WidgetGroup... drawOrder) {
        for (WidgetGroup group : drawOrder) {
            group.validate();
        }
    }

    /** A screen whose first layout finds a label wrapping to a second line, as DfLabel's does. */
    private static final class Wrapping extends WidgetGroup {
        private int layouts;
        boolean settled;

        @Override
        public void layout() {
            layouts++;
            if (layouts == 1) {
                invalidateHierarchy();
            } else {
                settled = true;
            }
        }
    }
}
