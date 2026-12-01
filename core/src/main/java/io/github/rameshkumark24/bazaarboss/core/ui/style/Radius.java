package io.github.rameshkumark24.bazaarboss.core.ui.style;

/**
 * DESIGN §2.4's radius scale, in dp. Nested corners stay concentric: outer = inner + the padding between, so a
 * panel (24) with 16 padding holds buttons of 8.
 */
public final class Radius {

    /** Tags, patience marks, meter ends. */
    public static final float R4 = 4;
    /** Buttons, chips, inputs, list-row press fills. */
    public static final float R8 = 8;
    /** Panels, modal cards, sheets. */
    public static final float R24 = 24;

    private Radius() {
    }
}
