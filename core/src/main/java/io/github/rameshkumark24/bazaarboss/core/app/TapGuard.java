package io.github.rameshkumark24.bazaarboss.core.app;

import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;

/**
 * Holds a command's result until its commit is on disk (TRD §3.2; HO-2, HO-3): the screen stays busy and
 * ignores taps, then shows the step. A double tap can't make two deals, and nothing appears that a kill could
 * take back. A failed commit still shows its step: play goes on, and the banner says why (F15 AC4).
 */
public final class TapGuard {

    /** What the guard tells the screen. */
    public interface Display {
        /** Busy while a commit runs; {@code tapped} is the control that started it, or null. */
        void busy(boolean busy, Object tapped);

        void show(HaggleStep step);
    }

    private final Display display;
    private HaggleStep pending;
    private long waitingFor = -1;

    public TapGuard(Display display) {
        this.display = display;
    }

    public boolean isBusy() {
        return pending != null;
    }

    /** A command went through: its step waits for the commit of its turn. */
    public void hold(HaggleStep step, Object tapped) {
        pending = step;
        waitingFor = step.turn().value();
        display.busy(true, tapped);
    }

    /** From the writer: every commit up to this one is on disk. */
    public void committed(long seqUpTo) {
        if (pending != null && seqUpTo >= waitingFor) {
            release();
        }
    }

    /** From the writer: this commit didn't reach the disk. Its step shows anyway; the banner explains. */
    public void failed(long seq) {
        if (pending != null && seq >= waitingFor) {
            release();
        }
    }

    private void release() {
        HaggleStep step = pending;
        pending = null;
        waitingFor = -1;
        display.busy(false, null);
        display.show(step);
    }
}
