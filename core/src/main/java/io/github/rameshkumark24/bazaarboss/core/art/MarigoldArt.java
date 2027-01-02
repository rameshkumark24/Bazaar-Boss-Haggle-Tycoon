package io.github.rameshkumark24.bazaarboss.core.art;

import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;

/**
 * The marigold a good bargain earns (PRD F23; DESIGN §2.7, component 16; Phase 30e), drawn in code like the rest of the
 * game's art: rings of ruffled petals, deep outside and light within, over two leaves. It looks like a garland's flower,
 * and never like a coin or a counter (CR2). Its outline is the same flower not earned, and one petal falls with others
 * (component 17).
 */
public final class MarigoldArt {

    /** The grid a flower is drawn in, as the face and the genie are. */
    private static final float GRID = 120;
    private static final float MIDDLE_X = 60;
    private static final float MIDDLE_Y = 56;
    private static final float OUTER = 50;
    private static final float OUTER_RUFFLE = 7;
    private static final int OUTER_PETALS = 13;

    private MarigoldArt() {
    }

    /** The flower in its own colours, this many pixels square. */
    public static Canvas flower(int pixels) {
        return new Canvas(pixels, pixels).units(pixels / GRID)
                .fill(leaf(22, 96, 40, 76, 8), Palette.SCENE_GREEN)
                .fill(leaf(98, 96, 80, 76, -8), Palette.SCENE_GREEN)
                .fill(ruffled(OUTER, OUTER_RUFFLE, OUTER_PETALS, 0), Palette.MARIGOLD_DEEP)
                .fill(ruffled(38, 6, 11, 0.5f), Palette.MARIGOLD)
                .fill(ruffled(26, 5, 9, 0), Palette.MARIGOLD_LIGHT)
                .fill(ruffled(14, 3.5f, 7, 0.5f), Palette.MARIGOLD)
                .fill(ruffled(6, 1.5f, 5, 0), Palette.MARIGOLD_DEEP);
    }

    /** Its outline in white, to be tinted, a line this many pixels wide. */
    public static Canvas outline(int pixels, float line) {
        float inside = OUTER - line * GRID / pixels;
        return new Canvas(pixels, pixels).units(pixels / GRID).fillWhite(Shapes.minus(
                ruffled(OUTER, OUTER_RUFFLE, OUTER_PETALS, 0), ruffled(inside, OUTER_RUFFLE, OUTER_PETALS, 0)), 1);
    }

    /** One petal in white, to be tinted: narrow where it grew, wide at its end. */
    public static Canvas petal(int pixels) {
        int steps = 28;
        float[] points = new float[2 * steps];
        for (int i = 0; i < steps; i++) {
            double turn = 2 * Math.PI * i / steps;
            double along = Math.cos(turn);
            points[2 * i] = (float) (60 + 34 * Math.sin(turn) * (1 - 0.35 * along));
            points[2 * i + 1] = (float) (60 - 52 * along);
        }
        return new Canvas(pixels, pixels).units(pixels / GRID).fillWhite(Shapes.polygon(points), 1);
    }

    /** A ring of petals, filled: a circle whose edge dips between one petal and the next. */
    private static Shape ruffled(float radius, float ruffle, int petals, float turned) {
        int each = 6;
        float[] points = new float[2 * petals * each];
        for (int i = 0; i < petals * each; i++) {
            double turn = 2 * Math.PI * (i + turned * each) / (petals * each);
            double lobe = Math.abs(Math.cos(Math.PI * i / each));
            double reach = radius - ruffle * (1 - Math.sqrt(lobe));
            points[2 * i] = (float) (MIDDLE_X + reach * Math.sin(turn));
            points[2 * i + 1] = (float) (MIDDLE_Y - reach * Math.cos(turn));
        }
        return Shapes.polygon(points);
    }

    /** A leaf from its tip to its stem, bulging this far to one side and as far to the other. */
    private static Shape leaf(float tipX, float tipY, float stemX, float stemY, float bulge) {
        float middleX = (tipX + stemX) / 2;
        float middleY = (tipY + stemY) / 2;
        return Shapes.polygon(tipX, tipY, middleX - bulge, middleY - 7, stemX - bulge, stemY - 6, stemX + bulge,
                stemY + 8, middleX + bulge, middleY + 9);
    }
}
