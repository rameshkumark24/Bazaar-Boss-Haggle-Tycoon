package io.github.rameshkumark24.bazaarboss.logic.persist;

import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/** What a launch found on disk (LLD §4.1). Screens get the kind and the problem; the state goes to Game.resume. */
public final class LoadOutcome {

    /** The ways a load ends. */
    public enum Kind {
        FIRST_LAUNCH,
        LOADED,
        /** Loaded after a repair (SV-3): the player sees nothing; the notes are kept for a report. */
        REPAIRED,
        /** The save failed and a backup loaded: "Couldn't read your save; restored your backup from <time>." */
        RESTORED_FROM_BACKUP,
        /** Nothing readable: "Couldn't read your save or its backups, so a new game has started." */
        UNREADABLE,
        /** From a newer build, or newer content: never touched (TRD §4.10; F15 AC7). */
        NEWER_SAVE
    }

    private final Kind kind;
    private final GameState state;
    private final String problem;
    private final SaveFiles.Slot restoredFrom;
    private final long backupWrittenAtMs;

    private LoadOutcome(Kind kind, GameState state, String problem) {
        this(kind, state, problem, null, 0);
    }

    private LoadOutcome(Kind kind, GameState state, String problem, SaveFiles.Slot restoredFrom,
            long backupWrittenAtMs) {
        this.kind = kind;
        this.state = state;
        this.problem = problem;
        this.restoredFrom = restoredFrom;
        this.backupWrittenAtMs = backupWrittenAtMs;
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

    /** A backup loaded because the files before it failed; the problem says how each failed. */
    static LoadOutcome restored(GameState state, SaveFiles.Slot from, long writtenAtMs, String problem) {
        Check.arg(from != SaveFiles.Slot.GAME, "the save itself isn't a backup");
        return new LoadOutcome(Kind.RESTORED_FROM_BACKUP, state, problem, from, writtenAtMs);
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

    /** The backup a RESTORED_FROM_BACKUP load came from, or null. */
    public SaveFiles.Slot restoredFrom() {
        return restoredFrom;
    }

    /** When that backup was written, for its card, or 0. */
    public long backupWrittenAtMs() {
        return backupWrittenAtMs;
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
