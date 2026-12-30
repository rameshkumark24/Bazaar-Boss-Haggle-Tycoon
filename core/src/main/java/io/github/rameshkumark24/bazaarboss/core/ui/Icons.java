package io.github.rameshkumark24.bazaarboss.core.ui;

/**
 * The Material Symbols glyphs in the icon atlas (DESIGN §2.5; LLD U20): only these were downloaded and baked
 * (Phase 6, decision D). tools' FontBaker lists the same code points; another icon needs the owner's yes to
 * download it first.
 */
public final class Icons {

    public static final char PAUSE = '\uE034';
    public static final char ADD = '\uE145';
    public static final char REMOVE = '\uE15B';
    /** {@code currency_rupee_circle}: the cash coin. */
    public static final char COIN = '\uF460';
    /** An info banner's mark (DESIGN §2.7, component 10). */
    public static final char INFO = '\uE88E';
    /** An error banner's mark. */
    public static final char ERROR = '\uF8B6';
    /** {@code arrow_back}: Settings' way back, top left (the owner's yes, 2026-12-07). */
    public static final char BACK = '\uE5C4';
    /** {@code settings}: the stall's gear, to Settings (the owner's yes, 2026-12-14). */
    public static final char SETTINGS = '\uE8B8';
    /** {@code volume_up}: the stall's mute button while there's sound (the owner's yes, 2026-12-25). */
    public static final char SOUND_ON = '\uE050';
    /** {@code volume_off}, filled: the same button once muted (DESIGN §2.5). */
    public static final char MUTED = '\uE04F';

    private Icons() {
    }
}
