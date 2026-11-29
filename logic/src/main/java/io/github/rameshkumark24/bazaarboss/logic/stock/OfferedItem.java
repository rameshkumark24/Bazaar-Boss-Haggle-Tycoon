package io.github.rameshkumark24.bazaarboss.logic.stock;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * An item someone brings to the player, before it's theirs (TRD §4.5). Whether it's fake is fixed here, when
 * it's made, and never changes (DR20).
 */
public final class OfferedItem {

    private final String itemDefId;
    private final int condition;
    private final boolean fake;
    private final List<String> cluesSeen;

    public OfferedItem(String itemDefId, int condition, boolean fake, List<String> cluesSeen) {
        Check.arg(condition >= 1 && condition <= 5, "condition runs 1–5, not " + condition);
        List<String> sorted = new ArrayList<>(cluesSeen);
        Collections.sort(sorted);
        this.itemDefId = itemDefId;
        this.condition = condition;
        this.fake = fake;
        this.cluesSeen = Collections.unmodifiableList(sorted);
    }

    public String itemDefId() {
        return itemDefId;
    }

    public int condition() {
        return condition;
    }

    public boolean fake() {
        return fake;
    }

    /** The clues inspected so far, sorted (TRD §4.5). Inspection arrives in Phase 16. */
    public List<String> cluesSeen() {
        return cluesSeen;
    }
}
