package io.github.rameshkumark24.bazaarboss.tools.content;

import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.fails;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.passes;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.release;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.sources;

import org.junit.jupiter.api.Test;

/**
 * Categories (TRD §4.4) and tuning's reputation and bohni numbers (PRD F2, F8): each reference resolves, each
 * number is one the rules can play, and the message says where.
 */
class CategoryAndTuningRulesTest {

    @Test
    void anItemInACategoryContentDoesntHaveFails() {
        fails(release(sources().withItems(Fixtures.ITEMS.replace("\"categoryId\": \"brass\"",
                "\"categoryId\": \"silver\""))), "content/*.json", "item lamp names no known category, silver");
    }

    @Test
    void twoCategoriesWithOneIdFail() {
        fails(release(sources().withItems(Fixtures.ITEMS.replace("[{\"id\": \"brass\", \"nameLineId\": \"category_brass\"}]",
                "[{\"id\": \"brass\", \"nameLineId\": \"category_brass\"}, {\"id\": \"brass\","
                        + " \"nameLineId\": \"category_brass\"}]"))), "content/*.json", "two categories share the id brass");
    }

    @Test
    void aPackWithNoCategoriesFails() {
        fails(release(sources().withItems(Fixtures.ITEMS.replace("[{\"id\": \"brass\", \"nameLineId\": \"category_brass\"}]",
                "[]"))), "content/*.json", "never empty");
    }

    @Test
    void aCategoryNameTheCsvLacksFails() {
        fails(release(sources().withItems(Fixtures.ITEMS.replace("\"nameLineId\": \"category_brass\"",
                "\"nameLineId\": \"category_copper\""))), "items.json, category brass",
                "asks for the line category_copper");
    }

    /** DR22: bad faith costs reputation, so a badFaith that adds some is refused. */
    @Test
    void badFaithThatDoesntCostReputationFails() {
        fails(release(sources().withTuning(Fixtures.TUNING.replace("\"badFaith\": -3", "\"badFaith\": 2"))),
                "content/*.json", "tuning", "bad faith costs reputation");
    }

    /** A customer always opens past their walk-away price: a swing of 100% would open on it at reputation 100. */
    @Test
    void aMarkupSwingOfTheWholeMarkupFails() {
        fails(release(sources().withTuning(Fixtures.TUNING.replace("\"markupSwingBp\": 3000",
                "\"markupSwingBp\": 10000"))), "content/*.json", "markup swing is 0–9,999 bp");
    }

    @Test
    void aBohniOfTheWholePriceFails() {
        fails(release(sources().withTuning(Fixtures.TUNING.replace("\"bohniBp\": 500", "\"bohniBp\": 10000"))),
                "content/*.json", "bohni takes 0–9,999 bp");
    }

    /** DR6's spread past 30% of the worth would let a walk-away price cross to the other side of the market. */
    @Test
    void aWalkAwaySpreadPastItsCapFails() {
        fails(release(sources().withTuning(Fixtures.TUNING.replace("\"walkAwaySpreadBp\": 1000",
                "\"walkAwaySpreadBp\": 3001"))), "content/*.json", "the walk-away spread is 0–3000 bp");
    }

    /** F7: Periyappa's head start is part of the shop's target, never all of it, or the goal would start full. */
    @Test
    void aHeadStartOfTheWholeTargetFails() {
        fails(release(sources().withTuning(Fixtures.TUNING.replace("\"giftHeadStartBp\": 2000",
                "\"giftHeadStartBp\": 10000"))), "content/*.json", "fills 0–9,999 bp of the first bar");
    }

    @Test
    void aTuningMissingItsGoalFails() {
        fails(release(sources().withTuning(Fixtures.TUNING.replace(", \"goal\": {\"shopTarget\": 25000,"
                + " \"giftHeadStartBp\": 2000}", ""))), "content/*.json", "tuning has no \"goal\"");
    }

    @Test
    void aTuningMissingItsReputationNumbersFails() {
        fails(release(sources().withTuning(Fixtures.TUNING.replace(", \"patienceStep\": 25", ""))),
                "content/*.json", "tuning.reputation has no \"patienceStep\"");
    }

    @Test
    void theShippedNumbersPass() {
        passes(release(sources()));
    }
}
