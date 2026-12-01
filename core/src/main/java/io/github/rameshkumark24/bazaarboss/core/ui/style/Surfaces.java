package io.github.rameshkumark24.bazaarboss.core.ui.style;

/**
 * DESIGN §2.4: solid surfaces, one shadow and one scrim. The shadow's colour is {@link Palette#SHADOW}; the
 * scrim's is {@link Palette#SURFACE}. Only the bottom panel, modal cards and the price tag cast the shadow.
 */
public final class Surfaces {

    /** shadow-raised: 0 8 dp 24 dp, black at 35%. */
    public static final float SHADOW_Y = 8;
    public static final float SHADOW_BLUR = 24;
    public static final float SHADOW_ALPHA = 0.35f;

    /** A modal's scrim: surface at 60%, with no blur. */
    public static final float SCRIM_ALPHA = 0.6f;

    /** Dividers, input borders and the selected state's border. */
    public static final float BORDER = 1;

    private Surfaces() {
    }
}
