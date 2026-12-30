package io.github.rameshkumark24.bazaarboss.core.report;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.platform.AppVersions;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The crash notes (PRD F19; TRD §4.6, §4.7, flag 7): what one says, the three kept, and the crash passed on. */
class CrashNotesTest {

    private static final AppVersions VERSIONS = new AppVersions(7, "1.0.2", "Android 16 (API 36)");

    @TempDir
    File files;

    /** Every word before the stack trace: the time, the versions, and nothing about the phone or the player. */
    @Test
    void aNoteSaysWhenWhichVersionsAndWhereInTheCode() {
        String note = CrashNotes.text(new IllegalStateException("no card"), 1_767_083_451_000L, VERSIONS, 1);
        assertTrue(note.startsWith("Time: 1767083451000 (UTC ms)\nApp 1.0.2 (7)\nSave format 1\nAndroid 16 (API 36)\n"
                + "java.lang.IllegalStateException: no card\n  at " + CrashNotesTest.class.getName() + "."), note);
        assertFalse(note.contains("\t") || note.contains("\r"), "the game's fonts have no tabs");
    }

    @Test
    void aCausesTraceIsInTheNoteToo() {
        String note = CrashNotes.text(new IllegalStateException("outer", new IOException("inner")), 0, VERSIONS, 1);
        assertTrue(note.contains("\nCaused by: java.io.IOException: inner\n"), note);
    }

    @Test
    void withNoCrashThereIsNoNote() throws IOException {
        assertNull(new CrashNotes(files).newest());
        assertFalse(CrashNotes.folder(files).exists(), "looking makes nothing");
    }

    @Test
    void theLastThreeAreKept_newestFirst() throws IOException {
        CrashNotes notes = new CrashNotes(files);
        for (int n = 1; n <= 5; n++) {
            notes.write("crash " + n);
            assertEquals("crash " + n, notes.newest());
        }
        assertArrayEquals(new String[] {"crash-1.txt", "crash-2.txt", "crash-3.txt"}, sorted());
        assertEquals("crash 4", read("crash-2.txt"));
        assertEquals("crash 3", read("crash-3.txt"));
    }

    @Test
    void aLongNoteIsCutAt16Kb_afterAWholeCharacter() throws IOException {
        StringBuilder tooLong = new StringBuilder("x");
        while (tooLong.length() < CrashNotes.MAX_BYTES) {
            tooLong.append('₹');
        }
        CrashNotes notes = new CrashNotes(files);
        notes.write(tooLong.toString());
        long bytes = new File(CrashNotes.folder(files), "crash-1.txt").length();
        assertTrue(bytes <= CrashNotes.MAX_BYTES && bytes > CrashNotes.MAX_BYTES - 3, bytes + " bytes");
        assertTrue(notes.newest().endsWith("₹"), "no half character");
    }

    /** The phone died as it was written: the one before it is offered instead. */
    @Test
    void anEmptyNoteDoesntCount() throws IOException {
        CrashNotes notes = new CrashNotes(files);
        notes.write("the one before");
        notes.write("");
        assertEquals("the one before", notes.newest());
    }

    @Test
    void aCrashLeavesItsNote_thenGoesToAndroidsHandler() throws IOException {
        List<Throwable> passedOn = new ArrayList<>();
        CrashNotes notes = new CrashNotes(files);
        Throwable crash = new StackOverflowError("deep");
        new CrashHandler(notes, VERSIONS, (thread, thrown) -> {
            passedOn.add(thrown);
            assertTrue(CrashNotes.folder(files).isDirectory(), "the note is written first");
        }).uncaughtException(Thread.currentThread(), crash);
        assertEquals(1, passedOn.size());
        assertSame(crash, passedOn.get(0));
        assertTrue(notes.newest().contains("java.lang.StackOverflowError: deep"), notes.newest());
    }

    /** A full phone: a file stands where the folder should be, so nothing can be written. */
    @Test
    void aCrashIsPassedOnEvenWhenItsNoteCantBeWritten() throws IOException {
        Files.write(CrashNotes.folder(files).toPath(), new byte[1]);
        List<Throwable> passedOn = new ArrayList<>();
        Throwable crash = new IllegalStateException("first");
        new CrashHandler(new CrashNotes(files), VERSIONS, (thread, thrown) -> passedOn.add(thrown))
                .uncaughtException(Thread.currentThread(), crash);
        assertSame(crash, passedOn.get(0));
        assertEquals(1, crash.getSuppressed().length, "why there's no note goes with it");
    }

    /** A launcher made again in the same process (LC-2) doesn't stack a second one. */
    @Test
    void itsInstalledOnce_inFrontOfTheHandlerThatWasThere() {
        Thread.UncaughtExceptionHandler before = Thread.getDefaultUncaughtExceptionHandler();
        try {
            CrashHandler.install(files, VERSIONS);
            Thread.UncaughtExceptionHandler ours = Thread.getDefaultUncaughtExceptionHandler();
            assertTrue(ours instanceof CrashHandler);
            CrashHandler.install(files, VERSIONS);
            assertSame(ours, Thread.getDefaultUncaughtExceptionHandler());
        } finally {
            Thread.setDefaultUncaughtExceptionHandler(before);
        }
    }

    private String[] sorted() {
        String[] names = CrashNotes.folder(files).list();
        Arrays.sort(names);
        return names;
    }

    private String read(String name) throws IOException {
        return new String(Files.readAllBytes(new File(CrashNotes.folder(files), name).toPath()),
                StandardCharsets.UTF_8);
    }
}
