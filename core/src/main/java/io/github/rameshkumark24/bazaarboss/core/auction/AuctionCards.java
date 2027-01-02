package io.github.rameshkumark24.bazaarboss.core.auction;

import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.GenieRow;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionResult;
import io.github.rameshkumark24.bazaarboss.logic.game.GenieWords;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;

/**
 * The auction's cards (DESIGN §6; Phase 17): Pause, "Leave the auction?", and the result after the hammer. Each card's
 * safe choice is back's too (APP-FLOW §1.7): Resume, Stay, Continue. One marigold button a card (DESIGN §10, 3).
 */
final class AuctionCards {

    private AuctionCards() {
    }

    /** Paused (F5 AC8): nobody bids meanwhile. Under it the lot is covered (HE-11). */
    static ModalCard pause(Styles styles, Runnable onResume, Runnable onSettings) {
        ModalCard card = new ModalCard(styles, Strings.text(UiLine.PAUSED))
                .line(Strings.text(UiLine.AUCTION_PAUSED), Type.BODY, Palette.TEXT);
        card.action(GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(UiLine.SETTINGS))
                .onTap(onSettings));
        return finish(styles, card, UiLine.RESUME, onResume);
    }

    /**
     * "Leave the auction?" (DR18; DESIGN §6): Stay is the safe choice, and back's. Leaving Today's special says what it
     * costs: the lot goes to the rivals, and today has no other (HE-13; Phase 20a).
     */
    static ModalCard leave(Styles styles, boolean special, Runnable onLeave, Runnable onStay) {
        ModalCard card = new ModalCard(styles,
                Strings.text(special ? UiLine.LEAVE_SPECIAL_TITLE : UiLine.LEAVE_AUCTION_TITLE))
                .line(Strings.text(special ? UiLine.LEAVE_SPECIAL_BODY : UiLine.LEAVE_AUCTION_BODY), Type.BODY,
                        Palette.TEXT);
        card.action(GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(UiLine.STAY)).onTap(onStay));
        GameButton leave = GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(UiLine.LEAVE_AUCTION))
                .onTap(onLeave);
        leave.setName(ModalCard.ACTION);
        return card.action(leave).onBack(onStay).done();
    }

    /**
     * After the hammer (F5 AC4; DR19): who won and for how much, or that nobody bid; how many items a
     * won lot has, and "Open the sack", which the Reveal does (Phase 18); and every rival's estimate, whoever won.
     * A rival's own words come first, as a customer's last words do on a deal's result (Phase 27).
     */
    static ModalCard result(Styles styles, AuctionResult result, Runnable onContinue) {
        ModalCard card = new ModalCard(styles, title(result));
        if (result.said() != null) {
            card.voiced(result.said().lineId(), AuctionMiddle.saidLine(result.said()), Palette.TEXT);
        }
        switch (result.winner()) {
            case PLAYER:
                card.line(Strings.price(UiLine.YOU_PAID_LOT, result.price()), Type.BODY, Palette.TEXT);
                card.line(Strings.count(UiLine.LOT_WON, result.lotSize()), Type.BODY, Palette.TEXT);
                break;
            case RIVAL:
                card.line(Strings.fill(Strings.rival(UiLine.RIVAL_PAID, result.winnerNameLineId()), "price",
                        IndianNumberFormat.rupees(result.price())),
                        Type.BODY, Palette.TEXT);
                break;
            default:
                card.line(Strings.text(UiLine.NOBODY_BID), Type.BODY, Palette.TEXT);
                break;
        }
        for (AuctionResult.Estimate estimate : result.estimates()) {
            card.line(estimateLine(estimate), Type.BODY, Palette.TEXT_MUTED);
        }
        card.line(Strings.text(UiLine.GAME_MONEY), Type.CAPTION, Palette.TEXT_MUTED);
        if (styles.genie != null) {
            GenieRow genie = new GenieRow(styles, GenieWords.sold(result));
            genie.padTop(Space.S8);
            card.content(genie);
        }
        return finish(styles, card, result.playerWon() ? UiLine.OPEN_SACK : UiLine.CONTINUE, onContinue);
    }

    static String title(AuctionResult result) {
        switch (result.winner()) {
            case PLAYER:
                return Strings.text(UiLine.SOLD_TO_YOU);
            case RIVAL:
                return Strings.rival(UiLine.SOLD_TO_RIVAL, result.winnerNameLineId());
            default:
                return Strings.text(UiLine.NO_SALE);
        }
    }

    /** "Murugan thought it worth ₹3,900." (DR19). */
    static String estimateLine(AuctionResult.Estimate estimate) {
        return Strings.fill(Strings.rival(UiLine.ESTIMATE, estimate.nameLineId()), "price",
                IndianNumberFormat.rupees(estimate.estimate()));
    }

    private static ModalCard finish(Styles styles, ModalCard card, String actionId, Runnable action) {
        GameButton button = GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(actionId)).onTap(action);
        button.setName(ModalCard.ACTION);
        return card.action(button).onBack(action).done();
    }
}
