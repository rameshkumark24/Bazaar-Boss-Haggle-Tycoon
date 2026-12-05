package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import java.util.Collections;
import java.util.List;

/** The rules for each personality, by its permanent content id (TRD §4.4). Phase 9 adds the other four. */
final class Personalities {

    static final String EMOTIONAL_SELLER = "emotional_seller";

    private Personalities() {
    }

    static Personality of(PersonalityDef def) {
        if (def.id().equals(EMOTIONAL_SELLER)) {
            return new EmotionalSeller(def);
        }
        throw new IllegalStateException("no rules yet for the personality " + def.id());
    }

    /** Why {@link #of} would fail on this personality, or would play numbers its rules can't: nothing if neither. */
    static List<String> problems(PersonalityDef def) {
        if (def.id().equals(EMOTIONAL_SELLER)) {
            return EmotionalSeller.problems(def);
        }
        return Collections.singletonList("has no rules in the game yet, so its customers can’t be served");
    }
}
