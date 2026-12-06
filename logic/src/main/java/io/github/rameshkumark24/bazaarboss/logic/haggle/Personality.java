package io.github.rameshkumark24.bazaarboss.logic.haggle;

/**
 * How one personality haggles (F3; DR11). Each is its own class, never a branch in a switch (LLD §9); its
 * numbers come from content's {@code PersonalityDef}.
 */
interface Personality {

    /** Whether customers with this personality trade this way: buy from the player, or sell to them. */
    boolean plays(Direction direction);

    /** How mood and patience move for this offer, and the line that says why (DR10). */
    Judgement judge(long table, long offer, long lastPlayerOffer);

    /** The share of the gap a counter gives up, at this mood, in basis points. */
    int concedeBp(int mood);

    /** Whether a customer this upset leaves. */
    boolean leavesAt(int mood);

    /** The word under the face (F2: mood is never colour alone). */
    String moodWordId(int mood);

    int patienceStart();

    int moodStart();

    /** Where a seller walks away, as a share of the item's value in its condition (DR9). */
    int walkAwayBp();

    /** The opening price, above the walk-away price. */
    int markupBp();
}
