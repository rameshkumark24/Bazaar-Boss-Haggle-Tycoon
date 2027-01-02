package io.github.rameshkumark24.bazaarboss.core.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.Saves;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.io.File;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * A short screen's tight layout (DV-2; BUILD-PLAN K14, K25, K32, K35; Phase 23a): it says everything the ordinary one
 * says, with what the player decides on first. How it looks still takes the emulator.
 */
class ShortScreenTest {

    private static final int NARROW = 260;
    private static final int SHORT = 360;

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

    @Test
    void theHaggle_saysAllOfIt_onAShortScreen() {
        saysTheSameOnAShortScreen(Saves.haggle());
    }

    /**
     * Their words come right under their face, where the paper's tail points at who says them (Phase 30h). A hint takes
     * the room of one of the two: while it's about the goods, the market price it speaks of is over the words.
     */
    @Test
    void whatTheySay_isRightUnderTheirFace_butUnderTheGoodsWhileAHintIsAboutThem() {
        app.holding(Saves.haggle()).launch();
        assertTrue(app.words().contains(Strings.text(LineId.HINT_BUYING)), "about the market price");
        wordsFirst(false);

        app.tap(Strings.text(UiLine.GOT_IT));
        assertTrue(app.words().contains(Strings.text(LineId.HINT_PATIENCE)), "about the customer");
        wordsFirst(true);

        app.tap(Strings.text(UiLine.GOT_IT));
        assertTrue(app.words().contains(Strings.text(LineId.HINT_INSPECT)), "about the goods again");
        wordsFirst(false);

        app.tap(Strings.text(UiLine.GOT_IT));
        assertFalse(app.words().contains(Strings.text(UiLine.GOT_IT)), "no hint is left");
        wordsFirst(true);
    }

    private void wordsFirst(boolean first) {
        for (int[] phone : new int[][] {{411, 914}, {360, 640}}) {
            app.size(phone[0], phone[1]);
            assertEquals(first, app.heightOf(quoted()) > app.heightOf(market()), "the words over the goods");
            assertTrue(app.heightOf(who()) > app.heightOf(quoted()), "and under who says them");
        }
    }

    /** What they say, in its quotes: the line itself, not the history's. */
    private String quoted() {
        return theOne("“");
    }

    /** "Good condition, market price ₹560". */
    private String market() {
        return theOne("condition, market price");
    }

    private String theOne(String part) {
        for (String words : app.words()) {
            if (words.contains(part)) {
                return words;
            }
        }
        throw new AssertionError("no " + part + " in " + app.words());
    }

    /**
     * Where the text is large for the screen, a round's reason pushes the end of their reply under the panel: the
     * middle then starts past who they are, so the reply is whole (Phase 26). Their first line starts at the top.
     */
    @Test
    void aReplyThePanelWouldCover_comesIntoSight_butANewCustomerStartsAtTheTop() {
        stackedHaggle();
        gotIt();
        float atTheTop = whoAtTheTop();
        assertEquals(atTheTop, app.heightOf(who()), 0.5f, "who they are is read first");

        offer();
        assertTrue(app.heightOf(who()) > atTheTop, "who they are goes up, out of the way of the reply");
    }

    /** A first-time hint is read first: the reply comes into sight at its "Got it". */
    @Test
    void aReplyUnderAHint_waitsForGotIt() {
        stackedHaggle();
        gotIt();
        float atTheTop = whoAtTheTop();

        stackedHaggle();
        float underTheHint = app.heightOf(who());
        offer();
        assertEquals(underTheHint, app.heightOf(who()), 0.5f);

        gotIt();
        assertTrue(app.heightOf(who()) > atTheTop);
    }

    /** A customer just served, in the stacked layout XL text gives on a 316 dp phone, too short for all they say. */
    private void stackedHaggle() {
        app.holding(Saves.haggle()).launch();
        app.size(NARROW, SHORT);
    }

    private void offer() {
        app.flows().haggle.offer(null);
        app.settle();
        app.size(NARROW, SHORT);
    }

    /** Dismisses every first-time hint showing. */
    private void gotIt() {
        while (app.words().contains(Strings.text(UiLine.GOT_IT))) {
            app.tap(Strings.text(UiLine.GOT_IT));
        }
        app.size(NARROW, SHORT);
    }

    /** How high who they are sits with nothing scrolled: as on a taller screen, where their first line fits. */
    private float whoAtTheTop() {
        app.size(NARROW, 700);
        float below = 700 - app.heightOf(who());
        app.size(NARROW, SHORT);
        return SHORT - below;
    }

    /** "Shrewd trader, selling to you", as the haggle says it. */
    private String who() {
        for (String words : app.words()) {
            if (words.contains("selling to you") || words.contains("buying from you")) {
                return words;
            }
        }
        throw new AssertionError("nobody's here: " + app.words());
    }

    @Test
    void theAuctionsPeek_saysAllOfIt_andTheLotComesBeforeTheRivals() {
        saysTheSameOnAShortScreen(Saves.peek());
        String lot = Strings.text(UiLine.PRICE_NOW);
        String rival = Strings.text("rival_murugan");

        app.size(360, 640);
        assertTrue(app.heightOf(lot) > app.heightOf(rival), "the price is above the rivals");

        app.size(411, 914);
        assertTrue(app.heightOf(rival) > app.heightOf(lot), "and under them where there's room");
    }

    @Test
    void theBidding_saysAllOfIt_onAShortScreen() {
        saysTheSameOnAShortScreen(Saves.bidding());
    }

    @Test
    void theStall_saysAllOfIt_andTheCustomersComeBeforeTheCounter() {
        saysTheSameOnAShortScreen(Saves.stall());
        String customers = Strings.text(UiLine.WAITING);
        String counter = Strings.text(UiLine.DISPLAY);

        app.size(360, 640);
        assertTrue(app.heightOf(customers) > app.heightOf(counter), "the customers are above the counter");
        assertTrue(app.heightOf(Strings.godown(1, 60)) > app.heightOf(customers), "the way into the godown over both");

        app.size(411, 914);
        assertTrue(app.heightOf(counter) > app.heightOf(customers), "and under it where there's room");
    }

    /**
     * At XL text on a 316 dp phone the counter is down the page. The stall redrawn at a tap there mustn't pull the page
     * up, or the next tap in the same place lands on a customer (Phase 30a). In the game's own faces, whose lines wrap.
     */
    @Test
    void takingAnItemOffDisplay_leavesThePageWhereThePlayerScrolledIt() {
        app.close();
        app = new WholeApp(new File(folder, "xl"), TextSize.XL);
        app.holding(Saves.stall()).launch();
        app.size(316, 703);
        app.scrollToTheEnd();
        float counter = app.heightOf(Strings.text(UiLine.DISPLAY));

        app.tap(Strings.text(UiLine.SLOT_TAKE_OFF));
        app.size(316, 703);
        // A page pulled up eases to its new place.
        app.time(1);
        app.size(316, 703);

        assertTrue(app.words().contains(Strings.text(UiLine.SLOT_PUT_ON)), "it came off: " + app.words());
        assertEquals(counter, app.heightOf(Strings.text(UiLine.DISPLAY)), 0.5f, "the counter hasn't moved");
    }

    private void saysTheSameOnAShortScreen(byte[] save) {
        app.holding(save).launch();
        app.size(411, 914);
        List<String> roomy = app.words();

        app.size(360, 640);

        assertEquals(roomy, app.words());
        assertTrue(roomy.size() > 8, "there was something to read: " + roomy);
    }
}
