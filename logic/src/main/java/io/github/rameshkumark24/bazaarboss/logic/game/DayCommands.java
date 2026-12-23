package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.content.TeaserDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.day.DayPhase;
import io.github.rameshkumark24.bazaarboss.logic.day.KanakkuView;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.player.Goal;
import io.github.rameshkumark24.bazaarboss.logic.player.PlayerState;
import io.github.rameshkumark24.bazaarboss.logic.player.TierUpView;

/**
 * The day's end (PRD F10, F7; TRD §5.2): the kanakku, the upgrade it offers, and the way on to the stall's evening.
 * The day itself ends in {@link StallCommands}, as its last customer goes. Each command takes the turn the screen
 * last saw: an older one returns {@link Rejected#STALE_TURN} and changes nothing (IN-1), so a double tap upgrades
 * once.
 */
public final class DayCommands {

    private final Game game;

    DayCommands(Game game) {
        this.game = game;
    }

    /** What the kanakku shows now: the evening has one. A query: it commits nothing. */
    public DayStep current() {
        GameState state = game.state();
        PlayerState player = state.player();
        Tuning numbers = game.pack().tuning();
        TeaserDef teaser = game.pack().teaser(state.records().pendingTeaserId());
        KanakkuView kanakku = KanakkuView.of(state.day().kanakku(), state.records().bestDealEver(),
                teaser == null ? null : teaser.lineId(), game.pack());
        return new DayStep(game.turn(), player.cash(), player.reputation(), player.dayNumber(), game.steps().goal(), kanakku,
                Goal.canUpgrade(player, numbers.goal()),
                game.owes(OwedResult.Kind.TIER_UP) ? TierUpView.toShop(numbers.stall()) : null);
    }

    /** Upgrade (F7 AC3): the stall becomes a shop, no cash is taken, and its card is owed until dismissed (LC-3). */
    public Outcome<DayStep> upgrade(TurnRef turn) {
        Rejected refused = refuse(turn);
        if (refused == null && (game.owes(OwedResult.Kind.TIER_UP)
                || !Goal.canUpgrade(game.state().player(), game.pack().tuning().goal()))) {
            refused = Rejected.NOT_AVAILABLE;
        }
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        Goal.upgrade(game.state().player(), game.pack().tuning().goal());
        game.state().stats().noteShop();
        game.state().owe(OwedResult.tierUp());
        game.commit();
        return Outcome.ok(current());
    }

    /** The tier-up card's Continue: it's been seen, and won't show again. */
    public Outcome<DayStep> dismissTierUp(TurnRef turn) {
        Rejected refused = refuse(turn);
        if (refused == null && !game.owes(OwedResult.Kind.TIER_UP)) {
            refused = Rejected.NOT_AVAILABLE;
        }
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        game.state().dismissOwed();
        game.commit();
        return Outcome.ok(current());
    }

    /** Continue: the kanakku is done with, and the stall's evening comes next. The day stays finished (PRD §7.7). */
    public Outcome<StallStep> close(TurnRef turn) {
        Rejected refused = refuse(turn);
        if (refused == null && game.owes(OwedResult.Kind.TIER_UP)) {
            refused = Rejected.NOT_AVAILABLE;
        }
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        game.state().day().kanakku().close();
        game.commit();
        return Outcome.ok(game.steps().stall(null));
    }

    private Rejected refuse(TurnRef turn) {
        if (!game.isCurrent(turn)) {
            return Rejected.STALE_TURN;
        }
        return game.state().day().phase() == DayPhase.EVENING && game.kanakkuOpen() ? null : Rejected.NOT_AVAILABLE;
    }
}
