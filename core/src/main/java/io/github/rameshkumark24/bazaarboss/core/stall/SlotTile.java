package io.github.rameshkumark24.bazaarboss.core.stall;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Radius;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * One display slot on the counter (PRD F6 AC1, AC2; Phase 14): what's in it, a {@code label}, over what a tap
 * does, a {@code caption}; "Empty" when there's nothing. A secondary button's fill and radius (DESIGN §2.7, 1),
 * at least 48 dp high, and the pressed fill on touch-down. A slot a tap can't change takes no taps.
 */
final class SlotTile extends Table {

    /** DESIGN's touch target. */
    static final float MIN_HEIGHT = Space.S48;

    private final Styles styles;
    private final ClickListener click;

    /** @param onTap what a tap does, or null when it can do nothing */
    SlotTile(Styles styles, CharSequence name, CharSequence caption, Runnable onTap) {
        this.styles = styles;
        top().left();
        pad(Space.S12);
        DfLabel title = new DfLabel(styles, name, Type.LABEL, Palette.TEXT);
        title.setWrap(true, Align.left);
        add(title).growX().left().row();
        DfLabel under = new DfLabel(styles, caption, Type.CAPTION, Palette.TEXT_MUTED);
        under.setWrap(true, Align.left);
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
        return Math.max(MIN_HEIGHT, super.getPrefHeight());
    }

    @Override
    protected void drawBackground(Batch batch, float parentAlpha, float x, float y) {
        boolean pressed = click != null && click.isVisualPressed();
        batch.setColor(getColor().r, getColor().g, getColor().b, getColor().a * parentAlpha);
        styles.drawables.rounded(Radius.R8, pressed ? Palette.SURFACE_TONAL_PRESSED : Palette.SURFACE_TONAL)
                .draw(batch, x, y, getWidth(), getHeight());
    }
}
