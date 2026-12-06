package io.github.rameshkumark24.bazaarboss.sim;

import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.haggle.BadFaith;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleRules;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Response;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;

/**
 * One haggle, one bot, through the real rules, exactly as {@code game.HaggleCommands} calls them. The bot's
 * cash never limits it: the tournament measures the habit, not the purse.
 */
final class Match {

    /** More than any patience allows: a haggle still open after this many moves is a bug, not a result. */
    static final int MAX_MOVES = 100;
    private static final long CASH = Long.MAX_VALUE / 4;

    private Match() {
    }

    /** How a haggle ended: at a price, or with no deal (−1); and whether the player dealt in bad faith (DR22). */
    static final class Result {
        final long price;
        final boolean badFaith;
        final int moves;

        Result(long price, boolean badFaith, int moves) {
            this.price = price;
            this.badFaith = badFaith;
            this.moves = moves;
        }

        boolean deal() {
            return price >= 0;
        }
    }

    /**
     * Plays the visit to its end.
     *
     * @param loved whether the customer loves the item's category (F3)
     * @param callBack the game's randomness, for the call-back's draw (DR14)
     */
    static Result play(Bot bot, Visit visit, PersonalityDef personality, boolean loved, BazaarSteps steps,
            Rng callBack) {
        Haggle haggle = VisitFactory.openHaggle(visit);
        for (int move = 1; move <= MAX_MOVES; move++) {
            Bot.Move next = bot.next(new Table(visit, haggle, steps));
            Response response = answer(bot, next, visit, haggle, personality, loved, steps, callBack);
            if (response.kind() == Response.Kind.DEAL) {
                return new Result(response.price(), BadFaith.in(visit, haggle), move);
            }
            if (response.kind() == Response.Kind.WALK) {
                return new Result(-1, BadFaith.in(visit, haggle), move);
            }
        }
        throw new IllegalStateException(bot.id() + "'s haggle never ended: patience must count rounds (DR12)");
    }

    private static Response answer(Bot bot, Bot.Move move, Visit visit, Haggle haggle, PersonalityDef personality,
            boolean loved, BazaarSteps steps, Rng callBack) {
        switch (move.kind) {
            case ACCEPT:
                return HaggleRules.accept(visit, haggle);
            case LAST_PRICE:
                check(bot, HaggleRules.refuseLastPrice(haggle), "asked for the last price");
                return HaggleRules.lastPrice(visit, haggle, personality, steps);
            case WALK:
                return HaggleRules.playerWalksAway(visit, haggle, personality, steps, callBack);
            case OFFER:
                check(bot, HaggleRules.refuseOffer(visit, haggle, steps, move.price, CASH), "offered " + move.price);
                return HaggleRules.respond(visit, haggle, personality, loved, steps, move.price);
            default:
                throw new IllegalStateException("no move " + move.kind);
        }
    }

    /** A bot only makes moves the screen would allow: a refused one is a bug in the bot. */
    private static void check(Bot bot, Rejected refused, String what) {
        if (refused != null) {
            throw new IllegalStateException(bot.id() + " " + what + ", which the rules refuse: " + refused);
        }
    }
}
