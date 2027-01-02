package io.github.rameshkumark24.bazaarboss.core.settings;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import io.github.rameshkumark24.bazaarboss.core.app.ModalQueue;
import io.github.rameshkumark24.bazaarboss.core.app.ScreenRouter;
import io.github.rameshkumark24.bazaarboss.core.platform.Insets;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.share.ShareCards;
import io.github.rameshkumark24.bazaarboss.core.share.Sharing;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.AddressCard;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.Icons;
import io.github.rameshkumark24.bazaarboss.core.ui.ListRow;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import java.util.function.Supplier;

/**
 * v1's Settings (APP-FLOW row 9; PRD F16; Phase 7, the rest in Phase 22), from a gear or the Pause card: the back arrow
 * and the title, then DESIGN's list rows. The voice and the text size each open a card of choices, and a choice makes
 * every open screen again, this one on top (DV-7); sound and vibration change at a tap. Privacy policy and Terms open in
 * the browser; with no browser, a card shows the address to type in elsewhere. Credits & licences opens over it. The
 * app's and the save's versions show as captions. Share my stats shows its exact words in a card first (F18; Phase 21).
 * Back, and the arrow, go one level up, to the screen it came from, a haggle still paused (BackDispatcher). The middle
 * scrolls, and never sideways (DESIGN §6).
 */
public final class SettingsScreen extends WidgetGroup implements ScreenRouter.Screen {

    /** Where Settings leads, each over it or back from it. */
    public interface Links {
        /** Credits & licences (F16 AC3). */
        void credits();

        /** Report a problem (F19). */
        void report();

        /** Start over (F17). */
        void startOver();

        /** The arrow's: one level up, as back does. */
        void back();
    }

    private final Styles styles;
    private final PlatformServices platform;
    private final ModalQueue modals;
    private final PlayerSettings settings;
    private final Supplier<String> stats;
    private final Sharing sharing;
    private final Links links;
    private final Table top = new Table();
    private final Table list = new Table();
    private final ScrollPane scroll;
    private Insets insets = Insets.NONE;

    /**
     * @param stats Share my stats' words, as the game stands when it's asked
     * @param links what its rows and its arrow lead to
     */
    public SettingsScreen(Styles styles, PlatformServices platform, ModalQueue modals, PlayerSettings settings,
            Supplier<String> stats, Sharing sharing, Links links) {
        this.styles = styles;
        this.platform = platform;
        this.modals = modals;
        this.settings = settings;
        this.stats = stats;
        this.sharing = sharing;
        this.links = links;
        setFillParent(true);
        GameButton up = GameButton.icon(styles, Icons.BACK, Strings.text(UiLine.BACK)).onTap(links::back);
        top.add(up).left();
        top.add(new DfLabel(styles, Strings.text(UiLine.SETTINGS), Type.TITLE, Palette.TEXT)).left()
                .padLeft(Space.S8).expandX();
        list.top().left();
        fill();
        scroll = new ScrollPane(list);
        scroll.setScrollingDisabled(true, false);
        scroll.setOverscroll(false, true);
        addActor(top);
        addActor(scroll);
    }

    /** The rows, with each setting as it is now. */
    private void fill() {
        list.clearChildren();
        for (SettingsRows.Row row : SettingsRows.of(settings.now(), textSize(), platform.versions(),
                Game.saveFormat())) {
            list.add(new ListRow(styles, row.title, row.caption, tap(row))).growX().row();
        }
        Gdx.graphics.requestRendering();
    }

    private TextSize textSize() {
        return settings.textSize(platform.fontScale());
    }

    /** What a tap on this row does, or null: it only shows a value. */
    private Runnable tap(SettingsRows.Row row) {
        switch (row.tap) {
            case VOICE:
                return () -> modals.show(SettingsCards.voice(styles, settings.now().voice(), this::choose,
                        modals::hide));
            case SOUND:
                return () -> {
                    settings.setSound(!settings.now().soundOn());
                    fill();
                };
            case VIBRATION:
                return () -> {
                    settings.setVibration(!settings.now().vibrationOn());
                    fill();
                };
            case GENIE:
                // Every open screen is made again, this one on top (DV-7).
                return () -> settings.setGenie(!settings.now().genieOn());
            case TEXT_SIZE:
                return () -> modals.show(SettingsCards.textSize(styles, textSize(), this::choose, modals::hide));
            case CREDITS:
                return links::credits;
            case REPORT:
                return links::report;
            case START_OVER:
                return links::startOver;
            case PAGE:
                return () -> platform.openUrl(row.url, () -> showAddress(row.url));
            case STATS:
                return this::showStats;
            case NONE:
            default:
                return null;
        }
    }

    /** This voice from now on: every open screen is made again in it, so nothing here is used after. */
    private void choose(Voice voice) {
        modals.hide();
        if (voice != settings.now().voice()) {
            settings.changeVoice(voice);
        }
    }

    /** This text size, the same way (DV-7). Even the one in use is kept: from now on it's the player's, not Android's. */
    private void choose(TextSize size) {
        modals.hide();
        settings.chooseTextSize(size);
    }

    /** The stats, every word that would be sent (F18 AC1). Share sends exactly these; Close is back's choice. */
    private void showStats() {
        String text = stats.get();
        modals.show(ShareCards.preview(styles, text, () -> sharing.stats(text, this::showNotShared), modals::hide));
    }

    /** Nothing took the stats (F18's failure): nothing was sent. */
    private void showNotShared() {
        modals.show(ShareCards.failed(styles, UiLine.SHARE_FAILED_STATS, modals::hide));
    }

    /** No browser took the page (F16's failure): its address, to type in on another device. Close is safe. */
    void showAddress(String url) {
        modals.show(AddressCard.of(styles, UiLine.NO_BROWSER_TITLE, UiLine.NO_BROWSER, url, modals::hide));
    }

    @Override
    public Actor actor() {
        return this;
    }

    @Override
    public ScreenRouter.Kind kind() {
        return ScreenRouter.Kind.SETTINGS;
    }

    /** Nothing goes over Settings in v1 but its own card. */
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
        float beside = Space.beside(getWidth() - (insets.left + insets.right) / d);
        float left = insets.left / d + beside;
        float right = insets.right / d + beside;
        float topInset = insets.top / d;
        float bottom = insets.bottom / d;
        float inner = getWidth() - left - right;
        float topHeight = top.getPrefHeight();
        top.setBounds(left + Space.SIDE, getHeight() - topInset - topHeight, inner - 2 * Space.SIDE, topHeight);
        scroll.setBounds(left, bottom, inner, Math.max(0, top.getY() - Space.S8 - bottom));
        top.validate();
        scroll.validate();
    }
}
