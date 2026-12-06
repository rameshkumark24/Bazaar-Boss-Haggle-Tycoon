package io.github.rameshkumark24.bazaarboss.logic.kernel;

/**
 * Why a command changed nothing (LLD §3.1, §4.1). Usually the view had already greyed the control out;
 * this is the backstop.
 */
public enum Rejected {
    /** The command answered an older turn: a double tap, or a late callback (IN-1). */
    STALE_TURN,
    /** More than the player's cash (DR2). */
    OVER_CASH,
    /** Buying: below the player's own last offer, since offers only rise (PRD F2). Or below ₹1. */
    TOO_LOW,
    /** Selling: above the player's own last price, since it only comes down (PRD F2). */
    TOO_HIGH,
    /** Not a price on the bazaar grid (K8). */
    OFF_GRID,
    /** No better for the player than the price on the table: that's what Accept is for (HE-1). */
    WORSE_THAN_TABLE,
    LEADING,
    GODOWN_FULL,
    /** Nothing to act on now, such as an offer with no haggle open. */
    NOT_AVAILABLE,
    ALREADY_USED,
    NOT_BROKE,
    LOAN_OPEN
}
