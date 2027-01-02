package io.github.rameshkumark24.bazaarboss.core.ui.style;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

/** What the art worker draws first when the phone is slow and much is waiting (Phase 30d). */
class ArtWorkerTest {

    @Test
    void facesAndItemsGoFirst_andTheGenieWaits_eachInTheOrderAsked() throws InterruptedException {
        ArtWorker.Worker worker = new ArtWorker.Worker();
        try {
            CountDownLatch busy = new CountDownLatch(1);
            CountDownLatch done = new CountDownLatch(5);
            List<String> drawn = new CopyOnWriteArrayList<>();
            worker.execute(() -> await(busy));
            worker.executeWhenIdle(() -> draw("genie", drawn, done));
            worker.executeWhenIdle(() -> draw("its smoke", drawn, done));
            worker.execute(() -> draw("face", drawn, done));
            worker.execute(() -> draw("item", drawn, done));
            // A share's work comes in through submit: it must fit in the same queue.
            worker.submit(() -> draw("deal card", drawn, done));
            busy.countDown();
            assertTrue(done.await(10, TimeUnit.SECONDS), drawn.toString());
            assertEquals(Arrays.asList("face", "item", "deal card", "genie", "its smoke"), drawn);
        } finally {
            worker.shutdownNow();
        }
    }

    private static void draw(String what, List<String> drawn, CountDownLatch done) {
        drawn.add(what);
        done.countDown();
    }

    private static void await(CountDownLatch busy) {
        try {
            busy.await(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
