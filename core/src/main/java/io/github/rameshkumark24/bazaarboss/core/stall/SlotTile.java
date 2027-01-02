package io.github.rameshkumark24.bazaarboss.core.stall;

import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.TapListener;
import io.github.rameshkumark24.bazaarboss.core.ui.TapTile;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * One display slot on the counter (PRD F6 AC1, AC2; Phase 14): what's in it, a {@code label}, over what a tap
 * does, a {@code caption}; "Empty" when there's nothing. A secondary button's colours, on a lip ({@link TapTile}), at
 * least 48 dp high. A slot a tap can't change takes no taps, and lies flat.
 */
final class SlotTile extends TapTile {

    /** DESIGN's touch target. */
    static final float MIN_HEIGHT = Space.S48;

    /** @param onTap what a tap does, or null when it can do nothing */
    SlotTile(Styles styles, CharSequence name, CharSequence caption, Runnable onTap) {
        super(styles, Palette.SURFACE_TONAL, Palette.SURFACE_TONAL_PRESSED);
        top().left();
        pad(Space.S12);
        DfLabel title = new DfLabel(styles, name, Type.LABEL, Palette.TEXT);
        title.setWrap(true, Align.left);
        add(title).growX().left().row();
        DfLabel under = new DfLabel(styles, caption, Type.CAPTION, Palette.TEXT_MUTED);
        under.setWrap(true, Align.left);
        add(under).growX().left().padTop(Space.S4);
        if (onTap != null) {
            taps(new TapListener(onTap));
        }
    }

    @Override
    public float getPrefHeight() {
        return Math.max(MIN_HEIGHT, super.getPrefHeight());
    }
}
