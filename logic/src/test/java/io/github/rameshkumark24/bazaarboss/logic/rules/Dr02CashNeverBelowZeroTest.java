package io.github.rameshkumark24.bazaarboss.logic.rules;

import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.PACK;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.STEPS;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.emotional;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.opened;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.seller;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleRules;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.player.PlayerState;
import io.github.rameshkumark24.bazaarboss.logic.player.Wallet;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import org.junit.jupiter.api.Test;

/** DR2: cash never goes below ₹0. No offer, bid or payment above what the player holds. */
class Dr02CashNeverBelowZeroTest {

    @Test
    void dr02_aPaymentAboveCashIsRefused_andChangesNothing() {
        Wallet wallet = new Wallet(new PlayerState(100, 50, "stall", 1, 0, false));
        assertEquals(Rejected.OVER_CASH, wallet.payForPurchase(101).reason());
        assertEquals(100, wallet.cash());
        assertEquals(0, wallet.payForPurchase(100).view().longValue());
    }

    @Test
    void dr02_offersAndAcceptsAboveCashAreRefused() {
        Visit visit = seller(400, 800, 4, 20);
        Haggle haggle = opened(visit);
        assertEquals(Rejected.OVER_CASH, HaggleRules.refuseOffer(visit, haggle, STEPS, 500, 450));
        assertEquals(Rejected.OVER_CASH, HaggleRules.refuseAccept(visit, haggle, 799));
    }

    @Test
    void dr02_theSliderAndTheChipsStopAtCash() {
        Visit visit = seller(400, 800, 4, 20);
        HaggleView view = HaggleView.of(visit, opened(visit), PACK.customerType(Packs.WALK_IN_SELLER), emotional(),
                PACK.item(Packs.BRASS_LAMP), visit.brings().condition(), STEPS, 450);
        assertEquals(450, view.offerMax());
        assertFalse(view.acceptAvailable());
        for (HaggleView.Quick chip : view.quick()) {
            assertFalse(chip.enabled(), "a " + chip.percent() + "% chip at ₹" + chip.price() + " is above ₹450");
        }
    }

    /** K8: cash off the bazaar grid stops the slider at the grid's price below it, never at the cash itself. */
    @Test
    void dr02_cashOffTheGrid_stopsTheSliderOnTheGrid() {
        Visit visit = seller(1_000, 2_500, 4, 20);
        HaggleView view = HaggleView.of(visit, opened(visit), PACK.customerType(Packs.WALK_IN_SELLER), emotional(),
                PACK.item(Packs.BRASS_LAMP), visit.brings().condition(), STEPS, 2_045);
        assertEquals(2_040, view.offerMax());
        assertTrue(STEPS.isOnGrid(view.offerMax()));
        assertEquals(2_045, view.maxAffordable());
    }

    /** Buying lamp after lamp, at random, until nothing is affordable: cash never goes below ₹0. */
    @Test
    void dr02_cashNeverGoesBelowZero_howeverThePlayerPlays() {
        for (long seed = 0; seed < 30; seed++) {
            Game game = Saves.newGame(seed, new RecordingSink());
            Rng draw = Rng.seeded(seed + 77);
            for (int command = 0; command < 300; command++) {
                HaggleStep step = game.haggle().current();
                assertTrue(step.cash() >= 0, "seed " + seed + ": cash " + step.cash());
                if (step.haggle() == null) {
                    game.haggle().continueToNext(game.turn());
                    continue;
                }
                HaggleView view = step.haggle();
                Outcome<HaggleStep> outcome;
                if (draw.nextInt(3) == 0 || !view.offerAvailable()) {
                    outcome = game.haggle().accept(game.turn());
                } else {
                    outcome = game.haggle().offer(game.turn(), STEPS.floor(view.offerMin()
                            + draw.nextInt((int) (view.offerMax() - view.offerMin() + 1))));
                }
                if (!outcome.isOk()) {
                    assertEquals(Rejected.OVER_CASH, outcome.reason(), "seed " + seed);
                    game.haggle().walkAway(game.turn());
                }
            }
        }
    }
}
