package io.github.rameshkumark24.bazaarboss.core.persist;

import com.badlogic.gdx.Preferences;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;

/**
 * The settings in libGDX's Preferences, which are Android's SharedPreferences (TRD §4.6): a small file beside the save,
 * backed up with it (H1-10). The voice and the text size are kept by their fixed ids, never by an enum's name (DV-1);
 * an id this build doesn't know, from a newer one, is as good as none. On Android a save is written behind the frame.
 */
public final class PreferencesSettings implements SettingsStore {

    /** The file's name, for good: Android's backup rules name it (TRD §4.11). */
    public static final String NAME = "bb-settings";

    static final String VOICE = "voice";
    static final String VOICE_CHOSEN = "voiceChosen";
    static final String SOUND_ON = "soundOn";
    static final String VIBRATION_ON = "vibrationOn";
    static final String TEXT_SIZE = "textSize";

    private final Preferences preferences;

    /** @param preferences the ones named {@link #NAME} */
    public PreferencesSettings(Preferences preferences) {
        this.preferences = preferences;
    }

    @Override
    public Settings load() {
        Settings fresh = Settings.FRESH;
        Voice voice = Voice.fromId(preferences.getString(VOICE, ""));
        return new Settings(voice == null ? fresh.voice() : voice,
                voice != null && preferences.getBoolean(VOICE_CHOSEN, fresh.voiceChosen()),
                preferences.getBoolean(SOUND_ON, fresh.soundOn()),
                preferences.getBoolean(VIBRATION_ON, fresh.vibrationOn()),
                TextSize.fromId(preferences.getString(TEXT_SIZE, "")));
    }

    @Override
    public void save(Settings settings) {
        preferences.putString(VOICE, settings.voice().id());
        preferences.putBoolean(VOICE_CHOSEN, settings.voiceChosen());
        preferences.putBoolean(SOUND_ON, settings.soundOn());
        preferences.putBoolean(VIBRATION_ON, settings.vibrationOn());
        if (settings.textSize() == null) {
            preferences.remove(TEXT_SIZE);
        } else {
            preferences.putString(TEXT_SIZE, settings.textSize().id);
        }
        preferences.flush();
    }

    @Override
    public void clear() {
        preferences.clear();
        preferences.flush();
    }
}
