package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * One thing an Inspect can show about an item: its weight, its marks or its wear (PRD F4; TRD §4.4). It reads
 * one way on a genuine item and another on a fake, and both are true: clues never lie (DR21). Items of one
 * material share their clues, so content keeps one pool and each item names 2–3 of them (Phase 15). The lines
 * describe what the player sees, not what a character says, so they're English in every voice, like the
 * item's name (F13).
 */
public final class ClueDef {

    /** What a clue is about. An item has at most one clue of each kind. */
    public enum Kind {
        WEIGHT("weight"),
        MARKS("marks"),
        WEAR("wear");

        private final String id;

        Kind(String id) {
            this.id = id;
        }

        /** As content writes it. */
        public String id() {
            return id;
        }

        /** The kind with this id, or null if there's none. */
        public static Kind fromId(String id) {
            for (Kind kind : values()) {
                if (kind.id.equals(id)) {
                    return kind;
                }
            }
            return null;
        }
    }

    private final String id;
    private final Kind kind;
    private final String genuineLineId;
    private final String fakeLineId;

    public ClueDef(String id, Kind kind, String genuineLineId, String fakeLineId) {
        Check.arg(ContentPack.isValidId(id), "a content id is lowercase, 2–40 characters: " + id);
        Check.arg(kind != null, id + ": a clue is about its weight, marks or wear");
        Check.arg(genuineLineId != null && !genuineLineId.isEmpty(), id + ": a clue says how a genuine item looks");
        Check.arg(fakeLineId != null && !fakeLineId.isEmpty() && !fakeLineId.equals(genuineLineId),
                id + ": a clue says how a fake looks, in a line of its own");
        this.id = id;
        this.kind = kind;
        this.genuineLineId = genuineLineId;
        this.fakeLineId = fakeLineId;
    }

    public String id() {
        return id;
    }

    public Kind kind() {
        return kind;
    }

    /** What the clue shows on a genuine item, or on a fake whose giveaway is another clue. */
    public String genuineLineId() {
        return genuineLineId;
    }

    /** What the clue shows on a fake whose giveaway it is: proof that it's fake (DR21). */
    public String fakeLineId() {
        return fakeLineId;
    }
}
