package io.github.rameshkumark24.bazaarboss.sim;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentFormatException;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * DR11's tournament (F3 AC1; HE-3): every bot against every customer type, each way the type trades, over the
 * same seeded customers, through the real rules. Each seed makes one customer, and every bot meets an
 * identical copy of them, with the same randomness for the call-back, so the bots differ only in habit. At
 * the middle of the reputation meter, before bohni. {@code ./gradlew sim:run} writes the report;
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
        TournamentResult result = new TournamentResult(Bots.ALL, personalities);
        Tuning.Reputation reputation = pack.tuning().reputation();
        for (CustomerTypeDef type : pack.customerTypes()) {
            PersonalityDef personality = pack.personality(type.personalityId());
            for (Direction direction : directions(type)) {
                for (long seed = 1; seed <= seeds; seed++) {
                    ItemDef item = pack.items().get((int) ((seed - 1) % pack.items().size()));
                    boolean loved = type.loves(item.categoryId());
                    int condition = condition(item, seed);
                    long worth = VisitFactory.worth(item, condition, pack.tuning());
                    for (Bot bot : Bots.ALL) {
                        Visit visit = visit(pack, type, personality, item, condition, direction, seed);
                        Match.Result played = Match.play(bot, visit, personality, loved, pack.steps(),
                                Rng.seeded(seed * 7_919 + 17));
                        int change = played.badFaith ? reputation.badFaith()
                                : played.deal() ? reputation.fairDeal() : 0;
                        result.add(bot.id(), personality.id(), direction, worth, played, change);
                    }
                }
            }
        }
        return result;
    }

    /** {@code <content dir> <report.csv>}: runs the tournament, writes the report, and says whether DR11 holds. */
    public static void main(String[] args) throws IOException, ContentFormatException {
        if (args.length != 2) {
            throw new IllegalArgumentException("usage: BotTournament <content dir> <report.csv>");
        }
        File content = new File(args[0]);
        ContentPack pack = ContentPackReader.fromSources(read(content, "items.json"), read(content, "customers.json"),
                read(content, "market.json"), read(content, "tuning.json"));
        long started = System.nanoTime();
        TournamentResult result = run(pack, SEEDS);
        long ms = (System.nanoTime() - started) / 1_000_000;
        File report = new File(args[1]);
        Files.write(report.toPath(), result.csv().getBytes(StandardCharsets.UTF_8));
        System.out.println("BotTournament: " + Bots.ALL.size() + " bots, " + SEEDS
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

    /** The item's condition for this seed: a seller's, as VisitFactory draws it, or a buyer's item's. */
    private static int condition(ItemDef item, long seed) {
        return item.conditionMin() + Rng.seeded(seed).nextInt(item.conditionMax() - item.conditionMin() + 1);
    }

    private static Visit visit(ContentPack pack, CustomerTypeDef type, PersonalityDef personality, ItemDef item,
            int condition, Direction direction, long seed) {
        if (direction == Direction.SELLS) {
            Visit seller = VisitFactory.walkInSeller(1, type, personality, item, pack.tuning(), pack.steps(),
                    Rng.seeded(seed), Tuning.REPUTATION_MIDDLE);
            if (seller.brings().condition() != condition) {
                throw new IllegalStateException("the seller's condition is drawn as VisitFactory draws it");
            }
            return seller;
        }
        return VisitFactory.buyer(1, type, personality, item, condition, 1, pack.tuning(), pack.steps(),
                Tuning.REPUTATION_MIDDLE, false);
    }

    private static String read(File folder, String name) throws IOException {
        return new String(Files.readAllBytes(new File(folder, name).toPath()), StandardCharsets.UTF_8);
    }
}
