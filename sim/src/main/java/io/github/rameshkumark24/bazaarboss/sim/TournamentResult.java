package io.github.rameshkumark24.bazaarboss.sim;

import io.github.rameshkumark24.bazaarboss.logic.game.Habit;
import io.github.rameshkumark24.bazaarboss.logic.game.HabitMatch;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

/**
 * The tournament's totals, bot by personality, and DR11's verdict. A bot's score against a personality is
 * what it made per customer, in basis points of the item's worth: buying, worth − price; selling, price −
 * worth; no deal, 0. It **loses** to a personality when another bot makes at least {@link #LOSS_MARGIN_BP}
 * more there: that habit is punished (PRD DR11, decided by the owner 2026-12-06). DR11 holds when every bot
 * loses to at least one personality (HE-3) and none makes the most against all five (F3 AC1). Integer
 * arithmetic only, so a run is the same on every machine (TRD §4.3).
 */
final class TournamentResult {

    /** How far behind the best bot a habit must be to count as punished: 5% of the item's worth [A]. */
    static final long LOSS_MARGIN_BP = 500;

    private final List<String> bots = new ArrayList<>();
    private final List<String> personalities = new ArrayList<>();
    private final Map<String, Cell> cells = new LinkedHashMap<>();

    /** One bot against one personality. */
    private static final class Cell {
        final TreeSet<String> directions = new TreeSet<>();
        long haggles;
        long deals;
        long scoreBp;
        long moves;
        long reputation;
    }

    TournamentResult(List<Habit> bots, List<String> personalityIds) {
        for (Habit bot : bots) {
            this.bots.add(bot.id());
        }
        for (String id : personalityIds) {
            if (!personalities.contains(id)) {
                personalities.add(id);
            }
        }
    }

    void add(String bot, String personality, Direction direction, long worth, HabitMatch.Result result,
            int reputationChange) {
        Cell cell = cells.computeIfAbsent(bot + "|" + personality, key -> new Cell());
        cell.directions.add(direction == Direction.SELLS ? "buying" : "selling");
        cell.haggles++;
        cell.moves += result.moves();
        cell.reputation += reputationChange;
        if (result.deal()) {
            cell.deals++;
            long surplus = direction == Direction.SELLS ? worth - result.price() : result.price() - worth;
            cell.scoreBp += surplus * 10_000 / worth;
        }
    }

    List<String> bots() {
        return Collections.unmodifiableList(bots);
    }

    List<String> personalities() {
        return Collections.unmodifiableList(personalities);
    }

    /** The bot's mean score against this personality, in bp of worth per customer. */
    long score(String bot, String personality) {
        Cell cell = cell(bot, personality);
        return cell.scoreBp / cell.haggles;
    }

    /** The best bot's score against this personality. */
    long best(String personality) {
        long best = Long.MIN_VALUE;
        for (String bot : bots) {
            best = Math.max(best, score(bot, personality));
        }
        return best;
    }

    /** How far this bot is behind the best against this personality, in bp of worth: 0 for the best. */
    long behind(String bot, String personality) {
        return best(personality) - score(bot, personality);
    }

    /** Whether this habit is punished here: another bot makes at least {@link #LOSS_MARGIN_BP} more. */
    boolean loses(String bot, String personality) {
        return behind(bot, personality) >= LOSS_MARGIN_BP;
    }

    /** The bots no personality punishes: DR11 wants none. */
    List<String> unpunished() {
        List<String> found = new ArrayList<>();
        for (String bot : bots) {
            boolean punished = false;
            for (String personality : personalities) {
                punished |= loses(bot, personality);
            }
            if (!punished) {
                found.add(bot);
            }
        }
        return found;
    }

    /** The bots that make strictly the most against every personality: F3 AC1 wants none. */
    List<String> bestEverywhere() {
        List<String> found = new ArrayList<>();
        for (String bot : bots) {
            boolean best = true;
            for (String personality : personalities) {
                for (String other : bots) {
                    best &= other.equals(bot) || score(bot, personality) > score(other, personality);
                }
            }
            if (best) {
                found.add(bot);
            }
        }
        return found;
    }

    boolean dr11Holds() {
        return unpunished().isEmpty() && bestEverywhere().isEmpty();
    }

    /**
     * The bots that close every deal with every personality. DR11a wants only the two that take the customer's
     * own price, {@code honest} and {@code last-price-first}: any other habit can lose a customer (PRD F2 AC12).
     */
    List<String> alwaysCloses() {
        List<String> found = new ArrayList<>();
        for (String bot : bots) {
            boolean always = true;
            for (String personality : personalities) {
                Cell cell = cell(bot, personality);
                always &= cell.deals == cell.haggles;
            }
            if (always) {
                found.add(bot);
            }
        }
        return found;
    }

    /** The report: one row per bot and personality. */
    String csv() {
        StringBuilder out = new StringBuilder("bot,personality,directions,haggles,deals,deal_rate_pct,"
                + "score_bp,best_bp,behind_best_bp,loses_here,mean_moves,reputation_per_100\n");
        for (String bot : bots) {
            for (String personality : personalities) {
                Cell cell = cell(bot, personality);
                out.append(bot).append(',').append(personality).append(',')
                        .append(String.join("+", cell.directions)).append(',')
                        .append(cell.haggles).append(',').append(cell.deals).append(',')
                        .append(cell.deals * 100 / cell.haggles).append(',')
                        .append(score(bot, personality)).append(',').append(best(personality)).append(',')
                        .append(behind(bot, personality)).append(',')
                        .append(loses(bot, personality) ? "yes" : "no").append(',')
                        .append(tenths(cell.moves, cell.haggles)).append(',')
                        .append(cell.reputation * 100 / cell.haggles).append('\n');
            }
        }
        return out.toString();
    }

    /** The console's table: each bot's score against each personality, an asterisk where it loses. */
    String table() {
        StringBuilder out = new StringBuilder(String.format(Locale.ROOT, "%-18s", "score, bp of worth"));
        for (String personality : personalities) {
            out.append(String.format(Locale.ROOT, "%18s", personality));
        }
        out.append('\n');
        for (String bot : bots) {
            out.append(String.format(Locale.ROOT, "%-18s", bot));
            for (String personality : personalities) {
                out.append(String.format(Locale.ROOT, "%17d%s", score(bot, personality),
                        loses(bot, personality) ? "*" : " "));
            }
            out.append('\n');
        }
        out.append(String.format(Locale.ROOT, "%-18s", "best"));
        for (String personality : personalities) {
            out.append(String.format(Locale.ROOT, "%17d ", best(personality)));
        }
        return out.append('\n').toString();
    }

    private Cell cell(String bot, String personality) {
        Cell cell = cells.get(bot + "|" + personality);
        if (cell == null) {
            throw new IllegalStateException(bot + " never met a " + personality);
        }
        return cell;
    }

    /** a ÷ b to one decimal place, rounded down: "4.2". */
    private static String tenths(long a, long b) {
        long scaled = a * 10 / b;
        return scaled / 10 + "." + scaled % 10;
    }
}
