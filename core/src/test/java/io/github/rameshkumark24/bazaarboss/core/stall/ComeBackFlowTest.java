package io.github.rameshkumark24.bazaarboss.core.stall;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.app.SaveResults;
import io.github.rameshkumark24.bazaarboss.core.auction.AuctionFlow;
import io.github.rameshkumark24.bazaarboss.core.haggle.HaggleFlow;
import io.github.rameshkumark24.bazaarboss.core.stall.StallCardFlow.Card;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.MovingClock;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.day.StarterLotView;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * What brings a player back, at the stall (PRD F6 AC4, AC6; EDGE-CASES LC-7; Phase 20a): Today's special opens what it
 * is once it's saved; the welcome-back lot opens by itself once; and the phone's date is looked at as the game comes
 * back on screen and as each in-game day starts.
 */
class ComeBackFlowTest {

    private final List<Long> commits = new ArrayList<>();
    private final SaveResults saves = new SaveResults();
    private final FakeDisplay display = new FakeDisplay();
    private final MovingClock clock = new MovingClock();
    private Game game;
    private HaggleFlow haggle;
    private AuctionFlow auction;
    private StallFlow stall;
    private int haggles;
    private int auctions;

    /** The second morning, wired as the app wires it. */
    @BeforeEach
    void aMorning() {
        Content.useVoice(Voice.ENGLISH);
        game = Game.newGame(Content.pack(), clock, (seq, document) -> commits.add(seq), 42L, 1);
        haggle = new HaggleFlow(game);
        auction = new AuctionFlow(game);
        stall = new StallFlow(game);
        saves.connect(game, haggle, auction, stall);
        stall.onServe(() -> {
            haggles++;
            haggle.begin();
        });
        stall.onAuction(() -> {
            auctions++;
            auction.begin();
        });
        stall.onNewDay(() -> game.comeBack().noteDay(clock));
        haggle.onBackAtStall(stall::backAtStall);
        auction.onBackAtStall(stall::backAtStall);
        stall.attach(display);
        committed();
        // The first two sellers left without a deal, which opens the stall (EF-1).
        while (haggle.active()) {
            if (haggle.shown().haggle() != null) {
                haggle.walkAway("walk");
            } else {
                haggle.next("continue");
            }
            committed();
        }
        stall.closeForTheDay("close");
        committed();
        game.day().close(game.turn());
        committed();
        stall.backAtStall(game.stall().current());
        stall.startNextDay("start");
        committed();
        assertTrue(display.rendered.morning());
    }

    /** The visitor's haggle opens over the morning once it's saved, once however many taps; and it's gone after. */
    @Test
    void f06_ac4_aVisitor_opensTheirHaggle_onceItsSaved() {
        untilTheSpecialIs(false);
        int before = haggles;
        int commitsBefore = commits.size();
        stall.claimSpecial();
        stall.claimSpecial();
        assertEquals(commitsBefore + 1, commits.size());
        assertEquals(before, haggles, "nothing opens before it's saved");
        committed();
        assertEquals(before + 1, haggles);
        assertTrue(haggle.active());
        haggle.walkAway("walk");
        committed();
        assertFalse(haggle.shown().lastToday(), "the day hasn't begun, so the card doesn't say it's over");
        haggle.next("continue");
        committed();
        assertTrue(display.rendered.morning());
        assertEquals(UiLine.SPECIAL_TOMORROW, SpecialRow.captionId(display.rendered.special()));
        int after = commits.size();
        stall.claimSpecial();
        assertEquals(after, commits.size(), "once a day");
    }

    @Test
    void f06_ac4_aLot_opensItsAuction_whichSaysItsTheSpecial() {
        untilTheSpecialIs(true);
        stall.claimSpecial();
        assertEquals(0, auctions, "nothing opens before it's saved");
        committed();
        assertEquals(1, auctions);
        assertTrue(auction.shown().auction().special(), "so leaving it can say what it costs (HE-13)");
        auction.leave("leave");
        committed();
        assertTrue(display.rendered.auctionAvailable(), "the morning's own is still to come");
    }

    /** LC-7: days pass with the game in the background; coming back shows the lot at once, saved with "Not now". */
    @Test
    void f06_ac6_backAfterDays_theLotOpensByItself_onceAReturn() {
        backOnScreen(3);
        assertEquals(Card.STARTER_LOT, display.card);
        StarterLotView lot = display.rendered.starterLot();
        int before = commits.size();
        stall.cards().close();
        assertEquals(before + 1, commits.size(), "\"Not now\" is saved, so a restart doesn't open it again");
        assertNull(display.card);
        committed();
        assertNull(display.card);
        assertEquals(lot.price(), display.rendered.starterLot().price(), "it waits at the stall");
        stall.open("open");
        committed();
        assertNull(display.card, "it never opens by itself again");
        stall.cards().starterLot();
        assertEquals(Card.STARTER_LOT, display.card);
        int looked = commits.size();
        stall.cards().close();
        assertNull(display.card);
        assertEquals(looked, commits.size(), "only the first answer is saved");
    }

    @Test
    void f06_ac6_takingTheLot_putsItInTheGodown_onceItsSaved() {
        backOnScreen(3);
        StallStep before = display.rendered;
        stall.cards().takeStarterLot("take");
        stall.cards().takeStarterLot("take");
        assertTrue(display.busy);
        assertEquals(Card.STARTER_LOT, display.card, "it stays until it's saved");
        committed();
        assertNull(display.card);
        assertNull(display.rendered.starterLot());
        assertEquals(before.cash() - before.starterLot().price(), display.rendered.cash());
        assertEquals(before.held() + before.starterLot().items().size(), display.rendered.held());
        assertEquals("ui_stall_starter_lot_taken", display.rendered.noticeLineId());
    }

    /** LC-7: the phone's date a day back while away: "back tomorrow" shows at once, and no welcome. */
    @Test
    void lc07_theDateADayBack_showsBackTomorrow() {
        assertTrue(display.rendered.special().canClaim());
        backOnScreen(-1);
        assertEquals(UiLine.SPECIAL_TOMORROW, SpecialRow.captionId(display.rendered.special()));
        assertNull(display.card);
        backOnScreen(1);
        assertTrue(display.rendered.special().canClaim());
    }

    /** Under a haggle the stall stays as it was: opening it again would be a second haggle. Continue shows the lot. */
    @Test
    void lc07_backAfterDaysInAHaggle_theLotWaitsForItsEnd() {
        stall.open("open");
        committed();
        stall.serve(display.rendered.waiting().get(0).visitId(), "row");
        committed();
        int before = haggles;
        backOnScreen(3);
        assertEquals(before, haggles);
        assertNull(display.card);
        while (haggle.shown().haggle() != null) {
            haggle.walkAway("walk");
            committed();
        }
        haggle.next("continue");
        committed();
        assertEquals(Card.STARTER_LOT, display.card);
    }

    /** While a step saves: the lot shows with that step, not before. */
    @Test
    void lc07_backWhileAStepSaves_theLotComesWithIt() {
        stall.open("open");
        backOnScreen(3);
        assertNull(display.card);
        assertTrue(display.rendered.morning(), "the step isn't saved yet");
        committed();
        assertTrue(display.rendered.trading());
        assertEquals(Card.STARTER_LOT, display.card);
    }

    /** Midnight passes without the game ever leaving the screen: the next in-game day has the new date's special. */
    @Test
    void aNewInGameDay_looksAtThePhonesDate() {
        String today = display.rendered.special().lineId();
        clock.move(1);
        stall.open("open");
        committed();
        assertEquals(today, display.rendered.special().lineId());
        stall.closeForTheDay("close");
        committed();
        game.day().close(game.turn());
        committed();
        stall.backAtStall(game.stall().current());
        stall.startNextDay("start");
        committed();
        assertFalse(today.equals(display.rendered.special().lineId()), "tomorrow has come");
    }

    /** The card's button says what it does, or why it can't (HE-4, HE-8), as the auction's bids do. */
    @Test
    void theCardsButton_saysWhyItCantBeTaken() {
        backOnScreen(3);
        StarterLotView lot = display.rendered.starterLot();
        assertNotNull(lot);
        assertTrue(StarterLotCard.canTake(lot));
        assertEquals("Take it for ₹" + lot.price(), StarterLotCard.takeLabel(lot));
    }

    private void untilTheSpecialIs(boolean lot) {
        while (display.rendered.special().lot() != lot) {
            backOnScreen(1);
        }
        assertTrue(display.rendered.special().canClaim());
    }

    /** The game went to the background, the phone's date moved this many days, and it came back, as Launch does it. */
    private void backOnScreen(int days) {
        clock.move(days);
        game.comeBack().noteDay(clock);
        stall.dayNoted();
    }

    private void committed() {
        saves.committed(commits.get(commits.size() - 1));
    }

    private static final class FakeDisplay implements StallDisplay {
        StallStep rendered;
        Card card;
        boolean busy;

        @Override
        public void render(StallStep step) {
            rendered = step;
        }

        @Override
        public void showCard(Card next) {
            card = next;
        }

        @Override
        public void busy(boolean now, Object tapped) {
            busy = now;
        }

        @Override
        public void saveHealth(SaveHealth health) {
            // Every save here works.
        }
    }
}
