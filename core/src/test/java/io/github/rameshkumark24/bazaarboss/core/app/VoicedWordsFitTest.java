package io.github.rameshkumark24.bazaarboss.core.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenRouter.Kind;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.Saves;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * No word of a voiced line is wider than its place at XL text on a 316 dp phone, in any voice (DESIGN §6; F13 AC2; K43;
 * Phase 27): it would break in half. The places are measured, not written down: the real screens are laid out in the
 * real faces, and each family of lines is held to the narrowest place it shows in. Speech has its own test
 * (SpeechFitsTest).
 */
class VoicedWordsFitTest {

    /** The owner's phone at its largest display size (Phase 23a). */
    private static final int WIDTH = 316;
    private static final int HEIGHT = 703;

    @TempDir
    File folder;
    @TempDir
    File other;

    private WholeApp app;
    /** For each type and family of lines, such as BODY and "hint", the narrowest place it has shown in. */
    private final Map<Type, Map<String, Float>> narrowest = new EnumMap<>(Type.class);

    @BeforeEach
    void aSmallPhone_withLargeText() {
        app = new WholeApp(folder, TextSize.XL);
        for (byte[] save : Saves.withLines(other)) {
            app.holding(save).launch();
            app.settings().changeVoice(Voice.TANGLISH);
            app.rebuild();
            measure();
            if (app.top() == Kind.HAGGLE && !app.cardUp()) {
                app.flows().haggle.offer(null);
                app.settle();
                measure();
            }
            if (!app.cardUp() && app.words().contains(Strings.text(UiLine.PERIYAPPA_CAN_HELP))) {
                app.tap(Strings.text(UiLine.PERIYAPPA_CAN_HELP));
                measure();
            }
        }
    }

    @AfterEach
    void afterwards() {
        app.close();
        Content.useVoice(Voice.ENGLISH);
    }

    private void measure() {
        app.size(WIDTH, HEIGHT);
        for (DfLabel label : app.voicedLabels()) {
            // One that doesn't wrap, the mood's one word, is as wide as its words: it can't break.
            boolean wraps = label.getPrefWidth() == 0;
            if (wraps && label.getType() != Type.DISPLAY && label.getWidth() > 0) {
                narrowest.computeIfAbsent(label.getType(), type -> new TreeMap<>())
                        .merge(family(label.lineId()), label.getWidth(), Math::min);
            }
        }
    }

    @Test
    void noWordOfAVoicedLine_isWiderThanItsPlace() {
        TreeSet<String> measured = new TreeSet<>();
        for (Map<String, Float> places : narrowest.values()) {
            measured.addAll(places.keySet());
        }
        assertTrue(measured.containsAll(Arrays.asList("dealer", "evening", "farewell", "hint", "lesson", "periyappa",
                "reason", "reputation", "special", "teaser", "verdict", "welcome")),
                "the places this walk has measured: " + narrowest);
        List<String> broken = new ArrayList<>();
        for (Voice voice : Voice.values()) {
            for (Map.Entry<Type, Map<String, Float>> places : narrowest.entrySet()) {
                tooWide(voice, places.getKey(), places.getValue(), broken);
            }
        }
        assertEquals(Collections.<String>emptyList(), broken);
    }

    private void tooWide(Voice voice, Type type, Map<String, Float> places, List<String> broken) {
        Set<String> speech = speech();
        for (Map.Entry<String, String> line : Content.table(voice).entrySet()) {
            Float place = places.get(family(line.getKey()));
            if (place == null || speech.contains(line.getKey().replaceFirst("\\.[mf]$", ""))) {
                continue;
            }
            String words = line.getValue().replace("{price}", "₹99,999").replace("{n}", "−99");
            float widest = new DfLabel(app.styles(), words, type, Palette.TEXT).widestWord();
            if (widest > place) {
                broken.add(line.getKey() + " in " + voice.id() + ", " + Math.round(widest) + " dp in "
                        + Math.round(place) + ": " + line.getValue());
            }
        }
    }

    /** What a customer says is drawn large, in its own typeface, across the screen. */
    private static Set<String> speech() {
        Set<String> ids = new HashSet<>();
        for (PersonalityDef personality : Content.pack().personalities()) {
            for (Map.Entry<String, List<String>> moment : personality.lineSets().entrySet()) {
                if (moment.getKey().startsWith("reason_")) {
                    ids.addAll(moment.getValue());
                }
            }
        }
        return ids;
    }

    private static String family(String lineId) {
        return lineId.substring(0, lineId.indexOf('_'));
    }
}
