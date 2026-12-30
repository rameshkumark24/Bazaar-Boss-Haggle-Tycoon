package io.github.rameshkumark24.bazaarboss.logic.haggle;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;

import org.junit.jupiter.api.Test;

/** Which deals can be shared (PRD F12; the owner, 2026-12-23): only a sale at a profit is a win to show. */
class DealResultTest {

    private static final ContentPack PACK = Packs.slice();

    @Test
    void onlyASaleAtAProfitCanBeShared() {
        assertTrue(sold(200, 1_800).shareable());
        assertTrue(sold(200, 201).shareable(), "a rupee of profit is a profit");
        assertFalse(sold(200, 200).shareable(), "a break-even isn't");
        assertFalse(sold(900, 400).shareable(), "nor a loss");
        assertFalse(result(Direction.SELLS, 200, 200, null).shareable(), "a purchase has no sold price yet");
    }

    private static DealResult sold(long cost, long price) {
        return result(Direction.BUYS, cost, price, price - cost);
    }

    private static DealResult result(Direction direction, long cost, long price, Long profit) {
        DealRecord deal = new DealRecord(1, 1, Packs.BRASS_LAMP, direction, price, cost, profit, 0, null, price, 700,
                false, false, 0, 1);
        // They trade both ways, as this helper does.
        CustomerTypeDef type = PACK.customerType("shrewd_trader");
        return DealResult.of(deal, PACK.item(Packs.BRASS_LAMP), type, PACK.personality(type.personalityId()), 0);
    }
}
