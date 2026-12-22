package io.github.rameshkumark24.bazaarboss.logic.day;

import io.github.rameshkumark24.bazaarboss.logic.content.TeaserDef;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Tomorrow's teaser (PRD F10, DR27). A teaser is a promise, so the evening picks only one that can come true: a
 * seller can always bring what it names, but a buyer wants something only when the player has it to sell. The stall
 * keeps it as it opens the next day.
 */
public final class Teasers {

    private Teasers() {
    }

    /**
     * One teaser, drawn from the game's own randomness (TRD §4.3).
     *
     * @param heldCategoryIds the categories of the items the player could sell tomorrow
     */
    public static TeaserDef pick(List<TeaserDef> teasers, Set<String> heldCategoryIds, Rng rng) {
        List<TeaserDef> canComeTrue = new ArrayList<>();
        for (TeaserDef teaser : teasers) {
            if (!teaser.wants() || heldCategoryIds.contains(teaser.wantsCategoryId())) {
                canComeTrue.add(teaser);
            }
        }
        Check.state(!canComeTrue.isEmpty(), "the pack always has a seller to tease");
        return canComeTrue.get(rng.nextInt(canComeTrue.size()));
    }
}
