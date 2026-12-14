package io.github.rameshkumark24.bazaarboss.core.persist;

import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFiles;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

/** The save's files, read as bytes for logic's loader (LLD §3.1). Writing is the SaveWriter's alone. */
public final class FileSaveFiles implements SaveFiles {

    /** Far above the save's 50 KB (TRD §0.3): anything bigger is damaged, and isn't read into memory. */
    static final long MAX_BYTES = 8L * 1024 * 1024;

    private final SaveFolder folder;

    public FileSaveFiles(SaveFolder folder) {
        this.folder = folder;
    }

    @Override
    public byte[] read(Slot slot) throws IOException {
        File file = folder.slot(slot);
        long length = file.length();
        if (length > MAX_BYTES) {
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
        return null;
    }

    @Override
    public void beginLoad(Slot slot) {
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
