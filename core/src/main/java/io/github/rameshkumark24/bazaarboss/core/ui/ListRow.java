package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * DESIGN §2.7's list row (component 11): a {@code label} title over a {@code caption}, at least 72 dp high with
 * the caption, and a 1 dp divider inset 16 below. A row that does something takes a tonal fill while pressed;
 * one that only shows a value takes no taps. Settings' rows have no item drawing (Phase 7).
 */
public final class ListRow extends Table {

    /** DESIGN's height for a row with a caption. */
    public static final float HEIGHT = 72;
    private static final float DIVIDER = 1;

    private final Styles styles;
    private final ClickListener click;

    /** @param onTap what the row does, or null for a row that only shows a value */
    public ListRow(Styles styles, CharSequence title, CharSequence caption, Runnable onTap) {
        this.styles = styles;
        left();
        pad(Space.S12, Space.S16, Space.S12, Space.S16);
        DfLabel name = new DfLabel(styles, title, Type.LABEL, Palette.TEXT);
        name.setWrap(true, Align.left);
        DfLabel under = new DfLabel(styles, caption, Type.CAPTION, Palette.TEXT_MUTED);
        under.setWrap(true, Align.left);
        add(name).growX().left().row();
        add(under).growX().left().padTop(Space.S4);
        if (onTap == null) {
            click = null;
            setTouchable(Touchable.disabled);
        } else {
            click = new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    onTap.run();
                }
            };
            addListener(click);
            setTouchable(Touchable.enabled);
        }
    }

    @Override
    public float getPrefHeight() {
        return Math.max(HEIGHT, super.getPrefHeight());
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        validate();
        if (click != null && click.isVisualPressed()) {
            styles.drawables.solid(Palette.SURFACE_TONAL).draw(batch, getX(), getY(), getWidth(), getHeight());
        }
        styles.drawables.solid(Palette.DIVIDER).draw(batch, getX() + Space.S16, getY(), getWidth() - Space.S16,
                DIVIDER);
        super.draw(batch, parentAlpha);
    }
}
