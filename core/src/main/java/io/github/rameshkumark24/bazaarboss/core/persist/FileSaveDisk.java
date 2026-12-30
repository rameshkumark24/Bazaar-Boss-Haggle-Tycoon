package io.github.rameshkumark24.bazaarboss.core.persist;

import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFiles;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/** The commit's disk steps and the backups' rotation on real files (TRD §4.10), on the writer's thread. */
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

    /** One file or empty folder deleted, saying whether it went: {@code File::delete}, or a test that dies midway. */
    interface Delete {
        boolean delete(File file);
    }

    private final SaveFolder folder;
    private final Replace replace;
    private final Delete delete;
    private FileOutputStream open;

    public FileSaveDisk(SaveFolder folder, Replace replace) {
        this(folder, replace, File::delete);
    }

    FileSaveDisk(SaveFolder folder, Replace replace, Delete delete) {
        this.folder = folder;
        this.replace = replace;
        this.delete = delete;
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

    @Override
    public boolean rotateBackups(boolean onlyIfChanged) throws IOException {
        File game = folder.game();
        if (!game.isFile()) {
            return false;
        }
        File bak1 = folder.slot(SaveFiles.Slot.BAK1);
        byte[] save = FileSaveFiles.readAll(game, FileSaveFiles.MAX_BYTES);
        if (onlyIfChanged && bak1.isFile()
                && Arrays.equals(save, FileSaveFiles.readAll(bak1, FileSaveFiles.MAX_BYTES))) {
            return false;
        }
        if (bak1.isFile()) {
            copyInto(FileSaveFiles.readAll(bak1, FileSaveFiles.MAX_BYTES), folder.slot(SaveFiles.Slot.BAK2));
        }
        copyInto(save, bak1);
        return true;
    }

    @Override
    public void wipe(List<File> folders) throws IOException {
        for (File other : folders) {
            remove(other);
        }
        File[] saved = folder.whole().listFiles();
        if (saved != null) {
            for (File file : saved) {
                if (!file.equals(folder.game())) {
                    remove(file);
                }
            }
        }
        remove(folder.game());
        remove(folder.whole());
    }

    /** This file, or this folder with everything in it; one that isn't there is fine. */
    private void remove(File file) throws IOException {
        File[] inside = file.listFiles();
        if (inside != null) {
            for (File one : inside) {
                remove(one);
            }
        }
        if (!delete.delete(file) && file.exists()) {
            throw new IOException("couldn't delete " + file.getName());
        }
    }

    /** A backup's temp file, beside it: never the commit's own, so a rotation can't take a commit's place. */
    static File tempFor(File backup) {
        return new File(backup.getParentFile(), backup.getName() + ".tmp");
    }

    /**
     * Bytes into a backup: the temp file, fsync, close, then the replace. On failure the temp file goes, which
     * frees what it took; the backup itself is left as it was.
     */
    private void copyInto(byte[] bytes, File backup) throws IOException {
        File temp = tempFor(backup);
        boolean placed = false;
        try {
            try (FileOutputStream out = new FileOutputStream(temp)) {
                out.write(bytes);
                out.getFD().sync();
            }
            placed = replace.replace(temp, backup);
            if (!placed) {
                throw new IOException("couldn't put " + backup.getName() + " in place");
            }
        } finally {
            if (!placed && temp.exists()) {
                // Best effort: a temp left behind is overwritten by the next rotation, and never loaded.
                temp.delete();
            }
        }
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
