package io.github.rameshkumark24.bazaarboss.core.text;

import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Every word on screen, by ID, in English (Phase 6, decision B): the rules' lines by {@link LineId}, and the
 * UI's own words by the IDs here. No screen holds a literal. Phase 8 moves these into content/strings.csv,
 * with the three voices for what characters say (LLD §5). DESIGN §7's rules hold for every entry, and
 * StringsTest checks them: curly quotes, a real ellipsis, no em dashes, and no exclamation marks outside
 * what a character says. Placeholders: {price} (₹ and Indian grouping), {n}, {item}, {percent}.
 */
public final class Strings {

    // The UI's words.
    public static final String OFFER = "ui_offer";
    public static final String ACCEPT = "ui_accept";
    public static final String WALK_AWAY = "ui_walk_away";
    public static final String CONTINUE = "ui_continue";
    public static final String RESUME = "ui_resume";
    public static final String PAUSE = "ui_pause";
    public static final String PAUSED = "ui_paused";
    public static final String PAUSED_BODY = "ui_paused_body";
    public static final String SAVING = "ui_saving";
    public static final String PATIENCE = "ui_patience";
    public static final String PATIENCE_LEFT = "ui_patience_left";
    public static final String HE_ASKS = "ui_he_asks";
    public static final String HE_ASKED = "ui_he_asked";
    public static final String YOU_OFFERED = "ui_you_offered";
    public static final String YOUR_OFFER = "ui_your_offer";
    public static final String LOWER_OFFER = "ui_lower_offer";
    public static final String RAISE_OFFER = "ui_raise_offer";
    public static final String QUICK = "ui_quick";
    public static final String CASH = "ui_cash";
    public static final String DEAL_DONE = "ui_deal_done";
    public static final String YOU_PAID = "ui_you_paid";
    public static final String GAME_MONEY = "ui_game_money";
    public static final String NO_DEAL = "ui_no_deal";
    public static final String CLOSE = "ui_close";
    public static final String STORAGE_FULL = "ui_storage_full";
    public static final String SAVE_FAILED = "ui_save_failed";
    public static final String UNREADABLE = "ui_unreadable";
    public static final String NEWER_SAVE_TITLE = "ui_newer_save_title";
    public static final String NEWER_SAVE = "ui_newer_save";
    public static final String CLOSE_GAME = "ui_close_game";

    private static final Map<String, String> ENGLISH = new HashMap<>();
    /** What characters say, which may exclaim; everything else is the game speaking (DESIGN §7). */
    private static final Set<String> SPOKEN = new HashSet<>();

    static {
        put(LineId.MOOD_PLEASED, "Pleased");
        put(LineId.MOOD_HOPEFUL, "Hopeful");
        put(LineId.MOOD_FIRM, "Firm");
        put(LineId.MOOD_ANNOYED, "Annoyed");
        put(LineId.MOOD_HURT, "Hurt");

        spoken(LineId.REASON_OPENING, "Pure brass, sir. {price} only.");
        spoken(LineId.REASON_COUNTER, "Okay, okay. {price}, only for you.");
        spoken(LineId.REASON_HOLDS, "{price}, sir. Not a rupee less!");
        put(LineId.REASON_FIRST_OFFER, "Weighing your first offer.");
        put(LineId.REASON_INSULT, "{price} felt like an insult.");
        put(LineId.REASON_CREEP, "You barely moved.");
        put(LineId.REASON_FAIR_MOVE, "A fair move. He’s listening.");
        put(LineId.REASON_BACKTRACK, "You went back on your own offer.");

        put(LineId.LESSON_INSULTED, "Lesson: offers that low cost him patience and mood. Start nearer his price.");
        put(LineId.LESSON_OUT_OF_PATIENCE, "Lesson: he ran out of patience. Bigger moves close a deal sooner.");
        put(LineId.LESSON_YOU_WALKED, "Lesson: walking away keeps your cash, but the deal is gone.");

        put(LineId.CUSTOMER_WALK_IN_SELLER, "Walk-in seller");
        put(LineId.ITEM_BRASS_LAMP, "Brass lamp");
        put(LineId.VERDICT_BUY_HE, "He’d have taken {price}.");

        put(OFFER, "Offer {price}");
        put(ACCEPT, "Accept {price}");
        put(WALK_AWAY, "Walk away");
        put(CONTINUE, "Continue");
        put(RESUME, "Resume");
        put(PAUSE, "Pause");
        put(PAUSED, "Paused");
        put(PAUSED_BODY, "Your haggle is saved, and he’ll wait.");
        put(SAVING, "Saving…");
        put(PATIENCE, "Patience");
        put(PATIENCE_LEFT, "{n} left");
        put(HE_ASKS, "He asks");
        put(HE_ASKED, "He asked {price}");
        put(YOU_OFFERED, "You offered {price}");
        put(YOUR_OFFER, "Your offer");
        put(LOWER_OFFER, "Lower your offer");
        put(RAISE_OFFER, "Raise your offer");
        put(QUICK, "{percent}%");
        put(CASH, "Cash");
        put(DEAL_DONE, "Deal done");
        put(YOU_PAID, "{item}: you paid {price}.");
        put(GAME_MONEY, "Game money. No real money.");
        put(NO_DEAL, "No deal");
        put(CLOSE, "Close");
        put(STORAGE_FULL, "Couldn’t save. Phone storage is full. Free up some space and the game will save again.");
        put(SAVE_FAILED, "Couldn’t save. The game will try again at the next save.");
        put(UNREADABLE, "Couldn’t read your save or its backups, so a new game has started.");
        put(NEWER_SAVE_TITLE, "Update the game");
        put(NEWER_SAVE, "This save is from a newer version. Update the game to keep playing.");
        put(CLOSE_GAME, "Close the game");
    }

    private Strings() {
    }

    /** The English for this ID, with its placeholders still in. A missing line is a bug. */
    public static String text(String id) {
        String text = ENGLISH.get(id);
        Check.state(text != null, "no English for " + id);
        return text;
    }

    /** The line with {price} filled: ₹ and Indian grouping (TRD §4.2). */
    public static String price(String id, long rupees) {
        return fill(text(id), "price", IndianNumberFormat.rupees(rupees));
    }

    /** The line with {n} filled. */
    public static String count(String id, long n) {
        return fill(text(id), "n", Long.toString(n));
    }

    /** The quick-offer chip's label, "−10%": a true minus sign (U+2212), never a hyphen (DESIGN §2.7). */
    public static String quick(int percent) {
        String signed = (percent < 0 ? IndianNumberFormat.MINUS : "+") + Math.abs(percent);
        return fill(text(QUICK), "percent", signed);
    }

    public static String fill(String text, String placeholder, String value) {
        return text.replace("{" + placeholder + "}", value);
    }

    /** Whether a character says it, so it may exclaim (DESIGN §7). */
    public static boolean isSpoken(String id) {
        return SPOKEN.contains(id);
    }

    /** Every ID with its English: for the tests. */
    static Map<String, String> all() {
        return Collections.unmodifiableMap(ENGLISH);
    }

    private static void put(String id, String english) {
        Check.state(ENGLISH.put(id, english) == null, "two lines for " + id);
    }

    private static void spoken(String id, String english) {
        put(id, english);
        SPOKEN.add(id);
    }
}
