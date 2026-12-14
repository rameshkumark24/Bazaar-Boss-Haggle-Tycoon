package io.github.rameshkumark24.bazaarboss.core.persist;

import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFiles;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * The save's files, read as bytes for logic's loader (LLD §3.1), and the loading marker it writes before each
 * one (SV-6). Writing the save and its backups is the SaveWriter's alone.
 */
public final class FileSaveFiles implements SaveFiles {

    /** Far above the save's 50 KB (TRD §0.3): anything bigger is damaged, and isn't read into memory. */
    static final long MAX_BYTES = 8L * 1024 * 1024;

    private final SaveFolder folder;

    public FileSaveFiles(SaveFolder folder) {
        this.folder = folder;
    }

    @Override
    public byte[] read(Slot slot) throws IOException {
        return readAll(folder.slot(slot), MAX_BYTES);
    }

    /** A whole file, refused unread when it's bigger than a save could be. */
    static byte[] readAll(File file, long maxBytes) throws IOException {
        long length = file.length();
        if (length > maxBytes) {
            throw new IOException(file.getName() + " is " + length + " bytes: far too big to be a save");
        }
        byte[] bytes = new byte[(int) length];
        try (DataInputStream in = new DataInputStream(new FileInputStream(file))) {
            in.readFully(bytes);
        }
        return bytes;
    }

    @Override
    public boolean exists(Slot slot) {
        return folder.slot(slot).isFile();
    }

    @Override
    public long writtenAtMs(Slot slot) {
        return folder.slot(slot).lastModified();
    }

    @Override
    public Slot interruptedLoad() {
        File marker = folder.loadingMarker();
        if (!marker.isFile()) {
            return null;
        }
        String named;
        try {
            named = new String(readAll(marker, 16), StandardCharsets.US_ASCII);
        } catch (IOException e) {
            // A marker there but unreadable still says a launch died while loading: the save goes first.
            return Slot.GAME;
        }
        for (Slot slot : Slot.values()) {
            if (named.equals(markerName(slot))) {
                return slot;
            }
        }
        return Slot.GAME;
    }

    /** Writes the marker without an fsync: it guards against a crash of the process, not of the phone. */
    @Override
    public void beginLoad(Slot slot) throws IOException {
        folder.make();
        try (FileOutputStream out = new FileOutputStream(folder.loadingMarker())) {
            out.write(markerName(slot).getBytes(StandardCharsets.US_ASCII));
        }
    }

    /** After the first frame: the load finished, so the next launch starts from the save again (SV-6). */
    public void endLoad() throws IOException {
        File marker = folder.loadingMarker();
        if (marker.exists() && !marker.delete()) {
            throw new IOException("couldn't clear the loading marker");
        }
    }

    private static String markerName(Slot slot) {
        return slot.toString().toLowerCase(Locale.ROOT);
    }

    @Override
    public void moveToBroken(Slot slot) throws IOException {
        File broken = folder.broken();
        if (!broken.isDirectory() && !broken.mkdirs()) {
            throw new IOException("couldn't make " + broken);
        }
        File file = folder.slot(slot);
        File target = new File(broken, file.getName());
        for (int n = 2; target.exists(); n++) {
            target = new File(broken, file.getName() + "." + n);
        }
        if (!file.renameTo(target)) {
            throw new IOException("couldn't move " + file.getName() + " into broken/");
        }
    }
}
