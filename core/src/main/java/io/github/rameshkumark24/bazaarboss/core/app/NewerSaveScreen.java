package io.github.rameshkumark24.bazaarboss.core.app;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import io.github.rameshkumark24.bazaarboss.core.platform.Insets;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalLayer;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * The save is from a newer version of the game: it's left untouched, and nothing else can happen until an
 * update (F15 AC7; APP-FLOW §1.7). Back, and the one button, leave the game. Its card is the screen itself, not
 * one of the app's queued cards, so back takes this screen's row of the table (BackDispatcher).
 */
final class NewerSaveScreen extends WidgetGroup implements ScreenRouter.Screen {

    private final Styles styles;
    private final ModalLayer layer;
    private Insets insets = Insets.NONE;

    NewerSaveScreen(Styles styles) {
        this.styles = styles;
        setFillParent(true);
        layer = new ModalLayer(styles);
        ModalCard card = new ModalCard(styles, Strings.text(Strings.NEWER_SAVE_TITLE))
                .line(Strings.text(Strings.NEWER_SAVE), Type.BODY, Palette.TEXT);
        Runnable leave = () -> Gdx.app.exit();
        card.action(GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(Strings.CLOSE_GAME)).onTap(leave))
                .onBack(leave).done();
        addActor(layer);
        layer.show(card);
    }

    @Override
    public Actor actor() {
        return this;
    }

    @Override
    public ScreenRouter.Kind kind() {
        return ScreenRouter.Kind.NEWER_SAVE;
    }

    /** Nothing changes under it: it's always the root. */
    @Override
    public void shown() {
    }

    @Override
    public void setInsets(Insets next) {
        if (!next.equals(insets)) {
            insets = next;
            invalidate();
        }
    }

    @Override
    public void layout() {
        float d = styles.density;
        layer.setSafeArea(insets.left / d, insets.bottom / d, insets.right / d, insets.top / d);
        layer.setBounds(0, 0, getWidth(), getHeight());
        layer.validate();
    }
}
