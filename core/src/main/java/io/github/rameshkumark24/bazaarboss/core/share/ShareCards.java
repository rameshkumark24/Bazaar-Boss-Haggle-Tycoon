package io.github.rameshkumark24.bazaarboss.core.share;

import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/** Sharing's two cards: the stats before they're sent, and what's said when a share fails (PRD F12, F18; Phase 21). */
public final class ShareCards {

    private ShareCards() {
    }

    /**
     * Share my stats' preview (F18 AC1): every word that would be sent, then Share, the one primary. Close is back's
     * choice (APP-FLOW §1.7).
     */
    public static ModalCard preview(Styles styles, String stats, Runnable onShare, Runnable onClose) {
        return new ModalCard(styles, Strings.text(UiLine.SHARE_STATS))
                .line(stats, Type.BODY, Palette.TEXT)
                .action(GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(UiLine.CLOSE)).onTap(onClose))
                .action(GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(UiLine.SHARE)).onTap(onShare))
                .onBack(onClose).done();
    }

    /**
     * "Couldn't share": nothing was sent, and why it might be. Close goes back to where the share was tapped.
     *
     * @param bodyId the line for what was being shared
     */
    public static ModalCard failed(Styles styles, String bodyId, Runnable onClose) {
        return new ModalCard(styles, Strings.text(UiLine.SHARE_FAILED_TITLE))
                .line(Strings.text(bodyId), Type.BODY, Palette.TEXT)
                .action(GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(UiLine.CLOSE)).onTap(onClose))
                .onBack(onClose).done();
    }
}
