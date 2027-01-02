package io.github.rameshkumark24.bazaarboss.sim;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ReputationTuning;
import io.github.rameshkumark24.bazaarboss.logic.game.Habit;
import io.github.rameshkumark24.bazaarboss.logic.game.HabitMatch;
import io.github.rameshkumark24.bazaarboss.logic.game.Habits;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentFormatException;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * DR11's tournament (F3 AC1; HE-3): every bot against every customer type, each way the type trades, over the
 * same seeded customers, through the real rules. Each seed makes one customer, and every bot meets an
 * identical copy of them, with the same randomness for the call-back, so the bots differ only in habit. At
 * the middle of the reputation meter, before bohni. The bots are {@code logic.game}'s habits, which the haggle
 * lab plays too (Phase 11). {@code ./gradlew sim:run} writes the report;
 * {@code Dr11NoHabitWinsTest} runs the gate in {@code check}.
 *
 * <p>At TRD §0's numbers it's 7 bots × 7 type-directions × 2,000 seeds × at most ~10 moves ≈ 1 million rule
 * calls: a few seconds on the PC.
 */
public final class BotTournament {

    /** Customers per type and direction in the committed report. */
    static final int SEEDS = 2_000;

    private BotTournament() {
    }

    /** Runs it. */
    static TournamentResult run(ContentPack pack, int seeds) {
        List<String> personalities = new ArrayList<>();
        for (CustomerTypeDef type : pack.customerTypes()) {
            personalities.add(type.personalityId());
        }
        TournamentResult result = new TournamentResult(Habits.ALL, personalities);
        ReputationTuning reputation = pack.tuning().reputation();
        for (CustomerTypeDef type : pack.customerTypes()) {
            PersonalityDef personality = pack.personality(type.personalityId());
            for (Direction direction : directions(type)) {
                for (long seed = 1; seed <= seeds; seed++) {
                    ItemDef item = pack.items().get((int) ((seed - 1) % pack.items().size()));
                    boolean loved = type.loves(item.categoryId());
                    long worth = VisitFactory.worth(item, HabitMatch.condition(item, seed), pack.tuning());
                    for (Habit bot : Habits.ALL) {
                        Visit visit = HabitMatch.customer(pack, type, direction, item, seed);
                        HabitMatch.Result played = HabitMatch.play(bot, visit, personality, loved, worth,
                                pack.steps(), HabitMatch.callBack(seed));
                        int change = played.badFaith() ? reputation.badFaith()
                                : played.deal() ? reputation.fairDeal() : 0;
                        result.add(bot.id(), personality.id(), direction, worth, played, change);
                    }
                }
            }
        }
        return result;
    }

    /**
     * {@code <content dir> <reports dir>}: runs the tournament, the buy-to-scrap bot, the market days and the lots'
     * prices, writes each one's report, and says whether DR11, DR11a, HE-2, F11 AC4 and F7 AC5 hold.
     */
    public static void main(String[] args) throws IOException, ContentFormatException {
        if (args.length != 2) {
            throw new IllegalArgumentException("usage: BotTournament <content dir> <reports dir>");
        }
        File content = new File(args[0]);
        File reports = new File(args[1]);
        ContentPack pack = ContentPackReader.fromSources(read(content, "items.json"), read(content, "customers.json"),
                read(content, "rivals.json"), read(content, "teasers.json"), read(content, "specials.json"),
                read(content, "market.json"), read(content, "tuning.json"));
        long started = System.nanoTime();
        TournamentResult result = run(pack, SEEDS);
        long ms = (System.nanoTime() - started) / 1_000_000;
        File report = write(reports, "bot-tournament.csv", result.csv());
        System.out.println("BotTournament: " + Habits.ALL.size() + " bots, " + SEEDS
                + " customers per type and direction, content " + pack.contentVersion() + ", in " + ms + " ms");
        System.out.print(result.table());
        System.out.println("* = loses here: another bot makes at least " + TournamentResult.LOSS_MARGIN_BP
                + " bp of the item's worth more (PRD DR11). Report: " + report.getPath());
        if (result.dr11Holds()) {
            System.out.println("DR11 holds: every bot loses to at least one personality, and none is best against all.");
        } else {
            System.out.println("DR11 FAILS. Punished nowhere: " + result.unpunished() + ". Best everywhere: "
                    + result.bestEverywhere() + ".");
            System.exit(1);
        }
        List<String> alwaysCloses = result.alwaysCloses();
        if (alwaysCloses.equals(Arrays.asList("honest", "last-price-first"))) {
            System.out.println("DR11a holds: only honest and last-price-first close every deal.");
        } else {
            System.out.println("DR11a FAILS. Close every deal: " + alwaysCloses + ".");
            System.exit(1);
        }
        BuyToScrap scrap = BuyToScrap.run(pack, SEEDS);
        write(reports, "buy-to-scrap.csv", scrap.csv());
        System.out.println(scrap.verdict());
        LotPrices lots = LotPrices.run(pack, LotPrices.LOTS);
        write(reports, "lot-prices.csv", lots.csv());
        System.out.println(lots.verdict());
        MarketDays market = MarketDays.run(pack, MarketDays.GAMES, MarketDays.DAYS);
        write(reports, "market-days.csv", market.csv());
        System.out.println(market.verdict());
        Pace pace = Pace.run(pack, Pace.GAMES, MarketDays.DAYS);
        write(reports, "pace.csv", pace.csv());
        System.out.println(pace.verdict());
        if (!scrap.loses() || !market.noDeadEnd() || !pace.holds()) {
            System.exit(1);
        }
    }

    private static File write(File reports, String name, String csv) throws IOException {
        File report = new File(reports, name);
        Files.write(report.toPath(), csv.getBytes(StandardCharsets.UTF_8));
        return report;
    }

    static List<Direction> directions(CustomerTypeDef type) {
        List<Direction> ways = new ArrayList<>();
        if (type.sells()) {
            ways.add(Direction.SELLS);
        }
        if (type.buys()) {
            ways.add(Direction.BUYS);
        }
        return ways;
    }

    private static String read(File folder, String name) throws IOException {
        return new String(Files.readAllBytes(new File(folder, name).toPath()), StandardCharsets.UTF_8);
    }
}
