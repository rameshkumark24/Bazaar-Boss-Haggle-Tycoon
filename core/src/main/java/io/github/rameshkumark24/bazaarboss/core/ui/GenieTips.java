package io.github.rameshkumark24.bazaarboss.core.ui;

import java.util.List;

import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.game.GenieSays;

/**
 * "Deepu's tips" (PRD F22; Phase 30d): the card a tap on the genie opens, at the haggle and at the stall. What it says
 * now comes first, whole, for a screen with no room for its bubble; then what the first-time hints say, to read again at
 * any time; then where it's turned off.
 */
public final class GenieTips {

    private GenieTips() {
    }

    /** @param onClose Close's, and back's (APP-FLOW §1.7) */
    public static ModalCard card(Styles styles, GenieSays says, List<String> tipIds, Runnable onClose) {
        ModalCard card = new ModalCard(styles, Strings.text(UiLine.GENIE_TIPS));
        card.content(new GenieRow(styles, says));
        for (String id : tipIds) {
            card.voiced(id, Strings.text(id), Palette.TEXT);
        }
        card.line(Strings.text(UiLine.GENIE_OFF_IN_SETTINGS), Type.CAPTION, Palette.TEXT_MUTED);
        return card.action(GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(UiLine.CLOSE)).onTap(onClose))
                .onBack(onClose).done();
    }
}
