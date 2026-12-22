package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ClueDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.stock.Clues;
import io.github.rameshkumark24.bazaarboss.logic.stock.InspectView;
import io.github.rameshkumark24.bazaarboss.logic.stock.ItemFactory;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * DR21: clues never lie. Every fake has a clue that gives it away, one of its own item's and not always the first
 * (Q4); a clue says its fake line only when it's the giveaway; and Inspect's view holds only what was found, so it
 * can't say "fake" before the giveaway is seen.
 */
class Dr21CluesNeverLieTest {

    private static final ContentPack PACK = Packs.slice();

    @Test
    void dr21_everyFakeHasAGiveaway_oneOfItsOwnClues_andNotAlwaysTheFirst() {
        for (ItemDef item : PACK.items()) {
            Set<String> giveaways = new HashSet<>();
            for (long seed = 0; seed < 200; seed++) {
                OfferedItem fake = ItemFactory.make(item, true, Rng.seeded(seed));
                assertTrue(fake.fake());
                assertFalse(fake.knownFake(), "a fake isn't known until its giveaway is seen");
                ClueDef giveaway = item.clue(fake.giveawayClueId());
                assertNotNull(giveaway, item.id() + ": " + fake.giveawayClueId() + " is one of its clues");
                giveaways.add(giveaway.id());
            }
            assertEquals(item.clues().size(), giveaways.size(), item.id() + ": each of its clues gives a fake away");
        }
    }

    @Test
    void dr21_cluesNeverLie_aFakesGiveawaySaysItsFakeLine_everyOtherClueItsGenuineOne() {
        ItemDef lamp = PACK.item(Packs.BRASS_LAMP);
        for (ClueDef giveaway : lamp.clues()) {
            for (ClueDef clue : lamp.clues()) {
                String line = Clues.lineFor(clue, giveaway.id());
                assertEquals(clue == giveaway ? clue.fakeLineId() : clue.genuineLineId(), line);
                assertEquals(clue.genuineLineId(), Clues.lineFor(clue, null), "a genuine item's clues are all genuine");
            }
        }
    }

    @Test
    void dr21_inspectsView_showsAFakeOnlyOnceItsGiveawayIsFound() {
        ItemDef lamp = PACK.item(Packs.BRASS_LAMP);
        ClueDef giveaway = lamp.clues().get(1);
        OwnedItem owned = new OwnedItem(7, lamp.id(), 2, giveaway.id(), Collections.<String>emptyList(), 400, 1,
                null, null);
        InspectView none = InspectView.of(lamp, owned, 0);
        assertEquals(2, none.condition());
        assertEquals(0, none.found());
        assertTrue(none.moreToFind());
        assertFalse(none.knownFake());
        for (int i = 0; i < 3; i++) {
            InspectView.Row row = none.rows().get(i);
            assertEquals(lamp.clues().get(i).kind(), row.kind(), "each row's kind shows before it's found");
            assertNull(row.lineId());
            assertFalse(row.found() || row.givesAway());
        }
        Clues.inspect(lamp, owned);
        InspectView first = InspectView.of(lamp, owned, 0);
        assertEquals(lamp.clues().get(0).genuineLineId(), first.rows().get(0).lineId());
        assertFalse(first.knownFake(), "a genuine clue proves nothing");
        Clues.inspect(lamp, owned);
        InspectView second = InspectView.of(lamp, owned, 1);
        assertTrue(second.knownFake());
        assertTrue(owned.knownFake());
        assertTrue(second.rows().get(1).givesAway());
        assertEquals(giveaway.fakeLineId(), second.rows().get(1).lineId());
        assertEquals(1, second.patienceCost());
        assertTrue(second.moreToFind());
        Clues.inspect(lamp, owned);
        assertFalse(InspectView.of(lamp, owned, 0).moreToFind());
    }

    @Test
    void dr21_aGenuineItem_isNeverKnownFake_withEveryClueFound() {
        ItemDef lamp = PACK.item(Packs.BRASS_LAMP);
        OfferedItem offered = new OfferedItem(lamp.id(), 4, null, Collections.<String>emptyList());
        while (Clues.inspect(lamp, offered) != null) {
            assertFalse(InspectView.of(lamp, offered, 1).knownFake());
        }
        for (InspectView.Row row : InspectView.of(lamp, offered, 1).rows()) {
            assertTrue(row.found());
            assertFalse(row.givesAway());
        }
    }
}
