package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.ui.fx.Petals;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import java.io.File;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** How a card comes, goes and gives way to the next (DESIGN §4), and with "Remove animations" on (DV-8). */
class ModalLayerTest {

    @TempDir
    File folder;

    private FakeGl gl;
    private float animatorScale = 1;
    private Styles styles;
    private Stage stage;
    private ModalLayer layer;
    private ModalCard deal;
    private ModalCard welcome;

    @BeforeEach
    void aLayer() throws IOException {
        gl = new FakeGl();
        styles = FakeGl.styles(folder, new Motion(() -> animatorScale));
        layer = new ModalLayer(styles);
        stage = new Stage(new ScreenViewport(), FakeGl.batch(() -> { }));
        stage.addActor(layer);
        deal = new ModalCard(styles, "x").done();
        welcome = new ModalCard(styles, "x").done();
    }

    @AfterEach
    void putBack() {
        gl.close();
    }

    @Test
    void aCard_fadesInAndGrows_andGoesTheSameWay() {
        layer.show(deal);
        assertEquals(0, deal.getColor().a);
        assertEquals(0.95f, deal.getScaleX());
        frames(0.3f);
        assertInPlace(deal);
        assertEquals(1, scrim().getColor().a);

        layer.hide(null);
        assertFalse(layer.isShowing());
        assertEquals(Touchable.disabled, layer.getTouchable(), "taps go through at once");
        frames(0.1f);
        assertTrue(deal.getColor().a > 0 && deal.getColor().a < 1);
        assertTrue(deal.getScaleX() < 1);
        frames(0.1f);
        assertNull(deal.getParent());
        assertFalse(layer.isVisible());
    }

    /** "Deal done", then "Welcome back": the screen behind never flashes up between them. */
    @Test
    void aCardAfterACard_fadesInAsTheFirstFadesOut_overAScrimThatStays() {
        up(deal);
        layer.hide(() -> layer.show(welcome));
        assertTrue(layer.isShowing());
        assertEquals(Touchable.enabled, layer.getTouchable());
        assertEquals(Touchable.disabled, deal.getTouchable(), "the one going takes no taps");
        assertSame(welcome, layer.getChildren().peek(), "the new one is on top");
        frames(0.1f);
        assertEquals(1, scrim().getColor().a);
        assertTrue(deal.getColor().a > 0 && deal.getColor().a < 1);
        assertTrue(welcome.getColor().a > 0 && welcome.getColor().a < 1);
        frames(0.2f);
        assertNull(deal.getParent());
        assertInPlace(welcome);
        assertTrue(layer.isVisible());
    }

    @Test
    void withAnimationsOff_theyOnlyFade_in100ms() {
        animatorScale = 0;
        up(deal);
        layer.show(welcome);
        assertEquals(1, welcome.getScaleX());
        frames(0.05f);
        assertTrue(deal.getColor().a > 0 && deal.getColor().a < 1);
        assertEquals(1, deal.getScaleX());
        assertEquals(1, welcome.getScaleX());
        assertEquals(1, scrim().getColor().a);
        frames(0.08f);
        assertNull(deal.getParent());
        assertInPlace(welcome);
    }

    /** Pause, its Resume, and Pause again before it had gone: the same card, whole again. */
    @Test
    void aCardShownAgainAsItGoes_comesBackWhole() {
        up(deal);
        layer.hide(null);
        frames(0.05f);
        layer.show(deal);
        assertEquals(Touchable.enabled, deal.getTouchable());
        frames(0.3f);
        assertInPlace(deal);
        assertEquals(1, scrim().getColor().a);
        assertTrue(layer.isVisible());
    }

    @Test
    void aThirdCard_takesTheFirstAwayAtOnce() {
        up(deal);
        layer.show(welcome);
        ModalCard third = new ModalCard(styles, "x").done();
        layer.show(third);
        assertNull(deal.getParent());
        assertSame(third, layer.getChildren().peek());
        frames(0.3f);
        assertNull(welcome.getParent());
        assertInPlace(third);
    }

    /** What was earned falls behind the card that says so, over the scrim, once, and is gone within 3 s (F23 AC3, AC4). */
    @Test
    void petalsFallBehindTheirCard_once() {
        ModalCard earned = new ModalCard(styles, "x").petals(Petals.MANY).done();
        up(earned);
        assertTrue(petals().falling());
        assertEquals(1, petals().getZIndex(), "over the scrim, under every card");
        assertSame(earned, layer.getChildren().peek());

        layer.show(deal);
        assertFalse(petals().falling(), "the next card earned none");
        layer.show(earned);
        assertFalse(petals().falling(), "back again, it has been celebrated");

        layer.show(new ModalCard(styles, "x").petals(Petals.SOME).done());
        frames(3);
        assertFalse(petals().falling());
    }

    @Test
    void petalsGoWithTheirCard() {
        up(new ModalCard(styles, "x").petals(Petals.MANY).done());
        layer.hide(null);
        frames(0.1f);
        assertTrue(petals().getColor().a < 1, "they fade with the scrim");
        frames(0.1f);
        assertFalse(petals().falling());
        layer.show(deal);
        frames(0.05f);
        assertEquals(1, petals().getColor().a, "ready for the next that earns them");
    }

    private Petals petals() {
        return (Petals) layer.getChildren().get(1);
    }

    private void up(ModalCard card) {
        layer.show(card);
        frames(0.3f);
    }

    private Actor scrim() {
        return layer.getChildren().first();
    }

    private void frames(float seconds) {
        for (float time = 0; time < seconds - 0.001f; time += 0.01f) {
            stage.act(0.01f);
        }
    }

    private void assertInPlace(ModalCard card) {
        assertSame(layer, card.getParent());
        assertEquals(1, card.getColor().a);
        assertEquals(1, card.getScaleX());
        assertEquals(1, card.getScaleY());
    }
}
