package io.github.rameshkumark24.bazaarboss.logic.haggle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import io.github.rameshkumark24.bazaarboss.logic.stock.InspectView;
import io.github.rameshkumark24.bazaarboss.logic.testing.Haggles;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** The price the game suggests first is never a loss against the market (F2 AC14; K54), and never costs reputation. */
class FirstOfferTest {

    private static final BazaarSteps STEPS = Haggles.STEPS;
    private static final ItemDef LAMP = Haggles.PACK.item(Packs.BRASS_LAMP);
    private static final long RICH = 1_000_000;

    static Stream<Arguments> everyTypeAndDirection() {
        return Haggles.everyTypeAndDirection().stream().map(Arguments::of);
    }

    @ParameterizedTest
    @MethodSource("everyTypeAndDirection")
    void f2_ac14_itNeverLosesAgainstTheMarket(CustomerTypeDef type, Direction direction) {
        int guarded = 0;
        for (long seed = 1; seed <= 300; seed++) {
            Visit visit = Haggles.fromSeed(type, direction, seed);
            HaggleView view = view(visit, Haggles.opened(visit), RICH);
            long start = view.startingOffer();
            String where = type.id() + " " + direction + " seed " + seed + ": " + start + ", market "
                    + view.marketPrice();
            assertTrue(STEPS.isOnGrid(start), where);
            assertTrue(start >= view.offerMin() && start <= view.offerMax(), where);
            assertFalse(view.lowball(start), where);
            if (visit.patience() <= 1) {
                continue;
            }
            if (view.buying() && start > view.marketPrice()) {
                assertTrue(view.lowball(STEPS.previous(start)), where + ": higher than it needs to be");
                guarded++;
            } else {
                assertTrue(view.buying() ? start <= view.marketPrice() : start >= view.marketPrice(), where);
            }
        }
        assertEquals(direction == Direction.SELLS && type.loves(LAMP.categoryId()), guarded > 0,
                "only a collector's loved item can start above the market price: " + guarded);
    }

    /** F2's −25% and +25% stay where they already beat the market. */
    @Test
    void aBiggerQuickOfferThatBeatsTheMarket_isWhereItStarts() {
        assertEquals(375, start(seller(), 560, RICH));
        assertEquals(350, start(seller(), 350, RICH), "the market price is the better one");
        assertEquals(1_000, start(buyer(), 700, RICH));
        assertEquals(1_200, start(buyer(), 1_200, RICH), "the market price is the better one");
    }

    /** Selling to someone who opens far under the market: the slider reaches it even past twice their price. */
    @Test
    void sellingToALowOpener_theSliderReachesTheMarketPrice() {
        Visit buyer = Haggles.buyer("shrewd_trader", 900, 300, 4, 60);
        HaggleView view = view(buyer, Haggles.opened(buyer), 1_000, RICH);
        assertEquals(1_000, view.offerMax());
        assertEquals(1_000, view.startingOffer());
    }

    /** Phase 12a: with patience for one offer left, it starts where Offer straight away never loses the customer. */
    @Test
    void withPatienceForOneOffer_itStartsNearestTheirPrice() {
        Visit seller = Haggles.seller(300, 500, 1, 60);
        HaggleView buying = view(seller, Haggles.opened(seller), 350, RICH);
        assertEquals(buying.offerMax(), buying.startingOffer());
        Visit buyer = Haggles.buyer("shrewd_trader", 900, 500, 1, 60);
        HaggleView selling = view(buyer, Haggles.opened(buyer), 900, RICH);
        assertEquals(selling.offerMin(), selling.startingOffer());
    }

    /** K8: short of cash it starts at all the player can pay, and with no offer to make there's no start. */
    @Test
    void shortOfCash_itStartsAtAllThePlayerCanPay() {
        assertEquals(200, start(seller(), 560, 200));
        assertEquals(0, start(seller(), 560, 0), "no cash, no offer");
    }

    /** F2: after the first, it starts at the player's own last price, whatever the market is. */
    @Test
    void afterTheFirstOffer_itStartsAtThePlayersLastPrice() {
        Visit seller = seller();
        Haggle haggle = Haggles.opened(seller);
        Haggles.respond(seller, haggle, 400);
        assertEquals(400, view(seller, haggle, 350, RICH).startingOffer());
    }

    /** F22: the warning comes before the lowball that costs reputation (DR22), and only for it. */
    @Test
    void aLowball_isWhatCostsReputation() {
        CustomerTypeDef collector = Haggles.PACK.customerType("antique_collector");
        for (long seed = 1; seed <= 60; seed++) {
            Visit visit = Haggles.fromSeed(collector, Direction.SELLS, seed);
            HaggleView view = view(visit, Haggles.opened(visit), RICH);
            for (long offer = view.offerMin(); offer <= view.offerMax(); offer = STEPS.next(offer)) {
                Visit again = Haggles.fromSeed(collector, Direction.SELLS, seed);
                Haggle haggle = Haggles.opened(again);
                Haggles.respond(again, haggle, offer);
                boolean cost = haggle.offers().size() > 1
                        && LineId.REASON_INSULT_LOVED.equals(haggle.offers().get(1).reasonId());
                assertEquals(cost, view.lowball(offer), "seed " + seed + ", offering " + offer);
            }
        }
        Visit seller = seller();
        assertFalse(view(seller, Haggles.opened(seller), 560, RICH).lowball(1), "an insult, but it costs nothing");
        Visit selling = Haggles.fromSeed(collector, Direction.BUYS, 1);
        assertFalse(view(selling, Haggles.opened(selling), RICH).lowball(1), "the player is selling");
    }

    /** F2: what the player paid shows while they sell, a gift as ₹0, and never while they buy. */
    @Test
    void whatThePlayerPaid_isOnlyThereWhileTheySell() {
        Visit seller = seller();
        assertEquals(Goods.NOT_THEIRS, view(seller, Haggles.opened(seller), 560, RICH).paid());
        assertEquals(420, selling(420).paid());
        assertEquals(0, selling(0).paid());
    }

    private static HaggleView selling(long paid) {
        Visit buyer = buyer();
        CustomerTypeDef type = Haggles.PACK.customerType(buyer.customerTypeId());
        InspectView inspect = InspectView.of(LAMP, 3, null, Collections.<String>emptyList(),
                HaggleRules.INSPECT_PATIENCE);
        return HaggleView.of(buyer, Haggles.opened(buyer), Meeting.of(type, buyer.id()), Haggles.personalityOf(buyer),
                Goods.owned(LAMP, inspect, 560, paid, false), STEPS, RICH, false);
    }

    /** Asks ₹500 for a lamp. */
    private static Visit seller() {
        return Haggles.seller(300, 500, 4, 60);
    }

    /** Offers ₹800 for the player's. */
    private static Visit buyer() {
        return Haggles.buyer("shrewd_trader", 900, 800, 4, 60);
    }

    private static long start(Visit visit, long marketPrice, long cash) {
        return view(visit, Haggles.opened(visit), marketPrice, cash).startingOffer();
    }

    /** At the market price the game itself would show for this visit's lamp. */
    private static HaggleView view(Visit visit, Haggle haggle, long cash) {
        int condition = visit.brings() == null ? 3 : visit.brings().condition();
        return view(visit, haggle, VisitFactory.worth(LAMP, condition, Haggles.PACK.tuning()), cash);
    }

    private static HaggleView view(Visit visit, Haggle haggle, long marketPrice, long cash) {
        return HaggleView.of(visit, haggle, Haggles.PACK.customerType(visit.customerTypeId()),
                Haggles.personalityOf(visit), LAMP, 3, marketPrice, STEPS, cash);
    }
}
