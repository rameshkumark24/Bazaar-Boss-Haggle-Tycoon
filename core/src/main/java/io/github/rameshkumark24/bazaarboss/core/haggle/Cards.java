package io.github.rameshkumark24.bazaarboss.core.haggle;

import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;

/**
 * The haggle's cards: the deal result (F2 AC5), the Lesson after a walk-away (F2 AC8) and Pause. Each card's
 * one action is also what back does (APP-FLOW §1.7). A result card returns after a restart until it's
 * dismissed (LC-3): the game owes it.
 */
final class Cards {

    /** The name of each card's action button, so the screen can show it busy while its commit runs. */
    static final String ACTION = "action";

    private Cards() {
    }

    /**
     * What the deal cost and the verdict: the price they'd have gone to. Buying, a cost has no profit yet;
     * reputation comes in a later phase (decision E).
     */
    static ModalCard deal(Styles styles, DealResult deal, Runnable onContinue) {
        String paid = Strings.fill(Strings.price(Strings.YOU_PAID, deal.price()), "item",
                Strings.text(deal.itemLineId()));
        ModalCard card = new ModalCard(styles, Strings.text(Strings.DEAL_DONE))
                .line(paid, Type.BODY, Palette.TEXT)
                .line(Strings.price(deal.verdictLineId(), deal.verdictPrice()), Type.BODY, Palette.TEXT_MUTED)
                .line(Strings.text(Strings.GAME_MONEY), Type.CAPTION, Palette.TEXT_MUTED);
        return finish(styles, card, Strings.CONTINUE, onContinue);
    }

    /**
     * No deal: the Lesson says what went wrong, never the walk-away price (F2 AC8; DR7). The result hands over
     * the customer's own row of the lesson.
     */
    static ModalCard lesson(Styles styles, String lessonLineId, Runnable onContinue) {
        ModalCard card = new ModalCard(styles, Strings.text(Strings.NO_DEAL))
                .line(Strings.text(lessonLineId), Type.BODY, Palette.TEXT);
        return finish(styles, card, Strings.CONTINUE, onContinue);
    }

    /** Pause, from its button, back or a lost focus: Resume. Settings joins it in Phase 7. */
    static ModalCard pause(Styles styles, HaggleView haggle, boolean saved, Runnable onResume) {
        ModalCard card = new ModalCard(styles, Strings.text(Strings.PAUSED))
                .line(Strings.text(haggle.aboutCustomer(pauseBodyId(saved))), Type.BODY, Palette.TEXT);
        return finish(styles, card, Strings.RESUME, onResume);
    }

    /** The Pause card's line: it says the haggle is saved only when it is (F15 AC4). */
    static String pauseBodyId(boolean saved) {
        return saved ? Strings.PAUSED_BODY : Strings.PAUSED_UNSAVED_BODY;
    }

    private static ModalCard finish(Styles styles, ModalCard card, String actionId, Runnable action) {
        GameButton button = GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(actionId))
                .onTap(action);
        button.setName(ACTION);
        return card.action(button).onBack(action).done();
    }
}
