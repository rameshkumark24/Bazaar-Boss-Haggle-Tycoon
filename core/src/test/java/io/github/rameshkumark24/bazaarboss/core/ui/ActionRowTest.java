package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** A row of buttons keeps its line when it's a hair too wide, and breaks it when it's more (DESIGN §2.7). */
class ActionRowTest {

    private FakeGl gl;
    private Styles styles;

    @BeforeEach
    void setUp() {
        gl = new FakeGl();
        styles = FakeGl.realStyles(TextSize.XL);
    }

    @AfterEach
    void tearDown() {
        gl.close();
    }

    /** Found by looking at it: this row had fitted by less than a dp, and a font baked at another size broke it. */
    @Test
    void aDealCardsTwoButtons_standSideBySide_atXlOnASmallPhone() {
        float card = 316 - 2 * Space.SIDE - 2 * Space.S16;
        ActionRow row = row(card, secondary("Share deal"), primary("Continue"));
        assertOneLine(row);
    }

    @Test
    void aRowSlightlyTooWide_keepsItsLine_eachButtonGivingAnEqualPartOfWhatItCan() {
        GameButton share = secondary("Share deal");
        GameButton go = primary("Continue");
        float wanted = share.getPrefWidth() + Space.GAP + go.getPrefWidth();
        ActionRow row = row(wanted - 6, share, go);
        assertOneLine(row);
        assertEquals(share.getPrefWidth() - 3, share.getWidth(), 0.01f);
        assertEquals(go.getPrefWidth() - 3, go.getWidth(), 0.01f);
        assertEquals(0, share.getX(), 0.01f);
        assertEquals(Space.GAP, go.getX() - share.getWidth(), 0.01f, "two targets stay 8 dp apart");
    }

    @Test
    void aRowWithRoom_isAsItWas() {
        GameButton share = secondary("Share deal");
        ActionRow row = row(600, share, primary("Continue"));
        assertOneLine(row);
        assertEquals(share.getPrefWidth(), share.getWidth(), 0.01f);
    }

    @Test
    void oneMuchTooWide_stacks_thePrimaryAtTheBottom() {
        GameButton share = secondary("Share deal");
        GameButton go = primary("Continue");
        float least = share.getPrefWidth() + Space.GAP + go.getPrefWidth() - 2 * 2 * (Space.S16 - Space.S12);
        ActionRow row = row(least - 1, share, go);
        assertEquals(least - 1, go.getWidth(), 0.01f);
        assertTrue(go.getY() + go.getHeight() + Space.GAP <= share.getY() + 0.01f);
    }

    /** "On display" beside the godown's button: words have no padding to give. */
    @Test
    void aHeadingInARow_givesNothing_andNeitherDoesATapTargetUnder48Dp() {
        DfLabel heading = new DfLabel(styles, "On display", Type.LABEL, Palette.TEXT);
        GameButton godown = secondary("Godown: 1 of 60");
        ActionRow row = row(heading.getPrefWidth() + Space.GAP + godown.getPrefWidth() - 4, heading, godown);
        assertOneLine(row);
        assertEquals(heading.getPrefWidth(), heading.getWidth(), 0.01f);

        GameButton small = secondary("1");
        GameButton go = primary("Continue");
        row(small.getPrefWidth() + Space.GAP + go.getPrefWidth() - 4, small, go);
        assertTrue(small.getWidth() >= Space.S48, small.getWidth() + " dp to tap");
    }

    private static void assertOneLine(ActionRow row) {
        Actor last = null;
        for (Actor child : row.getChildren()) {
            assertTrue(child.getX() >= -0.01f && child.getX() + child.getWidth() <= row.getWidth() + 0.01f);
            assertEquals(row.getHeight() / 2, child.getY() + child.getHeight() / 2, 0.01f, "on one line");
            assertTrue(last == null || last.getX() + last.getWidth() + Space.GAP <= child.getX() + 0.01f);
            last = child;
        }
    }

    private GameButton secondary(String words) {
        return GameButton.labelled(styles, GameButton.Kind.SECONDARY, words);
    }

    private GameButton primary(String words) {
        return GameButton.labelled(styles, GameButton.Kind.PRIMARY, words);
    }

    private static ActionRow row(float width, Actor... children) {
        ActionRow row = new ActionRow(true);
        for (Actor child : children) {
            row.button(child);
        }
        Table panel = new Table().top();
        panel.setRound(false);
        panel.add(row).growX();
        panel.setSize(width, 400);
        panel.validate();
        return row;
    }
}
