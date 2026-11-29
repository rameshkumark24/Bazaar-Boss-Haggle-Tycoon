package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.WalkedAway;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * What the haggle screen shows now (LLD §3.1): exactly one of a haggle in progress, a deal result, or a
 * walk-away. It carries the turn it answers, which the screen sends with its next command (IN-1), and the
 * player's cash for the top bar.
 */
public final class HaggleStep {

    private final TurnRef turn;
    private final long cash;
    private final HaggleView haggle;
    private final DealResult deal;
    private final WalkedAway walkedAway;

    private HaggleStep(TurnRef turn, long cash, HaggleView haggle, DealResult deal, WalkedAway walkedAway) {
        Check.arg((haggle != null ? 1 : 0) + (deal != null ? 1 : 0) + (walkedAway != null ? 1 : 0) == 1,
                "a step is exactly one of a haggle, a deal result or a walk-away");
        this.turn = turn;
        this.cash = cash;
        this.haggle = haggle;
        this.deal = deal;
        this.walkedAway = walkedAway;
    }

    static HaggleStep ofHaggle(TurnRef turn, long cash, HaggleView haggle) {
        return new HaggleStep(turn, cash, haggle, null, null);
    }

    static HaggleStep ofDeal(TurnRef turn, long cash, DealResult deal) {
        return new HaggleStep(turn, cash, null, deal, null);
    }

    static HaggleStep ofWalkedAway(TurnRef turn, long cash, WalkedAway walkedAway) {
        return new HaggleStep(turn, cash, null, null, walkedAway);
    }

    public TurnRef turn() {
        return turn;
    }

    public long cash() {
        return cash;
    }

    /** The haggle in progress, or null. */
    public HaggleView haggle() {
        return haggle;
    }

    /** The deal result owed to the player, or null. */
    public DealResult deal() {
        return deal;
    }

    /** The walk-away's Lesson owed to the player, or null. */
    public WalkedAway walkedAway() {
        return walkedAway;
    }
}
