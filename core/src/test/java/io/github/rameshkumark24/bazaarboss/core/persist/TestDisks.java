package io.github.rameshkumark24.bazaarboss.core.persist;

import io.github.rameshkumark24.bazaarboss.logic.game.SaveProblem;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/** The writer's test doubles: a render thread, a listener, and disks that stall or die on cue (LLD §3.2). */
final class TestDisks {

    /**
     * The desktop's way to replace the save. On Windows, a plain rename can't replace an existing file (SV-4),
     * so the tests, which run on this PC's JVM, replace the way the desktop window does.
     */
    static final FileSaveDisk.Replace REPLACE = (from, to) -> {
        Files.move(from.toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        return true;
    };


    private TestDisks() {
    }

    static byte[] read(File file) throws IOException {
        return Files.readAllBytes(file.toPath());
    }

    /** The render thread, as a test sees it: posted results wait until the test runs them. */
    static final class QueuePoster implements SaveWriter.Poster {
        private final BlockingQueue<Runnable> tasks = new LinkedBlockingQueue<>();

        @Override
        public void post(Runnable task) {
            tasks.add(task);
        }

        /** Runs everything posted so far. */
        void runAll() {
            for (Runnable task = tasks.poll(); task != null; task = tasks.poll()) {
                task.run();
            }
        }
    }

    /** What a game hears back from the writer, in order. */
    static final class Heard implements SaveWriter.Listener {
        final List<String> events = new ArrayList<>();

        @Override
        public void committed(long seqUpTo) {
            events.add("committed " + seqUpTo);
        }

        @Override
        public void commitFailed(long seq, SaveProblem problem) {
            events.add("failed " + seq + " " + problem);
        }
    }

    /** A disk that holds each write until the test releases it, and keeps what it wrote. */
    static final class SlowDisk implements SaveDisk {
        final CountDownLatch started = new CountDownLatch(1);
        final CountDownLatch release = new CountDownLatch(1);
        final List<byte[]> written = Collections.synchronizedList(new ArrayList<byte[]>());
        private final SaveDisk real;

        SlowDisk(SaveDisk real) {
            this.real = real;
        }

        @Override
        public void writeTemp(byte[] document) throws IOException {
            started.countDown();
            try {
                if (!release.await(10, TimeUnit.SECONDS)) {
                    throw new IOException("the test never released the write");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("interrupted", e);
            }
            real.writeTemp(document);
            written.add(document);
        }

        @Override
        public void syncTemp() throws IOException {
            real.syncTemp();
        }

        @Override
        public boolean replaceSave() throws IOException {
            return real.replaceSave();
        }

        @Override
        public boolean rotateBackups(boolean onlyIfChanged) throws IOException {
            return real.rotateBackups(onlyIfChanged);
        }

        @Override
        public void wipe(List<File> folders) throws IOException {
            real.wipe(folders);
        }
    }

    /** A disk where the process dies at a chosen step of a commit: nothing after it runs (LLD §7.2). */
    static final class DyingDisk implements SaveDisk {

        /** The four kill points of a commit (IDEA H4-11; DONE WHEN 3). */
        enum Step {
            BEFORE_THE_TEMP_WRITE,
            AFTER_A_PARTIAL_TEMP_WRITE_BEFORE_FSYNC,
            AFTER_FSYNC_BEFORE_THE_RENAME,
            AFTER_THE_RENAME_BEFORE_THE_CALLBACK
        }

        /** The process dying: an Error, so the writer's catch can't swallow it, and its thread stops. */
        static final class ProcessDeath extends Error {
            private static final long serialVersionUID = 1L;

            ProcessDeath(Step step) {
                super("killed " + step);
            }
        }

        final CountDownLatch died = new CountDownLatch(1);
        private final SaveFolder folder;
        private final SaveDisk real;
        private volatile Step dieAt;

        DyingDisk(SaveFolder folder, SaveDisk real) {
            this.folder = folder;
            this.real = real;
        }

        void dieAt(Step step) {
            dieAt = step;
        }

        @Override
        public void writeTemp(byte[] document) throws IOException {
            if (dieAt == Step.BEFORE_THE_TEMP_WRITE) {
                throw die();
            }
            if (dieAt == Step.AFTER_A_PARTIAL_TEMP_WRITE_BEFORE_FSYNC) {
                try (FileOutputStream half = new FileOutputStream(folder.temp())) {
                    half.write(Arrays.copyOf(document, document.length / 2));
                }
                throw die();
            }
            real.writeTemp(document);
        }

        @Override
        public void syncTemp() throws IOException {
            real.syncTemp();
        }

        @Override
        public boolean replaceSave() throws IOException {
            if (dieAt == Step.AFTER_FSYNC_BEFORE_THE_RENAME) {
                throw die();
            }
            boolean replaced = real.replaceSave();
            if (dieAt == Step.AFTER_THE_RENAME_BEFORE_THE_CALLBACK) {
                throw die();
            }
            return replaced;
        }

        @Override
        public boolean rotateBackups(boolean onlyIfChanged) throws IOException {
            return real.rotateBackups(onlyIfChanged);
        }

        @Override
        public void wipe(List<File> folders) throws IOException {
            real.wipe(folders);
        }

        private ProcessDeath die() {
            died.countDown();
            return new ProcessDeath(dieAt);
        }
    }
}
