package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Gender;

/**
 * Who a haggle is with, as the screen shows them (PRD F3): the name over their line, their face, and, for a regular
 * the player has dealt with, the item they bring up. Their prices aren't here (DR7).
 */
public final class Meeting {

    private final String nameLineId;
    private final Gender gender;
    private final long lookSeed;
    private final String rememberedItemLineId;

    /**
     * @param lookSeed what their face is drawn from: never their personality, so no look can tie one to a community
     *     (F3 AC4)
     * @param rememberedItemLineId the last deal's item, which a regular's first line names, or null
     */
    public Meeting(String nameLineId, Gender gender, long lookSeed, String rememberedItemLineId) {
        this.nameLineId = nameLineId;
        this.gender = gender;
        this.lookSeed = lookSeed;
        this.rememberedItemLineId = rememberedItemLineId;
    }

    /** A customer the player meets once, whose face is drawn from this. */
    public static Meeting of(CustomerTypeDef type, long lookSeed) {
        return new Meeting(type.nameLineId(), type.gender(), lookSeed, null);
    }

    public String nameLineId() {
        return nameLineId;
    }

    public Gender gender() {
        return gender;
    }

    public long lookSeed() {
        return lookSeed;
    }

    public String rememberedItemLineId() {
        return rememberedItemLineId;
    }
}
