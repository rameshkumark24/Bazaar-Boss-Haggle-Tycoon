package io.github.rameshkumark24.bazaarboss.logic.game;

/**
 * Whether the latest state is on disk (SV-5; F15 AC4). While it isn't, every screen shows a lasting banner,
 * and play goes on; the next commit that succeeds clears it.
 */
public final class SaveHealth {

    public static final SaveHealth OK = new SaveHealth(null);

    private final SaveProblem problem;

    private SaveHealth(SaveProblem problem) {
        this.problem = problem;
    }

    public static SaveHealth unsaved(SaveProblem problem) {
        return new SaveHealth(problem);
    }

    public boolean isOk() {
        return problem == null;
    }

    /** Why the latest state isn't saved, or null when it is. */
    public SaveProblem problem() {
        return problem;
    }

    @Override
    public String toString() {
        return isOk() ? "saved" : "unsaved: " + problem;
    }
}
