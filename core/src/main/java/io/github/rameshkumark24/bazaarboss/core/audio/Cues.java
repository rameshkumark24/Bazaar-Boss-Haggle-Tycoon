package io.github.rameshkumark24.bazaarboss.core.audio;

import io.github.rameshkumark24.bazaarboss.core.platform.Haptics;
import io.github.rameshkumark24.bazaarboss.core.platform.Sfx;
import io.github.rameshkumark24.bazaarboss.core.settings.PlayerSettings;

/**
 * Whether a {@link Cue} is heard and felt (PRD F14): the player's two settings as they stand at that moment, and
 * nothing else decides it. Muting stops what's playing too (AC2).
 */
public final class Cues {

    /** One pulse: within DESIGN §4's 20 to 30 ms. */
    static final int PULSE_MS = 25;

    private final PlayerSettings settings;
    private final Sfx sfx;
    private final Haptics haptics;

    public Cues(PlayerSettings settings, Sfx sfx, Haptics haptics) {
        this.settings = settings;
        this.sfx = sfx;
        this.haptics = haptics;
        settings.onMute(sfx::stopAll);
    }

    public void happened(Cue cue) {
        if (settings.now().soundOn()) {
            sfx.play(cue.sound());
        }
        if (cue.felt() && settings.now().vibrationOn()) {
            haptics.pulse(PULSE_MS);
        }
    }
}
