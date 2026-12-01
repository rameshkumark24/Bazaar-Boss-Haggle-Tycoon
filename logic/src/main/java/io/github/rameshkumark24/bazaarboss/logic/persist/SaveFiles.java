package io.github.rameshkumark24.bazaarboss.logic.persist;

import java.io.IOException;

/** The save's files, as bytes (LLD §3.1). core.persist.FileSaveFiles implements it; tests use a fake. */
public interface SaveFiles {

    /** The save and its two backups (TRD §4.10). The slice uses only the game file; backups arrive in Phase 13. */
    enum Slot {
        GAME,
        BAK1,
        BAK2
    }

    byte[] read(Slot slot) throws IOException;

    boolean exists(Slot slot);

    /** Moves an unreadable file aside, into broken/, so nothing loads it again (TRD §4.10). */
    void moveToBroken(Slot slot) throws IOException;
}
