package io.github.rameshkumark24.bazaarboss.core.app;

import com.badlogic.gdx.scenes.scene2d.Actor;
import io.github.rameshkumark24.bazaarboss.core.platform.Insets;
import io.github.rameshkumark24.bazaarboss.core.ui.ScreenLayer;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The stack of screens (LLD §1.2; from Phase 7): the stall at the bottom (Phase 14), a customer's haggle pushed
 * over it, Inspect over the haggle (Phase 15), the morning's auction over it (Phase 17), then the lot it won (Phase 18), and
 * Settings over any that opens it; the newer-save block and the voice picker (Phase 22) each a root of its own. Only the
 * top screen is on its layer, so the ones under it draw nothing and take no taps, and keep their state for when they come
 * back; the one just covered or closed fades out there first ({@link ScreenLayer}; Phase 23a). What back does on each is
 * {@link BackDispatcher}'s; this only pushes and pops.
 */
public final class ScreenRouter {

    /** Which row of APP-FLOW §1.7 back takes on a screen. */
    public enum Kind {
        STALL,
        HAGGLE,
        INSPECT,
        AUCTION,
        /** A won lot coming out of its bag, then the same lot to sort (Phase 18). */
        REVEAL,
        SORT,
        GODOWN,
        /** Inspect of one of the player's own items, over Sort or the godown (Phase 18). */
        ITEM,
        /** The day's end (Phase 19). */
        KANAKKU,
        SETTINGS,
        /** Credits and licences, over Settings (Phase 22). */
        CREDITS,
        NEWER_SAVE,
        /** The first launch's one screen, before there's a game (F1; Phase 22). */
        VOICE_PICKER
    }

    /** A screen the router holds. */
    public interface Screen {
        Actor actor();

        Kind kind();

        /** The bars and cutout, in screen pixels (DV-3; TD-25). */
        void setInsets(Insets insets);

        /** Back on top, after the screen over it went: it shows what's true now, its own card too. */
        void shown();
    }

    private final ScreenLayer layer;
    private final List<Screen> stack = new ArrayList<>();
    private Runnable onChange = () -> { };
    private Insets insets = Insets.NONE;

    /** Screens go on this layer, under the cards. How one gives way to the next is the layer's. */
    public ScreenRouter(ScreenLayer layer) {
        this.layer = layer;
    }

    /** Runs whenever a screen goes over another or comes off: the cards over the one below go (ModalQueue). */
    public void onChange(Runnable action) {
        onChange = action;
    }

    /**
     * The safe insets, told every frame. A screen that comes on top mid-frame, as Sort does after the Reveal, gets
     * them at once: its first frame is never drawn under the status bar.
     */
    public void setInsets(Insets next) {
        insets = next;
        top().setInsets(next);
    }

    /** This screen alone: any others go. Its own card, if it showed one as it was made, stays. */
    public void root(Screen screen) {
        stack.clear();
        stack.add(screen);
        screen.setInsets(insets);
        layer.change(screen.actor());
    }

    /** This screen over the top one, which keeps its state underneath. */
    public void push(Screen screen) {
        Check.state(!stack.isEmpty(), "a screen is pushed over another");
        stack.add(screen);
        screen.setInsets(insets);
        layer.change(screen.actor());
        onChange.run();
    }

    /** The top screen goes, and the one under it comes back. False at the root, which never goes this way. */
    public boolean pop() {
        if (stack.size() < 2) {
            return false;
        }
        stack.remove(stack.size() - 1);
        Screen under = top();
        under.setInsets(insets);
        layer.change(under.actor());
        onChange.run();
        under.shown();
        return true;
    }

    public Screen top() {
        Check.state(!stack.isEmpty(), "no screen yet");
        return stack.get(stack.size() - 1);
    }

    public boolean isEmpty() {
        return stack.isEmpty();
    }

    /** The screens' kinds from the root up: what a rebuild makes again (a font-size change). */
    public List<Kind> kinds() {
        List<Kind> kinds = new ArrayList<>();
        for (Screen screen : stack) {
            kinds.add(screen.kind());
        }
        return Collections.unmodifiableList(kinds);
    }
}
