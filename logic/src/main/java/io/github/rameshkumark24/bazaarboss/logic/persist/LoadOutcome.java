package io.github.rameshkumark24.bazaarboss.logic.persist;

import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/** What a launch found on disk (LLD §4.1). Screens get the kind and the problem; the state goes to Game.resume. */
public final class LoadOutcome {

    /** The ways a load ends. The slice produces the first two and the last two; Phase 13 the rest. */
    public enum Kind {
        FIRST_LAUNCH,
        LOADED,
        REPAIRED,
        RESTORED_FROM_BACKUP,
        /** Nothing readable: "Couldn't read your save or its backups, so a new game has started." */
        UNREADABLE,
        /** From a newer build, or newer content: never touched (TRD §4.10; F15 AC7). */
        NEWER_SAVE
    }

    private final Kind kind;
    private final GameState state;
    private final String problem;

    private LoadOutcome(Kind kind, GameState state, String problem) {
        this.kind = kind;
        this.state = state;
        this.problem = problem;
    }

    static LoadOutcome firstLaunch() {
        return new LoadOutcome(Kind.FIRST_LAUNCH, null, null);
    }

    static LoadOutcome loaded(GameState state) {
        return new LoadOutcome(Kind.LOADED, state, null);
    }

    /** Loaded after a repair (SV-3): the notes say what was fixed, for a report; the player sees nothing. */
    static LoadOutcome repaired(GameState state, String notes) {
        return new LoadOutcome(Kind.REPAIRED, state, notes);
    }

    static LoadOutcome unreadable(String problem) {
        return new LoadOutcome(Kind.UNREADABLE, null, problem);
    }

    static LoadOutcome newerSave(String problem) {
        return new LoadOutcome(Kind.NEWER_SAVE, null, problem);
    }

    public Kind kind() {
        return kind;
    }

    /** Whether there's a game to resume: loaded, repaired or restored from a backup. */
    public boolean hasGame() {
        return state != null;
    }

    /** The loaded game, for Game.resume. */
    public GameState state() {
        Check.state(state != null, "a " + kind + " load has no game in it");
        return state;
    }

    /** What went wrong, for the report, or null. */
    public String problem() {
        return problem;
    }

    @Override
    public String toString() {
        return problem == null ? kind.toString() : kind + ": " + problem;
    }
}
