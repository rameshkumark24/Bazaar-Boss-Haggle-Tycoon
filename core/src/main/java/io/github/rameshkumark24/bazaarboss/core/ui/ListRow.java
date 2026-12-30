package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * DESIGN §2.7's list row (component 11): a {@code label} title over a {@code caption}, at least 72 dp high with
 * the caption and 56 without, and a 1 dp divider inset 16 below. A row that does something takes a tonal fill while
 * pressed; one that only shows a value takes no taps. A row about an item leads with its 40 dp drawing, 12 from the
 * words (Phase 15); Settings' rows have none (Phase 7). A price may close it on the right, going under the words
 * where it would squeeze them, and a choice already made has a 1 dp border (the godown, Phase 18).
 */
public final class ListRow extends Table {

    /** DESIGN's height for a row with a caption. */
    public static final float HEIGHT = 72;
    /** And for one without. */
    public static final float HEIGHT_BARE = 56;
    private static final float DIVIDER = 1;

    private final Styles styles;
    private final TapListener click;
    private final Actor leading;
    private final DfLabel title;
    /** The caption, or null for a row that is only its title. */
    private final DfLabel caption;
    private final List<DfLabel> notes = new ArrayList<>();
    private DfLabel end;
    private boolean endBeside = true;
    private boolean selected;

    /** @param onTap what the row does, or null for a row that only shows a value */
    public ListRow(Styles styles, CharSequence title, CharSequence caption, Runnable onTap) {
        this(styles, null, title, caption, onTap);
    }

    /**
     * @param leading the item's drawing (an {@link ItemPicture} at {@link ItemPicture#ROW}), or null for none
     * @param caption the line under the title, or null for none
     * @param onTap what the row does, or null for a row that only shows a value
     */
    public ListRow(Styles styles, Actor leading, CharSequence title, CharSequence caption, Runnable onTap) {
        this.styles = styles;
        this.leading = leading;
        left();
        pad(Space.S12, Space.S16, Space.S12, Space.S16);
        this.title = wrapped(title, Type.LABEL, true);
        this.caption = caption == null ? null : wrapped(caption, Type.CAPTION, false);
        if (onTap == null) {
            click = null;
            setTouchable(Touchable.disabled);
        } else {
            click = new TapListener(onTap);
            addListener(click);
            setTouchable(Touchable.enabled);
        }
        build();
    }

    /** Its title is this line, one the voices say: a long press on it reports it (F19 AC4). */
    public ListRow voiced(String lineId) {
        title.voiced(lineId);
        return this;
    }

    /** One more line under the caption, in {@code text}: what sets this item apart, "On display". */
    public ListRow note(CharSequence text) {
        notes.add(wrapped(text, Type.CAPTION, true));
        build();
        return this;
    }

    /** What closes the row on the right: "Paid ₹300". */
    public ListRow end(CharSequence text) {
        return end(text, Palette.TEXT);
    }

    /** The same, a sale's result in its own colour, always with its word: "+₹240 profit" (Phase 19). */
    public ListRow end(CharSequence text, Color color) {
        end = new DfLabel(styles, text, Type.LABEL, color);
        build();
        return this;
    }

    /** Something it can't do now, dimmed as a resting button is; its caption says why. */
    public ListRow resting() {
        title.setTextColor(Palette.TEXT_DISABLED);
        return this;
    }

    /** The choice already made, among a card's rows: a 1 dp {@code text} border. */
    public ListRow selected(boolean now) {
        selected = now;
        return this;
    }

    @Override
    public float getPrefHeight() {
        return Math.max(caption == null ? HEIGHT_BARE : HEIGHT, super.getPrefHeight());
    }

    @Override
    public void layout() {
        if (end != null && getWidth() > 0) {
            float words = getWidth() - getPadLeft() - getPadRight() - end.getPrefWidth() - Space.S12
                    - (leading == null ? 0 : ItemPicture.ROW + Space.S12);
            float needed = Math.max(title.oneLineWidth(), caption == null ? 0 : caption.oneLineWidth());
            if (words >= needed != endBeside) {
                endBeside = !endBeside;
                build();
                invalidateHierarchy();
            }
        }
        super.layout();
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        validate();
        if (click != null && click.isVisualPressed()) {
            styles.drawables.solid(Palette.SURFACE_TONAL).draw(batch, getX(), getY(), getWidth(), getHeight());
        }
        styles.drawables.solid(Palette.DIVIDER).draw(batch, getX() + Space.S16, getY(), getWidth() - Space.S16,
                DIVIDER);
        if (selected) {
            styles.drawables.border(Palette.TEXT).draw(batch, getX(), getY(), getWidth(), getHeight());
        }
        super.draw(batch, parentAlpha);
    }

    private void build() {
        clearChildren();
        Table words = new Table();
        words.add(title).growX().left().row();
        if (caption != null) {
            words.add(caption).growX().left().padTop(Space.S4).row();
        }
        for (DfLabel note : notes) {
            words.add(note).growX().left().padTop(Space.S4).row();
        }
        if (end != null && !endBeside) {
            words.add(end).left().padTop(Space.S4).row();
        }
        if (leading != null) {
            add(leading).top().padRight(Space.S12);
        }
        add(words).growX().left();
        if (end != null && endBeside) {
            add(end).top().right().padLeft(Space.S12);
        }
    }

    private DfLabel wrapped(CharSequence text, Type type, boolean strong) {
        DfLabel label = new DfLabel(styles, text, type, strong ? Palette.TEXT : Palette.TEXT_MUTED);
        label.setWrap(true, Align.left);
        return label;
    }
}
