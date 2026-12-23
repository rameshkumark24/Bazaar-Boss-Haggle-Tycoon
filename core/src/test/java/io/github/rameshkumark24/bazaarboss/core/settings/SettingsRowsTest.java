package io.github.rameshkumark24.bazaarboss.core.settings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import io.github.rameshkumark24.bazaarboss.core.platform.AppVersions;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** v1's Settings (PRD F16; BUILD-PLAN Phase 7): the two pages, then both versions (F16 AC4). */
class SettingsRowsTest {

    @BeforeEach
    void english() {
        Content.useVoice(Voice.ENGLISH);
    }

    /** Phase 7's CODE test: the view shows the app's version and the save's. */
    @Test
    void theViewShowsBothVersions() {
        List<SettingsRows.Row> rows = SettingsRows.of(new AppVersions(1, "0.0.1"), Game.saveFormat());
        assertEquals("App version", rows.get(2).title);
        assertEquals("0.0.1 (1)", rows.get(2).caption);
        assertEquals("Save version", rows.get(3).title);
        assertEquals("1", rows.get(3).caption);
        assertNull(rows.get(2).url, "a version only shows; it opens nothing");
        assertNull(rows.get(3).url);
    }

    /** TRD §5.4, §6.1: the addresses every build carries, which are never moved. */
    @Test
    void thePagesOpenTheirPermanentAddresses() {
        List<SettingsRows.Row> rows = SettingsRows.of(new AppVersions(1, "0.0.1"), 1);
        assertEquals(5, rows.size());
        assertEquals("Privacy policy", rows.get(0).title);
        assertEquals("https://rameshkumark24.github.io/bazaar-boss/privacy/", rows.get(0).url);
        assertEquals("Terms", rows.get(1).title);
        assertEquals("https://rameshkumark24.github.io/bazaar-boss/terms/", rows.get(1).url);
        assertEquals("Opens in your browser", rows.get(0).caption);
        assertEquals(SettingsRows.Tap.PAGE, rows.get(0).tap);
        assertEquals(SettingsRows.Tap.PAGE, rows.get(1).tap);
    }

    /** F18: after the versions, as PRD F16 lists it. A tap shows the stats; nothing is sent from the row itself. */
    @Test
    void shareMyStatsShowsThemFirst() {
        SettingsRows.Row stats = SettingsRows.of(new AppVersions(1, "0.0.1"), 1).get(4);
        assertEquals("Share my stats", stats.title);
        assertEquals("Your game numbers, as text", stats.caption);
        assertEquals(SettingsRows.Tap.STATS, stats.tap);
        assertNull(stats.url, "it opens no page");
    }
}
