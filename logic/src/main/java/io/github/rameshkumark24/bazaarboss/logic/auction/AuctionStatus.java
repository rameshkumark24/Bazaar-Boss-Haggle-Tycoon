package io.github.rameshkumark24.bazaarboss.logic.auction;

/**
 * Where a morning's auction stands (PRD F5; TRD §4.5): the peek, the bidding, then the hammer or the player's
 * leaving. Skipping it isn't a status: opening the stall in the morning skips it (Phase 17).
 */
public enum AuctionStatus {
    PEEK("peek"),
    BIDDING("bidding"),
    /** The hammer fell: to the player, to a rival, or to nobody when nobody bid. */
    SOLD("sold"),
    /** The player left before the hammer: nothing paid (DR18). */
    LEFT("left");

    private final String id;

    AuctionStatus(String id) {
        this.id = id;
    }

    /** The fixed name the save uses, never a lowercased enum name (DV-1). */
    public String id() {
        return id;
    }

    /** Whether it's still running: the peek or the bidding. */
    public boolean running() {
        return this == PEEK || this == BIDDING;
    }

    public static AuctionStatus fromId(String id) {
        for (AuctionStatus status : values()) {
            if (status.id.equals(id)) {
                return status;
            }
        }
        return null;
    }
}
