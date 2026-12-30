package io.github.rameshkumark24.bazaarboss.core.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.platform.AppVersions;
import org.junit.jupiter.api.Test;

/** A report's exact words (PRD F19; TRD §5.3): all of what's sent, and nothing else. The player's line is always last. */
class ReportTest {

    private static final AppVersions VERSIONS = new AppVersions(7, "1.0.2", "Android 15 (API 35)");

    @Test
    void aBug() {
        Report report = report(Report.Reason.BUG);
        assertEquals("Bazaar Boss: a bug", report.subject());
        assertEquals("Reason: a bug\n"
                + "App 1.0.2 (7)\n"
                + "Save format 1\n"
                + "Android 15 (API 35)\n"
                + "\n"
                + "What happened: ", report.body());
    }

    /** LLD §4.3: what the loader found, which is about the file; never the save itself. */
    @Test
    void lostProgress_saysWhatTheLoaderFound() {
        Report report = report(Report.Reason.LOST_PROGRESS).found("game: the checksum is wrong");
        assertEquals("Bazaar Boss: lost progress", report.subject());
        assertEquals("Reason: lost progress\n"
                + "App 1.0.2 (7)\n"
                + "Save format 1\n"
                + "Android 15 (API 35)\n"
                + "The load found: game: the checksum is wrong\n"
                + "\n"
                + "What happened: ", report.body());
        assertFalse(report(Report.Reason.LOST_PROGRESS).found(null).body().contains("The load found"),
                "a load that found nothing wrong says nothing");
        assertFalse(report(Report.Reason.BUG).found("game: the checksum is wrong").body().contains("checksum"),
                "it's for lost progress alone");
    }

    /** F19 AC4: the line's ID, and its words as the player saw them. */
    @Test
    void aLine() {
        Report report = report(Report.Reason.LINE).line("mood_calm.m", "Seri, sollunga.");
        assertEquals("Bazaar Boss: a line that offends", report.subject());
        assertEquals("Reason: a line that offends\n"
                + "Line: mood_calm.m \"Seri, sollunga.\"\n"
                + "App 1.0.2 (7)\n"
                + "Save format 1\n"
                + "Android 15 (API 35)\n"
                + "\n"
                + "What happened: ", report.body());
    }

    /** F19 AC3: the crash note is there only once it's ticked, and the player's own line still comes after it. */
    @Test
    void theCrashNote_onlyWhenTicked_beforeThePlayersLine() {
        String note = "Time: 5 (UTC ms)\njava.lang.IllegalStateException: gone\n  at A.b(A.java:1)\n";
        assertFalse(report(Report.Reason.BUG).crashNote(null).body().contains("Crash note"));
        String body = report(Report.Reason.BUG).crashNote(note).body();
        assertTrue(body.endsWith("Android 15 (API 35)\n"
                + "\n"
                + "Crash note:\n"
                + "Time: 5 (UTC ms)\n"
                + "java.lang.IllegalStateException: gone\n"
                + "  at A.b(A.java:1)\n"
                + "\n"
                + "What happened: "), body);
    }

    private static Report report(Report.Reason reason) {
        return new Report(reason, VERSIONS, 1);
    }
}
