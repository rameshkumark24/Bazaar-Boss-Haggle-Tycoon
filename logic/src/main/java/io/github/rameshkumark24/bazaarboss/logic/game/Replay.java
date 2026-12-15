package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Clock;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * A golden replay (LLD §7.1; TRD §4.3): a seed, then the player's commands one a line, with the hash the state
 * must have at each {@code hash} line. The hash is the save's own CRC32, as its header carries it, so the phone
 * prints the same one from the dev menu (LLD §7.5, slice 6). Every command must be accepted: a refused one is a
 * broken replay. Lines:
 * <pre>
 * # a comment
 * seed 1795667400        the first line: the new game's seed, on the replays' slice day
 * offer 520              the slider's price, then Offer
 * quick -25              a quick chip, by its percent: −10 or −25 buying, +10 or +25 selling
 * last-price             "Last price?"
 * inspect                Inspect's "Look closer": the next clue, for a point of patience (Phase 15)
 * accept | walk | continue
 * got-it                 "Got it" on the first-time hint showing (Phase 12a)
 * open | close | next-day  the stall: "Open the stall", "Close for the day", "Start Day N+1" (Phase 14)
 * serve 2                the second customer waiting at the stall, counting from 1
 * put-on 0 1             the first item off display (oldest first) into slot 0
 * take-off 0             slot 0's item back into the godown
 * hash 1a2b3c4d          the state now
 * </pre>
 * The tests, core's replay through the writer, and the dev menu all play them through this one class (Phase 11;
 * it was test code, and the phone made the third copy). Reading the files is the caller's: logic touches none.
 */
public final class Replay {

    /** The build a replay's game says wrote it: the hashes depend on it, as on the day. */
    public static final int VERSION_CODE = 1;
    /** The replays' day, 26 Nov 2026 at 10:00 in India (epoch day 20,783): the slice day, as logic's FakeClock gives it. */
    static final Clock SLICE_DAY = new Clock() {
        @Override
        public long nowUtcMs() {
            return 20_783L * 86_400_000L + 16_200_000L;
        }

        @Override
        public long monotonicMs() {
            return 0;
        }

        @Override
        public int zoneOffsetMs(long utcMs) {
            return 19_800_000;
        }
    };

    public final String name;
    public final long seed;
    /** The lines after the seed, each split at its spaces, with its line number at index 0. */
    private final List<String[]> lines;

    private Replay(String name, long seed, List<String[]> lines) {
        this.name = name;
        this.seed = seed;
        this.lines = Collections.unmodifiableList(lines);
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

    /** A new game for this replay: its seed, on the replays' day and version, so its hashes are the file's. */
    public Game newGame(ContentPack pack, SaveSink sink) {
        return Game.newGame(pack, SLICE_DAY, sink, seed, VERSION_CODE);
    }

    /** How many command and hash lines it has. */
    public int size() {
        return lines.size();
    }

    /** How many hash lines it has: every one is checked when the replay plays to its end. */
    public int hashLines() {
        int hashes = 0;
        for (int i = 0; i < size(); i++) {
            hashes += isHash(i) ? 1 : 0;
        }
        return hashes;
    }

    /** Whether line {@code index} (0-based, after the seed) checks a hash. */
    public boolean isHash(int index) {
        return lines.get(index)[1].equals("hash");
    }

    /** The hash line {@code index} expects. */
    public String expectedHash(int index) {
        return lines.get(index)[2];
    }

    /** "replay.txt line 12": where a check or a failure points. */
    public String where(int index) {
        return name + " line " + lineNumber(index);
    }

    /** The file's own line number of line {@code index}. */
    public int lineNumber(int index) {
        return Integer.parseInt(lines.get(index)[0]);
    }

    /**
     * Plays lines {@code from} (inclusive) to {@code to} (exclusive), and checks each hash line against
     * {@code lastSave}'s hash. It stops at the first check that fails, a hash that differs or a command the rules
     * refuse: past that point the state isn't the file's, and every later line would only fail for that reason.
     */
    public List<Check> play(Game game, Supplier<byte[]> lastSave, int from, int to) {
        List<Check> checks = new ArrayList<>();
        for (int i = from; i < to; i++) {
            String[] line = lines.get(i);
            Check check;
            if (line[1].equals("hash")) {
                check = new Check(where(i), lineNumber(i), line[2], hashOf(lastSave.get()), null);
            } else {
                String refused = apply(game, line);
                if (refused == null) {
                    continue;
                }
                check = new Check(where(i), lineNumber(i), command(line), null, refused);
            }
            checks.add(check);
            if (!check.matches()) {
                return checks;
            }
        }
        return checks;
    }

    /**
     * The whole replay in memory, its saves kept by a sink of its own: each hash line's check. The phone runs
     * this from the dev menu (LLD §7.5).
     */
    public List<Check> playInMemory(ContentPack pack) {
        byte[][] last = new byte[1][];
        Game game = newGame(pack, (seq, document) -> last[0] = document);
        return play(game, () -> last[0], 0, size());
    }

    /** The state's hash: the CRC32 in the save's header, "BBSAVE c036fc91 2005". */
    public static String hashOf(byte[] save) {
        String text = new String(save, StandardCharsets.UTF_8);
        return text.substring(0, text.indexOf('\n')).split(" ")[1].toLowerCase(Locale.ROOT);
    }

    /**
     * One line checked: a hash line, with the hash the file holds and the state's; or a command the rules refused,
     * with the command and why.
     */
    public static final class Check {
        public final String where;
        /** The file's line number. */
        public final int line;
        /** The file's hash, or the refused command. */
        public final String expected;
        /** The state's hash; null for a refused command. */
        public final String actual;
        /** Why the rules refused the command; null for a hash line. */
        public final String refused;

        Check(String where, int line, String expected, String actual, String refused) {
            this.where = where;
            this.line = line;
            this.expected = expected;
            this.actual = actual;
            this.refused = refused;
        }

        public boolean matches() {
            return refused == null && expected.equals(actual);
        }
    }

    private static String command(String[] line) {
        StringBuilder words = new StringBuilder();
        for (int i = 1; i < line.length; i++) {
            words.append(i > 1 ? " " : "").append(line[i]);
        }
        return words.toString();
    }

    /** Applies a command; null when the rules took it, otherwise why not. */
    private static String apply(Game game, String[] line) {
        Outcome<?> outcome;
        boolean haggleOnly = line[1].equals("quick") || line[1].equals("got-it");
        if (haggleOnly && game.atStall()) {
            return "the stall is on the screen, not a haggle";
        }
        if (line[1].equals("quick")) {
            HaggleView.Quick chip = chip(game, Integer.parseInt(line[2]));
            if (chip == null) {
                return "no " + line[2] + "% chip on the screen";
            }
            outcome = game.haggle().quick(game.turn(), chip);
        } else if (line[1].equals("got-it")) {
            String hint = game.haggle().current().hintId();
            if (hint == null) {
                return "no hint on the screen";
            }
            outcome = game.records().dismissHint(game.turn(), hint);
        } else {
            outcome = command(game, line);
        }
        return outcome.isOk() ? null : String.valueOf(outcome.reason());
    }

    private static Outcome<?> command(Game game, String[] line) {
        switch (line[1]) {
            case "open":
                return game.stall().openStall(game.turn());
            case "close":
                return game.stall().closeForTheDay(game.turn());
            case "next-day":
                return game.stall().startNextDay(game.turn());
            case "serve":
                return game.stall().serve(game.turn(), waiting(game, Integer.parseInt(line[2])));
            case "put-on":
                return game.stall().putOnDisplay(game.turn(), offDisplay(game, Integer.parseInt(line[3])),
                        Integer.parseInt(line[2]));
            case "take-off":
                return game.stall().takeOffDisplay(game.turn(), inSlot(game, Integer.parseInt(line[2])));
            case "offer":
                return game.haggle().offer(game.turn(), Long.parseLong(line[2]));
            case "last-price":
                return game.haggle().askLastPrice(game.turn());
            case "inspect":
                return game.haggle().inspect(game.turn());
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

    /** The visit of the customer waiting this far down the line, from 1, or 0 if there's none: a refusal. */
    private static long waiting(Game game, int place) {
        List<StallStep.Waiting> waiting = game.stall().current().waiting();
        return place >= 1 && place <= waiting.size() ? waiting.get(place - 1).visitId() : 0;
    }

    /** The item this far down the off-display list, from 1, or 0 if there's none: a refusal. */
    private static long offDisplay(Game game, int place) {
        List<StallStep.Item> items = game.stall().current().offDisplay();
        return place >= 1 && place <= items.size() ? items.get(place - 1).itemId() : 0;
    }

    /** The item in this slot, or 0 if it's empty: a refusal. */
    private static long inSlot(Game game, int slot) {
        List<StallStep.Slot> slots = game.stall().current().slots();
        StallStep.Item item = slot >= 0 && slot < slots.size() ? slots.get(slot).item() : null;
        return item == null ? 0 : item.itemId();
    }

    /** The chip with this percent on the screen now, or null if there's none. */
    private static HaggleView.Quick chip(Game game, int percent) {
        HaggleView view = game.haggle().current().haggle();
        if (view != null) {
            for (HaggleView.Quick chip : view.quick()) {
                if (chip.percent() == percent) {
                    return chip;
                }
            }
        }
        return null;
    }
}
