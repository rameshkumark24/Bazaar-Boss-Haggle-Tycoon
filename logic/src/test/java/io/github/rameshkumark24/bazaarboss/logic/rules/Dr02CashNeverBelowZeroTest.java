package io.github.rameshkumark24.bazaarboss.logic.rules;

import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.PACK;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.STEPS;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.emotional;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.opened;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.seller;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.RegularDef;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleRules;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.persist.LoadOutcome;
import io.github.rameshkumark24.bazaarboss.logic.player.PlayerState;
import io.github.rameshkumark24.bazaarboss.logic.player.Wallet;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.util.Set;
import java.util.TreeSet;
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
                PACK.item(Packs.BRASS_LAMP), visit.brings().condition(), 630, STEPS, 450);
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
                PACK.item(Packs.BRASS_LAMP), visit.brings().condition(), 630, STEPS, 2_045);
        assertEquals(2_040, view.offerMax());
        assertTrue(STEPS.isOnGrid(view.offerMax()));
        assertEquals(2_045, view.maxAffordable());
    }

    /**
     * The property over 1,000 seeds (LLD §7.1): play at random through the game, buying and selling, with every
     * command the screen has, and cash never goes below ₹0 after any of them. A refused command changes
     * nothing. Each game's save still loads at the end (its invariants hold), and all five personalities are
     * met along the way.
     */
    @Test
    void dr02_cashNeverGoesBelowZero_howeverThePlayerPlays() {
        Set<String> personalitiesMet = new TreeSet<>();
        for (long seed = 0; seed < 1_000; seed++) {
            RecordingSink sink = new RecordingSink();
            Game game = Saves.newGame(seed, sink);
            Rng draw = Rng.seeded(seed + 77);
            for (int command = 0; command < 60; command++) {
                HaggleStep step = game.haggle().current();
                if (step.haggle() == null) {
                    assertTrue(game.haggle().continueToNext(game.turn()).isOk());
                    Play.toTheNextHaggle(game);
                    continue;
                }
                HaggleView view = step.haggle();
                personalitiesMet.add(personalityOf(view));
                Outcome<HaggleStep> outcome = randomCommand(game, view, draw);
                long cash = game.haggle().current().cash();
                assertTrue(cash >= 0, "seed " + seed + ": cash " + cash);
                if (!outcome.isOk()) {
                    assertEquals(step.cash(), cash, "seed " + seed + ": a refused " + outcome.reason() + " moved cash");
                }
            }
            assertEquals(LoadOutcome.Kind.LOADED, Saves.load(sink.last()).kind(), "seed " + seed);
        }
        assertEquals(5, personalitiesMet.size(), "met " + personalitiesMet);
    }

    private static Outcome<HaggleStep> randomCommand(Game game, HaggleView view, Rng draw) {
        switch (draw.nextInt(6)) {
            case 0:
                return game.haggle().accept(game.turn());
            case 1:
                return game.haggle().walkAway(game.turn());
            case 2:
                return game.haggle().askLastPrice(game.turn());
            case 3:
                return game.haggle().quick(game.turn(), view.quick().get(draw.nextInt(view.quick().size())));
            default:
                if (!view.offerAvailable()) {
                    return game.haggle().accept(game.turn());
                }
                long span = view.offerMax() - view.offerMin();
                return game.haggle().offer(game.turn(), STEPS.floor(view.offerMin() + draw.nextInt((int) span + 1)));
        }
    }

    private static String personalityOf(HaggleView view) {
        for (CustomerTypeDef type : PACK.customerTypes()) {
            if (type.nameLineId().equals(view.customerLineId())) {
                return type.personalityId();
            }
        }
        // A regular the player has dealt with goes by their own name (F3; Phase 20a), and haggles as their type does.
        for (RegularDef regular : PACK.regulars()) {
            if (regular.nameLineId().equals(view.customerLineId())) {
                return PACK.customerType(regular.customerTypeId()).personalityId();
            }
        }
        throw new IllegalStateException("no customer type named " + view.customerLineId());
    }
}
