package io.github.rameshkumark24.bazaarboss.logic.testing;

import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.Replay;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/** The golden replays' files (logic/src/test/resources/replays), played through {@code game.Replay}. */
public final class Replays {

    private Replays() {
    }

    /** Every replay in logic/src/test/resources/replays, by name. */
    public static List<Replay> all() throws IOException {
        Path folder = Paths.get(System.getProperty("repo.root"), "logic/src/test/resources/replays");
        List<Path> files = new ArrayList<>();
        try (java.util.stream.Stream<Path> listed = Files.list(folder)) {
            listed.filter(p -> p.toString().endsWith(".txt")).forEach(files::add);
        }
        Collections.sort(files);
        List<Replay> replays = new ArrayList<>();
        for (Path file : files) {
            replays.add(Replay.parse(file.getFileName().toString(), new String(Files.readAllBytes(file),
                    StandardCharsets.UTF_8)));
        }
        return replays;
    }

    /** Plays lines {@code from} to {@code to}; fails on the first check that fails, which is where play stopped. */
    public static void play(Replay replay, Game game, Supplier<byte[]> lastSave, int from, int to) {
        for (Replay.Check check : replay.play(game, lastSave, from, to)) {
            if (check.refused != null) {
                throw new AssertionError(check.where + ": " + check.expected + " was refused: " + check.refused
                        + ". The replay is wrong, or a rule changed what's allowed here.");
            }
            if (!check.matches()) {
                throw new AssertionError(check.where + ": the state's hash is " + check.actual + ", not "
                        + check.expected + ". If a rule or a number changed on purpose, record the replay again.");
            }
        }
    }
}
