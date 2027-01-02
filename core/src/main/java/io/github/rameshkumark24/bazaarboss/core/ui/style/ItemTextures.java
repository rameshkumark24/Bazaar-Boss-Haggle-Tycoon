package io.github.rameshkumark24.bazaarboss.core.ui.style;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import io.github.rameshkumark24.bazaarboss.core.art.CanvasTextureData;
import io.github.rameshkumark24.bazaarboss.core.art.ItemKit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/**
 * Items' drawings as textures (DESIGN §2.7, component 14; Phase 15): each drawn on the art worker the first time
 * a screen asks for it, never on the frame, then kept for these styles' life, one per item kind and size. That's
 * at most the 40 kinds at the sizes the screens use, about 4 MB at density 2, the cheap phone's (LLD U12's
 * measure). Each draws itself again after a lost GL context (K15). Made with the styles, for their density, and
 * disposed with them. Used on the render thread only; the worker only draws.
 */
public final class ItemTextures implements Disposable {

    /** Told on the render thread once an item's drawing is uploaded. */
    public interface Ready {
        void ready(TextureRegion item);
    }

    private final float density;
    private final Executor drawOn;
    /** For what can wait until nothing else does: the genie (Phase 30d). */
    private final Executor drawWhenIdle;
    private final Map<Key, TextureRegion> drawn = new HashMap<>();
    private final Map<Key, List<Ready>> waiting = new HashMap<>();
    private final List<Texture> textures = new ArrayList<>();
    private boolean disposed;

    public ItemTextures(float density) {
        this(density, ArtWorker.get(), ArtWorker.whenIdle());
    }

    /** With this executor for the drawing: a test's runs it when the test says. */
    ItemTextures(float density, Executor drawOn) {
        this(density, drawOn, drawOn);
    }

    private ItemTextures(float density, Executor drawOn, Executor drawWhenIdle) {
        this.density = density;
        this.drawOn = drawOn;
        this.drawWhenIdle = drawWhenIdle;
    }

    /**
     * This art kit's drawing at {@code size} dp: at once if it's drawn, otherwise null, and {@code ready} runs on
     * the render thread, through {@code post}, once it is. Two asking for one drawing share it.
     */
    public TextureRegion item(String artKit, float size, Consumer<Runnable> post, Ready ready) {
        return drawing(drawOn, artKit, size, post, ready);
    }

    /** The same for a drawing that lets every customer and item go first. */
    TextureRegion whenIdle(String artKit, float size, Consumer<Runnable> post, Ready ready) {
        return drawing(drawWhenIdle, artKit, size, post, ready);
    }

    private TextureRegion drawing(Executor on, String artKit, float size, Consumer<Runnable> post, Ready ready) {
        Key key = new Key(artKit, Math.round(size * density));
        TextureRegion region = drawn.get(key);
        if (region != null) {
            return region;
        }
        List<Ready> told = waiting.get(key);
        if (told == null) {
            told = new ArrayList<>();
            waiting.put(key, told);
            on.execute(() -> {
                // Plain Java on the worker: the canvas, and the Pixmap's native memory, no GL.
                Pixmap pixmap = ItemKit.draw(key.artKit, key.pixels).toPixmap();
                post.accept(() -> arrived(key, pixmap));
            });
        }
        told.add(ready);
        return null;
    }

    /** How many drawings are asked for and not yet back: for tests. */
    int pending() {
        return waiting.size();
    }

    @Override
    public void dispose() {
        disposed = true;
        for (Texture texture : textures) {
            texture.dispose();
        }
        textures.clear();
        drawn.clear();
        waiting.clear();
    }

    private void arrived(Key key, Pixmap pixmap) {
        if (disposed) {
            // The styles were made again while it was drawn.
            pixmap.dispose();
            return;
        }
        Texture texture = new Texture(CanvasTextureData.drawn(pixmap, () -> ItemKit.draw(key.artKit, key.pixels)));
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        textures.add(texture);
        TextureRegion region = new TextureRegion(texture);
        drawn.put(key, region);
        List<Ready> told = waiting.remove(key);
        if (told != null) {
            for (Ready ready : told) {
                ready.ready(region);
            }
        }
    }

    /** Which drawing: the art kit, at how many pixels. */
    private static final class Key {
        final String artKit;
        final int pixels;

        Key(String artKit, int pixels) {
            this.artKit = artKit;
            this.pixels = pixels;
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof Key)) {
                return false;
            }
            Key key = (Key) other;
            return key.artKit.equals(artKit) && key.pixels == pixels;
        }

        @Override
        public int hashCode() {
            return artKit.hashCode() * 31 + pixels;
        }
    }
}
