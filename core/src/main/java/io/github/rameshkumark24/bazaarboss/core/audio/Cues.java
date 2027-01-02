package io.github.rameshkumark24.bazaarboss.core.audio;

import io.github.rameshkumark24.bazaarboss.core.platform.Haptics;
import io.github.rameshkumark24.bazaarboss.core.platform.Sfx;
import io.github.rameshkumark24.bazaarboss.core.platform.SoundId;
import io.github.rameshkumark24.bazaarboss.core.settings.PlayerSettings;
import java.util.function.LongSupplier;

/**
 * Whether a {@link Cue} is heard and felt (PRD F14): the player's two settings as they stand at that moment, and
 * nothing else decides it. Muting stops what's playing too (AC2).
 */
public final class Cues implements Moments {

    /** One pulse: within DESIGN §4's 20 to 30 ms. */
    static final int PULSE_MS = 25;
    /** The slider ticks no more often than this, however fast it's dragged: a phone plays only so many at once. */
    static final int TICKS_APART_MS = 45;
    /** A tick's pitch at the slider's worst price for the player, and how much higher at its best. */
    private static final float TICK_LOW = 0.88f;
    private static final float TICK_HIGHER = 0.32f;
    /** No two sheets of paper sound the same: how far each such sound is from its file's pitch, in turn. */
    private static final float[] VARIES = {1, 1.03f, 0.97f, 1.05f, 0.985f};

    private final PlayerSettings settings;
    private final Sfx sfx;
    private final Haptics haptics;
    private final LongSupplier millis;
    private long lastTick = Long.MIN_VALUE / 2;
    private int varied;

    /** @param millis a clock for how long ago the last tick was; it need not know the time of day */
    public Cues(PlayerSettings settings, Sfx sfx, Haptics haptics, LongSupplier millis) {
        this.settings = settings;
        this.sfx = sfx;
        this.haptics = haptics;
        this.millis = millis;
        settings.onMute(sfx::stopAll);
    }

    @Override
    public void happened(Cue cue) {
        if (settings.now().soundOn()) {
            for (SoundId sound : cue.sounds()) {
                sfx.play(sound, sound.varies() ? VARIES[varied++ % VARIES.length] : 1);
            }
        }
        if (cue.felt() && settings.now().vibrationOn()) {
            haptics.pulse(PULSE_MS);
        }
    }

    @Override
    public void slid(float good) {
        long now = millis.getAsLong();
        if (settings.now().soundOn() && now - lastTick >= TICKS_APART_MS) {
            lastTick = now;
            sfx.play(SoundId.STEP, TICK_LOW + TICK_HIGHER * good);
        }
    }
}
