package io.github.rameshkumark24.bazaarboss.core.haggle;

import io.github.rameshkumark24.bazaarboss.core.app.ModalQueue;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;

/**
 * The haggle's Pause card, the same over the haggle and over Inspect (APP-FLOW §1.7; LLD §5: one copy since Phase
 * 15a): open while the haggle is paused, and shown again when the save's health changes, as its line says whether
 * the haggle is saved. Resume is the flow's, Settings the app's.
 */
final class PauseCard {

    private final Styles styles;
    private final HaggleFlow flow;
    private final ModalQueue modals;
    private final Runnable onSettings;
    private ModalCard card;

    /** @param onSettings the card's Settings: the app pushes Settings over the screen */
    PauseCard(Styles styles, HaggleFlow flow, ModalQueue modals, Runnable onSettings) {
        this.styles = styles;
        this.flow = flow;
        this.modals = modals;
        this.onSettings = onSettings;
    }

    /** Opens it over this haggle while paused, or closes it once resumed. With no haggle drawn, nothing opens. */
    void show(boolean paused, HaggleView view, boolean saved) {
        if (paused && card == null && view != null) {
            card = Cards.pause(styles, view, saved, flow::resume, onSettings);
            modals.show(card);
        } else if (!paused && card != null) {
            card = null;
            modals.hide();
        }
    }

    /** The save's health changed: an open card shows again, saying whether the haggle is saved now. */
    void saveChanged(HaggleView view, boolean saved) {
        if (card != null) {
            // A commit still running when Pause opened can fail.
            card = Cards.pause(styles, view, saved, flow::resume, onSettings);
            modals.show(card);
        }
    }

    /** It went without a resume: Settings covered the screen, or a result took its place. */
    void gone() {
        card = null;
    }
}
