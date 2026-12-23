package io.github.rameshkumark24.bazaarboss.logic.day;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.SpecialDef;

/** Today's special, as the stall shows it (PRD F6 AC1, AC4; DR26): what it is, and whether it can be claimed now. */
public final class SpecialView {

    /** What a tap on it can do. */
    public enum When {
        /** It's here: a tap opens the visitor's haggle, or the lot's auction. */
        NOW,
        /** It comes with the next in-game morning: a lot's auction is the morning's, and nobody visits after dark. */
        IN_THE_MORNING,
        /** The godown is full, and it would be wasted: room first (HE-8). */
        NO_ROOM,
        /** Claimed today, or the phone's date went back a day or two: "back tomorrow". */
        BACK_TOMORROW
    }

    private final When when;
    private final String lineId;
    private final boolean lot;
    private final String artKit;

    private SpecialView(When when, String lineId, boolean lot, String artKit) {
        this.when = when;
        this.lineId = lineId;
        this.lot = lot;
        this.artKit = artKit;
    }

    /** @param open whether today's can still be claimed ({@link Specials#open}) */
    public static SpecialView of(SpecialDef special, boolean open, DayPhase phase, ContentPack pack,
            boolean godownFull) {
        String artKit = special.lot() ? null : pack.item(special.bringsItemId()).artKit();
        When when = !open ? When.BACK_TOMORROW : !comes(special, phase) ? When.IN_THE_MORNING
                : godownFull ? When.NO_ROOM : When.NOW;
        return new SpecialView(when, special.lineId(), special.lot(), artKit);
    }

    /** A lot goes under the hammer in the morning; a visitor comes then too, or while the stall trades. */
    private static boolean comes(SpecialDef special, DayPhase phase) {
        return phase == DayPhase.MORNING || (phase == DayPhase.TRADING && !special.lot());
    }

    public When when() {
        return when;
    }

    public boolean canClaim() {
        return when == When.NOW;
    }

    /** "A toy shop is closing. Its lot is all toys.", as a line ID. */
    public String lineId() {
        return lineId;
    }

    /** Whether it's a lot, at its own auction; otherwise a visitor with something to sell. */
    public boolean lot() {
        return lot;
    }

    /** How what the visitor sells is drawn, {@code shape:material}; null for a lot. */
    public String artKit() {
        return artKit;
    }
}
