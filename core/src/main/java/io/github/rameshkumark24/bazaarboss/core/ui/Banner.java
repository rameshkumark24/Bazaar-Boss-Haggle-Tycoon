package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Radius;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.game.GenieSays;

/**
 * DESIGN §2.7's banner, under the top bar: surface-tonal, radius 8, 12 padding, an icon (error or info), a body
 * message and at most one text-button action. An error banner stays until its problem is fixed; an info banner
 * leaves after 4 s; a hint stays until its "Got it" (Phase 12a), and Deepu says it, over that button (Phase 30d).
 */
public final class Banner extends Table {

    public enum Kind {
        ERROR,
        INFO,
        /** A first-time hint: Deepu shows it, or the info icon with the genie off, until its "Got it" (PRD F1, F22). */
        HINT
    }

    private final Styles styles;
    private final Kind kind;
    private final DfLabel words;
    /** The genie, and a hint's "Got it" under it: the words keep the rest of the width. Null on any other banner. */
    private final Table side;

    public Banner(Styles styles, Kind kind, CharSequence message) {
        this.styles = styles;
        this.kind = kind;
        setBackground(styles.drawables.rounded(Radius.R8, Palette.SURFACE_TONAL));
        pad(Space.S12);
        boolean genie = kind == Kind.HINT && styles.genie != null;
        if (!genie) {
            char mark = kind == Kind.ERROR ? Icons.ERROR : Icons.INFO;
            add(new DfLabel(styles, String.valueOf(mark), Type.ICON, Palette.TEXT)).top().padRight(Space.GAP);
        }
        words = new DfLabel(styles, message, Type.BODY, Palette.TEXT);
        words.setWrap(true, Align.left);
        add(words).growX().left();
        side = genie ? new Table() : null;
        if (genie) {
            side.add(new Genie(styles, Genie.SIZE).show(GenieSays.Mood.HELLO)).row();
            add(side).padLeft(Space.GAP);
        }
        if (kind == Kind.INFO) {
            addAction(Actions.sequence(Actions.delay(Motion.INFO_BANNER),
                    Actions.fadeOut(styles.motion.fade(Motion.CARD_OUT), Motion.OUT), Actions.removeActor()));
        }
    }

    /** Its message is this line, one the voices say: a long press on it reports it (F19 AC4). */
    public Banner voiced(String lineId) {
        words.voiced(lineId);
        return this;
    }

    /** Its one action, as a text button at the end. */
    public Banner action(CharSequence label, Runnable onTap) {
        GameButton button = GameButton.labelled(styles, GameButton.Kind.TEXT, label).onTap(onTap);
        if (side != null) {
            side.add(button);
        } else {
            add(button).padLeft(Space.GAP);
        }
        return this;
    }

    public Kind kind() {
        return kind;
    }
}
