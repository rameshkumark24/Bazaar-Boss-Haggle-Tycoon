package io.github.rameshkumark24.bazaarboss.core.ui.style;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.badlogic.gdx.utils.GdxNativesLoader;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * An item's drawing is made once, on the worker, however many ask for it, and nothing reaches the render thread
 * before that (Phase 15); a drawing that arrives after the styles were made again is dropped. Turning it into a
 * texture needs GL, which these tests don't have: the emulator proves the upload and the redraw after a lost
 * context.
 */
class ItemTexturesTest {

    private final List<Runnable> drawing = new ArrayList<>();
    private final List<Runnable> posted = new ArrayList<>();

    @BeforeAll
    static void natives() {
        GdxNativesLoader.load();
    }

    @Test
    void anItem_isDrawnOnce_offTheRenderThread_howeverManyAsk() {
        ItemTextures items = new ItemTextures(1, drawing::add);
        assertNull(items.item("lamp:brass", 72, posted::add, item -> fail("not drawn yet")));
        assertNull(items.item("lamp:brass", 72, posted::add, item -> fail("not drawn yet")), "asked again");
        assertEquals(1, drawing.size(), "one drawing for the two");
        assertTrue(posted.isEmpty(), "nothing for the render thread until it's drawn");
        assertEquals(1, items.pending());
        items.dispose();
    }

    @Test
    void anotherSizeOrKit_isAnotherDrawing() {
        ItemTextures items = new ItemTextures(2, drawing::add);
        items.item("lamp:brass", 72, posted::add, item -> fail("not drawn yet"));
        items.item("lamp:brass", 40, posted::add, item -> fail("not drawn yet"));
        items.item("box:wood", 40, posted::add, item -> fail("not drawn yet"));
        assertEquals(3, drawing.size());
        assertEquals(3, items.pending());
        items.dispose();
    }

    @Test
    void aDrawingThatArrivesAfterTheStylesWent_isDropped() {
        ItemTextures items = new ItemTextures(1, drawing::add);
        items.item("disc:wood", 40, posted::add, item -> fail("the styles were made again"));
        items.dispose();
        drawing.get(0).run();
        assertEquals(1, posted.size(), "the worker hands the drawing to the render thread");
        posted.get(0).run();
        assertEquals(0, items.pending());
    }
}
