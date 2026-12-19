package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.stock.Clues;
import io.github.rameshkumark24.bazaarboss.logic.stock.ItemFactory;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import org.junit.jupiter.api.Test;

/**
 * DR20: fake or genuine is decided when an item is created, and never changes. {@code stock.ItemFactory} draws it,
 * and with it a fake's giveaway clue; nothing after that moves it. Over the real pack's 40 items.
 */
class Dr20FakeOrGenuineFixedAtCreationTest {

    private static final ContentPack PACK = Packs.slice();

    @Test
    void dr20_theSameDrawsMakeTheSameItem_fakeOrGenuineIsFixedWhenItsMade() {
        for (ItemDef item : PACK.items()) {
            for (long seed = 0; seed < 50; seed++) {
                OfferedItem once = ItemFactory.make(item, false, Rng.seeded(seed));
                OfferedItem again = ItemFactory.make(item, false, Rng.seeded(seed));
                assertEquals(once.itemDefId(), again.itemDefId());
                assertEquals(once.condition(), again.condition());
                assertEquals(once.giveawayClueId(), again.giveawayClueId(), item.id() + ", seed " + seed);
                assertTrue(once.cluesSeen().isEmpty(), "nothing is seen before an Inspect");
                assertTrue(once.condition() >= item.conditionMin() && once.condition() <= item.conditionMax());
            }
        }
    }

    /** It never changes: not as its clues are found, and not when the player buys it. */
    @Test
    void dr20_itNeverChanges_asItsCluesAreFound_orWhenItsBought() {
        for (ItemDef item : PACK.items()) {
            for (boolean alwaysFake : new boolean[] {false, true}) {
                for (long seed = 0; seed < 20; seed++) {
                    OfferedItem offered = ItemFactory.make(item, alwaysFake, Rng.seeded(seed));
                    String giveaway = offered.giveawayClueId();
                    boolean fake = offered.fake();
                    while (Clues.inspect(item, offered) != null) {
                        assertEquals(giveaway, offered.giveawayClueId(), item.id() + ", seed " + seed);
                        assertEquals(fake, offered.fake());
                    }
                    OwnedItem owned = OwnedItem.bought(1, offered, 100, 1);
                    assertEquals(giveaway, owned.giveawayClueId(), item.id() + ": buying it keeps what it is");
                    assertEquals(fake, owned.fake());
                    assertEquals(offered.cluesSeen(), owned.cluesSeen(), "and what was found on it");
                }
            }
        }
    }
}
