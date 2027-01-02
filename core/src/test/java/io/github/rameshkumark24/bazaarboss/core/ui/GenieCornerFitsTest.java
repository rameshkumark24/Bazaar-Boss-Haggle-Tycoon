package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.testing.PlainDeal;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.game.GenieMoment;
import io.github.rameshkumark24.bazaarboss.logic.game.GenieSays;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * In a haggle the genie's words have only the corner beside the player's price, and a line that doesn't fit isn't shown
 * (BUILD-PLAN K55). On the commonest phone, 360 dp wide at M text, each one must, above all its warning about a price
 * that loses (F22 AC3): every line, in every voice, beside a price of four digits, in the ordinary layout and in the
 * short screen's, which a notch and three navigation buttons are enough to bring.
 */
class GenieCornerFitsTest {

    private static final int COMMONEST = 360;
    /** The dearest item is ₹6,000. */
    private static final long DEAR = 8_880;
    private static final long CHEAP = 880;

    private FakeGl gl;

    @BeforeEach
    void setUp() {
        gl = new FakeGl();
    }

    @AfterEach
    void tearDown() {
        gl.close();
        Content.useVoice(Voice.ENGLISH);
    }

    @Test
    void everythingItSaysInAHaggle_fitsBesideThePrice() {
        assertEquals(Collections.<String>emptyList(), leftOut(TextSize.M, false, DEAR));
    }

    @Test
    void onAShortScreenToo() {
        assertEquals(Collections.<String>emptyList(), leftOut(TextSize.M, true, DEAR));
    }

    /** With larger text some of its chatter has no room there; the warning has, until a price has four digits (K55). */
    @Test
    void theWarningAboutALosingPrice_fitsAtLToo() {
        List<String> left = leftOut(TextSize.L, true, CHEAP);
        left.removeIf(line -> !line.contains("_market") && !line.contains("_lowball"));
        assertEquals(Collections.<String>emptyList(), left);
    }

    private static List<String> leftOut(TextSize size, boolean tight, long price) {
        Styles styles = FakeGl.realStyles(size);
        List<String> left = new ArrayList<>();
        for (Voice voice : Voice.values()) {
            Content.useVoice(voice);
            for (int i = GenieMoment.NO_ROOM.ordinal(); i <= GenieMoment.GOING_ON.ordinal(); i++) {
                GenieMoment moment = GenieMoment.values()[i];
                for (int turn = 0; turn < moment.lines(); turn++) {
                    GenieSays says = moment.say(turn);
                    if (!fits(styles, says, tight, price)) {
                        left.add(says.lineId() + " in " + voice.id());
                    }
                }
            }
        }
        return left;
    }

    private static boolean fits(Styles styles, GenieSays says, boolean tight, long price) {
        GenieCorner corner = new GenieCorner(styles, null);
        OfferSlider slider = new OfferSlider(styles, corner);
        slider.setRange(OfferRange.of(price / 2, 2 * price, BazaarSteps.of(0, 10)), price, new PlainDeal(true, price));
        slider.setTight(tight);
        slider.setSpokenBeside(true);
        corner.show(says);
        Table panel = new Table();
        panel.add(slider).growX();
        panel.setSize(COMMONEST - 2 * Space.PANEL, 300);
        panel.validate();
        return corner.saysItsWords();
    }
}
