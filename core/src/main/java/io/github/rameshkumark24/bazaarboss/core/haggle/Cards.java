package io.github.rameshkumark24.bazaarboss.core.haggle;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.GenieRow;
import io.github.rameshkumark24.bazaarboss.core.ui.Icons;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.fx.CountUp;
import io.github.rameshkumark24.bazaarboss.core.ui.fx.MarigoldRow;
import io.github.rameshkumark24.bazaarboss.core.ui.fx.Petals;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.game.GenieSays;
import io.github.rameshkumark24.bazaarboss.logic.game.GenieWords;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.NextCustomerView;

/**
 * The haggle's cards: the deal result (F2 AC5), the Lesson after a walk-away (F2 AC8) and Pause. Each card's
 * one action is also what back does (APP-FLOW §1.7). A result card returns after a restart until it's
 * dismissed (LC-3): the game owes it.
 */
final class Cards {

    /** The name of the deal's Share button, which only a sale at a profit has (F12). */
    static final String SHARE = "share";

    private Cards() {
    }

    /**
     * The deal (F2 AC5): how well it was bargained, in marigolds (F23; Phase 30e); what the customer says as it closes
     * (F3); what it cost, or what it sold for with its profit or loss, and what of it paid back
     * Periyappa's loan (DR3; Phase 20); the price against the market price (Phase 12a); any reputation change, with its
     * reason (F8 AC1); the verdict, the price they'd have gone to (DR7); who comes next (F2 AC13); and last, any
     * first-time hint, which Continue dismisses (F1). A sale at a profit can be shared (F12), beside Continue, which
     * stays the one primary.
     *
     * @param step the result owed, a deal's: its hint may be null
     */
    static ModalCard deal(Styles styles, HaggleStep step, Runnable onContinue, Runnable onShare) {
        DealResult deal = step.deal();
        ModalCard card = new ModalCard(styles, Strings.text(UiLine.DEAL_DONE)).petals(petals(deal))
                .content(new MarigoldRow(styles, deal.marigolds(), DealResult.MOST_MARIGOLDS,
                        Strings.text(marigoldsId(deal))));
        farewell(card, deal.farewellLineId());
        card.line(Strings.fill(Strings.price(deal.bought() ? UiLine.YOU_PAID : UiLine.YOU_SOLD, deal.price()),
                "item", Strings.text(deal.itemLineId())), Type.BODY, Palette.TEXT);
        if (!deal.bought()) {
            amount(styles, card, deal.profit(), Cards::profitLine);
        }
        if (deal.loanRepaid() > 0) {
            card.line(loanLine(deal.loanRepaid(), deal.loanLeft()), Type.BODY, Palette.TEXT);
            if (deal.loanLeft() == 0) {
                card.voiced(UiLine.PERIYAPPA_LOAN_CLEARED,
                        Strings.said(UiLine.PERIYAPPA, Strings.text(UiLine.PERIYAPPA_LOAN_CLEARED)), Palette.TEXT);
            }
        }
        long gain = deal.marketGain();
        if (deal.bought()) {
            amount(styles, card, gain, now -> marketLine(true, now, deal.knownFake()));
        } else {
            card.line(marketLine(false, gain, deal.knownFake()), Type.BODY, colour(gain));
        }
        reputation(card, deal.reputationDelta(), deal.reputationReasonId());
        card.voiced(deal.verdictLineId(), Strings.price(deal.verdictLineId(), deal.verdictPrice()), Palette.TEXT_MUTED)
                .line(Strings.text(UiLine.GAME_MONEY), Type.CAPTION, Palette.TEXT_MUTED);
        next(card, step);
        last(styles, card, step.hintId(), GenieWords.deal(deal));
        if (deal.shareable()) {
            GameButton share = GameButton.labelled(styles, GameButton.Kind.SECONDARY, Strings.text(UiLine.SHARE_DEAL))
                    .onTap(onShare);
            share.setName(SHARE);
            card.action(share);
        }
        return finish(styles, card, UiLine.CONTINUE, onContinue);
    }

    /** What the deal made, in the amounts' own type: a gain counts up once, and a loss is simply said (F23; Phase 30e). */
    private static void amount(Styles styles, ModalCard card, long made, CountUp.Words words) {
        CountUp amount = new CountUp(styles, Type.TAG, colour(made), Align.left).wrapped();
        // From ₹1, not from nothing: at ₹0 the words would say "At the market price".
        amount.count(made > 0 ? 1 : made, made, words, Motion.FLOWER_FIRST);
        card.content(amount);
    }

    private static Color colour(long made) {
        return made > 0 ? Palette.PROFIT : made < 0 ? Palette.LOSS : Palette.TEXT;
    }

    /** What the deal's marigolds mean (F23 AC2): the words say why, where a number alone would only judge. */
    static String marigoldsId(DealResult deal) {
        switch (deal.marigolds()) {
            case 3:
                return UiLine.MARIGOLDS_3;
            case 2:
                return UiLine.MARIGOLDS_2;
            case 1:
                return deal.marketGain() < 0 ? UiLine.MARIGOLDS_1_UNDER : UiLine.MARIGOLDS_1;
            default:
                return deal.bought() ? UiLine.MARIGOLDS_0_BOUGHT
                        : deal.profit() == 0 ? UiLine.NO_PROFIT_NO_LOSS : UiLine.MARIGOLDS_0_SOLD;
        }
    }

    /** How many petals fall for it (F23 AC3): none unless it was bargained well and lost no money. */
    static int petals(DealResult deal) {
        boolean lost = deal.marketGain() < 0 || !deal.bought() && deal.profit() < 0;
        return lost || deal.marigolds() < 2 ? 0 : deal.marigolds() == DealResult.MOST_MARIGOLDS ? Petals.MANY
                : Petals.SOME;
    }

    /**
     * A result card's last group: what the genie makes of it, or the first-time hint in its place, which the genie says
     * (F22; Phase 30d). With the genie off there's only the hint, if one is due.
     */
    private static void last(Styles styles, ModalCard card, String hintId, GenieSays says) {
        if (styles.genie != null) {
            GenieRow row = hintId == null ? new GenieRow(styles, says) : new GenieRow(styles, hintId);
            row.padTop(Space.S8);
            card.content(row);
        } else if (hintId != null) {
            hint(styles, card, hintId);
        }
    }

    /**
     * A first-time hint on a result card, without the genie: a body line with the info icon, above the card's button, a group of
     * its own (DESIGN §2.7, row 10). Continue dismisses it with the card, so the card keeps one action.
     */
    private static void hint(Styles styles, ModalCard card, String hintId) {
        Table row = new Table();
        row.add(new DfLabel(styles, String.valueOf(Icons.INFO), Type.ICON, Palette.TEXT)).top().padRight(Space.GAP);
        DfLabel words = new DfLabel(styles, Strings.text(hintId), Type.BODY, Palette.TEXT).voiced(hintId);
        words.setWrap(true, Align.left);
        row.add(words).growX().left();
        row.padTop(Space.BETWEEN - Space.S8);
        card.content(row);
    }

    /**
     * The deal against the market price, in words, so colour never carries it alone (DESIGN §2.3): buying,
     * "₹140 below market" is good; selling, "₹90 above market" is. A fake the player had found out is compared
     * with its scrap value, and the line says it's a fake (PRD F4, the owner 2026-12-15; Phase 15).
     *
     * @param gain what the deal made against the market price, or a found-out fake's scrap value: positive when
     *     it's in the player's favour
     */
    static String marketLine(boolean bought, long gain) {
        return marketLine(bought, gain, false);
    }

    /** The same, for a fake the player had found out ({@code knownFake}), against its scrap value. */
    static String marketLine(boolean bought, long gain, boolean knownFake) {
        if (gain == 0) {
            return Strings.text(knownFake ? UiLine.AT_SCRAP : UiLine.AT_MARKET);
        }
        boolean below = bought == gain > 0;
        String id = knownFake ? (below ? UiLine.BELOW_SCRAP : UiLine.ABOVE_SCRAP)
                : (below ? UiLine.BELOW_MARKET : UiLine.ABOVE_MARKET);
        return Strings.price(id, Math.abs(gain));
    }

    /** Who comes next, or that the day is over; nothing after the morning's visitor: the day hasn't begun (DR26). */
    private static void next(ModalCard card, HaggleStep step) {
        if (step.next() != null || step.lastToday()) {
            card.line(nextLine(step.next()), Type.CAPTION, Palette.TEXT_MUTED);
        }
    }

    /**
     * "Next: Busy shopper, buying": who waits first, and which way their deal goes (F2 AC13); after the day's last
     * customer, that it was the last (DR40).
     */
    static String nextLine(NextCustomerView next) {
        if (next == null) {
            return Strings.text(UiLine.NEXT_DAY_OVER);
        }
        return Strings.fill(Strings.text(next.selling() ? UiLine.NEXT_SELLING : UiLine.NEXT_BUYING), "customer",
                Strings.text(next.customerLineId()));
    }

    /**
     * No deal: what the customer says as they go (F3), then the Lesson, which says what went wrong, never the
     * walk-away price (F2 AC8; DR7), and any reputation change, with its reason: bad faith shows here too (F8 AC1).
     * The result hands over the customer's own rows.
     */
    static ModalCard lesson(Styles styles, HaggleStep step, Runnable onContinue) {
        String lessonId = step.walkedAway().lessonLineId();
        ModalCard card = new ModalCard(styles, Strings.text(UiLine.NO_DEAL));
        farewell(card, step.walkedAway().farewellLineId());
        card.voiced(lessonId, Strings.text(lessonId), Palette.TEXT);
        reputation(card, step.walkedAway().reputationDelta(), step.walkedAway().reputationReasonId());
        next(card, step);
        last(styles, card, step.hintId(), GenieWords.noDeal(step.walkedAway()));
        return finish(styles, card, UiLine.CONTINUE, onContinue);
    }

    /** The customer's last words, in quotes, first on the card: a character says them, not the game (DESIGN §2.7). */
    private static void farewell(ModalCard card, String lineId) {
        if (lineId != null) {
            card.voiced(lineId, "“" + Strings.text(lineId) + "”", Palette.TEXT);
        }
    }

    /** "+₹80 profit" or "−₹365 loss": the word always comes with the colour (DESIGN §2.3, rule 2). */
    static String profitLine(long profit) {
        return Strings.profit(profit);
    }

    /** "₹84 went to Periyappa's loan. ₹556 still to pay back."; once nothing is left, Periyappa says so (DR3). */
    static String loanLine(long repaid, long left) {
        String went = Strings.price(UiLine.LOAN_REPAID, repaid);
        return left > 0 ? went + " " + Strings.price(UiLine.LOAN_STILL, left) : went;
    }

    /** What the haggle did to the player's reputation, and why; nothing when it didn't move. */
    private static void reputation(ModalCard card, int delta, String reasonId) {
        String line = reputationLine(delta, reasonId);
        if (line != null) {
            card.voiced(reasonId, line, Palette.TEXT);
        }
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
        ModalCard card = new ModalCard(styles, Strings.text(UiLine.PAUSED))
                .line(Strings.text(haggle.aboutCustomer(pauseBodyId(saved))), Type.BODY, Palette.TEXT);
        card.action(GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(UiLine.SETTINGS))
                .onTap(onSettings));
        return finish(styles, card, UiLine.RESUME, onResume);
    }

    /** The Pause card's line: it says the haggle is saved only when it is (F15 AC4). */
    static String pauseBodyId(boolean saved) {
        return saved ? UiLine.PAUSED_BODY : UiLine.PAUSED_UNSAVED_BODY;
    }

    private static ModalCard finish(Styles styles, ModalCard card, String actionId, Runnable action) {
        GameButton button = GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(actionId))
                .onTap(action);
        button.setName(ModalCard.ACTION);
        return card.action(button).onBack(action).done();
    }
}
