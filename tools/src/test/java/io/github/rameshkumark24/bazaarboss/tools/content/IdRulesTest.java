package io.github.rameshkumark24.bazaarboss.tools.content;

import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.fails;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.passes;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.release;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.sources;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.Test;

/** Line IDs are permanent (TRD §4.2): well formed, used once, known, resolved, and never removed once shipped. */
class IdRulesTest {

    @Test
    void aMalformedIdFails() {
        fails(release("UI Offer,Offer {price},,,24,Button"), Fixtures.ADDED_LINE + ", UI Offer", "isn’t a line ID");
        fails(release("ui-offer,Offer {price},,,24,Button"), "ui-offer", "isn’t a line ID");
        fails(release("offer,Offer {price},,,24,Button"), "offer", "isn’t a line ID");
        fails(release("ui_offer.x,Offer {price},,,24,Button"), "ui_offer.x", "isn’t a line ID");
    }

    @Test
    void aWellFormedIdPasses() {
        passes(release("ui_offer,Offer {price},,,24,Button", "ui_offer_2,Offer {price} now,,,24,Button"));
    }

    @Test
    void aDuplicateIdFails() {
        fails(release("ui_offer,Offer {price},,,24,Button", "ui_offer,Make an offer,,,24,Button"),
                Fixtures.SECOND_ADDED_LINE + ", ui_offer", "the second row with this ID");
    }

    @Test
    void anIdInAnUnknownFamilyFails() {
        fails(release("shop_title,Shop,,,24,Title"), "shop_title", "a family the validator doesn’t know");
    }

    @Test
    void aLineThePackNamesButTheCsvLacksFails() {
        byte[] csv = Fixtures.csv().replace("customer_seller,Seller,,,24,Customer type name\n", "")
                .getBytes(java.nio.charset.StandardCharsets.UTF_8);
        fails(release(sources().withStrings(csv)), "customers.json, customer type seller",
                "asks for the line customer_seller");
    }

    @Test
    void aLineAboutTheCustomerThePackNamesNeedsBothRows() {
        byte[] csv = Fixtures.csv().replaceAll("verdict_buy\\.f,[^\n]*\n", "")
                .getBytes(java.nio.charset.StandardCharsets.UTF_8);
        fails(release(sources().withStrings(csv)), "customers.json, customer type seller", "no verdict_buy.f row");
    }

    @Test
    void aLineLogicHandsOutButTheCsvLacksFails() {
        fails(release(sources().withCodeLineIds(Arrays.asList("mood_firm", "item_lamp"))), "logic’s LineId",
                "asks for the line mood_firm", "no mood_firm.m row");
    }

    @Test
    void everyLineTheCodeAndThePackAskForPasses() {
        passes(release(sources("mood_firm.m,Firm,Uruthi,Adiyal,12,Mood", "mood_firm.f,Firm,Uruthi,Adiyal,12,Mood")
                .withCodeLineIds(Arrays.asList("mood_firm", "item_lamp", "customer_seller", "verdict_buy"))));
    }

    @Test
    void anIdThatShippedAndIsGoneFails() {
        fails(release(sources().withShipped("# shipped in 1.0\nitem_lamp\nitem_kettle\nlamp\n")),
                "ids-ever-shipped.txt, item_kettle", "has shipped and is gone", "BR-4");
    }

    @Test
    void everyIdThatShippedStillHerePasses() {
        passes(release(sources().withShipped("# shipped in 1.0\nitem_lamp\nlamp\nemotional_seller\nseller\nverdict_buy.f\n")));
    }

    @Test
    void contentJsonTheGameCantReadFails() {
        fails(release(sources().withCustomers(Fixtures.CUSTOMERS.replace("\"gender\": \"f\"", "\"gender\": \"x\""))),
                "content/*.json", "gender", "not m or f");
        fails(release(sources().withCustomers(Fixtures.CUSTOMERS.replace("\"sells\"", "\"sell\""))),
                "content/*.json", "sell");
    }

    /** A number past what the game holds (an int) is refused, never wrapped into another number that passes. */
    @Test
    void aNumberTooBigForTheGameFails_neverWraps() {
        fails(release(sources().withCustomers(Fixtures.CUSTOMERS.replace("\"concedeBp\": 4000",
                "\"concedeBp\": 4294971296"))), "content/*.json", "concedeBp", "out of range");
        String tuning = Fixtures.TUNING.replace("6000", "4294973296"); // would wrap to 6000, which Tuning accepts
        fails(release(new ContentSources(Fixtures.csv().getBytes(StandardCharsets.UTF_8), Fixtures.ITEMS,
                Fixtures.CUSTOMERS, Fixtures.RIVALS, Fixtures.TEASERS, Fixtures.SPECIALS, Fixtures.MARKET,
                tuning, Fixtures.NEVER, Fixtures.NOT_IN_MENUS, Fixtures.ALLOWED, null, ContentValidator.bakedFont(),
                Collections.<String>emptyList())), "content/*.json", "conditionBp", "out of range");
    }

    @Test
    void contentJsonTheGameReadsPasses() {
        passes(release(sources()));
    }
}
