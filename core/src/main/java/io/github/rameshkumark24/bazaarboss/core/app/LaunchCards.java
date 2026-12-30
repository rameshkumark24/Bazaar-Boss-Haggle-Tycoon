package io.github.rameshkumark24.bazaarboss.core.app;

import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * The launch cards (APP-FLOW §1.3; PRD §6): a title, one line, and Continue, which back takes too. Each says
 * what happened to the save; none asks anything. When no copy could be read, Report a problem is there too, opening at
 * lost progress (F19; Phase 25).
 */
final class LaunchCards {

    private LaunchCards() {
    }

    /**
     * @param time the restored backup's last write, as "14 Dec 2026, 9:40 pm"
     * @param date the last day played, as "14 Dec 2026"
     * @param report the card is done, and a report of lost progress opens
     */
    static ModalCard of(Styles styles, LaunchRouter.Card card, String time, String date, Runnable done,
            Runnable report) {
        ModalCard modal;
        switch (card) {
            case RESTORED_BACKUP:
                modal = new ModalCard(styles, Strings.text(UiLine.RESTORED_TITLE))
                        .line(Strings.fill(Strings.text(UiLine.RESTORED), "time", time), Type.BODY, Palette.TEXT);
                break;
            case UNREADABLE:
                modal = new ModalCard(styles, Strings.text(UiLine.UNREADABLE_TITLE))
                        .line(Strings.text(UiLine.UNREADABLE), Type.BODY, Palette.TEXT)
                        .action(GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(UiLine.REPORT))
                                .onTap(report));
                break;
            case WELCOME_BACK:
                modal = new ModalCard(styles, Strings.text(UiLine.WELCOME_BACK_TITLE))
                        .line(Strings.fill(Strings.text(UiLine.WELCOME_BACK), "date", date), Type.BODY, Palette.TEXT);
                break;
            default:
                throw new IllegalArgumentException("no launch card for " + card);
        }
        return modal.action(GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(UiLine.CONTINUE))
                .onTap(done)).onBack(done).done();
    }
}
