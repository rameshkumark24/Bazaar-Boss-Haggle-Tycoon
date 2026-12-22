package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.day.DayState;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.player.PlayerState;
import io.github.rameshkumark24.bazaarboss.logic.records.Records;
import io.github.rameshkumark24.bazaarboss.logic.records.Stats;
import io.github.rameshkumark24.bazaarboss.logic.stock.Godown;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The whole game, the save's root (TRD §4.5). The render thread owns it; the writer thread only ever sees its
 * bytes (LLD §3.1). No field says who owns it: where the file lives does (TRD §4.7).
 */
public final class GameState {

    private int writtenBy;
    private int contentVersion;
    private final long createdAtUtcMs;
    private long nextId;
    private final Rng rng;
    private final PlayerState player;
    private final Godown godown;
    private final DayState day;
    private final Records records;
    private final Stats stats;
    private final List<String> hintsSeen;
    private final List<OwedResult> owed;

    public GameState(int writtenBy, int contentVersion, long createdAtUtcMs, long nextId, Rng rng, PlayerState player,
            Godown godown, DayState day, Records records, Stats stats, List<String> hintsSeen, List<OwedResult> owed) {
        Check.arg(nextId >= 1, "ids count from 1");
        List<String> sortedHints = new ArrayList<>(hintsSeen);
        Collections.sort(sortedHints);
        this.writtenBy = writtenBy;
        this.contentVersion = contentVersion;
        this.createdAtUtcMs = createdAtUtcMs;
        this.nextId = nextId;
        this.rng = rng;
        this.player = player;
        this.godown = godown;
        this.day = day;
        this.records = records;
        this.stats = stats;
        this.hintsSeen = sortedHints;
        this.owed = new ArrayList<>(owed);
    }

    /** The versionCode of the build that wrote it: a save from a newer build is never touched (TRD §4.10). */
    public int writtenBy() {
        return writtenBy;
    }

    /** The content version of the build that wrote it: a save from newer content is never touched (TRD §4.10). */
    public int contentVersion() {
        return contentVersion;
    }

    public long createdAtUtcMs() {
        return createdAtUtcMs;
    }

    /** The next instance id: monotonic, unique within the save, never reused (TRD §4.2). */
    public long nextId() {
        return nextId;
    }

    public Rng rng() {
        return rng;
    }

    public PlayerState player() {
        return player;
    }

    /** Everything the player holds (PRD F9). */
    public Godown godown() {
        return godown;
    }

    public DayState day() {
        return day;
    }

    public Records records() {
        return records;
    }

    public Stats stats() {
        return stats;
    }

    /** The first-time hints dismissed, sorted. */
    public List<String> hintsSeen() {
        return Collections.unmodifiableList(hintsSeen);
    }

    public List<OwedResult> owed() {
        return Collections.unmodifiableList(owed);
    }

    long takeId() {
        long id = nextId;
        nextId = Math.addExact(nextId, 1);
        return id;
    }

    /** How many items the player shows to buyers at once: their tier's (F7). */
    int displaySlots(ContentPack pack) {
        return player.tier().displaySlots(pack.tuning().stall());
    }

    void stampWrittenBy(int versionCode) {
        writtenBy = versionCode;
    }

    void stampContentVersion(int version) {
        contentVersion = version;
    }

    void owe(OwedResult result) {
        for (OwedResult already : owed) {
            Check.state(already.kind() != result.kind(), "at most one owed result of each kind (TRD §4.5)");
        }
        owed.add(result);
    }

    void dismissOwed() {
        owed.clear();
    }

    /** A first-time hint is dismissed, for good: kept sorted, once (§7.10, never twice). */
    void noteHintSeen(String hintId) {
        int at = Collections.binarySearch(hintsSeen, hintId);
        if (at < 0) {
            hintsSeen.add(-at - 1, hintId);
        }
    }
}
