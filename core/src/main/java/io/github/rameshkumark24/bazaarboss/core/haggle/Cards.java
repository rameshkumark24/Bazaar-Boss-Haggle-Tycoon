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
     * The deal (F2 AC5): what it cost, or what it sold for with its profit or loss; any reputation change, with
     * its reason (F8 AC1); then the verdict, the price they'd have gone to (DR7).
     */
    static ModalCard deal(Styles styles, DealResult deal, Runnable onContinue) {
        ModalCard card = new ModalCard(styles, Strings.text(Strings.DEAL_DONE))
                .line(Strings.fill(Strings.price(deal.bought() ? Strings.YOU_PAID : Strings.YOU_SOLD, deal.price()),
                        "item", Strings.text(deal.itemLineId())), Type.BODY, Palette.TEXT);
        if (!deal.bought()) {
            long profit = deal.profit();
            card.line(profitLine(profit), Type.BODY, profit < 0 ? Palette.LOSS : Palette.PROFIT);
        }
        String reputation = reputationLine(deal.reputationDelta(), deal.reputationReasonId());
        if (reputation != null) {
            card.line(reputation, Type.BODY, Palette.TEXT);
        }
        card.line(Strings.price(deal.verdictLineId(), deal.verdictPrice()), Type.BODY, Palette.TEXT_MUTED)
                .line(Strings.text(Strings.GAME_MONEY), Type.CAPTION, Palette.TEXT_MUTED);
        return finish(styles, card, Strings.CONTINUE, onContinue);
    }

    /**
     * No deal: the Lesson says what went wrong, never the walk-away price (F2 AC8; DR7), and any reputation
     * change, with its reason: bad faith shows here too (F8 AC1). The result hands over the customer's own row.
     */
    static ModalCard lesson(Styles styles, String lessonLineId, int reputationDelta, String reputationReasonId,
            Runnable onContinue) {
        ModalCard card = new ModalCard(styles, Strings.text(Strings.NO_DEAL))
                .line(Strings.text(lessonLineId), Type.BODY, Palette.TEXT);
        String reputation = reputationLine(reputationDelta, reputationReasonId);
        if (reputation != null) {
            card.line(reputation, Type.BODY, Palette.TEXT);
        }
        return finish(styles, card, Strings.CONTINUE, onContinue);
    }

    /** "+₹80 profit" or "−₹365 loss": the word always comes with the colour (DESIGN §2.3, rule 2). */
    static String profitLine(long profit) {
        return profit < 0 ? Strings.price(Strings.LOSS, -profit) : Strings.price(Strings.PROFIT, profit);
    }

    /** "−3 reputation: lowballed a collector.", or null when reputation didn't move (F8 AC1). */
    static String reputationLine(int delta, String reasonId) {
        return reasonId == null ? null : Strings.signed(reasonId, delta);
    }

    /**
     * Pause, from its button, back or a lost focus: Settings, then Resume, the one primary (APP-FLOW §1.7:
     * "Pause (Resume · Settings)"). Back is Resume.
     */
    static ModalCard pause(Styles styles, HaggleView haggle, boolean saved, Runnable onResume, Runnable onSettings) {
        ModalCard card = new ModalCard(styles, Strings.text(Strings.PAUSED))
                .line(Strings.text(haggle.aboutCustomer(pauseBodyId(saved))), Type.BODY, Palette.TEXT);
        card.action(GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(Strings.SETTINGS))
                .onTap(onSettings));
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
