package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The rules for each personality, by its permanent content id (TRD §4.4): five in v1 (F3). */
final class Personalities {

    private interface Maker {
        Personality make(PersonalityDef def);
    }

    private interface Checker {
        List<String> problems(PersonalityDef def);
    }

    /** How to make one personality's rules, and how to check its numbers. */
    private static final class Kind {
        final Maker maker;
        final Checker checker;

        Kind(Maker maker, Checker checker) {
            this.maker = maker;
            this.checker = checker;
        }
    }

    private static final Map<String, Kind> KINDS = new LinkedHashMap<>();

    static {
        KINDS.put(EmotionalSeller.ID, new Kind(EmotionalSeller::new, EmotionalSeller::problems));
        KINDS.put(ToughBargainer.ID, new Kind(ToughBargainer::new, ToughBargainer::problems));
        KINDS.put(RushedBuyer.ID, new Kind(RushedBuyer::new, RushedBuyer::problems));
        KINDS.put(Collector.ID, new Kind(Collector::new, Collector::problems));
        KINDS.put(ConArtist.ID, new Kind(ConArtist::new, ConArtist::problems));
    }

    private Personalities() {
    }

    static Personality of(PersonalityDef def) {
        Kind kind = KINDS.get(def.id());
        if (kind == null) {
            throw new IllegalStateException("no rules for the personality " + def.id());
        }
        return kind.maker.make(def);
    }

    /** Why {@link #of} would fail on this personality, or would play numbers its rules can't: nothing if neither. */
    static List<String> problems(PersonalityDef def) {
        Kind kind = KINDS.get(def.id());
        if (kind == null) {
            return Collections.singletonList("has no rules in the game, so its customers can’t be served. The game"
                    + " knows " + KINDS.keySet());
        }
        return kind.checker.problems(def);
    }
}
