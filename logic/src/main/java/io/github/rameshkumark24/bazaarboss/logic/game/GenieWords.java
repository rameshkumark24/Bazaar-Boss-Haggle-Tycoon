package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionResult;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionView;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.day.KanakkuView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.WalkedAway;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.records.Hints;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * What Deepu, the genie, makes of what's on the screen (PRD F22; Phase 30d). It's handed only the views the screens are
 * drawn from, which hold no hidden number, so it can't give away a walk-away price (DR7), a fake nobody has found, or a
 * rival's estimate (DR19): it never knows them. It's worked out each time from what's there, never from chance or from
 * anything kept, so a reopened game reads the same and the save holds nothing new. At the auction it never asks for a
 * bid (CR2).
 */
public final class GenieWords {

    /** Within this share of the price they'd have gone to, a deal was at their limit: 3%. */
    private static final int AT_THE_LIMIT_PERCENT = 3;

    private GenieWords() {
    }

    /**
     * The haggle as it stands, with the price on the slider: what matters most is said first, and a price that loses
     * against the market comes before anything that can wait.
     *
     * @param chosen the price the player would offer now, or 0 with none
     */
    public static GenieSays haggle(HaggleView view, long chosen) {
        return haggleMoment(view, chosen).say(view.visitId() + view.offers().size());
    }

    private static GenieMoment haggleMoment(HaggleView view, long chosen) {
        boolean buying = view.buying();
        if (view.godownFull()) {
            return GenieMoment.NO_ROOM;
        }
        if (view.knownFake()) {
            return buying ? GenieMoment.FAKE_BUYING : GenieMoment.FAKE_SELLING;
        }
        long market = view.marketPrice();
        if (chosen > 0 && view.offerAvailable() && view.lowball(chosen)) {
            return GenieMoment.LOWBALL;
        }
        if (chosen > 0 && view.offerAvailable() && (buying ? chosen > market : chosen < market)) {
            return buying ? GenieMoment.OVER_MARKET : GenieMoment.UNDER_MARKET;
        }
        if (view.calledBack()) {
            return GenieMoment.CALLED_BACK;
        }
        if (view.patience() <= 1) {
            return GenieMoment.LOW_PATIENCE;
        }
        String judged = lastOfferJudged(view);
        if (LineId.REASON_INSULT.equals(judged) || LineId.REASON_INSULT_LOVED.equals(judged)) {
            return GenieMoment.INSULTED;
        }
        if (view.firmPrice() >= 0) {
            return GenieMoment.LAST_PRICE;
        }
        long table = view.priceOnTable();
        if (buying ? table < market : table > market) {
            return buying ? GenieMoment.GOOD_BUY : GenieMoment.GOOD_SALE;
        }
        if (judged == null) {
            return buying ? GenieMoment.START_BUYING : GenieMoment.START_SELLING;
        }
        return GenieMoment.GOING_ON;
    }

    /** What the customer made of the player's last offer, or null before their first. */
    private static String lastOfferJudged(HaggleView view) {
        String judged = null;
        for (HaggleView.Line line : view.offers()) {
            if (line.byPlayer()) {
                judged = line.reasonId();
            }
        }
        return judged;
    }

    /** A deal closed: money lost first, then a price right at their limit, which the card shows, then the rest. */
    public static GenieSays deal(DealResult deal) {
        return dealMoment(deal).say(deal.price() / 5);
    }

    private static GenieMoment dealMoment(DealResult deal) {
        if (!deal.bought() && deal.profit() < 0) {
            return GenieMoment.SOLD_AT_A_LOSS;
        }
        if (deal.bought() && deal.marketGain() < 0) {
            return GenieMoment.BOUGHT_DEAR;
        }
        long off = Math.abs(deal.price() - deal.verdictPrice());
        if (off * 100 <= deal.verdictPrice() * AT_THE_LIMIT_PERCENT) {
            return GenieMoment.AT_THEIR_LIMIT;
        }
        if (deal.bought()) {
            return deal.marketGain() > 0 ? GenieMoment.BOUGHT_WELL : GenieMoment.EVEN_DEAL;
        }
        return deal.profit() > 0 ? GenieMoment.SOLD_WELL : GenieMoment.EVEN_DEAL;
    }

    /** No deal: the player's own choice, or the customer's. */
    public static GenieSays noDeal(WalkedAway ended) {
        String lesson = ended.lessonLineId();
        boolean chose = lesson.startsWith(LineId.LESSON_YOU_WALKED);
        return (chose ? GenieMoment.YOU_WALKED : GenieMoment.THEY_LEFT).say(0);
    }

    /** The auction as it stands: who leads, and whether the next bid is within the player's cash. */
    public static GenieSays auction(AuctionView view) {
        if (view.peeking()) {
            return GenieMoment.PEEK.say(0);
        }
        switch (view.leader()) {
            case PLAYER:
                return GenieMoment.WE_LEAD.say(0);
            case RIVAL:
                boolean tooDear = view.bids().get(0).refusal() == Rejected.OVER_CASH;
                return (tooDear ? GenieMoment.TOO_DEAR : GenieMoment.OUTBID).say(view.price() / 50);
            default:
                return GenieMoment.NO_BIDS.say(0);
        }
    }

    /** After the hammer. */
    public static GenieSays sold(AuctionResult result) {
        return (result.playerWon() ? GenieMoment.LOT_WON : GenieMoment.LOT_LOST).say(0);
    }

    /** The stall, by the part of the day and what it needs. */
    public static GenieSays stall(StallStep stall) {
        return stallMoment(stall).say(0);
    }

    private static GenieMoment stallMoment(StallStep stall) {
        if (stall.lowCash() != null) {
            return GenieMoment.BROKE;
        }
        if (stall.morning()) {
            return stall.auctionAvailable() ? GenieMoment.AUCTION_MORNING : GenieMoment.MORNING;
        }
        if (stall.evening()) {
            return GenieMoment.EVENING;
        }
        if (stall.waiting().isEmpty()) {
            return GenieMoment.ALL_SERVED;
        }
        for (StallStep.Slot slot : stall.slots()) {
            if (slot.item() != null) {
                return GenieMoment.CUSTOMER_WAITING;
            }
        }
        return GenieMoment.EMPTY_DISPLAY;
    }

    /** The day's accounts. */
    public static GenieSays dayEnd(DayStep day) {
        if (day.canUpgrade()) {
            return GenieMoment.GOAL_REACHED.say(0);
        }
        KanakkuView kanakku = day.kanakku();
        return (kanakku.profit() > 0 ? GenieMoment.GOOD_DAY
                : kanakku.profit() < 0 ? GenieMoment.BAD_DAY : GenieMoment.QUIET_DAY).say(0);
    }

    /** What it can explain during a haggle, when it's tapped: the same lines as the first-time hints, any time. */
    public static List<String> tips(HaggleView view) {
        return view.buying()
                ? list(Hints.BUYING, Hints.OFFER, Hints.PATIENCE, Hints.LAST_PRICE, Hints.INSPECT)
                : list(Hints.SELLING, Hints.OFFER, Hints.PATIENCE);
    }

    /** And at the stall, by the part of the day. */
    public static List<String> tips(StallStep stall) {
        return stall.morning() ? list(Hints.AUCTION, Hints.STALL, Hints.GOAL)
                : stall.evening() ? list(Hints.DAY_DONE, Hints.GOAL) : list(Hints.STALL, Hints.GOAL);
    }

    private static List<String> list(String... lineIds) {
        return Collections.unmodifiableList(Arrays.asList(lineIds));
    }
}
