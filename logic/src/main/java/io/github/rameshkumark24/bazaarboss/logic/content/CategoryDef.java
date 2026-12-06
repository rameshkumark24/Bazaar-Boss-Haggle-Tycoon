package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * A kind of item, such as brass (TRD §4.4). A collector loves some categories (PRD F3), and a rival will favour
 * some at the auction (DR16). About 6 in v1; one until Phase 15's items.
 */
public final class CategoryDef {

    private final String id;
    private final String nameLineId;

    public CategoryDef(String id, String nameLineId) {
        Check.arg(ContentPack.isValidId(id), "a content id is lowercase, 2–40 characters: " + id);
        this.id = id;
        this.nameLineId = nameLineId;
    }

    public String id() {
        return id;
    }

    public String nameLineId() {
        return nameLineId;
    }
}
