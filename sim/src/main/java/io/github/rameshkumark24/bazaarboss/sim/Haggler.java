package io.github.rameshkumark24.bazaarboss.sim;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.content.RegularDef;
import io.github.rameshkumark24.bazaarboss.logic.game.Habit;
import io.github.rameshkumark24.bazaarboss.logic.game.HabitMatch;
import io.github.rameshkumark24.bazaarboss.logic.game.Habits;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** How a simulated player haggles: which habit it plays against the customer on screen. */
interface Haggler {

    String id();

    Habit against(HaggleView customer);

    /** Every one of DR11's habits, each against everyone, then the reader. */
    static List<Haggler> all(ContentPack pack) {
        List<Haggler> all = new ArrayList<>();
        for (Habit habit : Habits.ALL) {
            all.add(new Always(habit));
        }
        all.add(Reader.of(pack));
        return Collections.unmodifiableList(all);
    }

    /** One habit against everyone (DR11). */
    final class Always implements Haggler {
        private final Habit habit;

        Always(Habit habit) {
            this.habit = habit;
        }

        @Override
        public String id() {
            return habit.id();
        }

        @Override
        public Habit against(HaggleView customer) {
            return habit;
        }
    }

    /**
     * A player who has learned the game: against each kind of customer, each way they trade, the habit that makes the
     * most there. It's the nearest the habits come to playing well, so it's the one whose pace means something.
     */
    final class Reader implements Haggler {
        static final String ID = "reader";
        /** Enough customers to tell the habits apart: DR11's tournament plays 2,000. */
        private static final int SEEDS = 300;

        private final Map<String, Habit> best;

        private Reader(Map<String, Habit> best) {
            this.best = best;
        }

        static Reader of(ContentPack pack) {
            Map<String, Habit> best = new HashMap<>();
            for (CustomerTypeDef type : pack.customerTypes()) {
                for (Direction direction : BotTournament.directions(type)) {
                    long most = Long.MIN_VALUE;
                    for (Habit habit : Habits.ALL) {
                        long made = made(pack, type, direction, habit);
                        if (made > most) {
                            most = made;
                            best.put(key(type.nameLineId(), direction == Direction.SELLS), habit);
                        }
                    }
                }
            }
            // A regular the player has dealt with goes by their own name, and haggles as their type does (Phase 20a).
            for (RegularDef regular : pack.regulars()) {
                String type = pack.customerType(regular.customerTypeId()).nameLineId();
                for (boolean buying : new boolean[] {true, false}) {
                    if (best.containsKey(key(type, buying))) {
                        best.put(key(regular.nameLineId(), buying), best.get(key(type, buying)));
                    }
                }
            }
            return new Reader(best);
        }

        /** What the habit makes of these customers, in bp of the items' worth. */
        private static long made(ContentPack pack, CustomerTypeDef type, Direction direction, Habit habit) {
            PersonalityDef personality = pack.personality(type.personalityId());
            long total = 0;
            for (long seed = 1; seed <= SEEDS; seed++) {
                ItemDef item = pack.items().get((int) ((seed - 1) % pack.items().size()));
                long worth = VisitFactory.worth(item, HabitMatch.condition(item, seed), pack.tuning());
                HabitMatch.Result played = HabitMatch.play(habit, HabitMatch.customer(pack, type, direction, item, seed),
                        personality, type.loves(item.categoryId()), worth, pack.steps(), HabitMatch.callBack(seed));
                if (played.deal()) {
                    total += (direction == Direction.SELLS ? worth - played.price() : played.price() - worth) * 10_000
                            / worth;
                }
            }
            return total;
        }

        private static String key(String nameLineId, boolean buying) {
            return nameLineId + (buying ? " sells" : " buys");
        }

        @Override
        public String id() {
            return ID;
        }

        @Override
        public Habit against(HaggleView customer) {
            return best.get(key(customer.customerLineId(), customer.buying()));
        }

        @Override
        public String toString() {
            List<String> lines = new ArrayList<>();
            for (Map.Entry<String, Habit> entry : best.entrySet()) {
                lines.add(entry.getKey() + ": " + entry.getValue().id());
            }
            Collections.sort(lines);
            return String.join("; ", lines);
        }
    }
}
