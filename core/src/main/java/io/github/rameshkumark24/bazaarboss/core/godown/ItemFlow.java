package io.github.rameshkumark24.bazaarboss.core.godown;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenFlow;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.ItemStep;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;

/**
 * Inspect of one of the player's own items (PRD F4, F9 AC4; APP-FLOW row 4; Phase 18), from the godown or from Sort:
 * each "Look closer" finds the next clue, for nothing (Q4), and shows it once it's saved ({@link ScreenFlow}). Which
 * item is open is the UI's, kept here so a rebuilt screen shows it again (LC-2); a restart comes back to the screen
 * under it, with the clues found.
 */
public final class ItemFlow extends ScreenFlow<ItemDisplay> {

    /** The item open, or null. */
    private ItemStep shown;
    /** What the button says once every clue is found: where it goes back to. */
    private String backLineId;
    private Runnable toUnder = () -> { };

    public ItemFlow(Game game) {
        super(game);
    }

    /** How it closes: the app takes the screen away, and the one under it shows again. */
    public void onClose(Runnable action) {
        toUnder = action;
    }

    /** This item, close up. False if it has gone: there's nothing to open. */
    public boolean open(long itemId, String backLineId) {
        shown = game.stock().item(itemId);
        this.backLineId = backLineId;
        return active();
    }

    /** Whether an item is open. */
    public boolean active() {
        return shown != null;
    }

    public ItemStep shown() {
        return shown;
    }

    String backLineId() {
        return backLineId;
    }

    /** A new screen shows the flow as it stands. */
    public void attach(ItemDisplay screen) {
        display = screen;
        if (shown != null) {
            screen.render(shown);
        }
        screen.busy(isBusy(), null);
        screen.saveHealth(game.saveHealth());
    }

    /** "Look closer": the next clue, for nothing. */
    public void look(Object tapped) {
        if (shown == null || isBusy()) {
            return;
        }
        Outcome<ItemStep> outcome = game.stock().inspect(shown.turn(), shown.item().id());
        if (outcome.isOk()) {
            ItemStep step = outcome.view();
            hold(step.turn(), () -> show(step), tapped);
        } else {
            // The screen showed something no longer true: show what is (IN-1), or go back if the item has gone.
            show(game.stock().item(shown.item().id()));
        }
    }

    /** The back arrow, back, and the button once every clue is found. While a look is saving, it waits. */
    public void close() {
        if (shown != null && !isBusy()) {
            shown = null;
            toUnder.run();
        }
    }

    private void show(ItemStep step) {
        if (step == null) {
            close();
            return;
        }
        shown = step;
        if (display != null) {
            display.render(step);
        }
    }
}
