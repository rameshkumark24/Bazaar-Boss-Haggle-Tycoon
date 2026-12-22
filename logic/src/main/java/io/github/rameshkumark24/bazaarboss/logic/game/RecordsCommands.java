package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;

/**
 * The records' commands (TRD §5.2; LLD §3.1). Each takes the turn the screen last saw: an older one returns
 * {@link Rejected#STALE_TURN} and changes nothing (IN-1). Each that goes through makes one commit.
 */
public final class RecordsCommands {

    private final Game game;

    RecordsCommands(Game game) {
        this.game = game;
    }

    /**
     * "Got it" on a first-time hint: it never shows again, even after a restart (F1; §7.10, never twice). Only the
     * hint showing now can be dismissed: any other is refused and changes nothing.
     */
    public Outcome<HaggleStep> dismissHint(TurnRef turn, String hintId) {
        if (!game.isCurrent(turn)) {
            return Outcome.rejected(Rejected.STALE_TURN);
        }
        String showing = game.steps().haggle().hintId();
        if (showing == null || !showing.equals(hintId)) {
            return Outcome.rejected(Rejected.NOT_AVAILABLE);
        }
        game.state().noteHintSeen(hintId);
        game.commit();
        return Outcome.ok(game.steps().haggle());
    }
}
