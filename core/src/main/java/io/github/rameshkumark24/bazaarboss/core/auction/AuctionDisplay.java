package io.github.rameshkumark24.bazaarboss.core.auction;

import io.github.rameshkumark24.bazaarboss.core.app.TapGuard;
import io.github.rameshkumark24.bazaarboss.logic.game.AuctionStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;

/** What {@link AuctionFlow} tells the auction screen: it renders, and decides nothing (LLD §2.3). */
public interface AuctionDisplay extends TapGuard.Display {

    /** The auction as it stands, or its result. Called every frame while it runs, so it changes only what moved. */
    void render(AuctionStep step);

    /** Every frame while it runs: only the time left moved (LLD §6: nothing made per frame). */
    void clock(int peekRemainingMs, int countdownMs);

    /** The Pause card, up or gone: under it the lot is covered (HE-11). */
    void showPause(boolean paused);

    /** "Leave the auction?", up or gone (DR18). */
    void askLeave(boolean asking);

    /** The save's health: the error banner while a commit couldn't be saved (F15 AC4). */
    void saveHealth(SaveHealth health);
}
