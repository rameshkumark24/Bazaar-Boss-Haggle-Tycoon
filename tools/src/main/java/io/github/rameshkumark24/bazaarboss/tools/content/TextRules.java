package io.github.rameshkumark24.bazaarboss.tools.content;

import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * The characters of each line: none invisible (IN-2), each one the baked font has (TRD §4.4), and DESIGN §7's
 * punctuation. An invisible character is named by its code point, so a gap pasted in from WhatsApp can be
 * found and deleted; a character the font lacks would draw as a box.
 */
final class TextRules {

    private static final int EM_DASH = 0x2014;
    private static final int EN_DASH = 0x2013;
    /** A hyphen standing for a minus sign: before ₹, a digit or {price}, not inside a word. */
    private static final Pattern HYPHEN_MINUS = Pattern.compile("(^|[\\s(])-(?=[₹0-9{])");
    private static final Pattern HYPHEN_RANGE = Pattern.compile("[0-9]-[0-9]");
    /** What a ₹ becomes when Excel saves in the Windows code page: "?500" (IN-2). */
    private static final Pattern LOST_RUPEE = Pattern.compile("\\?[0-9]");
    /** DESIGN §7: never on a button on its own. */
    private static final Set<String> VAGUE_BUTTONS = new HashSet<>(Arrays.asList("ok", "okay", "submit", "learn more"));

    private TextRules() {
    }

    static void check(List<StringRow> rows, Set<Integer> font, Problems problems) {
        for (StringRow row : rows) {
            for (Voice voice : Voice.values()) {
                String text = row.text(voice);
                if (!text.isEmpty()) {
                    characters(row, voice, text, font, problems);
                    punctuation(row, voice, text, problems);
                }
            }
            if (Families.ENGLISH_ONLY.contains(row.family())
                    && VAGUE_BUTTONS.contains(row.en.toLowerCase(Locale.ROOT).replaceAll("[.\\s]+$", ""))) {
                problems.error(row.where(Voice.ENGLISH), "is “" + row.en + "” on its own. A button starts with a verb"
                        + " that names its action, as “Walk away” does (DESIGN §7).");
            }
        }
    }

    /** DV-1: every character the number formats write is in the font, so a price never draws as boxes. */
    static void checkNumbers(Set<Integer> font, Problems problems) {
        String[] samples = {IndianNumberFormat.rupees(-9_876_543), IndianNumberFormat.rupeesShort(250_000),
            IndianNumberFormat.rupeesShort(-12_000_000), IndianNumberFormat.grouped(1_234_567_890)};
        for (String sample : samples) {
            for (int i = 0; i < sample.length(); ) {
                int c = sample.codePointAt(i);
                if (!font.contains(c)) {
                    problems.error("the baked font", "lacks " + describe(c) + ", which the number formats write, as"
                            + " in “" + sample + "” (DV-1). Add it to FontBaker.TEXT.");
                }
                i += Character.charCount(c);
            }
        }
    }

    private static void characters(StringRow row, Voice voice, String text, Set<Integer> font, Problems problems) {
        int position = 1;
        for (int i = 0; i < text.length(); position++) {
            int c = text.codePointAt(i);
            if (invisible(c)) {
                problems.error(row.where(voice), "has an invisible character, " + describe(c) + ", at character "
                        + position + ". Delete it, and type a plain space if one belongs there (IN-2).");
            } else if (c == EM_DASH) {
                problems.error(row.where(voice), "has an em dash (—). DESIGN §7 uses none: use a full stop or a comma.");
            } else if (!font.contains(c)) {
                problems.error(row.where(voice), "has “" + new String(Character.toChars(c)) + "” (" + describe(c)
                        + "), which the game’s font doesn’t have, so it would draw as a box. Lines are Latin"
                        + " letters only in v1 (F13).");
            }
            i += Character.charCount(c);
        }
    }

    private static void punctuation(StringRow row, Voice voice, String text, Problems problems) {
        String where = row.where(voice);
        if (text.indexOf('"') >= 0) {
            problems.error(where, "has a straight quote (\"). DESIGN §7 uses curly quotes: “ ”.");
        }
        if (text.contains("...")) {
            problems.error(where, "has three dots. DESIGN §7 uses the ellipsis character: …");
        }
        for (int i = text.indexOf(EN_DASH); i >= 0; i = text.indexOf(EN_DASH, i + 1)) {
            if (i == 0 || i == text.length() - 1 || !Character.isDigit(text.charAt(i - 1))
                    || !Character.isDigit(text.charAt(i + 1))) {
                problems.error(where, "has an en dash outside a range. DESIGN §7 keeps it for ranges such as 9–5.");
            }
        }
        if (HYPHEN_MINUS.matcher(text).find()) {
            problems.error(where, "has a hyphen as a minus sign. A negative amount takes the true minus sign, −"
                    + " (DESIGN §7).");
        }
        if (HYPHEN_RANGE.matcher(text).find()) {
            problems.error(where, "has a hyphen in a range. DESIGN §7 uses an en dash: 9–5.");
        }
        if (LOST_RUPEE.matcher(text).find()) {
            problems.error(where, "has a ? in front of a number, where a ₹ goes. The Windows code page has no ₹, so"
                    + " Excel writes ? unless the file is saved as “CSV UTF-8” (IN-2). Most lines use {price} instead.");
        }
        if (text.indexOf('!') >= 0 && !row.spoken()) {
            problems.error(where, "has an exclamation mark, which only a character may use (DESIGN §7). A line a"
                    + " character says has a note starting “Spoken”.");
        }
        if (!text.equals(text.trim())) {
            problems.error(where, "starts or ends with a space.");
        }
        if (text.contains("  ")) {
            problems.error(where, "has two spaces in a row.");
        }
    }

    /** Characters that take space or none, but show nothing: they hide in pasted text (IN-2). */
    static boolean invisible(int c) {
        switch (Character.getType(c)) {
            case Character.CONTROL:
            case Character.FORMAT:
            case Character.LINE_SEPARATOR:
            case Character.PARAGRAPH_SEPARATOR:
            case Character.UNASSIGNED:
            case Character.PRIVATE_USE:
                return true;
            case Character.SPACE_SEPARATOR:
                return c != ' ';
            default:
                return c == 0x034F || c == 0x115F || c == 0x1160 || c == 0x3164 || c == 0xFFA0;
        }
    }

    /** "U+200B ZERO WIDTH SPACE". */
    static String describe(int c) {
        String name = Character.getName(c);
        return String.format(Locale.ROOT, "U+%04X", c) + (name == null ? "" : " " + name);
    }
}
