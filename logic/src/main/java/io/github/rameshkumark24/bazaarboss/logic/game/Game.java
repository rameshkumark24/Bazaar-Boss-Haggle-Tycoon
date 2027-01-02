package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionRules;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Clock;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.persist.LoadOutcome;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveCodec;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFormat;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFormatException;
import io.github.rameshkumark24.bazaarboss.logic.player.Wallet;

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
    private final PlayerCommands player;
    private final RecordsCommands records;
    private final ComeBackCommands comeBack;
    private final Steps steps;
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
        this.player = new PlayerCommands(this);
        this.records = new RecordsCommands(this);
        this.comeBack = new ComeBackCommands(this);
        this.steps = new Steps(this);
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

    /** The ways out when broke: Periyappa's loan and a cheap-seller day (Phase 20). */
    public PlayerCommands player() {
        return player;
    }

    /** The phone's calendar day, Today's special and the welcome-back lot (Phase 20a). */
    public ComeBackCommands comeBack() {
        return comeBack;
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

    /** The hour the bazaar is in: the light behind every screen (PRD F23). */
    public TimeOfDay timeOfDay() {
        return TimeOfDay.of(state.day());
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

    /**
     * Why a command given at the stall can't run, or null when it can: the screen showed an older turn (IN-1), or the
     * game isn't at the stall. What else the command needs is its own to check.
     */
    Rejected refuseAtStall(TurnRef seen) {
        return !isCurrent(seen) ? Rejected.STALE_TURN : atStall() ? null : Rejected.NOT_AVAILABLE;
    }

    /** What the haggle's screen and the stall show now. */
    Steps steps() {
        return steps;
    }

    Wallet wallet() {
        return new Wallet(state.player());
    }

    /** The command's one commit: the next turn, and the whole state, encoded on this thread (LLD §3.3). */
    void commit() {
        turn = Math.addExact(turn, 1);
        sink.commit(turn, codec.encode(state));
    }
}
