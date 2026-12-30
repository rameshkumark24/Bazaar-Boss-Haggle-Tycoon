package io.github.rameshkumark24.bazaarboss.core.persist;

import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFiles;
import java.io.File;
import java.io.IOException;

/**
 * Where the save lives: {@code files/save/} in the app's private storage, which only this app can read (TRD
 * §4.7). The game file, the temp file a commit writes first, the two backups, the loading marker and
 * {@code broken/}.
 */
public final class SaveFolder {

    private final File save;

    /** @param filesDir the app's private files folder (libGDX's local storage) */
    public SaveFolder(File filesDir) {
        this.save = new File(filesDir, "save");
    }

    public File game() {
        return new File(save, "game.json");
    }

    /** Where a commit writes before its rename (TRD §4.10). A leftover one is overwritten, never loaded (SV-4). */
    public File temp() {
        return new File(save, "game.json.tmp");
    }

    public File slot(SaveFiles.Slot slot) {
        switch (slot) {
            case BAK1:
                return new File(save, "bak1.json");
            case BAK2:
                return new File(save, "bak2.json");
            default:
                return game();
        }
    }

    /** While a load is under way, it names the file being loaded (SV-6; TRD §4.10 step 0). Never backed up. */
    public File loadingMarker() {
        return new File(save, "loading");
    }

    /** Where unreadable saves go, so nothing loads them again (TRD §4.10). */
    public File broken() {
        return new File(save, "broken");
    }

    /** A key for the folder: one writer per folder (LC-1). */
    public String key() {
        return save.getAbsolutePath();
    }

    /** The folder itself, for Start over: everything in it goes. */
    File whole() {
        return save;
    }

    void make() throws IOException {
        if (!save.isDirectory() && !save.mkdirs()) {
            throw new IOException("couldn't make " + save);
        }
    }
}
