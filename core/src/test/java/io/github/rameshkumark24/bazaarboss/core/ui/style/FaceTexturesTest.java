package io.github.rameshkumark24.bazaarboss.core.ui.style;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.badlogic.gdx.utils.GdxNativesLoader;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * A customer's faces are drawn once, on the worker, as they arrive, and nothing reaches the render thread before
 * that (TRD §4.10); faces that arrive for a customer who has gone, or after the styles were made again, are
 * dropped. Turning faces into textures needs GL, which these tests don't have: a test that reached it would fail
 * there. The emulator proves the upload and the redraw after a lost context (Phase 11's proof).
 */
class FaceTexturesTest {

    private final List<Runnable> drawing = new ArrayList<>();
    private final List<Runnable> posted = new ArrayList<>();

    @BeforeAll
    static void natives() {
        GdxNativesLoader.load();
    }

    @Test
    void aCustomersFaces_areDrawnOnce_offTheRenderThread() {
        FaceTextures faces = new FaceTextures(1, drawing::add);
        assertNull(faces.faces(1, false, 96, posted::add, ready -> fail("not drawn yet")));
        assertNull(faces.faces(1, false, 96, posted::add, ready -> fail("not drawn yet")), "asked again");
        assertEquals(1, drawing.size(), "one drawing for the customer");
        assertTrue(posted.isEmpty(), "nothing for the render thread until they're drawn");
        assertFalse(faces.idle());
        faces.dispose();
    }

    @Test
    void anotherSize_isAnotherDrawing() {
        FaceTextures faces = new FaceTextures(2, drawing::add);
        faces.faces(1, false, 96, posted::add, ready -> fail("not drawn yet"));
        faces.faces(1, false, 48, posted::add, ready -> fail("not drawn yet"));
        assertEquals(2, drawing.size());
        faces.dispose();
    }

    @Test
    void facesForACustomerWhoHasGone_areDropped() {
        FaceTextures faces = new FaceTextures(1, drawing::add);
        faces.faces(1, false, 96, posted::add, ready -> fail("the first customer has gone"));
        faces.faces(2, true, 96, posted::add, ready -> fail("not drawn yet"));
        assertEquals(2, drawing.size());
        drawing.get(0).run();
        assertEquals(1, posted.size(), "the worker hands the drawn faces to the render thread");
        posted.get(0).run();
        assertFalse(faces.idle(), "still drawing the customer who is here");
        faces.dispose();
    }

    @Test
    void facesDrawnAfterTheStylesWent_areDropped() {
        FaceTextures faces = new FaceTextures(1, drawing::add);
        faces.faces(1, true, 96, posted::add, ready -> fail("the styles were made again"));
        faces.dispose();
        drawing.get(0).run();
        posted.get(0).run();
        assertTrue(faces.idle());
    }
}
