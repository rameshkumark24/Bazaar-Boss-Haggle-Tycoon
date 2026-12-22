package io.github.rameshkumark24.bazaarboss.logic.stock;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
 * Inspecting (PRD F4; Q4): one clue a look, in the item's own order. That clues never lie, and that Inspect's view
 * can't say "fake" before the giveaway is seen, is DR21's: {@code rules/Dr21CluesNeverLieTest}.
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

}
