package io.github.rameshkumark24.bazaarboss.core.text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** The words on screen (decision B): every line has English, and every entry keeps DESIGN §7's rules. */
class StringsTest {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\{([^}]*)}");
    private static final List<String> PLACEHOLDERS = Arrays.asList("price", "n", "item", "percent");

    @Test
    void everyLineTheRulesHandOutHasEnglish() throws IllegalAccessException {
        for (String id : constants(LineId.class)) {
            assertTrue(Strings.all().containsKey(id), "no English for the rules' line " + id);
        }
    }

    @Test
    void everyWordTheUiUsesHasEnglish() throws IllegalAccessException {
        List<String> ids = constants(Strings.class);
        assertFalse(ids.isEmpty());
        for (String id : ids) {
            assertTrue(Strings.all().containsKey(id), "no English for the UI's " + id);
        }
    }

    @Test
    void theWordsKeepDesignSection7() {
        for (Map.Entry<String, String> entry : Strings.all().entrySet()) {
            String id = entry.getKey();
            String text = entry.getValue();
            String where = id + ": \"" + text + "\"";
            assertFalse(text.contains("—"), "an em dash: " + where);
            assertFalse(text.contains("'") || text.contains("\""), "straight quotes, not curly ones: " + where);
            assertFalse(text.contains("..."), "three dots, not an ellipsis: " + where);
            String lower = text.toLowerCase(Locale.ROOT);
            for (String banned : new String[] {"oops", "please", "successfully", "something went wrong"}) {
                // Whole words: "Pleased", the mood, isn't "please".
                assertFalse(Pattern.compile("\\b" + banned + "\\b").matcher(lower).find(),
                        "\"" + banned + "\": " + where);
            }
            if (!Strings.isSpoken(id)) {
                assertFalse(text.contains("!"), "an exclamation mark outside what a character says: " + where);
            }
            assertFalse(text.matches(".*₹\\s*\\d.*"), "a price written in, not a {price}: " + where);
            assertFalse(text.matches(".*-\\d.*"), "a hyphen as a minus sign: " + where);
            Matcher placeholder = PLACEHOLDER.matcher(text);
            while (placeholder.find()) {
                assertTrue(PLACEHOLDERS.contains(placeholder.group(1)), "an unknown placeholder: " + where);
            }
            assertEquals(text.chars().filter(c -> c == '{').count(), text.chars().filter(c -> c == '}').count(),
                    "unbalanced braces: " + where);
        }
    }

    @Test
    void everyLessonSaysItIsOne() {
        for (Map.Entry<String, String> entry : Strings.all().entrySet()) {
            if (entry.getKey().startsWith("lesson_")) {
                assertTrue(entry.getValue().startsWith("Lesson: "), "F2 AC8: " + entry.getKey());
            }
        }
    }

    @Test
    void pricesComeWithTheRupeeAndIndianGrouping() {
        assertEquals("Offer ₹1,25,000", Strings.price(Strings.OFFER, 125_000));
        assertEquals("He’d have taken ₹380.", Strings.price(LineId.VERDICT_BUY_HE, 380));
        assertEquals("3 left", Strings.count(Strings.PATIENCE_LEFT, 3));
    }

    @Test
    void theQuickChipsUseATrueMinusSign() {
        assertEquals("−10%", Strings.quick(-10));
        assertEquals("−25%", Strings.quick(-25));
        assertEquals("+10%", Strings.quick(10));
    }

    @Test
    void aMissingLineIsABug() {
        assertThrows(IllegalStateException.class, () -> Strings.text("no_such_line"));
    }

    /** A class's public static final String constants. */
    private static List<String> constants(Class<?> owner) throws IllegalAccessException {
        List<String> values = new ArrayList<>();
        for (Field field : owner.getFields()) {
            int modifiers = field.getModifiers();
            if (Modifier.isStatic(modifiers) && Modifier.isFinal(modifiers) && field.getType() == String.class) {
                values.add((String) field.get(null));
            }
        }
        return values;
    }
}
