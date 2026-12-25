package io.github.rameshkumark24.bazaarboss.core.godown;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenFlow;
import io.github.rameshkumark24.bazaarboss.core.audio.Cue;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.GodownStep;
import io.github.rameshkumark24.bazaarboss.logic.game.ItemStep;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.stock.GodownView;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItemView;
import java.util.Collections;
import java.util.function.Consumer;
import java.util.function.LongConsumer;

/**
 * The godown screen's side of the game (PRD F9; APP-FLOW row 7; Phase 18): the list through a filter and in an
 * order, which are the UI's and never saved, and what can be done with one item: looked at, put on display or taken
 * off, or scrapped behind one card. Each command goes with the turn last shown (IN-1), and its result shows once
 * it's saved ({@link ScreenFlow}). It outlives its screen, so a rebuilt one shows the same list and card (LC-2).
 */
public final class GodownFlow extends ScreenFlow<GodownDisplay> {

    /** The cards over the list, one at a time. */
    public enum Card {
        /** Which category to show. */
        FILTER,
        /** What to order by. */
        ORDER,
        /** What to do with the item tapped. */
        ITEM,
        /** Whether to scrap it. */
        SCRAP
    }

    /** Null while the godown isn't open. */
    private GodownStep shown;
    /** The category showing, or null for them all. */
    private String category;
    private GodownView.Order order = GodownView.Order.NEWEST;
    private Card card;
    /** The item the card is about. */
    private OwnedItemView chosen;
    private Consumer<StallStep> toStall = step -> { };
    private LongConsumer toInspect = id -> { };

    public GodownFlow(Game game) {
        super(game);
    }

    /** What back does: the stall as it now stands, its display changed perhaps. */
    public void onBackAtStall(Consumer<StallStep> action) {
        toStall = action;
    }

    /** What Inspect does: the item, close up, over the godown. */
    public void onInspect(LongConsumer action) {
        toInspect = action;
    }

    /** Opens on everything held. The order stays as it was last chosen; the filter doesn't, so nothing's hidden. */
    public void begin() {
        category = null;
        card = null;
        chosen = null;
        shown = now();
    }

    /** Whether the godown is open. */
    public boolean active() {
        return shown != null;
    }

    public GodownStep shown() {
        return shown;
    }

    /** A new screen, or this one back on top: the list as it now stands, a fake found out by Inspect said so. */
    public void attach(GodownDisplay screen) {
        display = screen;
        if (shown != null) {
            if (!isBusy()) {
                refresh();
            }
            screen.render(shown, false);
            screen.showCard(card, chosen);
        }
        screen.busy(isBusy(), null);
        screen.saveHealth(game.saveHealth());
    }

    /** The filter's card, or the order's. */
    public void ask(Card which) {
        if (canAct() && (which == Card.FILTER || which == Card.ORDER)) {
            open(which, null);
        }
    }

    /** Only this category, or null for everything (F9 AC1, AC3). */
    public void filterBy(String categoryId) {
        if (canAct()) {
            category = categoryId;
            again(true);
        }
    }

    /** In this order (F9 AC1). */
    public void orderBy(GodownView.Order next) {
        if (canAct()) {
            order = next;
            again(true);
        }
    }

    /** An item's row: what can be done with it (F9 AC4). */
    public void choose(OwnedItemView item) {
        if (canAct()) {
            open(Card.ITEM, item);
        }
    }

    /** The card's safe choice, back's too: nothing changes. */
    public void closeCard() {
        if (canAct() && card != null) {
            open(null, null);
        }
    }

    /** The chosen item, close up. */
    public void inspect() {
        if (canAct() && chosen != null) {
            long id = chosen.id();
            open(null, null);
            toInspect.accept(id);
        }
    }

    /** The chosen item onto the display's first empty slot, or off the display if it's on it. */
    public void moveDisplay() {
        if (!canAct() || chosen == null) {
            return;
        }
        long id = chosen.id();
        boolean off = chosen.onDisplay();
        open(null, null);
        submit(off ? game.stall().takeOffDisplay(shown.turn(), id)
                : game.stall().putOnDisplay(shown.turn(), id, shown.freeSlot()), null, null);
    }

    /** From the item's card to the one that asks: nothing goes for scrap without it (DESIGN §7). */
    public void askScrap() {
        if (canAct() && chosen != null) {
            open(Card.SCRAP, chosen);
        }
    }

    /** The scrap card's Scrap: the item goes, at once and for good. */
    public void scrap(Object tapped) {
        if (canAct() && card == Card.SCRAP) {
            submit(game.stock().scrap(shown.turn(), Collections.singletonList(chosen.id())), tapped, Cue.SCRAP);
        }
    }

    /** The back arrow, and back: the stall. While a step is saving, it waits. */
    public void close() {
        if (canAct()) {
            shown = null;
            toStall.accept(game.stall().current());
        }
    }

    private boolean canAct() {
        return shown != null && !isBusy();
    }

    /** @param done what's heard once it's saved, or null */
    private void submit(Outcome<StallStep> outcome, Object tapped, Cue done) {
        if (outcome.isOk()) {
            hold(outcome.view().turn(), () -> {
                again(false);
                if (done != null) {
                    cue(done);
                }
            }, tapped);
        } else {
            // The screen showed something no longer true: show what is (IN-1). Nothing was committed.
            again(false);
        }
    }

    /** The list as it now stands, with no card over it. */
    private void again(boolean fromTop) {
        card = null;
        chosen = null;
        shown = now();
        if (display != null) {
            display.showCard(null, null);
            display.render(shown, fromTop);
        }
    }

    private void open(Card which, OwnedItemView item) {
        card = which;
        chosen = item;
        if (display != null) {
            display.showCard(card, chosen);
        }
    }

    /** What's shown, read again; a card about an item that has gone goes too. */
    private void refresh() {
        shown = now();
        if (chosen != null) {
            ItemStep item = game.stock().item(chosen.id());
            chosen = item == null ? null : item.item();
            card = item == null ? null : card;
        }
    }

    private GodownStep now() {
        return game.stock().current(category, order);
    }
}
