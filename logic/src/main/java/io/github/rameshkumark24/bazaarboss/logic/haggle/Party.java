package io.github.rameshkumark24.bazaarboss.logic.haggle;

/** Who made an offer. */
public enum Party {
    PLAYER("player"),
    CUSTOMER("customer");

    private final String id;

    Party(String id) {
        this.id = id;
    }

    /** The fixed name the save uses, never a lowercased enum name (DV-1). */
    public String id() {
        return id;
    }

    public static Party fromId(String id) {
        for (Party party : values()) {
            if (party.id.equals(id)) {
                return party;
            }
        }
        return null;
    }
}
