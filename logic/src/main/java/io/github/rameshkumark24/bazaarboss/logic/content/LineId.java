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
    /** A buyer names what they'll pay, the first time (a seller's is {@link #REASON_OPENING}). */
    public static final String REASON_BUYER_OPENING = "reason_buyer_opening";
    /** A buyer won't go up this round (a seller's is {@link #REASON_HOLDS}). */
    public static final String REASON_BUYER_HOLDS = "reason_buyer_holds";
    /** The rushed buyer: another round costs mood (F3). */
    public static final String REASON_HURRY = "reason_hurry";
    /** The collector: an insult on something they love, which is bad faith (F3; DR22). */
    public static final String REASON_INSULT_LOVED = "reason_insult_loved";
    /** The firm price "Last price?" gets (DR13). */
    public static final String REASON_LAST_PRICE = "reason_last_price";
    /** The better price a call-back brings, after the player walks away (DR14). */
    public static final String REASON_CALL_BACK = "reason_call_back";
    /** A buyer's first price before the stall's first sale of the day: a little off, for bohni (PRD F2). */
    public static final String REASON_BOHNI = "reason_bohni";

    // A regular's first line, about the last deal with them (F3 AC2; Phase 20a): {item} is what it was.
    /** They bought it from the player, and it was genuine. */
    public static final String REASON_REGULAR_BOUGHT = "reason_regular_bought";
    /** They bought it from the player, and it was a fake. */
    public static final String REASON_REGULAR_FOUND_OUT = "reason_regular_found_out";
    /** They sold it to the player. */
    public static final String REASON_REGULAR_SOLD = "reason_regular_sold";
    // Why reputation moved, on the deal result or the Lesson (F8 AC1). About the player, so one row each; {n} is
    // the signed change.
    public static final String REPUTATION_FAIR_DEAL = "reputation_fair_deal";
    public static final String REPUTATION_LOWBALLED_COLLECTOR = "reputation_lowballed_collector";
    /** Sold a fake the player had found out for more than its worth, its scrap value (DR22; Phase 15). */
    public static final String REPUTATION_SOLD_KNOWN_FAKE = "reputation_sold_known_fake";
    /** The kanakku: a buyer found out a fake the player had missed (Q5; Phase 19). */
    public static final String REPUTATION_FOUND_OUT = "reputation_found_out";
    /** The kanakku's Lessons (F10 AC2; Q5): a sale at a loss, and a fake a buyer found out. */
    public static final String EVENING_LOSS = "evening_loss";
    public static final String EVENING_FOUND_OUT = "evening_found_out";

    // What went wrong, after a walk-away, without the walk-away price (F2 AC8; DR7).
    public static final String LESSON_INSULTED = "lesson_insulted";
    public static final String LESSON_OUT_OF_PATIENCE = "lesson_out_of_patience";
    public static final String LESSON_YOU_WALKED = "lesson_you_walked";
    /** Selling, the customer left after prices too far above theirs. */
    public static final String LESSON_ASKED_TOO_MUCH = "lesson_asked_too_much";
    /** Selling, the player walked away: they keep the item. */
    public static final String LESSON_YOU_WALKED_SELLING = "lesson_you_walked_selling";
    /** The last point of patience went on an Inspect (HE-12; Q4, Phase 15). */
    public static final String LESSON_INSPECTED = "lesson_inspected";

    // The first-time hints (PRD F1, F2; Phase 12a): about the player, so one row each, in every voice. records'
    // Hints decides which one shows, and when.
    /** The first haggle, buying: what a profit is. It ends "All ₹ here is game money." (F1). */
    public static final String HINT_BUYING = "hint_buying";
    /** How patience runs out: what ends a haggle badly. */
    public static final String HINT_PATIENCE = "hint_patience";
    /** The first haggle, selling: ask above the market price. */
    public static final String HINT_SELLING = "hint_selling";
    /** The first deal result: what the goal bar is for (F7). */
    public static final String HINT_GOAL = "hint_goal";
    /** The stall, once there's been a deal: whom to tap, and what the display is for (F6; Phase 22). */
    public static final String HINT_STALL = "hint_stall";
    /** The stall that opens after two sellers left without a deal (F1; EF-1; Phase 22). */
    public static final String HINT_NO_DEAL = "hint_no_deal";
    /** The first morning: what the kabadi auction is (F5; Phase 22). */
    public static final String HINT_AUCTION = "hint_auction";
    /** Buying again after the first deal: what Inspect is for (F4; Phase 22). */
    public static final String HINT_INSPECT = "hint_inspect";
    /** The first haggle, buying, before an offer: the slider, Offer and the quick buttons (Phase 30d). */
    public static final String HINT_OFFER = "hint_offer";
    /** The same haggle, once there's been an offer: what "Last price?" is for (Phase 30d). */
    public static final String HINT_LAST_PRICE = "hint_last_price";
    /** The first evening at the stall: a day is done, and what tomorrow brings (Phase 30d). */
    public static final String HINT_DAY_DONE = "hint_day_done";

    // The slice's people and things.
    public static final String CUSTOMER_WALK_IN_SELLER = "customer_walk_in_seller";
    public static final String ITEM_BRASS_LAMP = "item_brass_lamp";
    /** "He'd have taken {price}." or "She'd …" (F2 AC5). */
    public static final String VERDICT_BUY = "verdict_buy";
    /** "He'd have gone to {price}." or "She'd …", after the player sells (F2 AC5). */
    public static final String VERDICT_SELL = "verdict_sell";

    // The stall (Phase 14).
    /** A waiting buyer whose item has gone, and nothing like it is on display: they left as they were served (HE-7). */
    public static final String STALL_CUSTOMER_LEFT = "ui_stall_customer_left";
    /** The welcome-back lot was taken: where it went (F6 AC6; Phase 20a). */
    public static final String STALL_STARTER_LOT_TAKEN = "ui_stall_starter_lot_taken";

    private LineId() {
    }
}
