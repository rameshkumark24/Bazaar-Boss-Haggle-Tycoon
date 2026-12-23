package io.github.rameshkumark24.bazaarboss.core.ui.style;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The art worker (TRD §4.10): one daemon thread for the process, drawing plain Java canvases off the frame, a
 * customer's faces (Phase 11) and items (Phase 15), and writing a deal card's file (Phase 21). It never touches GL or
 * the game's state: what it makes goes back to the render thread through the platform's {@code post}.
 */
public final class ArtWorker {

    private static ExecutorService worker;

    private ArtWorker() {
    }

    public static synchronized ExecutorService get() {
        if (worker == null) {
            worker = Executors.newSingleThreadExecutor(task -> {
                Thread thread = new Thread(task, "art");
                thread.setDaemon(true);
                return thread;
            });
        }
        return worker;
    }
}
