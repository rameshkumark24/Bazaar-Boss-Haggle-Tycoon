package io.github.rameshkumark24.bazaarboss.core.haggle;

import io.github.rameshkumark24.bazaarboss.core.app.ModalQueue;
import io.github.rameshkumark24.bazaarboss.core.share.ShareCards;
import io.github.rameshkumark24.bazaarboss.core.share.Sharing;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;

/**
 * The card a haggle ends in, a deal's or a Lesson's (F2 AC5, AC8), and its two buttons: Continue, and after a sale at a
 * profit, Share deal (F12). Out of {@link HaggleScreen} since Phase 21, as its Pause card is ({@link PauseCard}).
 */
final class ResultCard {

    private final Styles styles;
    private final HaggleFlow flow;
    private final ModalQueue modals;
    private final Sharing sharing;
    /** Continue, while the card is up; null otherwise. */
    private GameButton next;
    /** Share deal, on a card that has it; null otherwise. */
    private GameButton share;

    ResultCard(Styles styles, HaggleFlow flow, ModalQueue modals, Sharing sharing) {
        this.styles = styles;
        this.flow = flow;
        this.modals = modals;
        this.sharing = sharing;
    }

    /** Opens it on this result, in place of any card that's up. */
    void show(HaggleStep step) {
        ModalCard card = step.deal() != null
                ? Cards.deal(styles, step, () -> flow.next(next), () -> share(step))
                : Cards.lesson(styles, step, () -> flow.next(next));
        next = ModalCard.actionOf(card);
        share = (GameButton) card.findActor(Cards.SHARE);
        modals.show(card);
    }

    /** The next haggle shows: the card goes. */
    void close() {
        if (next != null) {
            gone();
            modals.hide();
        }
    }

    /** It went without its Continue: another screen covered this one, and took the cards. */
    void gone() {
        next = null;
        share = null;
    }

    /** While a commit runs, both buttons rest. */
    void busy(boolean busy, Object tapped) {
        rest(next, share, busy, tapped);
    }

    /**
     * Share deal (F12): both buttons rest while the card is drawn, then the share sheet opens. If it couldn't be
     * shared, a card says so over the result, whose card is back once that one is closed: nothing else changed.
     */
    private void share(HaggleStep step) {
        DealResult deal = step.deal();
        GameButton itsNext = next;
        GameButton itsShare = share;
        boolean started = sharing.deal(deal, styles.genie != null, () -> rest(itsNext, itsShare, false, null), () -> {
            if (next == itsNext) {
                gone();
                modals.show(ShareCards.failed(styles, UiLine.SHARE_FAILED_DEAL, () -> show(step)));
            }
        });
        if (started) {
            rest(itsNext, itsShare, true, null);
        }
    }

    private static void rest(GameButton next, GameButton share, boolean busy, Object tapped) {
        if (next != null) {
            next.setBusy(busy, next == tapped);
        }
        if (share != null) {
            share.setBusy(busy, false);
        }
    }
}
