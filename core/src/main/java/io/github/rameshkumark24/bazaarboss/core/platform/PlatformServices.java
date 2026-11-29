package io.github.rameshkumark24.bazaarboss.core.platform;

/**
 * What the phone, or the desktop window, does for the game (LLD §3.1). android and lwjgl3 implement it. The
 * slice's screens add the safe insets, back and the gesture exclusion in checkpoint 6.
 */
public interface PlatformServices {

    /** Android's font scale, which picks the default text size step (DESIGN §2.2). */
    float fontScale();

    /** Screen pixels per dp. */
    float density();
}
