package io.github.rameshkumark24.bazaarboss.core.art;

import com.badlogic.gdx.graphics.Color;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;

/**
 * The item kit (DESIGN §2.7, component 14; Phase 15): an item's drawing from its art kit, {@code shape:material}
 * in content, in a 120-unit grid on a tonal disc, as a face is drawn. A handful of silhouettes, each in its
 * material's colour, with details in ink, or in steel on a dark body, and fittings in brass, or in steel on brass.
 * The item's name always sits beside it: the drawing is never the only way to tell what it is.
 */
public final class ItemKit {

    /** The grid: the drawing fills a 120-unit square, as a face does. */
    static final float GRID = 120;

    /** What an item is made of, and the palette role it's drawn in (palette.py's item materials). */
    public enum Material {
        BRASS("brass", Palette.SCENE_BRASS),
        COPPER("copper", Palette.SCENE_COPPER),
        STEEL("steel", Palette.SCENE_STEEL),
        TIN("tin", Palette.SCENE_STEEL),
        STONE("stone", Palette.SCENE_STEEL),
        WOOD("wood", Palette.SCENE_WOOD),
        DARK("dark", Palette.SCENE_DARK),
        GLASS("glass", Palette.SCENE_GLASS),
        PAPER("paper", Palette.SCENE_PAPER),
        RED("red", Palette.SCENE_AWNING),
        BLUE("blue", Palette.SCENE_INDIGO),
        INDIGO("indigo", Palette.SCENE_INDIGO),
        GREEN("green", Palette.SCENE_GREEN);

        final String id;
        final Color body;

        Material(String id, Color body) {
            this.id = id;
            this.body = body;
        }

        /** The body's colour. */
        public Color body() {
            return body;
        }

        /** Lines and small parts on the body: ink, or steel on a dark body, which ink would vanish into. */
        Color ink() {
            return this == DARK ? Palette.SCENE_STEEL : Palette.SCENE_INK;
        }

        /** Handles, hinges, a shackle, a border: brass, or steel on brass. */
        Color fitting() {
            return this == BRASS ? Palette.SCENE_STEEL : Palette.SCENE_BRASS;
        }

        static Material of(String id) {
            for (Material material : values()) {
                if (material.id.equals(id)) {
                    return material;
                }
            }
            return null;
        }
    }

    /** The silhouettes. Each names a point inside its body, clear of every detail, where the body's colour shows. */
    public enum Silhouette {
        LAMP("lamp", 60, 77),
        TIFFIN("tiffin", 50, 70),
        BOX("box", 40, 82),
        VESSEL("vessel", 48, 82),
        DISC("disc", 60, 90),
        LOCK("lock", 46, 88),
        SCALE("scale", 60, 70),
        LANTERN("lantern", 50, 94),
        BOARD("board", 31, 62),
        CLOTH("cloth", 60, 80),
        FIGURE("figure", 60, 86),
        CAR("car", 60, 76),
        HORN("horn", 84, 45),
        PEN("pen", 61, 60);

        final String id;
        final float bodyX;
        final float bodyY;

        Silhouette(String id, float bodyX, float bodyY) {
            this.id = id;
            this.bodyX = bodyX;
            this.bodyY = bodyY;
        }

        static Silhouette of(String id) {
            for (Silhouette shape : values()) {
                if (shape.id.equals(id)) {
                    return shape;
                }
            }
            return null;
        }
    }

    private ItemKit() {
    }

    /** Whether this art kit names a silhouette and a material the kit has: every item in content must. */
    public static boolean knows(String artKit) {
        return silhouette(artKit) != null && material(artKit) != null;
    }

    /** The silhouette an art kit names, or null. */
    public static Silhouette silhouette(String artKit) {
        int colon = artKit == null ? -1 : artKit.indexOf(':');
        return colon < 0 ? null : Silhouette.of(artKit.substring(0, colon));
    }

    /** The material an art kit names, or null. */
    public static Material material(String artKit) {
        int colon = artKit == null ? -1 : artKit.indexOf(':');
        return colon < 0 ? null : Material.of(artKit.substring(colon + 1));
    }

    /**
     * This item's drawing, as a square this many pixels wide. A kit it doesn't know draws a steel box, never a
     * crash: content's tests keep every shipped kit known. The gunny bag and the genie have kits of their own
     * ({@link SackArt}, {@link GenieArt}).
     */
    public static Canvas draw(String artKit, int pixels) {
        if (SackArt.knows(artKit)) {
            return SackArt.draw(artKit, pixels);
        }
        if (GenieArt.knows(artKit)) {
            return GenieArt.draw(artKit, pixels);
        }
        Silhouette shape = silhouette(artKit);
        Material material = material(artKit);
        return draw(shape == null ? Silhouette.BOX : shape, material == null ? Material.STEEL : material, pixels);
    }

    /** This silhouette in this material, as a square this many pixels wide. */
    public static Canvas draw(Silhouette shape, Material material, int pixels) {
        Canvas canvas = new Canvas(pixels, pixels).units(pixels / GRID);
        canvas.fill(Shapes.circle(60, 60, 58), Palette.SURFACE_TONAL);
        switch (shape) {
            case LAMP:
                ItemShapes.lamp(canvas, material);
                break;
            case TIFFIN:
                ItemShapes.tiffin(canvas, material);
                break;
            case VESSEL:
                ItemShapes.vessel(canvas, material);
                break;
            case DISC:
                ItemShapes.disc(canvas, material);
                break;
            case LOCK:
                ItemShapes.lock(canvas, material);
                break;
            case SCALE:
                ItemShapes.scale(canvas, material);
                break;
            case LANTERN:
                ItemShapes.lantern(canvas, material);
                break;
            case BOARD:
                ItemShapes.board(canvas, material);
                break;
            case CLOTH:
                ItemShapes.cloth(canvas, material);
                break;
            case FIGURE:
                ItemShapes.figure(canvas, material);
                break;
            case CAR:
                ItemShapes.car(canvas, material);
                break;
            case HORN:
                ItemShapes.horn(canvas, material);
                break;
            case PEN:
                ItemShapes.pen(canvas, material);
                break;
            case BOX:
            default:
                ItemShapes.box(canvas, material);
                break;
        }
        return canvas;
    }
}
