package io.github.rameshkumark24.bazaarboss.logic.game;

/**
 * What Deepu, the genie, can react to (PRD F22; Phase 30d): how it looks, and its lines in strings.csv, of which one is
 * said. A moment that comes round often has two, so it doesn't repeat itself every time.
 */
public enum GenieMoment {

    // The haggle, in the order they're asked about.
    NO_ROOM(GenieSays.Mood.WORRY, "genie_no_room"),
    FAKE_BUYING(GenieSays.Mood.WOW, "genie_fake_buying"),
    FAKE_SELLING(GenieSays.Mood.WORRY, "genie_fake_selling"),
    LOWBALL(GenieSays.Mood.WORRY, "genie_lowball"),
    OVER_MARKET(GenieSays.Mood.WORRY, "genie_over_market"),
    UNDER_MARKET(GenieSays.Mood.WORRY, "genie_under_market"),
    CALLED_BACK(GenieSays.Mood.WOW, "genie_called_back"),
    LOW_PATIENCE(GenieSays.Mood.WORRY, "genie_low_patience"),
    INSULTED(GenieSays.Mood.OUCH, "genie_insulted_1", "genie_insulted_2"),
    LAST_PRICE(GenieSays.Mood.CALM, "genie_last_price"),
    GOOD_BUY(GenieSays.Mood.CHEER, "genie_good_buy_1", "genie_good_buy_2"),
    GOOD_SALE(GenieSays.Mood.CHEER, "genie_good_sale_1", "genie_good_sale_2"),
    START_BUYING(GenieSays.Mood.HELLO, "genie_start_buying_1", "genie_start_buying_2"),
    START_SELLING(GenieSays.Mood.HELLO, "genie_start_selling_1", "genie_start_selling_2"),
    GOING_ON(GenieSays.Mood.CALM, "genie_going_on_1", "genie_going_on_2"),

    // How it ended.
    AT_THEIR_LIMIT(GenieSays.Mood.CHEER, "genie_at_their_limit"),
    BOUGHT_WELL(GenieSays.Mood.CHEER, "genie_bought_well_1", "genie_bought_well_2"),
    BOUGHT_DEAR(GenieSays.Mood.WORRY, "genie_bought_dear"),
    SOLD_WELL(GenieSays.Mood.CHEER, "genie_sold_well_1", "genie_sold_well_2"),
    SOLD_AT_A_LOSS(GenieSays.Mood.OUCH, "genie_sold_at_a_loss"),
    EVEN_DEAL(GenieSays.Mood.CALM, "genie_even_deal"),
    YOU_WALKED(GenieSays.Mood.CALM, "genie_you_walked"),
    THEY_LEFT(GenieSays.Mood.OUCH, "genie_they_left"),

    // The auction. None of these asks for a bid (CR2).
    PEEK(GenieSays.Mood.WOW, "genie_peek"),
    NO_BIDS(GenieSays.Mood.CALM, "genie_no_bids"),
    WE_LEAD(GenieSays.Mood.CHEER, "genie_we_lead"),
    OUTBID(GenieSays.Mood.CALM, "genie_outbid_1", "genie_outbid_2"),
    TOO_DEAR(GenieSays.Mood.CALM, "genie_too_dear"),
    LOT_WON(GenieSays.Mood.CHEER, "genie_lot_won"),
    LOT_LOST(GenieSays.Mood.CALM, "genie_lot_lost"),

    // The stall, and the day's end.
    AUCTION_MORNING(GenieSays.Mood.HELLO, "genie_auction_morning"),
    MORNING(GenieSays.Mood.HELLO, "genie_morning"),
    BROKE(GenieSays.Mood.WORRY, "genie_broke"),
    EMPTY_DISPLAY(GenieSays.Mood.WORRY, "genie_empty_display"),
    CUSTOMER_WAITING(GenieSays.Mood.HELLO, "genie_customer_waiting"),
    ALL_SERVED(GenieSays.Mood.CALM, "genie_all_served"),
    EVENING(GenieSays.Mood.CALM, "genie_evening"),
    GOAL_REACHED(GenieSays.Mood.CHEER, "genie_goal_reached"),
    GOOD_DAY(GenieSays.Mood.CHEER, "genie_good_day"),
    BAD_DAY(GenieSays.Mood.OUCH, "genie_bad_day"),
    QUIET_DAY(GenieSays.Mood.CALM, "genie_quiet_day"),
    NEW_SHOP(GenieSays.Mood.CHEER, "genie_new_shop"),

    /** The very first screen: who it is. */
    HELLO(GenieSays.Mood.HELLO, "genie_hello");

    private final GenieSays.Mood mood;
    private final String[] lineIds;

    GenieMoment(GenieSays.Mood mood, String... lineIds) {
        this.mood = mood;
        this.lineIds = lineIds;
    }

    /** What's said at this moment, the turn choosing among its lines: the same turn always says the same. */
    public GenieSays say(long turn) {
        return new GenieSays(mood, lineIds[(int) Math.floorMod(turn, (long) lineIds.length)]);
    }

    /** How many lines it has: turns 0 to this, less one, say each of them once. */
    public int lines() {
        return lineIds.length;
    }
}
