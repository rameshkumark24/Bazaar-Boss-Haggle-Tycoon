package io.github.rameshkumark24.bazaarboss.core.haggle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.rameshkumark24.bazaarboss.core.app.ModalQueue;
import io.github.rameshkumark24.bazaarboss.core.share.PlainSharing;
import io.github.rameshkumark24.bazaarboss.core.testing.Clocks;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.testing.RecordingPlatform;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalLayer;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import java.io.File;
import java.io.IOException;
import java.util.function.Predicate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The deal result's Share deal (F12), on results of a real game: which ones have it, and what a tap does. */
class ResultCardTest {

    @TempDir
    File folder;

    private FakeGl gl;
    private Styles styles;
    private ModalLayer layer;
    private RecordingPlatform phone;
    private int commits;

    @BeforeEach
    void aPhone() throws IOException {
        gl = new FakeGl();
        styles = FakeGl.styles(folder);
        Content.useVoice(Voice.ENGLISH);
        phone = new RecordingPlatform(folder);
        layer = new ModalLayer(styles);
        new Stage(new ScreenViewport(), FakeGl.batch(() -> { })).addActor(layer);
    }

    @AfterEach
    void putBack() {
        gl.close();
    }

    @Test
    void onlyASaleAtAProfit_hasShareDeal() {
        showing(aDeal(step -> !step.deal().bought() && step.deal().profit() > 0));
        assertNotNull(share());
        assertEquals(GameButton.Kind.SECONDARY, share().kind(), "Continue stays the one primary (DESIGN §10, 3)");
        assertEquals(GameButton.Kind.PRIMARY, next().kind());

        showing(aDeal(step -> step.deal().bought()));
        assertNull(share(), "a purchase has no sold price yet");
        assertNotNull(next());

        showing(aDeal(step -> !step.deal().bought() && step.deal().profit() <= 0));
        assertNull(share(), "a loss isn't a win to show");
        assertNotNull(next());
    }

    /** While the card is drawn both buttons rest; then the sheet opens over the result, which is as it was. */
    @Test
    void sharing_leavesTheResultAsItWas() {
        showing(aDeal(step -> step.deal().shareable()));
        int before = commits;
        tap(share());
        assertTrue(share().isBusy());
        assertTrue(next().isBusy());
        tap(next());
        assertEquals(before, commits, "Continue waits for the sheet");

        phone.frame();
        assertEquals(1, phone.texts.size());
        assertFalse(share().isBusy());
        assertFalse(next().isBusy());
        assertEquals(before, commits, "sharing changes nothing in the game");
    }

    /** "Couldn't share" comes over the result, and closing it, by its button or by back, brings the result back. */
    @Test
    void aShareThatFails_saysSo_andGoesBackToTheResult() {
        phone.noApp = true;
        showing(aDeal(step -> step.deal().shareable()));
        tap(share());
        phone.frame();
        assertTrue(layer.isShowing());
        assertNull(next(), "the result gave way to Couldn't share");

        layer.back();
        assertNotNull(share(), "the result is back, and can be shared again");
        assertFalse(share().isBusy());
        assertFalse(next().isBusy());
    }

    private void showing(Game game) {
        HaggleFlow flow = new HaggleFlow(game);
        new ResultCard(styles, flow, new ModalQueue(layer), PlainSharing.on(phone, () -> 0)).show(flow.shown());
    }

    private GameButton share() {
        return button(Cards.SHARE);
    }

    private GameButton next() {
        return button(ModalCard.ACTION);
    }

    /** This button on the card that's up: one fading out is still under it. */
    private GameButton button(String name) {
        return (GameButton) ((Group) layer.getChildren().peek()).findActor(name);
    }

    private static void tap(GameButton button) {
        for (InputEvent.Type type : new InputEvent.Type[] {InputEvent.Type.touchDown, InputEvent.Type.touchUp}) {
            InputEvent event = new InputEvent();
            event.setType(type);
            event.setTouchFocus(false);
            button.fire(event);
        }
    }

    /** A game whose newest deal is like this, its result on screen: the first one met, taking every price offered. */
    private Game aDeal(Predicate<HaggleStep> wanted) {
        for (long seed = 1; seed < 200; seed++) {
            Game game = Game.newGame(Content.pack(), Clocks.SLICE_DAY, (seq, document) -> commits++, seed, 1);
            while (game.haggling()) {
                if (game.haggle().accept(game.turn()).isOk()) {
                    if (wanted.test(game.haggle().current())) {
                        return game;
                    }
                } else {
                    game.haggle().walkAway(game.turn());
                }
                game.haggle().continueToNext(game.turn());
                if (!game.stall().current().waiting().isEmpty()) {
                    game.stall().serve(game.turn(), game.stall().current().waiting().get(0).visitId());
                }
            }
        }
        throw new AssertionError("no seed under 200 makes one");
    }
}
