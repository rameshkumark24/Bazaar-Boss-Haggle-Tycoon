package io.github.rameshkumark24.bazaarboss.devtools;

import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;
import java.util.Map;

/**
 * The text test's fills: each placeholder at its longest, the values the validator checks max_len with
 * (tools' Placeholders.LONGEST is the other copy). A line that would overflow on a phone shows it here (CL-2).
 */
final class DevText {

    static final String PRICE = IndianNumberFormat.rupees(9_999_999);

    private DevText() {
    }

    static String fill(String text, String longestItem) {
        return text.replace("{price}", PRICE).replace("{n}", "9999")
                .replace("{percent}", IndianNumberFormat.MINUS + "100").replace("{item}", longestItem);
    }

    /** The longest item name in any of these tables. */
    @SafeVarargs
    static String longestItem(Map<String, String>... tables) {
        String longest = "";
        for (Map<String, String> table : tables) {
            for (Map.Entry<String, String> line : table.entrySet()) {
                String name = line.getValue();
                if (line.getKey().startsWith("item_")
                        && name.codePointCount(0, name.length()) > longest.codePointCount(0, longest.length())) {
                    longest = name;
                }
            }
        }
        return longest;
    }

    /** A voice's name, as the voice picker will say it. */
    static String name(Voice voice) {
        switch (voice) {
            case TANGLISH:
                return "Tanglish";
            case HINGLISH:
                return "Hinglish";
            default:
                return "English";
        }
    }
}
