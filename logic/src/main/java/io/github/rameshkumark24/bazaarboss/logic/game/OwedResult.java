package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * A result the player hasn't dismissed yet (LC-3; F15 AC8). It's saved, so a restart shows it first, once.
 * At most one of each kind. Deal results and Lessons, the auction's result (Phase 17), and the tier-up (Phase 19).
 */
public final class OwedResult {

    /** What's owed. */
    public enum Kind {
        DEAL("deal"),
        LESSON("lesson"),
        /** The morning auction's result, with every rival's estimate (DR19). */
        AUCTION("auction"),
        /** The tier-up card, once per tier (F7 AC3; Phase 19). */
        TIER_UP("tier_up");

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
    private final long visitId;
    private final String lessonLineId;
    private final int reputationDelta;
    private final String reputationReasonId;

    private OwedResult(Kind kind, long dealSeq, long visitId, String lessonLineId, int reputationDelta,
            String reputationReasonId) {
        this.kind = kind;
        this.dealSeq = dealSeq;
        this.visitId = visitId;
        this.lessonLineId = lessonLineId;
        this.reputationDelta = reputationDelta;
        this.reputationReasonId = reputationReasonId;
    }

    /** The deal result for today's deal with this seq. */
    public static OwedResult deal(long dealSeq) {
        Check.arg(dealSeq >= 1, "deal seqs come from the save's counter, from 1");
        return new OwedResult(Kind.DEAL, dealSeq, 0, null, 0, null);
    }

    /**
     * A Lesson, with the reputation change the haggle brought, or 0 and null: bad faith costs reputation even
     * with no deal (F8 AC2). It names the visit that ended: its customer's gender picks the line's variant (CL-1).
     */
    public static OwedResult lesson(long visitId, String lessonLineId, int reputationDelta,
            String reputationReasonId) {
        Check.arg(visitId >= 1, "visit ids come from the save's counter, from 1");
        Check.arg(lessonLineId != null, "a Lesson has its line");
        Check.arg((reputationDelta == 0) == (reputationReasonId == null), "a reputation change has its reason");
        return new OwedResult(Kind.LESSON, 0, visitId, lessonLineId, reputationDelta, reputationReasonId);
    }

    /** The result of this morning's auction, the one with this lot (DR19; LC-3). */
    public static OwedResult auction(long lotSeq) {
        Check.arg(lotSeq >= 1, "lot seqs come from the save's counter, from 1");
        return new OwedResult(Kind.AUCTION, lotSeq, 0, null, 0, null);
    }

    /** The tier-up card: the stall has just become a shop (F7 AC3; LC-3). */
    public static OwedResult tierUp() {
        return new OwedResult(Kind.TIER_UP, 0, 0, null, 0, null);
    }

    public Kind kind() {
        return kind;
    }

    /** The auction a result is owed for: this morning's, with this lot. */
    public long lotSeq() {
        Check.state(kind == Kind.AUCTION, "only an auction's result has a lot");
        return dealSeq;
    }

    public long dealSeq() {
        Check.state(kind == Kind.DEAL, "only a deal result has a deal");
        return dealSeq;
    }

    /** The visit a Lesson is about: today's, ended with a walk-away. */
    public long visitId() {
        Check.state(kind == Kind.LESSON, "a deal's visit is on its DealRecord");
        return visitId;
    }

    public String lessonLineId() {
        Check.state(kind == Kind.LESSON, "only a Lesson has a lesson line");
        return lessonLineId;
    }

    /** A Lesson's reputation change, or 0. A deal's is on its DealRecord. */
    public int reputationDelta() {
        Check.state(kind == Kind.LESSON, "a deal's reputation change is on its DealRecord");
        return reputationDelta;
    }

    /** A Lesson's reputation reason, or null. */
    public String reputationReasonId() {
        Check.state(kind == Kind.LESSON, "a deal's reputation reason is on its DealRecord");
        return reputationReasonId;
    }
}
