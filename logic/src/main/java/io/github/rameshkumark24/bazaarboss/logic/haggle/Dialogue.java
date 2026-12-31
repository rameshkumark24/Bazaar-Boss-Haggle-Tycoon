package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.content.RegularDef;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * How each personality says it (F3; TRD §4.4's {@code lineSets}; Phase 26). The rules give a reason, the same for
 * everyone, and that's what a save and a replay keep; this picks the personality's own words for it as they're
 * shown. The pick comes from the visit and how often the moment has come up in the haggle, never from chance, so a
 * reopened haggle reads the same, and nobody says a line twice running while they have another. Lines about the
 * player (what their offer did, or a Lesson on walking away) have no set: they're the same whoever is there.
 */
final class Dialogue {

    /** What they say as a deal closes. */
    static final String DEAL = "farewell_deal";
    /** What they say as they walk away. */
    static final String LEFT = "farewell_left";
    /** What they say when the player walks away and they don't call them back. */
    static final String LET_GO = "farewell_let_go";

    // A counter's words follow the mood beside the face. Three tones, not five moods: most personalities never
    // reach some of them (Phase 26 measured it).
    private static final String WARM = LineId.REASON_COUNTER + "_warm";
    private static final String FIRM = LineId.REASON_COUNTER + "_firm";
    private static final String SORE = LineId.REASON_COUNTER + "_sore";

    private Dialogue() {
    }

    /** The line for each offer so far, in order, without the customer's .m or .f. */
    static List<String> lines(Haggle haggle, PersonalityDef def) {
        Map<String, Integer> saidBefore = new HashMap<>();
        List<String> lines = new ArrayList<>();
        for (Offer offer : haggle.offers()) {
            if (offer.by() == Party.PLAYER) {
                lines.add(offer.reasonId());
                continue;
            }
            String moment = offer.reasonId().equals(LineId.REASON_COUNTER)
                    ? counter(HaggleRules.moodWordId(def, offer.moodAfter())) : offer.reasonId();
            int before = saidBefore.merge(moment, 1, Integer::sum) - 1;
            lines.add(pick(def, moment, haggle.visitId() + before, offer.reasonId()));
        }
        return lines;
    }

    /** A Lesson or a verdict in this personality's version, or the shared line when it has none. */
    static String about(PersonalityDef def, String lineId, long visitId) {
        return pick(def, lineId, visitId, lineId);
    }

    /** What they say as the haggle ends: {@link #DEAL}, {@link #LEFT} or {@link #LET_GO}; null when it has no line. */
    static String farewell(PersonalityDef def, String moment, long visitId) {
        return pick(def, moment, visitId, null);
    }

    /** Which goodbye goes with a Lesson: the player walked away, or the customer did. */
    static String farewellAfter(String lessonLineId) {
        return lessonLineId.equals(LineId.LESSON_YOU_WALKED) || lessonLineId.equals(LineId.LESSON_YOU_WALKED_SELLING)
                ? LET_GO : LEFT;
    }

    private static String counter(String moodWordId) {
        switch (moodWordId) {
            case LineId.MOOD_PLEASED:
            case LineId.MOOD_HOPEFUL:
                return WARM;
            case LineId.MOOD_FIRM:
                return FIRM;
            default:
                return SORE;
        }
    }

    private static String pick(PersonalityDef def, String moment, long turn, String otherwise) {
        List<String> set = def.lines(moment);
        return set.isEmpty() ? otherwise : set.get((int) Math.floorMod(turn, (long) set.size()));
    }

    /**
     * What's wrong with a personality's lines, or nothing, for the content validator: a moment it can reach with no
     * line, a set for one it can't, a line of another family, or one listed twice in a set.
     */
    static List<String> problems(PersonalityDef def, Personality rules, ContentPack pack) {
        List<String> problems = new ArrayList<>();
        Set<String> moments = moments(rules);
        for (RegularDef regular : pack.regulars()) {
            CustomerTypeDef type = pack.customerType(regular.customerTypeId());
            if (type.personalityId().equals(def.id())) {
                greetings(type, moments);
            }
        }
        for (String moment : moments) {
            if (def.lines(moment).isEmpty()) {
                problems.add("has no lines for " + moment + ". Add them to its lineSets (F3).");
            }
        }
        for (Map.Entry<String, List<String>> set : def.lineSets().entrySet()) {
            String moment = set.getKey();
            if (!moments.contains(moment)) {
                problems.add("has lines for " + moment + ", which its customers never reach. Theirs are " + moments);
                continue;
            }
            Set<String> seen = new HashSet<>();
            for (String lineId : set.getValue()) {
                if (!lineId.startsWith(moment.substring(0, moment.indexOf('_') + 1))) {
                    problems.add("lists " + lineId + " under " + moment + ", which isn’t a line of that kind");
                }
                if (!seen.add(lineId)) {
                    problems.add("lists " + lineId + " twice under " + moment);
                }
            }
        }
        return problems;
    }

    /** A regular's first lines, about their last deal, whichever way it can have gone (F3 AC2; Phase 27). */
    private static void greetings(CustomerTypeDef type, Set<String> moments) {
        if (type.buys()) {
            moments.add(LineId.REASON_REGULAR_BOUGHT);
            moments.add(LineId.REASON_REGULAR_FOUND_OUT);
        }
        if (type.sells()) {
            moments.add(LineId.REASON_REGULAR_SOLD);
        }
    }

    /** Every moment this personality has its own words for, by the ways it trades. */
    private static Set<String> moments(Personality rules) {
        Set<String> moments = new LinkedHashSet<>();
        if (rules.plays(Direction.SELLS)) {
            moments.add(LineId.REASON_OPENING);
            moments.add(LineId.REASON_HOLDS);
            moments.add(LineId.LESSON_INSULTED);
            moments.add(LineId.VERDICT_BUY);
        }
        if (rules.plays(Direction.BUYS)) {
            moments.add(LineId.REASON_BUYER_OPENING);
            moments.add(LineId.REASON_BOHNI);
            moments.add(LineId.REASON_BUYER_HOLDS);
            moments.add(LineId.LESSON_ASKED_TOO_MUCH);
            moments.add(LineId.VERDICT_SELL);
        }
        moments.add(WARM);
        moments.add(FIRM);
        moments.add(SORE);
        moments.add(LineId.REASON_LAST_PRICE);
        if (rules.callBackChanceBp() > 0) {
            moments.add(LineId.REASON_CALL_BACK);
        }
        moments.add(LineId.LESSON_OUT_OF_PATIENCE);
        moments.add(DEAL);
        moments.add(LEFT);
        moments.add(LET_GO);
        return moments;
    }
}
