package io.github.rameshkumark24.bazaarboss.core.platform;

/** What plays a sound (LLD §3.1). The caller checks the Sound setting. */
public interface Sfx {

    /** Plays it once, over whatever else is playing, this much higher than its file: 1 is as it was made. */
    void play(SoundId sound, float pitch);

    /** Every sound playing stops at once: the player muted (F14 AC2). */
    void stopAll();
}
