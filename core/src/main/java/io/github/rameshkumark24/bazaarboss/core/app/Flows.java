package io.github.rameshkumark24.bazaarboss.core.app;

import io.github.rameshkumark24.bazaarboss.core.auction.AuctionFlow;
import io.github.rameshkumark24.bazaarboss.core.auction.RevealFlow;
import io.github.rameshkumark24.bazaarboss.core.auction.SortFlow;
import io.github.rameshkumark24.bazaarboss.core.audio.Cue;
import io.github.rameshkumark24.bazaarboss.core.godown.GodownFlow;
import io.github.rameshkumark24.bazaarboss.core.godown.ItemFlow;
import io.github.rameshkumark24.bazaarboss.core.haggle.HaggleFlow;
import io.github.rameshkumark24.bazaarboss.core.kanakku.KanakkuFlow;
import io.github.rameshkumark24.bazaarboss.core.stall.StallFlow;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import java.util.function.Consumer;

/**
 * Every screen's flow, all sharing the one game, and all told of each save (Phase 19a, out of {@link Launch} and
 * {@link Screens}). They're made once, at launch, and outlive the screens (LC-2). A new screen's flow is a line here.
 */
final class Flows {

    final HaggleFlow haggle;
    final StallFlow stall;
    /** The morning's auction (Phase 17), then a won lot coming out of its bag, and to sort (Phase 18). */
    final AuctionFlow auction;
    final RevealFlow reveal;
    final SortFlow sort;
    /** The godown's list, and Inspect of one of the player's own items (Phase 18). */
    final GodownFlow godown;
    final ItemFlow item;
    /** The day's end (Phase 19). */
    final KanakkuFlow kanakku;
    private final ScreenFlow<?>[] all;

    /** @param results the writer's answers: the game hears each once, then each flow (Phase 15a) */
    Flows(Game game, SaveResults results) {
        haggle = new HaggleFlow(game);
        stall = new StallFlow(game);
        auction = new AuctionFlow(game);
        reveal = new RevealFlow(game);
        sort = new SortFlow(game);
        godown = new GodownFlow(game);
        item = new ItemFlow(game);
        kanakku = new KanakkuFlow(game);
        all = new ScreenFlow<?>[] {haggle, stall, auction, reveal, sort, godown, item, kanakku};
        results.connect(game, all);
    }

    /** Who hears every flow's moments (F14; Phase 23). */
    void onCue(Consumer<Cue> action) {
        for (ScreenFlow<?> flow : all) {
            flow.onCue(action);
        }
    }
}
