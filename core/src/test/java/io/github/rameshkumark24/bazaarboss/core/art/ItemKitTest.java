package io.github.rameshkumark24.bazaarboss.core.art;

import static io.github.rameshkumark24.bazaarboss.core.art.CanvasChecks.assertSame;
import static io.github.rameshkumark24.bazaarboss.core.art.CanvasChecks.differing;
import static io.github.rameshkumark24.bazaarboss.core.art.CanvasChecks.inPalette;
import static io.github.rameshkumark24.bazaarboss.core.art.CanvasChecks.palette;
import static io.github.rameshkumark24.bazaarboss.core.art.CanvasChecks.solid;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.badlogic.gdx.graphics.Color;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * The item kit (DESIGN §2.7, component 14; Phase 15): every item in content names a silhouette and a material the
 * kit has, and every silhouette and material is some item's; a kit draws the same every time, in its material's
 * colour, only in the palette's colours and only on its disc; each silhouette is its own. On the float canvas: no
 * GL or natives needed.
 */
class ItemKitTest {

    /** One grid unit per pixel. */
    private static final int PIXELS = 120;

    @Test
    void everyItemInContent_isDrawnBySomethingTheKitHas_andTheKitHasNothingNoItemUses() {
        Set<ItemKit.Silhouette> shapes = EnumSet.noneOf(ItemKit.Silhouette.class);
        Set<ItemKit.Material> materials = EnumSet.noneOf(ItemKit.Material.class);
        for (ItemDef item : Content.pack().items()) {
            assertTrue(ItemKit.knows(item.artKit()), item.id() + "'s art kit, " + item.artKit());
            shapes.add(ItemKit.silhouette(item.artKit()));
            materials.add(ItemKit.material(item.artKit()));
        }
        assertEquals(EnumSet.allOf(ItemKit.Silhouette.class), shapes, "a silhouette no item uses");
        assertEquals(EnumSet.allOf(ItemKit.Material.class), materials, "a material no item uses");
    }

    @Test
    void aKit_drawsTheSameEveryTime() {
        for (ItemDef item : Content.pack().items()) {
            assertEquals(0, differing(ItemKit.draw(item.artKit(), 96), ItemKit.draw(item.artKit(), 96)), item.id());
        }
    }

    /** A point inside each silhouette's body, clear of its details, is exactly its material's colour. */
    @Test
    void theBody_isInItsMaterialsColour() {
        Color pixel = new Color();
        for (ItemKit.Silhouette shape : ItemKit.Silhouette.values()) {
            for (ItemKit.Material material : ItemKit.Material.values()) {
                Canvas drawn = ItemKit.draw(shape, material, PIXELS);
                drawn.color((int) shape.bodyX, (int) shape.bodyY, pixel);
                assertSame(material.body(), pixel, shape + " in " + material);
            }
        }
    }

    /**
     * Every solid pixel is one of the palette's colours (CLAUDE.md: colours come only from palette.py). Only the
     * edges, a pixel and its neighbours differing, blend two of them.
     */
    @Test
    void everySolidPixel_isAPaletteColour() throws IllegalAccessException {
        List<Color> palette = palette();
        Color pixel = new Color();
        Color next = new Color();
        for (ItemKit.Silhouette shape : ItemKit.Silhouette.values()) {
            for (ItemKit.Material material : ItemKit.Material.values()) {
                Canvas drawn = ItemKit.draw(shape, material, PIXELS);
                for (int y = 1; y < PIXELS - 1; y++) {
                    for (int x = 1; x < PIXELS - 1; x++) {
                        if (drawn.alpha(x, y) < 1 || !solid(drawn, x, y, pixel, next)) {
                            continue;
                        }
                        if (!inPalette(pixel, palette)) {
                            fail(shape + " in " + material + " at " + x + "," + y + ": " + pixel);
                        }
                    }
                }
            }
        }
    }

    /** Nothing reaches past the disc: a drawing's square corners stay clear, whatever sits beside it. */
    @Test
    void everyDrawing_staysOnItsDisc() {
        for (ItemKit.Silhouette shape : ItemKit.Silhouette.values()) {
            for (ItemKit.Material material : ItemKit.Material.values()) {
                Canvas drawn = ItemKit.draw(shape, material, PIXELS);
                for (int y = 0; y < PIXELS; y++) {
                    for (int x = 0; x < PIXELS; x++) {
                        double fromCentre = Math.hypot(x + 0.5 - 60, y + 0.5 - 60);
                        if (fromCentre > 59.5 && drawn.alpha(x, y) > 0) {
                            fail(shape + " in " + material + " reaches past its disc at " + x + "," + y);
                        }
                    }
                }
            }
        }
    }

    /** Two silhouettes in one material never look alike: hundreds of pixels apart, at the least. */
    @Test
    void eachSilhouette_isItsOwn() {
        ItemKit.Silhouette[] shapes = ItemKit.Silhouette.values();
        Canvas[] drawn = new Canvas[shapes.length];
        for (ItemKit.Silhouette shape : shapes) {
            drawn[shape.ordinal()] = ItemKit.draw(shape, ItemKit.Material.WOOD, PIXELS);
        }
        for (int a = 0; a < shapes.length; a++) {
            for (int b = a + 1; b < shapes.length; b++) {
                assertTrue(differing(drawn[a], drawn[b]) > 1_000, shapes[a] + " and " + shapes[b]);
            }
        }
    }

    @Test
    void aKitItDoesntKnow_isntKnown_andDrawsASteelBox() {
        for (String kit : new String[] {"rocket:brass", "box:gold", "box", ":", "", null}) {
            assertFalse(ItemKit.knows(kit), String.valueOf(kit));
        }
        Canvas steelBox = ItemKit.draw(ItemKit.Silhouette.BOX, ItemKit.Material.STEEL, PIXELS);
        assertEquals(0, differing(steelBox, ItemKit.draw("rocket:gold", PIXELS)));
        assertEquals(0, differing(steelBox, ItemKit.draw(null, PIXELS)));
    }
}
