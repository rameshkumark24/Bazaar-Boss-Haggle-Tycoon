package io.github.rameshkumark24.bazaarboss.core.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenRouter.Kind;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.Saves;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The effects over the whole app (PRD F23; Phase 30e): they never make a player wait, they're over within 3 s, and with
 * Android's "Remove animations" on there are none, and not a word is missing. How they look still takes a phone.
 */
class GameFeelTest {

    /** With "Remove animations" on all that's left is fades of 100 ms, and Sort's 0.4 s without taps (IN-5). */
    private static final float FADES = 0.5f;

    @TempDir
    File folder;

    private WholeApp app;

    @BeforeEach
    void aPhone() {
        Content.useVoice(Voice.ENGLISH);
        app = new WholeApp(folder);
    }

    @AfterEach
    void close() {
        app.close();
    }

    /** Every screen and card but the auction, whose clock runs (F23 AC5). */
    private Map<String, byte[]> places() {
        Map<String, byte[]> places = new LinkedHashMap<>();
        places.put("the first haggle", Saves.firstHaggle());
        places.put("a haggle", Saves.haggle());
        places.put("a deal's result", Saves.dealResult());
        places.put("a Lesson", Saves.lesson());
        places.put("the stall", Saves.stall());
        places.put("a won lot", Saves.wonLot());
        places.put("a lost lot", Saves.lostLot());
        places.put("Sort", Saves.sort());
        places.put("the accounts", Saves.kanakku());
        places.put("the tier-up", Saves.tierUp(new File(folder, "tier-up")));
        places.put("the evening", Saves.evening());
        return places;
    }

    @Test
    void threeSecondsOn_nothingMoves_anywhere() {
        places().forEach((name, save) -> {
            app.holding(save).launch();
            assertRestsWithin(3, name);
        });
    }

    /** The same once the player has done something: an offer, which the customer answers, and a deal. */
    @Test
    void afterAnOffer_andADeal_theScreenRestsAgain() {
        app.holding(Saves.haggle()).launch();
        app.time(3);
        app.flows().haggle.offer(null);
        app.settle();
        assertRestsWithin(3, "an answered offer");
        app.flows().haggle.accept(null);
        app.settle();
        assertTrue(app.cardUp());
        assertRestsWithin(3, "a deal");
    }

    /** F23 AC4: the result's Continue works on the card's very first frame, whatever is falling, opening or counting. */
    @Test
    void aTapDuringTheEffects_isNeverLate() {
        app.holding(Saves.tierUp(new File(folder, "tier-up"))).launch();
        assertTrue(app.petalsFalling(), "a stall just became a shop");
        app.tap(Strings.text(UiLine.CONTINUE));
        assertFalse(app.cardUp());

        app.holding(Saves.dealResult()).launch();
        app.tap(Strings.text(UiLine.CONTINUE));
        assertFalse(app.cardUp());
        assertEquals(Kind.STALL, app.top());
    }

    /** F23 AC11: Accept says what its price gains or loses, and the result card shows that same amount. */
    @Test
    void whatAcceptSays_isWhatTheResultShows_buyingAndSelling() {
        app.holding(Saves.firstHaggle()).launch();
        HaggleView dear = app.flows().haggle.shown().haggle();
        long over = dear.priceOnTable() - dear.marketPrice();
        assertTrue(over > 0, "the first seller asks more than the lamp is worth");
        acceptSays(dear, Strings.price(UiLine.ACCEPT_TOO_MUCH, over));
        assertTrue(app.cardWords().contains(Strings.price(UiLine.ABOVE_MARKET, over)), app.cardWords().toString());

        app.holding(Saves.haggle()).launch();
        HaggleView cheap = app.flows().haggle.shown().haggle();
        long under = cheap.marketPrice() - cheap.priceOnTable();
        assertTrue(under > 0, "this one asks less than it's worth");
        acceptSays(cheap, Strings.price(UiLine.ACCEPT_SAVED, under));
        assertTrue(app.cardWords().contains(Strings.price(UiLine.BELOW_MARKET, under)), app.cardWords().toString());

        app.holding(Saves.sellingWhatCostNothing(false)).launch();
        HaggleView buyer = app.flows().haggle.shown().haggle();
        String profit = Strings.profit(buyer.priceOnTable() - buyer.paid());
        acceptSays(buyer, profit);
        assertTrue(app.cardWords().contains(profit), app.cardWords().toString());
    }

    /** The screen says this, and then Accept is tapped. The slider says it of another price, the offer's. */
    private void acceptSays(HaggleView haggle, String words) {
        assertTrue(app.words().contains(words), words + " isn't in " + app.words());
        app.tap(Strings.price(UiLine.ACCEPT, haggle.priceOnTable()));
    }

    /** F23 AC3, "Does not": luck isn't dressed up, and a loss isn't cheered. */
    @Test
    void petalsNeverFall_forALot_orAWalkAway() {
        for (byte[] save : new byte[][] {Saves.lesson(), Saves.wonLot(), Saves.lostLot(), Saves.sort(), Saves.stall()}) {
            app.holding(save).launch();
            assertFalse(app.petalsFalling());
            app.time(0.5f);
            assertFalse(app.petalsFalling());
        }
    }

    /** F23 AC6: the same words from the first frame, and after a fade nothing asks to be drawn. */
    @Test
    void withRemoveAnimationsOn_nothingMoves_andEveryWordIsThere() {
        File another = new File(folder, "still");
        assertTrue(another.mkdirs());
        try (WholeApp still = WholeApp.still(another)) {
            places().forEach((name, save) -> {
                app.holding(save).launch();
                still.holding(save).launch();
                assertEquals(app.words(), still.words(), name);
                assertEquals(app.cardUp(), still.cardUp(), name);
                if (still.cardUp()) {
                    assertEquals(app.cardWords(), still.cardWords(), name);
                }
                assertFalse(still.petalsFalling(), name);
                still.drawn();
                still.time(FADES);
                int asked = still.framesAskedFor();
                still.time(1);
                assertEquals(asked, still.framesAskedFor(), name + " still asks for frames");
            });
        }
    }

    private void assertRestsWithin(float seconds, String name) {
        app.drawn();
        app.time(seconds);
        int asked = app.framesAskedFor();
        app.time(1);
        assertEquals(asked, app.framesAskedFor(), name + " still asks for frames after " + seconds + " s");
    }
}
