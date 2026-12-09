package io.github.rameshkumark24.bazaarboss.core.art;

import com.badlogic.gdx.graphics.Color;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;

/**
 * The face kit (IDEA D2; DESIGN §2.7, component 5): a customer's look, from their visit's seed and their gender,
 * and their face in each mood, drawn in a 120-unit grid on a tonal disc. The brows and the mouth carry the mood;
 * the mood word always sits beside the face, so mood is never the face alone (F2). The look never comes from the
 * personality: no look can tie one to a community (F3 AC4).
 */
public final class FaceKit {

    /** The moods a face can show, one per mood word: the brows (two strokes) and the mouth. */
    public enum Mood {
        PLEASED(new float[] {40, 45, 53, 43}, new float[] {67, 43, 80, 45},
                Path.from(47, 79).quad(60, 91, 73, 79)),
        HOPEFUL(new float[] {40, 46, 53, 44}, new float[] {67, 44, 80, 46},
                Path.from(50, 80).quad(60, 86, 70, 80)),
        FIRM(new float[] {40, 49, 54, 49}, new float[] {66, 49, 80, 49},
                Path.from(51, 81).line(69, 81)),
        ANNOYED(new float[] {40, 44, 54, 50}, new float[] {66, 50, 80, 44},
                Path.from(50, 82).quad(60, 76, 70, 82)),
        /** Brows raised in the middle, and a deeper frown, kept clear of a round face's chin. */
        HURT(new float[] {40, 49, 53, 43}, new float[] {67, 43, 80, 49},
                Path.from(50, 83).quad(60, 74, 70, 83));

        final float[] leftBrow;
        final float[] rightBrow;
        final float[] mouth;

        Mood(float[] leftBrow, float[] rightBrow, Path mouth) {
            this.leftBrow = leftBrow;
            this.rightBrow = rightBrow;
            this.mouth = mouth.points();
        }
    }

    /** A customer's look: the same seed and gender give the same face, through a haggle and a restart. */
    public static final class Look {
        public final boolean woman;
        /** 0 round, 1 oval, 2 long. */
        final int shape;
        /** 1 to 5: {@code skin-1} to {@code skin-5}. */
        final int skin;
        /** A man's: 0 short, 1 side-parted, 2 receding. A woman's: 0 a bun, 1 a plait, 2 open. */
        final int hair;
        /** 0 {@code scene-awning}, 1 {@code scene-counter-edge}, 2 {@code scene-paper}. */
        final int clothes;
        final boolean glasses;
        final boolean moustache;
        final boolean cap;
        final boolean bindi;
        final boolean earrings;
        final boolean saree;

        private Look(boolean woman, int shape, int skin, int hair, int clothes, boolean glasses, boolean moustache,
                boolean cap, boolean bindi, boolean earrings, boolean saree) {
            this.woman = woman;
            this.shape = shape;
            this.skin = skin;
            this.hair = hair;
            this.clothes = clothes;
            this.glasses = glasses;
            this.moustache = moustache;
            this.cap = cap;
            this.bindi = bindi;
            this.earrings = earrings;
            this.saree = saree;
        }

        /** The look for this seed (the visit's) and gender: every part drawn from the seed in a fixed order. */
        public static Look of(long seed, boolean woman) {
            Rng rng = Rng.seeded(seed);
            int shape = rng.nextInt(3);
            int skin = 1 + rng.nextInt(5);
            int hair = rng.nextInt(3);
            int clothes = rng.nextInt(3);
            boolean glasses = rng.nextInt(4) == 0;
            boolean first = rng.nextInt(2) == 0;
            boolean second = rng.nextInt(2) == 0;
            boolean third = rng.nextInt(3) != 0;
            boolean fourth = rng.nextInt(4) == 0;
            if (woman) {
                return new Look(true, shape, skin, hair, clothes, glasses, false, false, first, second, third);
            }
            return new Look(false, shape, skin, hair, clothes, glasses, first, fourth, false, false, false);
        }

        public int skin() {
            return skin;
        }

        public boolean moustache() {
            return moustache;
        }

        public boolean cap() {
            return cap;
        }

        public boolean bindi() {
            return bindi;
        }

        public boolean earrings() {
            return earrings;
        }

        public boolean saree() {
            return saree;
        }

        public boolean glasses() {
            return glasses;
        }
    }

    /** The grid: the face fills a 120-unit square. */
    static final float GRID = 120;
    private static final Color[] SKINS = {Palette.SKIN_1, Palette.SKIN_2, Palette.SKIN_3, Palette.SKIN_4,
        Palette.SKIN_5};
    private static final Color[] CLOTHES = {Palette.SCENE_AWNING, Palette.SCENE_COUNTER_EDGE, Palette.SCENE_PAPER};

    private FaceKit() {
    }

    /** The skin role for a tone, 1 to 5. */
    public static Color skin(int tone) {
        return SKINS[tone - 1];
    }

    /** This look in this mood, as a square this many pixels wide. */
    public static Canvas draw(Look look, Mood mood, int pixels) {
        Canvas canvas = new Canvas(pixels, pixels).units(pixels / GRID);
        Color skin = skin(look.skin);
        Color shade = skin(Math.min(5, look.skin + 1));
        canvas.fill(Shapes.circle(60, 60, 58), Palette.SURFACE_TONAL);
        hairBehind(canvas, look);
        body(canvas, look);
        canvas.fill(Shapes.roundRect(52, 80, 68, 92, 4), shade);
        if (look.woman && look.hair == 1) {
            for (int i = 0; i < 4; i++) {
                canvas.fill(Shapes.ellipse(84 + i * 0.8f, 78 + i * 10, 5, 6), Palette.HAIR);
            }
            canvas.fill(Shapes.circle(87.4f, 116, 2.5f), Palette.SCENE_BRASS);
        }
        canvas.fill(Shapes.ellipse(33, 60, 5, 8), shade);
        canvas.fill(Shapes.ellipse(87, 60, 5, 8), shade);
        canvas.fill(face(look.shape), skin);
        hairFront(canvas, look);
        features(canvas, look, mood, shade);
        return canvas;
    }

    private static Shape face(int shape) {
        if (shape == 0) {
            return Shapes.ellipse(60, 58, 28, 30);
        }
        return shape == 1 ? Shapes.ellipse(60, 58, 26, 31) : Shapes.ellipse(60, 60, 24, 32);
    }

    /** A bun above the head, or open hair falling to the shoulders, behind everything else. */
    private static void hairBehind(Canvas canvas, Look look) {
        if (!look.woman) {
            return;
        }
        if (look.hair == 0) {
            canvas.fill(Shapes.circle(60, 24, 11), Palette.HAIR);
        } else if (look.hair == 2) {
            canvas.fill(Shapes.polygon(Path.from(30, 58).quad(28, 22, 60, 22).quad(92, 22, 90, 58).line(92, 98)
                    .quad(84, 104, 78, 94).line(42, 94).quad(36, 104, 28, 98).line(30, 58).points()), Palette.HAIR);
        }
    }

    /** The shoulders, and a saree's drape with its border or a collar's trim. */
    private static void body(Canvas canvas, Look look) {
        Color clothes = CLOTHES[look.clothes];
        canvas.fill(Shapes.polygon(Path.from(18, 120).quad(22, 92, 60, 90).quad(98, 92, 102, 120).points()),
                clothes);
        if (look.saree) {
            Color drape = CLOTHES[(look.clothes + 1) % CLOTHES.length];
            canvas.fill(Shapes.polygon(Path.from(24, 104).quad(40, 92, 64, 91).line(78, 92).quad(54, 100, 42, 120)
                    .line(28, 120).points()), drape);
            canvas.fill(Shapes.stroke(2.5f, Path.from(24, 104).quad(40, 92, 64, 91).line(78, 92).points()),
                    Palette.SCENE_BRASS);
        } else if (look.woman) {
            canvas.fill(Shapes.stroke(2.5f, Path.from(48, 92).quad(60, 104, 72, 92).points()), Palette.SCENE_BRASS);
        } else {
            Color trim = look.clothes == 2 ? Palette.SCENE_COUNTER_EDGE : Palette.SCENE_PAPER;
            canvas.fill(Shapes.polygon(Path.from(50, 91).line(60, 106).line(70, 91).line(66, 91).line(60, 100)
                    .line(54, 91).points()), trim);
        }
    }

    /** The hair over the forehead, and a man's cap over it. */
    private static void hairFront(Canvas canvas, Look look) {
        if (look.woman) {
            canvas.fill(Shapes.polygon(Path.from(32, 58).quad(30, 24, 60, 24).quad(90, 24, 88, 58)
                    .quad(84, 38, 62, 34).line(60, 39).line(58, 34).quad(36, 38, 32, 58).points()), Palette.HAIR);
        } else if (look.hair == 2) {
            canvas.fill(Shapes.stroke(3, Path.from(40, 33).quad(60, 26, 80, 33).points()), Palette.HAIR);
        } else if (look.hair == 1) {
            canvas.fill(Shapes.polygon(Path.from(34, 50).quad(34, 22, 62, 23).quad(86, 24, 86, 50)
                    .quad(82, 38, 70, 34).quad(50, 30, 34, 50).points()), Palette.HAIR);
        } else {
            canvas.fill(Shapes.polygon(Path.from(34, 50).quad(36, 24, 60, 24).quad(84, 24, 86, 50)
                    .quad(80, 36, 60, 35).quad(40, 36, 34, 50).points()), Palette.HAIR);
        }
        if (!look.woman) {
            canvas.fill(Shapes.polygon(Path.from(33, 52).quad(31, 42, 37, 38).line(38, 54).points()), Palette.HAIR);
            canvas.fill(Shapes.polygon(Path.from(87, 52).quad(89, 42, 83, 38).line(82, 54).points()), Palette.HAIR);
        }
        if (look.cap) {
            canvas.fill(Shapes.polygon(Path.from(33, 44).quad(35, 17, 60, 17).quad(85, 17, 87, 44)
                    .quad(60, 35, 33, 44).points()), Palette.SCENE_COUNTER_EDGE);
            canvas.fill(Shapes.stroke(3, Path.from(32, 44).quad(60, 34, 88, 44).points()), Palette.SCENE_INK);
        }
    }

    /** The eyes, glasses, brows, nose, moustache and mouth, then a bindi and earrings. */
    private static void features(Canvas canvas, Look look, Mood mood, Color shade) {
        Color ink = Palette.HAIR;
        if (look.glasses) {
            canvas.fill(Shapes.ring(47, 58, 8, 2.2f), ink);
            canvas.fill(Shapes.ring(73, 58, 8, 2.2f), ink);
            canvas.fill(Shapes.stroke(2.2f, Path.from(55, 58).quad(60, 55, 65, 58).points()), ink);
        }
        canvas.fill(Shapes.circle(47, 58, 2.8f), ink);
        canvas.fill(Shapes.circle(73, 58, 2.8f), ink);
        float brow = look.woman ? 2.6f : 3.5f;
        canvas.fill(Shapes.stroke(brow, mood.leftBrow), ink);
        canvas.fill(Shapes.stroke(brow, mood.rightBrow), ink);
        canvas.fill(Shapes.polygon(Path.from(60, 62).quad(57, 69, 60, 71).quad(63, 69, 60, 62).points()), shade);
        if (look.moustache) {
            canvas.fill(Shapes.polygon(Path.from(44, 75).quad(52, 69, 60, 73).quad(68, 69, 76, 75)
                    .quad(68, 78, 60, 76).quad(52, 78, 44, 75).points()), ink);
        }
        canvas.fill(Shapes.stroke(3, mood.mouth), ink);
        if (look.bindi) {
            canvas.fill(Shapes.circle(60, 48, 2.2f), Palette.SCENE_AWNING);
        }
        if (look.earrings) {
            canvas.fill(Shapes.circle(33, 70.5f, 2.6f), Palette.SCENE_BRASS);
            canvas.fill(Shapes.circle(87, 70.5f, 2.6f), Palette.SCENE_BRASS);
        }
    }
}
