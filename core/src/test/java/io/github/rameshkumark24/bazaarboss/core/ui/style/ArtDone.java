package io.github.rameshkumark24.bazaarboss.core.ui.style;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Waits for the art worker, which draws on its own thread: on a busy computer a face can come seconds late, and it fades
 * in when it comes. A test that says "nothing moves now" first waits for every drawing that was asked for.
 */
public final class ArtDone {

    private ArtDone() {
    }

    /** Returns once everything asked of the worker so far is drawn, the genie's figures too. */
    public static void await() {
        CountDownLatch done = new CountDownLatch(1);
        ArtWorker.whenIdle().execute(done::countDown);
        try {
            if (!done.await(30, TimeUnit.SECONDS)) {
                throw new AssertionError("the art worker never finished");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError("interrupted while the art was drawn", e);
        }
    }
}
