package io.github.rameshkumark24.bazaarboss.core.text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The words on screen, from the built tables (LLD §5). The validator holds the CSV to DESIGN §7 and the
 * voices (tools' content tests); this holds the screen's side: every ID the UI asks for has its row, and a
 * voice falls back to English.
 */
class StringsTest {

    @BeforeEach
    void english() {
        Content.useVoice(Voice.ENGLISH);
    }

    @Test
    void everyWordTheUiUsesHasItsRowOrItsPair() throws IllegalAccessException {
        Map<String, String> english = Content.table(Voice.ENGLISH);
        List<String> ids = constants(Strings.class);
        assertFalse(ids.isEmpty());
        for (String id : ids) {
            boolean pair = english.containsKey(id + ".m") && english.containsKey(id + ".f");
            assertTrue(english.containsKey(id) || pair, "strings.csv has no " + id + ", nor its .m and .f pair");
        }
    }

    @Test
    void aVoiceSpeaksItsOwnLinesAndEnglishFillsTheRest() {
        Content.useVoice(Voice.HINGLISH);
        assertEquals(Voice.HINGLISH, Strings.voice());
        assertEquals("Woh ₹380 mein de deta.", Strings.price(LineId.VERDICT_BUY + ".m", 380));
        assertEquals("Woh ₹380 mein de deti.", Strings.price(LineId.VERDICT_BUY + ".f", 380));
        // The game's own words are English in every voice (F13).
        assertEquals("Walk away", Strings.text(Strings.WALK_AWAY));
        Content.useVoice(Voice.TANGLISH);
        assertEquals("₹380-ku kuduthiruppaanga.", Strings.price(LineId.VERDICT_BUY + ".f", 380));
    }

    @Test
    void aLineTheVoiceLacksIsTheEnglishOne() {
        Map<String, String> tanglish = Collections.singletonMap("mood_firm.m", "Uruthi");
        Strings.use(Voice.TANGLISH, Content.table(Voice.ENGLISH), tanglish);
        assertEquals("Uruthi", Strings.text("mood_firm.m"));
        assertEquals("Firm", Strings.text("mood_firm.f"));
    }

    @Test
    void everyLessonSaysItIsOneInEveryVoice() {
        for (Voice voice : Voice.values()) {
            for (Map.Entry<String, String> entry : Content.table(voice).entrySet()) {
                if (entry.getKey().startsWith("lesson_")) {
                    assertTrue(entry.getValue().startsWith("Lesson: "), "F2 AC8: " + entry.getKey() + " in " + voice.id());
                }
            }
        }
    }

    @Test
    void pricesComeWithTheRupeeAndIndianGrouping() {
        assertEquals("Offer ₹1,25,000", Strings.price(Strings.OFFER, 125_000));
        assertEquals("He’d have taken ₹380.", Strings.price(LineId.VERDICT_BUY + ".m", 380));
        assertEquals("She’d have taken ₹380.", Strings.price(LineId.VERDICT_BUY + ".f", 380));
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
        // A line about the customer is asked for as the customer's row, never bare.
        assertThrows(IllegalStateException.class, () -> Strings.text(LineId.VERDICT_BUY));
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
