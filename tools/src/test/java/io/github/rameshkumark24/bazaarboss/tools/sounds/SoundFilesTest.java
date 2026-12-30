package io.github.rameshkumark24.bazaarboss.tools.sounds;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The real sounds reach the app unchanged, and a wrong one never does (Phase 23). */
class SoundFilesTest {

    private static final Path SOUNDS = Paths.get(System.getProperty("repo.root"), "content", "sounds");

    @TempDir
    Path folder;

    @Test
    void everySoundIsCopiedUnchanged_andAnOldOneGoes() throws IOException {
        Path out = Files.createDirectories(folder.resolve("sfx"));
        Files.write(out.resolve("dropped.ogg"), new byte[] {1});
        SoundFiles.copy(SOUNDS, out);
        assertFalse(Files.exists(out.resolve("dropped.ogg")));
        int copied = 0;
        for (File sound : out.toFile().listFiles()) {
            assertArrayEquals(Files.readAllBytes(SOUNDS.resolve(sound.getName())), Files.readAllBytes(sound.toPath()));
            copied++;
        }
        assertTrue(copied > 0);
    }

    @Test
    void aSoundThatDoesntMatchItsPin_isRefused() throws IOException {
        Path sounds = pinned("bid.ogg", vorbis(100));
        Files.write(sounds.resolve("bid.ogg"), vorbis(101));
        assertRefused(sounds, "bid.ogg doesn't match its pin");
    }

    @Test
    void anotherFormat_isRefused() throws IOException {
        assertRefused(pinned("bid.ogg", "OggS....OpusHead".getBytes(StandardCharsets.US_ASCII)), "isn't OGG Vorbis");
    }

    @Test
    void moreThanTheirShareOfTheDownload_isRefused() throws IOException {
        assertRefused(pinned("bid.ogg", vorbis((int) SoundFiles.MOST_BYTES + 1)), "over 400000");
    }

    private void assertRefused(Path sounds, String why) {
        Path out = folder.resolve("none");
        IOException refused = assertThrows(IOException.class, () -> SoundFiles.copy(sounds, out));
        assertTrue(refused.getMessage().contains(why), refused.getMessage());
        assertFalse(Files.exists(out), "nothing was copied");
    }

    private Path pinned(String name, byte[] sound) throws IOException {
        Path sounds = Files.createDirectories(folder.resolve("sounds"));
        Files.write(sounds.resolve(name), sound);
        Files.write(sounds.resolve("SHA256SUMS"), (sha256(sound) + " *" + name + "\n").getBytes(StandardCharsets.US_ASCII));
        return sounds;
    }

    private static byte[] vorbis(int length) {
        byte[] sound = new byte[length];
        byte[] start = "OggS........................\u0001vorbis".getBytes(StandardCharsets.ISO_8859_1);
        System.arraycopy(start, 0, sound, 0, start.length);
        return sound;
    }

    private static String sha256(byte[] bytes) {
        try {
            return String.format("%064x", new BigInteger(1, MessageDigest.getInstance("SHA-256").digest(bytes)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("every JVM has SHA-256", e);
        }
    }
}
