package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Each placeholder the game fills, at its longest (CL-2). The content validator checks every line's max_len
 * filled with these, and devtools' text test shows every line filled with them, so a line too long for a phone
 * is one the build has already refused (TRD TD-39). Both make one with {@link #of}, from the voices' tables of
 * lines, and fill with {@link #fill}: there's no second copy to drift.
 */
public final class LongestFills {

    /** The placeholders the game fills, in the order the validator names them. */
    public static final List<String> NAMES = Collections.unmodifiableList(Arrays.asList("price", "n", "percent",
            "item", "customer", "condition", "progress", "target", "time", "date", "total", "rival", "paid", "choice"));
    /** CL-2's longest price. The formats write ASCII digits, so the font check covers it (DV-1). */
    public static final String PRICE = IndianNumberFormat.rupees(9_999_999);
    public static final String COUNT = "9999";
    public static final String PERCENT = IndianNumberFormat.MINUS + "100";
    /**
     * The restored card's {time} and Welcome back's {date} at their longest: every month is three letters, so a
     * two-digit day and a two-digit hour make the longest (Phase 13). The formats write ASCII (DV-1).
     */
    public static final String DATE = "28 Sep 2099";
    public static final String TIME = DATE + ", 12:59 pm";
    /** An item's name is a line of this family. */
    private static final String ITEM_LINES = "item_";
    /** A customer type's name is a line of this family: {customer} (Phase 12a). */
    private static final String CUSTOMER_LINES = "customer_";
    /** An item's condition in words, "Very good condition": {condition} (Phase 12a). */
    private static final String CONDITION_LINES = "ui_condition_";
    /** A rival dealer's name is a line of this family: {rival} (Phase 17). */
    private static final String RIVAL_LINES = "rival_";
    /** A choice's name in Settings, a voice or a text size, is a line of this family: {choice} (Phase 22). */
    private static final String CHOICE_LINES = "ui_choice_";

    private final String item;
    private final String customer;
    private final String condition;
    private final String rival;
    private final String choice;

    private LongestFills(String item, String customer, String condition, String rival, String choice) {
        this.item = item;
        this.customer = customer;
        this.condition = condition;
        this.rival = rival;
        this.choice = choice;
    }

    /**
     * The fills for these tables of lines, each line ID to its text in one voice: {item} is the longest item
     * name in any of them, counted in characters; {customer} and {condition} likewise, from their lines. The
     * goal's {progress} and {target} are prices, and so is the {paid} of a deal shared (Phase 21); "Found {n} of
     * {total} items" holds two counts (Phase 15).
     */
    @SafeVarargs
    public static LongestFills of(Map<String, String>... tables) {
        List<Map<String, String>> all = new ArrayList<>();
        for (Map<String, String> table : tables) {
            all.add(table);
        }
        return new LongestFills(longest(ITEM_LINES, all), longest(CUSTOMER_LINES, all), longest(CONDITION_LINES, all),
                longest(RIVAL_LINES, all), longest(CHOICE_LINES, all));
    }

    private static String longest(String family, List<Map<String, String>> tables) {
        String longest = "";
        for (Map<String, String> table : tables) {
            for (Map.Entry<String, String> line : table.entrySet()) {
                String text = line.getValue();
                if (line.getKey().startsWith(family) && length(text) > length(longest)) {
                    longest = text;
                }
            }
        }
        return longest;
    }

    /** The longest item name, which {item} is filled with. */
    public String item() {
        return item;
    }

    /** The longest customer name, which {customer} is filled with. */
    public String customer() {
        return customer;
    }

    /** The longest condition in words, which {condition} is filled with. */
    public String condition() {
        return condition;
    }

    /** The longest rival's name, which {rival} is filled with (Phase 17). */
    public String rival() {
        return rival;
    }

    /** The line with each placeholder at its longest. */
    public String fill(String text) {
        return text.replace("{price}", PRICE).replace("{n}", COUNT).replace("{percent}", PERCENT)
                .replace("{item}", item).replace("{customer}", customer).replace("{condition}", condition)
                .replace("{progress}", PRICE).replace("{target}", PRICE).replace("{time}", TIME)
                .replace("{date}", DATE).replace("{total}", COUNT).replace("{rival}", rival)
                .replace("{paid}", PRICE).replace("{choice}", choice);
    }

    private static int length(String text) {
        return text.codePointCount(0, text.length());
    }
}
