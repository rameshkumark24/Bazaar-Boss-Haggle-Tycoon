package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.auction.Reveal;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.stock.Clues;
import io.github.rameshkumark24.bazaarboss.logic.stock.Display;
import io.github.rameshkumark24.bazaarboss.logic.stock.GodownView;
import io.github.rameshkumark24.bazaarboss.logic.stock.InspectView;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItemView;
import io.github.rameshkumark24.bazaarboss.logic.stock.ScrapRules;
import java.util.List;

/**
 * The godown's commands (PRD F9; TRD §5.2; Phase 18): its list, a free look at one of the player's own items, and
 * scrap. The display is the stall's ({@link StallCommands}). Each command takes the turn the screen last saw: an
 * older one returns {@link Rejected#STALE_TURN} and changes nothing (IN-1).
 */
public final class StockCommands {

    private final Game game;

    StockCommands(Game game) {
        this.game = game;
    }

    /**
     * What the godown shows now, through this filter and in this order. A query: it commits nothing.
     *
     * @param categoryId the only category to show, or null for every one
     */
    public GodownStep current(String categoryId, GodownView.Order order) {
        GameState state = game.state();
        return new GodownStep(game.turn(), state.player().cash(), GodownView.of(state.godown(), game.pack(),
                categoryId, order, state.records().discovered().size()),
                new Display(state.godown(), state.displaySlots(game.pack())).firstEmpty());
    }

    /** What Inspect shows of this item, or null: it's gone (APP-FLOW §1.8, 4). A query: it commits nothing. */
    public ItemStep item(long itemId) {
        OwnedItem item = game.state().godown().find(itemId);
        if (item == null) {
            return null;
        }
        ItemDef def = game.pack().item(item.itemDefId());
        return new ItemStep(game.turn(), game.state().player().cash(), OwnedItemView.of(def, item),
                InspectView.of(def, item, 0), VisitFactory.knownWorth(def, item.condition(), item.knownFake(),
                        game.pack().tuning()));
    }

    /**
     * Inspect's "Look closer" at the player's own item (F4; Q4): its next clue is found, for nothing. From the
     * godown, or from the Sort list for one of its items. With every clue found there's nothing more to look at.
     */
    public Outcome<ItemStep> inspect(TurnRef turn, long itemId) {
        if (!game.isCurrent(turn)) {
            return Outcome.rejected(Rejected.STALE_TURN);
        }
        OwnedItem item = game.state().godown().find(itemId);
        if (item == null || !(game.atStall() || beingSorted(itemId))
                || Clues.inspect(game.pack().item(item.itemDefId()), item) == null) {
            return Outcome.rejected(Rejected.NOT_AVAILABLE);
        }
        game.commit();
        return Outcome.ok(item(itemId));
    }

    /**
     * These items go for scrap, at once and for good (F9 AC4; DR4). One that has gone, or that a buyer has asked for
     * (HE-7), refuses them all.
     */
    public Outcome<StallStep> scrap(TurnRef turn, List<Long> itemIds) {
        Rejected refused = game.refuseAtStall(turn);
        if (refused == null && (itemIds.isEmpty() || !ScrapRules.canScrap(game.state().godown(), itemIds))) {
            refused = Rejected.NOT_AVAILABLE;
        }
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        scrapNow(itemIds);
        game.commit();
        return Outcome.ok(game.stall().current());
    }

    /** The scrap dealer takes these and pays. It's no sale: nothing fills the goal bar, and bohni waits (HE-2). */
    void scrapNow(List<Long> itemIds) {
        game.wallet().receiveForScrap(ScrapRules.scrap(game.state().godown(), itemIds, game.pack()));
    }

    private boolean beingSorted(long itemId) {
        Reveal reveal = game.state().day().reveal();
        return game.revealing() && reveal.allOut(game.state().day().auction().lot())
                && reveal.itemIds().contains(itemId);
    }
}
