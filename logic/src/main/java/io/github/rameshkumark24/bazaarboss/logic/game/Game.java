package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Gender;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.day.DayState;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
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
import io.github.rameshkumark24.bazaarboss.logic.player.Wallet;
import io.github.rameshkumark24.bazaarboss.logic.records.Hints;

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
        this.records = new RecordsCommands(this);
    }

    /**
     * A new game. The first walk-in seller is already there (the slice has no stall yet), and the game is
     * saved at once, so a kill straight away resumes the same seller.
     *
     * @param seed from SecureRandom, once per game (TRD §4.3)
     * @param versionCode this build's, written into the save
     */
    /** The save format this build writes, as Settings shows it (F16 AC4): {@code SaveFormat.CURRENT}. */
    public static int saveFormat() {
        return SaveFormat.CURRENT;
    }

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
     * What the screen shows now: a result still owed comes first (LC-3), with who comes next, then the haggle.
     * Every step has the goal bar, and the first-time hint for where the player is, if one is still to show.
     */
    HaggleStep step() {
        TurnRef now = turn();
        long cash = state.player().cash();
        GoalView goal = Goal.view(state.player(), pack.tuning().goal());
        DayState day = state.day();
        if (!state.owed().isEmpty()) {
            OwedResult owed = state.owed().get(0);
            NextCustomerView next = nextCustomer(day);
            if (owed.kind() == OwedResult.Kind.DEAL) {
                DealRecord deal = day.deal(owed.dealSeq());
                Visit customer = day.visit(deal.visitId());
                HaggleStep.Shared shared = new HaggleStep.Shared(now, cash, goal, hint(Hints.Moment.DEAL));
                return HaggleStep.ofDeal(shared, DealResult.of(deal, pack.item(deal.itemDefId()),
                        pack.customerType(customer.customerTypeId())), next);
            }
            // Owed until Continue, which serves the customer waiting: until then the visit that ended is the last
            // that left, and its customer's gender picks the lesson's variant (CL-1). The save needs no new field.
            Visit ended = day.lastLeft();
            Check.state(ended != null, "a Lesson's visit is still here");
            Gender gender = pack.customerType(ended.customerTypeId()).gender();
            HaggleStep.Shared shared = new HaggleStep.Shared(now, cash, goal, hint(Hints.Moment.LESSON));
            return HaggleStep.ofWalkedAway(shared, new WalkedAway(gender.variant(owed.lessonLineId()),
                    owed.reputationDelta(), owed.reputationReasonId()), next);
        }
        Haggle open = day.haggle();
        Check.state(open != null, "with no result owed, a haggle is open");
        Visit visit = day.visit(open.visitId());
        CustomerTypeDef type = pack.customerType(visit.customerTypeId());
        ItemDef item = itemOf(visit);
        int condition = conditionOf(visit);
        HaggleView view = HaggleView.of(visit, open, type, pack.personality(type.personalityId()), item, condition,
                VisitFactory.worth(item, condition, pack.tuning()), pack.steps(), cash);
        HaggleStep.Shared shared = new HaggleStep.Shared(now, cash, goal,
                hint(view.buying() ? Hints.Moment.BUYING : Hints.Moment.SELLING));
        return HaggleStep.ofHaggle(shared, view);
    }

    /** The hint to show at this moment, if one is still to show (F1). */
    private String hint(Hints.Moment moment) {
        return Hints.next(state.hintsSeen(), moment);
    }

    /** The customer waiting, as a result shows them: drawn as the haggle ended (F2 AC13). */
    private NextCustomerView nextCustomer(DayState day) {
        Visit waiting = day.waiting();
        Check.state(waiting != null, "a customer waits whenever a result shows");
        return NextCustomerView.of(waiting, pack.customerType(waiting.customerTypeId()));
    }

    /** The item a visit is about: what a seller brings, or the godown item a buyer wants. */
    ItemDef itemOf(Visit visit) {
        Long wanted = visit.wantsItemId();
        return pack.item(wanted == null ? visit.itemDefId() : state.godown().item(wanted).itemDefId());
    }

    int conditionOf(Visit visit) {
        Long wanted = visit.wantsItemId();
        return wanted == null ? visit.brings().condition() : state.godown().item(wanted).condition();
    }
}
