package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * A personality's numbers and lines (TRD §4.4; DR11). The rules for each personality live in its own class in
 * haggle; this is only its tuning, basis points and counts by name, and which lines it says at each moment of a
 * haggle (Phase 26). Both are kept sorted so iteration is deterministic.
 */
public final class PersonalityDef {

    private final String id;
    private final int patienceStart;
    private final SortedMap<String, Integer> params;
    private final SortedMap<String, List<String>> lineSets;

    /** @param lineSets the line IDs for each moment, in the order they're used; {@code haggle.Dialogue} picks one */
    public PersonalityDef(String id, int patienceStart, SortedMap<String, Integer> params,
            SortedMap<String, List<String>> lineSets) {
        Check.arg(ContentPack.isValidId(id), "a content id is lowercase, 2–40 characters: " + id);
        Check.arg(patienceStart >= 1, id + ": patience starts at 1 or more");
        this.id = id;
        this.patienceStart = patienceStart;
        this.params = Collections.unmodifiableSortedMap(new TreeMap<>(params));
        SortedMap<String, List<String>> sets = new TreeMap<>();
        for (Map.Entry<String, List<String>> set : lineSets.entrySet()) {
            sets.put(set.getKey(), Collections.unmodifiableList(new ArrayList<>(set.getValue())));
        }
        this.lineSets = Collections.unmodifiableSortedMap(sets);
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

    /** What this personality says at a moment of the haggle: line IDs, or none when it shares everyone's line. */
    public List<String> lines(String moment) {
        List<String> lines = lineSets.get(moment);
        return lines == null ? Collections.<String>emptyList() : lines;
    }

    public SortedMap<String, List<String>> lineSets() {
        return lineSets;
    }
}
