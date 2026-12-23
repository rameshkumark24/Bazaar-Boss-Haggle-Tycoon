package io.github.rameshkumark24.bazaarboss.logic.player;

import io.github.rameshkumark24.bazaarboss.logic.content.StallTuning;

/**
 * Where the player trades (PRD F7): v1 has the stall, then the shop. The showroom comes in an update (Q7), and
 * there's no going down.
 */
public enum Tier {
    STALL("stall"),
    SHOP("shop");

    private final String id;

    Tier(String id) {
        this.id = id;
    }

    /** The fixed name the save uses, never a lowercased enum name (DV-1). */
    public String id() {
        return id;
    }

    public static Tier fromId(String id) {
        for (Tier tier : values()) {
            if (tier.id.equals(id)) {
                return tier;
            }
        }
        return null;
    }

    /** How many items it shows to buyers at once: more in the shop. */
    public int displaySlots(StallTuning numbers) {
        return this == SHOP ? numbers.shopDisplaySlots() : numbers.displaySlots();
    }
}
