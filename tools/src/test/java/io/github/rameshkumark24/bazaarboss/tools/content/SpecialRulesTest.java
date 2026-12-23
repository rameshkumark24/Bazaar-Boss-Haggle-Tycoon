package io.github.rameshkumark24.bazaarboss.tools.content;

import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.fails;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.passes;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.release;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.sources;

import org.junit.jupiter.api.Test;

/** specials.json and customers.json's regulars (PRD DR26, F3; Phase 20a): each one that passes can come. */
class SpecialRulesTest {

    @Test
    void theFixturesSpecialsAndRegularPass() {
        passes(release(sources()));
    }

    /** Every calendar day has a special (F6 AC4), so there's at least one to have. */
    @Test
    void noSpecialsFails() {
        fails(release(sources().withSpecials("{\"specials\": []}")), "content/*.json",
                "each calendar day has a special");
    }

    @Test
    void aLotOfACategoryWithNoItemsFails() {
        fails(specials("\"lotCategoryId\": \"brass\"", "\"lotCategoryId\": \"toys\""), "special brass_lot", "toys");
    }

    @Test
    void aVisitorBringingAnItemThePackLacksFails() {
        fails(specials("\"bringsItemId\": \"lamp\"", "\"bringsItemId\": \"clock\""), "special lamp", "clock");
    }

    /** A lot or a visitor, never both and never neither. */
    @Test
    void aSpecialThatIsBothFails() {
        fails(specials("\"lotCategoryId\": null", "\"lotCategoryId\": \"brass\""), "special lamp", "one of the two");
    }

    @Test
    void aSpecialWithNoLineFails() {
        fails(specials("special_lamp", "special_clock"), "specials.json, special lamp", "special_clock");
    }

    @Test
    void twoRegularsOfOneTypeFail() {
        fails(release(sources().withCustomers(Fixtures.CUSTOMERS.replace("\"customer_regular_seller\"}]}",
                "\"customer_regular_seller\"}, {\"id\": \"another\", \"customerTypeId\": \"seller\","
                        + " \"nameLineId\": \"customer_regular_seller\"}]}"))), "content/*.json", "two regulars");
    }

    @Test
    void aRegularWithNoNameFails() {
        fails(release(sources().withCustomers(Fixtures.CUSTOMERS.replace("customer_regular_seller",
                "customer_regular_buyer"))), "customers.json, regular regular_seller", "customer_regular_buyer");
    }

    private static Problems specials(String with, String without) {
        return release(sources().withSpecials(Fixtures.SPECIALS.replace(with, without)));
    }
}
