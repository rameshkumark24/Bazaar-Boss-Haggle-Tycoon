package io.github.rameshkumark24.bazaarboss.core.stall;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;

/**
 * The counter's display slots (PRD F6 AC2; DESIGN, "The stall"), two across: an item to take off, one a waiting
 * customer wants, or an empty slot to fill. Split from {@link StallMiddle} in Phase 23a.
 */
final class DisplaySlots extends Table {

    /** Slots across the counter. */
    static final int COLUMNS = 2;

    private final Styles styles;
    private final StallMiddle.Taps taps;

    DisplaySlots(Styles styles, StallMiddle.Taps taps) {
        this.styles = styles;
        this.taps = taps;
    }

    void show(StallStep step) {
        clearChildren();
        boolean somethingToPut = !step.canPutOn().isEmpty();
        int column = 0;
        for (StallStep.Slot slot : step.slots()) {
            // Columns of equal width: a long name wraps inside its tile, never widening the counter.
            add(tile(slot, somethingToPut)).uniformX().growX().fillY().pad(Space.S4);
            if (++column % COLUMNS == 0) {
                row();
            }
        }
    }

    private SlotTile tile(StallStep.Slot slot, boolean somethingToPut) {
        StallStep.Item item = slot.item();
        if (item == null) {
            int at = slot.slot();
            return new SlotTile(styles, Strings.text(UiLine.EMPTY_SLOT),
                    somethingToPut ? Strings.text(UiLine.SLOT_PUT_ON) : "",
                    somethingToPut ? () -> taps.emptySlot(at) : null);
        }
        if (item.spokenFor()) {
            return new SlotTile(styles, Strings.text(item.itemLineId()), Strings.text(UiLine.SLOT_SPOKEN_FOR), null);
        }
        return new SlotTile(styles, Strings.text(item.itemLineId()), Strings.text(UiLine.SLOT_TAKE_OFF),
                () -> taps.displayed(item));
    }
}
