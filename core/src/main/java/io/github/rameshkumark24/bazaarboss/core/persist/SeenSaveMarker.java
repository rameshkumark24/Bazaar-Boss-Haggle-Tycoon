package io.github.rameshkumark24.bazaarboss.core.persist;

import java.io.File;
import java.io.IOException;

/**
 * The {@code seen-save} marker (TRD §4.10 step 5): an empty file in Android's no-backup folder, which Auto Backup
 * never copies. A good save without it arrived through a restore onto this install, so Welcome back shows once.
 * Every launch with a game writes it. It holds nothing about the player (PRD's data table, launch markers).
 */
public final class SeenSaveMarker {

    static final String NAME = "seen-save";

    private final File folder;
    private final File file;

    public SeenSaveMarker(File noBackupDir) {
        folder = noBackupDir;
        file = new File(noBackupDir, NAME);
    }

    /** Whether a save has been loaded or made on this install before. */
    public boolean present() {
        return file.isFile();
    }

    /** Marks this install as having had a save. Writing it twice is the same as once. */
    public void write() throws IOException {
        if (file.isFile()) {
            return;
        }
        if (!folder.isDirectory() && !folder.mkdirs()) {
            throw new IOException("couldn't make " + folder);
        }
        if (!file.createNewFile() && !file.isFile()) {
            throw new IOException("couldn't write " + file);
        }
    }
}
