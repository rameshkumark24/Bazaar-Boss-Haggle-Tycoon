package io.github.rameshkumark24.bazaarboss.core.art;

import com.badlogic.gdx.graphics.Color;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;

/**
 * Deepu, the genie of an old brass lamp (DESIGN §2.7, component 15; Phase 30d), in the item kit's 120-unit grid with no
 * disc behind it. It's ours, drawn here: teal lamp smoke with a tuft of flame for hair and the awning's colours for a
 * waistcoat, and nothing that ties it to a region, a religion or a community (DR24), or to anyone else's genie (CR4).
 * A figure is two drawings, one over the other: the smoke, in {@link #WISPS} steps of its sway, then the body in one
 * {@link Pose}. {@link ItemKit#draw} draws either by its kit, as it does the gunny bag.
 */
public final class GenieArt {

    /** How it holds itself. The words always say the same thing, so a pose alone never carries the meaning. */
    public enum Pose {
        /** Arms folded, a small smile: listening. */
        CALM("genie:calm"),
        /** One hand up: a welcome, or something to show. */
        HELLO("genie:hello"),
        /** Both arms up, eyes shut with joy. */
        CHEER("genie:cheer"),
        /** Hands to its cheeks. */
        WORRY("genie:worry"),
        /** Eyes screwed shut, a hand to its brow. */
        OUCH("genie:ouch"),
        /** Wide eyes, hands thrown out. */
        WOW("genie:wow");

        public final String kit;

        Pose(String kit) {
            this.kit = kit;
        }
    }

    /** The smoke's sway, in this many steps, round and round. */
    public static final int WISPS = 8;
    /** The brass lamp it lives in, for the first screen. */
    public static final String LAMP = "genie:lamp";
    /** Cheering, smoke and body in one drawing, for the picture a deal is shared as (F12; Phase 30b). */
    public static final String SHARED = "genie:shared";

    private static final String PREFIX = "genie:";
    private static final String WISP = "genie:wisp";
    private static final Color SMOKE = Palette.GENIE;
    private static final Color SHADE = Palette.GENIE_SHADE;
    private static final Color INK = Palette.SCENE_INK;
    private static final Color WHITE = Palette.SCENE_PAPER;
    private static final Color BRASS = Palette.SCENE_BRASS;
    private static final Color FLAME = Palette.SCENE_AWNING;

    private GenieArt() {
    }

    /** One step of the smoke's sway, from 0. */
    public static String wisp(int step) {
        return WISP + step;
    }

    /** Whether this kit is one of the genie's, not an item's: content never uses it. */
    static boolean knows(String kit) {
        return kit != null && kit.startsWith(PREFIX);
    }

    static Canvas draw(String kit, int pixels) {
        Canvas canvas = new Canvas(pixels, pixels).units(pixels / ItemKit.GRID);
        if (kit.startsWith(WISP)) {
            smoke(canvas, Integer.parseInt(kit.substring(WISP.length())) / (float) WISPS);
        } else if (LAMP.equals(kit)) {
            lamp(canvas);
        } else if (SHARED.equals(kit)) {
            smoke(canvas, 0);
            body(canvas, Pose.CHEER);
        } else {
            body(canvas, pose(kit));
        }
        return canvas;
    }

    private static Pose pose(String kit) {
        for (Pose pose : Pose.values()) {
            if (pose.kit.equals(kit)) {
                return pose;
            }
        }
        throw new IllegalArgumentException("no genie drawing for " + kit);
    }

    /** The tail: wide at the waist, swaying more the nearer its tip. */
    private static void smoke(Canvas c, float turn) {
        int pieces = 14;
        float[] outer = new float[(pieces + 1) * 4];
        float[] inner = new float[(pieces + 1) * 4];
        for (int i = 0; i <= pieces; i++) {
            float t = i / (float) pieces;
            float y = 84 + 33 * t;
            float x = 60 + 11 * t * (float) Math.sin(2 * Math.PI * (0.85 * t - turn));
            float half = 15 * (1 - t) * (1 - t) + 7.5f * (1 - t) * t * 2 + 1.6f * t;
            edge(outer, i, pieces, x, y, half);
            edge(inner, i, pieces, x + half * 0.42f, y, half * 0.42f);
        }
        c.fill(Shapes.polygon(outer), SMOKE);
        c.fill(Shapes.polygon(inner), SHADE);
    }

    /** A point on the left edge going down, and its twin on the right edge coming back up. */
    private static void edge(float[] points, int i, int pieces, float x, float y, float half) {
        points[i * 2] = x - half;
        points[i * 2 + 1] = y;
        int back = (2 * pieces + 1 - i) * 2;
        points[back] = x + half;
        points[back + 1] = y;
    }

    private static void body(Canvas c, Pose pose) {
        boolean armsBehind = pose == Pose.CHEER || pose == Pose.WOW || pose == Pose.HELLO;
        if (armsBehind) {
            arms(c, pose);
        }
        torso(c);
        head(c);
        face(c, pose);
        if (!armsBehind) {
            arms(c, pose);
        }
    }

    /** A small chest in a waistcoat, open over the smoke, with a brass sash where the tail begins. */
    private static void torso(Canvas c) {
        c.fill(Shapes.polygon(Path.from(44, 66).quad(60, 60, 76, 66).quad(80, 78, 74, 88).quad(60, 92, 46, 88)
                .quad(40, 78, 44, 66).points()), SMOKE);
        c.fill(Shapes.polygon(Path.from(44, 66).line(54, 64).quad(54, 76, 51, 87).line(45, 86).quad(40, 78, 44, 66)
                .points()), FLAME);
        c.fill(Shapes.polygon(Path.from(76, 66).line(66, 64).quad(66, 76, 69, 87).line(75, 86).quad(80, 78, 76, 66)
                .points()), FLAME);
        c.fill(Shapes.stroke(1.8f, Path.from(54, 65).quad(54, 76, 51, 86).points()), WHITE);
        c.fill(Shapes.stroke(1.8f, Path.from(66, 65).quad(66, 76, 69, 86).points()), WHITE);
        c.fill(Shapes.stroke(5, Path.from(46, 87).quad(60, 91, 74, 87).points()), BRASS);
    }

    /** A big round head, pointed ears, one brass earring, and a flame for hair. */
    private static void head(Canvas c) {
        c.fill(Shapes.polygon(Path.from(38, 38).quad(28, 32, 22, 33).quad(25, 44, 38, 49).points()), SMOKE);
        c.fill(Shapes.polygon(Path.from(82, 38).quad(92, 32, 98, 33).quad(95, 44, 82, 49).points()), SMOKE);
        c.fill(Shapes.polygon(Path.from(38, 40).quad(31, 36, 27, 36).quad(30, 42, 38, 46).points()), SHADE);
        c.fill(Shapes.polygon(Path.from(82, 40).quad(89, 36, 93, 36).quad(90, 42, 82, 46).points()), SHADE);
        c.fill(Shapes.ring(28, 47, 3.4f, 1.8f), BRASS);
        c.fill(Shapes.ellipse(60, 44, 25, 23), SMOKE);
        c.fill(Shapes.polygon(Path.from(46, 26).quad(44, 14, 55, 11).quad(54, 16, 59, 15).quad(61, 6, 71, 3)
                .quad(67, 10, 72, 15).quad(78, 20, 73, 27).quad(60, 20, 46, 26).points()), FLAME);
        c.fill(Shapes.polygon(Path.from(53, 24).quad(53, 18, 59, 18).quad(63, 17, 65, 11).quad(65, 16, 68, 19)
                .quad(69, 22, 67, 24).quad(60, 21, 53, 24).points()), BRASS);
    }

    private static void face(Canvas c, Pose pose) {
        c.fill(Shapes.ellipse(44, 53, 4.5f, 2.8f), blush());
        c.fill(Shapes.ellipse(76, 53, 4.5f, 2.8f), blush());
        switch (pose) {
            case CHEER:
                c.fill(Shapes.stroke(3, Path.from(45, 45).quad(50, 37, 55, 45).points()), INK);
                c.fill(Shapes.stroke(3, Path.from(65, 45).quad(70, 37, 75, 45).points()), INK);
                laugh(c, 50, 70, 52, 65);
                break;
            case OUCH:
                c.fill(Shapes.stroke(2.8f, Path.from(45, 39).line(54, 44).line(45, 48).points()), INK);
                c.fill(Shapes.stroke(2.8f, Path.from(75, 39).line(66, 44).line(75, 48).points()), INK);
                c.fill(Shapes.stroke(2.8f, Path.from(52, 58).quad(55, 54, 58, 57).quad(61, 60, 64, 57)
                        .quad(66, 55, 68, 58).points()), INK);
                break;
            case WOW:
                eye(c, 50, 42, 5.6f, 7.2f);
                eye(c, 70, 42, 5.6f, 7.2f);
                brow(c, 43, 31, 50, 28, 56, 31);
                brow(c, 64, 31, 70, 28, 77, 31);
                c.fill(Shapes.ellipse(60, 58, 4.2f, 5), INK);
                c.fill(Shapes.ellipse(60, 60.5f, 2.4f, 2), FLAME);
                break;
            case WORRY:
                eye(c, 50, 44, 4.4f, 5.8f);
                eye(c, 70, 44, 4.4f, 5.8f);
                brow(c, 43, 37, 49, 32, 55, 32);
                brow(c, 77, 37, 71, 32, 65, 32);
                c.fill(Shapes.stroke(2.6f, Path.from(54, 59).quad(60, 54, 66, 59).points()), INK);
                c.fill(Shapes.polygon(Path.from(83, 24).quad(77, 33, 82, 35).quad(88, 34, 83, 24).points()),
                        Palette.SCENE_GLASS);
                break;
            case HELLO:
                eye(c, 50, 43, 4.6f, 6.2f);
                eye(c, 70, 43, 4.6f, 6.2f);
                brow(c, 44, 34, 50, 31, 56, 33);
                brow(c, 64, 33, 70, 31, 76, 34);
                laugh(c, 53, 67, 53, 62);
                break;
            default:
                eye(c, 50, 43, 4.6f, 6.2f);
                eye(c, 70, 43, 4.6f, 6.2f);
                c.fill(Shapes.stroke(2.6f, Path.from(52, 54).quad(60, 61, 68, 54).points()), INK);
                break;
        }
    }

    private static Color blush() {
        return new Color(FLAME.r, FLAME.g, FLAME.b, 0.45f);
    }

    /** Big, dark and shining: what makes it look alive at 48 dp. */
    private static void eye(Canvas c, float x, float y, float rx, float ry) {
        c.fill(Shapes.ellipse(x, y, rx, ry), INK);
        c.fill(Shapes.circle(x + rx * 0.32f, y - ry * 0.38f, rx * 0.42f), WHITE);
        c.fill(Shapes.circle(x - rx * 0.34f, y + ry * 0.42f, rx * 0.2f), WHITE);
    }

    private static void brow(Canvas c, float x1, float y1, float cx, float cy, float x2, float y2) {
        c.fill(Shapes.stroke(2.4f, Path.from(x1, y1).quad(cx, cy, x2, y2).points()), INK);
    }

    /** An open, laughing mouth from left to right, its lips at the top and its tongue at the bottom. */
    private static void laugh(Canvas c, float left, float right, float top, float bottom) {
        float middle = (left + right) / 2;
        float deep = bottom + (bottom - top) * 0.35f;
        c.fill(Shapes.polygon(Path.from(left, top).quad(middle, top + 2.5f, right, top)
                .quad(right - 1.5f, deep - 2, middle, deep - 2).quad(left + 1.5f, deep - 2, left, top).points()), INK);
        c.fill(Shapes.ellipse(middle, deep - 4.2f, (right - left) * 0.24f, 2.2f), FLAME);
    }

    private static void arms(Canvas c, Pose pose) {
        switch (pose) {
            case CHEER:
                arm(c, 46, 70, 30, 72, 19, 52);
                arm(c, 74, 70, 90, 72, 101, 52);
                break;
            case HELLO:
                arm(c, 74, 70, 92, 74, 102, 54);
                arm(c, 46, 70, 30, 76, 42, 84);
                break;
            case WOW:
                arm(c, 46, 70, 32, 80, 18, 70);
                arm(c, 74, 70, 88, 80, 102, 70);
                break;
            case WORRY:
                arm(c, 45, 72, 28, 72, 40, 60);
                arm(c, 75, 72, 92, 72, 80, 60);
                break;
            case OUCH:
                arm(c, 75, 72, 98, 62, 74, 31);
                arm(c, 45, 70, 30, 76, 42, 84);
                break;
            default:
                arm(c, 76, 69, 84, 82, 50, 78);
                arm(c, 44, 69, 36, 82, 70, 75);
                break;
        }
    }

    /** From the shoulder, round the elbow, to a small round hand behind a brass cuff. */
    private static void arm(Canvas c, float x1, float y1, float cx, float cy, float x2, float y2) {
        c.fill(Shapes.stroke(8.6f, Path.from(x1, y1).quad(cx, cy, x2, y2).points()), SHADE);
        c.fill(Shapes.stroke(6.8f, Path.from(x1, y1).quad(cx, cy, x2, y2).points()), SMOKE);
        float dx = x2 - cx;
        float dy = y2 - cy;
        float length = (float) Math.sqrt(dx * dx + dy * dy);
        dx /= length;
        dy /= length;
        float wristX = x2 - dx * 4.5f;
        float wristY = y2 - dy * 4.5f;
        c.fill(Shapes.circle(x2 + dx, y2 + dy, 5.6f), SHADE);
        c.fill(Shapes.circle(x2 + dx, y2 + dy, 4.8f), SMOKE);
        c.fill(Shapes.stroke(3.6f, wristX - dy * 4.2f, wristY + dx * 4.2f, wristX + dy * 4.2f, wristY - dx * 4.2f),
                BRASS);
    }

    /** An old oil lamp, its spout on the left, where the smoke comes out. */
    private static void lamp(Canvas c) {
        c.fill(Shapes.ring(97, 78, 13, 5), BRASS);
        c.fill(Shapes.polygon(Path.from(40, 74).quad(20, 74, 10, 54).quad(6, 52, 4, 55).quad(10, 88, 40, 96).points()),
                BRASS);
        c.fill(Shapes.polygon(Path.from(26, 74).line(94, 74).quad(96, 98, 70, 102).line(50, 102).quad(26, 98, 26, 74)
                .points()), BRASS);
        c.fill(Shapes.polygon(Path.from(38, 74).quad(42, 60, 60, 60).quad(78, 60, 82, 74).points()), BRASS);
        c.fill(Shapes.circle(60, 57, 4.5f), BRASS);
        c.fill(Shapes.roundRect(44, 100, 76, 105, 2), BRASS);
        c.fill(Shapes.roundRect(36, 105, 84, 112, 3), BRASS);
        c.fill(Shapes.stroke(2.2f, Path.from(30, 75).line(90, 75).points()), Palette.SCENE_COUNTER);
        c.fill(Shapes.stroke(2.2f, Path.from(38, 86).quad(60, 96, 82, 86).points()), Palette.SCENE_COUNTER);
        c.fill(Shapes.stroke(3, Path.from(34, 82).quad(36, 92, 46, 96).points()), WHITE);
    }
}
