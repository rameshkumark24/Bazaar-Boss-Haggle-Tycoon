package io.github.rameshkumark24.bazaarboss.core.app;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import io.github.rameshkumark24.bazaarboss.core.platform.AppVersions;
import io.github.rameshkumark24.bazaarboss.core.platform.Insets;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalLayer;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * The save is from a newer version of the game: it's left untouched, and nothing else can happen until an
 * update (F15 AC7; APP-FLOW §1.3). Update on Play opens the listing; Write to us, the email app (TRD §5.3). With
 * no app for either, a card gives the address, and Close comes back here. Back leaves the game. Its card is the
 * screen itself, not one of the app's queued cards, so back takes this screen's row of the table (BackDispatcher).
 */
final class NewerSaveScreen extends WidgetGroup implements ScreenRouter.Screen {

    /** What goes to us, in English for the developer: the versions, and what the loader found. No IDs. */
    static final String SUBJECT = "Bazaar Boss: newer save";

    private final Styles styles;
    private final PlatformServices platform;
    private final String found;
    private final ModalLayer layer;
    private Insets insets = Insets.NONE;

    /** @param found what the loader found, as "game: format 1, written by 7, content 1" */
    NewerSaveScreen(Styles styles, PlatformServices platform, String found) {
        this.styles = styles;
        this.platform = platform;
        this.found = found;
        setFillParent(true);
        layer = new ModalLayer(styles);
        addActor(layer);
        showBlock();
    }

    static String body(AppVersions versions, String found) {
        return "My save is from a newer version.\nApp " + versions.versionName + " (" + versions.versionCode + ")\n"
                + "Save: " + found + "\n";
    }

    private void showBlock() {
        ModalCard card = new ModalCard(styles, Strings.text(UiLine.NEWER_SAVE_TITLE))
                .line(Strings.text(UiLine.NEWER_SAVE), Type.BODY, Palette.TEXT);
        card.action(GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(UiLine.WRITE_TO_US))
                .onTap(this::writeToUs));
        card.action(GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(UiLine.UPDATE_ON_PLAY))
                .onTap(this::updateOnPlay));
        layer.show(card.onBack(() -> Gdx.app.exit()).done());
    }

    private void updateOnPlay() {
        platform.openUrl(Contact.PLAY_APP, () -> platform.openUrl(Contact.PLAY_WEB,
                () -> showAddress(UiLine.NO_PLAY_TITLE, UiLine.NO_PLAY, Contact.PLAY_WEB)));
    }

    private void writeToUs() {
        platform.composeEmail(Contact.EMAIL, SUBJECT, body(platform.versions(), found),
                () -> showAddress(UiLine.NO_EMAIL_TITLE, UiLine.NO_EMAIL, Contact.EMAIL));
    }

    /** No app took it: the address, to use on another device. Close, and back, come back to the block. */
    private void showAddress(String titleId, String bodyId, String address) {
        Runnable close = this::showBlock;
        ModalCard card = new ModalCard(styles, Strings.text(titleId))
                .line(Strings.text(bodyId), Type.BODY, Palette.TEXT)
                .line(address, Type.LABEL, Palette.TEXT);
        card.action(GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(UiLine.CLOSE)).onTap(close));
        layer.show(card.onBack(close).done());
        Gdx.graphics.requestRendering();
    }

    /** Back: the card's own safe choice. The block's leaves the game; an address card's comes back to it. */
    void back() {
        layer.back();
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
