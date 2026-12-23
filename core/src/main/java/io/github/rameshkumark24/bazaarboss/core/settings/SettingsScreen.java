package io.github.rameshkumark24.bazaarboss.core.settings;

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
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.Icons;
import io.github.rameshkumark24.bazaarboss.core.ui.ListRow;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import java.util.List;
import java.util.function.Supplier;

/**
 * v1's Settings (APP-FLOW row 9; PRD F16; Phase 7), from the Pause card: the back arrow and the title, then
 * DESIGN's list rows. Privacy policy and Terms open in the browser; with no browser, a card shows the address to
 * type in elsewhere. The app's and the save's versions show as captions. Share my stats shows its exact words in a card
 * first (F18; Phase 21). Back, and the arrow, go one level up,
 * to the haggle, still paused (BackDispatcher). The middle scrolls, and never sideways (DESIGN §6).
 */
public final class SettingsScreen extends WidgetGroup implements ScreenRouter.Screen {

    private final Styles styles;
    private final PlatformServices platform;
    private final ModalQueue modals;
    private final Supplier<String> stats;
    private final Sharing sharing;
    private final Table top = new Table();
    private final ScrollPane scroll;
    private Insets insets = Insets.NONE;

    /**
     * @param stats Share my stats' words, as the game stands when it's asked
     * @param back what the arrow does: one level up, as back does
     */
    public SettingsScreen(Styles styles, PlatformServices platform, ModalQueue modals, List<SettingsRows.Row> rows,
            Supplier<String> stats, Sharing sharing, Runnable back) {
        this.styles = styles;
        this.platform = platform;
        this.modals = modals;
        this.stats = stats;
        this.sharing = sharing;
        setFillParent(true);
        GameButton up = GameButton.icon(styles, Icons.BACK, Strings.text(UiLine.BACK)).onTap(back);
        top.add(up).left();
        top.add(new DfLabel(styles, Strings.text(UiLine.SETTINGS), Type.TITLE, Palette.TEXT)).left()
                .padLeft(Space.S8).expandX();
        Table list = new Table();
        list.top().left();
        for (SettingsRows.Row row : rows) {
            list.add(new ListRow(styles, row.title, row.caption, tap(row))).growX().row();
        }
        scroll = new ScrollPane(list);
        scroll.setScrollingDisabled(true, false);
        scroll.setOverscroll(false, true);
        addActor(top);
        addActor(scroll);
    }

    /** What a tap on this row does, or null: it only shows a value. */
    private Runnable tap(SettingsRows.Row row) {
        switch (row.tap) {
            case PAGE:
                return () -> platform.openUrl(row.url, () -> showAddress(row.url));
            case STATS:
                return this::showStats;
            case NONE:
            default:
                return null;
        }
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
        Runnable close = modals::hide;
        ModalCard card = new ModalCard(styles, Strings.text(UiLine.NO_BROWSER_TITLE))
                .line(Strings.text(UiLine.NO_BROWSER), Type.BODY, Palette.TEXT)
                .line(url, Type.LABEL, Palette.TEXT);
        card.action(GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(UiLine.CLOSE)).onTap(close))
                .onBack(close).done();
        modals.show(card);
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
        float left = insets.left / d;
        float right = insets.right / d;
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
