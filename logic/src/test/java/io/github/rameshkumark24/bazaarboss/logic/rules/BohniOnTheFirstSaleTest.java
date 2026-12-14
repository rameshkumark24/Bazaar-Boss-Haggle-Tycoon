package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Bp;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import io.github.rameshkumark24.bazaarboss.logic.testing.Haggles;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import org.junit.jupiter.api.Test;

/**
 * Bohni (PRD F2; decided by the owner 2026-12-06): the stall's first sale of the day comes a little cheaper,
 * "for luck". Until it happens, a buyer arrives with their walk-away price {@code bohniBp} lower, fixed as they
 * arrive (DR6), and says so. After it, no more that day. Buying from a seller isn't a sale.
 */
class BohniOnTheFirstSaleTest {

    private static final int SEEDS = 30;

    @Test
    void aBohniBuyer_walksAwayLower_fixedAsTheyArrive() {
        ItemDef lamp = Haggles.PACK.item(Packs.BRASS_LAMP);
        int bohniBp = Haggles.PACK.tuning().bohniBp();
        for (CustomerTypeDef type : Haggles.PACK.buyers()) {
            PersonalityDef personality = Haggles.PACK.personality(type.personalityId());
            for (int condition = lamp.conditionMin(); condition <= lamp.conditionMax(); condition++) {
                Visit plain = buyer(type, personality, lamp, condition, false);
                Visit bohni = buyer(type, personality, lamp, condition, true);
                long expected = Haggles.STEPS.floor(Money.applyBp(plain.walkAway(), Bp.WHOLE - bohniBp));
                assertTrue(bohni.walkAway() <= plain.walkAway(), type.id());
                assertTrue(Math.abs(bohni.walkAway() - expected) <= Haggles.STEPS.stepAt(plain.walkAway()),
                        type.id() + " condition " + condition + ": " + bohni.walkAway() + " vs " + expected);
                assertTrue(bohni.openingPrice() <= bohni.walkAway(), type.id());
            }
        }
    }

    @Test
    void theFirstBuyer_beforeAnySale_saysBohni_andBuyingIsntASale() {
        for (long seed = 1; seed <= SEEDS; seed++) {
            RecordingSink sink = new RecordingSink();
            Game game = Saves.newGame(seed, sink);
            assertTrue(Play.untilABuyer(game, sink, 30), "seed " + seed);
            GameState state = Play.state(sink);
            assertFalse(state.day().deals().isEmpty(), "the stall bought before it could sell");
            assertFalse(state.day().bohniDone(), "seed " + seed);
            assertEquals(LineId.REASON_BOHNI, openingReason(state), "seed " + seed);
        }
    }

    @Test
    void aBuyerWhoLeaves_leavesTheBohniForTheNext() {
        for (long seed = 1; seed <= SEEDS; seed++) {
            RecordingSink sink = new RecordingSink();
            Game game = Saves.newGame(seed, sink);
            assertTrue(Play.untilABuyer(game, sink, 30));
            Play.leave(game);
            Play.next(game);
            assertTrue(Play.untilABuyer(game, sink, 30), "seed " + seed);
            assertEquals(LineId.REASON_BOHNI, openingReason(Play.state(sink)), "seed " + seed);
        }
    }

    /**
     * After the day's first sale, no buyer that day says bohni; the next morning, bohni is back (DR40: bohni resets
     * each morning). Each later buyer that day is left, so the day ends by its customers.
     */
    @Test
    void afterTheFirstSale_noMoreBohniThatDay_andItsBackNextMorning() {
        int laterBuyers = 0;
        for (long seed = 1; seed <= SEEDS; seed++) {
            RecordingSink sink = new RecordingSink();
            Game game = Saves.newGame(seed, sink);
            assertTrue(Play.untilABuyer(game, sink, 30));
            Play.accept(game);
            int day = Play.state(sink).player().dayNumber();
            assertTrue(Play.state(sink).day().bohniDone(), "seed " + seed);
            Play.next(game);
            for (int customers = 0; Play.state(sink).player().dayNumber() == day; customers++) {
                assertTrue(customers < 10, "a day has at most 8 customers");
                GameState state = Play.state(sink);
                if (state.day().visit(state.day().haggle().visitId()).direction() == Direction.BUYS) {
                    assertEquals(LineId.REASON_BUYER_OPENING, openingReason(state), "seed " + seed);
                    laterBuyers++;
                }
                Play.leave(game);
                Play.next(game);
            }
            assertFalse(Play.state(sink).day().bohniDone(), "seed " + seed + ": a new morning, a new bohni");
        }
        assertTrue(laterBuyers > 0, "some day had a buyer after its first sale");
    }

    private static Visit buyer(CustomerTypeDef type, PersonalityDef personality, ItemDef item, int condition,
            boolean bohni) {
        // The same draw with bohni and without, so only bohni differs (DR6's spread).
        return VisitFactory.buyer(1, type, personality, item, condition, Haggles.WANTED_ITEM, Haggles.PACK.tuning(),
                Haggles.STEPS, Rng.seeded(condition), Haggles.MIDDLE, bohni);
    }

    private static String openingReason(GameState state) {
        return state.day().haggle().offers().get(0).reasonId();
    }
}
