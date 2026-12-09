package io.github.rameshkumark24.bazaarboss.devtools;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.app.DevContext;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.content.LongestFills;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import java.util.Map;

/**
 * The text test (BUILD-PLAN Phase 8): every line the build holds, in English, Tanglish and Hinglish, as the
 * game's font draws them, wrapped as a screen wraps them, with each placeholder at its longest (CL-2). It
 * reads all three tables, which the game itself never does (TRD §12). A line that's English in every voice
 * says so; a character's line missing from a voice, which only a debug build allows, says that too.
 */
final class TextTestScreen extends DevScreen {

    TextTestScreen(DevContext game) {
        super(game, "Text test");
        Map<String, String> english = table(Voice.ENGLISH);
        Map<String, String> tanglish = table(Voice.TANGLISH);
        Map<String, String> hinglish = table(Voice.HINGLISH);
        // The validator's fills, made the same way from the same tables (TRD TD-39).
        LongestFills fills = LongestFills.of(english, tanglish, hinglish);

        body.add(wrapped("Every line in English, Tanglish and Hinglish, with {price} at " + LongestFills.PRICE
                + " and {item} at its longest name, " + fills.item() + ".", Type.CAPTION, Palette.TEXT_MUTED))
                .colspan(2).growX().left().row();
        for (Map.Entry<String, String> line : english.entrySet()) {
            String id = line.getKey();
            boolean voiced = tanglish.containsKey(id) || hinglish.containsKey(id);
            body.add(wrapped(voiced ? id : id + " (English in every voice)", Type.CAPTION, Palette.TEXT_MUTED))
                    .colspan(2).growX().left().padTop(Space.S16).row();
            add(body, Voice.ENGLISH, fills.fill(line.getValue()));
            if (voiced) {
                add(body, Voice.TANGLISH, tanglish.containsKey(id) ? fills.fill(tanglish.get(id)) : null);
                add(body, Voice.HINGLISH, hinglish.containsKey(id) ? fills.fill(hinglish.get(id)) : null);
            }
        }
    }

    /** A voice's line, after the voice's name in sentence case (DESIGN §1: no caps labels); null if it lacks one. */
    private void add(Table lines, Voice voice, String text) {
        lines.add(new DfLabel(styles, DevText.name(voice), Type.CAPTION, Palette.TEXT_MUTED)).left().top()
                .padTop(Space.S4).padRight(Space.S12);
        if (text == null) {
            lines.add(wrapped("Missing: the game shows the English.", Type.BODY, Palette.TEXT_MUTED)).growX().left()
                    .padTop(Space.S4).row();
        } else {
            lines.add(wrapped(text, Type.BODY, Palette.TEXT)).growX().left().padTop(Space.S4).row();
        }
    }

    private static Map<String, String> table(Voice voice) {
        return ContentPackReader.readBuiltStrings(Gdx.files.internal("strings/" + voice.id() + ".json").readString("UTF-8"));
    }
}
