package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * A result the player hasn't dismissed yet (LC-3; F15 AC8). It's saved, so a restart shows it first, once.
 * At most one of each kind. The slice owes deal results and Lessons; auctions and the tier-up come later.
 */
public final class OwedResult {

    /** What's owed. */
    public enum Kind {
        DEAL("deal"),
        LESSON("lesson");

        private final String id;

        Kind(String id) {
            this.id = id;
        }

        /** The fixed name the save uses, never a lowercased enum name (DV-1). */
        public String id() {
            return id;
        }

        public static Kind fromId(String id) {
            for (Kind kind : values()) {
                if (kind.id.equals(id)) {
                    return kind;
                }
            }
            return null;
        }
    }

    private final Kind kind;
    private final long dealSeq;
    private final String lessonLineId;

    private OwedResult(Kind kind, long dealSeq, String lessonLineId) {
        this.kind = kind;
        this.dealSeq = dealSeq;
        this.lessonLineId = lessonLineId;
    }

    /** The deal result for today's deal with this seq. */
    public static OwedResult deal(long dealSeq) {
        Check.arg(dealSeq >= 1, "deal seqs come from the save's counter, from 1");
        return new OwedResult(Kind.DEAL, dealSeq, null);
    }

    public static OwedResult lesson(String lessonLineId) {
        Check.arg(lessonLineId != null, "a Lesson has its line");
        return new OwedResult(Kind.LESSON, 0, lessonLineId);
    }

    public Kind kind() {
        return kind;
    }

    public long dealSeq() {
        Check.state(kind == Kind.DEAL, "only a deal result has a deal");
        return dealSeq;
    }

    public String lessonLineId() {
        Check.state(kind == Kind.LESSON, "only a Lesson has a lesson line");
        return lessonLineId;
    }
}
