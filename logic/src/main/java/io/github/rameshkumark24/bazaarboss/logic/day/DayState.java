package io.github.rameshkumark24.bazaarboss.logic.day;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.Reveal;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitStatus;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Today (TRD §4.5; PRD F6, DR40): the morning, then trading, then the evening. While trading, the customers
 * planned for today arrive a few at a time and wait at the stall; the player serves one at a time. The day's
 * visits and deals stay until it ends (TRD §4.8). The morning's auction stays until the stall opens (Phase 17), or
 * until a special lot's follows it: a special is one more auction, beside the morning's own, and a special visitor
 * may be met before the stall opens (DR26; Phase 20a). A lot the player won is revealed and sorted before anything
 * else (Phase 18). The welcome-back lot waits here too, for as many days as the player likes (DR28).
 */
public final class DayState {

    private DayPhase phase;
    private Auction auction;
    private Reveal reveal;
    private final List<Visit> visits;
    private Haggle haggle;
    private final List<DealRecord> deals;
    private boolean auctionDone;
    private StarterLot starterLot;
    private boolean bohniDone;
    private final List<String> toCome;
    private Kanakku kanakku;
    private boolean cheapSellersToday;
    private boolean cheapSellersNext;

    /**
     * @param auction this morning's auction, running or over, or null: none yet, or the stall has opened
     * @param auctionDone whether the morning's own auction has opened, which it does once (PRD §7.6): a special
     *     lot's is one more, and doesn't count
     * @param reveal the lot won there, coming out of its bag or waiting to be sorted, or null
     * @param haggle the haggle in progress, or null
     * @param bohniDone whether the stall has made today's first sale, its bohni (PRD F2)
     * @param toCome the customer types still to arrive today, in the order they come (DR40)
     * @param kanakku the finished day's accounts, in the evening only; null otherwise (F10)
     * @param cheapSellersToday whether every seller today asks what the player can pay (F11 AC3)
     * @param cheapSellersNext whether tomorrow's do
     * @param starterLot the welcome-back lot, waiting to be taken, or null (DR28)
     */
    public DayState(DayPhase phase, Auction auction, boolean auctionDone, Reveal reveal, List<Visit> visits,
            Haggle haggle, List<DealRecord> deals, boolean bohniDone, List<String> toCome, Kanakku kanakku,
            boolean cheapSellersToday, boolean cheapSellersNext, StarterLot starterLot) {
        this.phase = phase;
        this.auction = auction;
        this.auctionDone = auctionDone;
        this.reveal = reveal;
        this.visits = new ArrayList<>(visits);
        this.haggle = haggle;
        this.deals = new ArrayList<>(deals);
        this.bohniDone = bohniDone;
        this.toCome = new ArrayList<>(toCome);
        this.kanakku = kanakku;
        this.cheapSellersToday = cheapSellersToday;
        this.cheapSellersNext = cheapSellersNext;
        this.starterLot = starterLot;
        Check.arg(haggle == null || visitOrNull(haggle.visitId()) != null, "a haggle belongs to one of today's visits");
        Check.arg((auction == null && !auctionDone) || phase == DayPhase.MORNING, "an auction is the morning's");
        Check.arg(auction == null || auction.special() || auctionDone, "the morning's own auction is its one");
        Check.arg((kanakku != null) == (phase == DayPhase.EVENING), "the evening has its kanakku, and only the evening");
        Check.arg(reveal == null || (auction != null && auction.lotSeq() == reveal.lotSeq()),
                "a reveal is of this morning's lot");
    }

    public DayPhase phase() {
        return phase;
    }

    /** Today's visits, in the order they arrived: waiting, haggling, or over. */
    public List<Visit> visits() {
        return Collections.unmodifiableList(visits);
    }

    /** This morning's auction, running or over, or null: none yet, or the stall has opened (PRD F5). */
    public Auction auction() {
        return auction;
    }

    /** Whether the morning's own auction has opened: it does once, and only in the morning (F5 AC1). */
    public boolean auctionDone() {
        return auctionDone;
    }

    /**
     * An auction opens: the morning's own (F5 AC1), one a morning (PRD §7.6), or a special lot's, one more (DR26).
     * The one before it is over, and a lot won there is sorted.
     */
    public void startAuction(Auction opened) {
        Check.state(phase == DayPhase.MORNING, "the auction is the morning's, not the " + phase.id() + "'s");
        Check.state(auction == null || !auction.status().running(), "one auction at a time");
        Check.state(reveal == null, "a won lot is sorted before another auction");
        if (!opened.special()) {
            Check.state(!auctionDone, "one auction a morning");
            auctionDone = true;
        }
        auction = opened;
    }

    /** The won lot, coming out of its bag or waiting to be sorted, or null (F5 AC5, AC6). */
    public Reveal reveal() {
        return reveal;
    }

    /** The hammer fell to the player: their lot waits in its bag (F5 AC5). */
    public void startReveal() {
        Check.state(auction != null && reveal == null, "one lot at a time, revealed once");
        reveal = Reveal.of(auction);
    }

    /** The lot is out and sorted: the morning goes on. */
    public void endReveal() {
        Check.state(reveal != null && reveal.allOut(auction.lot()), "a lot is sorted once every item is out");
        reveal = null;
    }

    /** The haggle in progress, or null. */
    public Haggle haggle() {
        return haggle;
    }

    public List<DealRecord> deals() {
        return Collections.unmodifiableList(deals);
    }

    /** The customer types still to arrive today, in the order they come. */
    public List<String> toCome() {
        return Collections.unmodifiableList(toCome);
    }

    /**
     * Whether today's first sale, the stall's bohni, is made. Until it is, buyers ask a little off "for luck"
     * (PRD F2). It's cleared each morning.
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

    /** Today's visit with this id, or null. */
    public Visit find(long id) {
        return visitOrNull(id);
    }

    public DealRecord deal(long seq) {
        for (DealRecord deal : deals) {
            if (deal.seq() == seq) {
                return deal;
            }
        }
        throw new IllegalStateException("no deal " + seq + " today");
    }

    /** "Open the stall" (F6 AC3): trading begins, with today's customers planned (DR40). */
    public void open(List<String> plan) {
        Check.state(phase == DayPhase.MORNING, "the stall opens in the morning, not the " + phase.id());
        Check.state(auction == null || !auction.status().running(), "the stall opens once the auction is over");
        Check.state(reveal == null, "a won lot is sorted before the stall opens");
        // Opening the stall skips the auction, or follows it: either way the morning's is done with (Phase 17).
        auction = null;
        auctionDone = false;
        phase = DayPhase.TRADING;
        toCome.clear();
        toCome.addAll(plan);
    }

    /** The next customer type of today's plan arrives: it leaves the plan. */
    public String takeNextToCome() {
        Check.state(!toCome.isEmpty(), "nobody else is to come today");
        return toCome.remove(0);
    }

    /** The next customer can't come yet (a buyer, with nothing on display for them): they come later instead. */
    public void deferNextToCome() {
        Check.state(!toCome.isEmpty(), "nobody else is to come today");
        toCome.add(toCome.remove(0));
    }

    /** The next customer won't come today after all: nothing they'd want is on display, and nobody else is left. */
    public void dropNextToCome() {
        Check.state(!toCome.isEmpty(), "nobody else is to come today");
        toCome.remove(0);
    }

    /**
     * Someone unplanned takes a spare customer's place today: the last to come whose type has come already, or comes
     * earlier too, so every type still comes (DR40). With no spare, nobody gives up their place.
     *
     * @param cameAlready the type that has come today
     */
    public void dropASpareToCome(String cameAlready) {
        for (int i = toCome.size() - 1; i >= 0; i--) {
            if (toCome.get(i).equals(cameAlready) || toCome.indexOf(toCome.get(i)) < i) {
                toCome.remove(i);
                return;
            }
        }
    }

    /** A customer arrives and waits at the stall (DR40). */
    public void queue(Visit visit) {
        Check.state(phase == DayPhase.TRADING, "customers come while the stall trades");
        Check.arg(visit.status() == VisitStatus.WAITING, "only a waiting visit joins the queue");
        Check.arg(visitOrNull(visit.id()) == null, "visit " + visit.id() + " is here already");
        visits.add(visit);
    }

    /** The customers waiting at the stall, in the order they arrived. */
    public List<Visit> waiting() {
        List<Visit> waiting = new ArrayList<>();
        for (Visit visit : visits) {
            if (visit.status() == VisitStatus.WAITING) {
                waiting.add(visit);
            }
        }
        return waiting;
    }

    /** The first customer waiting, or null: who a result says comes next (F2 AC13). */
    public Visit firstWaiting() {
        for (Visit visit : visits) {
            if (visit.status() == VisitStatus.WAITING) {
                return visit;
            }
        }
        return null;
    }

    /**
     * How much of today's trade is behind, 0 to 3 quarters: the customers gone, out of those and everyone still to
     * serve. Whoever is haggling now counts as neither, so somebody unplanned can't take it back (DR26), and the day's
     * last customer is always met in its last quarter.
     */
    public int quartersGone() {
        int gone = 0;
        int left = toCome.size();
        // By index: asked at every frame (TimeOfDay), so no iterator is made.
        for (int i = 0; i < visits.size(); i++) {
            VisitStatus status = visits.get(i).status();
            if (status == VisitStatus.WAITING) {
                left++;
            } else if (status != VisitStatus.HAGGLING) {
                gone++;
            }
        }
        return gone == 0 ? 0 : Math.min(3, 4 * gone / (gone + left));
    }

    /**
     * A customer is served, and their haggle opens. A waiting customer whose item went is served afresh, as the
     * visit that replaces them, with the same id (HE-7). A special visitor never waits: they're met at once, in the
     * morning too (DR26).
     */
    public void serve(Visit visit, Haggle opened) {
        Check.state(phase != DayPhase.EVENING, "nobody is served once the day is done");
        Check.state(haggle == null, "one haggle at a time");
        Check.arg(opened.visitId() == visit.id(), "the haggle is this visit's");
        Check.arg(visit.status() == VisitStatus.HAGGLING, "the visit's haggle is open");
        for (int i = 0; i < visits.size(); i++) {
            if (visits.get(i).id() == visit.id()) {
                visits.set(i, visit);
                haggle = opened;
                return;
            }
        }
        visits.add(visit);
        haggle = opened;
    }

    /** The haggle is over: a deal, or a walk-away. */
    public void endHaggle() {
        Check.state(haggle != null, "no haggle to end");
        haggle = null;
    }

    public void recordDeal(DealRecord deal) {
        deals.add(deal);
    }

    /**
     * The day ends (F6 AC5; TRD §4.8): its deals become the kanakku, which opens; the visits and the haggle are
     * cleared, and nobody else comes. The deals were the records' to keep first.
     *
     * @param foundOutChange what buyers finding out fakes did to reputation, 0 or below (Q5)
     */
    public void end(int foundOutChange) {
        Check.state(phase == DayPhase.TRADING, "a trading day ends, not the " + phase.id());
        Check.state(haggle == null, "the day ends between customers");
        for (Visit visit : visits) {
            Check.state(visit.status() != VisitStatus.WAITING, "nobody waits as the day ends");
        }
        kanakku = new Kanakku(deals, foundOutChange, true);
        visits.clear();
        deals.clear();
        toCome.clear();
        cheapSellersToday = false;
        phase = DayPhase.EVENING;
    }

    /** "Start Day N+1" (F6 AC7): a new morning, and its first sale will be bohni again. */
    public void startNext() {
        Check.state(phase == DayPhase.EVENING, "the next day starts in the evening, not the " + phase.id());
        phase = DayPhase.MORNING;
        kanakku = null;
        bohniDone = false;
        cheapSellersToday = cheapSellersNext;
        cheapSellersNext = false;
    }

    /** A cheap-seller day (F11 AC3): the next day to open, today while it's morning, or else tomorrow. */
    public void sendCheapSellers() {
        Check.state(!cheapSellersComing(), "a cheap-seller day is set once");
        if (phase == DayPhase.MORNING) {
            cheapSellersToday = true;
        } else {
            cheapSellersNext = true;
        }
    }

    /** Whether the next day to open is a cheap-seller day already. */
    public boolean cheapSellersComing() {
        return phase == DayPhase.MORNING ? cheapSellersToday : cheapSellersNext;
    }

    /** Whether every seller today asks what the player can pay. */
    public boolean cheapSellersToday() {
        return cheapSellersToday;
    }

    /** Whether tomorrow's do. */
    public boolean cheapSellersNext() {
        return cheapSellersNext;
    }

    /** The welcome-back lot, waiting to be taken, or null (F6 AC6, DR28). */
    public StarterLot starterLot() {
        return starterLot;
    }

    /** The player is back after a gap: a cheap lot waits for them, once a return (DR28). */
    public void offerStarterLot(StarterLot lot) {
        Check.state(starterLot == null, "one starter lot waits at a time");
        starterLot = lot;
    }

    /** The starter lot is the player's: nothing waits. */
    public void takeStarterLot() {
        Check.state(starterLot != null, "no starter lot waits");
        starterLot = null;
    }

    /** The finished day's accounts, in the evening; null otherwise (F10). */
    public Kanakku kanakku() {
        return kanakku;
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
