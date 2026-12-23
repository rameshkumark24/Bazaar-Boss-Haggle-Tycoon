package io.github.rameshkumark24.bazaarboss.core.text;

import com.badlogic.gdx.Gdx;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import java.util.Collections;
import java.util.Map;

/**
 * Every word on screen, by line ID (LLD §5), from content/strings.csv as tools:buildContent wrote it to
 * assets/strings. Only the chosen voice and English are loaded (TRD §12). A line the voice lacks is the
 * English one: that's how the game's own words, English in every voice (F13), appear, and how a debug build
 * shows a character's line not yet written in the voice. A release build can't lack one (the validator).
 * The UI's own IDs are here; the rules' are in logic's LineId. A line about the customer is a .m and .f pair,
 * and the screen gets the customer's row from the view ({@code aboutCustomer}), never handling a gender.
 * Placeholders: {price} (₹ and Indian grouping), {n} (a count, or a signed change), {item}, {percent}, and
 * {total} (a count, beside {n}).
 */
public final class Strings {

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
    public static final String STARTER_LOT_BODY = "ui_starter_lot_body";
    public static final String STARTER_LOT_PRICE = "ui_starter_lot_price";
    public static final String STARTER_LOT_TAKE = "ui_starter_lot_take";
    public static final String NOT_NOW = "ui_not_now";
    // Low cash and Periyappa's loan (PRD F11; Phase 20).
    public static final String PERIYAPPA_CAN_HELP = "ui_periyappa_can_help";
    public static final String LOW_CASH = "ui_low_cash";
    public static final String LOW_CASH_BODY = "ui_low_cash_body";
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
    public static final String LOAN_CLEARED = "ui_loan_cleared";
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
    /** How many condition words there are: ui_condition_1, the worst, to ui_condition_5 (F2; Phase 12a). */
    public static final int CONDITIONS = 5;

    private static Voice voice = Voice.ENGLISH;
    private static Map<String, String> english = Collections.emptyMap();
    private static Map<String, String> chosen = Collections.emptyMap();

    private Strings() {
    }

    /** Loads English and this voice from assets/strings, on the render thread. */
    public static void load(Voice next) {
        Map<String, String> englishLines = read(Voice.ENGLISH);
        use(next, englishLines, next == Voice.ENGLISH ? englishLines : read(next));
    }

    /** These tables from now on: the build's, or a test's. */
    public static void use(Voice next, Map<String, String> englishLines, Map<String, String> voiceLines) {
        voice = next;
        english = englishLines;
        chosen = voiceLines;
    }

    public static Voice voice() {
        return voice;
    }

    /** The line in the chosen voice, or in English if the voice lacks it, placeholders still in. */
    public static String text(String id) {
        String text = chosen.get(id);
        if (text == null) {
            text = english.get(id);
        }
        Check.state(text != null, "no line " + id + " in strings.csv");
        return text;
    }

    /** The line with {price} filled: ₹ and Indian grouping (TRD §4.2). */
    public static String price(String id, long rupees) {
        return fill(text(id), "price", IndianNumberFormat.rupees(rupees));
    }

    /** "+₹80 profit", or "−₹50 loss" with a true minus sign: money never goes without its word (DESIGN §2.3). */
    public static String profit(long profit) {
        return profit < 0 ? price(LOSS, -profit) : price(PROFIT, profit);
    }

    /** The line with {n} filled. */
    public static String count(String id, long n) {
        return fill(text(id), "n", Long.toString(n));
    }

    /** A count of items in words that fit one or more: "Scrap 1 item", "Scrap 3 items" (Phase 18). */
    public static String items(String oneId, String someId, long n) {
        return n == 1 ? text(oneId) : count(someId, n);
    }

    /** The line with {n} filled as a change: "+1", or "−3" with a true minus sign (DESIGN §2.7). */
    public static String signed(String id, long n) {
        return fill(text(id), "n", (n < 0 ? IndianNumberFormat.MINUS : "+") + Math.abs(n));
    }

    /** The quick-offer chip's label, "−10%": a true minus sign (U+2212), never a hyphen (DESIGN §2.7). */
    public static String quick(int percent) {
        String signed = (percent < 0 ? IndianNumberFormat.MINUS : "+") + Math.abs(percent);
        return fill(text(QUICK), "percent", signed);
    }

    /** An item's condition in words, 1 the worst to {@link #CONDITIONS} the best: "Good condition". */
    public static String condition(int condition) {
        Check.arg(condition >= 1 && condition <= CONDITIONS, "a condition is 1 to " + CONDITIONS + ": " + condition);
        return text("ui_condition_" + condition);
    }

    /** A clue's kind in words, from its id: "weight" is "Weight" (F4 AC1; Phase 15). */
    public static String clueKind(String kindId) {
        return text("ui_clue_" + kindId);
    }

    /** The line with {rival} filled: the rival's name, from its name line (Phase 17). */
    public static String rival(String id, String rivalNameLineId) {
        return fill(text(id), "rival", text(rivalNameLineId));
    }

    /** "Found 3 of 40 items" (F4 AC4; Phase 15). */
    public static String found(int found, int of) {
        return of(FOUND, found, of);
    }

    /** The line with {n} and {total} filled. */
    public static String of(String id, long n, long total) {
        return fill(count(id, n), "total", Long.toString(total));
    }

    /** "Godown: 12 of 60", the stall's way in (Phase 18). */
    public static String godown(int held, int limit) {
        return fill(count(GODOWN_HOLDS, held), "total", Integer.toString(limit));
    }

    /** "12 of 60 items", or, with no room left, "60 of 60 items: full" (F9; HE-8; Phase 18). */
    public static String held(int held, int limit, boolean full) {
        return fill(count(full ? HELD_FULL : HELD, held), "total", Integer.toString(limit));
    }

    public static String fill(String text, String placeholder, String value) {
        return text.replace("{" + placeholder + "}", value);
    }

    /** assets/strings/&lt;voice&gt;.json, which tools:buildContent wrote. */
    private static Map<String, String> read(Voice table) {
        return ContentPackReader.readBuiltStrings(Gdx.files.internal("strings/" + table.id() + ".json").readString("UTF-8"));
    }
}
