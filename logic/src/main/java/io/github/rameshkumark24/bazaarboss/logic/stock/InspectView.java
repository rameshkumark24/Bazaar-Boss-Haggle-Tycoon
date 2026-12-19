package io.github.rameshkumark24.bazaarboss.logic.stock;

import io.github.rameshkumark24.bazaarboss.logic.content.ClueDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What Inspect shows of an item (PRD F4 AC1; TRD §5.2): its condition, and each of its clues in the item's order,
 * in words once found and "not checked yet" until then. It holds only what the player has found, so no screen can
 * say "fake" before its giveaway is seen (F4: never without an inspection): the type is the rule, as the haggle
 * view's is for the walk-away price (DR7).
 */
public final class InspectView {

    /** One of the item's clues: its kind always, its line once it's found. */
    public static final class Row {
        private final ClueDef.Kind kind;
        private final String lineId;
        private final boolean givesAway;

        Row(ClueDef.Kind kind, String lineId, boolean givesAway) {
            this.kind = kind;
            this.lineId = lineId;
            this.givesAway = givesAway;
        }

        /** Weight, marks or wear: shown before the clue is found, so the player sees what's left to check. */
        public ClueDef.Kind kind() {
            return kind;
        }

        /** The kind's id, "weight", "marks" or "wear", which a screen names in words (outside logic, LLD §2.3). */
        public String kindId() {
            return kind.id();
        }

        public boolean found() {
            return lineId != null;
        }

        /** The line the found clue says (English in every voice, F13), or null until it's found. */
        public String lineId() {
            return lineId;
        }

        /** Whether this found clue proves the item a fake (DR21). False until it's found. */
        public boolean givesAway() {
            return givesAway;
        }
    }

    private final String itemDefId;
    private final String itemLineId;
    private final String artKit;
    private final int condition;
    private final List<Row> rows;
    private final boolean knownFake;
    private final int patienceCost;

    private InspectView(ItemDef item, int condition, List<Row> rows, boolean knownFake, int patienceCost) {
        this.itemDefId = item.id();
        this.itemLineId = item.nameLineId();
        this.artKit = item.artKit();
        this.condition = condition;
        this.rows = Collections.unmodifiableList(rows);
        this.knownFake = knownFake;
        this.patienceCost = patienceCost;
    }

    /**
     * Inspect's view of this item, from the clues seen so far.
     *
     * @param giveawayClueId the fake's giveaway, or null: genuine. It shows only once that clue is found
     * @param patienceCost what the next look costs the customer: 1 mid-haggle (Q4), 0 in the godown
     */
    public static InspectView of(ItemDef item, int condition, String giveawayClueId, List<String> cluesSeen,
            int patienceCost) {
        List<Row> rows = new ArrayList<>();
        boolean knownFake = false;
        for (ClueDef clue : item.clues()) {
            if (cluesSeen.contains(clue.id())) {
                boolean givesAway = clue.id().equals(giveawayClueId);
                knownFake |= givesAway;
                rows.add(new Row(clue.kind(), Clues.lineFor(clue, giveawayClueId), givesAway));
            } else {
                rows.add(new Row(clue.kind(), null, false));
            }
        }
        return new InspectView(item, condition, rows, knownFake, patienceCost);
    }

    /** A seller's item, mid-haggle. */
    public static InspectView of(ItemDef item, OfferedItem offered, int patienceCost) {
        return of(item, offered.condition(), offered.giveawayClueId(), offered.cluesSeen(), patienceCost);
    }

    /** The player's own item. */
    public static InspectView of(ItemDef item, OwnedItem owned, int patienceCost) {
        return of(item, owned.condition(), owned.giveawayClueId(), owned.cluesSeen(), patienceCost);
    }

    public String itemDefId() {
        return itemDefId;
    }

    public String itemLineId() {
        return itemLineId;
    }

    /** How the item is drawn, {@code shape:material} (DESIGN §2.7, 14). */
    public String artKit() {
        return artKit;
    }

    /** 1 to 5, which the screen names in words, as the haggle does (F4 AC1). */
    public int condition() {
        return condition;
    }

    /** The item's clues, in its own order, which is the order "Look closer" finds them. */
    public List<Row> rows() {
        return rows;
    }

    /** How many are found. */
    public int found() {
        int found = 0;
        for (Row row : rows) {
            if (row.found()) {
                found++;
            }
        }
        return found;
    }

    /** Whether "Look closer" has a clue left to find. */
    public boolean moreToFind() {
        return found() < rows.size();
    }

    /** Whether a found clue proves it a fake. Never true before the giveaway is found (F4). */
    public boolean knownFake() {
        return knownFake;
    }

    /** What "Look closer" costs the customer, in points of patience: 1 mid-haggle (Q4), 0 in the godown. */
    public int patienceCost() {
        return patienceCost;
    }
}
