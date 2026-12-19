package io.github.rameshkumark24.bazaarboss.logic.haggle;

/**
 * How one personality haggles (F3; DR11). Each is its own class, never a branch in a switch (LLD §9); its
 * numbers come from content's {@code PersonalityDef}.
 */
interface Personality {

    /** Whether customers with this personality trade this way: buy from the player, or sell to them. */
    boolean plays(Direction direction);

    /** How mood and patience move for this offer, and the line that says why (DR10). */
    Judgement judge(Round round);

    /** The share of the gap a counter gives up, at this mood, in basis points. */
    int concedeBp(int mood);

    /** Whether a customer this upset leaves. */
    boolean leavesAt(int mood);

    /** The word under the face (F2: mood is never colour alone). */
    String moodWordId(int mood);

    int patienceStart();

    /** Whether everything they sell is a fake, with a giveaway clue: the con artist's habit (F3; Phase 15). */
    boolean sellsFakes();

    int moodStart();

    /**
     * Where they walk away, as a share of the item's worth in its condition (DR9): the least a seller takes,
     * or the most a buyer pays. A collector's is higher for an item they love (F3).
     */
    int walkAwayBp(Direction direction, boolean loved);

    /** How far past their walk-away price they open, as a share of it: above when selling, below when buying. */
    int openingGapBp(Direction direction);

    /** "Last price?" (DR13): the share of the gap between the table and their line that the firm price gives up. */
    int lastPriceBp();

    /** The chance they call the player back after a walk-away, with full patience left (DR14). */
    int callBackChanceBp();

    /** The share of the gap between the table and their line that a call-back gives up (DR14). */
    int callBackConcedeBp();
}
