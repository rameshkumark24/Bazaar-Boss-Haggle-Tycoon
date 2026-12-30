package io.github.rameshkumark24.bazaarboss.core.app;

import io.github.rameshkumark24.bazaarboss.core.text.UiLine;

/**
 * What leads where (APP-FLOW §1; out of {@link Screens} since Phase 19a): what each flow opens over the screen it's
 * on, and what comes back when it closes. {@link Screens} makes the screens and holds the stack; a new screen's way
 * in and out is a line here.
 */
final class ScreenLinks {

    private final Flows flows;
    private final Screens screens;

    ScreenLinks(Flows flows, Screens screens) {
        this.flows = flows;
        this.screens = screens;
    }

    /** Connects every flow, once: the flows outlive the screens. */
    void connect() {
        morning();
        trading();
        godown();
        dayEnd();
    }

    /** The morning's auction, and a won lot out of its bag and sorted, all over the stall. */
    private void morning() {
        // Leave, or its result's Continue, brings the stall back (Phase 17).
        flows.stall.onAuction(() -> {
            flows.auction.begin();
            screens.openAuction();
        });
        flows.auction.onBackAtStall(step -> {
            flows.stall.backAtStall(step);
            screens.close();
            if (flows.reveal.begin()) {
                screens.openReveal();
            }
        });
        // A won lot comes out of its bag, then waits to be sorted, then the stall's morning goes on (Phase 18).
        flows.reveal.onAllOut(() -> {
            screens.close();
            if (flows.sort.begin()) {
                screens.openSort();
            }
        });
        flows.sort.onBackAtStall(step -> {
            flows.stall.backAtStall(step);
            screens.close();
        });
        flows.sort.onInspect(id -> inspectOwn(id, UiLine.BACK_TO_LOT));
    }

    /** Serving a customer opens their haggle over the stall; its Continue brings the stall back (F6 AC3). */
    private void trading() {
        flows.stall.onServe(() -> {
            flows.haggle.begin();
            screens.openHaggle();
        });
        flows.haggle.onBackAtStall(step -> {
            // The next customer gets a screen of their own. Left attached, a card that brought a result back after a
            // launch (OwedResultCard) opened a second one under it, and that haggle's end showed it, dead.
            flows.haggle.detach();
            flows.stall.backAtStall(step);
            screens.close();
            endTheDay();
        });
        // Inspect over the haggle; closing it brings the haggle back, which takes the display (Phase 15).
        flows.haggle.onInspect(screens::openInspect, screens::close);
    }

    /** The godown over the stall; back brings the stall, its display as the godown left it. */
    private void godown() {
        flows.stall.onGodown(() -> {
            flows.godown.begin();
            screens.openGodown();
        });
        flows.godown.onInspect(id -> inspectOwn(id, UiLine.BACK_TO_GODOWN));
        flows.godown.onBackAtStall(step -> {
            flows.stall.backAtStall(step);
            screens.close();
        });
        flows.item.onClose(screens::close);
    }

    /** The day's end over the stall, whichever ended it; its Continue brings the stall's evening (Phase 19). */
    private void dayEnd() {
        flows.stall.onKanakku(this::endTheDay);
        flows.kanakku.onBackAtStall(step -> {
            flows.stall.backAtStall(step);
            screens.close();
        });
    }

    /** The kanakku, if the day has just ended. */
    private void endTheDay() {
        if (flows.kanakku.begin()) {
            screens.openKanakku();
        }
    }

    /** One of the player's own items, close up, over the screen it was opened from. */
    private void inspectOwn(long id, String backLineId) {
        if (flows.item.open(id, backLineId)) {
            screens.openItem();
        }
    }
}
