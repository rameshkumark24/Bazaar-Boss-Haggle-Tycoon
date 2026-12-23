package io.github.rameshkumark24.bazaarboss.core.persist;

import io.github.rameshkumark24.bazaarboss.core.testing.RecordingPlatform;
import java.io.File;

/** A real writer for another package's tests, one per phone: the game's own, {@code shared}, is the process's. */
public final class TestWriters {

    private TestWriters() {
    }

    public static SaveWriter on(RecordingPlatform platform) {
        File files = platform.filesDir();
        SaveFolder folder = new SaveFolder(files);
        return SaveWriter.open(folder.key(), new FileSaveDisk(folder, platform.replace()), platform::post);
    }
}
