package io.github.rameshkumark24.bazaarboss.tools.content;

import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.fails;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.passes;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.release;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.sources;

import org.junit.jupiter.api.Test;

/**
 * rivals.json and the auction's tuning (PRD F5, §7.6; Phase 17): content that passes always makes an auction the
 * game can run. Each failure names the rival or the number, so the fix is obvious.
 */
class RivalRulesTest {

    @Test
    void theFixturesRivalsPass() {
        passes(release(sources()));
    }

    @Test
    void aBudgetWhoseLeastIsOverItsMostFails() {
        fails(release(sources().withRivals(Fixtures.RIVALS.replace("\"budgetMin\": 1500", "\"budgetMin\": 4000"))),
                "content/*.json", "murugan", "its least no more than its most");
    }

    @Test
    void aRiskOutsideHalfToOneAndAHalfOfTheEstimateFails() {
        fails(release(sources().withRivals(Fixtures.RIVALS.replace("\"riskBp\": 9000", "\"riskBp\": 20000"))),
                "content/*.json", "murugan", "riskBp is 20000");
    }

    @Test
    void aFavouriteCategoryThePackLacksFails() {
        fails(release(sources().withRivals(Fixtures.RIVALS.replace("[\"brass\"]", "[\"silver\"]"))),
                "content/*.json", "murugan loves no known category, silver");
    }

    /** An auction has two rivals in v1 (PRD §7.6). */
    @Test
    void fewerRivalsThanAnAuctionHasFails() {
        String one = Fixtures.RIVALS.substring(0, Fixtures.RIVALS.indexOf(", {\"id\": \"selvi\"")) + "]}";
        fails(release(sources().withRivals(one)), "content/*.json", "an auction has 2 rivals");
    }

    @Test
    void aRivalWhoseNameHasNoLineFails() {
        fails(release(sources().withRivals(Fixtures.RIVALS.replace("rival_selvi", "rival_kumar"))),
                "rivals.json, rival selvi", "rival_kumar");
    }

    /** Each rival speaks as they bid, stop, win and lose (F5; Phase 27): a moment with no line fails, and so does its row. */
    @Test
    void aRivalWithNothingToSayFails() {
        String none = Fixtures.RIVALS.replace("\"dealer_won\": [\"dealer_words\"], ", "");
        fails(release(sources().withRivals(none)), "content/*.json", "not for each of");
        fails(release(sources().withRivals(Fixtures.RIVALS.replace("\"dealer_won\": [\"dealer_words\"]",
                "\"dealer_won\": []"))), "content/*.json", "murugan: has no line for dealer_won");
        fails(release(sources().withRivals(Fixtures.RIVALS.replace("[\"dealer_bid_words\"]",
                "[\"reason_words\"]"))), "content/*.json", "isn't a dealer's line");
        fails(release(sources().withRivals(Fixtures.RIVALS.replace("[\"dealer_bid_words\"]",
                "[\"dealer_bid_shout\"]"))), "rivals.json, rival selvi", "dealer_bid_shout");
    }

    /** The peek shows part of the lot, never all of it (F5): a peek of 3 from a lot of 3 shows everything. */
    @Test
    void aPeekThatShowsTheWholeLotFails() {
        fails(release(sources().withTuning(Fixtures.TUNING.replace("\"peekShown\": 2", "\"peekShown\": 3"))),
                "content/*.json", "the peek shows some, never all");
    }

    @Test
    void aRivalSlowerThanTheCountdownFails() {
        fails(release(sources().withTuning(Fixtures.TUNING.replace("\"rivalWaitMaxMs\": 2500",
                "\"rivalWaitMaxMs\": 6000"))), "content/*.json", "inside the countdown");
    }
}
