package io.github.rameshkumark24.bazaarboss.core.art;

import com.badlogic.gdx.graphics.Color;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;

/**
 * The item kit's silhouettes, each in the 120-unit grid, inside the disc (radius 58 about its centre), standing
 * on a floor near y 96. Each paints its body in the material's colour and keeps its {@code bodyX, bodyY} point
 * clear of every detail ({@link ItemKit.Silhouette}).
 */
final class ItemShapes {

    private ItemShapes() {
    }

    /** A standing oil lamp: a domed foot, a stem with two knobs, a shallow bowl and a finial. */
    static void lamp(Canvas c, ItemKit.Material m) {
        Color body = m.body();
        c.fill(Shapes.roundRect(36, 92, 84, 98, 3), body);
        c.fill(Shapes.polygon(Path.from(42, 92).quad(44, 80, 60, 79).quad(76, 80, 78, 92).points()), body);
        c.fill(Shapes.roundRect(56.5f, 48, 63.5f, 84, 3), body);
        c.fill(Shapes.ellipse(60, 70, 7, 3.5f), body);
        c.fill(Shapes.ellipse(60, 58, 6, 3), body);
        c.fill(Shapes.polygon(Path.from(32, 44).quad(60, 62, 88, 44).line(32, 44).points()), body);
        c.fill(Shapes.stroke(3, Path.from(60, 46).line(60, 30).points()), body);
        c.fill(Shapes.circle(60, 27, 5), body);
        c.fill(Shapes.stroke(1.6f, Path.from(34, 44.5f).line(86, 44.5f).points()), m.ink());
        c.fill(Shapes.stroke(1.4f, Path.from(54, 70).line(66, 70).points()), m.ink());
        c.fill(Shapes.stroke(1.4f, Path.from(44, 88).quad(60, 84, 76, 88).points()), m.ink());
    }

    /** A stacked tiffin carrier: three tiers under a domed lid, held by side bars and a handle. */
    static void tiffin(Canvas c, ItemKit.Material m) {
        Color body = m.body();
        c.fill(Shapes.stroke(3, Path.from(35, 54).line(35, 38).quad(35, 26, 47, 26).line(73, 26).quad(85, 26, 85, 38)
                .line(85, 54).points()), m.fitting());
        c.fill(Shapes.polygon(Path.from(40, 45).quad(60, 33, 80, 45).points()), body);
        c.fill(Shapes.circle(60, 38, 3.5f), body);
        c.fill(Shapes.roundRect(38, 44, 82, 94, 4), body);
        c.fill(Shapes.stroke(1.6f, Path.from(38, 60.5f).line(82, 60.5f).points()), m.ink());
        c.fill(Shapes.stroke(1.6f, Path.from(38, 77.5f).line(82, 77.5f).points()), m.ink());
        c.fill(Shapes.stroke(3, Path.from(35, 50).line(35, 90).points()), m.fitting());
        c.fill(Shapes.stroke(3, Path.from(85, 50).line(85, 90).points()), m.fitting());
    }

    /** A chest: a lid over a box, a front plate with a keyhole, and two feet. */
    static void box(Canvas c, ItemKit.Material m) {
        Color body = m.body();
        c.fill(Shapes.roundRect(33, 92, 41, 98, 2), m.fitting());
        c.fill(Shapes.roundRect(79, 92, 87, 98, 2), m.fitting());
        c.fill(Shapes.roundRect(31, 54, 89, 94, 4), body);
        c.fill(Shapes.roundRect(28, 42, 92, 56, 4), body);
        c.fill(Shapes.stroke(1.6f, Path.from(31, 56.5f).line(89, 56.5f).points()), m.ink());
        c.fill(Shapes.roundRect(53, 63, 67, 79, 4), m.fitting());
        c.fill(Shapes.circle(60, 69, 2.4f), Palette.SCENE_INK);
        c.fill(Shapes.polygon(Path.from(58.8f, 70).line(61.2f, 70).line(62, 75).line(58, 75).points()),
                Palette.SCENE_INK);
    }

    /** A round-bellied pot: a narrow neck, a flared rim, a band and a foot. */
    static void vessel(Canvas c, ItemKit.Material m) {
        Color body = m.body();
        c.fill(Shapes.roundRect(48, 90, 72, 97, 3), body);
        c.fill(Shapes.ellipse(60, 72, 27, 23), body);
        c.fill(Shapes.polygon(Path.from(49, 54).line(71, 54).line(67, 41).line(53, 41).points()), body);
        c.fill(Shapes.ellipse(60, 40, 14, 4), body);
        c.fill(Shapes.stroke(1.4f, Path.from(47, 40.5f).quad(60, 45, 73, 40.5f).points()), m.ink());
        c.fill(Shapes.stroke(1.6f, Path.from(35, 66).quad(60, 74, 85, 66).points()), m.ink());
        c.fill(Shapes.stroke(1.4f, Path.from(50, 91).line(70, 91).points()), m.ink());
    }

    /** A round thing with a face: a ring, four ticks, two hands, and a crown on top. */
    static void disc(Canvas c, ItemKit.Material m) {
        Color ink = m.ink();
        c.fill(Shapes.roundRect(56, 24, 64, 33, 2), m.fitting());
        c.fill(Shapes.circle(60, 62, 32), m.body());
        c.fill(Shapes.ring(60, 62, 25, 1.6f), ink);
        c.fill(Shapes.stroke(2.2f, Path.from(60, 41).line(60, 46).points()), ink);
        c.fill(Shapes.stroke(2.2f, Path.from(60, 78).line(60, 83).points()), ink);
        c.fill(Shapes.stroke(2.2f, Path.from(39, 62).line(44, 62).points()), ink);
        c.fill(Shapes.stroke(2.2f, Path.from(76, 62).line(81, 62).points()), ink);
        c.fill(Shapes.stroke(2.4f, Path.from(60, 62).line(60, 50).points()), ink);
        c.fill(Shapes.stroke(2.4f, Path.from(60, 62).line(70, 66).points()), ink);
        c.fill(Shapes.circle(60, 62, 3), ink);
    }

    /** A padlock: a shackle over a rounded body with a keyhole. */
    static void lock(Canvas c, ItemKit.Material m) {
        c.fill(Shapes.stroke(6, Path.from(46, 62).line(46, 46).quad(46, 32, 60, 32).quad(74, 32, 74, 46).line(74, 62)
                .points()), m.fitting());
        c.fill(Shapes.roundRect(38, 56, 82, 96, 8), m.body());
        c.fill(Shapes.circle(60, 72, 4), m.ink());
        c.fill(Shapes.polygon(Path.from(57.5f, 74).line(62.5f, 74).line(64, 84).line(56, 84).points()), m.ink());
    }

    /** A balance: a post on a foot, a beam, and a pan hung from each end. */
    static void scale(Canvas c, ItemKit.Material m) {
        Color body = m.body();
        Color ink = m.ink();
        c.fill(Shapes.stroke(1.3f, Path.from(28, 43).line(20, 66).points()), ink);
        c.fill(Shapes.stroke(1.3f, Path.from(28, 43).line(36, 66).points()), ink);
        c.fill(Shapes.stroke(1.3f, Path.from(92, 43).line(84, 66).points()), ink);
        c.fill(Shapes.stroke(1.3f, Path.from(92, 43).line(100, 66).points()), ink);
        c.fill(Shapes.polygon(Path.from(16, 66).quad(28, 80, 40, 66).points()), body);
        c.fill(Shapes.polygon(Path.from(80, 66).quad(92, 80, 104, 66).points()), body);
        c.fill(Shapes.roundRect(40, 90, 80, 97, 3), body);
        c.fill(Shapes.polygon(Path.from(46, 91).quad(60, 80, 74, 91).points()), body);
        c.fill(Shapes.roundRect(57.5f, 34, 62.5f, 88, 2.5f), body);
        c.fill(Shapes.circle(60, 32, 4), body);
        c.fill(Shapes.stroke(3.5f, Path.from(26, 42).line(94, 42).points()), body);
        c.fill(Shapes.circle(60, 42, 3), ink);
    }

    /** A hurricane lantern: a handle, a cap, a globe behind two wire guards, and a fuel tank. */
    static void lantern(Canvas c, ItemKit.Material m) {
        Color frame = m.body();
        Color globe = m == ItemKit.Material.GLASS ? Palette.SCENE_PAPER : Palette.SCENE_GLASS;
        c.fill(Shapes.stroke(2.4f, Path.from(42, 42).quad(42, 20, 60, 20).quad(78, 20, 78, 42).points()), frame);
        c.fill(Shapes.ellipse(60, 66, 17, 19), globe);
        c.fill(Shapes.polygon(Path.from(44, 45).quad(60, 30, 76, 45).points()), frame);
        c.fill(Shapes.roundRect(42, 42, 78, 49, 3), frame);
        c.fill(Shapes.stroke(1.6f, Path.from(50, 49).quad(41, 66, 50, 84).points()), Palette.SCENE_INK);
        c.fill(Shapes.stroke(1.6f, Path.from(70, 49).quad(79, 66, 70, 84).points()), Palette.SCENE_INK);
        c.fill(Shapes.roundRect(40, 84, 80, 97, 4), frame);
        c.fill(Shapes.stroke(1.4f, Path.from(42, 89.5f).line(78, 89.5f).points()), m.ink());
    }

    /** A framed board: a frame round a paper panel, with a ring at its centre and a dot in each corner. */
    static void board(Canvas c, ItemKit.Material m) {
        c.fill(Shapes.roundRect(28, 30, 92, 94, 4), m.body());
        c.fill(Shapes.roundRect(35, 37, 85, 87, 2), Palette.SCENE_PAPER);
        c.fill(Shapes.stroke(1.4f, Path.from(36.5f, 38.5f).line(83.5f, 38.5f).line(83.5f, 85.5f).line(36.5f, 85.5f).line(36.5f, 38.5f)
                .points()),
                Palette.SCENE_INK);
        c.fill(Shapes.ring(60, 62, 9, 1.6f), Palette.SCENE_INK);
        c.fill(Shapes.circle(42, 44, 3), Palette.SCENE_INK);
        c.fill(Shapes.circle(78, 44, 3), Palette.SCENE_INK);
        c.fill(Shapes.circle(42, 80, 3), Palette.SCENE_INK);
        c.fill(Shapes.circle(78, 80, 3), Palette.SCENE_INK);
    }

    /** Folded cloth: two folds, each with a woven border, and a row of small motifs. */
    static void cloth(Canvas c, ItemKit.Material m) {
        Color body = m.body();
        c.fill(Shapes.roundRect(26, 68, 94, 96, 8), body);
        c.fill(Shapes.roundRect(32, 44, 88, 71, 8), body);
        c.fill(Shapes.stroke(1.6f, Path.from(34, 71.5f).line(86, 71.5f).points()), m.ink());
        c.fill(Shapes.stroke(3, Path.from(30, 90).line(90, 90).points()), m.fitting());
        c.fill(Shapes.stroke(3, Path.from(36, 65).line(84, 65).points()), m.fitting());
        for (int x = 48; x <= 72; x += 12) {
            c.fill(Shapes.circle(x, 55, 1.8f), m.fitting());
        }
    }

    /** A figure: a head, a body widening to its foot, two arms, a face and a belt. */
    static void figure(Canvas c, ItemKit.Material m) {
        Color body = m.body();
        c.fill(Shapes.stroke(4.5f, Path.from(53, 58).line(42, 76).points()), body);
        c.fill(Shapes.stroke(4.5f, Path.from(67, 58).line(78, 76).points()), body);
        c.fill(Shapes.polygon(Path.from(44, 96).line(76, 96).line(68, 52).quad(60, 47, 52, 52).points()), body);
        c.fill(Shapes.circle(60, 36, 11), body);
        c.fill(Shapes.circle(56, 35, 1.6f), m.ink());
        c.fill(Shapes.circle(64, 35, 1.6f), m.ink());
        c.fill(Shapes.stroke(1.3f, Path.from(56, 40).quad(60, 43, 64, 40).points()), m.ink());
        c.fill(Shapes.stroke(2.4f, Path.from(50, 72).line(70, 72).points()), m.fitting());
        c.fill(Shapes.circle(60, 62, 1.8f), m.fitting());
    }

    /** A toy car: a cabin with two windows, a body, two wheels with hubs, and a headlight. */
    static void car(Canvas c, ItemKit.Material m) {
        Color body = m.body();
        c.fill(Shapes.polygon(Path.from(40, 64).line(46, 48).line(74, 48).line(82, 64).points()), body);
        c.fill(Shapes.roundRect(24, 62, 96, 84, 6), body);
        c.fill(Shapes.polygon(Path.from(46, 62).line(50, 52).line(58, 52).line(58, 62).points()), m.ink());
        c.fill(Shapes.polygon(Path.from(62, 62).line(62, 52).line(71, 52).line(76, 62).points()), m.ink());
        for (float x : new float[] {42, 80}) {
            c.fill(Shapes.circle(x, 86, 9), Palette.SCENE_INK);
            c.fill(Shapes.circle(x, 86, 3.5f), m.fitting());
        }
        c.fill(Shapes.circle(92, 70, 2.5f), m.fitting());
    }

    /** A gramophone: a wooden case with its turntable and arm, and a horn flaring up from it. */
    static void horn(Canvas c, ItemKit.Material m) {
        Color body = m.body();
        Color base = m == ItemKit.Material.WOOD ? Palette.SCENE_DARK : Palette.SCENE_WOOD;
        c.fill(Shapes.roundRect(28, 70, 80, 95, 4), base);
        c.fill(Shapes.ellipse(52, 70, 20, 3.5f), Palette.SCENE_INK);
        c.fill(Shapes.polygon(Path.from(57, 66).line(67, 66).line(96, 42).line(74, 20).points()), body);
        c.fill(Shapes.circle(84, 32, 15), body);
        c.fill(Shapes.circle(84, 32, 10), m.ink());
        c.fill(Shapes.stroke(2.4f, Path.from(66, 70).line(66, 76).points()), m.fitting());
    }

    /** A fountain pen, slanting up to the right: a barrel, a nib, a band and a clip. */
    static void pen(Canvas c, ItemKit.Material m) {
        c.fill(Shapes.polygon(Path.from(47.2f, 84.4f).line(40.8f, 79.6f).line(35.5f, 93.1f).points()), m.fitting());
        c.fill(Shapes.stroke(11, Path.from(44, 82).line(82, 32).points()), m.body());
        c.fill(Shapes.stroke(1.2f, Path.from(40.8f, 87).line(37.5f, 91.5f).points()), Palette.SCENE_INK);
        c.fill(Shapes.stroke(3, Path.from(50.7f, 63.3f).line(60.1f, 70.7f).points()), m.fitting());
        c.fill(Shapes.stroke(2.2f, Path.from(70, 54.4f).line(79.5f, 41.9f).points()), m.fitting());
    }
}
