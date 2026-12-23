package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ReputationTuning;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.player.Reputation;
import io.github.rameshkumark24.bazaarboss.logic.testing.Haggles;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import org.junit.jupiter.api.Test;

/**
 * DR23: reputation touches future customers only (F8 AC4, AC5). A customer reads it once, as they arrive: how
 * patient they start, and how far past their line they open. The haggle in progress never changes.
 */
class Dr23ReputationFromTheNextCustomerTest {

    private static final ReputationTuning NUMBERS = Haggles.PACK.tuning().reputation();

    /** The same game, its reputation set to this while the first seller haggles. */
    private static Game withReputation(long seed, int reputation, RecordingSink into) {
        RecordingSink sink = new RecordingSink();
        Saves.newGame(seed, sink);
        String json = Saves.json(sink.last()).replace("\"reputation\":" + NUMBERS.start() + ",",
                "\"reputation\":" + reputation + ",");
        return Saves.resume(Saves.withJson(json), into);
    }

    /** F8 AC5: the same offers get the same answers, whatever the meter says mid-haggle. */
    @Test
    void dr23_f8ac5_theHaggleInProgressNeverChanges() {
        for (long seed = 1; seed <= 50; seed++) {
            RecordingSink sinkA = new RecordingSink();
            RecordingSink sinkB = new RecordingSink();
            Game middle = withReputation(seed, Tuning.REPUTATION_MIDDLE, sinkA);
            Game top = withReputation(seed, Reputation.HIGHEST, sinkB);
            for (int round = 0; round < 8 && middle.haggle().current().haggle() != null; round++) {
                assertSameHaggle(middle.haggle().current().haggle(), top.haggle().current().haggle(), seed);
                HaggleView view = middle.haggle().current().haggle();
                long offer = view.offerAvailable() ? view.offerMin() + (view.offerMax() - view.offerMin()) / 3 : -1;
                if (offer < 0) {
                    break;
                }
                long onGrid = Haggles.STEPS.floor(offer);
                middle.haggle().offer(middle.turn(), onGrid);
                top.haggle().offer(top.turn(), onGrid);
            }
            assertEquals(middle.haggle().current().haggle() == null, top.haggle().current().haggle() == null);
        }
    }

    /** F8 AC5: the next customer reads it: more patient, and a fairer first price; the same line (DR6). */
    @Test
    void dr23_f8ac5_theNextCustomerReadsIt() {
        for (long seed = 1; seed <= 50; seed++) {
            RecordingSink sinkA = new RecordingSink();
            RecordingSink sinkB = new RecordingSink();
            Game middle = withReputation(seed, Tuning.REPUTATION_MIDDLE, sinkA);
            Game top = withReputation(seed, Reputation.HIGHEST, sinkB);
            middle.haggle().walkAway(middle.turn());
            top.haggle().walkAway(top.turn());
            if (middle.haggle().current().haggle() != null) {
                continue;
            }
            Play.next(middle);
            Play.next(top);
            Visit plain = Play.haggling(sinkA);
            Visit favoured = Play.haggling(sinkB);
            assertEquals(plain.customerTypeId(), favoured.customerTypeId(), "seed " + seed);
            assertEquals(plain.walkAway(), favoured.walkAway(), "seed " + seed);
            int bonus = (Reputation.HIGHEST - Tuning.REPUTATION_MIDDLE) / NUMBERS.patienceStep();
            assertEquals(plain.patienceMax() + bonus, favoured.patienceMax(), "seed " + seed);
            assertTrue(favoured.openingPrice() <= plain.openingPrice(), "seed " + seed);
        }
    }

    /** F8 AC4: at its lowest, every customer still comes, with patience, opening on their side of the line. */
    @Test
    void f8ac4_atTheLowest_customersStillCome() {
        ItemDef lamp = Haggles.PACK.item(Packs.BRASS_LAMP);
        for (CustomerTypeDef type : Haggles.PACK.customerTypes()) {
            PersonalityDef personality = Haggles.PACK.personality(type.personalityId());
            for (long seed = 1; seed <= 50; seed++) {
                if (type.sells()) {
                    Visit seller = VisitFactory.walkInSeller(1, type, personality, lamp, Haggles.PACK.tuning(),
                            Haggles.STEPS, Rng.seeded(seed), Reputation.LOWEST);
                    assertTrue(seller.patienceMax() >= 1 && seller.openingPrice() >= seller.walkAway(), type.id());
                }
                if (type.buys()) {
                    Visit buyer = VisitFactory.buyer(1, type, personality, lamp, 1 + (int) (seed % 5),
                            Haggles.WANTED_ITEM, Haggles.PACK.tuning(), Haggles.STEPS, Rng.seeded(seed),
                            Reputation.LOWEST, false);
                    assertTrue(buyer.patienceMax() >= 1 && buyer.openingPrice() <= buyer.walkAway(), type.id());
                }
            }
        }
        RecordingSink sink = new RecordingSink();
        Game game = withReputation(7, Reputation.LOWEST, sink);
        Play.leave(game);
        Play.next(game);
        Visit next = Play.haggling(sink);
        assertNotNull(next);
        assertEquals(Direction.SELLS, next.direction());
    }

    private static void assertSameHaggle(HaggleView a, HaggleView b, long seed) {
        assertEquals(a.priceOnTable(), b.priceOnTable(), "seed " + seed);
        assertEquals(a.patience(), b.patience(), "seed " + seed);
        assertEquals(a.patienceMax(), b.patienceMax(), "seed " + seed);
        assertEquals(a.mood(), b.mood(), "seed " + seed);
        assertEquals(a.offers().size(), b.offers().size(), "seed " + seed);
    }
}
