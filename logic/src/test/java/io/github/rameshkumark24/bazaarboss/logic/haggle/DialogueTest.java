package io.github.rameshkumark24.bazaarboss.logic.haggle;

import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.PACK;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.STEPS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Gender;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.content.RegularDef;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.testing.Haggles;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

/** Each personality says things its own way (PRD F3; TRD §4.4's lineSets; Phase 26). */
class DialogueTest {

    private static final long[] VISITS = {1, 2, 3, 40, 41, 1_000_003};

    /** A haggle of this visit with these customer's lines, each at this mood, a player's fair offer between them. */
    private static Haggle haggle(long visitId, int mood, String... reasons) {
        List<Offer> offers = new ArrayList<>();
        for (String reason : reasons) {
            offers.add(new Offer(Party.CUSTOMER, 500, mood, reason));
            offers.add(new Offer(Party.PLAYER, 300, mood, LineId.REASON_FAIR_MOVE));
        }
        return new Haggle(visitId, reasons.length, offers, false);
    }

    /** What a customer of each type says over real haggles is always one of their own personality's lines for it. */
    @Test
    void everyLineIsTheirPersonalitysOwn_andThePlayersOffersReadTheSameForAll() {
        Set<String> seen = new HashSet<>();
        for (Object[] pair : Haggles.everyTypeAndDirection()) {
            CustomerTypeDef type = (CustomerTypeDef) pair[0];
            PersonalityDef personality = PACK.personality(type.personalityId());
            Set<String> theirs = new HashSet<>();
            for (List<String> set : personality.lineSets().values()) {
                theirs.addAll(set);
            }
            for (long seed = 0; seed < 200; seed++) {
                Visit visit = Haggles.fromSeed(type, (Direction) pair[1], seed);
                Haggle haggle = Haggles.opened(visit);
                Rng draw = Rng.seeded(seed);
                while (visit.status() == VisitStatus.HAGGLING) {
                    long offer = Haggles.randomOffer(Side.of(visit.direction()), haggle, draw);
                    if (offer < 0) {
                        break;
                    }
                    Haggles.respond(visit, haggle, offer);
                }
                List<String> lines = Dialogue.lines(haggle, personality);
                assertEquals(haggle.offers().size(), lines.size());
                for (int i = 0; i < lines.size(); i++) {
                    Offer offer = haggle.offers().get(i);
                    if (offer.by() == Party.PLAYER) {
                        assertEquals(offer.reasonId(), lines.get(i), "how an offer landed is about the player");
                    } else {
                        assertTrue(theirs.contains(lines.get(i)), type.id() + " says " + lines.get(i));
                        seen.add(personality.id());
                    }
                }
            }
        }
        assertEquals(5, seen.size(), "all five personalities spoke: " + seen);
    }

    /** The words follow the mood beside the face (F2 AC1): warm, firm or sore. */
    @Test
    void aCountersToneFollowsTheMood() {
        PersonalityDef emotional = Haggles.emotional();
        Map<Integer, String> tones = new HashMap<>();
        tones.put(100, "reason_counter_warm");
        tones.put(20, "reason_counter_warm");
        tones.put(0, "reason_counter_firm");
        tones.put(-30, "reason_counter_sore");
        tones.put(-100, "reason_counter_sore");
        for (Map.Entry<Integer, String> tone : tones.entrySet()) {
            for (long visit : VISITS) {
                String line = Dialogue.lines(haggle(visit, tone.getKey(), LineId.REASON_COUNTER), emotional).get(0);
                assertTrue(emotional.lines(tone.getValue()).contains(line), "at mood " + tone.getKey() + ": " + line);
            }
        }
    }

    /** Three counters in one mood: no two in a row the same, whatever they said in between. */
    @Test
    void nobodySaysALineTwiceRunning() {
        for (PersonalityDef personality : PACK.personalities()) {
            for (int mood : new int[] {60, 20, 0, -30, -60}) {
                for (long visit : VISITS) {
                    List<String> lines = Dialogue.lines(haggle(visit, mood, LineId.REASON_COUNTER,
                            LineId.REASON_LAST_PRICE, LineId.REASON_COUNTER, LineId.REASON_COUNTER), personality);
                    boolean one = personality.lines(toneOf(personality, lines.get(0))).size() == 1;
                    if (!one) {
                        assertNotEquals(lines.get(0), lines.get(4), personality.id() + " at " + mood);
                        assertNotEquals(lines.get(4), lines.get(6), personality.id() + " at " + mood);
                    }
                }
            }
        }
    }

    private static String toneOf(PersonalityDef personality, String line) {
        for (String tone : Arrays.asList("reason_counter_warm", "reason_counter_firm", "reason_counter_sore")) {
            if (personality.lines(tone).contains(line)) {
                return tone;
            }
        }
        throw new AssertionError(line + " is no counter of " + personality.id());
    }

    /** The view is made again on every screen, launch and restart: the lines already said never change (F15). */
    @Test
    void aReopenedHaggleReadsTheSame_andALaterRoundChangesNothingBefore() {
        PersonalityDef collector = PACK.personality("collector");
        List<String> before = Dialogue.lines(haggle(7, 0, LineId.REASON_OPENING, LineId.REASON_COUNTER), collector);
        assertEquals(before, Dialogue.lines(haggle(7, 0, LineId.REASON_OPENING, LineId.REASON_COUNTER), collector));
        assertEquals(before, Dialogue.lines(haggle(7, 0, LineId.REASON_OPENING, LineId.REASON_COUNTER,
                LineId.REASON_COUNTER), collector).subList(0, before.size()));
    }

    /** Different customers open differently: a week of one type isn't one greeting. */
    @Test
    void customersInARowOpenDifferently() {
        PersonalityDef tough = PACK.personality("tough_bargainer");
        Set<String> openings = new HashSet<>();
        for (long visit = 1; visit <= 3; visit++) {
            openings.addAll(Dialogue.lines(haggle(visit, 0, LineId.REASON_OPENING), tough).subList(0, 1));
        }
        assertEquals(3, openings.size());
    }

    /** What the player did is the same whoever is there; and a personality with no regulars has no greeting of its own. */
    @Test
    void aLineWithNoSetStaysTheRulesOwn() {
        assertEquals(LineId.REASON_REGULAR_SOLD,
                Dialogue.lines(haggle(1, 0, LineId.REASON_REGULAR_SOLD), Haggles.emotional()).get(0));
        assertEquals(LineId.LESSON_YOU_WALKED,
                Dialogue.about(PACK.personality("tough_bargainer"), LineId.LESSON_YOU_WALKED, 1));
    }

    /** Each regular greets the player in their own way, about the last deal, and not the same twice running (F3 AC2). */
    @Test
    void aRegularGreetsInTheirPersonalitysWords() {
        Set<String> greetings = new HashSet<>();
        for (RegularDef regular : PACK.regulars()) {
            CustomerTypeDef type = PACK.customerType(regular.customerTypeId());
            PersonalityDef personality = PACK.personality(type.personalityId());
            for (long visit = 1; visit <= 6; visit++) {
                String now = Dialogue.lines(haggle(visit, 0, LineId.REASON_REGULAR_BOUGHT), personality).get(0);
                assertNotEquals(LineId.REASON_REGULAR_BOUGHT, now, regular.id());
                assertNotEquals(now, Dialogue.lines(haggle(visit + 1, 0, LineId.REASON_REGULAR_BOUGHT), personality).get(0));
                greetings.add(now);
            }
        }
        assertEquals(2 * PACK.regulars().size(), greetings.size(), "two each, nobody else's: " + greetings);
    }

    /** A personality with a regular needs their greetings, only for the ways that regular trades (Phase 27). */
    @Test
    void aRegularWithNoGreeting_fails_andOneNobodyHearsDoesToo() {
        PersonalityDef rushed = PACK.personality("rushed_buyer");
        SortedMap<String, List<String>> sets = new TreeMap<>(rushed.lineSets());
        sets.remove(LineId.REASON_REGULAR_FOUND_OUT);
        sets.put(LineId.REASON_REGULAR_SOLD, Collections.singletonList(LineId.REASON_REGULAR_SOLD));
        List<String> problems = HaggleRules.contentProblems(
                new PersonalityDef(rushed.id(), rushed.patienceStart(), rushed.params(), sets), PACK);
        assertEquals(2, problems.size(), problems.toString());
        assertEquals("has no lines for reason_regular_found_out. Add them to its lineSets (F3).", problems.get(0));
        assertTrue(problems.get(1).startsWith("has lines for reason_regular_sold, which its customers never reach"));
    }

    /** The Lesson and the last words are the personality's; the player walking away gets another goodbye than being left. */
    @Test
    void theGoodbyeFitsHowItEnded() {
        PersonalityDef rushed = PACK.personality("rushed_buyer");
        WalkedAway left = WalkedAway.of(rushed, Gender.MALE, 1, LineId.LESSON_ASKED_TOO_MUCH, 0, null);
        assertEquals("lesson_asked_too_much_rushed.m", left.lessonLineId());
        assertTrue(left.farewellLineId().startsWith("farewell_left_rushed"), left.farewellLineId());
        WalkedAway inspected = WalkedAway.of(rushed, Gender.FEMALE, 1, LineId.LESSON_INSPECTED, 0, null);
        assertEquals("lesson_inspected.f", inspected.lessonLineId());
        assertTrue(inspected.farewellLineId().startsWith("farewell_left_rushed"), "they left: " + inspected.farewellLineId());
        for (String lesson : new String[] {LineId.LESSON_YOU_WALKED, LineId.LESSON_YOU_WALKED_SELLING}) {
            assertEquals("farewell_let_go_rushed.f",
                    WalkedAway.of(rushed, Gender.FEMALE, 1, lesson, 0, null).farewellLineId());
        }
    }

    /** A personality with no goodbye says nothing: the card shows no line, never an ID. */
    @Test
    void withNoGoodbye_nothingIsSaid() {
        assertNull(WalkedAway.of(with(new TreeMap<>()), Gender.MALE, 1, LineId.LESSON_INSULTED, 0, null).farewellLineId());
    }

    @Test
    void theShippedPersonalitiesHaveEveryLineTheyNeed() {
        for (PersonalityDef personality : PACK.personalities()) {
            assertEquals(Collections.<String>emptyList(), HaggleRules.contentProblems(personality, PACK), personality.id());
        }
    }

    @Test
    void aMomentWithNoLines_fails() {
        SortedMap<String, List<String>> sets = new TreeMap<>(Haggles.emotional().lineSets());
        sets.remove("reason_counter_sore");
        sets.put("farewell_deal", Collections.<String>emptyList());
        assertEquals(Arrays.asList("has no lines for reason_counter_sore. Add them to its lineSets (F3).",
                "has no lines for farewell_deal. Add them to its lineSets (F3)."),
                HaggleRules.contentProblems(with(sets), PACK));
    }

    /** The emotional seller never buys, so a buyer's opening would be written, read and never seen. */
    @Test
    void linesNobodyCouldHear_fail() {
        SortedMap<String, List<String>> sets = new TreeMap<>(Haggles.emotional().lineSets());
        sets.put(LineId.REASON_BUYER_OPENING, Collections.singletonList("reason_buyer_opening"));
        List<String> problems = HaggleRules.contentProblems(with(sets), PACK);
        assertEquals(1, problems.size(), problems.toString());
        assertTrue(problems.get(0).startsWith("has lines for reason_buyer_opening, which its customers never reach"));
    }

    @Test
    void aLineOfAnotherKind_orListedTwice_fails() {
        SortedMap<String, List<String>> sets = new TreeMap<>(Haggles.emotional().lineSets());
        sets.put("verdict_buy", Arrays.asList("verdict_buy", "lesson_insulted", "verdict_buy"));
        assertEquals(Arrays.asList("lists lesson_insulted under verdict_buy, which isn’t a line of that kind",
                "lists verdict_buy twice under verdict_buy"), HaggleRules.contentProblems(with(sets), PACK));
    }

    /** The view hands the screen the customer's own row of the personality's line (CL-1). */
    @Test
    void theViewGivesTheCustomersRow() {
        CustomerTypeDef trader = PACK.customerType("shrewd_trader");
        Visit visit = Haggles.fromSeed(trader, Direction.SELLS, 3);
        HaggleView view = HaggleView.of(visit, Haggles.opened(visit), trader, Haggles.personalityOf(visit),
                PACK.item("brass_lamp"), 3, 500, STEPS, 5_000);
        assertEquals(LineId.REASON_OPENING, view.offers().get(0).reasonId());
        assertTrue(view.offers().get(0).lineId().matches("reason_opening_tough_[123]\\.f"), view.offers().get(0).lineId());
    }

    private static PersonalityDef with(SortedMap<String, List<String>> sets) {
        PersonalityDef shipped = Haggles.emotional();
        return new PersonalityDef(shipped.id(), shipped.patienceStart(), shipped.params(), sets);
    }
}
