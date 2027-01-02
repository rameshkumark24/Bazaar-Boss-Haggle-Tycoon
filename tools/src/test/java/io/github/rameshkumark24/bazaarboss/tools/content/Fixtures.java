package io.github.rameshkumark24.bazaarboss.tools.content;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Collections;

/**
 * The validator's fixtures: a tiny content/ that passes every rule, changed one piece at a time. Each rule has
 * a fixture that fails and one that passes (BUILD-PLAN Phase 8), and the failing one checks the message says
 * where, since the owner fixes content from the message alone (IN-2).
 */
final class Fixtures {

    static final String ITEMS = "{\"categories\": [{\"id\": \"brass\", \"nameLineId\": \"category_brass\"}],"
            + " \"clues\": [{\"id\": \"heft\", \"kind\": \"weight\", \"genuineLineId\": \"clue_heft_real\","
            + " \"fakeLineId\": \"clue_heft_fake\"}, {\"id\": \"stamp\", \"kind\": \"marks\","
            + " \"genuineLineId\": \"clue_stamp_real\", \"fakeLineId\": \"clue_stamp_fake\"}],"
            + " \"items\": [{\"id\": \"lamp\", \"categoryId\": \"brass\", \"nameLineId\": \"item_lamp\","
            + " \"rarity\": \"common\", \"baseValue\": 700, \"scrapValue\": 150, \"conditionMin\": 2,"
            + " \"conditionMax\": 5, \"fakeChanceBp\": 0, \"clues\": [\"heft\", \"stamp\"],"
            + " \"artKit\": \"lamp:brass\"}]}";
    /** The game's own personality, with its shipped numbers, so the rules can play it. */
    static final String CUSTOMERS = "{\"personalities\": [{\"id\": \"emotional_seller\", \"patienceStart\": 4,"
            + " \"params\": {\"walkAwayBp\": 6500, \"markupBp\": 9000, \"moodStart\": 20, \"insultGapBp\": 4500,"
            + " \"insultMood\": -35, \"insultPatience\": 2, \"creepBelowBp\": 500, \"creepMood\": -10, \"creepPatience\": 1,"
            + " \"fairMoveMood\": 10, \"firstOfferMood\": 0, \"concedeBp\": 4000, \"concedePerMoodBp\": 20,"
            + " \"concedeMinBp\": 1000, \"concedeMaxBp\": 9000, \"walkAtMood\": -60, \"lastPriceBp\": 5000, \"callBackChanceBp\": 6000,"
            + " \"callBackConcedeBp\": 5000, \"pleasedFromMood\": 40,"
            + " \"hopefulFromMood\": 10, \"firmFromMood\": -15, \"annoyedFromMood\": -45}, \"lineSets\": {"
            + "\"reason_opening\": [\"reason_words\"], \"reason_holds\": [\"reason_words\"],"
            + " \"reason_regular_sold\": [\"reason_words\"],"
            + " \"reason_counter_warm\": [\"reason_words\"], \"reason_counter_firm\": [\"reason_words\"],"
            + " \"reason_counter_sore\": [\"reason_words\"], \"reason_last_price\": [\"reason_words\"],"
            + " \"reason_call_back\": [\"reason_words\"], \"lesson_insulted\": [\"lesson_words\"],"
            + " \"lesson_out_of_patience\": [\"lesson_words\"], \"verdict_buy\": [\"verdict_buy\"],"
            + " \"farewell_deal\": [\"farewell_words\"], \"farewell_left\": [\"farewell_words\"],"
            + " \"farewell_let_go\": [\"farewell_words\"]}}],"
            + " \"customerTypes\": [{\"id\": \"seller\", \"personalityId\": \"emotional_seller\","
            + " \"nameLineId\": \"customer_seller\", \"buys\": false, \"sells\": true, \"gender\": \"f\","
            + " \"favouriteCategoryIds\": [], \"verdictBuyLineId\": \"verdict_buy\", \"verdictSellLineId\": null}],"
            + " \"regulars\": [{\"id\": \"regular_seller\", \"customerTypeId\": \"seller\","
            + " \"nameLineId\": \"customer_regular_seller\"}]}";
    static final String SPECIALS = "{\"specials\": [{\"id\": \"brass_lot\", \"lineId\": \"special_brass_lot\","
            + " \"lotCategoryId\": \"brass\", \"customerTypeId\": null, \"bringsItemId\": null}, {\"id\": \"lamp\","
            + " \"lineId\": \"special_lamp\", \"lotCategoryId\": null, \"customerTypeId\": \"seller\","
            + " \"bringsItemId\": \"lamp\"}]}";
    static final String TEASERS = "{\"teasers\": [{\"id\": \"brings_lamp\", \"lineId\": \"teaser_brings_lamp\","
            + " \"customerTypeId\": \"seller\", \"wantsCategoryId\": null, \"bringsItemId\": \"lamp\"}]}";
    static final String RIVALS = "{\"rivals\": [{\"id\": \"murugan\", \"nameLineId\": \"rival_murugan\","
            + " \"gender\": \"m\", \"budgetMin\": 1500, \"budgetMax\": 3500, \"riskBp\": 9000,"
            + " \"favouriteCategoryIds\": [\"brass\"], \"lineSets\": {\"dealer_bid\": [\"dealer_bid_words\"],"
            + " \"dealer_out\": [\"dealer_words\"], \"dealer_won\": [\"dealer_words\"], \"dealer_lost\":"
            + " [\"dealer_words\"]}}, {\"id\": \"selvi\", \"nameLineId\": \"rival_selvi\","
            + " \"gender\": \"f\", \"budgetMin\": 1200, \"budgetMax\": 3000, \"riskBp\": 10500,"
            + " \"favouriteCategoryIds\": [], \"lineSets\": {\"dealer_bid\": [\"dealer_bid_words\"],"
            + " \"dealer_out\": [\"dealer_words\"], \"dealer_won\": [\"dealer_words\"], \"dealer_lost\":"
            + " [\"dealer_words\"]}}]}";
    static final String MARKET = "{\"contentVersion\": 1, \"bazaarSteps\": [[0, 1]]}";
    static final String TUNING = "{\"tuning\": {\"startingCash\": 2500, \"conditionBp\": [6000, 7000, 8000, 9000,"
            + " 10000], \"scrapMarginBp\": 2000, \"bohniBp\": 500, \"walkAwaySpreadBp\": 1000, \"rarityWeights\":"
            + " [60, 30, 10], \"godownLimit\": 60, \"reputation\":"
            + " {\"start\": 50, \"fairDeal\": 1, \"badFaith\": -3, \"patienceStep\": 25, \"markupSwingBp\": 3000},"
            + " \"goal\": {\"shopTarget\": 25000, \"giftHeadStartBp\": 2000}, \"stall\": {\"displaySlots\": 4,"
            + " \"shopDisplaySlots\": 6,"
            + " \"customersMin\": 5, \"customersMax\": 8, \"waitingAtOnce\": 3}, \"auction\": {\"peekMs\": 10000,"
            + " \"countdownMs\": 5000, \"lotMin\": 3, \"lotMax\": 5, \"peekShown\": 2, \"bidSteps\": [50, 100],"
            + " \"openingBp\": 3300, \"estimateErrorBp\": 2000, \"favouriteBp\": 2500, \"rivalWaitMinMs\": 800,"
            + " \"rivalWaitMaxMs\": 2500, \"smallSack\": {\"openingOfCashBp\": 6000, \"kinds\": 10,"
            + " \"worthBelow\": 1300, \"rivalsBp\": 6500}}, \"floor\": {\"brokeBelow\": 500, \"loan\": 1000,"
            + " \"repayShareBp\": 2000}, \"comeBack\": {\"welcomeGapDays\": 3, \"starterItems\": 4,"
            + " \"starterPriceBp\": 3000, \"visitorOffBp\": 1500, \"regularEveryDays\": 2}}}";
    static final String NEVER = "# gambling\nbet\njackpot\nloot box\nsatta\nreal money\n";
    static final String NOT_IN_MENUS = "win cash\nhurry\noops\n";
    static final String ALLOWED = "Game money. No real money.\n";

    /** The rows every fixture starts with: the lines the fixture pack names. */
    static final String[] BASE = {
        "item_lamp,Lamp,,,24,Item name",
        "customer_seller,Seller,,,24,Customer type name",
        "verdict_buy.m,He’d have taken {price}.,{price}-ku kuduthiruppaaru.,Woh {price} mein de deta.,40,Verdict",
        "verdict_buy.f,She’d have taken {price}.,{price}-ku kuduthiruppaanga.,Woh {price} mein de deti.,40,Verdict",
        "reason_words.m,Hm. {price}.,Hm. {price}.,Hm. {price}.,60,Spoken: every line the personality says",
        "reason_words.f,Hm. {price}.,Hm. {price}.,Hm. {price}.,60,Spoken: every line the personality says",
        "lesson_words.m,Lesson: start nearer.,Lesson: pakkathula start pannunga.,Lesson: paas se shuru karo.,120,Lesson",
        "lesson_words.f,Lesson: start nearer.,Lesson: pakkathula start pannunga.,Lesson: paas se shuru karo.,120,Lesson",
        "farewell_words.m,Bye!,Varen!,Bye!,60,Spoken: every goodbye",
        "farewell_words.f,Bye!,Varen!,Bye!,60,Spoken: every goodbye",
        "category_brass,Brass,,,24,Category name",
        "clue_heft_real,Heavy for its size.,,,64,Inspect: a genuine weight",
        "clue_heft_fake,Light for its size.,,,64,Inspect: a fake weight",
        "clue_stamp_real,A deep stamp.,,,64,Inspect: genuine marks",
        "clue_stamp_fake,A blurred stamp.,,,64,Inspect: fake marks",
        "rival_murugan,Murugan,,,16,A rival's name",
        "rival_selvi,Selvi,,,16,A rival's name",
        "dealer_bid_words,{price}!,{price}!,{price}!,60,Spoken: a rival bids",
        "dealer_words,Well!,Sari!,Achha!,60,Spoken: everything else a rival says",
        "teaser_brings_lamp,Tomorrow: a lamp.,Naalaikku: oru lamp.,Kal: ek lamp.,80,Tomorrow's teaser",
        "customer_regular_seller,Regular seller,,,24,A regular's name",
        "special_brass_lot,A brass lot.,Oru brass lot.,Ek peetal ka lot.,80,Today's special",
        "special_lamp,A lamp is here.,Oru lamp vandhirukku.,Ek lamp aaya hai.,80,Today's special",
    };

    /** The strings.csv line of the first row a test adds: after the header and the base rows. */
    static final String ADDED_LINE = "strings.csv line " + (BASE.length + 2);
    /** The line of the second row a test adds. */
    static final String SECOND_ADDED_LINE = "strings.csv line " + (BASE.length + 3);

    private Fixtures() {
    }

    /** strings.csv: the header, the base rows, then these. */
    static String csv(String... rows) {
        StringBuilder csv = new StringBuilder(StringTable.HEADER).append('\n');
        for (String row : BASE) {
            csv.append(row).append('\n');
        }
        for (String row : rows) {
            csv.append(row).append('\n');
        }
        return csv.toString();
    }

    /** The passing content/, with these rows added to strings.csv. */
    static ContentSources sources(String... rows) {
        return new ContentSources(csv(rows).getBytes(StandardCharsets.UTF_8), ITEMS, CUSTOMERS, RIVALS, TEASERS,
                SPECIALS, MARKET, TUNING, NEVER, NOT_IN_MENUS, ALLOWED, null, ContentValidator.bakedFont(),
                Collections.<String>emptyList());
    }

    static Problems release(String... rows) {
        return ContentValidator.validate(sources(rows), ContentValidator.Mode.RELEASE).problems();
    }

    static Problems release(ContentSources sources) {
        return ContentValidator.validate(sources, ContentValidator.Mode.RELEASE).problems();
    }

    /** It stops the build, with an error that says this. */
    static void fails(Problems problems, String... says) {
        assertTrue(problems.hasErrors(), "expected an error, got:\n" + problems);
        for (String text : says) {
            assertTrue(problems.toString().contains(text), "expected “" + text + "” in:\n" + problems);
        }
    }

    /** Nothing stops the build. */
    static void passes(Problems problems) {
        assertFalse(problems.hasErrors(), problems.toString());
    }
}
