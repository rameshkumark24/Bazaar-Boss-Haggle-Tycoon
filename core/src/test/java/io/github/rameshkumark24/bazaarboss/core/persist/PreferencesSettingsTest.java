package io.github.rameshkumark24.bazaarboss.core.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.testing.MapPreferences;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import org.junit.jupiter.api.Test;

/** The settings on disk (TRD §4.6): five values, each back after a restart as it was chosen. */
class PreferencesSettingsTest {

    private MapPreferences file = new MapPreferences();

    @Test
    void aNewInstall_isEnglishNotChosen_soundAndVibrationOn_andThePhonesTextSize() {
        Settings settings = reload();
        assertEquals(Voice.ENGLISH, settings.voice());
        assertFalse(settings.voiceChosen());
        assertTrue(settings.soundOn());
        assertTrue(settings.vibrationOn());
        assertTrue(settings.genieOn(), "a new player meets Deepu (F22)");
        assertNull(settings.textSize(), "it follows Android's font size");
    }

    @Test
    void everyChoice_comesBackAfterARestart() {
        for (Voice voice : Voice.values()) {
            for (TextSize size : TextSize.values()) {
                save(Settings.FRESH.withVoice(voice).withTextSize(size).withSound(false).withVibration(false));
                Settings back = reload();
                assertEquals(voice, back.voice());
                assertTrue(back.voiceChosen());
                assertEquals(size, back.textSize());
                assertFalse(back.soundOn());
                assertFalse(back.vibrationOn());
            }
        }
        save(reload().withSound(true));
        assertTrue(reload().soundOn());
        assertFalse(reload().vibrationOn(), "one change leaves the rest");
    }

    /** F22: the genie stays off once it's turned off, and an older build's settings, which have no word on it, turn it on. */
    @Test
    void theGeniesSwitch_isKept_andIsOnWhereNothingSaysOtherwise() {
        save(Settings.FRESH.withGenie(false).withVoice(Voice.HINGLISH));
        assertFalse(reload().genieOn());
        assertTrue(reload().vibrationOn(), "and nothing else is");
        file.remove("genieOn");
        file.flush();
        assertTrue(reload().genieOn());
    }

    /** TRD §4.6's six names and no others: Android backs this file up (PRD's data table lists what's in it). */
    @Test
    void theFileHoldsTheSixValues_andNothingElse() {
        save(Settings.FRESH.withVoice(Voice.TANGLISH).withTextSize(TextSize.XL));
        assertEquals(new HashSet<>(Arrays.asList("voice", "voiceChosen", "soundOn", "vibrationOn", "genieOn",
                "textSize")),
                file.get().keySet());
        assertEquals("tanglish", file.getString("voice"));
        assertEquals("xl", file.getString("textSize"));
    }

    /** DV-1: Turkish lowercases I to a dotless ı; ids never come from an enum's name. */
    @Test
    void anyPhoneLanguage_readsTheSameIds() {
        Locale before = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            save(Settings.FRESH.withVoice(Voice.HINGLISH).withTextSize(TextSize.L));
            Locale.setDefault(Locale.forLanguageTag("ar-EG"));
            assertEquals(Voice.HINGLISH, reload().voice());
            assertEquals(TextSize.L, reload().textSize());
        } finally {
            Locale.setDefault(before);
        }
    }

    @Test
    void anIdThisBuildDoesntKnow_isAsGoodAsNone() {
        file.putString("voice", "manglish").putBoolean("voiceChosen", true).putString("textSize", "xxl").flush();
        Settings settings = reload();
        assertEquals(Voice.ENGLISH, settings.voice());
        assertFalse(settings.voiceChosen(), "nobody chose English");
        assertNull(settings.textSize());
    }

    /** K40: Android throws where a value isn't the type asked for, and every launch would stop there. */
    @Test
    void aSettingOfTheWrongType_isAsGoodAsNone_andTheRestAreKept() {
        file.putBoolean("voice", true).putString("voiceChosen", "yes").putString("soundOn", "no")
                .putBoolean("vibrationOn", false).putInteger("textSize", 3).flush();
        Settings settings = reload();
        assertEquals(Voice.ENGLISH, settings.voice());
        assertFalse(settings.voiceChosen());
        assertTrue(settings.soundOn());
        assertFalse(settings.vibrationOn(), "a good one is kept");
        assertNull(settings.textSize());
        save(settings.withVoice(Voice.TANGLISH));
        assertEquals(Voice.TANGLISH, reload().voice(), "the next choice writes over the bad ones");
    }

    private void save(Settings settings) {
        new PreferencesSettings(file).save(settings);
    }

    private Settings reload() {
        file = file.afterARestart();
        return new PreferencesSettings(file).load();
    }
}
