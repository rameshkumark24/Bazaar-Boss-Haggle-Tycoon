package io.github.rameshkumark24.bazaarboss.core.ui.style;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import io.github.rameshkumark24.bazaarboss.core.art.CanvasTextureData;
import io.github.rameshkumark24.bazaarboss.core.art.FaceKit;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * A customer's five faces, one per mood, as textures (TRD §4.10): drawn on a worker thread when the customer
 * arrives, never mid-haggle, then uploaded on the render thread, so a mood change is only a crossfade. It holds
 * one customer's faces, and the last customer's while theirs may still be fading out. Each face draws itself
 * again after a lost GL context (K15). Made with the styles, for their density, and disposed with them.
 */
public final class FaceTextures implements Disposable {

    /** The faces' worker, one for the process: a daemon thread drawing plain Java canvases, never GL. */
    private static ExecutorService worker;

    /** Told on the render thread once a customer's faces are uploaded, indexed by {@link FaceKit.Mood}. */
    public interface Ready {
        void ready(TextureRegion[] byMood);
    }

    private final float density;
    private final Executor drawOn;
    private Key shown;
    private Key wanted;
    private Ready waiting;
    private Texture[] current;
    private Texture[] previous;
    private TextureRegion[] regions;
    private boolean disposed;

    public FaceTextures(float density) {
        this(density, worker());
    }

    /** With this executor for the drawing: a test's runs it at once. */
    FaceTextures(float density, Executor drawOn) {
        this.density = density;
        this.drawOn = drawOn;
    }

    /**
     * This customer's faces at {@code size} dp: at once if they're drawn, otherwise null, and {@code ready} runs
     * on the render thread, through {@code post}, once they are. Asking for another customer forgets the first;
     * asking again while they're drawn only replaces {@code ready}.
     */
    public TextureRegion[] faces(long seed, boolean woman, float size, Consumer<Runnable> post, Ready ready) {
        Key key = new Key(seed, woman, Math.round(size * density));
        if (key.equals(shown)) {
            // Back to the faces shown: one still being drawn for someone else is no longer wanted.
            wanted = shown;
            waiting = null;
            return regions;
        }
        waiting = ready;
        if (key.equals(wanted)) {
            return null;
        }
        wanted = key;
        FaceKit.Look look = FaceKit.Look.of(seed, woman);
        drawOn.execute(() -> {
            // Plain Java on the worker: the canvases, and the Pixmaps' native memory, no GL.
            Pixmap[] drawn = new Pixmap[FaceKit.Mood.values().length];
            for (FaceKit.Mood mood : FaceKit.Mood.values()) {
                drawn[mood.ordinal()] = FaceKit.draw(look, mood, key.pixels).toPixmap();
            }
            post.accept(() -> arrived(key, look, drawn));
        });
        return null;
    }

    /** Whether nothing is waiting to be drawn: for tests. */
    boolean idle() {
        return wanted == null || wanted.equals(shown);
    }

    @Override
    public void dispose() {
        disposed = true;
        dispose(current);
        dispose(previous);
        current = null;
        previous = null;
        regions = null;
        shown = null;
        wanted = null;
        waiting = null;
    }

    private void arrived(Key key, FaceKit.Look look, Pixmap[] drawn) {
        if (disposed || !key.equals(wanted)) {
            // A customer who left before their faces were drawn, or styles made again since.
            for (Pixmap pixmap : drawn) {
                pixmap.dispose();
            }
            return;
        }
        dispose(previous);
        previous = current;
        current = new Texture[drawn.length];
        regions = new TextureRegion[drawn.length];
        for (FaceKit.Mood mood : FaceKit.Mood.values()) {
            int i = mood.ordinal();
            Texture texture = new Texture(CanvasTextureData.drawn(drawn[i],
                    () -> FaceKit.draw(look, mood, key.pixels)));
            texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            current[i] = texture;
            regions[i] = new TextureRegion(texture);
        }
        shown = key;
        Ready ready = waiting;
        waiting = null;
        if (ready != null) {
            ready.ready(regions);
        }
    }

    private static void dispose(Texture[] textures) {
        if (textures != null) {
            for (Texture texture : textures) {
                texture.dispose();
            }
        }
    }

    private static synchronized ExecutorService worker() {
        if (worker == null) {
            worker = Executors.newSingleThreadExecutor(task -> {
                Thread thread = new Thread(task, "faces");
                thread.setDaemon(true);
                return thread;
            });
        }
        return worker;
    }

    /** Which faces: whose, and at how many pixels. */
    private static final class Key {
        final long seed;
        final boolean woman;
        final int pixels;

        Key(long seed, boolean woman, int pixels) {
            this.seed = seed;
            this.woman = woman;
            this.pixels = pixels;
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof Key)) {
                return false;
            }
            Key key = (Key) other;
            return key.seed == seed && key.woman == woman && key.pixels == pixels;
        }

        @Override
        public int hashCode() {
            return Long.hashCode(seed) * 31 + pixels * 2 + (woman ? 1 : 0);
        }
    }
}
