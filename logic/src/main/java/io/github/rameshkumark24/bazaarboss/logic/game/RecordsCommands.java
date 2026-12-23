package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Clock;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.records.PlayClock;
import io.github.rameshkumark24.bazaarboss.logic.records.StatsText;

import java.util.function.UnaryOperator;

/**
 * The records' commands (TRD §5.2; LLD §3.1). Each takes the turn the screen last saw: an older one returns
 * {@link Rejected#STALE_TURN} and changes nothing (IN-1). Each that goes through makes one commit.
 */
public final class RecordsCommands {

    private final Game game;
    /** When the last tap was: the UI's own rhythm, never saved. */
    private final PlayClock playing = new PlayClock();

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

    /** The same "Got it", on the stall's hint: the stall, without it (Phase 22). */
    public Outcome<StallStep> dismissStallHint(TurnRef turn, String hintId) {
        Rejected refused = game.refuseAtStall(turn);
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        String showing = game.steps().stall(null).hintId();
        if (showing == null || !showing.equals(hintId)) {
            return Outcome.rejected(Rejected.NOT_AVAILABLE);
        }
        game.state().noteHintSeen(hintId);
        game.commit();
        return Outcome.ok(game.steps().stall(null));
    }

    /** A tap, anywhere: time near one is play (F18; MS-4). Nothing is committed: the next commit writes it. */
    public void noteTap(Clock clock) {
        game.state().stats().notePlayTime(playing.tap(clock.monotonicMs()));
    }

    /** The game goes to the background: play stops until the next tap (MS-4). Nothing is committed here either. */
    public void noteLeft(Clock clock) {
        game.state().stats().notePlayTime(playing.leave(clock.monotonicMs()));
    }

    /**
     * Share my stats' exact text (F18; TRD §5.3), today's deals counted. A query: it commits nothing.
     *
     * @param words the words of a line, by its ID: the best deal's item
     * @param app this build's version, as Settings shows it
     */
    public String statsText(UnaryOperator<String> words, String app) {
        GameState state = game.state();
        DealRecord best = state.records().bestWith(state.day().deals());
        return StatsText.of(state.stats(), best,
                best == null ? null : words.apply(game.pack().item(best.itemDefId()).nameLineId()),
                state.player().tier(), game.comeBack().today(), app, Game.saveFormat());
    }
}
