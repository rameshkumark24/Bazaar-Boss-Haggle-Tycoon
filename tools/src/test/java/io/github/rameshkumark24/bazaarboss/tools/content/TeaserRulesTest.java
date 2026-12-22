package io.github.rameshkumark24.bazaarboss.tools.content;

import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.fails;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.passes;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.release;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.sources;
import org.junit.jupiter.api.Test;

/** teasers.json (PRD DR27; Phase 19): a teaser that passes can always come true. */
class TeaserRulesTest {

    @Test
    void theFixturesTeaserPasses() {
        passes(release(sources()));
    }

    @Test
    void aTeaserWhoseCustomerNeverBuysFails() {
        String wants = Fixtures.TEASERS.replace("]}", ", {\"id\": \"wants_brass\", \"lineId\": \"teaser_brings_lamp\","
                + " \"customerTypeId\": \"seller\", \"wantsCategoryId\": \"brass\", \"bringsItemId\": null}]}");
        fails(release(sources().withTeasers(wants)), "content/*.json", "wants_brass has seller buying");
    }

    @Test
    void aTeaserForAnItemThePackLacksFails() {
        fails(release(sources().withTeasers(Fixtures.TEASERS.replace("\"bringsItemId\": \"lamp\"",
                "\"bringsItemId\": \"clock\""))), "content/*.json", "brings no known item, clock");
    }

    /** The first evening may have nothing to sell, and it still has a teaser. */
    @Test
    void noTeaserThatBringsSomethingFails() {
        fails(release(sources().withTeasers("{\"teasers\": []}")), "content/*.json", "no teaser brings an item");
    }

    @Test
    void aTeaserWithNoLineFails() {
        fails(release(sources().withTeasers(Fixtures.TEASERS.replace("teaser_brings_lamp", "teaser_brings_clock"))),
                "teasers.json, teaser brings_lamp", "teaser_brings_clock");
    }
}
