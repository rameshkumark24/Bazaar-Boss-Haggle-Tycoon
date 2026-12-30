package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** How one screen gives way to the next (DESIGN §4), and what's left of it with "Remove animations" on (DV-8). */
class ScreenLayerTest {

    private static final float HAIR = 0.001f;

    private FakeGl gl;
    private float animatorScale = 1;
    private Stage stage;
    private ScreenLayer layer;
    private final FakeScreen stall = new FakeScreen();
    private final FakeScreen haggle = new FakeScreen();
    private final FakeScreen settings = new FakeScreen();

    @BeforeEach
    void aLayer() {
        gl = new FakeGl();
        layer = new ScreenLayer(new Motion(() -> animatorScale));
        stage = new Stage(new ScreenViewport(), FakeGl.batch(() -> { }));
        stage.addActor(layer);
    }

    @AfterEach
    void putBack() {
        gl.close();
    }

    @Test
    void theFirstScreen_isSimplyThere() {
        layer.change(stall);
        assertInPlace(stall);
        frame(0.01f);
        assertInPlace(stall);
    }

    /** As a launch does: the stall, then the haggle the save says, before anything is drawn. */
    @Test
    void screensPutOnBeforeTheFirstFrame_neverMove() {
        layer.change(stall);
        layer.change(haggle);
        assertNull(stall.getParent(), "nobody saw it");
        assertInPlace(haggle);
    }

    @Test
    void theNextScreenFadesInAndGrows_whileTheLastFadesOutUnderIt() {
        shown(stall);
        layer.change(haggle);
        assertEquals(0, haggle.getColor().a);
        assertEquals(0.95f, haggle.getScaleX());
        assertTrue(layer.getChildren().indexOf(stall.getParent(), true) < layer.getChildren().indexOf(haggle, true));

        frame(0.075f);
        assertTrue(haggle.getColor().a > 0 && haggle.getColor().a < 1);
        assertTrue(haggle.getScaleX() > 0.95f && haggle.getScaleX() < 1);
        assertEquals(0.5f, stall.getParent().getColor().a, HAIR, "half way through its 150 ms");

        frame(0.08f);
        assertNull(stall.getParent(), "gone after 150 ms");
        assertTrue(haggle.getColor().a < 1);
        int laidOut = haggle.layouts;
        frame(0.07f);
        assertInPlace(haggle);
        assertTrue(haggle.layouts > laidOut, "measured again in its place");
        assertInPlace(stall);
    }

    @Test
    void withAnimationsOff_bothOnlyFade_in100ms() {
        animatorScale = 0;
        shown(stall);
        layer.change(haggle);
        assertEquals(0, haggle.getColor().a);
        assertEquals(1, haggle.getScaleX());
        frame(0.05f);
        assertTrue(haggle.getColor().a > 0 && haggle.getColor().a < 1);
        assertEquals(1, haggle.getScaleX());
        assertEquals(1, stall.getScaleX());
        assertEquals(0.5f, stall.getParent().getColor().a, HAIR);
        frame(0.051f);
        assertInPlace(haggle);
        assertNull(stall.getParent());
    }

    @Test
    void onlyTheNewScreenTakesTaps_fromItsFirstFrame_andTheOldOnesTimeStandsStill() {
        shown(stall);
        layer.change(haggle);
        assertTrue(ScreenLayer.onTop(haggle));
        assertFalse(ScreenLayer.onTop(stall), "a card of its own waits for it to come back");
        int acts = stall.acts;
        frame(0.01f);
        assertEquals(acts, stall.acts);
        assertSame(haggle, layer.hit(5, 5, true));
        haggle.setVisible(false);
        assertFalse(stall == layer.hit(5, 5, true));
    }

    @Test
    void aChangeInTheMiddleOfAnother_startsTheNextAtOnce_fromWhereTheScreenHadGot() {
        shown(stall);
        layer.change(haggle);
        frame(0.05f);
        float gotTo = haggle.getColor().a;
        layer.change(settings);
        assertNull(stall.getParent(), "only one fades out at a time");
        assertEquals(gotTo, haggle.getColor().a, "no flash back to whole");
        assertEquals(0, settings.getColor().a);
        frame(0.16f);
        frame(0.1f);
        assertInPlace(settings);
        assertInPlace(haggle);
    }

    @Test
    void backToTheScreenThatIsStillFadingOut_isWholeAgain() {
        shown(stall);
        layer.change(haggle);
        frame(0.05f);
        layer.change(stall);
        assertTrue(ScreenLayer.onTop(stall));
        frame(0.16f);
        frame(0.1f);
        assertInPlace(stall);
        assertNull(haggle.getParent());
    }

    /** The Reveal closes and Sort opens: the stall between them is never drawn, and the bag fades into Sort. */
    @Test
    void aScreenPassedThroughWithinAFrame_isNeverSeen() {
        shown(haggle);
        layer.change(stall);
        layer.change(settings);
        assertNull(stall.getParent());
        assertFalse(ScreenLayer.onTop(haggle));
        assertTrue(haggle.getParent() != null, "the one the player saw fades out");
        assertEquals(0, settings.getColor().a);
        assertInPlace(stall);
    }

    @Test
    void everyFrameOfTheChangeAsksForTheNext_andThenItRests() {
        shown(stall);
        layer.change(haggle);
        int asked = gl.framesAskedFor();
        frame(0.1f);
        assertTrue(gl.framesAskedFor() > asked);
        frame(0.13f);
        asked = gl.framesAskedFor();
        frame(0.1f);
        assertEquals(asked, gl.framesAskedFor(), "drawn on demand again");
    }

    private void shown(Actor screen) {
        layer.change(screen);
        frame(0.01f);
    }

    /** One frame, as the game draws it. The stage is 1 × 1 on the JVM, so the layer has its size from here. */
    private void frame(float seconds) {
        stage.act(seconds);
        layer.setFillParent(false);
        layer.setSize(300, 600);
        stage.getRoot().draw(stage.getBatch(), 1);
    }

    private static void assertInPlace(Actor screen) {
        assertEquals(1, screen.getColor().a);
        assertEquals(1, screen.getScaleX());
    }

    private static final class FakeScreen extends WidgetGroup {
        private int layouts;
        private int acts;

        FakeScreen() {
            setFillParent(true);
        }

        @Override
        public void act(float delta) {
            super.act(delta);
            acts++;
        }

        @Override
        public void layout() {
            layouts++;
        }

        /** A tap anywhere on it is its own. */
        @Override
        public Actor hit(float x, float y, boolean touchable) {
            return isVisible() ? this : null;
        }
    }
}
