package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.LineId;

/**
 * Says when bad faith happened (DR22; LLD §2.4): the amounts are tuning, in content. The haggle's own history
 * carries it, so the save needs no field: an insulting lowball on something a collector loves, while buying
 * from them. Asking a collector too much for a loved item annoys them, but DR22 names only the lowball. Selling
 * a known fake at a genuine price joins when fakes do (Phase 15).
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
}
