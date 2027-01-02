package io.github.rameshkumark24.bazaarboss.core.settings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import io.github.rameshkumark24.bazaarboss.core.persist.Settings;
import io.github.rameshkumark24.bazaarboss.core.platform.AppVersions;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** v1's Settings (PRD F16; BUILD-PLAN Phases 7, 21 and 22): the rows, each with its value now, and what a tap does. */
class SettingsRowsTest {

    @BeforeEach
    void english() {
        Content.useVoice(Voice.ENGLISH);
    }

    /** F16's list, in its order. */
    @Test
    void everyRowInOrder() {
        List<String> titles = new ArrayList<>();
        for (SettingsRows.Row row : rows(Settings.FRESH, TextSize.M)) {
            titles.add(row.title);
        }
        assertEquals(Arrays.asList("Voice", "Sound", "Vibration", "Deepu the genie", "Text size", "Privacy policy",
                "Terms", "Credits & licences", "App version", "Save version", "Share my stats", "Report a problem",
                "Start over"), titles);
    }

    /** F16 AC2: each setting says what it is now, in English, whatever the voice (PRD §7.7). */
    @Test
    void eachSettingShowsItsValue() {
        assertEquals("On. Tap to mute.", row("Sound", Settings.FRESH, TextSize.M).caption);
        assertEquals("On. Tap to turn off.", row("Vibration", Settings.FRESH, TextSize.M).caption);
        Settings changed = Settings.FRESH.withVoice(Voice.HINGLISH).withSound(false).withVibration(false)
                .withGenie(false);
        assertEquals("Hinglish. Tap to change.", row("Voice", changed, TextSize.M).caption);
        assertEquals("Off. Tap to turn on.", row("Sound", changed, TextSize.M).caption);
        assertEquals("Off. Tap to turn on.", row("Vibration", changed, TextSize.M).caption);
        assertEquals("On. Tap to turn off.", row("Deepu the genie", Settings.FRESH, TextSize.M).caption);
        assertEquals("Off. Tap to turn on.", row("Deepu the genie", changed, TextSize.M).caption);
        assertEquals("Extra large. Tap to change.", row("Text size", changed, TextSize.XL).caption);
    }

    @Test
    void eachSettingHasItsOwnTap() {
        assertEquals(SettingsRows.Tap.VOICE, row("Voice", Settings.FRESH, TextSize.M).tap);
        assertEquals(SettingsRows.Tap.SOUND, row("Sound", Settings.FRESH, TextSize.M).tap);
        assertEquals(SettingsRows.Tap.VIBRATION, row("Vibration", Settings.FRESH, TextSize.M).tap);
        assertEquals(SettingsRows.Tap.GENIE, row("Deepu the genie", Settings.FRESH, TextSize.M).tap);
        assertEquals(SettingsRows.Tap.TEXT_SIZE, row("Text size", Settings.FRESH, TextSize.M).tap);
        assertEquals(SettingsRows.Tap.CREDITS, row("Credits & licences", Settings.FRESH, TextSize.M).tap);
    }

    /** Phase 7's CODE test: the view shows the app's version and the save's (F16 AC4). */
    @Test
    void theViewShowsBothVersions() {
        SettingsRows.Row app = row("App version", Settings.FRESH, TextSize.M);
        assertEquals("0.0.1 (1)", app.caption);
        assertNull(app.url, "a version only shows; it opens nothing");
        assertEquals(SettingsRows.Tap.NONE, app.tap);
        SettingsRows.Row save = row("Save version", Settings.FRESH, TextSize.M);
        assertEquals("1", save.caption);
        assertNull(save.url);
        assertEquals(SettingsRows.Tap.NONE, save.tap);
    }

    /** TRD §5.4, §6.1: the addresses every build carries, which are never moved. */
    @Test
    void thePagesOpenTheirPermanentAddresses() {
        SettingsRows.Row privacy = row("Privacy policy", Settings.FRESH, TextSize.M);
        assertEquals("https://rameshkumark24.github.io/bazaar-boss/privacy/", privacy.url);
        assertEquals("Opens in your browser", privacy.caption);
        assertEquals(SettingsRows.Tap.PAGE, privacy.tap);
        SettingsRows.Row terms = row("Terms", Settings.FRESH, TextSize.M);
        assertEquals("https://rameshkumark24.github.io/bazaar-boss/terms/", terms.url);
        assertEquals(SettingsRows.Tap.PAGE, terms.tap);
    }

    /** F18: a tap shows the stats; nothing is sent from the row itself. */
    @Test
    void shareMyStatsShowsThemFirst() {
        SettingsRows.Row stats = row("Share my stats", Settings.FRESH, TextSize.M);
        assertEquals("Your game numbers, as text", stats.caption);
        assertEquals(SettingsRows.Tap.STATS, stats.tap);
        assertNull(stats.url, "it opens no page");
    }

    /** F19 AC1: a tap asks why first; nothing is sent from the row itself. */
    @Test
    void reportAProblemAsksWhyFirst() {
        SettingsRows.Row report = row("Report a problem", Settings.FRESH, TextSize.M);
        assertEquals("Write to us by email", report.caption);
        assertEquals(SettingsRows.Tap.REPORT, report.tap);
        assertNull(report.url, "it opens no page");
    }

    private static List<SettingsRows.Row> rows(Settings now, TextSize size) {
        return SettingsRows.of(now, size, new AppVersions(1, "0.0.1", "Android 16 (API 36)"),
                Game.saveFormat());
    }

    private static SettingsRows.Row row(String title, Settings now, TextSize size) {
        for (SettingsRows.Row row : rows(now, size)) {
            if (row.title.equals(title)) {
                return row;
            }
        }
        throw new AssertionError("no row called " + title);
    }
}
