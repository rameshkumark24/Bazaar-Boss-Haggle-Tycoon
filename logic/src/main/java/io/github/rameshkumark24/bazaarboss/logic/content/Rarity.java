package io.github.rameshkumark24.bazaarboss.logic.content;

/**
 * How often a kind of item turns up (PRD F4; TRD §4.4). A seller's item is drawn by these weights, which are
 * tuning (Phase 15).
 */
public enum Rarity {
    COMMON("common"),
    UNCOMMON("uncommon"),
    RARE("rare");

    private final String id;

    Rarity(String id) {
        this.id = id;
    }

    /** As content writes it. */
    public String id() {
        return id;
    }

    /** The rarity with this id, or null if there's none. */
    public static Rarity fromId(String id) {
        for (Rarity rarity : values()) {
            if (rarity.id.equals(id)) {
                return rarity;
            }
        }
        return null;
    }
}
