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
        assertEquals("bought for ₹99,99,999, sold for ₹99,99,999", fills.fill("bought for {paid}, sold for {price}"));
        // Phase 17 adds {rival}: a rival dealer's name, at its longest.
        assertEquals(Arrays.asList("price", "n", "percent", "item", "customer", "condition", "progress", "target",
                "time", "date", "total", "rival", "paid", "choice"), LongestFills.NAMES);
    }

    /** Phase 22: {choice} is a setting's value, the longest name of a voice or a text size. */
    @Test
    void theSettingsChoicePlaceholder_takesTheLongestChoice() {
        Map<String, String> english = new LinkedHashMap<>();
        english.put("ui_choice_size_m", "Medium");
        english.put("ui_choice_size_xl", "Extra large");
        english.put("ui_choices_title", "A line that is not a choice, and longer");
        assertEquals("Extra large. Tap to change.", LongestFills.of(english).fill("{choice}. Tap to change."));
    }

    /** Phase 17: {rival} is the longest rival's name in any voice, never another family's line. */
    @Test
    void theAuctionsRivalPlaceholder_takesTheLongestRivalName() {
        Map<String, String> english = new LinkedHashMap<>();
        english.put("rival_murugan", "Murugan");
        english.put("rival_selvi", "Selvi");
        english.put("ui_rival_leads", "{rival} leads, and this line is longer than any name");
        assertEquals("Murugan leads", LongestFills.of(english).fill("{rival} leads"));
    }

    @Test
    void noItemsFillsItemWithNothing() {
        assertEquals(": you paid", LongestFills.of(Collections.<String, String>emptyMap()).fill("{item}: you paid"));
    }
}
