package io.github.rameshkumark24.bazaarboss.core.share;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * The deal cards being shared, in the cache's {@code share/}, the one folder another app may read (TRD §4.7). Each
 * share writes a file of its own, so a second never changes one an app is still reading; a launch deletes those over an
 * hour old (HO-4). A name isn't used again even then: an app may remember a picture by its address, and would show the
 * old card for the new. Plain files, used on the art worker only.
 */
final class ShareFiles {

    /** How long an app has to read a card it was given. */
    static final long KEPT_MS = 3_600_000L;

    private static final String NAME = "deal-card-";
    private static final String TYPE = ".png";

    private final File folder;

    ShareFiles(File cacheDir) {
        folder = new File(cacheDir, "share");
    }

    /**
     * This picture as a PNG, named after this moment, or after the newest card's if the clock has gone back. A write
     * that fails, a full disk's, leaves no file.
     */
    File write(Pixmap card, long nowMs) throws IOException {
        if (!folder.isDirectory() && !folder.mkdirs()) {
            throw new IOException("can't make " + folder);
        }
        File file = new File(folder, NAME + Math.max(nowMs, last() + 1) + TYPE);
        try (OutputStream out = new FileOutputStream(file)) {
            PixmapIO.PNG png = new PixmapIO.PNG();
            try {
                png.write(out, card);
            } finally {
                png.dispose();
            }
        } catch (IOException e) {
            file.delete();
            throw e;
        }
        return file;
    }

    /**
     * Deletes the cards over an hour old, and any dated over an hour ahead, from a clock that was fast. One that won't
     * go is tried again at the next launch; Android may also empty the cache by itself.
     */
    void deleteOld(long nowMs) {
        for (File file : files()) {
            if (Math.abs(nowMs - file.lastModified()) > KEPT_MS) {
                file.delete();
            }
        }
    }

    /** The newest moment a card here is named after, 0 with none. O(files): an hour's shares. */
    private long last() {
        long last = 0;
        for (File file : files()) {
            String name = file.getName();
            if (name.matches(NAME + "[0-9]{1,15}" + TYPE)) {
                last = Math.max(last, Long.parseLong(name.substring(NAME.length(), name.length() - TYPE.length())));
            }
        }
        return last;
    }

    private File[] files() {
        File[] files = folder.listFiles();
        return files == null ? new File[0] : files;
    }
}
