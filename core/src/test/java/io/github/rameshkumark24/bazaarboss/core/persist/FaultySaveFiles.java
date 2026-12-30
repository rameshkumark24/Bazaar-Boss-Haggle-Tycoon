package io.github.rameshkumark24.bazaarboss.core.persist;

import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFiles;
import java.io.IOException;

/**
 * The save's real files (LLD §7.3), breaking on cue: the loading marker that can't be written, as on a full disk,
 * and a file that won't move into broken/. Everything else is {@link FileSaveFiles} itself.
 */
final class FaultySaveFiles implements SaveFiles {

    private final FileSaveFiles real;
    private String markerFailure;
    private boolean movesFail;

    FaultySaveFiles(SaveFolder folder) {
        this.real = new FileSaveFiles(folder);
    }

    /** The marker's write fails with this message, as ENOSPC does. */
    FaultySaveFiles failMarkerWrites(String message) {
        markerFailure = message;
        return this;
    }

    FaultySaveFiles failMoves() {
        movesFail = true;
        return this;
    }

    @Override
    public byte[] read(Slot slot) throws IOException {
        return real.read(slot);
    }

    @Override
    public boolean exists(Slot slot) {
        return real.exists(slot);
    }

    @Override
    public long writtenAtMs(Slot slot) {
        return real.writtenAtMs(slot);
    }

    @Override
    public void moveToBroken(Slot slot) throws IOException {
        if (movesFail) {
            throw new IOException("couldn't move " + slot);
        }
        real.moveToBroken(slot);
    }

    @Override
    public LoadingMarker interruptedLoad() {
        return real.interruptedLoad();
    }

    @Override
    public void beginLoad(LoadingMarker marker) throws IOException {
        if (markerFailure != null) {
            throw new IOException(markerFailure);
        }
        real.beginLoad(marker);
    }
}
