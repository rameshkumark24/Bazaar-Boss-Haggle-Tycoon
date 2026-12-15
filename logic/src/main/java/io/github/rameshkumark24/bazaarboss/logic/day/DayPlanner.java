package io.github.rameshkumark24.bazaarboss.logic.day;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Who comes today (PRD F6, DR40; F3 AC3): 5–8 customers [A], every customer type at least once when the day has
 * room, so a week brings every personality, women as well as men (K16), and the rest drawn at random. The order
 * is shuffled with the game's own randomness (TRD §4.3). Whether each buys or sells is decided as they arrive,
 * from what's on display then.
 */
public final class DayPlanner {

    private DayPlanner() {
    }

    /**
     * Today's customer types, in the order they'll come.
     *
     * @param typeIds every customer type, in the pack's order
     * @param first the type that comes first, or null: a new game's walk-in seller (PRD F1)
     */
    public static List<String> plan(Rng rng, List<String> typeIds, int min, int max, String first) {
        Check.arg(!typeIds.isEmpty(), "a day has customer types to plan");
        Check.arg(min >= 1 && min <= max, "a day plans at least one customer, and its fewest is no more than its most");
        Check.arg(first == null || typeIds.contains(first), "the first customer is one of the types");
        int count = min + rng.nextInt(max - min + 1);
        int room = first == null ? count : count - 1;
        List<String> everyone = new ArrayList<>(typeIds);
        if (first != null) {
            everyone.remove(first);
        }
        shuffle(everyone, rng);
        List<String> plan = new ArrayList<>(everyone.subList(0, Math.min(room, everyone.size())));
        while (plan.size() < room) {
            plan.add(typeIds.get(rng.nextInt(typeIds.size())));
        }
        shuffle(plan, rng);
        if (first != null) {
            plan.add(0, first);
        }
        return Collections.unmodifiableList(plan);
    }

    /** Fisher–Yates, from the game's own randomness, so a seed plans the same day on every phone. */
    private static void shuffle(List<String> list, Rng rng) {
        for (int i = list.size() - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            String swap = list.get(i);
            list.set(i, list.get(j));
            list.set(j, swap);
        }
    }
}
