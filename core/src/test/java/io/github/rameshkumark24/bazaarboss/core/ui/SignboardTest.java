package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The shop's sign (DESIGN §2.7, component 18; Phase 30g): whole on any phone, and on the shared card. */
class SignboardTest {

    private FakeGl gl;

    @BeforeEach
    void setUp() {
        gl = new FakeGl();
        Content.useVoice(Voice.ENGLISH);
    }

    @AfterEach
    void tearDown() {
        gl.close();
    }

    @Test
    void everythingOnItStaysInsideIt_onAnyPhoneAndOnTheCard() {
        for (TextSize size : TextSize.values()) {
            Styles styles = FakeGl.realStyles(size);
            for (float width : new float[] {480, 411, 360, 316, 208}) {
                Signboard sign = hungIn(styles, width);
                assertEquals(width, sign.getWidth(), 0.01f);
                for (Actor thing : sign.getChildren()) {
                    String which = thing.getClass().getSimpleName() + " at " + width + " dp, " + size;
                    assertTrue(thing.getX() >= 0 && thing.getX() + thing.getWidth() <= width, which);
                    assertTrue(thing.getY() >= -0.01f && thing.getY() + thing.getHeight() <= sign.getHeight() + 0.01f,
                            which);
                }
            }
        }
    }

    @Test
    void narrowerThanItsLettersNeed_allOfItIsThatMuchSmaller() {
        Styles styles = FakeGl.realStyles(TextSize.M);
        Signboard full = hungIn(styles, 480);
        assertEquals(Signboard.HEIGHT, full.getHeight(), 0.01f);
        Signboard card = hungIn(styles, 208);
        assertEquals(Signboard.HEIGHT * 208 / card.getPrefWidth(), card.getHeight(), 1, "to a table's whole dp");
        assertTrue(card.getHeight() < full.getHeight());
    }

    /** It says whose shop it is: a tap on it is a tap on the scene. */
    @Test
    void itTakesNoTap() {
        assertEquals(Touchable.disabled, hungIn(FakeGl.realStyles(TextSize.M), 360).getTouchable());
    }

    private static Signboard hungIn(Styles styles, float width) {
        Signboard sign = new Signboard(styles);
        Table place = new Table().top();
        place.add(sign).growX();
        place.setSize(width, 400);
        place.validate();
        return sign;
    }
}
