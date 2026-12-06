package io.github.rameshkumark24.bazaarboss.logic.testing;

import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * A golden replay (LLD §7.1; TRD §4.3): a seed, then the player's commands one a line, with the hash the state
 * must have at each {@code hash} line. The hash is the save's own CRC32, as its header carries it, so the
 * phone can print the same one from the dev menu (LLD §7.5, slice 6). Every command must be accepted: a
 * refused one fails the replay. Lines:
 * <pre>
 * # a comment
 * seed 1795667400        the first line: the new game's seed, on FakeClock's slice day
 * offer 520              the slider's price, then Offer
 * quick -25              a quick chip, by its percent: −10 or −25 buying, +10 or +25 selling
 * last-price             "Last price?"
 * accept | walk | continue
 * hash 1a2b3c4d          the state now
 * </pre>
 * core's {@code ReplayThroughTheWriterTest} plays the same files through the real writer and files; it keeps
 * its own copy of the few lines that apply a command, as core's tests keep a copy of {@link Packs}.
 */
public final class Replay {

    public final String name;
    public final long seed;
    /** The lines after the seed, each split at its space, with its line number at index 0. */
    private final List<String[]> lines;

    private Replay(String name, long seed, List<String[]> lines) {
        this.name = name;
        this.seed = seed;
        this.lines = lines;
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
            replays.add(parse(file.getFileName().toString(), new String(Files.readAllBytes(file),
                    StandardCharsets.UTF_8)));
        }
        return replays;
    }

    public static Replay parse(String name, String text) {
        List<String[]> lines = new ArrayList<>();
        Long seed = null;
        String[] raw = text.replace("\r\n", "\n").split("\n");
        for (int i = 0; i < raw.length; i++) {
            String line = raw[i].trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] words = line.split("\\s+");
            if (seed == null) {
                if (!words[0].equals("seed")) {
                    throw new IllegalArgumentException(name + " line " + (i + 1) + ": a replay starts with its seed");
                }
                seed = Long.parseLong(words[1]);
                continue;
            }
            String[] numbered = new String[words.length + 1];
            numbered[0] = String.valueOf(i + 1);
            System.arraycopy(words, 0, numbered, 1, words.length);
            lines.add(numbered);
        }
        if (seed == null) {
            throw new IllegalArgumentException(name + " has no seed");
        }
        return new Replay(name, seed, lines);
    }

    /** How many command and hash lines it has. */
    public int size() {
        return lines.size();
    }

    /** Whether line {@code index} (0-based, after the seed) checks a hash. */
    public boolean isHash(int index) {
        return lines.get(index)[1].equals("hash");
    }

    /** The hash line {@code index} expects. */
    public String expectedHash(int index) {
        return lines.get(index)[2];
    }

    /** "replay.txt line 12": where a failure points. */
    public String where(int index) {
        return name + " line " + lines.get(index)[0];
    }

    /**
     * Plays lines {@code from} (inclusive) to {@code to} (exclusive), checking each hash against
     * {@code lastSave}'s; throws AssertionError on the first difference.
     */
    public void play(Game game, java.util.function.Supplier<byte[]> lastSave, int from, int to) {
        for (int i = from; i < to; i++) {
            String[] line = lines.get(i);
            if (line[1].equals("hash")) {
                String actual = hashOf(lastSave.get());
                if (!actual.equals(line[2])) {
                    throw new AssertionError(where(i) + ": the state's hash is " + actual + ", not " + line[2]
                            + ". If a rule or a number changed on purpose, record the replay again.");
                }
                continue;
            }
            Outcome<HaggleStep> outcome = apply(game, line);
            if (!outcome.isOk()) {
                throw new AssertionError(where(i) + ": " + String.join(" ", java.util.Arrays.copyOfRange(line, 1,
                        line.length)) + " was refused: " + outcome.reason());
            }
        }
    }

    /** The state's hash: the CRC32 in the save's header, "BBSAVE c036fc91 2005". */
    public static String hashOf(byte[] save) {
        String text = new String(save, StandardCharsets.UTF_8);
        return text.substring(0, text.indexOf('\n')).split(" ")[1].toLowerCase(Locale.ROOT);
    }

    private static Outcome<HaggleStep> apply(Game game, String[] line) {
        switch (line[1]) {
            case "offer":
                return game.haggle().offer(game.turn(), Long.parseLong(line[2]));
            case "quick":
                return game.haggle().quick(game.turn(), chip(game, Integer.parseInt(line[2])));
            case "last-price":
                return game.haggle().askLastPrice(game.turn());
            case "accept":
                return game.haggle().accept(game.turn());
            case "walk":
                return game.haggle().walkAway(game.turn());
            case "continue":
                return game.haggle().continueToNext(game.turn());
            default:
                throw new IllegalArgumentException("no command " + line[1]);
        }
    }

    private static HaggleView.Quick chip(Game game, int percent) {
        HaggleView view = game.haggle().current().haggle();
        if (view != null) {
            for (HaggleView.Quick chip : view.quick()) {
                if (chip.percent() == percent) {
                    return chip;
                }
            }
        }
        throw new AssertionError("no " + percent + "% chip on the screen now");
    }
}
