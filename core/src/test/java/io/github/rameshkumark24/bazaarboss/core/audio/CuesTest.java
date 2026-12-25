package io.github.rameshkumark24.bazaarboss.core.audio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.persist.PreferencesSettings;
import io.github.rameshkumark24.bazaarboss.core.platform.Sfx;
import io.github.rameshkumark24.bazaarboss.core.platform.SoundId;
import io.github.rameshkumark24.bazaarboss.core.settings.PlayerSettings;
import io.github.rameshkumark24.bazaarboss.core.testing.MapPreferences;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** What the two settings let through (PRD F14 AC2, AC3; DESIGN §4). */
class CuesTest {

    private final List<Object> heard = new ArrayList<>();
    private final List<Integer> pulses = new ArrayList<>();
    private MapPreferences file = new MapPreferences();
    private PlayerSettings settings;
    private Cues cues;

    @BeforeEach
    void launch() {
        file = file.afterARestart();
        settings = new PlayerSettings(new PreferencesSettings(file), voice -> { });
        cues = new Cues(settings, new Sfx() {
            @Override
            public void play(SoundId sound) {
                heard.add(sound);
            }

            @Override
            public void stopAll() {
                heard.add("stop");
            }
        }, pulses::add);
    }

    @Test
    void aNewPlayer_hearsAndFeelsADeal() {
        cues.happened(Cue.DEAL);
        assertEquals(Collections.<Object>singletonList(SoundId.DEAL), heard);
        assertEquals(Collections.singletonList(25), pulses);
    }

    /** AC2: what's playing stops at once, nothing plays after, and nothing after a relaunch either. */
    @Test
    void muted_everySoundStopsAtOnce_andStaysOffAfterARelaunch() {
        settings.setSound(false);
        assertEquals(Collections.<Object>singletonList("stop"), heard);
        all();
        launch();
        all();
        assertEquals(Collections.<Object>singletonList("stop"), heard);
        assertTrue(pulses.size() > 0, "mute is only the sound's: the vibration has its own setting");
        settings.setSound(true);
        cues.happened(Cue.BID);
        assertEquals(Arrays.<Object>asList("stop", SoundId.BID), heard, "sound back on stops nothing");
    }

    /** AC3: the phone never vibrates for the game. */
    @Test
    void vibrationOff_nothingIsFelt_andEverythingIsHeard() {
        settings.setVibration(false);
        all();
        launch();
        all();
        assertEquals(Collections.emptyList(), pulses);
        assertEquals(2 * Cue.values().length, heard.size());
    }

    /** DESIGN §4: a deal closes, an auction is won, a tier-up; 20 to 30 ms. */
    @Test
    void onlyThreeMomentsAreFelt() {
        EnumSet<Cue> felt = EnumSet.noneOf(Cue.class);
        for (Cue cue : Cue.values()) {
            if (cue.felt()) {
                felt.add(cue);
            }
        }
        assertEquals(EnumSet.of(Cue.DEAL, Cue.LOT_WON, Cue.TIER_UP), felt);
        assertTrue(Cues.PULSE_MS >= 20 && Cues.PULSE_MS <= 30);
    }

    @Test
    void everySoundHasItsMoment_andItsOwnFile() {
        EnumSet<SoundId> used = EnumSet.noneOf(SoundId.class);
        for (Cue cue : Cue.values()) {
            used.add(cue.sound());
        }
        assertEquals(EnumSet.allOf(SoundId.class), used);
        assertEquals(SoundId.values().length,
                Arrays.stream(SoundId.values()).map(SoundId::path).distinct().count());
    }

    private void all() {
        for (Cue cue : Cue.values()) {
            cues.happened(cue);
        }
    }
}
