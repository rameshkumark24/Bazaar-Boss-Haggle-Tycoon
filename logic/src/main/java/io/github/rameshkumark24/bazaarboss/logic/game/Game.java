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
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.WalkedAway;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Clock;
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
    private long turn;
    private long lastCommitted;
    private long lastFailed;
    private SaveHealth health = SaveHealth.OK;

    private Game(GameState state, ContentPack pack, SaveSink sink) {
        this.state = state;
        this.pack = pack;
        this.sink = sink;
        this.haggle = new HaggleCommands(this);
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

    /** A saved game, exactly where it was left (F15 AC1). Nothing has changed, so nothing is written yet. */
    public static Game resume(LoadOutcome loaded, ContentPack pack, SaveSink sink, int versionCode) {
        Check.arg(loaded.kind() == LoadOutcome.Kind.LOADED, "only a loaded save resumes, not " + loaded.kind());
        GameState state = loaded.state();
        state.stampWrittenBy(versionCode);
        state.stampContentVersion(pack.contentVersion());
        return new Game(state, pack, sink);
    }

    /** The turn now. Every view carries the turn it was made at. */
    public TurnRef turn() {
        return new TurnRef(turn);
    }

    public HaggleCommands haggle() {
        return haggle;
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

    /** What the screen shows now: a result still owed comes first (LC-3), then the haggle. */
    HaggleStep step() {
        TurnRef now = turn();
        long cash = state.player().cash();
        DayState day = state.day();
        if (!state.owed().isEmpty()) {
            OwedResult owed = state.owed().get(0);
            if (owed.kind() == OwedResult.Kind.DEAL) {
                DealRecord deal = day.deal(owed.dealSeq());
                Visit seller = day.visit(deal.visitId());
                return HaggleStep.ofDeal(now, cash, DealResult.of(deal, pack.item(deal.itemDefId()),
                        pack.customerType(seller.customerTypeId())));
            }
            // Owed until Continue, which brings the next seller: until then the day's last visit is the one that
            // ended, and its customer's gender picks the lesson's variant (CL-1). The save needs no new field.
            Visit ended = day.visits().get(day.visits().size() - 1);
            Gender gender = pack.customerType(ended.customerTypeId()).gender();
            return HaggleStep.ofWalkedAway(now, cash, new WalkedAway(gender.variant(owed.lessonLineId()),
                    owed.reputationDelta(), owed.reputationReasonId()));
        }
        Haggle open = day.haggle();
        Check.state(open != null, "with no result owed, a haggle is open");
        Visit visit = day.visit(open.visitId());
        CustomerTypeDef type = pack.customerType(visit.customerTypeId());
        return HaggleStep.ofHaggle(now, cash, HaggleView.of(visit, open, type, pack.personality(type.personalityId()),
                itemOf(visit), conditionOf(visit), pack.steps(), cash));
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
