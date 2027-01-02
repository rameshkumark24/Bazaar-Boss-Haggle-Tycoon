package io.github.rameshkumark24.bazaarboss.core.persist;

import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * What the player has chosen in Settings (PRD F16; TRD §4.6): the voice, sound, vibration, Deepu the genie (F22) and
 * the text size. Never
 * part of the save: a game can be lost and these stay, and launch routing never reads them (EDGE-CASES SV-9). It never
 * changes: each choice makes another.
 */
public final class Settings {

    /** A new install's: English until a voice is tapped, sound, vibration and the genie on, the text as the phone's. */
    public static final Settings FRESH = new Settings(Voice.ENGLISH, false, true, true, true, null);

    private final Voice voice;
    private final boolean voiceChosen;
    private final boolean soundOn;
    private final boolean vibrationOn;
    private final boolean genieOn;
    private final TextSize textSize;

    /**
     * @param voiceChosen whether the player picked the voice, on the first launch or since
     * @param textSize the step they chose, or null to follow Android's font size (DESIGN §2.2)
     */
    public Settings(Voice voice, boolean voiceChosen, boolean soundOn, boolean vibrationOn, boolean genieOn,
            TextSize textSize) {
        Check.arg(voice != null, "there is always a voice: English until one is chosen");
        this.voice = voice;
        this.voiceChosen = voiceChosen;
        this.soundOn = soundOn;
        this.vibrationOn = vibrationOn;
        this.genieOn = genieOn;
        this.textSize = textSize;
    }

    public Voice voice() {
        return voice;
    }

    /** Whether the player picked it: only then does the voice picker show it as chosen (SV-9). */
    public boolean voiceChosen() {
        return voiceChosen;
    }

    public boolean soundOn() {
        return soundOn;
    }

    public boolean vibrationOn() {
        return vibrationOn;
    }

    /** Whether Deepu, the genie, presents the hints and reacts to the play (F22; Phase 30d). */
    public boolean genieOn() {
        return genieOn;
    }

    /** The step the player chose, or null: they haven't, so it follows Android's font size. */
    public TextSize textSize() {
        return textSize;
    }

    public Settings withVoice(Voice chosen) {
        return new Settings(chosen, true, soundOn, vibrationOn, genieOn, textSize);
    }

    public Settings withSound(boolean on) {
        return new Settings(voice, voiceChosen, on, vibrationOn, genieOn, textSize);
    }

    public Settings withVibration(boolean on) {
        return new Settings(voice, voiceChosen, soundOn, on, genieOn, textSize);
    }

    public Settings withGenie(boolean on) {
        return new Settings(voice, voiceChosen, soundOn, vibrationOn, on, textSize);
    }

    public Settings withTextSize(TextSize chosen) {
        return new Settings(voice, voiceChosen, soundOn, vibrationOn, genieOn, chosen);
    }
}
