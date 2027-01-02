package io.github.rameshkumark24.bazaarboss.logic.testing;

import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionView;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.game.AuctionCommands;
import io.github.rameshkumark24.bazaarboss.logic.game.AuctionStep;
import io.github.rameshkumark24.bazaarboss.logic.game.DayStep;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.GodownStep;
import io.github.rameshkumark24.bazaarboss.logic.game.Habit;
import io.github.rameshkumark24.bazaarboss.logic.game.Habits;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.game.RevealStep;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.stock.GodownView;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItemView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Whole market days through the game's public commands, one {@link #tap} at a time, for the tests that watch every
 * tap: the auction, the bag, the customers, the scrap dealer, Periyappa, the specials, the welcome-back lot, the
 * kanakku and the upgrade. Beside each tap it notes what the screen said the tap would do to the cash, which is never
 * worked out from the cash itself. It spends freely, but since the small sack (Phase 30j) that alone no longer makes it
 * broke, so {@link #emptyThePurse} does.
 */
public final class WholeDays {

    /** What can move cash, in DR1's words. */
    public enum Money { BOUGHT, SOLD, REPAID, SCRAPPED, WON_A_LOT, BORROWED, STARTER_LOT }

    /** One calendar day a sitting, and every third sitting comes after a break long enough to be welcomed back. */
    private static final int DAYS_A_SITTING = 4;
    private static final int SITTINGS_TO_A_BREAK = 3;
    /** More ticks than any peek or countdown has: past it, the auction's clock has stopped. */
    private static final int MOST_TICKS = 10_000;

    private final Habit habit;
    private final RecordingSink sink;
    private final ContentPack pack = Packs.slice();
    private final FakeClock clock = FakeClock.sliceDay();
    private final Map<Money, Integer> seen = new EnumMap<>(Money.class);
    private Game game;
    private long cash;
    private int days;
    private boolean shop;
    private String last = "a new game";

    public WholeDays(long seed, Habit habit, RecordingSink sink) {
        this.habit = habit;
        this.sink = sink;
        this.game = Game.newGame(pack, clock, sink, seed, Saves.VERSION_CODE);
        this.game.comeBack().noteDay(clock);
        this.cash = game.haggle().current().cash();
    }

    public Game game() {
        return game;
    }

    public int days() {
        return days;
    }

    /** Whether the stall became a shop. */
    public boolean shop() {
        return shop;
    }

    /** The last tap, in words, for a failure's message. */
    public String last() {
        return "day " + days + ", " + last;
    }

    /** What the cash must be, from what the screens said of each tap. */
    public long cash() {
        return cash;
    }

    /** How often each kind of money moved. */
    public Map<Money, Integer> seen() {
        return Collections.unmodifiableMap(seen);
    }

    /**
     * The phone kills the app, and it's opened again the same day: only the last save is left. A running auction is
     * left alone: it comes back paused, and Resume gives its countdown again in full (HE-6; {@code AuctionSaveTest}),
     * so it isn't the same auction to the millisecond.
     *
     * @return whether it was killed
     */
    public boolean killAndOpenAgain() {
        if (game.inAuction() && game.auction().current().result() == null) {
            return false;
        }
        game = Saves.resume(sink.last(), sink);
        game.comeBack().noteDay(clock);
        return true;
    }

    /** The game as it would be had the player spent nearly everything: for Periyappa's loan and its repayment (DR3). */
    public void emptyThePurse(long left) {
        String json = Saves.json(sink.last());
        String poor = json.replaceFirst("\"cash\":" + cash + ",", "\"cash\":" + left + ",");
        if (poor.equals(json) && cash != left) {
            throw new AssertionError("the save doesn't hold a cash of " + cash);
        }
        game = Saves.resume(Saves.withJson(poor), sink);
        game.comeBack().noteDay(clock);
        cash = left;
    }

    /** The next tap a player could make. */
    public void tap() {
        if (game.haggling()) {
            haggle();
        } else if (game.inAuction()) {
            auction();
        } else if (game.revealing()) {
            reveal();
        } else if (game.kanakkuOpen()) {
            kanakku();
        } else {
            stall();
        }
    }

    private void haggle() {
        HaggleStep step = game.haggle().current();
        if (step.haggle() == null) {
            last = "a result's Continue";
            ok(game.haggle().continueToNext(game.turn()));
            return;
        }
        HaggleView view = step.haggle();
        Habit.Move move = Habits.nextIn(game, habit);
        last = "haggle: " + move.kind();
        Outcome<HaggleStep> after;
        long price;
        switch (move.kind()) {
            case ACCEPT:
                price = view.priceOnTable();
                after = game.haggle().accept(game.turn());
                break;
            case LAST_PRICE:
                price = 0;
                after = game.haggle().askLastPrice(game.turn());
                break;
            case OFFER:
                price = move.price();
                after = game.haggle().offer(game.turn(), price);
                break;
            default:
                price = 0;
                after = game.haggle().walkAway(game.turn());
        }
        if (!after.isOk()) {
            last = "haggle: leaves, refused " + after.reason();
            after = ok(game.haggle().walkAway(game.turn()));
        }
        if (after.view().deal() != null) {
            // The price is the one the player tapped, not the one the result claims.
            note(view.buying() ? Money.BOUGHT : Money.SOLD, view.buying() ? -price : price);
            if (after.view().deal().loanRepaid() > 0) {
                note(Money.REPAID, -after.view().deal().loanRepaid());
            }
        }
    }

    private void auction() {
        AuctionStep step = game.auction().current();
        if (step.result() != null) {
            last = "the auction's Continue";
            ok(game.auction().continueToStall(game.turn()));
            return;
        }
        AuctionView view = step.auction();
        AuctionView.Bid least = view.bids().get(0);
        if (least.refusal() == null) {
            last = "a bid";
            ok(game.auction().bid(game.turn(), least.amount()));
        }
        last = "the auction's clock";
        int ticks = 0;
        while (game.auction().advance(game.turn(), AuctionCommands.MAX_TICK_MS) == AuctionCommands.Ticked.CLOCK) {
            if (++ticks > MOST_TICKS) {
                throw new AssertionError(last() + ": nothing happens at the auction");
            }
        }
        AuctionStep after = game.auction().current();
        if (after.result() != null && after.result().playerWon()) {
            note(Money.WON_A_LOT, -after.result().price());
        }
    }

    private void reveal() {
        RevealStep step = game.reveal().current();
        if (!step.allOut()) {
            last = "the next item out of the bag";
            ok(game.reveal().next(game.turn()));
            return;
        }
        List<Long> scrap = everySecond(step.items());
        last = "Sort, " + scrap.size() + " to the scrap dealer";
        if (!scrap.isEmpty()) {
            note(Money.SCRAPPED, step.scrapValueOf(scrap));
        }
        ok(game.reveal().sort(game.turn(), scrap));
    }

    private void kanakku() {
        DayStep step = game.day().current();
        if (step.tierUp() != null) {
            last = "the tier-up card's Continue";
            ok(game.day().dismissTierUp(game.turn()));
        } else if (step.canUpgrade()) {
            last = "Upgrade";
            shop = true;
            ok(game.day().upgrade(game.turn()));
        } else {
            last = "the kanakku's Continue";
            ok(game.day().close(game.turn()));
        }
    }

    private void stall() {
        StallStep stall = game.stall().current();
        if (stall.lowCash() != null && stall.lowCash().canBorrow()) {
            last = "Periyappa's loan";
            note(Money.BORROWED, stall.lowCash().loan());
            ok(game.player().takeLoan(game.turn()));
        } else if (stall.lowCash() != null && stall.lowCash().canSendSellers()
                && !stall.lowCash().cheapSellersComing()) {
            last = "cheap sellers tomorrow";
            ok(game.player().cheapSellerDay(game.turn()));
        } else if (stall.starterLot() != null && stall.starterLot().affordable() && !stall.starterLot().godownFull()) {
            last = "the welcome-back lot";
            note(Money.STARTER_LOT, -stall.starterLot().price());
            ok(game.comeBack().takeStarterLot(game.turn()));
        } else if (stall.special().canClaim()) {
            last = "Today's special";
            if (stall.special().lot()) {
                ok(game.comeBack().openLot(game.turn()));
            } else {
                ok(game.comeBack().meetVisitor(game.turn()));
            }
        } else if (stall.evening()) {
            evening(stall);
        } else if (stall.morning()) {
            last = "the morning";
            if (stall.auctionAvailable()) {
                ok(game.auction().open(game.turn()));
            } else {
                ok(game.stall().openStall(game.turn()));
            }
        } else if (!fillTheDisplay(stall)) {
            last = "the next customer";
            ok(game.stall().serve(game.turn(), stall.waiting().get(0).visitId()));
        }
    }

    /** Half the godown to the scrap dealer once it's nearly full, then the night. */
    private void evening(StallStep stall) {
        if (stall.held() >= stall.godownLimit() - pack.tuning().auction().lotMax()) {
            GodownStep godown = game.stock().current(null, GodownView.Order.NEWEST);
            List<Long> scrap = new ArrayList<>();
            long value = 0;
            for (OwnedItemView item : godown.godown().items()) {
                if (!item.reserved() && scrap.size() < stall.held() / 2) {
                    scrap.add(item.id());
                    value += item.scrapValue();
                }
            }
            if (!scrap.isEmpty()) {
                last = "scrap from the godown";
                note(Money.SCRAPPED, value);
                ok(game.stock().scrap(game.turn(), scrap));
                return;
            }
        }
        last = "the next morning";
        ok(game.stall().startNextDay(game.turn()));
        days++;
        if (days % DAYS_A_SITTING == 0) {
            boolean away = days / DAYS_A_SITTING % SITTINGS_TO_A_BREAK == 0;
            Days.forward(clock, away ? pack.tuning().comeBack().welcomeGapDays() : 1);
        }
        game.comeBack().noteDay(clock);
    }

    private boolean fillTheDisplay(StallStep stall) {
        if (stall.canPutOn().isEmpty()) {
            return false;
        }
        for (StallStep.Slot slot : stall.slots()) {
            if (slot.item() == null) {
                last = "an item on display";
                ok(game.stall().putOnDisplay(game.turn(), stall.canPutOn().get(0).itemId(), slot.slot()));
                return true;
            }
        }
        return false;
    }

    private static List<Long> everySecond(List<OwnedItemView> items) {
        List<Long> ids = new ArrayList<>();
        for (int i = 1; i < items.size(); i += 2) {
            ids.add(items.get(i).id());
        }
        return ids;
    }

    private void note(Money kind, long change) {
        seen.merge(kind, 1, Integer::sum);
        cash += change;
    }

    private <T> Outcome<T> ok(Outcome<T> outcome) {
        if (!outcome.isOk()) {
            throw new AssertionError(last() + ": the game refused a tap its screen allows: " + outcome.reason());
        }
        return outcome;
    }
}
