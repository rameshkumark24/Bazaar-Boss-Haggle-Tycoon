package io.github.rameshkumark24.bazaarboss.logic.persist;

/**
 * The save file's format (TRD §4.5): line 1 is {@code BBSAVE <crc32-hex> <byteLength>}, line 2 the JSON.
 *
 * <p><b>Version 1</b> is TRD §4.5's shape without the day's {@code pendingAd} (Milestone 4). Until the first
 * closed-test build (Phase 30), its shape changes in place, as BUILD-PLAN's save-format rule says: Phase 9 added
 * {@code bohniDone} and the godown's items, Phase 12a each deal's {@code marketPrice}, Phase 14 the day's
 * {@code toCome}, Phase 15 each item's {@code giveawayClueId} in place of {@code fake}, Phase 17 the morning's
 * {@code auction} and an owed auction result, Phase 18 the won lot's {@code reveal}; and the build that adds a field
 * makes the v1 fixture again. From Phase 30, each new field arrives with a format version and a migration (TRD §6.3;
 * LLD §9). Fields whose features come later are written empty until then: the loan as null, the regulars as {}.
 */
public final class SaveFormat {

    /** The format this build writes. Every build reads every older one (TRD §6.3). */
    public static final int CURRENT = 1;
    public static final String MAGIC = "BBSAVE";

    private SaveFormat() {
    }
}
