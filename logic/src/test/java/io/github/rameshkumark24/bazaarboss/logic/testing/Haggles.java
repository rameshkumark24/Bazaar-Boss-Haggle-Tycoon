package io.github.rameshkumark24.bazaarboss.logic.testing;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.content.SlicePack;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitStatus;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import java.util.Collections;

/** Helpers for rule tests that haggle with the slice's emotional seller. */
public final class Haggles {

    public static final ContentPack PACK = SlicePack.create();
    public static final BazaarSteps STEPS = PACK.steps();

    private Haggles() {
    }

    public static PersonalityDef emotional() {
        return PACK.personality(SlicePack.EMOTIONAL_SELLER);
    }

    /** A seller asking {@code opening}, who'd walk away below {@code walkAway}. */
    public static Visit seller(long walkAway, long opening, int patience, int mood) {
        OfferedItem lamp = new OfferedItem(SlicePack.BRASS_LAMP, 4, false, Collections.<String>emptyList());
        return new Visit(1, SlicePack.WALK_IN_SELLER, null, Direction.SELLS, null, lamp, walkAway, opening, patience, mood,
                VisitStatus.HAGGLING, false);
    }

    /** A seller as the game would make one, from this seed. */
    public static Visit sellerFromSeed(long seed) {
        return VisitFactory.walkInSeller(1, PACK.customerType(SlicePack.WALK_IN_SELLER), emotional(),
                PACK.item(SlicePack.BRASS_LAMP), PACK.tuning(), STEPS, Rng.seeded(seed));
    }

    public static Haggle opened(Visit visit) {
        return VisitFactory.openHaggle(visit);
    }

    /** A legal offer, drawn at random: from the player's last offer up to a step below the table. */
    public static long randomOffer(Haggle haggle, Rng draw) {
        long low = Math.max(1, haggle.lastPlayerOffer());
        long high = STEPS.previous(haggle.tablePrice());
        if (low > high) {
            return -1;
        }
        long span = Math.min(high - low, Integer.MAX_VALUE - 1);
        return STEPS.floor(low + draw.nextInt((int) span + 1));
    }
}
