package io.github.rameshkumark24.bazaarboss.logic.stock;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

/**
 * An item someone brings to the player, before it's theirs (TRD §4.5). Whether it's fake, and which clue gives a
 * fake away, are fixed here, when it's made, and never change (DR20, DR21). Inspecting it adds to the clues seen
 * (Q4; Phase 15).
 */
public final class OfferedItem {

    private final String itemDefId;
    private final int condition;
    private final String giveawayClueId;
    private final List<String> cluesSeen;

    /**
     * @param giveawayClueId the clue that gives a fake away, or null: it's genuine
     * @param cluesSeen the clues inspected so far, in any order
     */
    public OfferedItem(String itemDefId, int condition, String giveawayClueId, List<String> cluesSeen) {
        Check.arg(condition >= 1 && condition <= 5, "condition runs 1–5, not " + condition);
        Check.arg(new HashSet<>(cluesSeen).size() == cluesSeen.size(), "each clue is seen once: " + cluesSeen);
        this.itemDefId = itemDefId;
        this.condition = condition;
        this.giveawayClueId = giveawayClueId;
        this.cluesSeen = new ArrayList<>(cluesSeen);
        Collections.sort(this.cluesSeen);
    }

    public String itemDefId() {
        return itemDefId;
    }

    public int condition() {
        return condition;
    }

    public boolean fake() {
        return giveawayClueId != null;
    }

    /** The clue that gives this fake away, or null: it's genuine. */
    public String giveawayClueId() {
        return giveawayClueId;
    }

    /** The clues inspected so far, sorted (TRD §4.5). */
    public List<String> cluesSeen() {
        return Collections.unmodifiableList(cluesSeen);
    }

    /** Whether the player has seen the clue that proves it fake (PRD F4; DR22). */
    public boolean knownFake() {
        return giveawayClueId != null && cluesSeen.contains(giveawayClueId);
    }

    /** One more clue inspected: only {@link Clues} adds them. */
    void see(String clueId) {
        Check.state(!cluesSeen.contains(clueId), "the clue " + clueId + " is already seen");
        cluesSeen.add(clueId);
        Collections.sort(cluesSeen);
    }
}
