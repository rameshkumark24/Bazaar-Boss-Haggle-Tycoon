package io.github.rameshkumark24.bazaarboss.core.art;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.TextureData;
import com.badlogic.gdx.utils.GdxNativesLoader;
import com.badlogic.gdx.utils.GdxRuntimeException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * K15 and LC-5: a drawn texture's data is managed, so libGDX reloads it when the GL context is new, and a reload
 * draws the canvas again from its recipe. libGDX's reload is {@code prepare()} then {@code consumePixmap()},
 * exactly as these tests call them; the GL upload around it needs a context, which the JVM tests don't have.
 */
class CanvasTextureDataTest {

    @BeforeAll
    static void natives() {
        GdxNativesLoader.load();
    }

    /** A recipe that counts its draws: a 6 × 4 canvas with a red dot. */
    private static final class Counting implements CanvasTextureData.Recipe {
        int draws;
        int width = 6;

        @Override
        public Canvas draw() {
            draws++;
            return new Canvas(width, 4).fill(Shapes.circle(2, 2, 1.5f), Color.RED);
        }
    }

    @Test
    void itIsManaged_soLibgdxReloadsItsTexture() {
        CanvasTextureData data = CanvasTextureData.of(new Counting());
        assertTrue(data.isManaged(), "a texture from unmanaged data comes back black after a lost context (K15)");
        assertEquals(TextureData.TextureDataType.Pixmap, data.getType());
        assertEquals(Pixmap.Format.RGBA8888, data.getFormat());
        assertTrue(data.disposePixmap(), "the texture disposes each Pixmap once it's uploaded");
        data.consumePixmap().dispose();
    }

    @Test
    void makingItDrawsOnce_andTheTextureTakesThatPixmap() {
        Counting recipe = new Counting();
        CanvasTextureData data = CanvasTextureData.of(recipe);
        assertEquals(1, recipe.draws);
        assertTrue(data.isPrepared(), "a new texture uploads at once, without drawing again");
        Pixmap first = data.consumePixmap();
        assertEquals(6, first.getWidth());
        assertEquals(4, first.getHeight());
        assertFalse(data.isPrepared());
        assertEquals(1, recipe.draws);
        first.dispose();
    }

    @Test
    void aReloadDrawsTheCanvasAgain_atTheSameSize() {
        Counting recipe = new Counting();
        CanvasTextureData data = CanvasTextureData.of(recipe);
        Pixmap first = data.consumePixmap();
        data.prepare();
        assertEquals(2, recipe.draws, "the context is new: the canvas is drawn again from its recipe");
        Pixmap again = data.consumePixmap();
        assertNotSame(first, again);
        assertEquals(first.getWidth(), again.getWidth());
        assertEquals(first.getPixel(2, 2), again.getPixel(2, 2), "the same pixels as the first time");
        first.dispose();
        again.dispose();
    }

    @Test
    void aPixmapDrawnOnAWorker_isUsedFirst_andTheRecipeOnlyOnAReload() {
        Counting recipe = new Counting();
        Pixmap fromWorker = recipe.draw().toPixmap();
        recipe.draws = 0;
        CanvasTextureData data = CanvasTextureData.drawn(fromWorker, recipe);
        assertEquals(0, recipe.draws);
        assertSame(fromWorker, data.consumePixmap());
        data.prepare();
        assertEquals(1, recipe.draws);
        data.consumePixmap().dispose();
        fromWorker.dispose();
    }

    @Test
    void aRecipeThatChangesSize_isABug() {
        Counting recipe = new Counting();
        CanvasTextureData data = CanvasTextureData.of(recipe);
        data.consumePixmap().dispose();
        recipe.width = 9;
        assertThrows(GdxRuntimeException.class, data::prepare);
    }

    @Test
    void preparingTwice_orConsumingNothing_isABug() {
        CanvasTextureData data = CanvasTextureData.of(new Counting());
        assertThrows(GdxRuntimeException.class, data::prepare);
        data.consumePixmap().dispose();
        assertThrows(GdxRuntimeException.class, data::consumePixmap);
    }
}
