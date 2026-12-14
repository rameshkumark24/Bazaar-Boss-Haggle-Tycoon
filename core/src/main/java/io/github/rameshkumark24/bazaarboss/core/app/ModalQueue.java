package io.github.rameshkumark24.bazaarboss.core.app;

import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalLayer;
import java.util.ArrayDeque;

/**
 * The cards over the top screen (LLD §1.2; from Phase 7): one at a time, on one layer above every screen. A
 * screen's own card (its Pause, its result) replaces the one up; a card offered while another is up waits its
 * turn. When a screen goes over another or comes off it, the cards go: the screen that comes back shows its
 * own again (ScreenRouter.Screen.shown). A launch card (APP-FLOW §1.3) comes before all of them: while one is
 * up, what the screens show or hide waits, and once the last has gone the top screen shows its own again.
 */
public final class ModalQueue implements BackDispatcher.Cards {

    private final ModalLayer layer;
    private final ArrayDeque<ModalCard> waiting = new ArrayDeque<>();
    private final ArrayDeque<ModalCard> launch = new ArrayDeque<>();
    private boolean launchUp;
    private Runnable afterLaunch;

    public ModalQueue(ModalLayer layer) {
        this.layer = layer;
    }

    /**
     * A launch card, before anything the screens show: the restored backup, the new game, Welcome back. The
     * screens' own cards are held back until the last launch card is done.
     */
    public void launch(ModalCard card) {
        if (launchUp) {
            launch.add(card);
        } else {
            launchUp = true;
            layer.show(card);
        }
    }

    /** What runs once the last launch card has gone: the top screen shows its own card again. */
    public void afterLaunch(Runnable action) {
        afterLaunch = action;
    }

    /** The launch card that's up is done: the next one comes, or the screens have the layer back. */
    public void launchDone() {
        ModalCard next = launch.poll();
        if (next != null) {
            layer.show(next);
            return;
        }
        launchUp = false;
        layer.hide(null);
        if (afterLaunch != null) {
            afterLaunch.run();
        }
        if (!layer.isShowing() && !waiting.isEmpty()) {
            layer.show(waiting.poll());
        }
    }

    public ModalLayer layer() {
        return layer;
    }

    /** This card now, in place of any that's up. While a launch card is up, the screen shows it again after. */
    public void show(ModalCard card) {
        if (!launchUp) {
            layer.show(card);
        }
    }

    /** This card once nothing else is up. */
    public void offer(ModalCard card) {
        if (launchUp || layer.isShowing()) {
            waiting.add(card);
        } else {
            layer.show(card);
        }
    }

    /** The card that's up goes, and the next waiting one, if any, comes. */
    public void hide() {
        if (launchUp) {
            return;
        }
        layer.hide(() -> {
            if (!waiting.isEmpty()) {
                layer.show(waiting.poll());
            }
        });
    }

    /** Every card goes, waiting ones too: a screen went over the one they were for, or came off it. */
    public void clear() {
        waiting.clear();
        launch.clear();
        launchUp = false;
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
