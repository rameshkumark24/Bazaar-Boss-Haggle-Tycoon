package io.github.rameshkumark24.bazaarboss.core.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The seen-save marker (TRD §4.10 step 5): absent on a new install and after a restore, present once written. */
class SeenSaveMarkerTest {

    @TempDir
    Path dir;

    @Test
    void absentUntilWritten_thenPresent_andEmpty() throws IOException {
        File folder = new File(dir.toFile(), "no_backup");
        SeenSaveMarker marker = new SeenSaveMarker(folder);
        assertFalse(marker.present());
        marker.write();
        marker.write();
        assertTrue(marker.present());
        assertEquals(0, new File(folder, SeenSaveMarker.NAME).length());
        assertTrue(new SeenSaveMarker(folder).present());
    }

    @Test
    void aFolderThatCantBeMade_failsLoudly() throws IOException {
        File notAFolder = new File(dir.toFile(), "a-file");
        new FileOutputStream(notAFolder).close();
        SeenSaveMarker marker = new SeenSaveMarker(notAFolder);
        assertThrows(IOException.class, marker::write);
        assertFalse(marker.present());
    }
}
