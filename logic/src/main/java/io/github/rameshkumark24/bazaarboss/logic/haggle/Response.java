package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/** How a round ended: a counter, a deal at a price, or a walk-away with its lesson. The use case settles it. */
public final class Response {

    /** The three ways a round can end (F2 AC1). */
    public enum Kind {
        COUNTER,
        DEAL,
        WALK
    }

    private final Kind kind;
    private final long price;
    private final String lessonLineId;

    private Response(Kind kind, long price, String lessonLineId) {
        this.kind = kind;
        this.price = price;
        this.lessonLineId = lessonLineId;
    }

    static Response counter(long price) {
        return new Response(Kind.COUNTER, price, null);
    }

    static Response deal(long price) {
        return new Response(Kind.DEAL, price, null);
    }

    static Response walk(String lessonLineId) {
        return new Response(Kind.WALK, 0, lessonLineId);
    }

    public Kind kind() {
        return kind;
    }

    /** The counter's price, or the deal's. */
    public long price() {
        Check.state(kind != Kind.WALK, "a walk-away has no price");
        return price;
    }

    public String lessonLineId() {
        Check.state(kind == Kind.WALK, "only a walk-away has a lesson");
        return lessonLineId;
    }
}
