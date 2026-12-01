package io.github.rameshkumark24.bazaarboss.core.persist;

import java.io.IOException;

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
}
