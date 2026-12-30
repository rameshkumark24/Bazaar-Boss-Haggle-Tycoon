package io.github.rameshkumark24.bazaarboss.core.app;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalLayer;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * The screens and their cards, or, in a window too small to play in, one card that says so (EDGE-CASES DV-6; Phase 23a).
 * Under it the game is off the stage: nothing draws, takes a tap or moves its clock, the bag's too. It has no button:
 * the window's own divider is what helps.
 */
final class SmallWindow extends WidgetGroup {

    private final Styles styles;
    private final ModalLayer over;
    /** What it covers, from the bottom up. */
    private final Actor[] game;

    SmallWindow(Styles styles, Actor... game) {
        this.styles = styles;
        this.game = game;
        over = new ModalLayer(styles);
        setFillParent(true);
        addActor(over);
        uncover();
    }

    /** Whether the card is up, and the game off the stage. */
    boolean isUp() {
        return over.isShowing();
    }

    /** The card for a window too small to play in; otherwise the game, as it was. */
    void show(boolean tooSmall) {
        if (tooSmall == isUp()) {
            return;
        }
        if (tooSmall) {
            for (Actor layer : game) {
                layer.remove();
            }
            over.show(new ModalCard(styles, Strings.text(UiLine.SMALL_WINDOW_TITLE))
                    .line(Strings.text(UiLine.SMALL_WINDOW), Type.BODY, Palette.TEXT).done());
        } else {
            uncover();
            over.hide(null);
        }
    }

    /** The game back on the stage, under the card as it fades out. */
    private void uncover() {
        for (Actor layer : game) {
            addActorBefore(over, layer);
        }
    }

    /** The bars and cutout to keep the card out of, in dp. */
    void setSafeArea(float left, float bottom, float right, float top) {
        over.setSafeArea(left, bottom, right, top);
    }
}
