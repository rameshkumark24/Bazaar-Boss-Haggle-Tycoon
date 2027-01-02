package io.github.rameshkumark24.bazaarboss.sim;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.game.Habit;
import io.github.rameshkumark24.bazaarboss.logic.game.HabitMatch;
import io.github.rameshkumark24.bazaarboss.logic.game.Habits;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.stock.ScrapRules;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The buy-to-scrap bot (EDGE-CASES HE-2; Phase 18): it buys from every walk-in seller and sends each item straight to
 * the scrap dealer, which always sells at once (DR4). If that ever paid, the game would be a money loop that skips the
 * haggle. It buys the way each habit haggles, and once at the lowest price each seller could ever take, which no
 * player can beat (DR8). It must lose money on every item, not only on average.
 */
final class BuyToScrap {

    /** The row that buys at each seller's own walk-away price: the best any haggling could do. */
    static final String AT_THE_LINE = "at-the-line";

    /** One way of buying, over every seller. */
    static final class Row {
        final String bot;
        int bought;
        long paid;
        long scrapped;
        /** The best it did on any one item: below 0 while every single one loses. */
        long bestItem = Long.MIN_VALUE;

        private Row(String bot) {
            this.bot = bot;
        }

        private void add(long price, long scrap) {
            bought++;
            paid += price;
            scrapped += scrap;
            bestItem = Math.max(bestItem, scrap - price);
        }

        long result() {
            return scrapped - paid;
        }
    }

    private final List<Row> rows;

    private BuyToScrap(List<Row> rows) {
        this.rows = Collections.unmodifiableList(rows);
    }

    /** Every seller type, over the tournament's own items and seeds. */
    static BuyToScrap run(ContentPack pack, int seeds) {
        List<Row> rows = new ArrayList<>();
        for (Habit habit : Habits.ALL) {
            rows.add(new Row(habit.id()));
        }
        Row line = new Row(AT_THE_LINE);
        for (CustomerTypeDef type : pack.customerTypes()) {
            if (!type.sells()) {
                continue;
            }
            PersonalityDef personality = pack.personality(type.personalityId());
            for (long seed = 1; seed <= seeds; seed++) {
                ItemDef item = pack.items().get((int) ((seed - 1) % pack.items().size()));
                long scrap = ScrapRules.priceOf(item);
                long worth = VisitFactory.worth(item, HabitMatch.condition(item, seed), pack.tuning());
                for (int i = 0; i < Habits.ALL.size(); i++) {
                    Visit visit = HabitMatch.customer(pack, type, Direction.SELLS, item, seed);
                    HabitMatch.Result played = HabitMatch.play(Habits.ALL.get(i), visit, personality,
                            type.loves(item.categoryId()), worth, pack.steps(), HabitMatch.callBack(seed));
                    if (played.deal()) {
                        rows.get(i).add(played.price(), scrap);
                    }
                }
                line.add(HabitMatch.customer(pack, type, Direction.SELLS, item, seed).walkAway(), scrap);
            }
        }
        rows.add(line);
        return new BuyToScrap(rows);
    }

    List<Row> rows() {
        return rows;
    }

    /** HE-2: buying to scrap loses money, on every item, however well it's bought. */
    boolean loses() {
        for (Row row : rows) {
            if (row.bought == 0 || row.bestItem >= 0) {
                return false;
            }
        }
        return true;
    }

    /** The committed report: whole rupees, so it's the same on every machine. */
    String csv() {
        StringBuilder csv = new StringBuilder("bot,bought,paid,scrapped,result,best_item\n");
        for (Row row : rows) {
            csv.append(row.bot).append(',').append(row.bought).append(',').append(row.paid).append(',')
                    .append(row.scrapped).append(',').append(row.result()).append(',').append(row.bestItem)
                    .append('\n');
        }
        return csv.toString();
    }

    /** What the run says of it, in one line. */
    String verdict() {
        long best = Long.MIN_VALUE;
        for (Row row : rows) {
            best = Math.max(best, row.bestItem);
        }
        Row line = rows.get(rows.size() - 1);
        return (loses() ? "HE-2 holds: buying to scrap loses on every item" : "HE-2 FAILS: buying to scrap pays")
                + ". Bought at each seller's lowest price, " + line.bought + " items cost Rs " + line.paid
                + " and scrap for Rs " + line.scrapped + "; the best single item made Rs " + best + ".";
    }
}
