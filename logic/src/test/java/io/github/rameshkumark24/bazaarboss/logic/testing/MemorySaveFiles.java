package io.github.rameshkumark24.bazaarboss.logic.testing;

import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFiles;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The save's files, in memory (LLD §3.2). It can also fail a read on cue, and it remembers the loading marker,
 * each file the loader began, and what it moved into broken/.
 */
public final class MemorySaveFiles implements SaveFiles {

    private final Map<Slot, byte[]> files = new EnumMap<>(Slot.class);
    private final Map<Slot, Long> writtenAt = new EnumMap<>(Slot.class);
    private final List<String> began = new ArrayList<>();
    private final List<Slot> broken = new ArrayList<>();
    private boolean failReads;
    private LoadingMarker marker;

    public MemorySaveFiles put(Slot slot, byte[] bytes) {
        files.put(slot, bytes.clone());
        return this;
    }

    /** When the file was last written, for the restored-backup card. */
    public MemorySaveFiles writtenAt(Slot slot, long utcMs) {
        writtenAt.put(slot, utcMs);
        return this;
    }

    public MemorySaveFiles failReads() {
        failReads = true;
        return this;
    }

    /** As if the last launch died while this marker stood: "game", "game-again", "bak1" or "bak2" (SV-6). */
    public MemorySaveFiles diedLoading(String text) {
        marker = LoadingMarker.read(text);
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
    public long writtenAtMs(Slot slot) {
        Long at = writtenAt.get(slot);
        return at == null ? 0 : at;
    }

    @Override
    public void moveToBroken(Slot slot) {
        if (files.remove(slot) != null) {
            broken.add(slot);
        }
    }

    @Override
    public LoadingMarker interruptedLoad() {
        return marker;
    }

    @Override
    public void beginLoad(LoadingMarker marker) {
        this.marker = marker;
        began.add(marker.text());
    }

    /** What the marker said for each file the loader began, in order. */
    public List<String> began() {
        return new ArrayList<>(began);
    }

    /** What went into broken/, in order. */
    public List<Slot> broken() {
        return new ArrayList<>(broken);
    }

    /** The file's bytes now, or null: for checking a file was left exactly as it was. */
    public byte[] bytes(Slot slot) {
        byte[] bytes = files.get(slot);
        return bytes == null ? null : Arrays.copyOf(bytes, bytes.length);
    }
}
