package io.github.rameshkumark24.bazaarboss.logic.persist;

import java.io.IOException;

/** The save's files, as bytes (LLD §3.1). core.persist.FileSaveFiles implements it; tests use a fake. */
public interface SaveFiles {

    /** The save and its two backups, in the order a launch tries them (TRD §4.10). */
    enum Slot {
        GAME,
        BAK1,
        BAK2
    }

    byte[] read(Slot slot) throws IOException;

    boolean exists(Slot slot);

    /** When the file was last written, in ms since the epoch: the restored-backup card's time (F15 AC3). */
    long writtenAtMs(Slot slot);

    /** Moves an unreadable file aside, into broken/, so nothing loads it again (TRD §4.10). */
    void moveToBroken(Slot slot) throws IOException;

    /**
     * The file a launch was loading when it died, from the loading marker, or null (SV-6; TRD §4.10 step 0). A
     * marker that can't be read names the save itself.
     */
    Slot interruptedLoad();

    /** Writes the loading marker, naming the file about to be loaded; the game clears it after its first frame. */
    void beginLoad(Slot slot) throws IOException;
}
