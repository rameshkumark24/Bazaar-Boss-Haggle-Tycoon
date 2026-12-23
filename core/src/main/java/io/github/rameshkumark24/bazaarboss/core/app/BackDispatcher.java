package io.github.rameshkumark24.bazaarboss.core.app;

import java.util.EnumMap;
import java.util.Map;

/**
 * What back does, on every screen (APP-FLOW §1.7; LLD §1.2): one table, here and nowhere else. The rule: back
 * never does anything irreversible, and never quits by accident. It takes the safe choice.
 * <ul>
 *   <li><b>Any card:</b> its own safe choice: Continue on a result, Resume on Pause, Close on a page's
 *       address. The card says which ({@code ModalCard.onBack}).</li>
 *   <li><b>Stall:</b> "Leave the game?", Stay · Leave game; back on it is Stay (F15 AC6; Phase 14).</li>
 *   <li><b>Haggle:</b> Pause, never a walk-away (PRD §7.7, F15 AC6). While a step is saving, back waits, like
 *       any tap.</li>
 *   <li><b>Inspect:</b> back to the haggle (Phase 15). While a look is saving, back waits, like any tap.</li>
 *   <li><b>Auction:</b> while it runs, "Leave the auction?", the auction paused under it; on its result, Continue
 *       (DR18; Phase 17). While a bid is saving, back waits, like any tap.</li>
 *   <li><b>Reveal:</b> every item left comes out at once: "hurry", never a decision (F5 AC10; Phase 18).</li>
 *   <li><b>Sort:</b> keeps everything, and goes back to the stall; on its card, Cancel (Phase 18).</li>
 *   <li><b>Godown:</b> back to the stall; on one of its cards, Close or Cancel (Phase 18).</li>
 *   <li><b>Inspect of the player's own item:</b> back to where it was opened (Phase 18).</li>
 *   <li><b>Kanakku:</b> Continue, to the stall's evening: the day stays finished, and an upgrade not taken waits
 *       for the next one (PRD §7.7; Phase 19). On the tier-up card, its Continue.</li>
 *   <li><b>Settings:</b> one level up: back to the screen it was opened from, still paused. Credits, over Settings,
 *       the same (Phase 22).</li>
 *   <li><b>The voice picker:</b> leaves the app, with no question: there's no game yet, so nothing is lost
 *       (Phase 22).</li>
 *   <li><b>The newer-save block:</b> its card's own safe choice: the block leaves the app, as nothing else is
 *       possible until an update; a card with an address on it comes back to the block (Phase 13).</li>
 * </ul>
 * The devtools' overlays close first (BazaarBossGame); they aren't screens.
 */
public final class BackDispatcher {

    /** What's over the top screen: a card, whose own safe choice back takes. */
    public interface Cards {
        boolean isShowing();

        void back();
    }

    private final ScreenRouter router;
    private final Cards cards;
    private final Map<ScreenRouter.Kind, Runnable> rows = new EnumMap<>(ScreenRouter.Kind.class);

    /**
     * @param askLeave the stall's row: "Leave the game?"
     * @param pauseHaggle the haggle's row: pause it, unless a step is saving
     * @param closeInspect Inspect's row: back to the haggle, unless a look is saving
     * @param leaveApp the newer-save block's row: its card's safe choice, which leaves the app from the block
     */
    public BackDispatcher(ScreenRouter router, Cards cards, Runnable askLeave, Runnable pauseHaggle,
            Runnable closeInspect, Runnable leaveApp) {
        this.router = router;
        this.cards = cards;
        rows.put(ScreenRouter.Kind.STALL, askLeave);
        rows.put(ScreenRouter.Kind.HAGGLE, pauseHaggle);
        rows.put(ScreenRouter.Kind.INSPECT, closeInspect);
        rows.put(ScreenRouter.Kind.SETTINGS, router::pop);
        rows.put(ScreenRouter.Kind.CREDITS, router::pop);
        rows.put(ScreenRouter.Kind.NEWER_SAVE, leaveApp);
    }

    /** A row for a screen that came after this table's first ones: the auction's (Phase 17). */
    public BackDispatcher row(ScreenRouter.Kind kind, Runnable action) {
        rows.put(kind, action);
        return this;
    }

    public void back() {
        if (cards.isShowing()) {
            cards.back();
        } else if (!router.isEmpty()) {
            rows.get(router.top().kind()).run();
        }
    }
}
