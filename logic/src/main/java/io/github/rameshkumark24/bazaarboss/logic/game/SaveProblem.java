package io.github.rameshkumark24.bazaarboss.logic.game;

/** Why a write failed (LLD §4.1, §4.3). */
public enum SaveProblem {
    /** The phone's storage is full (ENOSPC): "Couldn't save. Phone storage is full." (F15 AC4) */
    STORAGE_FULL,
    /** Anything else. */
    IO
}
