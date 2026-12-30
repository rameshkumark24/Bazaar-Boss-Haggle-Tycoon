package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Gender;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.day.DayPhase;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Response;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.haggle.WalkedAway;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The haggle lab (PRD F2 AC9, F3 AC3; LLD §5). One habit against one seeded customer, round by round, through the
 * tournament's own match, so what the lab shows is what DR11 scored; and a week of customers through the real
 * game, by personality and gender. It shows the walk-away price, which no screen a player sees may know (DR7):
 * only {@code devtools}, the simulator and tests may use it (LLD §2.3).
 */
public final class HaggleLab {

    /** A week, for F3 AC3: seven market days, of 5–8 customers each (DR40). */
    public static final int DAYS = 7;

    /** More steps than any week takes: a week that runs on is a bug, not a long week. */
    private static final int WEEK_STEPS_MAX = 10_000;
    /** The cash a lab view is drawn with: enough that it never limits an offer, as in the tournament. */
    static final long CASH = 10_000_000;
    private HaggleLab() {
    }

    /** How the customer answered a move. */
    public enum Answer {
        COUNTER,
        DEAL,
        WALK
    }

    /** The customer types, in the pack's order. */
    public static List<String> typeIds(ContentPack pack) {
        List<String> ids = new ArrayList<>();
        for (CustomerTypeDef type : pack.customerTypes()) {
            ids.add(type.id());
        }
        return ids;
    }

    /** Whether this type sells to the player: the player is buying. */
    public static boolean theySell(ContentPack pack, String typeId) {
        return pack.customerType(typeId).sells();
    }

    /** Whether this type buys from the player: the player is selling. */
    public static boolean theyBuy(ContentPack pack, String typeId) {
        return pack.customerType(typeId).buys();
    }

    public static String personalityOf(ContentPack pack, String typeId) {
        return pack.customerType(typeId).personalityId();
    }

    /** The items, in the pack's order. */
    public static List<String> itemIds(ContentPack pack) {
        List<String> ids = new ArrayList<>();
        for (ItemDef item : pack.items()) {
            ids.add(item.id());
        }
        return ids;
    }

    /** An item's name, as a line ID. */
    public static String itemLineId(ContentPack pack, String itemId) {
        return pack.item(itemId).nameLineId();
    }

    /** How an item is drawn: its art kit, {@code shape:material} (Phase 15; the dev tools' item sheet). */
    public static String itemArtKit(ContentPack pack, String itemId) {
        return pack.item(itemId).artKit();
    }

    /** The habits, in the tournament report's order. */
    public static List<String> habitIds() {
        List<String> ids = new ArrayList<>();
        for (Habit habit : Habits.ALL) {
            ids.add(habit.id());
        }
        return ids;
    }

    /**
     * One habit against the seed's customer of this type, who sells to the player when {@code theySell}, over
     * this item: every round, as the tournament's match plays it.
     */
    public static Run play(ContentPack pack, String typeId, boolean theySell, String itemId, String habitId,
            long seed) {
        CustomerTypeDef type = pack.customerType(typeId);
        PersonalityDef personality = pack.personality(type.personalityId());
        ItemDef item = pack.item(itemId);
        int condition = HabitMatch.condition(item, seed);
        Direction direction = theySell ? Direction.SELLS : Direction.BUYS;
        Visit visit = HabitMatch.customer(pack, type, direction, item, seed);
        // The same customer again, for the opening as the screen shows it: a visit opens its haggle only once.
        Visit preview = HabitMatch.customer(pack, type, direction, item, seed);
        long market = VisitFactory.worth(item, condition, pack.tuning());
        HaggleView opening = HaggleView.of(preview, VisitFactory.openHaggle(preview), type, personality, item,
                condition, market, pack.steps(), CASH);
        long walkAway = visit.walkAway();
        List<Round> rounds = new ArrayList<>();
        HabitMatch.Result result = HabitMatch.play(Habits.byId(habitId), visit, personality,
                type.loves(item.categoryId()), pack.steps(), HabitMatch.callBack(seed),
                (move, response, after, haggle) -> rounds.add(round(move, response, after, haggle, type, personality,
                        item, condition, pack)));
        return new Run(typeId, personality.id(), habitId, VisitFactory.worth(item, condition, pack.tuning()),
                walkAway, opening, rounds, result);
    }

    /**
     * A week of market days, as the game plans and serves them, from a new game with this seed (F3 AC3; K16). Each
     * morning the stall opens; the first customer waiting is served each time; the player takes each price the
     * cash covers and walks away from the rest, so stock builds and buyers come; each evening starts the next day.
     */
    public static Week week(ContentPack pack, long seed) {
        // On the replays' day and version, so a week plays the same on every run.
        Game game = Game.newGame(pack, Replay.SLICE_DAY, (seq, document) -> { }, seed, Replay.VERSION_CODE);
        WeekCount count = new WeekCount(pack);
        for (int steps = 0; steps < WEEK_STEPS_MAX; steps++) {
            if (!game.atStall()) {
                Haggle haggle = game.state().day().haggle();
                if (haggle == null) {
                    taken(game.haggle().continueToNext(game.turn()), "continue");
                    continue;
                }
                count.met(game.state().day().visit(haggle.visitId()));
                takeOrLeave(game);
                continue;
            }
            StallStep stall = game.stall().current();
            if (stall.phase() == DayPhase.MORNING) {
                taken(game.stall().openStall(game.turn()), "open the stall");
            } else if (stall.phase() == DayPhase.TRADING) {
                if (stall.waiting().isEmpty()) {
                    throw new IllegalStateException("day " + stall.dayNumber() + " trades with nobody waiting");
                }
                taken(game.stall().serve(game.turn(), stall.waiting().get(0).visitId()), "serve");
            } else if (stall.dayNumber() < DAYS) {
                taken(game.stall().startNextDay(game.turn()), "start the next day");
            } else {
                return count.week();
            }
        }
        throw new IllegalStateException("a week of " + DAYS + " days took more than " + WEEK_STEPS_MAX + " steps");
    }

    /** The week's player: the customer's price when the cash covers it, or no deal, a call-back's either. */
    private static void takeOrLeave(Game game) {
        if (game.haggle().current().haggle().acceptAvailable()) {
            taken(game.haggle().accept(game.turn()), "accept");
            return;
        }
        taken(game.haggle().walkAway(game.turn()), "walk away");
        if (game.haggle().current().haggle() != null) {
            taken(game.haggle().walkAway(game.turn()), "walk away from the call-back");
        }
    }

    /** Who came in the week, as it's played. */
    private static final class WeekCount {
        private final ContentPack pack;
        private final Map<String, Integer> byPersonality = new LinkedHashMap<>();
        private final Set<Long> visits = new HashSet<>();
        private int women;
        private int men;

        WeekCount(ContentPack pack) {
            this.pack = pack;
            for (PersonalityDef personality : pack.personalities()) {
                byPersonality.put(personality.id(), 0);
            }
        }

        /** Each haggle met must be a new customer: a refused step would count the same one again, unseen. */
        void met(Visit visit) {
            if (!visits.add(visit.id())) {
                throw new IllegalStateException("visit " + visit.id() + " of the week was met twice");
            }
            CustomerTypeDef type = pack.customerType(visit.customerTypeId());
            byPersonality.put(type.personalityId(), byPersonality.get(type.personalityId()) + 1);
            if (type.gender() == Gender.FEMALE) {
                women++;
            } else {
                men++;
            }
        }

        Week week() {
            return new Week(byPersonality, women, men);
        }
    }

    /** A step the week's player takes must be taken: a refusal would skew the counts without a sound. */
    private static void taken(Outcome<?> outcome, String step) {
        if (!outcome.isOk()) {
            throw new IllegalStateException("the week's " + step + " was refused: " + outcome.reason());
        }
    }

    private static Round round(Habit.Move move, Response response, Visit visit, Haggle haggle, CustomerTypeDef type,
            PersonalityDef personality, ItemDef item, int condition, ContentPack pack) {
        HaggleView after = HaggleView.of(visit, haggle, type, personality, item, condition,
                VisitFactory.worth(item, condition, pack.tuning()), pack.steps(), CASH);
        switch (response.kind()) {
            case DEAL:
                return new Round(move, Answer.DEAL, response.price(), null, after);
            case WALK:
                // As the game hands it out: the personality's words, the customer's variant (Steps.haggle).
                return new Round(move, Answer.WALK, -1, WalkedAway.of(personality, type.gender(), visit.id(),
                        response.lessonLineId(), 0, null).lessonLineId(), after);
            default:
                return new Round(move, Answer.COUNTER, response.price(), null, after);
        }
    }

    /** One habit's haggle with one customer, start to end. */
    public static final class Run {
        private final String typeId;
        private final String personalityId;
        private final String habitId;
        private final long worth;
        private final long walkAway;
        private final HaggleView opening;
        private final List<Round> rounds;
        private final HabitMatch.Result result;

        Run(String typeId, String personalityId, String habitId, long worth, long walkAway, HaggleView opening,
                List<Round> rounds, HabitMatch.Result result) {
            this.typeId = typeId;
            this.personalityId = personalityId;
            this.habitId = habitId;
            this.worth = worth;
            this.walkAway = walkAway;
            this.opening = opening;
            this.rounds = Collections.unmodifiableList(rounds);
            this.result = result;
        }

        public String typeId() {
            return typeId;
        }

        public String personalityId() {
            return personalityId;
        }

        public String habitId() {
            return habitId;
        }

        /** What the item is worth in its condition: the tournament scores against it. */
        public long worth() {
            return worth;
        }

        /** The price the customer won't go past (DR6): the lab's alone to show (DR7). */
        public long walkAway() {
            return walkAway;
        }

        /** The haggle before the habit's first move. */
        public HaggleView opening() {
            return opening;
        }

        public List<Round> rounds() {
            return rounds;
        }

        public boolean deal() {
            return result.deal();
        }

        /** The deal's price, or −1. */
        public long dealPrice() {
            return result.price();
        }

        /** Whether the player dealt in bad faith (DR22). */
        public boolean badFaith() {
            return result.badFaith();
        }
    }

    /** One move and the customer's answer, with the haggle as it left it. */
    public static final class Round {
        private final Habit.Move move;
        private final Answer answer;
        private final long price;
        private final String lessonLineId;
        private final HaggleView after;

        Round(Habit.Move move, Answer answer, long price, String lessonLineId, HaggleView after) {
            this.move = move;
            this.answer = answer;
            this.price = price;
            this.lessonLineId = lessonLineId;
            this.after = after;
        }

        public Habit.Move.Kind move() {
            return move.kind();
        }

        /** The habit's offer, or −1 for any other move. */
        public long offered() {
            return move.price();
        }

        public Answer answer() {
            return answer;
        }

        /** The counter's price or the deal's; −1 after a walk-away. */
        public long price() {
            return price;
        }

        /** A walk-away's Lesson line, as the customer's variant ({@code .m} or {@code .f}); null otherwise. */
        public String lessonLineId() {
            return lessonLineId;
        }

        /** The haggle after the answer: the mood, the patience, every line so far. */
        public HaggleView after() {
            return after;
        }
    }

    /** Who came in a week: by personality, in the pack's order, and women and men (F3 AC3). */
    public static final class Week {
        private final Map<String, Integer> byPersonality;
        private final int women;
        private final int men;

        Week(Map<String, Integer> byPersonality, int women, int men) {
            this.byPersonality = Collections.unmodifiableMap(byPersonality);
            this.women = women;
            this.men = men;
        }

        public int customers() {
            return women + men;
        }

        public Map<String, Integer> byPersonality() {
            return byPersonality;
        }

        public int women() {
            return women;
        }

        public int men() {
            return men;
        }

        /** The personalities nobody brought this week. */
        public List<String> missing() {
            List<String> missing = new ArrayList<>();
            for (Map.Entry<String, Integer> count : byPersonality.entrySet()) {
                if (count.getValue() == 0) {
                    missing.add(count.getKey());
                }
            }
            return missing;
        }

        /** F3 AC3: every personality, and women as well as men. */
        public boolean metEveryone() {
            return missing().isEmpty() && women > 0 && men > 0;
        }
    }
}
