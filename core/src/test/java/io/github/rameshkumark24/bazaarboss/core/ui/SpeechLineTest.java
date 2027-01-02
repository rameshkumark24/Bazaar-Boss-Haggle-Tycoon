package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import java.io.File;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A customer's words on paper (DESIGN §2.7, component 6; Phase 30h): it takes no room, and isn't there without them. */
class SpeechLineTest {

    private static final int WIDTH = 200;

    @TempDir
    File folder;

    private FakeGl gl;
    private Styles styles;

    @BeforeEach
    void aPhone() throws IOException {
        gl = new FakeGl();
        styles = FakeGl.styles(folder);
    }

    @AfterEach
    void putBack() {
        gl.close();
    }

    /** So no line breaks elsewhere, and nothing round it moves: a haggle fits wherever it fitted before. */
    @Test
    void onPaper_itsAsWideAndAsHighAsWithout() {
        SpeechLine plain = said(new SpeechLine(styles));
        SpeechLine paper = said(new SpeechLine(styles).onPaper(48, false));
        assertTrue(plain.getPrefHeight() > 40, "it wraps");
        assertEquals(plain.getPrefHeight(), paper.getPrefHeight());
        Cell<?> words = paper.getCells().first();
        assertEquals(WIDTH, words.getActorWidth());
        assertEquals(0, words.getActorX());
    }

    @Test
    void thePaperIsThere_onlyWhileSomethingIsSaid() {
        int plain = drawn(said(new SpeechLine(styles)));
        SpeechLine line = new SpeechLine(styles).onPaper(48, false);
        line.say(null, "");
        assertEquals(0, drawn(line), "nobody has said anything: no paper, and no quotes");
        assertEquals(plain + 2, drawn(said(line)), "the paper, and its tail");
        line.onPaper(SpeechLine.NO_TAIL, false);
        assertEquals(plain + 1, drawn(said(line)), "no tail at what isn't a face");
    }

    /** What has to be in sight while it's read: the middle starts further down for it (HaggleMiddle.startFor). */
    @Test
    void itSaysHowFarThePaperGoesUnderTheWords() {
        assertEquals(0, new SpeechLine(styles).paperUnder());
        assertEquals(Space.S8, new SpeechLine(styles).onPaper(48, false).paperUnder());
        assertEquals(Space.S4, new SpeechLine(styles).onPaper(28, true).paperUnder(), "less, where there's less room");
    }

    private SpeechLine said(SpeechLine line) {
        line.say("reason_opening.m", "xxxx xxxx xxxx xxxx xxxx xxxx xxxx xxxx xxxx xxxx");
        line.setWidth(WIDTH);
        line.validate();
        line.setHeight(line.getPrefHeight());
        line.invalidate();
        line.validate();
        return line;
    }

    private static int drawn(SpeechLine line) {
        int[] count = {0};
        line.draw(FakeGl.batch(() -> count[0]++), 1);
        return count[0];
    }
}
