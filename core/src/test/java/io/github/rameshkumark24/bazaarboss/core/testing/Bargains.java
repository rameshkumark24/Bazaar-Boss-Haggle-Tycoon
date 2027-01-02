package io.github.rameshkumark24.bazaarboss.core.testing;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;

/** Finished deals of every worth, for what the deal result makes of them (F23): a brass lamp worth ₹600. */
public final class Bargains {

    private static final String LAMP = "brass_lamp";
    private static final long MARKET = 600;

    private Bargains() {
    }

    /** Bought for this, from someone who would have gone down to {@code limit}. */
    public static DealResult bought(long price, long limit) {
        return result(Direction.SELLS, price, limit, price, null);
    }

    /** Sold for this, to someone who would have gone up to {@code limit}; it cost the player {@code cost}. */
    public static DealResult sold(long price, long limit, long cost) {
        return result(Direction.BUYS, price, limit, cost, price - cost);
    }

    private static DealResult result(Direction direction, long price, long limit, long cost, Long profit) {
        ContentPack pack = Content.pack();
        // They trade both ways, as this helper does.
        CustomerTypeDef type = pack.customerType("shrewd_trader");
        return DealResult.of(new DealRecord(1, 1, LAMP, direction, price, cost, profit, 0, null, limit, MARKET, false,
                false, 0, 1), pack.item(LAMP), type, pack.personality(type.personalityId()), 0);
    }
}
