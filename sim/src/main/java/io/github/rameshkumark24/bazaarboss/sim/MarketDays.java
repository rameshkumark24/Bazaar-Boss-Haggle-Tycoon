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
 * F11 AC4 (DR4; Phase 20): every habit, with every way with money, plays thousands of market days, and no game may
 * reach a dead end: no stock, too little cash for any seller, and nothing from Periyappa. It also counts how often a
 * player goes broke and what gets them out.
 *
 * <p>And F7 AC5 (Q9): how many minutes of play it takes for the stall to become a shop, by {@link PlayTime}'s guesses.
 * The players who answer it are the careful ones who close deals: {@link #PACE_HAGGLERS}. The other habits are DR11's
 * mistakes, played without end; a person drops one once a customer has walked out over it.
 */
final class MarketDays {

    /** The committed report's games for each player, and each game's days. */
    static final int GAMES = 10;
    static final int DAYS = 40;
    /** Whose time to the shop is the prediction (F7 AC5, Check 3), and the minutes it must fall in. */
    static final List<String> PACE_HAGGLERS = Collections.unmodifiableList(
            Arrays.asList("honest", "last-price-first", Haggler.Reader.ID));
    /** The games a player it's measured over: 10 swing between 32 and 51 minutes, 300 stay within about one (Phase 22). */
    static final int PACE_GAMES = 300;
    static final int SHOP_MINUTES_MIN = 30;
    static final int SHOP_MINUTES_MAX = 45;

    /** One player's games, added up. */
    static final class Row {
        final String haggler;
        final Purse purse;
        final int games;
        int days;
        int deals;
        int sales;
        int auctions;
        int lotsWon;
        int noSales;
        int timesBroke;
        int loans;
        int addedToLoans;
        int cheapSellerDays;
        int specials;
        int starterLots;
        int longestDry;
        int deadEnds;
        int shops;
        long shopDay;
        long hagglesToShop;
        long minutesToShop;
        long endCash;

        private Row(String haggler, Purse purse, List<Ledger> played) {
            this.haggler = haggler;
            this.purse = purse;
            this.games = played.size();
            List<Long> shopDays = new ArrayList<>();
            List<Long> haggles = new ArrayList<>();
            List<Long> cash = new ArrayList<>();
            List<Long> playMsToShop = new ArrayList<>();
            for (Ledger game : played) {
                days += game.days;
                deals += game.deals;
                sales += game.sales;
                auctions += game.auctions;
                lotsWon += game.lotsWon;
                noSales += game.noSales;
                timesBroke += game.timesBroke;
                loans += game.loans;
                addedToLoans += game.addedToLoans;
                cheapSellerDays += game.cheapSellerDays;
                specials += game.specials;
                starterLots += game.starterLots;
                longestDry = Math.max(longestDry, game.longestDry);
                deadEnds += game.deadEnds;
                cash.add(game.endCash);
                if (game.shopDay > 0) {
                    shops++;
                    shopDays.add((long) game.shopDay);
                    haggles.add((long) game.hagglesToShop);
                    playMsToShop.add(game.playMsToShop);
                }
            }
            shopDay = SimulatedPlayer.median(shopDays);
            hagglesToShop = SimulatedPlayer.median(haggles);
            minutesToShop = PlayTime.minutes(SimulatedPlayer.median(playMsToShop));
            endCash = SimulatedPlayer.median(cash);
        }
    }

    private final List<Row> rows;
    private final long minutesToShop;

    private MarketDays(List<Row> rows, long minutesToShop) {
        this.rows = Collections.unmodifiableList(rows);
        this.minutesToShop = minutesToShop;
    }

    /** Each game is its own, from its own seed, so they're played side by side: the rows come out the same. */
    static MarketDays run(ContentPack pack, int games, int days) {
        List<Row> rows = new ArrayList<>();
        List<Haggler> hagglers = Haggler.all(pack);
        for (Purse purse : Purse.values()) {
            for (Haggler haggler : hagglers) {
                rows.add(new Row(haggler.id(), purse, LongStream.rangeClosed(1, games).parallel()
                        .mapToObj(seed -> SimulatedPlayer.play(pack, haggler, purse, seed, days))
                        .collect(Collectors.toList())));
            }
        }
        return new MarketDays(rows, minutesToShop(pack, hagglers, days));
    }

    List<Row> rows() {
        return rows;
    }

    /** F11 AC4: nobody was ever left with nothing to do, and the floor was really tried. */
    boolean noDeadEnd() {
        int broke = 0;
        for (Row row : rows) {
            if (row.deadEnds > 0) {
                return false;
            }
            broke += row.timesBroke;
        }
        return broke > 0;
    }

    /**
     * F7 AC5's prediction: the minutes of play to the shop, the middle of all these players' {@link #PACE_GAMES}; 0 if
     * any never got there. They're games of their own: more than the report's, and each stops at the shop.
     */
    private static long minutesToShop(ContentPack pack, List<Haggler> hagglers, int days) {
        List<Long> times = new ArrayList<>();
        for (Haggler haggler : hagglers) {
            if (PACE_HAGGLERS.contains(haggler.id())) {
                List<Ledger> played = LongStream.rangeClosed(1, PACE_GAMES).parallel()
                        .mapToObj(seed -> SimulatedPlayer.playToTheShop(pack, haggler, Purse.CAREFUL, seed, days))
                        .collect(Collectors.toList());
                for (Ledger game : played) {
                    if (game.shopDay == 0) {
                        return 0;
                    }
                    times.add(game.playMsToShop);
                }
            }
        }
        return PlayTime.minutes(SimulatedPlayer.median(times));
    }

    /** F7 AC5, before the closed test: the shop comes when the PRD promises it. */
    boolean onPace() {
        return minutesToShop >= SHOP_MINUTES_MIN && minutesToShop <= SHOP_MINUTES_MAX;
    }

    String paceVerdict() {
        return (onPace() ? "F7 AC5 holds: " : "F7 AC5 FAILS: ") + "the shop after about " + minutesToShop
                + " minutes of play, against " + SHOP_MINUTES_MIN + " to " + SHOP_MINUTES_MAX + ", by careful "
                + String.join(", ", PACE_HAGGLERS) + ".";
    }

    /** The committed report: whole numbers only, so it's the same on every machine. */
    String csv() {
        StringBuilder csv = new StringBuilder("purse,haggler,games,days,deals,sales,auctions,lots_won,no_sales,times_broke,"
                + "loans,added_to_loans,cheap_seller_days,specials,starter_lots,longest_dry_days,dead_ends,shops,"
                + "median_shop_day,median_haggles_to_shop,median_minutes_to_shop,median_end_cash\n");
        for (Row row : rows) {
            csv.append(row.purse.id()).append(',').append(row.haggler);
            for (long cell : new long[] {row.games, row.days, row.deals, row.sales, row.auctions, row.lotsWon, row.noSales,
                    row.timesBroke, row.loans, row.addedToLoans, row.cheapSellerDays, row.specials, row.starterLots,
                    row.longestDry, row.deadEnds,
                    row.shops, row.shopDay, row.hagglesToShop, row.minutesToShop,
                    row.endCash}) {
                csv.append(',').append(cell);
            }
            csv.append('\n');
        }
        return csv.toString();
    }

    /** What the run says of it, in one line. */
    String verdict() {
        int days = 0;
        int broke = 0;
        int loans = 0;
        int added = 0;
        int cheapDays = 0;
        int deadEnds = 0;
        int dry = 0;
        for (Row row : rows) {
            days += row.days;
            broke += row.timesBroke;
            loans += row.loans;
            added += row.addedToLoans;
            cheapDays += row.cheapSellerDays;
            deadEnds += row.deadEnds;
            dry = Math.max(dry, row.longestDry);
        }
        return (noDeadEnd() ? "F11 AC4 holds: no dead end" : "F11 AC4 FAILS: " + deadEnds + " dead ends") + " in " + days
                + " market days by " + rows.size() + " players. Broke " + broke + " times, " + loans
                + " loans, added to " + added + " times, " + cheapDays + " cheap-seller days asked for; at most " + dry
                + " days running without a deal.";
    }
}
