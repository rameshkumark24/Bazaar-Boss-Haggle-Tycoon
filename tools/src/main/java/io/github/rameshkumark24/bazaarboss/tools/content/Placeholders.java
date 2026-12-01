package io.github.rameshkumark24.bazaarboss.tools.content;

import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * The {placeholders} a line holds, which the game fills in: the same ones in every voice, none it doesn't
 * know, and each line within its max_len once they're filled with the longest value each can take (CL-2).
 * devtools' text test screen fills them the same way (DevText.LONGEST), so the overflow shows on a phone too.
 */
final class Placeholders {

    /** The longest value of each placeholder the game fills, but {item}: that's the longest item name. */
    static final Map<String, String> LONGEST;

    static {
        Map<String, String> longest = new LinkedHashMap<>();
        // CL-2's example; the formats write ASCII digits, so the font check covers them (DV-1).
        longest.put("price", IndianNumberFormat.rupees(9_999_999));
        longest.put("n", "9999");
        longest.put("percent", IndianNumberFormat.MINUS + "100");
        longest.put("item", "");
        LONGEST = Collections.unmodifiableMap(longest);
    }

    private Placeholders() {
    }

    static void check(List<StringRow> rows, String longestItem, Problems problems) {
        for (StringRow row : rows) {
            if (row.maxLen < 0) {
                problems.error(row.where(), "has a max_len that isn’t a whole number from 1 to 9999.");
            }
            Set<String> english = namesOrEmpty(row.en);
            for (Voice voice : Voice.values()) {
                String text = row.text(voice);
                if (text.isEmpty()) {
                    continue;
                }
                String broken = broken(text);
                if (broken != null) {
                    problems.error(row.where(voice), "has a broken placeholder, “" + broken + "”. A placeholder is a"
                            + " name in braces, such as {price}.");
                    continue;
                }
                Set<String> names = namesOrEmpty(text);
                for (String name : names) {
                    if (!LONGEST.containsKey(name)) {
                        problems.error(row.where(voice), "has {" + name + "}, which the game doesn’t fill in. It fills"
                                + " in " + braced(LONGEST.keySet()) + ".");
                    }
                }
                if (voice != Voice.ENGLISH && !row.en.isEmpty() && !names.equals(english)) {
                    problems.error(row.where(voice), "fills in " + braced(names) + " where the English fills in "
                            + braced(english) + ". Every voice takes the same placeholders.");
                }
                if (row.maxLen > 0) {
                    String filled = fill(text, longestItem);
                    int length = filled.codePointCount(0, filled.length());
                    if (length > row.maxLen) {
                        problems.error(row.where(voice), "is " + length + " characters with the longest values filled"
                                + " in (“" + filled + "”), over its max_len of " + row.maxLen + " (CL-2). Shorten"
                                + " it, or raise max_len if its place on screen fits it at the largest text size.");
                    }
                }
            }
        }
    }

    /** The line with each placeholder at its longest. */
    static String fill(String text, String longestItem) {
        String filled = text;
        for (Map.Entry<String, String> entry : LONGEST.entrySet()) {
            String value = entry.getKey().equals("item") ? longestItem : entry.getValue();
            filled = filled.replace("{" + entry.getKey() + "}", value);
        }
        return filled;
    }

    /** The names of the well-formed placeholders, sorted. */
    static Set<String> namesOrEmpty(String text) {
        Set<String> names = new TreeSet<>();
        int at = 0;
        while (true) {
            int open = text.indexOf('{', at);
            if (open < 0) {
                return names;
            }
            int close = text.indexOf('}', open);
            if (close < 0) {
                return names;
            }
            String name = text.substring(open + 1, close);
            if (name.matches("[a-z]+")) {
                names.add(name);
            }
            at = close + 1;
        }
    }

    /** The first piece of a broken placeholder, or null if every brace pairs up around a name. */
    static String broken(String text) {
        int at = 0;
        while (at < text.length()) {
            char c = text.charAt(at);
            if (c == '}') {
                return text.substring(Math.max(0, at - 8), at + 1);
            }
            if (c == '{') {
                int close = text.indexOf('}', at);
                int nextOpen = text.indexOf('{', at + 1);
                if (close < 0 || (nextOpen >= 0 && nextOpen < close)
                        || !text.substring(at + 1, close).matches("[a-z]+")) {
                    return text.substring(at, Math.min(text.length(), close < 0 ? at + 9 : close + 1));
                }
                at = close + 1;
                continue;
            }
            at++;
        }
        return null;
    }

    /** "{item}, {price}", or "none". */
    static String braced(Set<String> names) {
        if (names.isEmpty()) {
            return "none";
        }
        StringBuilder text = new StringBuilder();
        for (String name : names) {
            text.append(text.length() == 0 ? "" : ", ").append('{').append(name).append('}');
        }
        return text.toString();
    }
}
