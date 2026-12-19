package io.github.rameshkumark24.bazaarboss.core.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import io.github.rameshkumark24.bazaarboss.core.platform.Insets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * APP-FLOW §1.7's table, in BackDispatcher, and the router under it (LLD §1.2): back never does anything
 * irreversible and never quits by accident. Plain scene2d actors, so no GL.
 */
class BackDispatcherTest {

    private final List<String> did = new ArrayList<>();
    private final Group layer = new Group();
    private final ScreenRouter router = new ScreenRouter(layer);
    private final FakeCards cards = new FakeCards();
    private final BackDispatcher back = new BackDispatcher(router, cards, () -> did.add("ask to leave the game"),
            () -> did.add("pause the haggle"), () -> did.add("close Inspect"), () -> did.add("leave the app"));

    @Test
    void aCardUp_takesItsOwnSafeChoice_andNothingElse() {
        router.root(new FakeScreen(ScreenRouter.Kind.HAGGLE));
        cards.showing = true;
        back.back();
        assertEquals(Arrays.asList("the card's safe choice"), did);
    }

    /** F15 AC6: the stall asks "Leave the game?"; it never quits by itself (Phase 14). */
    @Test
    void atTheStall_backAsksToLeave() {
        router.root(new FakeScreen(ScreenRouter.Kind.STALL));
        back.back();
        assertEquals(Arrays.asList("ask to leave the game"), did);
    }

    /** A customer's haggle over the stall (Phase 14): back pauses it, and never goes back to the stall. */
    @Test
    void onAHaggleOverTheStall_backPauses_andTheStallStaysUnder() {
        FakeScreen stall = new FakeScreen(ScreenRouter.Kind.STALL);
        router.root(stall);
        router.push(new FakeScreen(ScreenRouter.Kind.HAGGLE));
        back.back();
        assertEquals(Arrays.asList("pause the haggle"), did);
        assertEquals(Arrays.asList(ScreenRouter.Kind.STALL, ScreenRouter.Kind.HAGGLE), router.kinds());
    }

    @Test
    void onTheHaggle_backPauses() {
        router.root(new FakeScreen(ScreenRouter.Kind.HAGGLE));
        back.back();
        assertEquals(Arrays.asList("pause the haggle"), did);
    }

    @Test
    void onSettings_backGoesOneLevelUp_toTheScreenItWasOpenedFrom() {
        FakeScreen haggle = new FakeScreen(ScreenRouter.Kind.HAGGLE);
        router.root(haggle);
        router.push(new FakeScreen(ScreenRouter.Kind.SETTINGS));
        back.back();
        assertSame(haggle, router.top());
        assertEquals(1, haggle.shown, "the haggle shows its state again, still paused");
        assertTrue(did.isEmpty(), "nothing else happens");
    }

    @Test
    void onTheNewerSaveBlock_backLeavesTheApp() {
        router.root(new FakeScreen(ScreenRouter.Kind.NEWER_SAVE));
        back.back();
        assertEquals(Arrays.asList("leave the app"), did);
    }

    @Test
    void withNoScreenYet_backDoesNothing() {
        back.back();
        assertTrue(did.isEmpty());
    }

    @Test
    void onlyTheTopScreenIsOnItsLayer_andTheOneUnderKeepsItsPlace() {
        FakeScreen haggle = new FakeScreen(ScreenRouter.Kind.HAGGLE);
        FakeScreen settings = new FakeScreen(ScreenRouter.Kind.SETTINGS);
        int[] changes = {0};
        router.onChange(() -> changes[0]++);
        router.root(haggle);
        assertEquals(0, changes[0], "a root's own card stays");
        router.push(settings);
        assertNull(haggle.actor().getParent());
        assertSame(layer, settings.actor().getParent());
        assertEquals(Arrays.asList(ScreenRouter.Kind.HAGGLE, ScreenRouter.Kind.SETTINGS), router.kinds());
        assertTrue(router.pop());
        assertSame(layer, haggle.actor().getParent());
        assertNull(settings.actor().getParent());
        assertEquals(2, changes[0], "the cards go on a push and on a pop");
        assertFalse(router.pop(), "the root never goes this way");
    }

    private final class FakeCards implements BackDispatcher.Cards {
        boolean showing;

        @Override
        public boolean isShowing() {
            return showing;
        }

        @Override
        public void back() {
            did.add("the card's safe choice");
        }
    }

    private static final class FakeScreen implements ScreenRouter.Screen {
        private final Actor actor = new Actor();
        private final ScreenRouter.Kind kind;
        int shown;

        FakeScreen(ScreenRouter.Kind kind) {
            this.kind = kind;
        }

        @Override
        public Actor actor() {
            return actor;
        }

        @Override
        public ScreenRouter.Kind kind() {
            return kind;
        }

        @Override
        public void setInsets(Insets insets) {
        }

        @Override
        public void shown() {
            shown++;
        }
    }
}
