package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.day.Kanakku;
import io.github.rameshkumark24.bazaarboss.logic.day.KanakkuView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/** DR29: the kanakku leads with the best deal and ends on tomorrow's teaser; a loss is never the last word (F10). */
class Dr29TheDayEndsOnAHighTest {

    @Test
    void dr29_theBestDealComesFirst_andTheTeaserLast() {
        List<KanakkuView.Part> parts = KanakkuView.PARTS;
        assertEquals(KanakkuView.Part.BEST_DEAL, parts.get(0));
        assertEquals(KanakkuView.Part.TEASER, parts.get(parts.size() - 1));
        assertTrue(parts.indexOf(KanakkuView.Part.LESSONS) < parts.indexOf(KanakkuView.Part.BEST_EVER));
        assertEquals(KanakkuView.Part.values().length, parts.size(), "every part is on the one screen (F10 AC5)");
    }

    /** F10 AC1, AC2: the highest profit leads, the earlier on a tie; the loss is in the list, with its one Lesson. */
    @Test
    void aDayWithALoss_leadsWithItsBestDeal_andTeachesOnce() {
        KanakkuView day = view(Arrays.asList(bought(1, 400), sold(2, 400, 640), sold(3, 500, 380), sold(4, 100, 340),
                sold(5, 300, 250)), null);
        assertEquals(640, day.best().price());
        assertEquals(400, day.best().cost());
        assertEquals(240, day.best().profit().longValue());
        assertEquals(240 - 120 + 240 - 50, day.profit(), "what was bought isn't a loss");
        assertEquals(5, day.deals().size());
        assertTrue(day.deals().get(0).bought());
        assertNull(day.deals().get(0).profit());
        assertEquals(Collections.singletonList(LineId.EVENING_LOSS), day.lessonLineIds(), "once, for two losses");
    }

    /** A day of losses has no best deal: the screen says so plainly, never "best: −₹120". */
    @Test
    void aLossIsNeverTheBestDeal() {
        KanakkuView day = view(Arrays.asList(sold(1, 500, 380), sold(2, 300, 300)), sold(1, 500, 380));
        assertNull(day.best());
        assertEquals(-120, day.profit());
        assertFalse(day.bestEverIsToday(), "nothing to celebrate");
        assertNull(day.bestEver(), "nor is it the best ever");
        assertTrue(day.soldBefore());
    }

    /** "What you bought can sell tomorrow." is true only when nothing was sold: a lamp resold at a loss is gone. */
    @Test
    void whatWasBought_canSellTomorrow_onlyIfNothingWasSold() {
        assertTrue(view(Arrays.asList(bought(1, 400), bought(2, 300)), null).onlyBought());
        assertFalse(view(Arrays.asList(bought(1, 600), sold(2, 600, 500)), null).onlyBought());
        assertFalse(view(Collections.<DealRecord>emptyList(), null).onlyBought(), "no deals has its own words");
    }

    /** "No deals today", still followed by the teaser; and before any sale, no best deal ever (F10). */
    @Test
    void aDayWithNoDeals_stillEndsOnTheTeaser() {
        KanakkuView day = view(Collections.<DealRecord>emptyList(), null);
        assertTrue(day.deals().isEmpty());
        assertNull(day.best());
        assertNull(day.bestEver());
        assertFalse(day.soldBefore());
        assertEquals(0, day.profit());
        assertTrue(day.lessonLineIds().isEmpty());
        assertEquals("teaser_wants_brass", day.teaserLineId());
    }

    @Test
    void theBestDealEver_saysWhenTodaySetIt() {
        DealRecord today = sold(7, 400, 900);
        assertTrue(view(Arrays.asList(today), today).bestEverIsToday());
        assertFalse(view(Arrays.asList(today), sold(2, 100, 2_000)).bestEverIsToday());
    }

    /** F23 AC8: the day's marigolds, of three for each deal; and what it put in the goal's bar, which no loss takes out. */
    @Test
    void aDaysDeals_addUpTheirMarigolds_andWhatTheyPutInTheGoal() {
        KanakkuView day = view(Arrays.asList(bought(1, 400), sold(2, 500, 900), sold(3, 900, 650)), null);
        int each = 0;
        for (KanakkuView.Deal deal : day.deals()) {
            assertTrue(deal.marigolds() >= 0 && deal.marigolds() <= 3);
            each += deal.marigolds();
        }
        assertEquals(each, day.marigolds());
        assertEquals(6, day.marigolds(), "two at their limit, and one sold at a loss under the market");
        assertEquals(9, day.marigoldsMost());
        assertEquals(400, day.towardGoal(), "the one profit, whatever was lost");

        KanakkuView quiet = view(Collections.<DealRecord>emptyList(), null);
        assertEquals(0, quiet.marigolds());
        assertEquals(0, quiet.marigoldsMost());
        assertEquals(0, quiet.towardGoal());
    }

    private static KanakkuView view(List<DealRecord> deals, DealRecord bestEver) {
        return KanakkuView.of(new Kanakku(deals, 0, true), bestEver, "teaser_wants_brass", Packs.slice());
    }

    private static DealRecord bought(long seq, long price) {
        return new DealRecord(seq, seq, Packs.BRASS_LAMP, Direction.SELLS, price, price, null, 1,
                LineId.REPUTATION_FAIR_DEAL, price, 700, false, false, 0, 3);
    }

    private static DealRecord sold(long seq, long cost, long price) {
        return new DealRecord(seq, seq, Packs.BRASS_LAMP, Direction.BUYS, price, cost, price - cost, 1,
                LineId.REPUTATION_FAIR_DEAL, price, 700, false, false, 0, 3);
    }
}
