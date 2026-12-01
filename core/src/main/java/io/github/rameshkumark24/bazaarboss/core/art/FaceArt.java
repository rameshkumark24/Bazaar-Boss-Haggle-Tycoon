package io.github.rameshkumark24.bazaarboss.core.art;

import com.badlogic.gdx.graphics.Color;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;

/**
 * The placeholder face (Phase 6): the walk-in seller from the waitlist page's sketch, in its 120-unit grid,
 * with brows and mouth for each mood. The face kit replaces it in Phase 11 (IDEA D2). Its mood is never shown
 * by the face alone: the mood word sits beside it (DESIGN §2.7, component 5).
 */
public final class FaceArt {

    /** The moods a face can show, one per mood word. */
    public enum Mood {
        PLEASED(new float[] {40, 45, 53, 43}, new float[] {67, 43, 80, 45},
                Path.from(47, 79).quad(60, 91, 73, 79)),
        HOPEFUL(new float[] {40, 46, 53, 44}, new float[] {67, 44, 80, 46},
                Path.from(50, 80).quad(60, 86, 70, 80)),
        FIRM(new float[] {40, 49, 54, 49}, new float[] {66, 49, 80, 49},
                Path.from(51, 81).line(69, 81)),
        ANNOYED(new float[] {40, 44, 54, 50}, new float[] {66, 50, 80, 44},
                Path.from(50, 83).quad(60, 77, 70, 83)),
        /** Brows raised in the middle, and a deeper frown: not in the sketch, which has no hurt face. */
        HURT(new float[] {40, 49, 53, 43}, new float[] {67, 43, 80, 49},
                Path.from(50, 85).quad(60, 75, 70, 85));

        final float[] leftBrow;
        final float[] rightBrow;
        final float[] mouth;

        Mood(float[] leftBrow, float[] rightBrow, Path mouth) {
            this.leftBrow = leftBrow;
            this.rightBrow = rightBrow;
            this.mouth = mouth.points();
        }
    }

    /** The sketch's grid: the face fills a 120-unit square. */
    static final float GRID = 120;

    private FaceArt() {
    }

    /** The face for this mood, as a square this many pixels wide. */
    public static Canvas draw(int pixels, Mood mood) {
        Canvas canvas = new Canvas(pixels, pixels).units(pixels / GRID);
        canvas.fill(Shapes.circle(60, 60, 58), Palette.SURFACE_TONAL);
        canvas.fill(Shapes.polygon(Path.from(18, 120).quad(22, 92, 60, 90).quad(98, 92, 102, 120).points()),
                Palette.SCENE_AWNING);
        canvas.fill(Shapes.polygon(Path.from(70, 92).quad(92, 94, 98, 120).line(84, 120).quad(80, 100, 66, 96)
                .points()), Palette.SCENE_PAPER);
        canvas.fill(Shapes.roundRect(52, 80, 68, 92, 4), Palette.SKIN_4);
        canvas.fill(Shapes.ellipse(33, 60, 5, 8), Palette.SKIN_4);
        canvas.fill(Shapes.ellipse(87, 60, 5, 8), Palette.SKIN_4);
        canvas.fill(Shapes.ellipse(60, 58, 27, 31), Palette.SKIN_3);
        canvas.fill(Shapes.polygon(Path.from(34, 50).quad(36, 24, 60, 24).quad(84, 24, 86, 50).quad(80, 36, 60, 35)
                .quad(40, 36, 34, 50).points()), Palette.HAIR);
        canvas.fill(Shapes.polygon(Path.from(33, 52).quad(31, 42, 37, 38).line(38, 54).points()), Palette.HAIR);
        canvas.fill(Shapes.polygon(Path.from(87, 52).quad(89, 42, 83, 38).line(82, 54).points()), Palette.HAIR);
        Color ink = Palette.HAIR;
        canvas.fill(Shapes.ring(47, 58, 8, 2.2f), ink);
        canvas.fill(Shapes.ring(73, 58, 8, 2.2f), ink);
        canvas.fill(Shapes.stroke(2.2f, Path.from(55, 58).quad(60, 55, 65, 58).points()), ink);
        canvas.fill(Shapes.circle(47, 58, 2.8f), ink);
        canvas.fill(Shapes.circle(73, 58, 2.8f), ink);
        canvas.fill(Shapes.stroke(3.5f, mood.leftBrow), ink);
        canvas.fill(Shapes.stroke(3.5f, mood.rightBrow), ink);
        canvas.fill(Shapes.polygon(Path.from(60, 62).quad(57, 69, 60, 71).quad(63, 69, 60, 62).points()),
                Palette.SKIN_5);
        canvas.fill(Shapes.polygon(Path.from(44, 75).quad(52, 69, 60, 73).quad(68, 69, 76, 75).quad(68, 78, 60, 76)
                .quad(52, 78, 44, 75).points()), ink);
        canvas.fill(Shapes.stroke(3, mood.mouth), ink);
        return canvas;
    }
}
