package io.github.rameshkumark24.bazaarboss.tools.content;

import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.fails;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.passes;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.release;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.sources;

import org.junit.jupiter.api.Test;

/**
 * customers.json is checked against what the game plays, not only what it parses: content that passes never
 * crashes the game the first time a customer is served.
 */
class CustomerRulesTest {

    @Test
    void aPersonalityTheGameHasNoRulesForFails() {
        fails(release(sources().withCustomers(Fixtures.CUSTOMERS.replace("emotional_seller", "haggler"))),
                "customers.json, personality haggler", "no rules");
    }

    @Test
    void aNumberThePersonalitysRulesReadButTheContentLacksFails() {
        fails(release(sources().withCustomers(Fixtures.CUSTOMERS.replace("\"concedeBp\": 4000, ", ""))),
                "customers.json, personality emotional_seller", "has no concedeBp");
    }

    /** A negative markup opens below the line (DR8), so Accept would trip its check; a mood runs −100 to 100. */
    @Test
    void aNumberOutsideWhatTheRulesPlayFails() {
        fails(release(sources().withCustomers(Fixtures.CUSTOMERS.replace("\"markupBp\": 9000", "\"markupBp\": -2000"))),
                "customers.json, personality emotional_seller", "markupBp is -2000");
        fails(release(sources().withCustomers(Fixtures.CUSTOMERS.replace("\"moodStart\": 20", "\"moodStart\": 150"))),
                "customers.json, personality emotional_seller", "moodStart is 150");
    }

    /** A game opens with a walk-in seller (PRD F1), so a pack where nobody sells could never start one. */
    @Test
    void aPackWithNoWalkInSellerFails() {
        fails(release(sources().withCustomers(Fixtures.CUSTOMERS.replace("\"sells\": true", "\"sells\": false"))),
                "content/*.json", "sells");
    }

    @Test
    void theGamesOwnPersonalityWithItsNumbersPasses() {
        passes(release(sources()));
    }
}
