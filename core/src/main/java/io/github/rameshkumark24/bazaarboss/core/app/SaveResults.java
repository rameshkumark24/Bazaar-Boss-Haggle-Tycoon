package io.github.rameshkumark24.bazaarboss.core.app;

import io.github.rameshkumark24.bazaarboss.core.persist.SaveWriter;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveProblem;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The writer's answers, on the render thread (TRD §4.10): each reaches the game once, then every flow, whose tap
 * guard and screen read the game's save health from there (Phase 15a; before it, each flow told the game itself, so
 * every answer reached it once a flow). The writer needs its listener before the game exists, since the game needs
 * the writer's sink, so the game and its flows are connected after; no answer comes before the game's first commit.
 * The flow tests play the writer through this too.
 */
public final class SaveResults implements SaveWriter.Listener {

    /** A screen's flow, waiting on the writer: its tap guard, and its screen's save banner. */
    public interface Flow {

        /** Everything up to {@code seqUpTo} is on disk, and the game knows. */
        void saved(long seqUpTo);

        /** Commit {@code seq} failed, and the game knows why: play goes on (F15 AC4). */
        void saveFailed(long seq);
    }

    private Game game;
    private List<Flow> flows = Collections.emptyList();

    /** The game the answers are for, and its flows, in the order they're told: once, after the game is made. */
    public void connect(Game game, Flow... flows) {
        Check.state(this.game == null, "the writer's answers go to one game");
        Check.arg(game != null && flows.length > 0, "a game, and the flows that show it");
        this.game = game;
        this.flows = Collections.unmodifiableList(new ArrayList<>(Arrays.asList(flows)));
    }

    @Override
    public void committed(long seqUpTo) {
        connected();
        game.committed(seqUpTo);
        for (Flow flow : flows) {
            flow.saved(seqUpTo);
        }
    }

    @Override
    public void commitFailed(long seq, SaveProblem problem) {
        connected();
        game.commitFailed(seq, problem);
        for (Flow flow : flows) {
            flow.saveFailed(seq);
        }
    }

    private void connected() {
        Check.state(game != null, "an answer from the writer before its game was connected");
    }
}
