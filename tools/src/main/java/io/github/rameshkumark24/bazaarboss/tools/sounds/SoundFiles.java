package io.github.rameshkumark24.bazaarboss.tools.sounds;

import io.github.rameshkumark24.bazaarboss.tools.Pins;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Puts the game's sounds in the app (PRD F14; Phase 23): each OGG in {@code content/sounds/}, once its pin, its format
 * and the size of them all are right, copied unchanged to {@code assets/sfx/}, which git ignores.
 *
 * <p>Args: the sounds folder, and the output folder.
 */
public final class SoundFiles {

    /** The sounds' share of the download, all together (TRD §1.2). */
    static final long MOST_BYTES = 400_000;

    private static final String OGG = ".ogg";

    private SoundFiles() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            throw new IllegalArgumentException("usage: SoundFiles <content/sounds> <assets/sfx>");
        }
        copy(Paths.get(args[0]), Paths.get(args[1]));
    }

    /** Checks every sound first, so one bad file leaves the app's as they were. */
    static void copy(Path sounds, Path out) throws IOException {
        Pins.check(sounds, OGG);
        List<Path> files = oggs(sounds);
        long bytes = 0;
        for (Path file : files) {
            byte[] sound = Files.readAllBytes(file);
            if (!isVorbis(sound)) {
                throw new IOException(file.getFileName() + " isn't OGG Vorbis, which every Android plays");
            }
            bytes += sound.length;
        }
        if (bytes > MOST_BYTES) {
            throw new IOException("the sounds are " + bytes + " bytes together, over " + MOST_BYTES + " (TRD §1.2)");
        }
        Files.createDirectories(out);
        for (Path stale : oggs(out)) {
            Files.delete(stale);
        }
        for (Path file : files) {
            Files.copy(file, out.resolve(file.getFileName()));
        }
        System.out.println("SoundFiles: " + files.size() + " sounds, " + bytes + " bytes");
    }

    private static List<Path> oggs(Path folder) throws IOException {
        List<Path> files = new ArrayList<>();
        try (DirectoryStream<Path> found = Files.newDirectoryStream(folder, "*" + OGG)) {
            found.forEach(files::add);
        }
        Collections.sort(files);
        return files;
    }

    /** An OGG page first, and Vorbis's own header inside it: Opus comes in the same wrapping. */
    private static boolean isVorbis(byte[] file) {
        String start = new String(file, 0, Math.min(file.length, 64), StandardCharsets.ISO_8859_1);
        return start.startsWith("OggS") && start.contains("\u0001vorbis");
    }
}
