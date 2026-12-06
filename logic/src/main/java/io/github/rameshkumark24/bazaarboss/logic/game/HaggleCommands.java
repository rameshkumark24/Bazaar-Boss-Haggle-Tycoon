package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleRules;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.QuickButtons;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Response;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Side;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;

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

    /** Continue, after a deal result or a Lesson: it's dismissed, and the next walk-in seller arrives (decision E). */
    public Outcome<HaggleStep> continueToNext(TurnRef turn) {
        if (!game.isCurrent(turn)) {
            return Outcome.rejected(Rejected.STALE_TURN);
        }
        if (game.state().owed().isEmpty()) {
            return Outcome.rejected(Rejected.NOT_AVAILABLE);
        }
        game.state().dismissOwed();
        NewGame.serveNextSeller(game.state(), game.pack());
        game.commit();
        return Outcome.ok(game.step());
    }

    private Outcome<HaggleStep> offerNow(Haggle haggle, long rupees) {
        Visit visit = game.state().day().visit(haggle.visitId());
        ContentPack pack = game.pack();
        Rejected refused = HaggleRules.refuseOffer(visit, haggle, pack.steps(), rupees, game.wallet().cash());
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        CustomerTypeDef type = pack.customerType(visit.customerTypeId());
        boolean loved = type.loves(pack.item(visit.itemDefId()).categoryId());
        return settle(visit, HaggleRules.respond(visit, haggle, personalityOf(visit), loved, pack.steps(), rupees));
    }

    private PersonalityDef personalityOf(Visit visit) {
        ContentPack pack = game.pack();
        return pack.personality(pack.customerType(visit.customerTypeId()).personalityId());
    }

    /** Settles the round's effects across features, then makes the command's one commit. */
    private Outcome<HaggleStep> settle(Visit visit, Response response) {
        GameState state = game.state();
        if (response.kind() == Response.Kind.DEAL) {
            Check.state(visit.direction() == Direction.SELLS, "the game serves buyers once it holds stock (item 4)");
            boolean paid = game.wallet().payForPurchase(response.price()).isOk();
            Check.state(paid, "the price was checked against cash before the round (DR2)");
            DealRecord deal = new DealRecord(state.takeId(), visit.id(), visit.itemDefId(), visit.direction(),
                    response.price(), response.price(), null, 0, visit.walkAway(), state.player().dayNumber());
            state.day().recordDeal(deal);
            state.day().endHaggle();
            state.stats().noteDeal();
            state.owe(OwedResult.deal(deal.seq()));
        } else if (response.kind() == Response.Kind.WALK) {
            state.day().endHaggle();
            state.owe(OwedResult.lesson(response.lessonLineId()));
        }
        game.commit();
        return Outcome.ok(game.step());
    }
}
