package io.github.rameshkumark24.bazaarboss.sim;

import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionView;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.game.AuctionCommands;
import io.github.rameshkumark24.bazaarboss.logic.game.AuctionStep;
import io.github.rameshkumark24.bazaarboss.logic.game.DayStep;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.Habit;
import io.github.rameshkumark24.bazaarboss.logic.game.Habits;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.game.RevealStep;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.haggle.AffordableSeller;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Clock;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Dates;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.player.LowCashView;
import io.github.rameshkumark24.bazaarboss.logic.stock.GodownView;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItemView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * One player, playing whole market days through the game's own commands (F11 AC4; Phase 20): the morning's auction, the
 * customers, the evening, and the ways out when broke. It claims each calendar day's special, and takes the lot that
 * welcomes it back (Phase 20a). It sees what a player sees, haggles in its own way ({@link Haggler}) and has one
 * way with money. After every step at the stall it checks that something can still be done.
 */
final class SimulatedPlayer {

    /** A way with money. */
    enum Purse {
        /**
         * Never pays a seller more than the market price on the screen, nor buys from one while the godown holds twice
         * what the display does; bids to a share of what the peek suggests; keeps the stock; and takes every way out
         * when broke.
         */
        CAREFUL,
        /** Never goes to an auction, a special one either; otherwise careful. */
        STALL_ONLY,
        /**
         * Tries to go broke: pays any price, bids all the cash on any lot, and scraps everything each morning and
         * evening. Takes every way out when broke.
         */
        WASTEFUL,
        /** As wasteful, but never asks for cheap sellers: with a loan open, only the ordinary days are left (DR4). */
        STUBBORN;

        boolean wastes() {
            return this == WASTEFUL || this == STUBBORN;
        }

        String id() {
            return name().toLowerCase(java.util.Locale.ROOT).replace('_', '-');
        }
    }

    /** What a game came to. */
    static final class Ledger {
        int days;
        int deals;
        int sales;
        int auctions;
        int lotsWon;
        int noSales;
        int timesBroke;
        int loans;
        int addedToLoans;
        int cheapSellerDays;
        /** Today's specials claimed, and welcome-back lots taken (Phase 20a). */
        int specials;
        int starterLots;
        /** The longest run of days with no deal at all. */
        int longestDry;
        int deadEnds;
        /** The day the stall became a shop, and the customers served until then; 0 if it never did. */
        int shopDay;
        int haggles;
        int hagglesToShop;
        /** How long a person would have taken ({@link PlayTime}), and by the time the stall became a shop. */
        long playMs;
        long playMsToShop;
        long endCash;
    }

    /** A careful bidder stops at this share of what the peek suggests, and of the cash. */
    private static final int MOST_OF_WORTH_PERCENT = 60;
    private static final int MOST_OF_CASH_PERCENT = 80;
    /** More steps than any day has: past it, a day that never ends is a bug. */
    private static final int MAX_STEPS_A_DAY = 2_000;

    /** The player's phone: only its date matters here, and only {@link #sitDown} moves it. */
    private static final class PhoneDate implements Clock {
        private long epochDay;

        @Override
        public long nowUtcMs() {
            return epochDay * Dates.MS_PER_DAY;
        }

        @Override
        public long monotonicMs() {
            return 0;
        }

        @Override
        public int zoneOffsetMs(long utcMs) {
            return 0;
        }
    }

    /** One sitting's market days: about half an hour, and one sitting a calendar day [A]. */
    private static final int DAYS_A_SITTING = 8;
    /** Every so many sittings comes after a break long enough to be welcomed back (DR28). */
    private static final int SITTINGS_TO_A_BREAK = 3;

    private final ContentPack pack;
    private final Haggler haggler;
    private final Purse purse;
    private final PhoneDate date = new PhoneDate();
    private final Game game;
    private final Ledger ledger = new Ledger();
    private boolean broke;
    /** Twice what the display holds, or more, is in the godown: a careful player stops buying from sellers. */
    private boolean overstocked;
    private int dryDays;
    private int dealsToday;
    private long bidLimit = -1;
    /** Hears each screen of a haggle, and its result, as the player comes to it: for a check over whole games. */
    private Consumer<HaggleStep> sees = step -> { };

    private SimulatedPlayer(ContentPack pack, Haggler haggler, Purse purse, long seed) {
        this.pack = pack;
        this.haggler = haggler;
        this.purse = purse;
        this.game = Game.newGame(pack, date, (seq, document) -> { }, seed, 1);
    }

    /** Plays a new game on this seed for this many days. */
    static Ledger play(ContentPack pack, Haggler haggler, Purse purse, long seed, int days) {
        return play(pack, haggler, purse, seed, days, false);
    }

    /** The same game, with each screen of each haggle heard as the player comes to it. */
    static Ledger play(ContentPack pack, Haggler haggler, Purse purse, long seed, int days,
            Consumer<HaggleStep> sees) {
        SimulatedPlayer player = new SimulatedPlayer(pack, haggler, purse, seed);
        player.sees = sees;
        return play(player, days, false);
    }

    /** The same game, stopped once the stall is a shop: all that its pace needs (F7 AC5). */
    static Ledger playToTheShop(ContentPack pack, Haggler haggler, Purse purse, long seed, int days) {
        return play(pack, haggler, purse, seed, days, true);
    }

    private static Ledger play(ContentPack pack, Haggler haggler, Purse purse, long seed, int days,
            boolean stopAtTheShop) {
        return play(new SimulatedPlayer(pack, haggler, purse, seed), days, stopAtTheShop);
    }

    private static Ledger play(SimulatedPlayer player, int days, boolean stopAtTheShop) {
        long steps = 0;
        while (player.ledger.days < days && player.ledger.deadEnds == 0
                && !(stopAtTheShop && player.ledger.shopDay > 0)) {
            player.step();
            if (++steps > (long) days * MAX_STEPS_A_DAY) {
                throw new IllegalStateException(player.haggler.id() + ", " + player.purse.id() + ": day "
                        + player.ledger.days + " never ends");
            }
        }
        return player.ledger;
    }

    private void step() {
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
        sees.accept(step);
        if (step.haggle() == null) {
            ledger.haggles++;
            ledger.playMs += PlayTime.RESULT_MS;
            if (step.deal() != null) {
                ledger.deals++;
                dealsToday++;
                ledger.sales += step.deal().bought() ? 0 : 1;
            }
            ok(game.haggle().continueToNext(game.turn()));
            return;
        }
        ledger.playMs += PlayTime.MOVE_MS;
        Habit.Move move = Habits.nextIn(game, haggler.against(step.haggle()));
        if (!purse.wastes() && step.haggle().buying() && (tooDear(step.haggle(), move) || overstocked)) {
            ok(game.haggle().walkAway(game.turn()));
            return;
        }
        switch (move.kind()) {
            case ACCEPT:
                tryTo(game.haggle().accept(game.turn()));
                return;
            case LAST_PRICE:
                ok(game.haggle().askLastPrice(game.turn()));
                return;
            case OFFER:
                tryTo(game.haggle().offer(game.turn(), move.price()));
                return;
            default:
                ok(game.haggle().walkAway(game.turn()));
        }
    }

    /** Whether this move would pay more than the market price on the screen. */
    private static boolean tooDear(HaggleView haggle, Habit.Move move) {
        long pays = move.kind() == Habit.Move.Kind.ACCEPT ? haggle.priceOnTable() : move.price();
        return pays > haggle.marketPrice();
    }

    /** A move the cash or the godown can't take: the player leaves instead. */
    private void tryTo(Outcome<HaggleStep> move) {
        if (move.isOk()) {
            return;
        }
        if (move.reason() != Rejected.OVER_CASH && move.reason() != Rejected.GODOWN_FULL) {
            throw new IllegalStateException(haggler.id() + " made a move the rules refuse: " + move.reason());
        }
        ok(game.haggle().walkAway(game.turn()));
    }

    private void auction() {
        AuctionStep step = game.auction().current();
        if (step.result() != null) {
            ledger.lotsWon += step.result().playerWon() ? 1 : 0;
            ledger.noSales += step.result().winner() == AuctionView.Leader.NOBODY ? 1 : 0;
            bidLimit = -1;
            ledger.playMs += PlayTime.RESULT_MS;
            ok(game.auction().continueToStall(game.turn()));
            return;
        }
        AuctionView view = step.auction();
        if (bidLimit < 0) {
            bidLimit = limit(view);
        }
        AuctionView.Bid least = view.bids().get(0);
        if (least.refusal() == null && least.amount() <= bidLimit) {
            ok(game.auction().bid(game.turn(), least.amount()));
        }
        // Nothing for the player to do until the price, or who leads, changes.
        do {
            ledger.playMs += AuctionCommands.MAX_TICK_MS;
        } while (game.auction().advance(game.turn(), AuctionCommands.MAX_TICK_MS) == AuctionCommands.Ticked.CLOCK);
    }

    /** The most this player bids, from what the peek shows of the lot. */
    private long limit(AuctionView peek) {
        if (purse.wastes()) {
            return peek.cash();
        }
        long seen = 0;
        for (AuctionView.Item item : peek.shown()) {
            seen += VisitFactory.worth(pack.item(item.itemDefId()), item.condition(), pack.tuning());
        }
        long suggests = seen * peek.lotSize() / peek.shown().size();
        return Math.min(suggests * MOST_OF_WORTH_PERCENT / 100, peek.cash() * MOST_OF_CASH_PERCENT / 100);
    }

    private void reveal() {
        RevealStep step = game.reveal().current();
        if (!step.allOut()) {
            ok(game.reveal().all(game.turn()));
            return;
        }
        ledger.playMs += step.items().size() * PlayTime.REVEAL_ITEM_MS + PlayTime.SORT_MS;
        List<Long> scrap = new ArrayList<>();
        if (purse.wastes()) {
            for (OwnedItemView item : step.items()) {
                scrap.add(item.id());
            }
        }
        ok(game.reveal().sort(game.turn(), scrap));
    }

    private void kanakku() {
        DayStep step = game.day().current();
        ledger.playMs += PlayTime.KANAKKU_MS;
        if (step.tierUp() != null) {
            ok(game.day().dismissTierUp(game.turn()));
        } else if (step.canUpgrade()) {
            ledger.shopDay = step.dayNumber();
            ledger.hagglesToShop = ledger.haggles;
            ledger.playMsToShop = ledger.playMs;
            ok(game.day().upgrade(game.turn()));
        } else {
            ok(game.day().close(game.turn()));
        }
    }

    private void stall() {
        StallStep stall = game.stall().current();
        ledger.playMs += PlayTime.STALL_TAP_MS;
        LowCashView low = stall.lowCash();
        ledger.timesBroke += low != null && !broke ? 1 : 0;
        broke = low != null;
        overstocked = stall.held() >= 2 * stall.slots().size();
        if (stall.held() == 0 && stall.cash() < AffordableSeller.leastPrice(pack) && (low == null || !low.canBorrow())) {
            ledger.deadEnds++;
            return;
        }
        if (low != null && takeAWayOut(low)) {
            return;
        }
        if (stall.starterLot() != null && stall.starterLot().affordable() && !stall.starterLot().godownFull()) {
            ledger.starterLots++;
            ok(game.comeBack().takeStarterLot(game.turn()));
            return;
        }
        if (stall.special().canClaim() && (purse != Purse.STALL_ONLY || !stall.special().lot())) {
            ledger.specials++;
            ok(stall.special().lot() ? game.comeBack().openLot(game.turn()) : game.comeBack().meetVisitor(game.turn()));
            return;
        }
        if (stall.evening()) {
            endTheDay(stall);
        } else if (stall.morning()) {
            if (purse == Purse.STALL_ONLY || !stall.auctionAvailable()) {
                ok(game.stall().openStall(game.turn()));
            } else {
                ledger.auctions++;
                ok(game.auction().open(game.turn()));
            }
        } else if (!fillTheDisplay(stall)) {
            ledger.playMs += PlayTime.HAGGLE_OPENS_MS;
            ok(game.stall().serve(game.turn(), stall.waiting().get(0).visitId()));
        }
    }

    private boolean takeAWayOut(LowCashView low) {
        if (low.canBorrow()) {
            if (low.owed() > 0) {
                ledger.addedToLoans++;
            } else {
                ledger.loans++;
            }
            ok(game.player().takeLoan(game.turn()));
            return true;
        }
        if (purse != Purse.STUBBORN && low.canSendSellers() && !low.cheapSellersComing()) {
            ledger.cheapSellerDays++;
            ok(game.player().cheapSellerDay(game.turn()));
            return true;
        }
        return false;
    }

    private void endTheDay(StallStep stall) {
        if (purse.wastes() && stall.held() > 0) {
            List<Long> everything = new ArrayList<>();
            for (OwnedItemView item : game.stock().current(null, GodownView.Order.NEWEST).godown().items()) {
                everything.add(item.id());
            }
            ok(game.stock().scrap(game.turn(), everything));
            return;
        }
        ledger.days++;
        dryDays = dealsToday == 0 ? dryDays + 1 : 0;
        ledger.longestDry = Math.max(ledger.longestDry, dryDays);
        dealsToday = 0;
        ledger.endCash = stall.cash();
        ok(game.stall().startNextDay(game.turn()));
        sitDown();
    }

    /** A new market day, perhaps in a new sitting: the next calendar day's, or after a break. */
    private void sitDown() {
        if (ledger.days % DAYS_A_SITTING == 0) {
            int sitting = ledger.days / DAYS_A_SITTING;
            date.epochDay += sitting % SITTINGS_TO_A_BREAK == 0 ? pack.tuning().comeBack().welcomeGapDays() : 1;
        }
        game.comeBack().noteDay(date);
    }

    /** Puts something in the first empty slot, as an empty display brings no buyers (F6 AC8); false with none to put. */
    private boolean fillTheDisplay(StallStep stall) {
        if (stall.canPutOn().isEmpty()) {
            return false;
        }
        for (StallStep.Slot slot : stall.slots()) {
            if (slot.item() == null) {
                ok(game.stall().putOnDisplay(game.turn(), stall.canPutOn().get(0).itemId(), slot.slot()));
                return true;
            }
        }
        return false;
    }

    private void ok(Outcome<?> outcome) {
        if (!outcome.isOk()) {
            throw new IllegalStateException(haggler.id() + ", " + purse.id() + ", day " + ledger.days
                    + ": the game refused a move its screen allows: " + outcome.reason());
        }
    }

    /** The middle of these, the lower of two; 0 for none. */
    static long median(List<Long> values) {
        return percentile(values, 50);
    }

    /** The value this percent of the way through them, sorted, the lower of two; 0 for none. */
    static long percentile(List<Long> values, int percent) {
        if (values.isEmpty()) {
            return 0;
        }
        List<Long> sorted = new ArrayList<>(values);
        Collections.sort(sorted);
        return sorted.get((sorted.size() - 1) * percent / 100);
    }
}
