package io.github.rameshkumark24.bazaarboss.core.ui.style;

/** The baked faces (TRD TD-36), by the name of their atlas in {@code assets/fonts/}. */
public enum Face {
    ROBOTO_400("roboto-400"),
    ROBOTO_500("roboto-500"),
    ROZHA_ONE("rozha-one"),
    /** Material Symbols Outlined: the slice's icons (DESIGN §2.5; LLD U20). */
    ICONS("icons");

    public final String atlas;

    Face(String atlas) {
        this.atlas = atlas;
    }
}
