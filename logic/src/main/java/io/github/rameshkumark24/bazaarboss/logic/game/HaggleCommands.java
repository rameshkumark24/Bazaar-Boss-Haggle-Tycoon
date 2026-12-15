package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.haggle.BadFaith;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleRules;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.QuickButtons;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Response;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Side;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.player.Goal;
import io.github.rameshkumark24.bazaarboss.logic.player.Reputation;
import io.github.rameshkumark24.bazaarboss.logic.stock.Display;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;

/**
 * The haggle's commands (TRD §5.2). Each takes the turn the screen last saw: an older one returns
 * {@link Rejected#STALE_TURN} and changes nothing (IN-1). Each that goes through makes one commit.
 */
public final class HaggleCommands {

    private final Game game;

    HaggleCommands(Game game) {
        this.game = game;
    }

    /** What the screen shows now. A query: it commits nothing. */
    public HaggleStep current() {
        return game.step();
    }

    /** The player offers the slider's price (F2). */
    public Outcome<HaggleStep> offer(TurnRef turn, long rupees) {
        if (!game.isCurrent(turn)) {
            return Outcome.rejected(Rejected.STALE_TURN);
        }
        Haggle haggle = game.state().day().haggle();
        return haggle == null ? Outcome.<HaggleStep>rejected(Rejected.NOT_AVAILABLE) : offerNow(haggle, rupees);
    }

    /** A quick chip: its offer at once, with no second tap (F2 AC10), at the price it shows. */
    public Outcome<HaggleStep> quick(TurnRef turn, HaggleView.Quick chip) {
        if (!game.isCurrent(turn)) {
            return Outcome.rejected(Rejected.STALE_TURN);
        }
        Haggle haggle = game.state().day().haggle();
        if (haggle == null) {
            return Outcome.rejected(Rejected.NOT_AVAILABLE);
        }
        Side side = Side.of(game.state().day().visit(haggle.visitId()).direction());
        Check.arg(QuickButtons.isChip(side, chip.percent()), "there's no " + chip.percent() + "% chip");
        return offerNow(haggle, QuickButtons.priceFor(side, chip.percent(), haggle.tablePrice(), game.pack().steps()));
    }

    /** The player takes the price on the table. */
    public Outcome<HaggleStep> accept(TurnRef turn) {
        if (!game.isCurrent(turn)) {
            return Outcome.rejected(Rejected.STALE_TURN);
        }
        Haggle haggle = game.state().day().haggle();
        if (haggle == null) {
            return Outcome.rejected(Rejected.NOT_AVAILABLE);
        }
        Visit visit = game.state().day().visit(haggle.visitId());
        Rejected refused = HaggleRules.refuseAccept(visit, haggle, game.wallet().cash());
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        return settle(visit, HaggleRules.accept(visit, haggle));
    }

    /** "Last price?": the customer names a firm price, once per haggle (DR13; F2 AC6). */
    public Outcome<HaggleStep> askLastPrice(TurnRef turn) {
        if (!game.isCurrent(turn)) {
            return Outcome.rejected(Rejected.STALE_TURN);
        }
        Haggle haggle = game.state().day().haggle();
        if (haggle == null) {
            return Outcome.rejected(Rejected.NOT_AVAILABLE);
        }
        Rejected refused = HaggleRules.refuseLastPrice(haggle);
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        Visit visit = game.state().day().visit(haggle.visitId());
        return settle(visit, HaggleRules.lastPrice(visit, haggle, personalityOf(visit), game.pack().steps()));
    }

    /**
     * The player walks away (F2 AC7, AC8): the customer may call them back once, and the haggle goes on (DR14);
     * otherwise it ends, with a Lesson.
     */
    public Outcome<HaggleStep> walkAway(TurnRef turn) {
        if (!game.isCurrent(turn)) {
            return Outcome.rejected(Rejected.STALE_TURN);
        }
        Haggle haggle = game.state().day().haggle();
        if (haggle == null) {
            return Outcome.rejected(Rejected.NOT_AVAILABLE);
        }
        Visit visit = game.state().day().visit(haggle.visitId());
        return settle(visit, HaggleRules.playerWalksAway(visit, haggle, personalityOf(visit), game.pack().steps(),
                game.state().rng()));
    }

    /**
     * Continue, after a deal result or a Lesson: it's dismissed, and the game is back at the stall, where the
     * player chooses whom to serve next (F6 AC3). The line was topped up as the haggle ended; it's topped up again
     * here, which changes nothing in play, so a loaded save with nobody waiting still has customers. After the
     * day's last customer, the day ends (DR40). A hint on the result goes with it: on a card it's a line, and
     * Continue is its "Got it" (F1; DESIGN §2.7, row 10).
     */
    public Outcome<StallStep> continueToNext(TurnRef turn) {
        if (!game.isCurrent(turn)) {
            return Outcome.rejected(Rejected.STALE_TURN);
        }
        if (game.state().owed().isEmpty()) {
            return Outcome.rejected(Rejected.NOT_AVAILABLE);
        }
        String hint = game.step().hintId();
        if (hint != null) {
            game.state().noteHintSeen(hint);
        }
        game.state().dismissOwed();
        Customers.arrive(game.state(), game.pack());
        StallCommands.endIfOver(game.state());
        game.commit();
        return Outcome.ok(game.stallStep(null));
    }

    private Outcome<HaggleStep> offerNow(Haggle haggle, long rupees) {
        Visit visit = game.state().day().visit(haggle.visitId());
        ContentPack pack = game.pack();
        Rejected refused = HaggleRules.refuseOffer(visit, haggle, pack.steps(), rupees, game.wallet().cash());
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        CustomerTypeDef type = pack.customerType(visit.customerTypeId());
        boolean loved = type.loves(game.itemOf(visit).categoryId());
        return settle(visit, HaggleRules.respond(visit, haggle, personalityOf(visit), loved, pack.steps(), rupees));
    }

    private PersonalityDef personalityOf(Visit visit) {
        ContentPack pack = game.pack();
        return pack.personality(pack.customerType(visit.customerTypeId()).personalityId());
    }

    /**
     * Settles the round's effects across features, then makes the command's one commit. A counter changes
     * nothing more. When the haggle ends, reputation moves first (bad faith, or a fair deal: F8), and only the
     * next customer reads it (DR23). A deal moves the cash and the item: bought into the godown, or sold out of
     * it, the day's first sale being its bohni, and a sale's profit fills the goal bar (F7). A walk-away frees
     * the item a buyer wanted. Then customers arrive from the day's plan to fill the stall's line (DR40), so the
     * result can say who waits, and a buyer may ask for what was just bought.
     */
    private Outcome<HaggleStep> settle(Visit visit, Response response) {
        if (response.kind() != Response.Kind.COUNTER) {
            GameState state = game.state();
            Haggle haggle = state.day().haggle();
            boolean deal = response.kind() == Response.Kind.DEAL;
            Tuning.Reputation numbers = game.pack().tuning().reputation();
            boolean badFaith = BadFaith.in(visit, haggle);
            int change = badFaith || deal
                    ? Reputation.change(state.player(), badFaith ? numbers.badFaith() : numbers.fairDeal()) : 0;
            String reason = change == 0 ? null
                    : badFaith ? LineId.REPUTATION_LOWBALLED_COLLECTOR : LineId.REPUTATION_FAIR_DEAL;
            state.day().endHaggle();
            if (deal) {
                DealRecord record = visit.direction() == Direction.SELLS ? bought(visit, response.price(), change,
                        reason) : sold(visit, response.price(), change, reason);
                state.day().recordDeal(record);
                state.stats().noteDeal();
                state.owe(OwedResult.deal(record.seq()));
            } else {
                if (visit.direction() == Direction.BUYS) {
                    state.godown().release(visit.wantsItemId());
                }
                state.owe(OwedResult.lesson(visit.id(), response.lessonLineId(), change, reason));
            }
            Customers.arrive(state, game.pack());
        }
        game.commit();
        return Outcome.ok(game.step());
    }

    /**
     * The player bought what a seller brought: paid for, and into the godown at what it cost. The deal keeps the
     * item's market price, for its result (F2 AC5).
     */
    private DealRecord bought(Visit visit, long price, int change, String reason) {
        GameState state = game.state();
        boolean paid = game.wallet().payForPurchase(price).isOk();
        Check.state(paid, "the price was checked against cash before the round (DR2)");
        int day = state.player().dayNumber();
        long market = VisitFactory.worth(game.pack().item(visit.itemDefId()), visit.brings().condition(),
                game.pack().tuning());
        OwnedItem item = OwnedItem.bought(state.takeId(), visit.brings(), price, day);
        state.godown().add(item);
        new Display(state.godown(), game.pack().tuning().stall().displaySlots()).autoDisplay(item.id());
        return new DealRecord(state.takeId(), visit.id(), visit.itemDefId(), Direction.SELLS, price, price, null,
                change, reason, visit.walkAway(), market, day);
    }

    /**
     * The player sold a buyer the item reserved for them: paid, out of the godown, and bohni is done. A profit
     * fills the goal bar (F7). The deal keeps the item's market price, which leaves with the item otherwise.
     */
    private DealRecord sold(Visit visit, long price, int change, String reason) {
        GameState state = game.state();
        game.wallet().receiveForSale(price);
        OwnedItem item = state.godown().removeSold(visit.wantsItemId(), visit.id());
        state.day().noteSale();
        long profit = Money.subtract(price, item.paid());
        Goal.addSaleProfit(state.player(), profit);
        long market = VisitFactory.worth(game.pack().item(item.itemDefId()), item.condition(), game.pack().tuning());
        return new DealRecord(state.takeId(), visit.id(), item.itemDefId(), Direction.BUYS, price, item.paid(),
                profit, change, reason, visit.walkAway(), market, state.player().dayNumber());
    }
}
