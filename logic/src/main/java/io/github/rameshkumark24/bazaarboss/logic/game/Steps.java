package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.day.DayPhase;
import io.github.rameshkumark24.bazaarboss.logic.day.DayState;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Goods;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleRules;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.NextCustomerView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.haggle.WalkedAway;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.player.Goal;
import io.github.rameshkumark24.bazaarboss.logic.player.GoalView;
import io.github.rameshkumark24.bazaarboss.logic.player.Loan;
import io.github.rameshkumark24.bazaarboss.logic.player.PlayerState;
import io.github.rameshkumark24.bazaarboss.logic.records.Hints;
import io.github.rameshkumark24.bazaarboss.logic.stock.Display;
import io.github.rameshkumark24.bazaarboss.logic.stock.InspectView;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import java.util.ArrayList;
import java.util.List;

/**
 * What the haggle's screen and the stall show now, made from the state (LLD §3.1; out of {@link Game} since
 * Phase 19a). Queries only: they change nothing and commit nothing. Every other screen's step is made by its own
 * commands.
 */
final class Steps {

    private final Game game;
    private final GameState state;
    private final ContentPack pack;

    Steps(Game game) {
        this.game = game;
        this.state = game.state();
        this.pack = game.pack();
    }

    /**
     * What the haggle screen shows now: a result still owed comes first (LC-3), with who waits at the stall, then
     * the haggle. Every step has the goal bar, and the first-time hint for where the player is, if one is still to
     * show.
     */
    HaggleStep haggle() {
        TurnRef now = game.turn();
        long cash = state.player().cash();
        GoalView goal = goal();
        DayState day = state.day();
        if (game.haggleResultOwed()) {
            OwedResult owed = state.owed().get(0);
            NextCustomerView next = nextCustomer(day);
            boolean lastToday = next == null && day.phase() == DayPhase.TRADING;
            if (owed.kind() == OwedResult.Kind.DEAL) {
                DealRecord deal = day.deal(owed.dealSeq());
                Visit customer = day.visit(deal.visitId());
                HaggleStep.Shared shared = new HaggleStep.Shared(now, cash, goal, hint(Hints.Moment.DEAL));
                CustomerTypeDef type = pack.customerType(customer.customerTypeId());
                return HaggleStep.ofDeal(shared, DealResult.of(deal, pack.item(deal.itemDefId()), type,
                        pack.personality(type.personalityId()), loanLeft()), next, lastToday);
            }
            // The visit that ended: its customer's personality and gender pick the words (F3; CL-1).
            CustomerTypeDef ended = pack.customerType(day.visit(owed.visitId()).customerTypeId());
            HaggleStep.Shared shared = new HaggleStep.Shared(now, cash, goal, hint(Hints.Moment.LESSON));
            return HaggleStep.ofWalkedAway(shared, WalkedAway.of(pack.personality(ended.personalityId()),
                    ended.gender(), owed.visitId(), owed.lessonLineId(), owed.reputationDelta(),
                    owed.reputationReasonId()), next, lastToday);
        }
        Haggle open = day.haggle();
        Check.state(open != null, "the haggle screen shows a result or a haggle; at the stall, ask the stall");
        Visit visit = day.visit(open.visitId());
        CustomerTypeDef type = pack.customerType(visit.customerTypeId());
        ItemDef item = itemOf(visit);
        InspectView inspect = inspectOf(visit, item);
        HaggleView view = HaggleView.of(visit, open, Regulars.meeting(state, pack, visit),
                pack.personality(type.personalityId()), goodsOf(visit, item, inspect, type.loves(item.categoryId())),
                pack.steps(), cash, pack.tuning().godownFull(state.godown().items().size()));
        return HaggleStep.ofHaggle(new HaggleStep.Shared(now, cash, goal, haggleHint(view, open)), view);
    }

    /** The open haggle's hint. "Last price?" is explained only while it can still be tapped: it's once a haggle (DR13). */
    private String haggleHint(HaggleView view, Haggle open) {
        String hint = hint(!view.buying() ? Hints.Moment.SELLING
                : state.stats().anyDeal() ? Hints.Moment.BUYING_AGAIN
                : open.lastPlayerOffer() >= 0 ? Hints.Moment.BUYING_OFFERED : Hints.Moment.BUYING);
        return Hints.LAST_PRICE.equals(hint) && !view.lastPriceAvailable() ? null : hint;
    }

    /** The player's one next goal (F7): the shop, then every item found, then the best deal. */
    GoalView goal() {
        DealRecord best = state.records().bestDealEver();
        return Goal.next(state.player(), pack.tuning().goal(), state.records().discovered().size(),
                pack.items().size(), best == null ? 0 : best.profit());
    }

    /** The hint to show at this moment, if one is still to show (F1). */
    private String hint(Hints.Moment moment) {
        return Hints.next(state.hintsSeen(), moment);
    }

    /** The stall's first-time hint, if one is still to show (F1; EF-1; Phase 22): none while another screen covers it. */
    private String stallHint() {
        DayState day = state.day();
        if (!game.atStall()) {
            return null;
        }
        if (day.phase() == DayPhase.MORNING && !day.auctionDone()) {
            return hint(Hints.Moment.MORNING);
        }
        if (day.phase() == DayPhase.TRADING && !day.waiting().isEmpty()) {
            return hint(state.stats().anyDeal() ? Hints.Moment.STALL : Hints.Moment.STALL_WITHOUT_A_DEAL);
        }
        if (day.phase() == DayPhase.EVENING && !game.kanakkuOpen()) {
            return hint(Hints.Moment.EVENING);
        }
        return null;
    }

    /** The first customer waiting, as a result shows them (F2 AC13), or null: that was the day's last. */
    private NextCustomerView nextCustomer(DayState day) {
        Visit waiting = day.firstWaiting();
        return waiting == null ? null : NextCustomerView.of(waiting, Regulars.nameLineId(state, pack, waiting));
    }

    /** What the stall shows now (PRD F6), with a line to show once, or null. */
    StallStep stall(String noticeLineId) {
        Display display = new Display(state.godown(), state.displaySlots(pack));
        List<StallStep.Slot> slots = new ArrayList<>();
        List<OwnedItem> bySlot = display.slots();
        for (int i = 0; i < bySlot.size(); i++) {
            OwnedItem item = bySlot.get(i);
            slots.add(new StallStep.Slot(i, item == null ? null : itemView(item)));
        }
        List<StallStep.Item> offDisplay = new ArrayList<>();
        for (OwnedItem item : state.godown().items()) {
            if (item.displaySlot() == null) {
                offDisplay.add(itemView(item));
            }
        }
        List<StallStep.Waiting> waiting = new ArrayList<>();
        for (Visit visit : state.day().waiting()) {
            String itemDefId = waitingItemDefId(visit);
            ItemDef wanted = itemDefId == null ? null : pack.item(itemDefId);
            waiting.add(new StallStep.Waiting(visit.id(), NextCustomerView.of(visit,
                    Regulars.nameLineId(state, pack, visit)), itemDefId,
                    wanted == null ? null : wanted.nameLineId(), wanted == null ? null : wanted.artKit()));
        }
        PlayerState player = state.player();
        boolean morning = state.day().phase() == DayPhase.MORNING;
        StallStep.Stock stock = new StallStep.Stock(slots, offDisplay, state.godown().items().size(),
                pack.tuning().godownLimit(), state.records().discovered().size(), pack.items().size());
        return new StallStep(game.turn(), player.cash(), player.reputation(), player.dayNumber(), state.day().phase(),
                goal(), stock, waiting, game.haggling(), !game.atStall(), game.kanakkuOpen(),
                new StallStep.Says(noticeLineId, stallHint()),
                new StallStep.Offers(morning && !state.day().auctionDone(),
                        morning && state.day().auctionDone() && !game.inAuction(), game.comeBack().specialView(),
                        game.comeBack().starterLotView(), game.player().lowCash(), loanLeft()));
    }

    /** What's still to pay back of Periyappa's loan, ₹, or 0: none is open (DR3). */
    private long loanLeft() {
        Loan open = state.player().loan();
        return open == null ? 0 : open.left();
    }

    private StallStep.Item itemView(OwnedItem item) {
        ItemDef def = pack.item(item.itemDefId());
        return new StallStep.Item(item.id(), item.itemDefId(), def.nameLineId(), def.artKit(), item.condition(),
                item.reserved());
    }

    /** What a waiting customer brings, or wants: an item that went shows nothing (HE-7, settled as they're served). */
    private String waitingItemDefId(Visit visit) {
        if (visit.direction() == Direction.SELLS) {
            return visit.itemDefId();
        }
        OwnedItem wanted = state.godown().find(visit.wantsItemId());
        return wanted == null ? null : wanted.itemDefId();
    }

    /** The item a visit is about: what a seller brings, or the godown item a buyer wants. */
    ItemDef itemOf(Visit visit) {
        Long wanted = visit.wantsItemId();
        return pack.item(wanted == null ? visit.itemDefId() : state.godown().item(wanted).itemDefId());
    }

    /** What's haggled over, as the player knows it: what it cost them too, once it's theirs to sell (Phase 30b). */
    private Goods goodsOf(Visit visit, ItemDef item, InspectView inspect, boolean loved) {
        long worth = VisitFactory.knownWorth(item, inspect.condition(), inspect.knownFake(), pack.tuning());
        Long wanted = visit.wantsItemId();
        return wanted == null ? Goods.brought(item, inspect, worth, loved)
                : Goods.owned(item, inspect, worth, state.godown().item(wanted).paid(), loved);
    }

    /** What Inspect shows of a visit's item, mid-haggle: each look costs a point of patience (Q4). */
    InspectView inspectOf(Visit visit, ItemDef item) {
        Long wanted = visit.wantsItemId();
        return wanted == null ? InspectView.of(item, visit.brings(), HaggleRules.INSPECT_PATIENCE)
                : InspectView.of(item, state.godown().item(wanted), HaggleRules.INSPECT_PATIENCE);
    }
}
