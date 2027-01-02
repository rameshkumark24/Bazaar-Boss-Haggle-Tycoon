package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ReputationTuning;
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
import io.github.rameshkumark24.bazaarboss.logic.records.RegularMemory;
import io.github.rameshkumark24.bazaarboss.logic.stock.Clues;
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
        return game.steps().haggle();
    }

    /** The player offers the slider's price (F2). */
    public Outcome<HaggleStep> offer(TurnRef turn, long rupees) {
        Rejected notNow = refuseInHaggle(turn);
        return notNow != null ? Outcome.<HaggleStep>rejected(notNow)
                : offerNow(game.state().day().haggle(), rupees);
    }

    /** A quick chip: its offer at once, with no second tap (F2 AC10), at the price it shows. */
    public Outcome<HaggleStep> quick(TurnRef turn, HaggleView.Quick chip) {
        Rejected notNow = refuseInHaggle(turn);
        if (notNow != null) {
            return Outcome.rejected(notNow);
        }
        Haggle haggle = game.state().day().haggle();
        Side side = Side.of(game.state().day().visit(haggle.visitId()).direction());
        Check.arg(QuickButtons.isChip(side, chip.percent()), "there's no " + chip.percent() + "% chip");
        return offerNow(haggle, QuickButtons.priceFor(side, chip.percent(), haggle.tablePrice(), game.pack().steps()));
    }

    /** The player takes the price on the table. */
    public Outcome<HaggleStep> accept(TurnRef turn) {
        Rejected notNow = refuseInHaggle(turn);
        if (notNow != null) {
            return Outcome.rejected(notNow);
        }
        Haggle haggle = game.state().day().haggle();
        Visit visit = game.state().day().visit(haggle.visitId());
        Rejected refused = refuseBuying(visit);
        if (refused == null) {
            refused = HaggleRules.refuseAccept(visit, haggle, game.wallet().cash());
        }
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        return settle(visit, HaggleRules.accept(visit, haggle));
    }

    /** "Last price?": the customer names a firm price, once per haggle (DR13; F2 AC6). */
    public Outcome<HaggleStep> askLastPrice(TurnRef turn) {
        Rejected notNow = refuseInHaggle(turn);
        if (notNow != null) {
            return Outcome.rejected(notNow);
        }
        Haggle haggle = game.state().day().haggle();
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
        Rejected notNow = refuseInHaggle(turn);
        if (notNow != null) {
            return Outcome.rejected(notNow);
        }
        Haggle haggle = game.state().day().haggle();
        Visit visit = game.state().day().visit(haggle.visitId());
        return settle(visit, HaggleRules.playerWalksAway(visit, haggle, personalityOf(visit), game.pack().steps(),
                game.state().rng()));
    }

    /**
     * Inspect's "Look closer", mid-haggle (PRD F4; Q4): the item's next clue is found, in its own order, and the
     * customer waits for a point of patience. The last point ends the haggle: they walk away, with its Lesson
     * (HE-12). With every clue found, there's nothing more to look at: {@link Rejected#NOT_AVAILABLE}.
     */
    public Outcome<HaggleStep> inspect(TurnRef turn) {
        Rejected notNow = refuseInHaggle(turn);
        if (notNow != null) {
            return Outcome.rejected(notNow);
        }
        Haggle haggle = game.state().day().haggle();
        Visit visit = game.state().day().visit(haggle.visitId());
        ItemDef item = game.steps().itemOf(visit);
        Long wanted = visit.wantsItemId();
        boolean found = wanted == null ? Clues.inspect(item, visit.brings()) != null
                : Clues.inspect(item, game.state().godown().item(wanted)) != null;
        if (!found) {
            return Outcome.rejected(Rejected.NOT_AVAILABLE);
        }
        return settle(visit, HaggleRules.inspected(visit, haggle));
    }

    /**
     * Continue, after a deal result or a Lesson: it's dismissed, and the game is back at the stall, where the
     * player chooses whom to serve next (F6 AC3). The line was topped up as the haggle ended; it's topped up again
     * here, which changes nothing in play, so a loaded save with nobody waiting still has customers. After the
     * day's last customer, the day ends (DR40). A hint on the result goes with it: on a card it's a line, and
     * Continue is its "Got it" (F1; DESIGN §2.7, row 10). After a new game's first seller left without a deal, the
     * second one's haggle opens at once instead (EF-1; Phase 22): the step says it's haggling.
     */
    public Outcome<StallStep> continueToNext(TurnRef turn) {
        if (!game.isCurrent(turn)) {
            return Outcome.rejected(Rejected.STALE_TURN);
        }
        if (!game.haggleResultOwed()) {
            return Outcome.rejected(Rejected.NOT_AVAILABLE);
        }
        String hint = game.steps().haggle().hintId();
        if (hint != null) {
            game.state().noteHintSeen(hint);
        }
        game.state().dismissOwed();
        if (!Customers.serveTheSecondSeller(game.state(), game.pack())) {
            Customers.arrive(game.state(), game.pack());
            StallCommands.endIfOver(game.state(), game.pack());
        }
        game.commit();
        return Outcome.ok(game.steps().stall(null));
    }

    private Outcome<HaggleStep> offerNow(Haggle haggle, long rupees) {
        Visit visit = game.state().day().visit(haggle.visitId());
        ContentPack pack = game.pack();
        Rejected refused = refuseBuying(visit);
        if (refused == null) {
            refused = HaggleRules.refuseOffer(visit, haggle, pack.steps(), rupees, game.wallet().cash());
        }
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        CustomerTypeDef type = pack.customerType(visit.customerTypeId());
        boolean loved = type.loves(game.steps().itemOf(visit).categoryId());
        return settle(visit, HaggleRules.respond(visit, haggle, personalityOf(visit), loved, pack.steps(), rupees));
    }

    /**
     * Why a command given in a haggle can't run, or null when it can: the screen showed an older turn (IN-1), or no
     * haggle is open. The stall's twin is {@link Game#refuseAtStall}.
     */
    private Rejected refuseInHaggle(TurnRef turn) {
        return !game.isCurrent(turn) ? Rejected.STALE_TURN
                : game.state().day().haggle() == null ? Rejected.NOT_AVAILABLE : null;
    }

    /** Buying needs room in the godown (HE-8): every price offered might be taken. */
    private Rejected refuseBuying(Visit visit) {
        return HaggleRules.refuseBuying(visit, game.pack().tuning().godownFull(game.state().godown().items().size()));
    }

    private PersonalityDef personalityOf(Visit visit) {
        ContentPack pack = game.pack();
        return pack.personality(pack.customerType(visit.customerTypeId()).personalityId());
    }

    /**
     * Settles the round's effects across features, then makes the command's one commit. A counter changes
     * nothing more. When the haggle ends, reputation moves first (bad faith, or a fair deal: F8), and only the
     * next customer reads it (DR23). Bad faith is a lowballed collector, or a found-out fake sold above its scrap
     * value (DR22). A deal moves the cash and the item: bought into the godown, or sold out of
     * it, the day's first sale being its bohni, and a sale's profit fills the goal bar (F7). A walk-away frees
     * the item a buyer wanted. Then customers arrive from the day's plan to fill the stall's line (DR40), so the
     * result can say who waits, and a buyer may ask for what was just bought.
     */
    private Outcome<HaggleStep> settle(Visit visit, Response response) {
        if (response.kind() != Response.Kind.COUNTER) {
            GameState state = game.state();
            Haggle haggle = state.day().haggle();
            boolean deal = response.kind() == Response.Kind.DEAL;
            ReputationTuning numbers = game.pack().tuning().reputation();
            boolean fakeSold = deal && visit.direction() == Direction.BUYS && BadFaith.soldKnownFake(
                    state.godown().item(visit.wantsItemId()).knownFake(), game.steps().itemOf(visit).scrapValue(),
                    response.price());
            boolean badFaith = fakeSold || visit.direction() == Direction.SELLS && BadFaith.in(visit, haggle,
                    knownWorth(visit), game.pack().steps());
            int change = badFaith || deal
                    ? Reputation.change(state.player(), badFaith ? numbers.badFaith() : numbers.fairDeal()) : 0;
            String reason = change == 0 ? null
                    : fakeSold ? LineId.REPUTATION_SOLD_KNOWN_FAKE
                    : badFaith ? LineId.REPUTATION_LOWBALLED_COLLECTOR : LineId.REPUTATION_FAIR_DEAL;
            state.day().endHaggle();
            if (deal) {
                DealRecord record = visit.direction() == Direction.SELLS ? bought(visit, response.price(), change,
                        reason) : sold(visit, response.price(), change, reason);
                state.day().recordDeal(record);
                if (visit.regularId() != null) {
                    state.records().remember(visit.regularId(), new RegularMemory(record.itemDefId(), record.price(),
                            visit.direction() == Direction.BUYS, fakeSold || record.unknownFake(), record.day()));
                }
                state.stats().noteDeal();
                state.owe(OwedResult.deal(record.seq()));
            } else {
                if (visit.direction() == Direction.BUYS) {
                    state.godown().release(visit.wantsItemId());
                }
                state.owe(OwedResult.lesson(visit.id(), response.lessonLineId(), change, reason));
                Customers.secondSellerArrives(state, game.pack());
            }
            Customers.arrive(state, game.pack());
        }
        game.commit();
        return Outcome.ok(game.steps().haggle());
    }

    /**
     * The player bought what a seller brought: paid for, and into the godown at what it cost, with the clues found.
     * The deal keeps the item's market price as the player knew it, for its result (F2 AC5): a found-out fake's is
     * its scrap value.
     */
    private DealRecord bought(Visit visit, long price, int change, String reason) {
        GameState state = game.state();
        boolean paid = game.wallet().payForPurchase(price).isOk();
        Check.state(paid, "the price was checked against cash before the round (DR2)");
        int day = state.player().dayNumber();
        boolean knownFake = visit.brings().knownFake();
        long market = knownWorth(visit);
        OwnedItem item = OwnedItem.bought(state.takeId(), visit.brings(), price, day);
        state.godown().add(item);
        new Display(state.godown(), state.displaySlots(game.pack())).autoDisplay(item.id());
        return new DealRecord(state.takeId(), visit.id(), visit.itemDefId(), Direction.SELLS, price, price, null,
                change, reason, visit.walkAway(), market, knownFake, false, 0, day);
    }

    /** What the item this seller brings is worth, as the player knows it: a found-out fake's is its scrap value. */
    private long knownWorth(Visit seller) {
        return VisitFactory.knownWorth(game.pack().item(seller.itemDefId()), seller.brings().condition(),
                seller.brings().knownFake(), game.pack().tuning());
    }

    /**
     * The player sold a buyer the item reserved for them: paid, out of the godown, and bohni is done. A share goes
     * back to Periyappa while his loan is open (DR3), which leaves the profit as it is. A profit fills the goal bar
     * (F7). The deal keeps the item's market price as the player knew it, which leaves with the item otherwise.
     */
    private DealRecord sold(Visit visit, long price, int change, String reason) {
        GameState state = game.state();
        game.wallet().receiveForSale(price);
        long repaid = game.wallet().repayFromSale(price);
        OwnedItem item = state.godown().removeSold(visit.wantsItemId(), visit.id());
        state.day().noteSale();
        long profit = Money.subtract(price, item.paid());
        Goal.addSaleProfit(state.player(), profit);
        ItemDef def = game.pack().item(item.itemDefId());
        long market = VisitFactory.knownWorth(def, item.condition(), item.knownFake(), game.pack().tuning());
        boolean unknownFake = BadFaith.soldUnknownFake(item.fake(), item.knownFake(), def.scrapValue(), price);
        return new DealRecord(state.takeId(), visit.id(), item.itemDefId(), Direction.BUYS, price, item.paid(),
                profit, change, reason, visit.walkAway(), market, item.knownFake(), unknownFake, repaid,
                state.player().dayNumber());
    }
}
