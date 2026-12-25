package io.github.rameshkumark24.bazaarboss.core.auction;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenFlow;
import io.github.rameshkumark24.bazaarboss.core.audio.Cue;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.RevealStep;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItemView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Sort's side of the game (PRD F5 AC6, AC10; APP-FLOW row 6b; Phase 18): every item starts as Keep; a tap marks one
 * for scrap, or takes the mark off; what's marked goes only through one card that lists it, and back keeps
 * everything. The marks are the screen's own, never saved: after a restart every item is on Keep again. For its
 * first moment it takes no tap and no back, so the Reveal's last fast one lands on nothing (IN-5). It outlives its
 * screen, so a rebuilt one shows exactly this (LC-2).
 */
public final class SortFlow extends ScreenFlow<SortDisplay> {

    /** Null when no lot waits to be sorted. */
    private RevealStep shown;
    private final Set<Long> marked = new LinkedHashSet<>();
    /** The scrap card is up. */
    private boolean asking;
    /** Seconds since Sort opened, until it takes taps. */
    private float open;
    private Consumer<StallStep> backAtStall = step -> { };
    private Consumer<Long> toInspect = id -> { };

    /** A game with a lot out of its bag and not yet sorted shows it (F5, "when it fails"). */
    public SortFlow(Game game) {
        super(game);
        begin();
    }

    /** Where the decision takes the player: the app shows the stall with this step and takes Sort away. */
    public void onBackAtStall(Consumer<StallStep> action) {
        backAtStall = action;
    }

    /** What a row's Inspect does: the app opens the item, close up, over Sort (APP-FLOW §2.2, 5). */
    public void onInspect(Consumer<Long> action) {
        toInspect = action;
    }

    /** Takes up the game's lot, if it's out of its bag and waits to be sorted: every item on Keep. */
    public boolean begin() {
        RevealStep now = game.reveal().current();
        shown = now != null && now.allOut() ? now : null;
        marked.clear();
        asking = false;
        open = 0;
        return active();
    }

    /** Whether Sort shows. */
    public boolean active() {
        return shown != null;
    }

    public RevealStep shown() {
        return shown;
    }

    /** A new screen shows the flow as it stands; back from Inspect, what a look found shows too. */
    public void attach(SortDisplay screen) {
        display = screen;
        if (shown != null && !isBusy()) {
            shown = game.reveal().current();
        }
        if (shown != null) {
            screen.render(shown, markedIds());
            screen.askScrap(asking);
        }
        screen.busy(isBusy(), null);
        screen.saveHealth(game.saveHealth());
    }

    /** One frame: until Sort has been open a moment, it takes no tap (IN-5). */
    public void frame(float seconds) {
        if (!settled()) {
            open += seconds;
        }
    }

    /** Whether it takes taps yet. */
    public boolean settled() {
        return open >= Motion.SORT_DEAF;
    }

    /** A tap on an item: marked for scrap, or back on Keep. Nothing goes yet. */
    public void toggle(long itemId) {
        if (!canAct() || asking) {
            return;
        }
        if (!marked.remove(itemId)) {
            marked.add(itemId);
        }
        show();
    }

    /** A row's Inspect: free, for the player's own item (F4; Q4). */
    public void inspect(long itemId) {
        if (canAct() && !asking) {
            toInspect.accept(itemId);
        }
    }

    /** The panel's Scrap: the card lists what's marked, with the total. With nothing marked there's nothing to ask. */
    public void askScrap() {
        if (canAct() && !asking && !marked.isEmpty()) {
            asking = true;
            if (display != null) {
                display.askScrap(true);
            }
        }
    }

    /** Cancel, and back on the card: nothing goes, and the marks stay. */
    public void cancelScrap() {
        if (asking && !isBusy()) {
            asking = false;
            if (display != null) {
                display.askScrap(false);
            }
        }
    }

    /** The card's Scrap items: they're sold at once, and the rest are kept (F5 AC6). */
    public void scrap(Object tapped) {
        if (canAct() && asking) {
            decide(new ArrayList<>(marked), tapped);
        }
    }

    /** Keep all, and back on Sort: everything is kept, whatever was marked (F5 AC10). */
    public void keepAll(Object tapped) {
        if (canAct() && !asking) {
            decide(Collections.<Long>emptyList(), tapped);
        }
    }

    /** Which items are marked. */
    Set<Long> markedIds() {
        return Collections.unmodifiableSet(marked);
    }

    /** The items marked, in the lot's order: what the card lists. */
    List<OwnedItemView> markedItems() {
        List<OwnedItemView> items = new ArrayList<>();
        for (OwnedItemView item : shown.items()) {
            if (marked.contains(item.id())) {
                items.add(item);
            }
        }
        return items;
    }

    private void decide(List<Long> scrapIds, Object tapped) {
        Outcome<StallStep> outcome = game.reveal().sort(shown.turn(), scrapIds);
        if (outcome.isOk()) {
            StallStep step = outcome.view();
            hold(step.turn(), () -> {
                toStall(step);
                if (!scrapIds.isEmpty()) {
                    cue(Cue.SCRAP);
                }
            }, tapped);
        } else if (game.reveal().current() == null) {
            // The screen showed something no longer true: show what is (IN-1). Nothing was committed.
            toStall(game.stall().current());
        } else {
            shown = game.reveal().current();
            cancelScrap();
            show();
        }
    }

    private boolean canAct() {
        return shown != null && settled() && !isBusy();
    }

    private void show() {
        if (display != null) {
            display.render(shown, markedIds());
        }
    }

    private void toStall(StallStep step) {
        shown = null;
        marked.clear();
        asking = false;
        backAtStall.accept(step);
    }
}
