package io.github.rameshkumark24.bazaarboss.sim;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.sim.SimulatedPlayer.Ledger;
import io.github.rameshkumark24.bazaarboss.sim.SimulatedPlayer.Purse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

/**
 * F7 AC5 (Q9): how many minutes of play it takes for the stall to become a shop, by {@link PlayTime}'s guesses. Its
 * report, {@code sim/reports/pace.csv}, is the prediction Check 3 compares the testers with (PRD §12.2), so it's
 * committed before they play (EDGE-CASES MS-5).
 *
 * <p>The players who answer it are the careful ones who close deals: {@link #HAGGLERS}. The other habits are DR11's
 * mistakes, played without end; a person drops one once a customer has walked out over it.
 */
final class Pace {

    static final List<String> HAGGLERS = Collections.unmodifiableList(
            Arrays.asList("honest", "last-price-first", Haggler.Reader.ID));
    /** The games a player it's measured over: 10 swing between 32 and 51 minutes, 300 stay within about one (Phase 22). */
    static final int GAMES = 300;
    /** What the PRD promises, in minutes (F7 AC5, Check 3). */
    static final int MINUTES_MIN = 30;
    static final int MINUTES_MAX = 45;

    /** One line of the report: a player's games, or all of them together. */
    private static final class Line {
        final String player;
        final int games;
        final List<Long> playMs = new ArrayList<>();
        final List<Long> days = new ArrayList<>();
        final List<Long> haggles = new ArrayList<>();

        Line(String player, List<Ledger> played) {
            this.player = player;
            games = played.size();
            for (Ledger game : played) {
                if (game.shopDay > 0) {
                    playMs.add(game.playMsToShop);
                    days.add((long) game.shopDay);
                    haggles.add((long) game.hagglesToShop);
                }
            }
        }

        long minutes(int percent) {
            return PlayTime.minutes(SimulatedPlayer.percentile(playMs, percent));
        }
    }

    private final List<Line> lines;
    private final Line all;

    private Pace(List<Line> lines, Line all) {
        this.lines = Collections.unmodifiableList(lines);
        this.all = all;
    }

    /** Each game stops at the shop, or after {@code days} without it. They're played side by side: the report's the same. */
    static Pace run(ContentPack pack, int games, int days) {
        List<Line> lines = new ArrayList<>();
        List<Ledger> everyGame = new ArrayList<>();
        for (Haggler haggler : Haggler.all(pack)) {
            if (HAGGLERS.contains(haggler.id())) {
                List<Ledger> played = LongStream.rangeClosed(1, games).parallel()
                        .mapToObj(seed -> SimulatedPlayer.playToTheShop(pack, haggler, Purse.CAREFUL, seed, days))
                        .collect(Collectors.toList());
                lines.add(new Line(haggler.id(), played));
                everyGame.addAll(played);
            }
        }
        return new Pace(lines, new Line("all", everyGame));
    }

    /** The prediction: the middle of every game's minutes of play to the shop. */
    long minutes() {
        return all.minutes(50);
    }

    /** Before the closed test: everyone gets the shop, and when the PRD promises it. */
    boolean holds() {
        return all.playMs.size() == all.games && minutes() >= MINUTES_MIN && minutes() <= MINUTES_MAX;
    }

    String verdict() {
        return (holds() ? "F7 AC5 holds: " : "F7 AC5 FAILS: ") + "the shop after about " + minutes()
                + " minutes of play, against " + MINUTES_MIN + " to " + MINUTES_MAX + ", by careful "
                + String.join(", ", HAGGLERS) + " (" + all.playMs.size() + " of " + all.games + " games got there).";
    }

    /** The committed report: whole numbers only, so it's the same on every machine. */
    String csv() {
        StringBuilder csv = new StringBuilder("player,games,shops,p25_minutes_to_shop,median_minutes_to_shop,"
                + "p75_minutes_to_shop,median_shop_day,median_haggles_to_shop\n");
        for (Line line : lines) {
            append(csv, line);
        }
        append(csv, all);
        return csv.toString();
    }

    private static void append(StringBuilder csv, Line line) {
        csv.append(line.player).append(',').append(line.games).append(',').append(line.playMs.size());
        for (long cell : new long[] {line.minutes(25), line.minutes(50), line.minutes(75),
                SimulatedPlayer.median(line.days), SimulatedPlayer.median(line.haggles)}) {
            csv.append(',').append(cell);
        }
        csv.append('\n');
    }
}
