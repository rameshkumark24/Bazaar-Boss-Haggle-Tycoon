package io.github.rameshkumark24.bazaarboss.logic.haggle;

import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.PACK;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.STEPS;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.buyer;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.opened;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.testing.Haggles;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import java.util.Collections;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

/**
 * F2 AC9 and F3: each of the five personalities reacts visibly to the habit it punishes, with a line that says
 * so (DR10), and harder than the others do. The haggle lab checks it again by eye in Phase 11.
 */
class PersonalitiesTest {

    private static final String[] ALL = {"emotional_seller", "tough_bargainer", "rushed_buyer", "collector",
        "con_artist"};

    private static Judgement judge(String personality, Round round) {
        return Personalities.of(PACK.personality(personality)).judge(round);
    }

    private static Side sideFor(String personality) {
        return Personalities.of(PACK.personality(personality)).plays(Direction.SELLS) ? Side.BUYING : Side.SELLING;
    }

    @Test
    void everyPersonalityInContentHasRules_andItsNumbersPlay() {
        for (PersonalityDef def : PACK.personalities()) {
            assertEquals(Collections.<String>emptyList(), HaggleRules.contentProblems(def, PACK), def.id());
        }
        assertEquals(ALL.length, PACK.personalities().size());
    }

    /** The emotional seller: an insulting lowball costs the most mood, and two rounds of patience. */
    @Test
    void theEmotionalSellerPunishesInsults_hardest() {
        Judgement insult = judge("emotional_seller", new Round(Side.BUYING, 800, 300, -1, 0, false));
        assertEquals(LineId.REASON_INSULT, insult.reasonId);
        assertEquals(2, insult.patienceCost);
        for (String other : ALL) {
            Judgement theirs = judge(other, new Round(sideFor(other), 800, sideFor(other) == Side.BUYING ? 300 : 1300,
                    -1, 0, false));
            assertTrue(insult.moodDelta <= theirs.moodDelta, other + " minds an insult more than the emotional seller");
        }
    }

    /** The tough bargainer: a small step up costs much mood and two rounds; it barely annoys the others. */
    @Test
    void theToughBargainerPunishesCreeping_hardest() {
        for (Side side : Side.values()) {
            long table = 800;
            long last = side == Side.BUYING ? 600 : 1000;
            long creep = side.towardCustomer(last, 5);
            Judgement tough = judge("tough_bargainer", new Round(side, table, creep, last, 1, false));
            assertEquals(LineId.REASON_CREEP, tough.reasonId, side.toString());
            assertEquals(2, tough.patienceCost, side.toString());
            for (String other : ALL) {
                if (sideFor(other) == side || other.equals("collector") || other.equals("tough_bargainer")) {
                    Judgement theirs = judge(other, new Round(side, table, creep, last, 1, false));
                    assertTrue(tough.moodDelta <= theirs.moodDelta, other + " minds creeping more, " + side);
                }
            }
        }
    }

    /** The rushed buyer: every round after the first costs more mood than the last, and says why. */
    @Test
    void theRushedBuyerPunishesSlowHaggles_moreEachRound() {
        int lastDelta = Integer.MAX_VALUE;
        for (int before = 1; before <= 3; before++) {
            Judgement round = judge("rushed_buyer", new Round(Side.SELLING, 800, 1000, 1100, before, false));
            assertEquals(LineId.REASON_HURRY, round.reasonId);
            assertTrue(round.moodDelta < lastDelta, "round " + before + " costs no more than the one before");
            lastDelta = round.moodDelta;
        }
        Judgement first = judge("rushed_buyer", new Round(Side.SELLING, 800, 1000, -1, 0, false));
        assertEquals(LineId.REASON_FIRST_OFFER, first.reasonId);
    }

    /** HE-3: the walker's habit loses to the rushed buyer, who never calls back. */
    @Test
    void theRushedBuyerNeverCallsBack_andContentCantSayOtherwise() {
        assertEquals(0, Personalities.of(PACK.personality("rushed_buyer")).callBackChanceBp());
        SortedMap<String, Integer> params = new TreeMap<>(PACK.personality("rushed_buyer").params());
        params.put("callBackChanceBp", 1_000);
        PersonalityDef calling = new PersonalityDef("rushed_buyer", 2, params,
                PACK.personality("rushed_buyer").lineSets());
        assertTrue(HaggleRules.contentProblems(calling, PACK).get(0).contains("callBackChanceBp is 1000"),
                HaggleRules.contentProblems(calling, PACK).toString());
    }

    /** The rushed buyer only buys, and pays well for a quick deal: their line is above what the item's worth. */
    @Test
    void theRushedBuyerOnlyBuys_andPaysWellForAQuickDeal() {
        Personality rushed = Personalities.of(PACK.personality("rushed_buyer"));
        assertTrue(rushed.plays(Direction.BUYS));
        assertFalse(rushed.plays(Direction.SELLS));
        assertTrue(rushed.walkAwayBp(Direction.BUYS, false) > 10_000);
    }

    /** The collector: a lowball on what they love is bad faith (DR22), and hurts more than on anything else. */
    @Test
    void theCollectorPunishesLowballsOnWhatTheyLove_asBadFaith() {
        for (Side side : Side.values()) {
            long lowball = side == Side.BUYING ? 300 : 1300;
            Judgement loved = judge("collector", new Round(side, 800, lowball, -1, 0, true));
            Judgement unloved = judge("collector", new Round(side, 800, lowball, -1, 0, false));
            assertEquals(LineId.REASON_INSULT_LOVED, loved.reasonId, side.toString());
            assertTrue(loved.badFaith, side.toString());
            assertEquals(LineId.REASON_INSULT, unloved.reasonId, side.toString());
            assertFalse(unloved.badFaith, side.toString());
            assertTrue(loved.moodDelta < unloved.moodDelta, side.toString());
        }
    }

    /** Only the collector's insult is bad faith: nobody else's lowball costs reputation. */
    @Test
    void nobodyElsesInsultIsBadFaith() {
        for (String other : ALL) {
            if (!other.equals("collector")) {
                Side side = sideFor(other);
                Judgement insult = judge(other, new Round(side, 800, side == Side.BUYING ? 100 : 1500, -1, 0, true));
                assertFalse(insult.badFaith, other);
            }
        }
    }

    /** The collector values what they love more, both ways: they ask more, and pay more (PRD F3). */
    @Test
    void theCollectorValuesWhatTheyLoveMore_bothWays() {
        CustomerTypeDef loving = PACK.customerType("antique_collector");
        CustomerTypeDef indifferent = new CustomerTypeDef("plain_collector", "collector", "customer_antique_collector",
                true, true, loving.gender(), Collections.<String>emptyList(), LineId.VERDICT_BUY, LineId.VERDICT_SELL);
        ItemDef lamp = PACK.item(Packs.BRASS_LAMP);
        assertTrue(loving.loves(lamp.categoryId()));
        for (int condition = lamp.conditionMin(); condition <= lamp.conditionMax(); condition++) {
            // The same draw for both, so only the love differs (DR6's spread).
            Visit lovedBuy = VisitFactory.buyer(1, loving, PACK.personality("collector"), lamp, condition, 1,
                    PACK.tuning(), STEPS, io.github.rameshkumark24.bazaarboss.logic.kernel.Rng.seeded(condition),
                    Haggles.MIDDLE, false);
            Visit plainBuy = VisitFactory.buyer(1, indifferent, PACK.personality("collector"), lamp, condition, 1,
                    PACK.tuning(), STEPS, io.github.rameshkumark24.bazaarboss.logic.kernel.Rng.seeded(condition),
                    Haggles.MIDDLE, false);
            assertTrue(lovedBuy.walkAway() > plainBuy.walkAway(), "they'd pay more for a lamp they love");
        }
        Visit lovedSell = Haggles.fromSeed(loving, Direction.SELLS, 7);
        Visit plainSell = VisitFactory.walkInSeller(1, indifferent, PACK.personality("collector"), lamp,
                PACK.tuning(), STEPS, io.github.rameshkumark24.bazaarboss.logic.kernel.Rng.seeded(7), Haggles.MIDDLE);
        assertTrue(lovedSell.walkAway() > plainSell.walkAway(), "they'd ask more for a lamp they love");
    }

    /**
     * The con artist: never sells below the item's worth, so even accepting a price far below their opening
     * overpays. They open high and come down fast.
     */
    @Test
    void theConArtistNeverSellsBelowWorth_andComesDownFast() {
        CustomerTypeDef talker = PACK.customerType("smooth_talker");
        ItemDef lamp = PACK.item(Packs.BRASS_LAMP);
        for (long seed = 0; seed < 200; seed++) {
            Visit visit = Haggles.fromSeed(talker, Direction.SELLS, seed);
            long worth = VisitFactory.worth(lamp, visit.brings().condition(), PACK.tuning());
            // About the item's worth (PRD F3): their usual 105%, drawn up to 10% of the worth either side (DR6).
            assertTrue(visit.walkAway() * 100 >= worth * 95, "seed " + seed + ": sells well below what it's worth");
            assertTrue(visit.openingPrice() >= 2 * worth, "seed " + seed + ": opens high");
        }
        Personality con = Personalities.of(PACK.personality("con_artist"));
        Personality emotional = Personalities.of(PACK.personality("emotional_seller"));
        assertTrue(con.concedeBp(0) > emotional.concedeBp(0), "comes down faster than the emotional seller");
    }

    /** The emotional seller and the con artist only sell; the tough bargainer and the collector trade both ways. */
    @Test
    void eachPersonalityTradesItsOwnWays() {
        String[] sellsOnly = {"emotional_seller", "con_artist"};
        String[] both = {"tough_bargainer", "collector"};
        for (String id : sellsOnly) {
            assertTrue(Personalities.of(PACK.personality(id)).plays(Direction.SELLS), id);
            assertFalse(Personalities.of(PACK.personality(id)).plays(Direction.BUYS), id);
        }
        for (String id : both) {
            assertTrue(Personalities.of(PACK.personality(id)).plays(Direction.SELLS), id);
            assertTrue(Personalities.of(PACK.personality(id)).plays(Direction.BUYS), id);
        }
    }

    /** Five customer types in content, one per personality, women and men (F3 AC3). */
    @Test
    void fiveCustomerTypes_onePerPersonality_womenAndMen() {
        List<CustomerTypeDef> types = PACK.customerTypes();
        assertEquals(5, types.size());
        java.util.Set<String> personalities = new java.util.TreeSet<>();
        java.util.Set<String> genders = new java.util.TreeSet<>();
        for (CustomerTypeDef type : types) {
            personalities.add(type.personalityId());
            genders.add(type.gender().toString());
        }
        assertEquals(5, personalities.size());
        assertEquals(2, genders.size());
    }

    /** A haggle with a rushed buyer is short: two rounds of patience, then a deal or they're gone. */
    @Test
    void aRushedBuyerLeavesAfterTwoSlowRounds() {
        Visit visit = buyer("busy_shopper", 900, 700, 2, 10);
        Haggle haggle = opened(visit);
        Haggles.respond(visit, haggle, 1000);
        Response second = Haggles.respond(visit, haggle, 995);
        assertEquals(Response.Kind.WALK, second.kind());
        assertEquals(LineId.LESSON_OUT_OF_PATIENCE, second.lessonLineId());
    }

    /**
     * A busy shopper takes one counter (Phase 12a): asked past his limit, he's gone, and the Lesson says to start
     * nearer his price, not to make bigger moves (F2 AC8). Within it, he takes the price.
     */
    @Test
    void aBusyShopperAskedPastHisLimitOnHisOneCounter_leaves_andTheLessonSaysStartNearer() {
        Visit pushed = buyer("busy_shopper", 900, 830, 1, 10);
        Response walk = Haggles.respond(pushed, opened(pushed), 950);
        assertEquals(Response.Kind.WALK, walk.kind());
        assertEquals(LineId.LESSON_ASKED_TOO_MUCH, walk.lessonLineId());
        Visit nudged = buyer("busy_shopper", 900, 830, 1, 10);
        Response deal = Haggles.respond(nudged, opened(nudged), 880);
        assertEquals(Response.Kind.DEAL, deal.kind());
        assertEquals(880, deal.price());
    }

    /** Patience run out by creeping, short of the line: "bigger moves close a deal sooner" is the Lesson. */
    @Test
    void creepingOutOfPatience_saysBiggerMoves() {
        Visit visit = Haggles.seller(400, 600, 2, 0);
        Haggle haggle = opened(visit);
        Haggles.respond(visit, haggle, 350);
        Response last = Haggles.respond(visit, haggle, 355);
        assertEquals(Response.Kind.WALK, last.kind());
        assertEquals(LineId.LESSON_OUT_OF_PATIENCE, last.lessonLineId());
    }
}
