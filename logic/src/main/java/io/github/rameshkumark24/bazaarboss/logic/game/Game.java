package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionRules;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Gender;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.day.DayPhase;
import io.github.rameshkumark24.bazaarboss.logic.day.DayState;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleRules;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.NextCustomerView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.haggle.WalkedAway;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Clock;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Dates;
import io.github.rameshkumark24.bazaarboss.logic.persist.LoadOutcome;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveCodec;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFormat;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFormatException;
import io.github.rameshkumark24.bazaarboss.logic.player.Goal;
import io.github.rameshkumark24.bazaarboss.logic.player.GoalView;
import io.github.rameshkumark24.bazaarboss.logic.player.PlayerState;
import io.github.rameshkumark24.bazaarboss.logic.player.Wallet;
import io.github.rameshkumark24.bazaarboss.logic.records.Hints;
import io.github.rameshkumark24.bazaarboss.logic.stock.Display;
import io.github.rameshkumark24.bazaarboss.logic.stock.InspectView;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import java.util.ArrayList;
import java.util.List;

/**
 * The only door from core into the rules (LLD §3.1). Screens send commands and get views back, never the
 * state. Every command that changes anything checks the turn, changes the state, and makes one commit of the
 * whole state (TRD §4.10): exactly once, even across a crash (PRD §7.10).
 */
public final class Game {

    private final GameState state;
    private final ContentPack pack;
    private final SaveSink sink;
    private final SaveCodec codec = new SaveCodec();
    private final HaggleCommands haggle;
    private final AuctionCommands auction;
    private final RevealCommands reveal;
    private final StallCommands stall;
    private final StockCommands stock;
    private final DayCommands day;
    private final RecordsCommands records;
    private long turn;
    private long lastCommitted;
    private long lastFailed;
    private SaveHealth health = SaveHealth.OK;

    private Game(GameState state, ContentPack pack, SaveSink sink) {
        this.state = state;
        this.pack = pack;
        this.sink = sink;
        this.haggle = new HaggleCommands(this);
        this.auction = new AuctionCommands(this);
        this.reveal = new RevealCommands(this);
        this.stall = new StallCommands(this);
        this.stock = new StockCommands(this);
        this.day = new DayCommands(this);
        this.records = new RecordsCommands(this);
    }

    /** The save format this build writes, as Settings shows it (F16 AC4): {@code SaveFormat.CURRENT}. */
    public static int saveFormat() {
        return SaveFormat.CURRENT;
    }

    /**
     * A new game. Day 1's first customer, a walk-in seller, is already haggling (PRD F1), and the game is saved at
     * once, so a kill straight away resumes the same seller.
     *
     * @param seed from SecureRandom, once per game (TRD §4.3)
     * @param versionCode this build's, written into the save
     */
    public static Game newGame(ContentPack pack, Clock clock, SaveSink sink, long seed, int versionCode) {
        Game game = new Game(NewGame.create(pack, clock, seed, versionCode), pack, sink);
        game.commit();
        return game;
    }

    /**
     * A saved game, exactly where it was left (F15 AC1). Nothing has changed, so nothing is written yet, except
     * after a restored backup: that is written as the save at once, so the next launch loads it as the save
     * rather than restoring the backup again and saying so again (TRD §4.10 step 2; Phase 13).
     */
    public static Game resume(LoadOutcome loaded, ContentPack pack, SaveSink sink, int versionCode) {
        Check.arg(loaded.hasGame(), "only a save with a game in it resumes, not " + loaded.kind());
        GameState state = loaded.state();
        state.stampWrittenBy(versionCode);
        state.stampContentVersion(pack.contentVersion());
        Game game = new Game(state, pack, sink);
        // An auction that was running comes back paused, with its bids (F5 AC8): saved at the next commit.
        Auction running = state.day().auction();
        if (running != null && running.status().running() && !running.paused()) {
            AuctionRules.pause(running);
        }
        if (loaded.kind() == LoadOutcome.Kind.RESTORED_FROM_BACKUP) {
            game.commit();
        }
        return game;
    }

    /**
     * This launch's day, read from the phone's clock: the last day played, and F18's days played. Written with
     * the next commit, not now (TRD §4.10 step 5).
     */
    public void notePlayed(Clock clock) {
        long now = clock.nowUtcMs();
        state.stats().notePlayedOn(Dates.localEpochDay(now, clock.zoneOffsetMs(now)));
    }

    /** The last day played, as saved, before this launch notes its own: Welcome back's date. */
    public long lastPlayedEpochDay() {
        return state.stats().lastPlayedEpochDay();
    }

    /** The turn now. Every view carries the turn it was made at. */
    public TurnRef turn() {
        return new TurnRef(turn);
    }

    public HaggleCommands haggle() {
        return haggle;
    }

    public StallCommands stall() {
        return stall;
    }

    /** The godown's commands (Phase 18). */
    public StockCommands stock() {
        return stock;
    }

    /** The day's end: the kanakku and its upgrade (Phase 19). */
    public DayCommands day() {
        return day;
    }

    /** The morning auction's commands (Phase 17). */
    public AuctionCommands auction() {
        return auction;
    }

    /** The won lot's commands, the Reveal and Sort (Phase 18). */
    public RevealCommands reveal() {
        return reveal;
    }

    /**
     * Whether the game is at the stall: no haggle, no auction and no won lot on screen over it. A result owed is
     * shown before anything else, on its own screen (LC-3). The kanakku only shows the finished day, so nothing at
     * the stall waits for it but the screen; its tier-up card, once owed, is seen first.
     */
    public boolean atStall() {
        return !haggling() && !inAuction() && !revealing() && !owes(OwedResult.Kind.TIER_UP);
    }

    /** Whether the kanakku shows: the day has ended, and the player isn't done with it (F10; APP-FLOW §1.3). */
    public boolean kanakkuOpen() {
        return state.day().kanakku() != null && state.day().kanakku().isOpen();
    }

    /** Whether the haggle screen shows: a haggle open, or a haggle's result owed (LC-3). */
    public boolean haggling() {
        return state.day().haggle() != null || haggleResultOwed();
    }

    /** Whether the auction screen shows: the morning's auction running, or its result owed (Phase 17; LC-3). */
    public boolean inAuction() {
        Auction morning = state.day().auction();
        return morning != null && (morning.status().running() || auctionResultOwed());
    }

    /** Whether a won lot is coming out of its bag, or waits to be sorted: its result, still owed, shows first. */
    public boolean revealing() {
        return state.day().reveal() != null && !auctionResultOwed();
    }

    /** Whether the morning auction's result waits to be seen. */
    boolean auctionResultOwed() {
        return owes(OwedResult.Kind.AUCTION);
    }

    /** Whether a haggle's deal result or Lesson waits to be seen. */
    boolean haggleResultOwed() {
        return owes(OwedResult.Kind.DEAL) || owes(OwedResult.Kind.LESSON);
    }

    /** Whether a result of this kind waits to be seen (LC-3). */
    boolean owes(OwedResult.Kind kind) {
        for (OwedResult owed : state.owed()) {
            if (owed.kind() == kind) {
                return true;
            }
        }
        return false;
    }

    public RecordsCommands records() {
        return records;
    }

    /**
     * Runs the save codec once, unsaved, while the game loads: cold code made the first tap's save take 30 ms
     * on Android 16, then 7 ms once warm (LLD U5). Nothing changes, and nothing is committed.
     */
    public void warmUp() {
        try {
            codec.decode(codec.encode(state));
        } catch (SaveFormatException e) {
            throw new IllegalStateException("the codec can't read what it just wrote", e);
        }
    }

    /** From the writer, on the render thread: every commit up to this one is on disk. */
    public void committed(long seqUpTo) {
        lastCommitted = Math.max(lastCommitted, seqUpTo);
        if (lastCommitted >= lastFailed) {
            health = SaveHealth.OK;
        }
    }

    /** From the writer, on the render thread: this commit didn't reach the disk. Play goes on (F15 AC4). */
    public void commitFailed(long seq, SaveProblem problem) {
        if (seq > lastCommitted) {
            lastFailed = seq;
            health = SaveHealth.unsaved(problem);
        }
    }

    public SaveHealth saveHealth() {
        return health;
    }

    GameState state() {
        return state;
    }

    ContentPack pack() {
        return pack;
    }

    boolean isCurrent(TurnRef seen) {
        return seen != null && seen.value() == turn;
    }

    Wallet wallet() {
        return new Wallet(state.player());
    }

    /** The command's one commit: the next turn, and the whole state, encoded on this thread (LLD §3.3). */
    void commit() {
        turn = Math.addExact(turn, 1);
        sink.commit(turn, codec.encode(state));
    }

    /**
     * What the haggle screen shows now: a result still owed comes first (LC-3), with who waits at the stall, then
     * the haggle. Every step has the goal bar, and the first-time hint for where the player is, if one is still to
     * show.
     */
    HaggleStep step() {
        TurnRef now = turn();
        long cash = state.player().cash();
        GoalView goal = goal();
        DayState day = state.day();
        if (haggleResultOwed()) {
            OwedResult owed = state.owed().get(0);
            NextCustomerView next = nextCustomer(day);
            if (owed.kind() == OwedResult.Kind.DEAL) {
                DealRecord deal = day.deal(owed.dealSeq());
                Visit customer = day.visit(deal.visitId());
                HaggleStep.Shared shared = new HaggleStep.Shared(now, cash, goal, hint(Hints.Moment.DEAL));
                return HaggleStep.ofDeal(shared, DealResult.of(deal, pack.item(deal.itemDefId()),
                        pack.customerType(customer.customerTypeId())), next);
            }
            // The visit that ended: its customer's gender picks the lesson's variant (CL-1).
            Visit ended = day.visit(owed.visitId());
            Gender gender = pack.customerType(ended.customerTypeId()).gender();
            HaggleStep.Shared shared = new HaggleStep.Shared(now, cash, goal, hint(Hints.Moment.LESSON));
            return HaggleStep.ofWalkedAway(shared, new WalkedAway(gender.variant(owed.lessonLineId()),
                    owed.reputationDelta(), owed.reputationReasonId()), next);
        }
        Haggle open = day.haggle();
        Check.state(open != null, "the haggle screen shows a result or a haggle; at the stall, ask the stall");
        Visit visit = day.visit(open.visitId());
        CustomerTypeDef type = pack.customerType(visit.customerTypeId());
        ItemDef item = itemOf(visit);
        InspectView inspect = inspectOf(visit, item);
        HaggleView view = HaggleView.of(visit, open, type, pack.personality(type.personalityId()), item, inspect,
                VisitFactory.knownWorth(item, inspect.condition(), inspect.knownFake(), pack.tuning()), pack.steps(),
                cash, pack.tuning().godownFull(state.godown().items().size()));
        HaggleStep.Shared shared = new HaggleStep.Shared(now, cash, goal,
                hint(view.buying() ? Hints.Moment.BUYING : Hints.Moment.SELLING));
        return HaggleStep.ofHaggle(shared, view);
    }

    /** The player's one next goal (F7): the shop, then every item found, then the best deal. */
    GoalView goal() {
        DealRecord best = state.records().bestDealEver();
        return Goal.next(state.player(), pack.tuning().goal(), state.records().discovered().size(),
                pack.items().size(), best == null ? 0 : best.profit());
    }

    /** The hint to show at this moment, if one is still to show (F1). */
    private String hint(Hints.Moment moment) {
        return Hints.next(state.hintsSeen(), moment);
    }

    /** The first customer waiting, as a result shows them (F2 AC13), or null: that was the day's last. */
    private NextCustomerView nextCustomer(DayState day) {
        Visit waiting = day.firstWaiting();
        return waiting == null ? null : NextCustomerView.of(waiting, pack.customerType(waiting.customerTypeId()));
    }

    /** What the stall shows now (PRD F6), with a line to show once, or null. */
    StallStep stallStep(String noticeLineId) {
        Display display = new Display(state.godown(), state.displaySlots(pack));
        List<StallStep.Slot> slots = new ArrayList<>();
        List<OwnedItem> bySlot = display.slots();
        for (int i = 0; i < bySlot.size(); i++) {
            OwnedItem item = bySlot.get(i);
            slots.add(new StallStep.Slot(i, item == null ? null : itemView(item)));
        }
        List<StallStep.Item> offDisplay = new ArrayList<>();
        for (OwnedItem item : state.godown().items()) {
            if (item.displaySlot() == null) {
                offDisplay.add(itemView(item));
            }
        }
        List<StallStep.Waiting> waiting = new ArrayList<>();
        for (Visit visit : state.day().waiting()) {
            String itemDefId = waitingItemDefId(visit);
            ItemDef wanted = itemDefId == null ? null : pack.item(itemDefId);
            waiting.add(new StallStep.Waiting(visit.id(), NextCustomerView.of(visit,
                    pack.customerType(visit.customerTypeId())), itemDefId,
                    wanted == null ? null : wanted.nameLineId(), wanted == null ? null : wanted.artKit()));
        }
        PlayerState player = state.player();
        boolean morning = state.day().phase() == DayPhase.MORNING;
        StallStep.Stock stock = new StallStep.Stock(slots, offDisplay, state.godown().items().size(),
                pack.tuning().godownLimit(), state.records().discovered().size(), pack.items().size());
        return new StallStep(turn(), player.cash(), player.reputation(), player.dayNumber(), state.day().phase(),
                goal(), stock, waiting, haggling(), !atStall(), kanakkuOpen(), noticeLineId,
                morning && state.day().auction() == null,
                morning && state.day().auction() != null && !inAuction());
    }

    private StallStep.Item itemView(OwnedItem item) {
        ItemDef def = pack.item(item.itemDefId());
        return new StallStep.Item(item.id(), item.itemDefId(), def.nameLineId(), def.artKit(), item.condition(),
                item.reserved());
    }

    /** What a waiting customer brings, or wants: an item that went shows nothing (HE-7 is settled as they're served). */
    private String waitingItemDefId(Visit visit) {
        if (visit.direction() == Direction.SELLS) {
            return visit.itemDefId();
        }
        OwnedItem wanted = state.godown().find(visit.wantsItemId());
        return wanted == null ? null : wanted.itemDefId();
    }

    /** The item a visit is about: what a seller brings, or the godown item a buyer wants. */
    ItemDef itemOf(Visit visit) {
        Long wanted = visit.wantsItemId();
        return pack.item(wanted == null ? visit.itemDefId() : state.godown().item(wanted).itemDefId());
    }

    /** What Inspect shows of a visit's item, mid-haggle: each look costs a point of patience (Q4). */
    InspectView inspectOf(Visit visit, ItemDef item) {
        Long wanted = visit.wantsItemId();
        return wanted == null ? InspectView.of(item, visit.brings(), HaggleRules.INSPECT_PATIENCE)
                : InspectView.of(item, state.godown().item(wanted), HaggleRules.INSPECT_PATIENCE);
    }
}
