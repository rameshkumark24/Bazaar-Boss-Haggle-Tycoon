package io.github.rameshkumark24.bazaarboss.logic.haggle;

import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.PACK;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.STEPS;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.emotional;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.opened;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.seller;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import java.util.Collections;
import java.util.SortedMap;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The haggle's rules beyond the numbered ones: which offers may be made, the counter, and walking away. */
class HaggleRulesTest {

    @Test
    void anOfferMustBeatTheTable_neverDropBelowYourLastOne_andFitYourCash() {
        Visit visit = seller(400, 800, 4, 20);
        Haggle haggle = opened(visit);
        assertNull(HaggleRules.refuseOffer(visit, haggle, STEPS, 500, 2_500));
        assertEquals(Rejected.WORSE_THAN_TABLE, HaggleRules.refuseOffer(visit, haggle, STEPS, 800, 2_500));
        assertEquals(Rejected.WORSE_THAN_TABLE, HaggleRules.refuseOffer(visit, haggle, STEPS, 900, 2_500));
        assertEquals(Rejected.TOO_LOW, HaggleRules.refuseOffer(visit, haggle, STEPS, 0, 2_500));
        HaggleRules.respond(visit, haggle, emotional(), false, STEPS, 500);
        assertEquals(Rejected.TOO_LOW, HaggleRules.refuseOffer(visit, haggle, STEPS, 495, 2_500), "offers only rise");
        assertNull(HaggleRules.refuseOffer(visit, haggle, STEPS, 500, 2_500), "holding firm is allowed");
    }

    @Test
    void theCounterGivesUpPartOfTheGapTowardTheLine() {
        // Below the line: the gap is to ₹500. 44% of ₹300 is ₹132, so ₹668, up to the grid: ₹670.
        Visit visit = seller(500, 800, 6, 20);
        Haggle haggle = opened(visit);
        Response response = HaggleRules.respond(visit, haggle, emotional(), false, STEPS, 450);
        assertEquals(Response.Kind.COUNTER, response.kind());
        assertEquals(670, response.price());
        assertEquals(LineId.REASON_COUNTER, haggle.offers().get(2).reasonId());
    }

    @Test
    void whenTheConcessionRoundsAwayTheyHold() {
        Visit visit = seller(400, 405, 4, 20);
        Haggle haggle = opened(visit);
        Response response = HaggleRules.respond(visit, haggle, emotional(), false, STEPS, 395);
        assertEquals(Response.Kind.COUNTER, response.kind());
        assertEquals(405, response.price());
        assertEquals(LineId.REASON_HOLDS, haggle.offers().get(2).reasonId());
    }

    @Test
    void aSellerInsultedTooFarLeaves() {
        Visit visit = seller(400, 800, 10, -20);
        Haggle haggle = opened(visit);
        assertEquals(Response.Kind.COUNTER, HaggleRules.respond(visit, haggle, emotional(), false, STEPS, 300).kind());
        Response response = HaggleRules.respond(visit, haggle, emotional(), false, STEPS, 320);
        assertEquals(Response.Kind.WALK, response.kind());
        assertEquals(LineId.LESSON_INSULTED, response.lessonLineId());
        assertEquals(-90, visit.mood());
    }

    @Test
    void acceptingTakesTheTablePrice_andWalkingAwayTeachesALesson() {
        Visit buying = seller(400, 800, 4, 20);
        Response deal = HaggleRules.accept(buying, opened(buying));
        assertEquals(800, deal.price());
        assertEquals(VisitStatus.DONE, buying.status());
        Visit leaving = seller(400, 800, 4, 20);
        leaving.calledBack = true;
        Response walk = HaggleRules.playerWalksAway(leaving, opened(leaving), emotional(), STEPS, Rng.seeded(1));
        assertEquals(LineId.LESSON_YOU_WALKED, walk.lessonLineId());
        assertEquals(VisitStatus.LEFT, leaving.status());
    }

    @Test
    void anOfferOffTheBazaarGridIsABug() {
        Visit visit = seller(400, 800, 4, 20);
        assertThrows(IllegalArgumentException.class,
                () -> HaggleRules.respond(visit, opened(visit), emotional(), false, STEPS, 503));
    }

    @ParameterizedTest(name = "mood {0} reads {1}")
    @CsvSource({
        "100, mood_pleased",
        "40, mood_pleased",
        "39, mood_hopeful",
        "10, mood_hopeful",
        "9, mood_firm",
        "-15, mood_firm",
        "-16, mood_annoyed",
        "-45, mood_annoyed",
        "-46, mood_hurt",
        "-100, mood_hurt",
    })
    void theMoodWordFollowsTheMood(int mood, String word) {
        assertEquals(word, HaggleRules.moodWordId(emotional(), mood));
    }

    /**
     * The validator's check covers every number the shipped personality has: take any one away and it says so.
     * So a number the rules start reading can't ship unchecked, as one did before the check (TRD §4.11).
     */
    @Test
    void theContentCheckCoversEveryNumberTheShippedPersonalityHas() {
        PersonalityDef shipped = emotional();
        assertEquals(Collections.<String>emptyList(), HaggleRules.contentProblems(shipped, PACK));
        for (String name : shipped.params().keySet()) {
            SortedMap<String, Integer> without = new TreeMap<>(shipped.params());
            without.remove(name);
            assertEquals(Collections.singletonList("has no " + name + ", which its rules read"),
                    HaggleRules.contentProblems(new PersonalityDef(shipped.id(), shipped.patienceStart(), without,
                            shipped.lineSets()), PACK));
        }
    }

    /** DR14, HE-3: the chance of a call-back is the personality's own, times the share of patience left. */
    @Test
    void theCallBacksChanceFallsWithThePatienceUsed() {
        Personality emotional = Personalities.of(emotional());
        assertEquals(6_000, HaggleRules.callBackChanceBp(emotional, 4, 4));
        assertEquals(3_000, HaggleRules.callBackChanceBp(emotional, 2, 4));
        assertEquals(1_500, HaggleRules.callBackChanceBp(emotional, 1, 4));
        assertEquals(0, HaggleRules.callBackChanceBp(emotional, 0, 4));
        assertEquals(3_000, HaggleRules.callBackChanceBp(emotional, 3, 6), "a share of the patience they arrived with");
    }
}
