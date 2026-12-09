package io.github.rameshkumark24.bazaarboss.core.app;

import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalLayer;
import java.util.ArrayDeque;

/**
 * The cards over the top screen (LLD §1.2; from Phase 7): one at a time, on one layer above every screen. A
 * screen's own card (its Pause, its result) replaces the one up; a card offered while another is up waits its
 * turn. When a screen goes over another or comes off it, the cards go: the screen that comes back shows its
 * own again (ScreenRouter.Screen.shown).
 */
public final class ModalQueue implements BackDispatcher.Cards {

    private final ModalLayer layer;
    private final ArrayDeque<ModalCard> waiting = new ArrayDeque<>();

    public ModalQueue(ModalLayer layer) {
        this.layer = layer;
    }

    public ModalLayer layer() {
        return layer;
    }

    /** This card now, in place of any that's up. */
    public void show(ModalCard card) {
        layer.show(card);
    }

    /** This card once nothing else is up. */
    public void offer(ModalCard card) {
        if (layer.isShowing()) {
            waiting.add(card);
        } else {
            layer.show(card);
        }
    }

    /** The card that's up goes, and the next waiting one, if any, comes. */
    public void hide() {
        layer.hide(() -> {
            if (!waiting.isEmpty()) {
                layer.show(waiting.poll());
            }
        });
    }

    /** Every card goes, waiting ones too: a screen went over the one they were for, or came off it. */
    public void clear() {
        waiting.clear();
        layer.hide(null);
    }

    @Override
    public boolean isShowing() {
        return layer.isShowing();
    }

    /** Back while a card is up: its safe choice (APP-FLOW §1.7). */
    @Override
    public void back() {
        layer.back();
    }

    /** The bars and cutout to keep the cards out of, in dp. */
    public void setSafeArea(float left, float bottom, float right, float top) {
        layer.setSafeArea(left, bottom, right, top);
    }
}
