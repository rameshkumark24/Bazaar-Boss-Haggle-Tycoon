package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;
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
            "item"));
    /** CL-2's longest price. The formats write ASCII digits, so the font check covers it (DV-1). */
    public static final String PRICE = IndianNumberFormat.rupees(9_999_999);
    public static final String COUNT = "9999";
    public static final String PERCENT = IndianNumberFormat.MINUS + "100";
    /** An item's name is a line of this family. */
    private static final String ITEM_LINES = "item_";

    private final String item;

    private LongestFills(String item) {
        this.item = item;
    }

    /**
     * The fills for these tables of lines, each line ID to its text in one voice: {item} is the longest item
     * name in any of them, counted in characters.
     */
    @SafeVarargs
    public static LongestFills of(Map<String, String>... tables) {
        String longest = "";
        for (Map<String, String> table : tables) {
            for (Map.Entry<String, String> line : table.entrySet()) {
                String name = line.getValue();
                if (line.getKey().startsWith(ITEM_LINES) && length(name) > length(longest)) {
                    longest = name;
                }
            }
        }
        return new LongestFills(longest);
    }

    /** The longest item name, which {item} is filled with. */
    public String item() {
        return item;
    }

    /** The line with each placeholder at its longest. */
    public String fill(String text) {
        return text.replace("{price}", PRICE).replace("{n}", COUNT).replace("{percent}", PERCENT)
                .replace("{item}", item);
    }

    private static int length(String text) {
        return text.codePointCount(0, text.length());
    }
}
