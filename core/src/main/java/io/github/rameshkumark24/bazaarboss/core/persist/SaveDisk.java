package io.github.rameshkumark24.bazaarboss.core.persist;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * The three disk steps of one commit (TRD §4.10), in order, on the writer's thread. Kept apart so the
 * kill-point tests can stop a commit between any two of them (LLD §7.2).
 */
public interface SaveDisk {

    /** Step 1: the document's bytes go into the temp file, replacing any leftover one. */
    void writeTemp(byte[] document) throws IOException;

    /** Step 2: fsync, then close: the bytes are on the storage, not just in a buffer. */
    void syncTemp() throws IOException;

    /** Step 3: the temp file replaces the save, atomically. False if the rename failed (SV-4). */
    boolean replaceSave() throws IOException;

    /**
     * The backups' rotation, between commits (TRD §4.10; SV-8): {@code bak2 ← bak1}, then {@code bak1 ← game},
     * each through a temp file and a rename. With {@code onlyIfChanged}, as at load, nothing moves when the save
     * is the same as {@code bak1}. True if it rotated. A backup is never deleted to make room.
     */
    boolean rotateBackups(boolean onlyIfChanged) throws IOException;

    /**
     * Start over (F17; LC-4): these folders, then everything in the save's, {@code game.json} last. A process that
     * dies midway leaves the old game whole or gone: with the backups deleted first, none of them brings it back.
     * Anything the phone won't delete is an error, and what's left stays.
     */
    void wipe(List<File> folders) throws IOException;
}
