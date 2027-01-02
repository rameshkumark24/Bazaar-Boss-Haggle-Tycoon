package io.github.rameshkumark24.bazaarboss.core.ui.style;

/** The baked faces (TRD TD-36), by the name of their atlas in {@code assets/fonts/}. */
public enum Face {
    /** What people say, and all small text. */
    RUBIK_400("rubik-400"),
    /** Prices, titles and buttons. */
    RUBIK_700("rubik-700"),
    /** Painted letters: only the game's name and the chapters' titles (Phase 30k). */
    ROZHA_ONE("rozha-one"),
    /** Material Symbols Outlined: the slice's icons (DESIGN §2.5; LLD U20). */
    ICONS("icons");

    public final String atlas;

    Face(String atlas) {
        this.atlas = atlas;
    }
}
