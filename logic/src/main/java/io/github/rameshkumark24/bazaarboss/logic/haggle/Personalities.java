package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;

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
}
