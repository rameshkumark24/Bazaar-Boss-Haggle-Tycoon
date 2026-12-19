package io.github.rameshkumark24.bazaarboss.logic.stock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ClueDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Rarity;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Bp;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * The items sellers bring (PRD F4; LLD §2.4): drawn by rarity, fake at the item's chance or always from the con
 * artist (F3), and a fake's giveaway clue fixed when it's made (DR20), one of its own clues, not always the first
 * (DR21; Q4). Over the real pack's 40 items.
 */
class ItemFactoryTest {

    private static final ContentPack PACK = Packs.slice();

    @Test
    void theSameDrawsMakeTheSameItem_fakeOrGenuineIsFixedWhenItsMade() {
        for (ItemDef item : PACK.items()) {
            for (long seed = 0; seed < 50; seed++) {
                OfferedItem once = ItemFactory.make(item, false, Rng.seeded(seed));
                OfferedItem again = ItemFactory.make(item, false, Rng.seeded(seed));
                assertEquals(once.itemDefId(), again.itemDefId());
                assertEquals(once.condition(), again.condition());
                assertEquals(once.giveawayClueId(), again.giveawayClueId(), item.id() + ", seed " + seed);
                assertTrue(once.cluesSeen().isEmpty(), "nothing is seen before an Inspect");
                assertTrue(once.condition() >= item.conditionMin() && once.condition() <= item.conditionMax());
            }
        }
    }

    @Test
    void everyFakeHasAGiveaway_oneOfItsOwnClues_andNotAlwaysTheFirst() {
        for (ItemDef item : PACK.items()) {
            Set<String> giveaways = new HashSet<>();
            for (long seed = 0; seed < 200; seed++) {
                OfferedItem fake = ItemFactory.make(item, true, Rng.seeded(seed));
                assertTrue(fake.fake());
                assertFalse(fake.knownFake(), "a fake isn't known until its giveaway is seen");
                ClueDef giveaway = item.clue(fake.giveawayClueId());
                assertNotNull(giveaway, item.id() + ": " + fake.giveawayClueId() + " is one of its clues");
                giveaways.add(giveaway.id());
            }
            assertEquals(item.clues().size(), giveaways.size(), item.id() + ": each of its clues gives a fake away");
        }
    }

    @Test
    void fakesComeAtTheItemsChance() {
        ItemDef lamp = PACK.item(Packs.BRASS_LAMP);
        assertEquals(1_500, lamp.fakeChanceBp(), "the lamp's chance, as items.json says");
        int fakes = 0;
        int tries = 20_000;
        Rng rng = Rng.seeded(15);
        for (int i = 0; i < tries; i++) {
            if (ItemFactory.make(lamp, false, rng).fake()) {
                fakes++;
            }
        }
        int bp = (int) ((long) fakes * Bp.WHOLE / tries);
        assertTrue(Math.abs(bp - 1_500) <= 100, "a fake 15% of the time, ±1 point: " + bp + " bp");
        ItemDef tiffin = PACK.item("steel_tiffin");
        assertEquals(0, tiffin.fakeChanceBp());
        for (long seed = 0; seed < 1_000; seed++) {
            assertNull(ItemFactory.make(tiffin, false, Rng.seeded(seed)).giveawayClueId(), "never a fake tiffin");
        }
    }

    @Test
    void theConArtistsItemsAreAlwaysFakes_otherSellersAtTheItemsChance() {
        CustomerTypeDef smooth = PACK.customerType("smooth_talker");
        CustomerTypeDef walkIn = PACK.customerType(Packs.WALK_IN_SELLER);
        assertEquals("con_artist", smooth.personalityId());
        ItemDef tiffin = PACK.item("steel_tiffin");
        for (ItemDef item : PACK.items()) {
            for (long seed = 0; seed < 30; seed++) {
                Visit conned = seller(smooth, item, seed);
                assertTrue(conned.brings().fake(), item.id() + ", seed " + seed + ": the con artist sells a fake");
                assertNotNull(item.clue(conned.brings().giveawayClueId()));
                if (item == tiffin) {
                    assertFalse(seller(walkIn, item, seed).brings().fake(), "the walk-in seller, at 0%");
                }
            }
        }
    }

    @Test
    void aGenuineOne_takesTheSameDrawsAsAnyOther() {
        for (ItemDef item : PACK.items()) {
            for (long seed = 0; seed < 50; seed++) {
                Rng made = Rng.seeded(seed);
                Rng genuine = Rng.seeded(seed);
                OfferedItem any = ItemFactory.make(item, true, made);
                OfferedItem real = ItemFactory.genuine(item, genuine);
                assertFalse(real.fake());
                assertEquals(any.condition(), real.condition(), "the same condition");
                assertEquals(made.s0(), genuine.s0(), item.id() + ": the draws that follow don't move");
                assertEquals(made.s1(), genuine.s1());
            }
        }
    }

    @Test
    void raritiesAreDrawnByTheirWeights_andEveryItemComes() {
        Tuning tuning = PACK.tuning();
        assertEquals(60, tuning.rarityWeight(Rarity.COMMON));
        assertEquals(30, tuning.rarityWeight(Rarity.UNCOMMON));
        assertEquals(10, tuning.rarityWeight(Rarity.RARE));
        int[] counts = new int[Rarity.values().length];
        Set<String> drawn = new HashSet<>();
        int draws = 40_000;
        Rng rng = Rng.seeded(40);
        for (int i = 0; i < draws; i++) {
            ItemDef item = ItemFactory.draw(PACK.items(), tuning, rng);
            counts[item.rarity().ordinal()]++;
            drawn.add(item.id());
        }
        int[] percentBp = {6_000, 3_000, 1_000};
        for (Rarity rarity : Rarity.values()) {
            int bp = (int) ((long) counts[rarity.ordinal()] * Bp.WHOLE / draws);
            assertTrue(Math.abs(bp - percentBp[rarity.ordinal()]) <= 100, rarity.id() + ": " + bp + " bp");
        }
        assertEquals(PACK.items().size(), drawn.size(), "every item comes");
    }

    @Test
    void aRarityWithNoItems_isNeverDrawn() {
        List<ItemDef> common = new ArrayList<>();
        for (ItemDef item : PACK.items()) {
            if (item.rarity() == Rarity.COMMON) {
                common.add(item);
            }
        }
        Rng rng = Rng.seeded(7);
        for (int i = 0; i < 1_000; i++) {
            assertEquals(Rarity.COMMON, ItemFactory.draw(common, PACK.tuning(), rng).rarity());
        }
    }

    private static Visit seller(CustomerTypeDef type, ItemDef item, long seed) {
        return VisitFactory.walkInSeller(1, type, PACK.personality(type.personalityId()), item, PACK.tuning(),
                PACK.steps(), Rng.seeded(seed), Tuning.REPUTATION_MIDDLE);
    }
}
