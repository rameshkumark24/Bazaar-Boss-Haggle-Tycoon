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
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** What the two settings let through (PRD F14 AC2, AC3; DESIGN §4). */
class CuesTest {

    private final List<Object> heard = new ArrayList<>();
    private final List<Float> pitches = new ArrayList<>();
    private final List<Integer> pulses = new ArrayList<>();
    private long now;
    private MapPreferences file = new MapPreferences();
    private PlayerSettings settings;
    private Cues cues;

    @BeforeEach
    void launch() {
        file = file.afterARestart();
        settings = new PlayerSettings(new PreferencesSettings(file), voice -> { });
        cues = new Cues(settings, new Sfx() {
            @Override
            public void play(SoundId sound, float pitch) {
                heard.add(sound);
                pitches.add(pitch);
            }

            @Override
            public void stopAll() {
                heard.add("stop");
            }
        }, pulses::add, () -> now);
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

    /** F23 AC1's sound: however fast the slider's dragged, its ticks leave room for each other, and for the rest. */
    @Test
    void theSlider_ticksAtMostEvery45ms_higherTheBetterThePrice() {
        for (now = 0; now < 1000; now += 5) {
            cues.slid(now / 1000f);
        }
        assertEquals(Collections.nCopies(23, SoundId.STEP), heard);
        for (int i = 1; i < pitches.size(); i++) {
            assertTrue(pitches.get(i) > pitches.get(i - 1), "tick " + i);
        }
        assertTrue(pitches.get(0) > 0.5f && pitches.get(22) < 2, "within what every phone can play");
    }

    /** Paper and wood vary a little; a note is always in tune, or two at once would clash. */
    @Test
    void onlyTheThingsHeardAllDay_vary() {
        for (Cue cue : Cue.values()) {
            for (int i = 0; i < 5; i++) {
                cues.happened(cue);
            }
        }
        for (int i = 0; i < heard.size(); i++) {
            SoundId sound = (SoundId) heard.get(i);
            assertTrue(sound.varies() ? Math.abs(pitches.get(i) - 1) <= 0.05f : pitches.get(i) == 1, sound.toString());
        }
        assertEquals(EnumSet.of(SoundId.OFFER, SoundId.BID, SoundId.RIVAL_BID, SoundId.ITEM_OUT),
                Arrays.stream(SoundId.values()).filter(SoundId::varies)
                        .collect(Collectors.toCollection(() -> EnumSet.noneOf(SoundId.class))));
    }

    @Test
    void aBetterBargain_hasMoreOfTheTune() {
        assertEquals(Arrays.asList(Cue.DEAL, Cue.DEAL_1, Cue.DEAL_2, Cue.DEAL_3),
                Arrays.asList(Cue.deal(0), Cue.deal(1), Cue.deal(2), Cue.deal(3)));
        assertEquals(Collections.singletonList(SoundId.DEAL), Cue.DEAL.sounds(), "a deal that gave something away");
        assertEquals(Arrays.asList(SoundId.DEAL, SoundId.MARIGOLDS_3), Cue.DEAL_3.sounds());
    }

    /** AC3: the phone never vibrates for the game. */
    @Test
    void vibrationOff_nothingIsFelt_andEverythingIsHeard() {
        settings.setVibration(false);
        all();
        launch();
        all();
        assertEquals(Collections.emptyList(), pulses);
        assertEquals(2 * Arrays.stream(Cue.values()).mapToInt(cue -> cue.sounds().size()).sum(), heard.size());
    }

    /** DESIGN §4: a deal closes, however good, an auction is won, a tier-up; 20 to 30 ms. */
    @Test
    void onlyThreeMomentsAreFelt() {
        EnumSet<Cue> felt = EnumSet.noneOf(Cue.class);
        for (Cue cue : Cue.values()) {
            if (cue.felt()) {
                felt.add(cue);
            }
        }
        assertEquals(EnumSet.of(Cue.DEAL, Cue.DEAL_1, Cue.DEAL_2, Cue.DEAL_3, Cue.LOT_WON, Cue.TIER_UP), felt);
        assertTrue(Cues.PULSE_MS >= 20 && Cues.PULSE_MS <= 30);
    }

    @Test
    void everySoundHasItsMoment_andItsOwnFile() {
        EnumSet<SoundId> used = EnumSet.of(SoundId.STEP);
        for (Cue cue : Cue.values()) {
            used.addAll(cue.sounds());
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
