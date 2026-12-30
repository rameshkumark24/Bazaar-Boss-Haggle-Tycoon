package io.github.rameshkumark24.bazaarboss.core.report;

import io.github.rameshkumark24.bazaarboss.core.platform.AppVersions;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;

/**
 * The notes the last crashes left (PRD F19; TRD §4.6): {@code files/crash/crash-1.txt}, the newest, to
 * {@code crash-3.txt}. Each says when, which versions and where in the code: no IDs, no phone model, nothing about the
 * player. They stay on the phone, and Android never backs them up. One leaves only inside a report, once the player has
 * read it and ticked it.
 */
public final class CrashNotes {

    static final int KEPT = 3;
    /** A note's limit, in bytes (TRD §0). A long stack trace is cut: the top of it says where it happened. */
    static final int MAX_BYTES = 16 * 1024;

    private final File folder;

    /** @param filesDir the app's private files folder */
    public CrashNotes(File filesDir) {
        folder = folder(filesDir);
    }

    /** Where they are: Start over deletes it (F17). */
    public static File folder(File filesDir) {
        return new File(filesDir, "crash");
    }

    /** The note for this crash. Its lines are indented with spaces: the game's fonts, and Gmail, have no tabs. */
    static String text(Throwable crash, long nowMs, AppVersions versions, int saveFormat) {
        StringWriter trace = new StringWriter();
        crash.printStackTrace(new PrintWriter(trace, true));
        return "Time: " + nowMs + " (UTC ms)\nApp " + versions.shown() + "\nSave format " + saveFormat + "\n"
                + versions.system + "\n" + trace.toString().replace("\r\n", "\n").replace("\t", "  ");
    }

    /** Keeps this note as the newest, and the two before it. */
    void write(String note) throws IOException {
        if (!folder.isDirectory() && !folder.mkdirs()) {
            throw new IOException("couldn't make " + folder);
        }
        for (int n = KEPT; n > 1; n--) {
            if (file(n - 1).isFile()) {
                // One that won't move is written over: the newest matters most.
                file(n).delete();
                file(n - 1).renameTo(file(n));
            }
        }
        try (OutputStream out = new FileOutputStream(file(1))) {
            out.write(cut(note));
        }
    }

    /** The newest note, or null with none. One the phone cut short to nothing doesn't count. */
    public String newest() throws IOException {
        for (int n = 1; n <= KEPT; n++) {
            if (file(n).length() > 0) {
                return read(file(n));
            }
        }
        return null;
    }

    private File file(int n) {
        return new File(folder, "crash-" + n + ".txt");
    }

    /** At most {@link #MAX_BYTES} of it, ending with a whole character. */
    private static byte[] cut(String note) {
        byte[] bytes = note.getBytes(StandardCharsets.UTF_8);
        if (bytes.length <= MAX_BYTES) {
            return bytes;
        }
        int end = MAX_BYTES;
        while ((bytes[end] & 0xC0) == 0x80) {
            end--;
        }
        byte[] kept = new byte[end];
        System.arraycopy(bytes, 0, kept, 0, end);
        return kept;
    }

    private static String read(File file) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        try (InputStream in = new FileInputStream(file)) {
            for (int n = in.read(buffer); n > 0 && bytes.size() < MAX_BYTES; n = in.read(buffer)) {
                bytes.write(buffer, 0, n);
            }
        }
        return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
    }
}
