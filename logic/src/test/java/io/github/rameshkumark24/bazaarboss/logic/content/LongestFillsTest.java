package io.github.rameshkumark24.bazaarboss.logic.content;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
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

    /**
     * Phase 12a's lines: who's here, what it's worth and the goal bar. {customer} is the longest customer name,
     * {condition} the longest condition word, and the goal's two amounts are prices.
     */
    @Test
    void theHaggleScreensNewPlaceholders_takeTheirLongestValues() {
        Map<String, String> english = new LinkedHashMap<>();
        english.put("customer_busy_shopper", "Busy shopper");
        english.put("customer_antique_collector", "Antique collector");
        english.put("ui_condition_1", "Poor condition");
        english.put("ui_condition_4", "Very good condition");
        english.put("ui_customers_title", "A line of the ui family, not a condition, and longer");
        LongestFills fills = LongestFills.of(english);
        assertEquals("Antique collector, selling to you", fills.fill("{customer}, selling to you"));
        assertEquals("Very good condition, market price ₹99,99,999", fills.fill("{condition}, market price {price}"));
        assertEquals("Shop: ₹99,99,999 of ₹99,99,999", fills.fill("Shop: {progress} of {target}"));
        assertEquals("Restored your backup from 28 Sep 2099, 12:59 pm.",
                fills.fill("Restored your backup from {time}."));
        assertEquals("Your progress from 28 Sep 2099 is here.", fills.fill("Your progress from {date} is here."));
        assertEquals("Found 9999 of 9999 items", fills.fill("Found {n} of {total} items"));
        assertEquals(Arrays.asList("price", "n", "percent", "item", "customer", "condition", "progress", "target",
                "time", "date", "total"), LongestFills.NAMES);
    }

    @Test
    void noItemsFillsItemWithNothing() {
        assertEquals(": you paid", LongestFills.of(Collections.<String, String>emptyMap()).fill("{item}: you paid"));
    }
}
