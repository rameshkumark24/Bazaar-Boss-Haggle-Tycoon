package io.github.rameshkumark24.bazaarboss.core.haggle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.GoalBar;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * What the haggle screen says after G1 (Phase 12a; DESIGN §2.7, "The haggle screen after G1"): who's here, what
 * the item is worth, and the goal. Each is a line a first-time player reads to know what's going on.
 */
class HaggleWordsTest {

    @BeforeEach
    void english() {
        Content.useVoice(Voice.ENGLISH);
    }

    @Test
    void whosHere_namesTheCustomerAndWhichWayTheDealGoes_fromTheirSide() {
        assertEquals("Shrewd trader, selling to you", HaggleMiddle.whoLine(true, "customer_shrewd_trader"));
        assertEquals("Busy shopper, buying from you", HaggleMiddle.whoLine(false, "customer_busy_shopper"));
    }

    @Test
    void whatItsWorth_isItsConditionAndMarketPrice() {
        assertEquals("Good condition, market price ₹560", HaggleMiddle.worthLine(3, 560));
        assertEquals("Like new, market price ₹1,25,000", HaggleMiddle.worthLine(5, 125_000));
    }

    @Test
    void everyCondition_hasItsWords_worstToBest() {
        String[] words = {"Poor condition", "Fair condition", "Good condition", "Very good condition", "Like new"};
        for (int condition = 1; condition <= Strings.CONDITIONS; condition++) {
            assertEquals(words[condition - 1], Strings.condition(condition));
        }
        assertThrows(IllegalArgumentException.class, () -> Strings.condition(0));
        assertThrows(IllegalArgumentException.class, () -> Strings.condition(Strings.CONDITIONS + 1));
    }

    /** PRD F7: the bar's words carry its numbers, with ₹ and Indian grouping. */
    @Test
    void theGoalBar_saysHowFarAndHowFar() {
        assertEquals("Shop: ₹5,000 of ₹25,000", GoalBar.words(5_000, 25_000));
        assertEquals("Shop: ₹1,25,000 of ₹1,25,000", GoalBar.words(125_000, 125_000));
    }
}
