package io.github.rameshkumark24.bazaarboss.logic.stock;

import io.github.rameshkumark24.bazaarboss.logic.content.ClueDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.List;

/**
 * Inspecting (PRD F4; Q4, decided 2026-12-15; LLD §2.4): each Inspect finds one clue, the next of the item's in
 * its own order. Clues never lie (DR21): a found clue says its genuine line, unless it's a fake's giveaway, which
 * says its fake line. What it costs is the caller's: a point of the customer's patience mid-haggle
 * ({@code HaggleRules.inspected}), nothing in the godown (Phase 18).
 */
public final class Clues {

    private Clues() {
    }

    /** The next clue to find: the first of the item's not seen yet, or null when every one is found. */
    public static ClueDef next(ItemDef item, List<String> seen) {
        for (ClueDef clue : item.clues()) {
            if (!seen.contains(clue.id())) {
                return clue;
            }
        }
        return null;
    }

    /** What a found clue says: its fake line if it's this item's giveaway, otherwise its genuine line. */
    public static String lineFor(ClueDef clue, String giveawayClueId) {
        return clue.id().equals(giveawayClueId) ? clue.fakeLineId() : clue.genuineLineId();
    }

    /** A seller's item is inspected: its next clue is found. Null, changing nothing, when every one is. */
    public static ClueDef inspect(ItemDef item, OfferedItem offered) {
        Check.arg(item.id().equals(offered.itemDefId()), "the item's own kind");
        ClueDef clue = next(item, offered.cluesSeen());
        if (clue != null) {
            offered.see(clue.id());
        }
        return clue;
    }

    /** The player's own item is inspected: its next clue is found. Null, changing nothing, when every one is. */
    public static ClueDef inspect(ItemDef item, OwnedItem owned) {
        Check.arg(item.id().equals(owned.itemDefId()), "the item's own kind");
        ClueDef clue = next(item, owned.cluesSeen());
        if (clue != null) {
            owned.see(clue.id());
        }
        return clue;
    }
}
