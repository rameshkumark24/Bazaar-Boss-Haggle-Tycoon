package io.github.rameshkumark24.bazaarboss.logic.haggle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import org.junit.jupiter.api.Test;

/**
 * PRD F1: the first seller's price always fits within the starting cash. Since Phase 15 a new game's first seller,
 * the walk-in seller, always brings the pack's first item, the brass lamp, genuine: with 40 items, a rare one could
 * ask more than the starting cash, and a fake would make the first haggle about fakes, not haggling.
 */
class FirstSellerFitsTheCashTest {

    @Test
    void aNewGamesFirstSeller_bringsTheGenuineLamp_andFitsTheStartingCash() {
        ContentPack pack = Saves.pack();
        long cash = pack.tuning().startingCash();
        // Over 1,000 seeds: each draws the lamp's condition and DR6's spread (LLD §7.1).
        for (long seed = 0; seed < 1_000; seed++) {
            RecordingSink sink = new RecordingSink();
            Saves.newGame(seed, sink);
            Visit first = Play.haggling(sink);
            String where = "seed " + seed;
            assertEquals(Packs.WALK_IN_SELLER, first.customerTypeId(), where);
            assertEquals(Packs.BRASS_LAMP, first.brings().itemDefId(), where);
            assertEquals(pack.items().get(0).id(), first.brings().itemDefId(), where + ": the pack's first item");
            assertFalse(first.brings().fake(), where + ": genuine");
            assertTrue(first.openingPrice() <= cash,
                    where + ": asks ₹" + first.openingPrice() + " against ₹" + cash);
        }
    }
}
