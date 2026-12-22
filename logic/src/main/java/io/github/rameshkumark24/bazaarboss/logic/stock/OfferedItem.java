package io.github.rameshkumark24.bazaarboss.logic.stock;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.List;

/**
 * An item someone brings to the player, before it's theirs (TRD §4.5). Whether it's fake, and which clue gives a
 * fake away, are fixed here, when it's made, and never change (DR20, DR21). Inspecting it adds to the clues seen
 * (Q4; Phase 15).
 */
public final class OfferedItem {

    private final String itemDefId;
    private final int condition;
    private final ItemClues clues;

    /**
     * @param giveawayClueId the clue that gives a fake away, or null: it's genuine
     * @param cluesSeen the clues inspected so far, in any order
     */
    public OfferedItem(String itemDefId, int condition, String giveawayClueId, List<String> cluesSeen) {
        Check.arg(condition >= 1 && condition <= 5, "condition runs 1–5, not " + condition);
        this.itemDefId = itemDefId;
        this.condition = condition;
        this.clues = new ItemClues(giveawayClueId, cluesSeen);
    }

    public String itemDefId() {
        return itemDefId;
    }

    public int condition() {
        return condition;
    }

    public boolean fake() {
        return clues.fake();
    }

    /** The clue that gives this fake away, or null: it's genuine. */
    public String giveawayClueId() {
        return clues.giveawayClueId();
    }

    /** The clues inspected so far, sorted (TRD §4.5). */
    public List<String> cluesSeen() {
        return clues.seen();
    }

    /** Whether the player has seen the clue that proves it fake (PRD F4; DR22). */
    public boolean knownFake() {
        return clues.knownFake();
    }

    /** Its clues, for {@link Clues} to add to. */
    ItemClues clues() {
        return clues;
    }
}
