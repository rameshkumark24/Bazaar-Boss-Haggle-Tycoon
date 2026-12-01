package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * A kind of customer, built on a personality (TRD §4.4; F3). The slice's has only what it uses: whether it
 * sells to the player, its gender (which picks each line's variant, CL-1), and its name and verdict lines.
 * Phase 9 adds the face kit and the full line sets.
 */
public final class CustomerTypeDef {

    private final String id;
    private final String personalityId;
    private final String nameLineId;
    private final boolean sells;
    private final Gender gender;
    private final String verdictBuyLineId;

    public CustomerTypeDef(String id, String personalityId, String nameLineId, boolean sells, Gender gender,
            String verdictBuyLineId) {
        Check.arg(ContentPack.isValidId(id), "a content id is lowercase, 2–40 characters: " + id);
        Check.arg(gender != null, id + ": a customer has a gender, which picks their lines' variants (CL-1)");
        this.gender = gender;
        this.id = id;
        this.personalityId = personalityId;
        this.nameLineId = nameLineId;
        this.sells = sells;
        this.verdictBuyLineId = verdictBuyLineId;
    }

    public String id() {
        return id;
    }

    public String personalityId() {
        return personalityId;
    }

    public String nameLineId() {
        return nameLineId;
    }

    /** Whether they walk in to sell to the player. */
    public boolean sells() {
        return sells;
    }

    /** The verdict after the player buys from them: "He'd have taken {price}." (F2 AC5) */
    public Gender gender() {
        return gender;
    }

    /** The verdict after buying from them, as a line ID: its variant follows {@link #gender()}. */
    public String verdictBuyLineId() {
        return verdictBuyLineId;
    }
}
