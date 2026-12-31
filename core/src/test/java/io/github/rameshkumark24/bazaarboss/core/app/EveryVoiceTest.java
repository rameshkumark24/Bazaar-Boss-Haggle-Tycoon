package io.github.rameshkumark24.bazaarboss.core.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenRouter.Kind;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.Saves;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * F13 on screen (Phase 27): wherever a character or the game speaks in the player's voice, the words are that voice's
 * own. English never stands in for a line the voice lacks, which {@link Strings} would do without a sign.
 */
class EveryVoiceTest {

    @TempDir
    File folder;
    @TempDir
    File other;

    private WholeApp app;
    /** The lines seen in this voice, so an empty walk can't pass. */
    private final TreeSet<String> seen = new TreeSet<>();

    @AfterEach
    void afterwards() {
        app.close();
        Content.useVoice(Voice.ENGLISH);
    }

    @Test
    void everyVoicedLineOnScreen_isTheChosenVoicesOwn() {
        app = new WholeApp(folder);
        List<byte[]> saves = Saves.withLines(other);
        for (Voice voice : new Voice[] {Voice.TANGLISH, Voice.HINGLISH}) {
            seen.clear();
            for (byte[] save : saves) {
                app.holding(save).launch();
                app.settings().changeVoice(voice);
                app.rebuild();
                app.size(411, 850);
                check(voice);
                if (app.top() == Kind.HAGGLE && !app.cardUp()) {
                    app.flows().haggle.offer(null);
                    app.settle();
                    app.size(411, 850);
                    check(voice);
                }
                if (!app.cardUp() && app.words().contains(Strings.text(UiLine.PERIYAPPA_CAN_HELP))) {
                    app.tap(Strings.text(UiLine.PERIYAPPA_CAN_HELP));
                    check(voice);
                }
            }
            assertTrue(seen.size() > 25, voice + ": the walk saw " + seen);
        }
    }

    private void check(Voice voice) {
        Map<String, String> own = Content.table(voice);
        Map<String, String> english = Content.table(Voice.ENGLISH);
        for (Map.Entry<String, String> shown : app.voicedLines().entrySet()) {
            String id = shown.getKey();
            assertTrue(own.containsKey(id), id + " has no " + voice.id() + ", so English showed: " + shown.getValue());
            assertTrue(!own.get(id).equals(english.get(id)), id + " reads the same in " + voice.id() + " as in English");
            // The words around what the game fills in.
            for (String part : own.get(id).split("\\{[a-z]+}")) {
                assertTrue(shown.getValue().contains(part), id + " in " + voice.id() + " shows " + shown.getValue());
            }
            seen.add(id);
        }
        assertEquals(voice, Strings.voice());
    }
}
