package io.github.rameshkumark24.bazaarboss.logic.content;

/**
 * A customer's gender, which picks each of their lines' variant (EDGE-CASES CL-1): Hinglish and Tanglish
 * verbs agree with it, as English pronouns do. In strings.csv a line about a customer is a pair of rows,
 * {@code <id>.m} and {@code <id>.f} (the owner's choice, 2026-12-01); logic hands out {@code <id>} and this.
 */
public enum Gender {
    MALE("m"),
    FEMALE("f");

    private final String id;

    Gender(String id) {
        this.id = id;
    }

    /** As content and the save write it. */
    public String id() {
        return id;
    }

    /** The line ID of this gender's variant of a line about a customer. */
    public String variant(String lineId) {
        return lineId + "." + id;
    }

    /** The gender with this id, or null if there's none. */
    public static Gender fromId(String id) {
        for (Gender gender : values()) {
            if (gender.id.equals(id)) {
                return gender;
            }
        }
        return null;
    }
}
