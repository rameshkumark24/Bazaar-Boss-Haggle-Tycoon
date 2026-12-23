package io.github.rameshkumark24.bazaarboss.core.settings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.persist.PreferencesSettings;
import io.github.rameshkumark24.bazaarboss.core.testing.MapPreferences;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The settings as they stand (F16): each change applies at once, and is there after a relaunch. */
class PlayerSettingsTest {

    private MapPreferences file = new MapPreferences();
    private final List<Voice> spoken = new ArrayList<>();
    private int rebuilt;

    @Test
    void theSavedVoiceSpeaksFromTheStart_andANewOneAtOnce() {
        PlayerSettings settings = launch();
        settings.chooseVoice(Voice.TANGLISH);
        assertEquals(Arrays.asList(Voice.ENGLISH, Voice.TANGLISH), spoken);
        spoken.clear();
        PlayerSettings again = launch();
        assertEquals(Arrays.asList(Voice.TANGLISH), spoken, "F1 AC5: chosen once");
        assertTrue(again.now().voiceChosen());
        assertEquals(0, rebuilt, "a voice changes the words, not the layout");
    }

    /** DV-7: a new step lays every open screen out again, once each. */
    @Test
    void aTextSize_rebuildsTheScreens_andOutranksThePhones() {
        PlayerSettings settings = launch();
        assertEquals(TextSize.XL, settings.textSize(1.3f), "until one is chosen, Android's font size decides");
        settings.chooseTextSize(TextSize.S);
        assertEquals(1, rebuilt);
        assertEquals(TextSize.S, settings.textSize(1.3f));
        assertEquals(TextSize.S, launch().textSize(1f));
    }

    /** F14 AC2, AC3: mute and vibration stay as they were left, each on its own. */
    @Test
    void soundAndVibration_stayAsLeft() {
        PlayerSettings settings = launch();
        settings.setSound(false);
        assertFalse(settings.now().soundOn());
        assertTrue(launch().now().vibrationOn());
        launch().setVibration(false);
        assertFalse(launch().now().soundOn());
        assertFalse(launch().now().vibrationOn());
        launch().setSound(true);
        assertTrue(launch().now().soundOn());
        assertEquals(0, rebuilt);
    }

    private PlayerSettings launch() {
        file = file.afterARestart();
        PlayerSettings settings = new PlayerSettings(new PreferencesSettings(file), spoken::add);
        settings.onTextSize(() -> rebuilt++);
        return settings;
    }
}
