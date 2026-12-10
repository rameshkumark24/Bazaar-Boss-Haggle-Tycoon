package io.github.rameshkumark24.bazaarboss.core.art;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.TextureData;
import com.badlogic.gdx.utils.GdxRuntimeException;

/**
 * A texture's pixels, drawn in code, that can be drawn again (TRD §4.10; K15, LC-5). It keeps the recipe of its
 * canvas, never the canvas itself, and says it's managed, so libGDX lists its texture and reloads it when the GL
 * context is new: the reload draws the canvas again on the render thread. libGDX reloads only managed textures,
 * and a texture from a plain Pixmap isn't one, which is why every drawn texture came back black in Phase 10.
 *
 * <p>Its first Pixmap is drawn when it's made, or handed in already drawn (a face, drawn on a worker), so making
 * the texture never draws twice.
 */
public final class CanvasTextureData implements TextureData {

    /** How to draw the canvas, from inputs the recipe holds: the size, the density, the kit, the mood. */
    public interface Recipe {
        Canvas draw();
    }

    private final Recipe recipe;
    private final int width;
    private final int height;
    private Pixmap ready;

    private CanvasTextureData(Recipe recipe, Pixmap first) {
        this.recipe = recipe;
        this.width = first.getWidth();
        this.height = first.getHeight();
        this.ready = first;
    }

    /** Draws the canvas now, for a texture made at once. */
    public static CanvasTextureData of(Recipe recipe) {
        return new CanvasTextureData(recipe, recipe.draw().toPixmap());
    }

    /**
     * Uses a Pixmap already drawn from this recipe, on a worker, say. The texture takes it over: it's disposed
     * once uploaded.
     */
    public static CanvasTextureData drawn(Pixmap first, Recipe recipe) {
        return new CanvasTextureData(recipe, first);
    }

    @Override
    public TextureDataType getType() {
        return TextureDataType.Pixmap;
    }

    @Override
    public boolean isPrepared() {
        return ready != null;
    }

    /** The context is new: draw the canvas again, at the size it had. */
    @Override
    public void prepare() {
        if (ready != null) {
            throw new GdxRuntimeException("A drawn texture's data is already prepared");
        }
        Pixmap again = recipe.draw().toPixmap();
        if (again.getWidth() != width || again.getHeight() != height) {
            int w = again.getWidth();
            int h = again.getHeight();
            again.dispose();
            throw new GdxRuntimeException("A drawn texture came back " + w + " × " + h + ", not " + width + " × "
                    + height + ": its recipe must keep its own inputs");
        }
        ready = again;
    }

    /** Hands the Pixmap to the texture, which disposes it once uploaded ({@link #disposePixmap}). */
    @Override
    public Pixmap consumePixmap() {
        if (ready == null) {
            throw new GdxRuntimeException("A drawn texture's data isn't prepared");
        }
        Pixmap pixmap = ready;
        ready = null;
        return pixmap;
    }

    @Override
    public boolean disposePixmap() {
        return true;
    }

    @Override
    public void consumeCustomData(int target) {
        throw new GdxRuntimeException("A drawn texture is a Pixmap, not custom data");
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public Pixmap.Format getFormat() {
        return Pixmap.Format.RGBA8888;
    }

    @Override
    public boolean useMipMaps() {
        return false;
    }

    /** Managed: libGDX lists the texture, and reloads it when the context is new. */
    @Override
    public boolean isManaged() {
        return true;
    }
}
