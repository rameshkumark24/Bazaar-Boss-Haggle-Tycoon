package io.github.rameshkumark24.bazaarboss.core.persist;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/** The commit's disk steps on real files (TRD §4.10). One commit at a time, on the writer's thread. */
public final class FileSaveDisk implements SaveDisk {

    /** How the temp file replaces the save: atomically, and saying whether it worked (SV-4). */
    public interface Replace {
        boolean replace(File from, File to) throws IOException;
    }

    /**
     * Android's: a rename within one directory replaces the target atomically (from memory; TRD §4.10). The
     * Windows desktop window can't rename over a file, so it passes its own (SV-4).
     */
    public static final Replace RENAME = File::renameTo;

    private final SaveFolder folder;
    private final Replace replace;
    private FileOutputStream open;

    public FileSaveDisk(SaveFolder folder, Replace replace) {
        this.folder = folder;
        this.replace = replace;
    }

    @Override
    public void writeTemp(byte[] document) throws IOException {
        folder.make();
        FileOutputStream out = new FileOutputStream(folder.temp());
        try {
            out.write(document);
        } catch (IOException e) {
            closeAfter(out, e);
            throw e;
        }
        open = out;
    }

    @Override
    public void syncTemp() throws IOException {
        FileOutputStream out = open;
        open = null;
        try {
            out.getFD().sync();
        } catch (IOException e) {
            closeAfter(out, e);
            throw e;
        }
        out.close();
    }

    @Override
    public boolean replaceSave() throws IOException {
        return replace.replace(folder.temp(), folder.game());
    }

    /** Closes a stream after a failed step, keeping the step's error as the one reported. */
    private static void closeAfter(FileOutputStream out, IOException failure) {
        try {
            out.close();
        } catch (IOException alsoFailed) {
            failure.addSuppressed(alsoFailed);
        }
    }
}
