package io.github.rameshkumark24.bazaarboss.logic.day;

import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitStatus;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Today (TRD §4.5). The auction, the reveal and Today's special are absent in the slice, and the save writes
 * them as null until their phases.
 */
public final class DayState {

    private final DayPhase phase;
    private final List<Visit> visits;
    private Haggle haggle;
    private final List<DealRecord> deals;
    private final String specialId;
    private boolean bohniDone;

    /**
     * @param haggle the haggle in progress, or null
     * @param bohniDone whether the stall has made today's first sale, its bohni (PRD F2)
     */
    public DayState(DayPhase phase, List<Visit> visits, Haggle haggle, List<DealRecord> deals, String specialId,
            boolean bohniDone) {
        this.phase = phase;
        this.visits = new ArrayList<>(visits);
        this.haggle = haggle;
        this.deals = new ArrayList<>(deals);
        this.specialId = specialId;
        this.bohniDone = bohniDone;
        Check.arg(haggle == null || visitOrNull(haggle.visitId()) != null, "a haggle belongs to one of today's visits");
    }

    public DayPhase phase() {
        return phase;
    }

    public List<Visit> visits() {
        return Collections.unmodifiableList(visits);
    }

    /** The haggle in progress, or null. */
    public Haggle haggle() {
        return haggle;
    }

    public List<DealRecord> deals() {
        return Collections.unmodifiableList(deals);
    }

    public String specialId() {
        return specialId;
    }

    /**
     * Whether today's first sale, the stall's bohni, is made. Until it is, buyers ask a little off "for luck"
     * (PRD F2). The day loop clears it each morning (Phase 14).
     */
    public boolean bohniDone() {
        return bohniDone;
    }

    /** The stall made a sale: if it was today's first, bohni is done. */
    public void noteSale() {
        bohniDone = true;
    }

    public Visit visit(long id) {
        Visit visit = visitOrNull(id);
        Check.state(visit != null, "no visit " + id + " today");
        return visit;
    }

    public DealRecord deal(long seq) {
        for (DealRecord deal : deals) {
            if (deal.seq() == seq) {
                return deal;
            }
        }
        throw new IllegalStateException("no deal " + seq + " today");
    }

    /**
     * The next customer arrives and waits, while the last one's result shows, so it can say who comes next
     * (PRD F2, Phase 12a). The slice's queue holds one; the stall's real queue is Phase 14's.
     */
    public void queue(Visit visit) {
        Check.arg(visit.status() == VisitStatus.WAITING, "only a waiting visit joins the queue");
        Check.state(waiting() == null, "one customer waits at a time, until the stall (Phase 14)");
        Check.arg(visitOrNull(visit.id()) == null, "visit " + visit.id() + " is here already");
        visits.add(visit);
    }

    /** The customer waiting to be served, or null. */
    public Visit waiting() {
        for (Visit visit : visits) {
            if (visit.status() == VisitStatus.WAITING) {
                return visit;
            }
        }
        return null;
    }

    /**
     * A customer is served, the waiting one or a new one, and their haggle opens. Until the day loop (Phase 14)
     * clears visits at the day's end, the visits already over leave the list now, so the save stays small
     * however long a session runs.
     */
    public void serve(Visit visit, Haggle opened) {
        Check.state(haggle == null, "one haggle at a time");
        Check.arg(opened.visitId() == visit.id(), "the haggle is this visit's");
        Check.arg(visit.status() == VisitStatus.HAGGLING, "the visit's haggle is open");
        for (int i = visits.size() - 1; i >= 0; i--) {
            VisitStatus status = visits.get(i).status();
            if (status == VisitStatus.DONE || status == VisitStatus.LEFT) {
                visits.remove(i);
            }
        }
        if (visitOrNull(visit.id()) == null) {
            visits.add(visit);
        }
        haggle = opened;
    }

    /** The visit that ended last with a walk-away, or null: the one a Lesson is about. */
    public Visit lastLeft() {
        for (int i = visits.size() - 1; i >= 0; i--) {
            if (visits.get(i).status() == VisitStatus.LEFT) {
                return visits.get(i);
            }
        }
        return null;
    }

    /** The haggle is over: a deal, or a walk-away. */
    public void endHaggle() {
        Check.state(haggle != null, "no haggle to end");
        haggle = null;
    }

    public void recordDeal(DealRecord deal) {
        deals.add(deal);
    }

    private Visit visitOrNull(long id) {
        for (Visit visit : visits) {
            if (visit.id() == id) {
                return visit;
            }
        }
        return null;
    }
}
