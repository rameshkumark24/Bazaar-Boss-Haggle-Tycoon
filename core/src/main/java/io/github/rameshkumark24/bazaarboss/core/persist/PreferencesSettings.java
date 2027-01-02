package io.github.rameshkumark24.bazaarboss.core.persist;

import com.badlogic.gdx.Preferences;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.util.Map;

/**
 * The settings in libGDX's Preferences, which are Android's SharedPreferences (TRD §4.6): a small file beside the save,
 * backed up with it (H1-10). The voice and the text size are kept by their fixed ids, never by an enum's name (DV-1);
 * an id this build doesn't know, from a newer one, is as good as none, and so is a value of the wrong type: Android
 * throws for one, which would stop every launch (K40). On Android a save is written behind the frame.
 */
public final class PreferencesSettings implements SettingsStore {

    /** The file's name, for good: Android's backup rules name it (TRD §4.11). */
    public static final String NAME = "bb-settings";

    static final String VOICE = "voice";
    static final String VOICE_CHOSEN = "voiceChosen";
    static final String SOUND_ON = "soundOn";
    static final String VIBRATION_ON = "vibrationOn";
    static final String GENIE_ON = "genieOn";
    static final String TEXT_SIZE = "textSize";

    private final Preferences preferences;

    /** @param preferences the ones named {@link #NAME} */
    public PreferencesSettings(Preferences preferences) {
        this.preferences = preferences;
    }

    @Override
    public Settings load() {
        Settings fresh = Settings.FRESH;
        Map<String, ?> kept = preferences.get();
        Voice voice = Voice.fromId(id(kept, VOICE));
        return new Settings(voice == null ? fresh.voice() : voice,
                voice != null && flag(kept, VOICE_CHOSEN, fresh.voiceChosen()),
                flag(kept, SOUND_ON, fresh.soundOn()),
                flag(kept, VIBRATION_ON, fresh.vibrationOn()),
                flag(kept, GENIE_ON, fresh.genieOn()),
                TextSize.fromId(id(kept, TEXT_SIZE)));
    }

    private static String id(Map<String, ?> kept, String key) {
        Object value = kept.get(key);
        return value instanceof String ? (String) value : "";
    }

    private static boolean flag(Map<String, ?> kept, String key, boolean fresh) {
        Object value = kept.get(key);
        return value instanceof Boolean ? (Boolean) value : fresh;
    }

    @Override
    public void save(Settings settings) {
        preferences.putString(VOICE, settings.voice().id());
        preferences.putBoolean(VOICE_CHOSEN, settings.voiceChosen());
        preferences.putBoolean(SOUND_ON, settings.soundOn());
        preferences.putBoolean(VIBRATION_ON, settings.vibrationOn());
        preferences.putBoolean(GENIE_ON, settings.genieOn());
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
