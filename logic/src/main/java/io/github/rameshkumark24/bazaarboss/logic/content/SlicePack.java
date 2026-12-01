package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import java.util.Collections;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * The vertical slice's content, written by hand (Phase 6): one item, one personality, one customer type.
 * <b>Every number here is a placeholder</b> (PRD Q9; decisions A and F). The haggle lab and the simulator set
 * them in Phases 9, 11 and 12; Phase 8 moves the pack into content/*.json.
 */
public final class SlicePack {

    public static final String BRASS_LAMP = "brass_lamp";
    public static final String EMOTIONAL_SELLER = "emotional_seller";
    public static final String WALK_IN_SELLER = "walk_in_seller";

    private SlicePack() {
    }

    public static ContentPack create() {
        ItemDef lamp = new ItemDef(BRASS_LAMP, LineId.ITEM_BRASS_LAMP, 700, 150, 2, 5, 0);
        SortedMap<String, Integer> emotional = new TreeMap<>();
        // Where a seller would walk away, as a share of the item's value in its condition (DR9).
        emotional.put("walkAwayBp", 6_500);
        // The opening price, above the walk-away price.
        emotional.put("markupBp", 9_000);
        emotional.put("moodStart", 20);
        // An offer below this share of the table price is an insult: this personality's punishment (F3).
        emotional.put("insultBelowBp", 5_500);
        emotional.put("insultMood", -35);
        emotional.put("insultPatience", 2);
        // Moving up by less than this share of the table price is creeping.
        emotional.put("creepBelowBp", 500);
        emotional.put("creepMood", -10);
        emotional.put("fairMoveMood", 10);
        emotional.put("firstOfferMood", 0);
        // How much of the gap a counter gives up, and how mood moves that.
        emotional.put("concedeBp", 4_000);
        emotional.put("concedePerMoodBp", 20);
        // At or below this mood, the seller leaves.
        emotional.put("walkAtMood", -60);
        PersonalityDef emotionalSeller = new PersonalityDef(EMOTIONAL_SELLER, 4, emotional);
        CustomerTypeDef walkInSeller = new CustomerTypeDef(WALK_IN_SELLER, EMOTIONAL_SELLER,
                LineId.CUSTOMER_WALK_IN_SELLER, true, LineId.VERDICT_BUY_HE);
        BazaarSteps steps = BazaarSteps.of(0, 1, 100, 5, 1_000, 10, 10_000, 50, 100_000, 100);
        Tuning tuning = new Tuning(2_500, new int[] {6_000, 7_000, 8_000, 9_000, 10_000}, 2_000);
        return new ContentPack(1, Collections.singletonList(lamp), Collections.singletonList(emotionalSeller),
                Collections.singletonList(walkInSeller), steps, tuning);
    }
}
