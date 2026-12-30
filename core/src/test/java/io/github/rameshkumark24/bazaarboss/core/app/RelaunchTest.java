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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Killed on each screen, the next launch lands where APP-FLOW §1.3 says (F15 AC1, AC8; LC-3; Phase 23): the real app,
 * twice over, on the same files. Which screen is open is the UI's and isn't saved, so Inspect comes back to its haggle,
 * and the godown and Settings to the screen under them.
 */
class RelaunchTest {

    @TempDir
    File folder;

    private WholeApp app;

    @BeforeEach
    void aPhone() {
        Content.useVoice(Voice.ENGLISH);
        app = new WholeApp(folder);
    }

    @AfterEach
    void afterwards() {
        app.close();
    }

    @Test
    void onTheVoicePicker_thePickerAgain() {
        killed(null, Kind.VOICE_PICKER, false);
    }

    /** F15 AC1: the same customer, item, offers and patience, a round in. */
    @Test
    void midHaggle_theSameRound() {
        app.holding(Saves.haggle()).launch();
        app.flows().haggle.offer(null);
        app.settle();
        HaggleView before = app.flows().haggle.shown().haggle();
        app.launch();
        assertLanded(Kind.HAGGLE, false);
        HaggleView after = app.flows().haggle.shown().haggle();
        assertEquals(before.visitId(), after.visitId());
        assertEquals(before.patience(), after.patience());
        assertEquals(before.priceOnTable(), after.priceOnTable());
        assertEquals(before.offers().size(), after.offers().size());
        assertTrue(before.offers().size() > 1, "a round had been played");
    }

    @Test
    void onInspect_itsHaggle() {
        app.holding(Saves.haggle()).launch();
        app.tap(Strings.text(UiLine.INSPECT));
        assertEquals(Kind.INSPECT, app.top());
        app.launch();
        assertLanded(Kind.HAGGLE, false);
    }

    /** K21: the deal result comes first, over the stall, once: dismissed and killed again, it's gone. */
    @Test
    void atADealResult_theResultFirst_overTheStall_once() {
        killed(Saves.dealResult(), Kind.STALL, true);
        app.says(UiLine.CONTINUE);
        app.tap(Strings.text(UiLine.CONTINUE));
        assertLanded(Kind.STALL, false);
        app.launch();
        assertLanded(Kind.STALL, false);
    }

    /** The card that brought the result back is done with: the next customer gets one haggle, and it ends at the stall. */
    @Test
    void afterAnOwedResult_theNextCustomersHaggle_endsAtTheStall() {
        killed(Saves.dealResult(), Kind.STALL, true);
        app.tap(Strings.text(UiLine.CONTINUE));
        assertLanded(Kind.STALL, false);
        app.flows().stall.serve(app.flows().stall.shown().waiting().get(0).visitId(), null);
        app.settle();
        assertLanded(Kind.HAGGLE, false);
        app.flows().haggle.accept(null);
        app.settle();
        assertLanded(Kind.HAGGLE, true);
        app.back();
        assertLanded(Kind.STALL, false);
    }

    /** The same for a Lesson; after a new game's first seller, its Continue brings the second one's haggle (EF-1). */
    @Test
    void atALesson_theLessonFirst_thenTheSecondSeller() {
        killed(Saves.lesson(), Kind.STALL, true);
        app.tap(Strings.text(UiLine.CONTINUE));
        assertLanded(Kind.HAGGLE, false);
        assertTrue(app.flows().haggle.active());
        app.launch();
        assertLanded(Kind.HAGGLE, false);
    }

    /** F5 AC8: paused, so nobody bids until the player is back. */
    @Test
    void midAuction_theAuctionPaused() {
        for (byte[] save : new byte[][] {Saves.peek(), Saves.bidding()}) {
            killed(save, Kind.AUCTION, true);
            assertTrue(app.words().contains(Strings.text(UiLine.PRICE_NOW)), "its price");
            app.says(UiLine.AUCTION_PAUSED);
            assertFalse(app.flows().auction.running());
        }
    }

    @Test
    void atTheHammer_itsResultFirst_once() {
        killed(Saves.lostLot(), Kind.AUCTION, true);
        app.back();
        app.launch();
        assertLanded(Kind.STALL, false);
        killed(Saves.wonLot(), Kind.AUCTION, true);
        assertFalse(app.words().contains(Strings.text(UiLine.PRICE_NOW)), "no empty price tag behind the result");
        app.back();
        app.launch();
        assertLanded(Kind.REVEAL, false);
    }

    /** The items already out stay out, and the rest come (F5, "when it fails"). */
    @Test
    void midReveal_theRestOfTheBag() {
        killed(Saves.halfRevealed(), Kind.REVEAL, false);
        assertEquals(1, app.flows().reveal.shown().items().size());
        assertFalse(app.flows().reveal.shown().allOut());
    }

    @Test
    void onSort_orOnItsItem_theListAgain() {
        killed(Saves.sort(), Kind.SORT, false);
        app.flows().sort.frame(1);
        app.flows().sort.inspect(app.flows().sort.shown().items().get(0).id());
        assertEquals(Kind.ITEM, app.top());
        app.launch();
        assertLanded(Kind.SORT, false);
    }

    @Test
    void onTheKanakku_theKanakku_andItsTierUpFirst_once() {
        killed(Saves.kanakku(), Kind.KANAKKU, false);
        killed(Saves.tierUp(new File(folder, "played")), Kind.KANAKKU, true);
        app.back();
        assertLanded(Kind.KANAKKU, false);
        app.launch();
        assertLanded(Kind.KANAKKU, false);
        app.back();
        app.launch();
        assertLanded(Kind.STALL, false);
        assertTrue(app.flows().stall.shown().evening());
    }

    /** What's open over the stall or a haggle is the UI's: the screen under it comes back, and nothing is lost. */
    @Test
    void onTheStall_theGodownOrSettings_theScreenUnderThem() {
        killed(Saves.stall(), Kind.STALL, false);
        app.flows().stall.goToGodown();
        assertEquals(Kind.GODOWN, app.top());
        app.launch();
        assertLanded(Kind.STALL, false);
        app.tap(Strings.text(UiLine.SETTINGS));
        app.launch();
        assertLanded(Kind.STALL, false);
        app.holding(Saves.haggle()).launch();
        app.back();
        app.tap(Strings.text(UiLine.SETTINGS));
        assertEquals(Kind.SETTINGS, app.top());
        app.launch();
        assertLanded(Kind.HAGGLE, false);
    }

    /** A new text size at an owed result (DV-7): the card is made again, over the stall as it was. */
    @Test
    void rebuiltAtAnOwedResult_theSameCard() {
        killed(Saves.dealResult(), Kind.STALL, true);
        app.rebuild();
        assertLanded(Kind.STALL, true);
        app.back();
        assertLanded(Kind.STALL, false);
    }

    /** From this save, or a fresh install: opened, killed where it opened, and opened again on the same screen. */
    private void killed(byte[] save, Kind lands, boolean card) {
        if (save != null) {
            app.holding(save);
        }
        app.launch();
        assertLanded(lands, card);
        app.launch();
        assertLanded(lands, card);
    }

    private void assertLanded(Kind on, boolean card) {
        assertEquals(on, app.top());
        assertEquals(card, app.cardUp(), "a card over " + on);
    }
}
