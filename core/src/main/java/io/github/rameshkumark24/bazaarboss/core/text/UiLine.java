package io.github.rameshkumark24.bazaarboss.core.text;

/**
 * The UI's words, by the line ID each has in content/strings.csv (LLD §5): {@link Strings} finds and fills them. The
 * rules' own lines are in logic's LineId.
 */
public final class UiLine {

    // The UI's words.
    public static final String OFFER = "ui_offer";
    public static final String OFFER_PLAIN = "ui_offer_plain";
    public static final String ACCEPT = "ui_accept";
    public static final String WALK_AWAY = "ui_walk_away";
    public static final String CONTINUE = "ui_continue";
    public static final String RESUME = "ui_resume";
    public static final String PAUSE = "ui_pause";
    public static final String PAUSED = "ui_paused";
    /** About the customer: a pair. */
    public static final String PAUSED_BODY = "ui_paused_body";
    public static final String PAUSED_UNSAVED_BODY = "ui_paused_unsaved";
    public static final String SAVING = "ui_saving";
    public static final String PATIENCE = "ui_patience";
    public static final String PATIENCE_LEFT = "ui_patience_left";
    /** About the customer: "He asks" or "She asks". */
    public static final String ASKS = "ui_asks";
    /** About the customer: "He asked {price}" or "She asked {price}". */
    public static final String ASKED = "ui_asked";
    /** About the customer, selling: "He offers" or "She offers". */
    public static final String OFFERS = "ui_offers";
    /** About the customer, selling: "He offered {price}" or "She offered {price}". */
    public static final String OFFERED = "ui_offered";
    public static final String YOU_OFFERED = "ui_you_offered";
    /** Selling: "You asked {price}". */
    public static final String YOU_ASKED = "ui_you_asked";
    /** The offer history's text button over its last two rounds (DV-2). */
    public static final String EARLIER_OFFERS = "ui_earlier_offers";
    public static final String LAST_PRICE = "ui_last_price";
    public static final String YOUR_OFFER = "ui_your_offer";
    public static final String LOWER_OFFER = "ui_lower_offer";
    public static final String RAISE_OFFER = "ui_raise_offer";
    public static final String QUICK = "ui_quick";
    public static final String CASH = "ui_cash";
    public static final String DEAL_DONE = "ui_deal_done";
    /** What a deal's marigolds mean, three to none (F23 AC2; Phase 30e). */
    public static final String MARIGOLDS_3 = "ui_marigolds_3";
    public static final String MARIGOLDS_2 = "ui_marigolds_2";
    public static final String MARIGOLDS_1 = "ui_marigolds_1";
    public static final String MARIGOLDS_1_UNDER = "ui_marigolds_1_under";
    public static final String MARIGOLDS_0_BOUGHT = "ui_marigolds_0_bought";
    public static final String MARIGOLDS_0_SOLD = "ui_marigolds_0_sold";
    /** Under the offer slider: an offer at what the item cost, and a found-out fake's against its scrap value (F23 AC1). */
    public static final String NO_PROFIT_NO_LOSS = "ui_no_profit_no_loss";
    public static final String OFFER_BELOW_SCRAP = "ui_offer_below_scrap";
    public static final String OFFER_ABOVE_SCRAP = "ui_offer_above_scrap";
    public static final String OFFER_AT_SCRAP = "ui_offer_at_scrap";
    /** Under Accept: what taking the customer's price gains or loses (F23 AC11). A sale's is a profit or a loss. */
    public static final String ACCEPT_TOO_MUCH = "ui_accept_too_much";
    public static final String ACCEPT_SAVED = "ui_accept_saved";
    public static final String ACCEPT_AT_MARKET = "ui_accept_at_market";
    public static final String ACCEPT_NO_PROFIT = "ui_accept_no_profit";
    /** What lifts off a price tag as its price moves the player's way. */
    public static final String PRICE_DOWN = "ui_price_down";
    public static final String PRICE_UP = "ui_price_up";
    public static final String YOU_PAID = "ui_you_paid";
    public static final String YOU_SOLD = "ui_you_sold";
    /** "+{price} profit": the word always comes with the colour (DESIGN §2.3). */
    public static final String PROFIT = "ui_profit";
    /** "−{price} loss", with a true minus sign. */
    public static final String LOSS = "ui_loss";
    public static final String GAME_MONEY = "ui_game_money";
    public static final String NO_DEAL = "ui_no_deal";
    public static final String CLOSE = "ui_close";
    public static final String STORAGE_FULL = "ui_storage_full";
    public static final String SAVE_FAILED = "ui_save_failed";
    public static final String UNREADABLE_TITLE = "ui_unreadable_title";
    public static final String UNREADABLE = "ui_unreadable";
    public static final String RESTORED_TITLE = "ui_restored_title";
    public static final String RESTORED = "ui_restored";
    public static final String WELCOME_BACK_TITLE = "ui_welcome_back_title";
    public static final String WELCOME_BACK = "ui_welcome_back";
    public static final String NEWER_SAVE_TITLE = "ui_newer_save_title";
    public static final String NEWER_SAVE = "ui_newer_save";
    public static final String UPDATE_ON_PLAY = "ui_update_on_play";
    public static final String WRITE_TO_US = "ui_write_to_us";
    public static final String NO_EMAIL_TITLE = "ui_no_email_title";
    public static final String NO_EMAIL = "ui_no_email";
    public static final String NO_PLAY_TITLE = "ui_no_play_title";
    public static final String NO_PLAY = "ui_no_play";
    public static final String SETTINGS = "ui_settings";
    public static final String BACK = "ui_back";
    public static final String PRIVACY_POLICY = "ui_privacy_policy";
    public static final String TERMS = "ui_terms";
    public static final String OPENS_IN_BROWSER = "ui_opens_in_browser";
    public static final String APP_VERSION = "ui_app_version";
    public static final String SAVE_VERSION = "ui_save_version";
    public static final String NO_BROWSER_TITLE = "ui_no_browser_title";
    public static final String NO_BROWSER = "ui_no_browser";
    /** Who's here, under the face: "Shrewd trader, selling to you" (F2; Phase 12a). */
    public static final String SELLING_TO_YOU = "ui_selling_to_you";
    public static final String BUYING_FROM_YOU = "ui_buying_from_you";
    /** Under the item's name: "Good condition, market price ₹560" (F2; Phase 12a). */
    public static final String WORTH = "ui_worth";
    /** The deal against the market price (F2 AC5; Phase 12a). */
    public static final String BELOW_MARKET = "ui_below_market";
    public static final String ABOVE_MARKET = "ui_above_market";
    public static final String AT_MARKET = "ui_at_market";
    /** A result's last line: who comes next (F2 AC13; Phase 12a). */
    public static final String NEXT_SELLING = "ui_next_selling";
    public static final String NEXT_BUYING = "ui_next_buying";
    public static final String NEXT_DAY_OVER = "ui_next_day_over";
    /** The goal bar's words: "Shop: ₹1,600 of ₹8,000" (F7; Phase 12a). */
    public static final String GOAL = "ui_goal";
    /** The goal's other words (F7; Q7; Phase 19): the gift named, and what comes after the shop. */
    public static final String GOAL_GIFT = "ui_goal_gift";
    public static final String GOAL_ALL = "ui_goal_all";
    public static final String GOAL_BEST = "ui_goal_best";
    public static final String SHOWROOM = "ui_showroom";
    public static final String MORE_UPDATES = "ui_more_updates";
    /** A first-time hint's one action (F1; Phase 12a). */
    public static final String GOT_IT = "ui_got_it";
    /** The stall (F6; Phase 14): its top, its three states, its display and its customers. */
    public static final String DAY = "ui_day";
    public static final String REPUTATION = "ui_reputation";
    public static final String MORNING = "ui_morning";
    public static final String OPEN_STALL = "ui_open_stall";
    public static final String WAITING = "ui_waiting";
    public static final String CLOSE_DAY = "ui_close_day";
    public static final String DAY_DONE = "ui_day_done";
    public static final String EVENING = "ui_evening";
    public static final String START_DAY = "ui_start_day";
    public static final String DISPLAY = "ui_display";
    public static final String EMPTY_SLOT = "ui_empty_slot";
    public static final String SLOT_PUT_ON = "ui_slot_put_on";
    public static final String SLOT_TAKE_OFF = "ui_slot_take_off";
    public static final String SLOT_SPOKEN_FOR = "ui_slot_spoken_for";
    public static final String NOTHING_TO_DISPLAY = "ui_nothing_to_display";
    public static final String PUT_ON_DISPLAY = "ui_put_on_display";
    /** The day's end (F10; Phase 19): the kanakku, the upgrade and its card. */
    public static final String KANAKKU = "ui_kanakku";
    public static final String BEST_TODAY = "ui_best_today";
    public static final String NO_DEALS = "ui_no_deals";
    public static final String NO_DEALS_BODY = "ui_no_deals_body";
    public static final String NO_PROFIT = "ui_no_profit";
    public static final String NO_PROFIT_BODY = "ui_no_profit_body";
    public static final String TAG_PROFIT = "ui_tag_profit";
    public static final String SOLD_FOR = "ui_sold_for";
    public static final String BOUGHT_FOR = "ui_bought_for";
    public static final String DAY_PROFIT = "ui_day_profit";
    public static final String DAY_LOSS = "ui_day_loss";
    public static final String TODAYS_DEALS = "ui_todays_deals";
    /** The day's marigolds, of three a deal (F23 AC8; Phase 30e). */
    public static final String MARIGOLDS_TODAY = "ui_marigolds_today";
    public static final String FOUND_OUT = "ui_found_out";
    public static final String BEST_EVER = "ui_best_ever";
    public static final String BEST_EVER_TODAY = "ui_best_ever_today";
    public static final String BEST_EVER_NONE = "ui_best_ever_none";
    public static final String FIRST_DEAL = "ui_first_deal";
    public static final String UPGRADE_READY = "ui_upgrade_ready";
    public static final String UPGRADE = "ui_upgrade";
    public static final String TIER_UP = "ui_tier_up";
    public static final String TIER_UP_SLOTS = "ui_tier_up_slots";
    public static final String TIER_UP_GOAL = "ui_tier_up_goal";
    public static final String SHOP_DAY = "ui_shop_day";
    /** Back at the stall (F15 AC6; Phase 14). */
    public static final String LEAVE_TITLE = "ui_leave_title";
    public static final String LEAVE_BODY = "ui_leave_body";
    public static final String LEAVE_UNSAVED = "ui_leave_unsaved";
    public static final String STAY = "ui_stay";
    // The morning auction (PRD F5; Phase 17).
    public static final String GO_TO_AUCTION = "ui_go_to_auction";
    public static final String MORNING_AUCTION = "ui_morning_auction";
    public static final String AUCTION_DONE = "ui_auction_done";
    public static final String AUCTION_TITLE = "ui_auction_title";
    public static final String PEEK_LEFT = "ui_peek_left";
    public static final String PEEK_UNSEEN = "ui_peek_unseen";
    public static final String LOT_SIZE = "ui_lot_size";
    public static final String LOT_COVERED = "ui_lot_covered";
    public static final String BIDDING_OPENS = "ui_bidding_opens";
    public static final String START_BIDDING = "ui_start_bidding";
    public static final String HOLD_THE_LEAD = "ui_hold_the_lead";
    public static final String PAST_YOUR_CASH = "ui_past_your_cash";
    public static final String NO_ROOM_FOR_THE_LOT = "ui_no_room_for_the_lot";
    public static final String OPENING_BID = "ui_opening_bid";
    public static final String YOU_LEAD = "ui_you_lead";
    public static final String RIVAL_LEADS = "ui_rival_leads";
    public static final String BID = "ui_bid";
    public static final String NOT_ENOUGH_CASH = "ui_not_enough_cash";
    public static final String GODOWN_FULL = "ui_godown_full";
    public static final String COUNTDOWN = "ui_countdown";
    public static final String LEAVE = "ui_leave";
    public static final String LEAVE_AUCTION_TITLE = "ui_leave_auction_title";
    public static final String LEAVE_AUCTION_BODY = "ui_leave_auction_body";
    public static final String LEAVE_AUCTION = "ui_leave_auction";
    public static final String RIVAL_LEADING = "ui_rival_leading";
    public static final String RIVAL_BIDDING = "ui_rival_bidding";
    public static final String RIVAL_OUT = "ui_rival_out";
    public static final String AUCTION_PAUSED = "ui_auction_paused";
    public static final String SOLD_TO_YOU = "ui_sold_to_you";
    public static final String SOLD_TO_RIVAL = "ui_sold_to_rival";
    public static final String NO_SALE = "ui_no_sale";
    public static final String YOU_PAID_LOT = "ui_you_paid_lot";
    public static final String LOT_WON = "ui_lot_won";
    public static final String OPEN_SACK = "ui_open_sack";
    public static final String RIVAL_PAID = "ui_rival_paid";
    public static final String NOBODY_BID = "ui_nobody_bid";
    public static final String ESTIMATE = "ui_estimate";
    public static final String PRICE_NOW = "ui_price_now";
    public static final String LEAVE_GAME = "ui_leave_game";
    // Today's special and the welcome-back lot (PRD F6 AC4, AC6; Phase 20a).
    public static final String SPECIAL = "ui_special";
    public static final String SPECIAL_LOT = "ui_special_lot";
    public static final String SPECIAL_VISITOR = "ui_special_visitor";
    public static final String SPECIAL_MORNING = "ui_special_morning";
    public static final String SPECIAL_NO_ROOM = "ui_special_no_room";
    public static final String SPECIAL_TOMORROW = "ui_special_tomorrow";
    public static final String LEAVE_SPECIAL_TITLE = "ui_leave_special_title";
    public static final String LEAVE_SPECIAL_BODY = "ui_leave_special_body";
    public static final String STARTER_LOT = "ui_starter_lot";
    /** The game's own welcome, in the player's voice (Phase 27). */
    public static final String STARTER_LOT_BODY = "welcome_starter_lot";
    public static final String STARTER_LOT_PRICE = "ui_starter_lot_price";
    public static final String STARTER_LOT_TAKE = "ui_starter_lot_take";
    public static final String NOT_NOW = "ui_not_now";
    // Low cash and Periyappa's loan (PRD F11; Phase 20).
    public static final String PERIYAPPA_CAN_HELP = "ui_periyappa_can_help";
    public static final String LOW_CASH = "ui_low_cash";
    public static final String PERIYAPPA = "ui_periyappa";
    /** What Periyappa says, over the three ways out and once the loan is paid back (Phase 27). */
    public static final String PERIYAPPA_LOW_CASH = "periyappa_low_cash";
    public static final String PERIYAPPA_LOAN_CLEARED = "periyappa_loan_cleared";
    public static final String LOAN = "ui_loan";
    public static final String LOAN_MORE = "ui_loan_more";
    public static final String LOAN_ROW = "ui_loan_row";
    public static final String LOAN_OPEN = "ui_loan_open";
    public static final String LOAN_SHARE = "ui_loan_share";
    public static final String LOAN_FREE = "ui_loan_free";
    public static final String LOAN_ONCE = "ui_loan_once";
    public static final String LOAN_JOINS = "ui_loan_joins";
    public static final String TAKE_LOAN = "ui_take_loan";
    public static final String LOAN_LEFT = "ui_loan_left";
    public static final String LOAN_REPAID = "ui_loan_repaid";
    public static final String LOAN_STILL = "ui_loan_still";

    public static final String SCRAP_WAY = "ui_scrap_way";
    public static final String SCRAP_WAY_BODY = "ui_scrap_way_body";
    public static final String NOTHING_TO_SCRAP = "ui_nothing_to_scrap";
    public static final String CHEAP_DAY = "ui_cheap_day";
    public static final String CHEAP_TODAY = "ui_cheap_today";
    public static final String CHEAP_TOMORROW = "ui_cheap_tomorrow";
    public static final String CHEAP_SET_TODAY = "ui_cheap_set_today";
    public static final String CHEAP_SET_TOMORROW = "ui_cheap_set_tomorrow";
    public static final String CHEAP_NO_CASH = "ui_cheap_no_cash";
    // The Reveal and Sort (PRD F5; Phase 18).
    public static final String REVEAL_TITLE = "ui_reveal_title";
    public static final String REVEAL_LEFT = "ui_reveal_left";
    public static final String REVEAL_EMPTY = "ui_reveal_empty";
    public static final String REVEAL_TAP = "ui_reveal_tap";
    public static final String REVEAL_TAP_SORT = "ui_reveal_tap_sort";
    public static final String SORT_TITLE = "ui_sort_title";
    public static final String SORT_BODY = "ui_sort_body";
    public static final String KEEPING = "ui_keeping";
    public static final String SCRAP_FOR = "ui_scrap_for";
    public static final String KEEP_ALL = "ui_keep_all";
    public static final String SCRAP_ONE = "ui_scrap_one";
    public static final String SCRAP_SOME = "ui_scrap_some";
    public static final String SCRAP_ALL = "ui_scrap_all";
    public static final String SCRAP_ONE_TITLE = "ui_scrap_one_title";
    public static final String SCRAP_SOME_TITLE = "ui_scrap_some_title";
    public static final String SCRAP_FOR_GOOD = "ui_scrap_for_good";
    public static final String SCRAP_ITEM = "ui_scrap_item";
    public static final String SCRAP_ITEMS = "ui_scrap_items";
    public static final String CANCEL = "ui_cancel";
    public static final String ITEM_FAKE = "ui_item_fake";
    /** Inspect of the player's own item (F4, F9; Phase 18). */
    public static final String PAID_FOR_IT = "ui_paid_for_it";
    public static final String MARKET_PRICE = "ui_market_price";
    public static final String SCRAP_VALUE = "ui_scrap_value";
    public static final String LOOK_FREE = "ui_look_free";
    public static final String BACK_TO_LOT = "ui_back_to_lot";
    public static final String BACK_TO_GODOWN = "ui_back_to_godown";
    /** Items and Inspect (F4; Phase 15). "Found {n} of {total} items", on the stall (AC4). */
    public static final String GODOWN = "ui_godown";
    public static final String GODOWN_HOLDS = "ui_godown_holds";
    public static final String HELD = "ui_held";
    public static final String HELD_FULL = "ui_held_full";
    public static final String MAKE_ROOM = "ui_make_room";
    public static final String PAID = "ui_paid";
    public static final String FILTER_TITLE = "ui_filter_title";
    public static final String ALL_ITEMS = "ui_all_items";
    public static final String ITEMS_ONE = "ui_items_one";
    public static final String ITEMS_SOME = "ui_items_some";
    public static final String ORDER_TITLE = "ui_order_title";
    public static final String ORDER_NEWEST = "ui_order_newest";
    public static final String ORDER_PAID = "ui_order_paid";
    public static final String ORDER_CONDITION = "ui_order_condition";
    public static final String TAKE_OFF_DISPLAY = "ui_take_off_display";
    public static final String BUYERS_ASK = "ui_buyers_ask";
    public static final String STAYS_IN_GODOWN = "ui_stays_in_godown";
    public static final String DISPLAY_FULL = "ui_display_full";
    public static final String WANTED = "ui_wanted";
    public static final String GODOWN_EMPTY = "ui_godown_empty";
    public static final String GODOWN_EMPTY_BODY = "ui_godown_empty_body";
    public static final String BACK_TO_STALL = "ui_back_to_stall";
    public static final String NO_MATCH = "ui_no_match";
    public static final String NO_MATCH_ONE = "ui_no_match_one";
    public static final String NO_MATCH_SOME = "ui_no_match_some";
    public static final String CLEAR_FILTER = "ui_clear_filter";
    public static final String FOUND = "ui_found";
    public static final String INSPECT = "ui_inspect";
    public static final String CLUES = "ui_clues";
    public static final String NOT_CHECKED = "ui_not_checked";
    public static final String GIVES_AWAY = "ui_gives_away";
    public static final String LOOK_CLOSER = "ui_look_closer";
    /** About the customer: what a look costs, and the warning when it's their last point (HE-12). */
    public static final String LOOK_COSTS = "ui_look_costs";
    public static final String LOOK_LAST = "ui_look_last";
    public static final String ALL_CHECKED = "ui_all_checked";
    public static final String BACK_TO_HAGGLE = "ui_back_to_haggle";
    /** A found-out fake: "{condition}, but fake: worth {price} as scrap" on the haggle; "Fake: …" on Inspect. */
    public static final String WORTH_FAKE = "ui_worth_fake";
    public static final String FAKE = "ui_fake";
    /** A found-out fake's deal against its scrap value. */
    public static final String BELOW_SCRAP = "ui_below_scrap";
    public static final String ABOVE_SCRAP = "ui_above_scrap";
    public static final String AT_SCRAP = "ui_at_scrap";
    /** Sharing: Settings' stats and their preview, the deal result's button, and what's said when it fails (Phase 21). */
    public static final String SHARE_STATS = "ui_share_stats";
    public static final String SHARE_STATS_ABOUT = "ui_share_stats_about";
    public static final String SHARE = "ui_share";
    public static final String SHARE_DEAL = "ui_share_deal";
    /** "{item}: bought for {paid}, sold for {price}. …": the words that go with the deal card (TRD §5.3). */
    public static final String SHARE_DEAL_TEXT = "ui_share_deal_text";
    public static final String SHARE_FAILED_TITLE = "ui_share_failed_title";
    public static final String SHARE_FAILED_DEAL = "ui_share_failed_deal";
    public static final String SHARE_FAILED_STATS = "ui_share_failed_stats";
    /** The deal card's picture. */
    public static final String CARD_BOUGHT = "ui_card_bought";
    public static final String CARD_SOLD = "ui_card_sold";
    public static final String GAME_NAME = "ui_game_name";
    /** The voice picker (F1; Phase 22). The sample is said in each voice: {@code Strings.sample}. */
    public static final String VOICE_TITLE = "ui_voice_title";
    public static final String VOICE_BODY = "ui_voice_body";
    public static final String VOICE_ANY_TIME = "ui_voice_any_time";
    public static final String VOICE_SAMPLE = "voice_sample";
    public static final String MUTE = "ui_mute";
    public static final String UNMUTE = "ui_unmute";
    /** Settings' rows (F16; Phase 22), and "{choice}. Tap to change." under the two with a card. */
    public static final String VOICE = "ui_voice";
    public static final String TEXT_SIZE = "ui_text_size";
    public static final String TAP_TO_CHANGE = "ui_tap_to_change";
    public static final String SOUND = "ui_sound";
    public static final String VIBRATION = "ui_vibration";
    public static final String SOUND_ON = "ui_sound_on";
    public static final String VIBRATION_ON = "ui_vibration_on";
    /** Settings' row for Deepu, the genie, and its caption while it's on (F22; Phase 30d). */
    public static final String GENIE = "ui_genie";
    public static final String GENIE_ON = "ui_genie_on";
    /** The card a tap on the genie opens, and that card's last line (F22). */
    public static final String GENIE_TIPS = "ui_genie_tips";
    public static final String GENIE_OFF_IN_SETTINGS = "ui_genie_off_in_settings";
    public static final String TURNED_OFF = "ui_turned_off";
    public static final String CREDITS = "ui_credits";
    public static final String CREDITS_ABOUT = "ui_credits_about";

    /** Report a problem, Report this line and the crash note (F19; Phase 25). */
    public static final String REPORT = "ui_report";
    public static final String REPORT_ABOUT = "ui_report_about";
    public static final String REPORT_WHICH = "ui_report_which";
    public static final String REASON_BUG = "ui_reason_bug";
    public static final String REASON_LOST = "ui_reason_lost";
    public static final String REASON_LINE = "ui_reason_line";
    public static final String REPORT_LINE = "ui_report_line";
    public static final String REPORT_HOW = "ui_report_how";
    public static final String CRASH_NOTE = "ui_crash_note";
    public static final String CRASH_NOTE_OFF = "ui_crash_note_off";
    public static final String CRASH_NOTE_ON = "ui_crash_note_on";
    public static final String REPORT_MESSAGE = "ui_report_message";
    public static final String SEND_REPORT = "ui_send_report";

    /** Start over: its row, its two cards, and the one for what the phone wouldn't delete (F17; Phase 25). */
    public static final String START_OVER = "ui_start_over";
    public static final String START_OVER_ABOUT = "ui_start_over_about";
    public static final String START_OVER_TITLE = "ui_start_over_title";
    public static final String START_OVER_BODY = "ui_start_over_body";
    public static final String FOR_GOOD_TITLE = "ui_for_good_title";
    public static final String FOR_GOOD = "ui_for_good";
    public static final String DELETE_MY_GAME = "ui_delete_my_game";
    public static final String DELETING = "ui_deleting";
    public static final String NOT_DELETED_TITLE = "ui_not_deleted_title";
    public static final String NOT_DELETED = "ui_not_deleted";
    /** All a screen reader can say of the game's one view (DESIGN §6; Phase 23). Heard, never drawn. */
    public static final String SCREEN_READER = "ui_screen_reader";
    /** The card in a window too small to play in, such as half of a split screen (DV-6; Phase 23a). */
    public static final String SMALL_WINDOW_TITLE = "ui_small_window_title";
    public static final String SMALL_WINDOW = "ui_small_window";

    private UiLine() {
    }
}
