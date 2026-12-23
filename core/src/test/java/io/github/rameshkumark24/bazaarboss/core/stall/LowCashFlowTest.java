package io.github.rameshkumark24.bazaarboss.core.stall;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.app.SaveResults;
import io.github.rameshkumark24.bazaarboss.core.stall.StallCardFlow.Card;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.Evenings;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The ways out when broke, at the stall (PRD F11; Phase 20): they open by themselves once, "Periyappa can help" brings
 * them back, the loan's terms are read before it's taken, and nothing shows before it's saved.
 */
class LowCashFlowTest {

    @TempDir
    File dir;

    private final List<Long> commits = new ArrayList<>();
    private final SaveResults saves = new SaveResults();
    private final FakeDisplay display = new FakeDisplay();
    private StallFlow stall;
    private int godowns;

    /** The evening's stall with this much cash and nothing to sell. */
    private void broke(long cash) {
        Game game = Evenings.broke(dir, cash, (seq, document) -> commits.add(seq));
        stall = new StallFlow(game);
        saves.connect(game, stall);
        stall.onGodown(() -> godowns++);
        stall.attach(display);
        committed();
    }

    private void committed() {
        saves.committed(commits.get(commits.size() - 1));
    }

    /** F11 AC1, AC5: the card comes by itself once, and closing it never strands the player. */
    @Test
    void f11_goingBrokeOpensTheWaysOutOnce_andTheButtonBringsThemBack() {
        broke(320);
        assertEquals(Card.WAYS_OUT, display.card);
        stall.cards().close();
        assertNull(display.card);
        assertNotNull(display.rendered.lowCash(), "still broke, so Periyappa can help stays on the stall");
        stall.startNextDay("start");
        committed();
        assertTrue(display.rendered.morning());
        assertNull(display.card, "it doesn't open by itself again: it never nags");
        stall.cards().help();
        assertEquals(Card.WAYS_OUT, display.card);
    }

    /** F11 AC2: the terms come before the loan, and reading them borrows nothing. */
    @Test
    void f11_theTermsComeFirst_andCancelGoesBackToTheWaysOut() {
        broke(320);
        int before = commits.size();
        stall.cards().takeLoan("take");
        assertEquals(before, commits.size(), "nothing is borrowed from the first card");
        stall.cards().loanTerms();
        assertEquals(Card.LOAN_TERMS, display.card);
        stall.cards().close();
        assertEquals(Card.WAYS_OUT, display.card);
        assertEquals(before, commits.size());
        assertEquals(320, display.rendered.cash());
    }

    /** F11 AC2: the cash arrives at once, once, however many taps; and nobody is broke any more. */
    @Test
    void f11_takingTheLoan_addsItsCashOnce() {
        broke(320);
        stall.cards().loanTerms();
        int before = commits.size();
        stall.cards().takeLoan("take");
        stall.cards().takeLoan("take");
        assertEquals(before + 1, commits.size());
        assertTrue(display.busy);
        assertEquals(Card.LOAN_TERMS, display.card, "it stays until the loan is saved");
        committed();
        assertFalse(display.busy);
        assertNull(display.card);
        assertEquals(1320, display.rendered.cash());
        assertEquals(1000, display.rendered.loanLeft());
        assertNull(display.rendered.lowCash());
    }

    /** F11 AC3: in the evening it's tomorrow's; a notice says so, and the card then says it's set. */
    @Test
    void f11_aCheapSellerDay_isSetForTomorrow_andSaysSo() {
        Content.useVoice(Voice.ENGLISH);
        broke(320);
        assertEquals("Tomorrow’s sellers bring things you can afford.",
                LowCashCards.cheapDayLine(display.rendered.lowCash()));
        stall.cards().cheapSellerDay();
        assertNull(display.card);
        committed();
        assertEquals("ui_cheap_notice_tomorrow", display.rendered.noticeLineId());
        assertNull(display.card, "still broke, but they've already chosen");
        assertEquals("It’s tomorrow.", LowCashCards.cheapDayLine(display.rendered.lowCash()));
        int before = commits.size();
        stall.cards().help();
        stall.cards().cheapSellerDay();
        assertEquals(before, commits.size(), "it's set once");
    }

    /** With too little for any seller, a cheap-seller day can't help, and the card says what one needs. */
    @Test
    void f11_withTooLittleForAnySeller_theCheapDayRests() {
        Content.useVoice(Voice.ENGLISH);
        broke(5);
        assertFalse(display.rendered.lowCash().canSendSellers());
        assertEquals("Sellers need at least ₹12 in cash.", LowCashCards.cheapDayLine(display.rendered.lowCash()));
        assertTrue(display.rendered.lowCash().canBorrow(), "Periyappa is always there (DR4)");
    }

    /** Scrap is chosen in the godown: the card goes, and the godown opens. */
    @Test
    void f11_scrapSomething_opensTheGodown() {
        broke(320);
        stall.cards().scrapSomething();
        assertNull(display.card);
        assertEquals(1, godowns);
    }

    /** LC-2: a screen made again, for a new text size, shows the same card. */
    @Test
    void aRebuiltScreenShowsTheSameCard() {
        broke(320);
        stall.cards().loanTerms();
        FakeDisplay rebuilt = new FakeDisplay();
        stall.attach(rebuilt);
        assertEquals(Card.LOAN_TERMS, rebuilt.card);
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
            // Not what these tests ask about.
        }
    }
}
