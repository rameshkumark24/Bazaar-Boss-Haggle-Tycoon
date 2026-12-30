package io.github.rameshkumark24.bazaarboss.core.persist;

import io.github.rameshkumark24.bazaarboss.logic.game.SaveProblem;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveSink;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.io.File;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * The process's one save writer (TRD §4.10; TD-28, TD-38; LC-1, LC-2). The render thread hands it a commit's
 * bytes; its own thread writes them: the temp file, fsync, close, then a rename that must report success
 * (SV-4). "Committed" is posted back only after all of that. A newer commit replaces one that hasn't started,
 * and "committed up to n" covers both (LLD §3.3). The backups' rotation runs on the same thread, in the order it
 * was asked for: after a commit queued before it, before one queued after (TRD §4.10; SV-8). It outlives any one
 * game: a rebuilt game finds it with {@link #shared}, waits for it before loading, and {@code pause()} drains
 * it for at most 2 s (TD-38).
 */
public final class SaveWriter {

    /** Hears how a game's commits went, on the render thread. */
    public interface Listener {
        void committed(long seqUpTo);

        void commitFailed(long seq, SaveProblem problem);
    }

    /** Hears how a rotation of the backups went, on the render thread. */
    public interface RotationListener {
        /** It ran: {@code changed} is false when there was nothing to move (no save, or the same as bak1). */
        void rotated(boolean changed);

        /** A copy failed, a full phone among them: the older backups are as they were. */
        void rotationFailed(SaveProblem problem);
    }

    /** Hears how a wipe went, on the render thread (F17). */
    public interface WipeListener {
        /** Nothing of the old game is left. */
        void wiped();

        /** The phone kept a file: what's left stays, and the settings with it. */
        void wipeFailed(Exception why);
    }

    /**
     * Hands work to one game's render thread. A game passes {@code PlatformServices.post}, which goes through its
     * own activity (LC-1); the writer's own poster serves only this package's tests.
     */
    public interface Poster {
        void post(Runnable task);
    }

    /** The folders with a live writer: a second writer on one refuses to start (LC-1). Lookups only. */
    private static final Set<String> FOLDERS_IN_USE = new HashSet<>();
    private static SaveWriter shared;

    private final SaveDisk disk;
    private final Poster poster;
    private final Object lock = new Object();
    /** What's waiting, in order: commits ({@link Job}), rotations ({@link Rotation}) and a {@link Wipe}. */
    private final Deque<Object> queue = new ArrayDeque<>();
    private boolean writing;
    /** Each Start over begins the next: a sink from an older one writes nothing more (TD-28; LC-4). */
    private long generation;

    private SaveWriter(SaveDisk disk, Poster poster) {
        this.disk = disk;
        this.poster = poster;
    }

    /** The process's writer: made on first use and kept for the process's life, so a rebuilt game finds it. */
    public static synchronized SaveWriter shared(File filesDir, FileSaveDisk.Replace replace, Poster poster) {
        if (shared == null) {
            SaveFolder folder = new SaveFolder(filesDir);
            shared = open(folder.key(), new FileSaveDisk(folder, replace), poster);
        }
        return shared;
    }

    /** A writer for one folder, with its thread started. The game uses {@link #shared}; tests open their own. */
    static SaveWriter open(String folderKey, SaveDisk disk, Poster poster) {
        synchronized (FOLDERS_IN_USE) {
            Check.state(FOLDERS_IN_USE.add(folderKey), "a second writer on " + folderKey + " (LC-1)");
        }
        SaveWriter writer = new SaveWriter(disk, poster);
        Thread thread = new Thread(writer::run, "BazaarBoss-SaveWriter");
        thread.setDaemon(true);
        thread.start();
        return writer;
    }

    /**
     * The sink one game commits through. Each commit's result goes back to the game that made it, through that
     * game's own poster: never through whatever {@code Gdx.app} is when the write ends, which LC-1's duplicate
     * launcher repoints until the live activity resumes. After a {@link #wipe}, this sink's commits are dropped and
     * nobody hears of them: its game is gone.
     */
    public SaveSink sinkFor(Listener listener, Poster poster) {
        long born;
        synchronized (lock) {
            born = generation;
        }
        return (seq, document) -> {
            synchronized (lock) {
                if (born != generation) {
                    return;
                }
                if (queue.peekLast() instanceof Job) {
                    // Not started, and nothing asked for since: the newer commit covers it (LLD §3.3).
                    queue.pollLast();
                }
                queue.addLast(new Job(seq, document, listener, poster));
                lock.notifyAll();
            }
        };
    }

    /**
     * Rotates the backups after whatever is queued now (TRD §4.10). At load, {@code onlyIfChanged}: a save the
     * same as bak1 leaves the backups alone (SV-8). At a day end (Phase 14), after the day's last commit.
     */
    public void rotateBackups(boolean onlyIfChanged, RotationListener listener, Poster poster) {
        synchronized (lock) {
            queue.addLast(new Rotation(onlyIfChanged, listener, poster));
            lock.notifyAll();
        }
    }

    /**
     * Start over (F17; LC-4): deletes these folders and the whole save, after the write under way, if any. What's
     * queued is dropped, and so is all that the games of now send later: only a sink made after this one writes again.
     *
     * @param last runs once every file has gone, on the writer's thread: the settings go with them
     */
    public void wipe(List<File> folders, Runnable last, WipeListener listener, Poster poster) {
        synchronized (lock) {
            generation++;
            queue.clear();
            queue.addLast(new Wipe(folders, last, listener, poster));
            lock.notifyAll();
        }
    }

    /** A sink whose results go through this writer's own poster: for this package's tests, with one game. */
    SaveSink sinkFor(Listener listener) {
        return sinkFor(listener, poster);
    }

    /**
     * Waits until nothing is pending or being written, for at most this long. True if it's idle: a new game
     * loads only then, and {@code pause()} waits at most 2 s, under libGDX's 4 s limit (TD-38).
     */
    public boolean awaitIdle(long timeoutMs) {
        long deadline = System.nanoTime() + timeoutMs * 1_000_000L;
        synchronized (lock) {
            while (!queue.isEmpty() || writing) {
                long leftMs = (deadline - System.nanoTime()) / 1_000_000L;
                if (leftMs <= 0) {
                    return false;
                }
                try {
                    lock.wait(leftMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            }
            return true;
        }
    }

    private void run() {
        while (true) {
            Object next;
            synchronized (lock) {
                while (queue.isEmpty()) {
                    try {
                        lock.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                next = queue.pollFirst();
                writing = true;
            }
            try {
                if (next instanceof Job) {
                    write((Job) next);
                } else if (next instanceof Rotation) {
                    rotate((Rotation) next);
                } else {
                    wipe((Wipe) next);
                }
            } finally {
                synchronized (lock) {
                    writing = false;
                    lock.notifyAll();
                }
            }
        }
    }

    /** The three disk steps, then the result posted to the render thread: "committed" only after all three. */
    private void write(Job job) {
        SaveProblem problem = null;
        try {
            disk.writeTemp(job.document);
            disk.syncTemp();
            if (!disk.replaceSave()) {
                problem = SaveProblem.IO;
            }
        } catch (IOException e) {
            problem = problemOf(e);
        } catch (RuntimeException e) {
            // Allowed here alone (LLD §4.4): the writer outlives a surprise, and the player is told nothing saved.
            problem = SaveProblem.IO;
        }
        SaveProblem result = problem;
        job.poster.post(() -> {
            if (result == null) {
                job.listener.committed(job.seq);
            } else {
                job.listener.commitFailed(job.seq, result);
            }
        });
    }

    /** The rotation, then its result posted to the render thread. A failure leaves the older backups be. */
    private void rotate(Rotation rotation) {
        boolean changed = false;
        SaveProblem problem = null;
        try {
            changed = disk.rotateBackups(rotation.onlyIfChanged);
        } catch (IOException e) {
            problem = problemOf(e);
        } catch (RuntimeException e) {
            // Allowed here alone (LLD §4.4): the writer outlives a surprise, and commits go on.
            problem = SaveProblem.IO;
        }
        boolean rotated = changed;
        SaveProblem result = problem;
        rotation.poster.post(() -> {
            if (result == null) {
                rotation.listener.rotated(rotated);
            } else {
                rotation.listener.rotationFailed(result);
            }
        });
    }

    /** Everything the old game kept, then its result posted to the render thread. */
    private void wipe(Wipe wipe) {
        Exception problem = null;
        try {
            disk.wipe(wipe.folders);
            wipe.last.run();
        } catch (IOException e) {
            problem = e;
        } catch (RuntimeException e) {
            // Allowed here alone (LLD §4.4): the writer outlives a surprise, and the player is told not all of it went.
            problem = e;
        }
        Exception why = problem;
        wipe.poster.post(() -> {
            if (why == null) {
                wipe.listener.wiped();
            } else {
                wipe.listener.wipeFailed(why);
            }
        });
    }

    /** ENOSPC is a full phone (F15 AC4); anything else is IO (LLD §4.3). */
    static SaveProblem problemOf(IOException e) {
        String message = String.valueOf(e.getMessage()).toLowerCase(Locale.ROOT);
        boolean full = message.contains("enospc") || message.contains("no space left") || message.contains("not enough space");
        return full ? SaveProblem.STORAGE_FULL : SaveProblem.IO;
    }

    /** One Start over waiting for the disk. */
    private static final class Wipe {
        final List<File> folders;
        final Runnable last;
        final WipeListener listener;
        final Poster poster;

        Wipe(List<File> folders, Runnable last, WipeListener listener, Poster poster) {
            this.folders = folders;
            this.last = last;
            this.listener = listener;
            this.poster = poster;
        }
    }

    /** One rotation of the backups waiting for the disk. */
    private static final class Rotation {
        final boolean onlyIfChanged;
        final RotationListener listener;
        final Poster poster;

        Rotation(boolean onlyIfChanged, RotationListener listener, Poster poster) {
            this.onlyIfChanged = onlyIfChanged;
            this.listener = listener;
            this.poster = poster;
        }
    }

    /** One commit waiting for the disk. */
    private static final class Job {
        final long seq;
        final byte[] document;
        final Listener listener;
        final Poster poster;

        Job(long seq, byte[] document, Listener listener, Poster poster) {
            this.seq = seq;
            this.document = document;
            this.listener = listener;
            this.poster = poster;
        }
    }
}
