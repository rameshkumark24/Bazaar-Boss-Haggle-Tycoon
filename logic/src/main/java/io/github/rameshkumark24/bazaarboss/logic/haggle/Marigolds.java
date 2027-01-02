package io.github.rameshkumark24.bazaarboss.logic.haggle;

/**
 * How well a deal was bargained, in marigolds, 0 to {@link #MOST} (PRD F23; Phase 30e): how much of what lay between
 * the market price and the price they'd have gone to the player won. It's worked out from a finished deal alone, whose
 * result shows every price in it, so it gives nothing away (DR7) and the save holds nothing new.
 */
public final class Marigolds {

    public static final int MOST = 3;

    /** Within this share of their limit, a deal was at it: 3%. */
    private static final int AT_THE_LIMIT_PERCENT = 3;
    /** This share of what there was to win, or more, is two marigolds; this one is three. */
    private static final int TWO_PERCENT = 50;
    private static final int THREE_PERCENT = 90;

    private Marigolds() {
    }

    /**
     * None for a deal that gave something away: bought for more than it's worth, or sold for less than it's worth and
     * at no profit. One for a sale at a profit for less than it's worth. Otherwise it's the bargaining alone that counts:
     * an item the player had overpaid for can still be sold brilliantly. Where their limit was no better than the market,
     * a price as good as the market's is all there was to win.
     *
     * @param market what the item was worth as the deal was made, ₹: a found-out fake's scrap value
     * @param limit the price they'd have gone to, ₹
     * @param cost what the item had cost the player, ₹; what they bought it for, when they bought
     */
    public static int of(boolean bought, long price, long market, long limit, long cost) {
        long won = bought ? market - price : price - market;
        long toWin = bought ? market - limit : limit - market;
        if (won < 0) {
            return !bought && price > cost ? 1 : 0;
        }
        if (won >= toWin || atTheLimit(price, limit) || won * 100 >= toWin * THREE_PERCENT) {
            return MOST;
        }
        return won * 100 >= toWin * TWO_PERCENT ? 2 : 1;
    }

    /** Whether a deal closed at the customer's limit, or so near that nobody would haggle over the rest. */
    public static boolean atTheLimit(long price, long limit) {
        return Math.abs(price - limit) * 100 <= limit * AT_THE_LIMIT_PERCENT;
    }
}
