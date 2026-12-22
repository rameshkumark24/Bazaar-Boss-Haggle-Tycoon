package io.github.rameshkumark24.bazaarboss.logic.stock;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

/**
 * An item's clues (PRD F4): the one that gives it away if it's fake, fixed when it's made (DR20, DR21), and those
 * inspected so far, sorted (TRD §4.5). Whether the player knows it's fake follows from the two (DR22). The seller's
 * item and the player's own hold one each, so the rule is written once (LLD §2.4; Phase 15a).
 */
final class ItemClues {

    private final String giveawayClueId;
    private final List<String> seen;

    /**
     * @param giveawayClueId the clue that gives a fake away, or null: it's genuine
     * @param seen the clues inspected so far, in any order
     */
    ItemClues(String giveawayClueId, List<String> seen) {
        Check.arg(new HashSet<>(seen).size() == seen.size(), "each clue is seen once: " + seen);
        this.giveawayClueId = giveawayClueId;
        this.seen = new ArrayList<>(seen);
        Collections.sort(this.seen);
    }

    boolean fake() {
        return giveawayClueId != null;
    }

    String giveawayClueId() {
        return giveawayClueId;
    }

    List<String> seen() {
        return Collections.unmodifiableList(seen);
    }

    /** Whether the clue that proves it fake has been seen (PRD F4; DR22). */
    boolean knownFake() {
        return giveawayClueId != null && seen.contains(giveawayClueId);
    }

    /** One more clue inspected: only {@link Clues} adds them. */
    void see(String clueId) {
        Check.state(!seen.contains(clueId), "the clue " + clueId + " is already seen");
        seen.add(clueId);
        Collections.sort(seen);
    }
}
