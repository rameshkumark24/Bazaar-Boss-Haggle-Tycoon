package io.github.rameshkumark24.bazaarboss.logic.stock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ClueDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import java.util.Collections;
import org.junit.jupiter.api.Test;

/**
 * Inspecting (PRD F4; Q4; DR21): one clue a look, in the item's own order; clues never lie; and Inspect's view
 * holds only what was found, so it can't say "fake" before the giveaway is seen.
 */
class CluesTest {

    private static final ContentPack PACK = Packs.slice();

    @Test
    void eachLook_findsTheNextClueInTheItemsOrder_untilNoneAreLeft() {
        ItemDef lamp = PACK.item(Packs.BRASS_LAMP);
        assertEquals(3, lamp.clues().size(), "the lamp has a clue of each kind");
        OfferedItem offered = new OfferedItem(lamp.id(), 3, null, Collections.<String>emptyList());
        for (ClueDef clue : lamp.clues()) {
            assertSame(clue, Clues.next(lamp, offered.cluesSeen()));
            assertSame(clue, Clues.inspect(lamp, offered));
            assertTrue(offered.cluesSeen().contains(clue.id()));
        }
        assertNull(Clues.inspect(lamp, offered), "nothing left to find");
        assertEquals(3, offered.cluesSeen().size(), "and nothing changed");
    }

    @Test
    void cluesNeverLie_aFakesGiveawaySaysItsFakeLine_everyOtherClueItsGenuineOne() {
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
    void inspectsView_showsAFakeOnlyOnceItsGiveawayIsFound() {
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
    void aGenuineItem_isNeverKnownFake_withEveryClueFound() {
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
