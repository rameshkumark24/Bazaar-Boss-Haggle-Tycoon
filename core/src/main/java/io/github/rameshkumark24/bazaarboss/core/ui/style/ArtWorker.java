package io.github.rameshkumark24.bazaarboss.core.ui.style;

import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * The art worker (TRD §4.10): one daemon thread for the process, drawing plain Java canvases off the frame, a
 * customer's faces (Phase 11) and items (Phase 15), and writing a deal card's file (Phase 21). It never touches GL or
 * the game's state: what it makes goes back to the render thread through the platform's {@code post}.
 *
 * <p>The genie's drawings wait until nothing else does (Phase 30d): a customer's face carries their mood, so on a slow
 * phone it mustn't come after a figure that only has company to offer.
 */
public final class ArtWorker {

    private static Worker worker;

    private ArtWorker() {
    }

    /** What's asked for here is drawn in the order it's asked for. */
    public static synchronized ExecutorService get() {
        if (worker == null) {
            worker = new Worker();
        }
        return worker;
    }

    /** And this, in its own order, only while nothing asked of {@link #get} is waiting. */
    public static synchronized Executor whenIdle() {
        get();
        return worker::executeWhenIdle;
    }

    /** One thread, over a queue that puts what can wait behind what can't. */
    static final class Worker extends ThreadPoolExecutor {

        private final AtomicLong asked = new AtomicLong();

        Worker() {
            super(1, 1, 0, TimeUnit.MILLISECONDS, new PriorityBlockingQueue<>(), task -> {
                Thread thread = new Thread(task, "art");
                thread.setDaemon(true);
                return thread;
            });
        }

        @Override
        public void execute(Runnable task) {
            super.execute(new Job(task, false, asked.getAndIncrement()));
        }

        void executeWhenIdle(Runnable task) {
            super.execute(new Job(task, true, asked.getAndIncrement()));
        }
    }

    private static final class Job implements Runnable, Comparable<Job> {
        private final Runnable task;
        private final boolean canWait;
        private final long order;

        Job(Runnable task, boolean canWait, long order) {
            this.task = task;
            this.canWait = canWait;
            this.order = order;
        }

        @Override
        public void run() {
            task.run();
        }

        @Override
        public int compareTo(Job other) {
            return canWait == other.canWait ? Long.compare(order, other.order) : canWait ? 1 : -1;
        }
    }
}
