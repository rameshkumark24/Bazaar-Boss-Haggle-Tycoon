package io.github.rameshkumark24.bazaarboss.logic.stock;

import io.github.rameshkumark24.bazaarboss.logic.content.ClueDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Rarity;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Bp;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import java.util.Collections;
import java.util.List;

/**
 * Makes the items sellers bring (PRD F4; LLD §2.4). Fake or genuine, and a fake's giveaway clue, are fixed here,
 * when the item is made, and never change (DR20). Every fake has a giveaway, one of its 2–3 clues, drawn evenly, so
 * it isn't always the first (DR21; Q4). Each call takes the same draws whatever the item, so a change to one
 * item's fake chance never shifts the draws that follow.
 */
public final class ItemFactory {

    private ItemFactory() {
    }

    /**
     * The kind of item a seller brings: a rarity drawn by tuning's weights, among those that have items, then an
     * item of it, evenly. Two draws.
     */
    public static ItemDef draw(List<ItemDef> items, Tuning tuning, Rng rng) {
        Check.arg(!items.isEmpty(), "there are items to draw from");
        int[] counts = new int[Rarity.values().length];
        for (ItemDef item : items) {
            counts[item.rarity().ordinal()]++;
        }
        int total = 0;
        for (Rarity rarity : Rarity.values()) {
            total += counts[rarity.ordinal()] == 0 ? 0 : tuning.rarityWeight(rarity);
        }
        Check.state(total >= 1, "no rarity that has items can be drawn: give it a weight");
        int roll = rng.nextInt(total);
        Rarity drawn = null;
        for (Rarity rarity : Rarity.values()) {
            int weight = counts[rarity.ordinal()] == 0 ? 0 : tuning.rarityWeight(rarity);
            if (roll < weight) {
                drawn = rarity;
                break;
            }
            roll -= weight;
        }
        int pick = rng.nextInt(counts[drawn.ordinal()]);
        for (ItemDef item : items) {
            if (item.rarity() == drawn && pick-- == 0) {
                return item;
            }
        }
        throw new IllegalStateException("unreachable: the drawn rarity has items");
    }

    /**
     * What a seller brings of this kind: its condition, within the item's range, and fake or genuine: fake at the
     * item's chance, or always when the seller always sells fakes (the con artist, F3). Three draws.
     */
    public static OfferedItem make(ItemDef item, boolean alwaysFake, Rng rng) {
        int condition = condition(item, rng);
        boolean fake = rng.nextInt(Bp.WHOLE) < item.fakeChanceBp() || alwaysFake;
        ClueDef giveaway = item.clues().get(rng.nextInt(item.clues().size()));
        return new OfferedItem(item.id(), condition, fake ? giveaway.id() : null, Collections.<String>emptyList());
    }

    /**
     * A genuine one of this kind, in a condition drawn as {@link #make} draws it, with the same three draws: a new
     * game's first seller brings it (F1), so the first haggle teaches haggling, not fakes.
     */
    public static OfferedItem genuine(ItemDef item, Rng rng) {
        int condition = condition(item, rng);
        rng.nextInt(Bp.WHOLE);
        rng.nextInt(item.clues().size());
        return new OfferedItem(item.id(), condition, null, Collections.<String>emptyList());
    }

    private static int condition(ItemDef item, Rng rng) {
        return item.conditionMin() + rng.nextInt(item.conditionMax() - item.conditionMin() + 1);
    }
}
