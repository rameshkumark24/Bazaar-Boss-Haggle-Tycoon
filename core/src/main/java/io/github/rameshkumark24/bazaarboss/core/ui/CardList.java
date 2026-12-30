package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;

/**
 * What scrolls on a {@link ModalCard}: its lines, or a list of rows among them, up and down only. While there's more
 * than fits, a bar in the card's margin says so and shows where the player is: when the fold fell between two lines,
 * only an empty gap did (BUILD-PLAN K30, K33; Phase 23a; DESIGN §2.7, 9). The bar is never dragged; the list is.
 */
public final class CardList extends ScrollPane {

    /** As wide as the slider's track (DESIGN §2.7, 3). */
    static final float BAR = Space.S4;

    private final Styles styles;
    /** From this list's right edge to the bar's. */
    private final float beside;
    private final Color previous = new Color();

    /** Rows between a card's text margins: the bar runs in the margin beside them, over none of their words. */
    public CardList(Styles styles, Table rows) {
        this(styles, rows, ModalCard.TEXT_INSET);
    }

    /** @param beside how far past this list's own right edge the bar's ends: 0 when the rows leave it room */
    CardList(Styles styles, Table rows, float beside) {
        super(rows);
        this.styles = styles;
        this.beside = beside;
        setScrollingDisabled(true, false);
    }

    /** The bar's share of the list's height, 1 when everything fits and there's no bar. */
    float shown() {
        float height = getHeight();
        return getMaxY() <= 0 || height <= 0 ? 1 : height / (height + getMaxY());
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
        float shown = shown();
        if (shown == 1) {
            return;
        }
        float bar = getHeight() * shown;
        float below = (getHeight() - bar) * (1 - getVisualScrollPercentY());
        previous.set(batch.getColor());
        batch.setColor(1, 1, 1, getColor().a * parentAlpha);
        styles.drawables.solid(Palette.TEXT_MUTED).draw(batch, getX() + getWidth() + beside - BAR, getY() + below, BAR,
                bar);
        batch.setColor(previous);
    }
}
