package io.github.rameshkumark24.bazaarboss.core.report;

import io.github.rameshkumark24.bazaarboss.core.platform.AppVersions;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import java.io.File;

/**
 * Leaves a note when the game crashes, on whichever thread (F19; LLD §4.2), then hands the crash to Android's own
 * handler, which shows its dialog, ends the process and tells Android vitals (TRD §4.7, flag 7). It's in place before
 * the game starts, so a crash while loading leaves a note too (SV-6).
 */
public final class CrashHandler implements Thread.UncaughtExceptionHandler {

    private final CrashNotes notes;
    private final AppVersions versions;
    /** Android's, or null where there's none: a test's. */
    private final Thread.UncaughtExceptionHandler next;

    CrashHandler(CrashNotes notes, AppVersions versions, Thread.UncaughtExceptionHandler next) {
        this.notes = notes;
        this.versions = versions;
        this.next = next;
    }

    /** In front of Android's handler, once per process: a launcher made again finds it there. */
    public static void install(File filesDir, AppVersions versions) {
        Thread.UncaughtExceptionHandler now = Thread.getDefaultUncaughtExceptionHandler();
        if (!(now instanceof CrashHandler)) {
            Thread.setDefaultUncaughtExceptionHandler(new CrashHandler(new CrashNotes(filesDir), versions, now));
        }
    }

    @Override
    public void uncaughtException(Thread thread, Throwable crash) {
        try {
            notes.write(CrashNotes.text(crash, System.currentTimeMillis(), versions, Game.saveFormat()));
        } catch (Throwable noNote) {
            // Allowed here (LLD §4.4): a full phone, or no memory left. The crash itself must still be passed on.
            if (noNote != crash) {
                crash.addSuppressed(noNote);
            }
        } finally {
            if (next != null) {
                next.uncaughtException(thread, crash);
            }
        }
    }
}
