package io.github.rameshkumark24.bazaarboss.tools.content;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * A line ID's family, the word before its first underscore, says how the line is written. A new family is
 * added here, with those two answers, before its first row: the validator refuses one it doesn't know.
 */
final class Families {

    /**
     * The game's own words: English in every voice (F13), so their tanglish and hinglish cells stay empty. An
     * Inspect clue describes what the player sees, not what a character says, so it's one of them (Phase 15). A
     * rival's name is a name, as a customer type's is (Phase 17).
     */
    static final Set<String> ENGLISH_ONLY = set("ui", "item", "category", "customer", "clue", "rival");
    /**
     * Lines about the customer: a {@code .m} and a {@code .f} row each (CL-1), since Hinglish and Tanglish
     * verbs, and English pronouns, agree with the customer's gender. Any other line whose English says he or
     * she needs the pair too. A farewell is what the customer says as the haggle ends (Phase 26).
     */
    static final Set<String> ABOUT_CUSTOMER = set("mood", "reason", "lesson", "verdict", "farewell");
    /**
     * Lines about the player, in every voice, with no gender to agree with: one row each (Phase 9). The
     * first-time hints are the game's own guidance, like a Lesson, so they speak in the chosen voice too (Phase 12a).
     * So do the kanakku's Lessons and tomorrow's teasers (Phase 19), and what Today's special says (Phase 20a). A
     * voice's sample is said to the player, before there's a customer (Phase 22); "welcome" is the game's own line to
     * a player who was away (Phase 27).
     */
    static final Set<String> ABOUT_PLAYER = set("reputation", "hint", "evening", "teaser", "special", "voice",
            "welcome");
    /**
     * What one known person says, in every voice: one row each, in that person's own gender, since nobody else ever
     * says it. A rival dealer's lines are named after them, and Periyappa's all begin with their name (Phase 27).
     * "genie" is Deepu's (Phase 30d).
     */
    static final Set<String> ONE_SPEAKER = set("dealer", "periyappa", "genie");
    static final Set<String> KNOWN;

    static {
        Set<String> known = new LinkedHashSet<>(ENGLISH_ONLY);
        known.addAll(ABOUT_CUSTOMER);
        known.addAll(ABOUT_PLAYER);
        known.addAll(ONE_SPEAKER);
        KNOWN = Collections.unmodifiableSet(known);
    }

    private Families() {
    }

    /** The family of a line ID: "reason" for reason_opening.m. */
    static String of(String lineId) {
        int underscore = lineId.indexOf('_');
        return underscore < 0 ? lineId : lineId.substring(0, underscore);
    }

    private static Set<String> set(String... families) {
        return Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(families)));
    }
}
