package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.Collections;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * A personality's numbers (TRD §4.4; DR11). The rules for each personality live in its own class in haggle;
 * this is only its tuning: basis points and counts, by name, kept sorted so iteration is deterministic.
 */
public final class PersonalityDef {

    private final String id;
    private final int patienceStart;
    private final SortedMap<String, Integer> params;

    public PersonalityDef(String id, int patienceStart, SortedMap<String, Integer> params) {
        Check.arg(ContentPack.isValidId(id), "a content id is lowercase, 2–40 characters: " + id);
        Check.arg(patienceStart >= 1, id + ": patience starts at 1 or more");
        this.id = id;
        this.patienceStart = patienceStart;
        this.params = Collections.unmodifiableSortedMap(new TreeMap<>(params));
    }

    public String id() {
        return id;
    }

    /** Rounds of patience at the start of a haggle (DR12). */
    public int patienceStart() {
        return patienceStart;
    }

    /** A named number. A missing one is a content bug, caught when the personality is first used. */
    public int param(String name) {
        Integer value = params.get(name);
        Check.state(value != null, id + " has no " + name);
        return value;
    }

    public SortedMap<String, Integer> params() {
        return params;
    }
}
