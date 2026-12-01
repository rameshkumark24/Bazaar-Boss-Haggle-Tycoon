package io.github.rameshkumark24.bazaarboss.logic.persist;

/**
 * The save file's format (TRD §4.5): line 1 is {@code BBSAVE <crc32-hex> <byteLength>}, line 2 the JSON.
 *
 * <p><b>Version 1</b> is TRD §4.5's shape without its three conditional fields: {@code bohniDone} (if Q8 is
 * accepted), a haggle's {@code inspectTaps} (if Q4 is) and the day's {@code pendingAd} (Milestone 4). Each
 * arrives with a format version and a migration (LLD §9). Fields whose features come later are written empty
 * until then: the loan, the auction and the reveal as null, the godown as [], the regulars as {}.
 */
public final class SaveFormat {

    /** The format this build writes. Every build reads every older one (TRD §6.3). */
    public static final int CURRENT = 1;
    public static final String MAGIC = "BBSAVE";

    private SaveFormat() {
    }
}
