package io.github.rameshkumark24.bazaarboss.core.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.Saves;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * A first-time hint is read whole, with no scroll, at XL text on a 316 dp phone, in every voice (K38; F13 AC3;
 * Phase 27): a hint has the room between the top bar and the panel, and one that's a few words too long ends under
 * the panel. The real screens are laid out in the real faces. The goal's hint isn't here: it's on the deal's card,
 * which scrolls and shows that it does (K33).
 */
class HintsFitTest {

    private static final int WIDTH = 316;
    /** The owner's phone at its largest display size, less Android's bars, 24 dp above and 48 below. */
    private static final int HEIGHT = 703 - 24 - 48;

    @TempDir
    File folder;

    private WholeApp app;

    @BeforeEach
    void largeText() {
        app = new WholeApp(folder, TextSize.XL);
    }

    @AfterEach
    void afterwards() {
        app.close();
        Content.useVoice(Voice.ENGLISH);
    }

    @Test
    void everyHint_endsAboveThePanel() {
        List<String> cut = new ArrayList<>();
        for (String hintId : Saves.HINTS) {
            if (hintId.equals(LineId.HINT_GOAL)) {
                continue;
            }
            app.holding(Saves.onlyHint(hintId)).launch();
            for (Voice voice : Voice.values()) {
                app.settings().changeVoice(voice);
                app.rebuild();
                app.size(WIDTH, HEIGHT);
                float hidden = hiddenBelow(hintId);
                if (hidden > 0) {
                    cut.add(hintId + " in " + voice.id() + ": " + Math.round(hidden) + " dp under the panel");
                }
            }
        }
        assertEquals(Collections.<String>emptyList(), cut);
    }

    /** How much of the hint's words the panel hides, in dp, with the middle at its top. */
    private float hiddenBelow(String hintId) {
        DfLabel hint = null;
        for (DfLabel label : app.voicedLabels()) {
            if (hintId.equals(label.lineId())) {
                hint = label;
            }
        }
        assertNotNull(hint, hintId + " shows on " + app.top() + ", which has " + app.voicedLines());
        ScrollPane middle = hint.firstAscendant(ScrollPane.class);
        return -hint.localToAscendantCoordinates(middle, new Vector2()).y;
    }
}
