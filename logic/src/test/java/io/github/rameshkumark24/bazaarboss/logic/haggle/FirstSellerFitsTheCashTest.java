package io.github.rameshkumark24.bazaarboss.logic.haggle;

import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.PACK;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.STEPS;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import org.junit.jupiter.api.Test;

/**
 * PRD F1: the first seller's price always fits within the starting cash. A new game's first customer is the walk-in
 * seller, with any item of the pack (Phase 12a brought more than the lamp), so every item is checked.
 */
class FirstSellerFitsTheCashTest {

    @Test
    void theWalkInSellersFirstPrice_fitsTheStartingCash_forEveryItem() {
        Tuning tuning = PACK.tuning();
        CustomerTypeDef walkIn = PACK.customerType(Packs.WALK_IN_SELLER);
        int reputation = tuning.reputation().start();
        // Every item, over 1,000 seeds: each draws a condition and DR6's spread (LLD §7.1).
        for (ItemDef item : PACK.items()) {
            for (long seed = 0; seed < 1_000; seed++) {
                Visit visit = VisitFactory.walkInSeller(1, walkIn, PACK.personality(walkIn.personalityId()), item,
                        tuning, STEPS, Rng.seeded(seed), reputation);
                assertTrue(visit.openingPrice() <= tuning.startingCash(), item.id() + ", seed " + seed + ": asks ₹"
                        + visit.openingPrice() + " against ₹" + tuning.startingCash());
            }
        }
    }
}
