package io.github.rameshkumark24.bazaarboss.logic.testing;

import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFiles;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

/** The save's files, in memory (LLD §3.2). It can also fail a read on cue. */
public final class MemorySaveFiles implements SaveFiles {

    private final Map<Slot, byte[]> files = new EnumMap<>(Slot.class);
    private boolean failReads;

    public MemorySaveFiles put(Slot slot, byte[] bytes) {
        files.put(slot, bytes.clone());
        return this;
    }

    public MemorySaveFiles failReads() {
        failReads = true;
        return this;
    }

    @Override
    public byte[] read(Slot slot) throws IOException {
        if (failReads) {
            throw new IOException("the disk said no");
        }
        byte[] bytes = files.get(slot);
        if (bytes == null) {
            throw new FileNotFoundException(slot.toString());
        }
        return bytes.clone();
    }

    @Override
    public boolean exists(Slot slot) {
        return files.containsKey(slot);
    }

    @Override
    public void moveToBroken(Slot slot) {
        files.remove(slot);
    }
}
