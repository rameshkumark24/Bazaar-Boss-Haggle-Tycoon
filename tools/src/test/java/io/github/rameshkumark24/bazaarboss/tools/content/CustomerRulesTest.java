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

    /** Phase 26: a personality with nothing to say at a moment it reaches would show another's line, or an ID. */
    @Test
    void aPersonalityWithNoLinesForAMomentFails() {
        fails(release(sources().withCustomers(Fixtures.CUSTOMERS.replace(" \"reason_call_back\": [\"reason_words\"],",
                ""))), "customers.json, personality emotional_seller", "has no lines for reason_call_back");
    }

    @Test
    void aPersonalitysLineWithNoRowFails() {
        fails(release(sources().withCustomers(Fixtures.CUSTOMERS.replace("[\"farewell_words\"]}", "[\"farewell_gone\"]}"))),
                "customers.json, personality emotional_seller", "asks for the line farewell_gone");
    }

    /** The mood words' steps fall: a step not below the one before leaves a word that could never show. */
    @Test
    void moodWordStepsThatDontFallFail() {
        fails(release(sources().withCustomers(Fixtures.CUSTOMERS.replace("\"firmFromMood\": -15", "\"firmFromMood\": 10"))),
                "customers.json, personality emotional_seller", "firmFromMood is 10, not below hopefulFromMood's 10");
    }

    @Test
    void moodWordStepsThatFallPass() {
        passes(release(sources().withCustomers(Fixtures.CUSTOMERS.replace("\"firmFromMood\": -15", "\"firmFromMood\": 9"))));
    }

    @Test
    void aConcessionWhoseLeastIsAboveItsMostFails() {
        fails(release(sources().withCustomers(Fixtures.CUSTOMERS.replace("\"concedeMinBp\": 1000", "\"concedeMinBp\": 9500"))),
                "customers.json, personality emotional_seller", "concedeMinBp is 9500, above concedeMaxBp's 9000");
    }

    @Test
    void aConcessionFixedAtOneShareMayPass() {
        passes(release(sources().withCustomers(Fixtures.CUSTOMERS.replace("\"concedeMinBp\": 1000", "\"concedeMinBp\": 9000"))));
    }

    /** A game opens with a walk-in seller (PRD F1), so a pack where nobody sells could never start one. */
    @Test
    void aPackWithNoWalkInSellerFails() {
        fails(release(sources(VERDICT_SELL).withCustomers(buyerOnly(Fixtures.CUSTOMERS))), "content/*.json",
                "a game opens with a walk-in seller");
    }

    /** Only a personality's rules know which ways it trades: the emotional seller never buys. */
    @Test
    void aCustomerWhoBuysFromAPersonalityWhoOnlySellsFails() {
        fails(release(sources(VERDICT_SELL).withCustomers(alsoBuys(Fixtures.CUSTOMERS))),
                "customers.json, customer type seller", "emotional_seller only sells");
    }

    @Test
    void aCustomerWhoSellsWithNoVerdictForIt_fails() {
        fails(release(sources().withCustomers(Fixtures.CUSTOMERS.replace("\"verdictBuyLineId\": \"verdict_buy\"",
                "\"verdictBuyLineId\": null"))), "customer type seller", "needs a verdictBuyLineId");
    }

    @Test
    void aVerdictForAWayTheCustomerDoesntTrade_fails() {
        fails(release(sources(VERDICT_SELL).withCustomers(Fixtures.CUSTOMERS.replace("\"verdictSellLineId\": null",
                "\"verdictSellLineId\": \"verdict_sell\""))), "customer type seller", "has no verdictSellLineId");
    }

    @Test
    void aCustomerWhoNeitherBuysNorSellsFails() {
        fails(release(sources().withCustomers(buyerOnly(Fixtures.CUSTOMERS).replace("\"buys\": true",
                "\"buys\": false"))), "customer type seller", "buys, sells or both");
    }

    @Test
    void aFavouriteCategoryContentDoesntHaveFails() {
        fails(release(sources().withCustomers(Fixtures.CUSTOMERS.replace("\"favouriteCategoryIds\": []",
                "\"favouriteCategoryIds\": [\"silver\"]"))), "content/*.json", "seller loves no known category, silver");
    }

    @Test
    void aFavouriteCategoryContentHasPasses() {
        passes(release(sources().withCustomers(Fixtures.CUSTOMERS.replace("\"favouriteCategoryIds\": []",
                "\"favouriteCategoryIds\": [\"brass\"]"))));
    }

    /** The selling verdict's two rows: a buyer's verdict is a line about the customer (CL-1). */
    private static final String[] VERDICT_SELL = {
        "verdict_sell.m,He’d have gone to {price}.,{price} varaikkum poyiruppaaru.,Woh {price} tak de deta.,40,Verdict",
        "verdict_sell.f,She’d have gone to {price}.,{price} varaikkum poyiruppaanga.,Woh {price} tak de deti.,40,Verdict",
    };

    /** The fixture's customer type, buying as well as selling. */
    private static String alsoBuys(String customers) {
        return customers.replace("\"buys\": false", "\"buys\": true").replace("\"verdictSellLineId\": null",
                "\"verdictSellLineId\": \"verdict_sell\"");
    }

    /** The fixture's customer type, buying instead of selling. */
    private static String buyerOnly(String customers) {
        return alsoBuys(customers).replace("\"sells\": true", "\"sells\": false").replace(
                "\"verdictBuyLineId\": \"verdict_buy\"", "\"verdictBuyLineId\": null");
    }

    @Test
    void theGamesOwnPersonalityWithItsNumbersPasses() {
        passes(release(sources()));
    }
}
