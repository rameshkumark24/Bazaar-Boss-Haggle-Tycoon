package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Radius;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Surfaces;

/**
 * DESIGN §2.7's panel and modal card surface: surface-raised, radius 24 on its exposed corners, casting
 * shadow-raised (one of the three things that may). The bottom panel holds a screen's controls; its bottom
 * corners meet the screen's edge, so only its top ones are rounded.
 */
public class Panel extends Table {

    private final Styles styles;
    private final boolean atBottom;

    /** @param atBottom the screen's bottom panel: its fill runs to the screen's edge */
    public Panel(Styles styles, boolean atBottom) {
        this.styles = styles;
        this.atBottom = atBottom;
        setBackground(atBottom ? styles.drawables.panel(Palette.SURFACE_RAISED)
                : styles.drawables.rounded(Radius.R24, Palette.SURFACE_RAISED));
        pad(Space.PANEL);
        // A tap on the panel's own surface goes nowhere, never through to what's behind it.
        setTouchable(Touchable.enabled);
    }

    @Override
    protected void drawBackground(Batch batch, float parentAlpha, float x, float y) {
        Color color = getColor();
        batch.setColor(color.r, color.g, color.b, color.a * parentAlpha);
        float extent = styles.drawables.shadowExtent();
        float height = getHeight() + 2 * extent;
        // Lower than the shadow's own corners, it's drawn at their height and squashed: they'd overlap in the middle
        // otherwise, as a dark band beside the card (the small window's, Phase 23a).
        float drawn = Math.max(height, styles.drawables.shadowCorners());
        styles.drawables.shadow(atBottom).draw(batch, x - extent, y - extent - Surfaces.SHADOW_Y, 0, 0,
                getWidth() + 2 * extent, drawn, 1, height / drawn, 0);
        super.drawBackground(batch, parentAlpha, x, y);
    }
}
