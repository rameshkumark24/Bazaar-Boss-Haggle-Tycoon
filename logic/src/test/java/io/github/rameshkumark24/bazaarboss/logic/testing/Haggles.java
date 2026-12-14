package io.github.rameshkumark24.bazaarboss.logic.testing;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleRules;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Response;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Side;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitStatus;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Helpers for rule tests: the slice's emotional seller, and any customer type of the real pack, buying or
 * selling.
 */
public final class Haggles {

    public static final ContentPack PACK = Packs.slice();
    public static final BazaarSteps STEPS = PACK.steps();
    /** The owned item a test buyer wants: the rules never look it up. */
    public static final long WANTED_ITEM = 1;
    /** The reputation meter's middle, where it neither helps nor hurts (F8). */
    public static final int MIDDLE = Tuning.REPUTATION_MIDDLE;

    private Haggles() {
    }

    public static PersonalityDef emotional() {
        return PACK.personality(Packs.EMOTIONAL_SELLER);
    }

    /** A seller asking {@code opening}, who'd walk away below {@code walkAway}. */
    public static Visit seller(long walkAway, long opening, int patience, int mood) {
        OfferedItem lamp = new OfferedItem(Packs.BRASS_LAMP, 4, false, Collections.<String>emptyList());
        return new Visit(1, Packs.WALK_IN_SELLER, null, Direction.SELLS, null, lamp, walkAway, opening, patience,
                patience, mood, VisitStatus.WAITING, false);
    }

    /** The same seller partway through: {@code patience} left of the {@code patienceMax} they arrived with. */
    public static Visit seller(long walkAway, long opening, int patience, int patienceMax, int mood) {
        OfferedItem lamp = new OfferedItem(Packs.BRASS_LAMP, 4, false, Collections.<String>emptyList());
        return new Visit(1, Packs.WALK_IN_SELLER, null, Direction.SELLS, null, lamp, walkAway, opening, patience,
                patienceMax, mood, VisitStatus.WAITING, false);
    }

    /** A buyer offering {@code opening}, who'd walk away above {@code walkAway}. */
    public static Visit buyer(String customerTypeId, long walkAway, long opening, int patience, int mood) {
        return new Visit(1, customerTypeId, null, Direction.BUYS, WANTED_ITEM, null, walkAway, opening, patience,
                patience, mood, VisitStatus.WAITING, false);
    }

    /** A seller as the game would make one, from this seed. */
    public static Visit sellerFromSeed(long seed) {
        return VisitFactory.walkInSeller(1, PACK.customerType(Packs.WALK_IN_SELLER), emotional(),
                PACK.item(Packs.BRASS_LAMP), PACK.tuning(), STEPS, Rng.seeded(seed), MIDDLE);
    }

    /** A customer of this type trading this way, as the game would make one, from this seed. */
    public static Visit fromSeed(CustomerTypeDef type, Direction direction, long seed) {
        ItemDef lamp = PACK.item(Packs.BRASS_LAMP);
        PersonalityDef personality = PACK.personality(type.personalityId());
        Rng rng = Rng.seeded(seed);
        if (direction == Direction.SELLS) {
            return VisitFactory.walkInSeller(1, type, personality, lamp, PACK.tuning(), STEPS, rng, MIDDLE);
        }
        int condition = lamp.conditionMin() + rng.nextInt(lamp.conditionMax() - lamp.conditionMin() + 1);
        return VisitFactory.buyer(1, type, personality, lamp, condition, WANTED_ITEM, PACK.tuning(), STEPS, rng,
                MIDDLE, false);
    }

    /** Every customer type in the pack, with each way it trades: the pairs a rule must hold for. */
    public static List<Object[]> everyTypeAndDirection() {
        List<Object[]> pairs = new ArrayList<>();
        for (CustomerTypeDef type : PACK.customerTypes()) {
            if (type.sells()) {
                pairs.add(new Object[] {type, Direction.SELLS});
            }
            if (type.buys()) {
                pairs.add(new Object[] {type, Direction.BUYS});
            }
        }
        return pairs;
    }

    public static PersonalityDef personalityOf(Visit visit) {
        return PACK.personality(PACK.customerType(visit.customerTypeId()).personalityId());
    }

    /** Whether this visit's customer loves the lamp's category. */
    public static boolean loves(Visit visit) {
        return PACK.customerType(visit.customerTypeId()).loves(PACK.item(Packs.BRASS_LAMP).categoryId());
    }

    /** The round with this visit's own customer, as the game plays it. */
    public static Response respond(Visit visit, Haggle haggle, long offer) {
        return HaggleRules.respond(visit, haggle, personalityOf(visit), loves(visit), STEPS, offer);
    }

    public static Haggle opened(Visit visit) {
        return VisitFactory.openHaggle(visit);
    }

    /** A legal offer, drawn at random: from the player's last offer up to a step below the table. Buying only. */
    public static long randomOffer(Haggle haggle, Rng draw) {
        return randomOffer(Side.BUYING, haggle, draw);
    }

    /**
     * A legal offer on this side, drawn at random, on the grid, or −1 when there's none: between the player's
     * last offer and a step past the table in their favour. Selling, before the first price, up to twice the
     * table.
     */
    public static long randomOffer(Side side, Haggle haggle, Rng draw) {
        long table = haggle.tablePrice();
        long last = haggle.lastPlayerOffer();
        long low;
        long high;
        if (side == Side.BUYING) {
            low = Math.max(1, last);
            high = STEPS.previous(table);
        } else {
            low = STEPS.next(table);
            high = last >= 0 ? last : STEPS.floor(Money.applyBp(table, 20_000));
        }
        if (low > high) {
            return -1;
        }
        long span = Math.min(high - low, Integer.MAX_VALUE - 1);
        return side.roundForPlayer(STEPS, low + draw.nextInt((int) span + 1));
    }
}
