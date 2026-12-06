package io.github.rameshkumark24.bazaarboss.logic.content;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** The longest fills (CL-2): the validator and the text test both fill with these. */
class LongestFillsTest {

    @Test
    void eachPlaceholderTakesItsLongestValue() {
        LongestFills fills = LongestFills.of(Collections.singletonMap("item_lamp", "Lamp"));
        assertEquals("Lamp: ₹99,99,999, 9999 left, −100%, again ₹99,99,999",
                fills.fill("{item}: {price}, {n} left, {percent}%, again {price}"));
    }

    @Test
    void itemIsTheLongestItemNameInAnyVoiceCountedInCharacters() {
        Map<String, String> english = new LinkedHashMap<>();
        english.put("item_lamp", "Brass lamp");
        english.put("ui_walk_away", "A much longer line that isn’t an item");
        Map<String, String> tanglish = Collections.singletonMap("item_pot", "Pithalai kudam");
        assertEquals("Pithalai kudam", LongestFills.of(english, tanglish).item());
        // ₹ is one character, as max_len counts it.
        assertEquals("₹₹₹ abc", LongestFills.of(Collections.singletonMap("item_a", "₹₹₹ abc"),
                Collections.singletonMap("item_b", "abcdef")).item());
    }

    @Test
    void noItemsFillsItemWithNothing() {
        assertEquals(": you paid", LongestFills.of(Collections.<String, String>emptyMap()).fill("{item}: you paid"));
    }
}
