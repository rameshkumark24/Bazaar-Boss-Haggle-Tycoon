package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.Reveal;
import io.github.rameshkumark24.bazaarboss.logic.auction.RevealRules;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.stock.Display;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItemView;
import io.github.rameshkumark24.bazaarboss.logic.stock.ScrapRules;
import java.util.ArrayList;
import java.util.List;

/**
 * The won lot's commands (PRD F5; TRD §5.2; Phase 18): the gunny bag empties item by item, then Sort. Each takes the
 * turn the screen last saw: an older one returns {@link Rejected#STALE_TURN} and changes nothing (IN-1). Each item
 * is one commit as it comes out, so a kill mid-reveal keeps what's out and goes on with the rest (F5, "when it
 * fails").
 */
public final class RevealCommands {

    private final Game game;

    RevealCommands(Game game) {
        this.game = game;
    }

    /** What the Reveal or Sort shows now, or null: no won lot is waiting. A query: it commits nothing. */
    public RevealStep current() {
        return game.revealing() ? step() : null;
    }

    /** The lot's next item comes out of the bag, into the godown. */
    public Outcome<RevealStep> next(TurnRef turn) {
        Rejected refused = refuseReveal(turn);
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        out(RevealRules.costs(auction(), game.pack()));
        game.commit();
        return Outcome.ok(step());
    }

    /** Back, on the Reveal (F5 AC10): every item left comes out at once, in one commit. */
    public Outcome<RevealStep> all(TurnRef turn) {
        Rejected refused = refuseReveal(turn);
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        long[] costs = RevealRules.costs(auction(), game.pack());
        while (!reveal().allOut(auction().lot())) {
            out(costs);
        }
        game.commit();
        return Outcome.ok(step());
    }

    /**
     * The Sort list is decided (F5 AC6): these of the lot's items go for scrap, at once, and the rest are kept, on
     * display where a slot is free (F6 AC8), in the order they came out. Naming none keeps everything, which is what
     * back does (AC10). Then the morning goes on at the stall.
     *
     * @param scrapIds the items marked, each of this lot's
     */
    public Outcome<StallStep> sort(TurnRef turn, List<Long> scrapIds) {
        if (!game.isCurrent(turn)) {
            return Outcome.rejected(Rejected.STALE_TURN);
        }
        GameState state = game.state();
        if (!game.revealing() || !reveal().allOut(auction().lot()) || !reveal().itemIds().containsAll(scrapIds)
                || !ScrapRules.canScrap(state.godown(), scrapIds)) {
            return Outcome.rejected(Rejected.NOT_AVAILABLE);
        }
        if (!scrapIds.isEmpty()) {
            game.stock().scrapNow(scrapIds);
        }
        Display display = new Display(state.godown(), game.pack().tuning().stall().displaySlots());
        for (long id : reveal().itemIds()) {
            if (!scrapIds.contains(id)) {
                display.autoDisplay(id);
            }
        }
        state.day().endReveal();
        game.commit();
        return Outcome.ok(game.stall().current());
    }

    /**
     * One item out: in the godown at its share of the lot's price (F5 AC5), and found if its kind is new (F4). It
     * isn't on display yet: that's for what the player keeps (F6 AC8).
     */
    private void out(long[] costs) {
        GameState state = game.state();
        int index = reveal().outCount();
        OwnedItem owned = OwnedItem.bought(state.takeId(), auction().lot().items().get(index), costs[index],
                state.player().dayNumber());
        state.godown().add(owned);
        state.records().discover(owned.itemDefId());
        reveal().out(owned.id());
    }

    private RevealStep step() {
        List<OwnedItemView> items = new ArrayList<>();
        for (long id : reveal().itemIds()) {
            OwnedItem item = game.state().godown().item(id);
            items.add(OwnedItemView.of(game.pack().item(item.itemDefId()), item));
        }
        return new RevealStep(game.turn(), game.state().player().cash(), auction().lot().size(), items);
    }

    /** Why nothing more can come out of the bag now, or null. */
    private Rejected refuseReveal(TurnRef turn) {
        if (!game.isCurrent(turn)) {
            return Rejected.STALE_TURN;
        }
        return !game.revealing() || reveal().allOut(auction().lot()) ? Rejected.NOT_AVAILABLE : null;
    }

    private Reveal reveal() {
        return game.state().day().reveal();
    }

    private Auction auction() {
        return game.state().day().auction();
    }
}
