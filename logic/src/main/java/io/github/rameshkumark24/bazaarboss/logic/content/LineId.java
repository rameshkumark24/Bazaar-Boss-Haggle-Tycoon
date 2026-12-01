package io.github.rameshkumark24.bazaarboss.logic.content;

/**
 * The lines the rules hand out, by permanent ID (TRD §4.2). logic never holds words: content/strings.csv
 * holds them, in three voices (Phase 8). A line may hold {price}, which the screen fills with the offer's price.
 * A line about a customer (mood, reason, lesson, verdict) is two rows there, {@code <id>.m} and {@code <id>.f}
 * (CL-1): the rules hand out {@code <id>}, and a view or a result gives the screen the customer's row, by their
 * {@link Gender}.
 */
public final class LineId {

    // The mood word under the face (F2: a face plus a word, never colour alone).
    public static final String MOOD_PLEASED = "mood_pleased";
    public static final String MOOD_HOPEFUL = "mood_hopeful";
    public static final String MOOD_FIRM = "mood_firm";
    public static final String MOOD_ANNOYED = "mood_annoyed";
    public static final String MOOD_HURT = "mood_hurt";

    // Why the mood changed, one line a round (DR10).
    public static final String REASON_OPENING = "reason_opening";
    public static final String REASON_FIRST_OFFER = "reason_first_offer";
    public static final String REASON_INSULT = "reason_insult";
    public static final String REASON_CREEP = "reason_creep";
    public static final String REASON_FAIR_MOVE = "reason_fair_move";
    public static final String REASON_BACKTRACK = "reason_backtrack";
    public static final String REASON_COUNTER = "reason_counter";
    public static final String REASON_HOLDS = "reason_holds";

    // What went wrong, after a walk-away, without the walk-away price (F2 AC8; DR7).
    public static final String LESSON_INSULTED = "lesson_insulted";
    public static final String LESSON_OUT_OF_PATIENCE = "lesson_out_of_patience";
    public static final String LESSON_YOU_WALKED = "lesson_you_walked";

    // The slice's people and things.
    public static final String CUSTOMER_WALK_IN_SELLER = "customer_walk_in_seller";
    public static final String ITEM_BRASS_LAMP = "item_brass_lamp";
    /** "He'd have taken {price}." or "She'd …" (F2 AC5). */
    public static final String VERDICT_BUY = "verdict_buy";

    private LineId() {
    }
}
