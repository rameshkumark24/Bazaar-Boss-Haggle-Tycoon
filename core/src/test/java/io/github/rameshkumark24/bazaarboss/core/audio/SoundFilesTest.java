package io.github.rameshkumark24.bazaarboss.core.audio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.platform.SoundId;
import java.io.File;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/** Every sound the game plays has its file, and no file ships unheard: a missing one is only a line in the log. */
class SoundFilesTest {

    @Test
    void oneFileForEachSound_andNoOther() {
        Set<String> played = new TreeSet<>();
        for (SoundId sound : SoundId.values()) {
            played.add(sound.path());
            assertTrue(sound.volume() > 0 && sound.volume() <= 1, sound + "'s volume");
        }
        Set<String> files = new TreeSet<>();
        for (String file : new File(System.getProperty("repo.root"), "content/sounds").list()) {
            if (file.endsWith(".ogg")) {
                files.add("sfx/" + file);
            }
        }
        assertEquals(played, files);
    }
}
