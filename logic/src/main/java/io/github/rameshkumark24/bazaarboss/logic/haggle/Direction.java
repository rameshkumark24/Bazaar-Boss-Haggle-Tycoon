package io.github.rameshkumark24.bazaarboss.logic.haggle;

/** Which way the goods go, seen from the customer: they buy from the player, or sell to them (F2). */
public enum Direction {
    BUYS("buys"),
    SELLS("sells");

    private final String id;

    Direction(String id) {
        this.id = id;
    }

    /** The fixed name the save uses, never a lowercased enum name (DV-1). */
    public String id() {
        return id;
    }

    public static Direction fromId(String id) {
        for (Direction direction : values()) {
            if (direction.id.equals(id)) {
                return direction;
            }
        }
        return null;
    }
}
