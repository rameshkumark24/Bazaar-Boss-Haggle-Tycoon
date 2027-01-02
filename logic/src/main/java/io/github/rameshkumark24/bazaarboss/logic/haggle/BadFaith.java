package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;

/**
 * Says when bad faith happened (DR22; LLD §2.4): the amounts are tuning, in content. The haggle's own history
 * carries the lowball, so the save needs no field: an insulting lowball on something a collector loves, while
 * buying from them. Asking a collector too much for a loved item annoys them, but DR22 names only the lowball.
 * And selling a known fake at a genuine price: a fake the player has found out, sold for more than its worth,
 * its scrap value (the owner, 2026-12-15; Phase 15). At or below its worth, it's a fair sale.
 */
public final class BadFaith {

    private BadFaith() {
    }

    /** Whether the player dealt in bad faith in this haggle: lowballed a collector on something they love. */
    public static boolean in(Visit visit, Haggle haggle) {
        if (visit.direction() != Direction.SELLS) {
            return false;
        }
        for (Offer offer : haggle.offers()) {
            if (offer.by() == Party.PLAYER && LineId.REASON_INSULT_LOVED.equals(offer.reasonId())) {
                return true;
            }
        }
        return false;
    }

    /**
     * The least an offer can be without being that lowball, ₹: for the price the game suggests, and its warning before a
     * lower one is offered (PRD F2, F22; Phase 30b). 0 when no offer here can cost reputation: the player is selling, or
     * this customer doesn't love the item. The price on the table itself when every offer would.
     */
    static long fairFrom(Visit visit, Haggle haggle, PersonalityDef def, boolean loved, BazaarSteps steps) {
        if (!loved || visit.direction() != Direction.SELLS) {
            return 0;
        }
        Personality personality = Personalities.of(def);
        long fair = haggle.tablePrice();
        for (long lower = steps.previous(fair); lower >= 1 && !personality.judge(new Round(Side.BUYING,
                haggle.tablePrice(), lower, haggle.lastPlayerOffer(), haggle.round(), true)).badFaith;
                lower = steps.previous(lower)) {
            fair = lower;
        }
        return fair;
    }

    /**
     * Whether a sale is of a known fake at a genuine price (DR22): the player had seen its giveaway clue, and the
     * price is above its scrap value. Unknowingly is {@link #soldUnknownFake}'s.
     */
    public static boolean soldKnownFake(boolean knownFake, long scrapValue, long price) {
        return knownFake && price > scrapValue;
    }

    /**
     * Whether a sale is of a fake the player hadn't found out, at a genuine price (Q5): its buyer finds out by the
     * day's end, which costs a third as much. At or below its scrap value, the price was fair either way.
     */
    public static boolean soldUnknownFake(boolean fake, boolean knownFake, long scrapValue, long price) {
        return fake && !knownFake && price > scrapValue;
    }
}
