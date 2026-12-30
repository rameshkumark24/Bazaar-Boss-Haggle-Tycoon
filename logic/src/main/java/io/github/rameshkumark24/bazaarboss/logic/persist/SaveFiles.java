package io.github.rameshkumark24.bazaarboss.logic.persist;

import java.io.IOException;
import java.util.Locale;

/** The save's files, as bytes (LLD §3.1). core.persist.FileSaveFiles implements it; tests use a fake. */
public interface SaveFiles {

    /** The save and its two backups, in the order a launch tries them (TRD §4.10). */
    enum Slot {
        GAME,
        BAK1,
        BAK2
    }

    byte[] read(Slot slot) throws IOException;

    boolean exists(Slot slot);

    /** When the file was last written, in ms since the epoch: the restored-backup card's time (F15 AC3). */
    long writtenAtMs(Slot slot);

    /** Moves an unreadable file aside, into broken/, so nothing loads it again (TRD §4.10). */
    void moveToBroken(Slot slot) throws IOException;

    /**
     * What a launch was loading when it died, from the loading marker, or null (SV-6; TRD §4.10 step 0). A marker
     * that can't be read is {@link LoadingMarker#read}'s to judge.
     */
    LoadingMarker interruptedLoad();

    /** Writes the loading marker, naming the file about to be loaded; the game clears it after its first frame. */
    void beginLoad(LoadingMarker marker) throws IOException;

    /**
     * What the {@code loading} marker says while a file is loaded: which one, and whether this is its second try
     * (SV-6; TRD §4.10 step 0). A launch that finds one follows a launch that died loading. It can't tell a crash from
     * a kill, a swipe or Android short of memory, so the save gets a second try, and only one that ends two launches
     * in a row is given up (K36). A backup gets one: {@code bak1} is often the very save that failed, and a crash must
     * not go on repeating.
     */
    final class LoadingMarker {

        private static final String AGAIN = "-again";

        private final Slot slot;
        private final boolean again;

        private LoadingMarker(Slot slot, boolean again) {
            this.slot = slot;
            this.again = again;
        }

        static LoadingMarker first(Slot slot) {
            return new LoadingMarker(slot, false);
        }

        /** The save, tried a second time. */
        static LoadingMarker secondTry() {
            return new LoadingMarker(Slot.GAME, true);
        }

        /**
         * What a marker's file says. One cut short, or that can't be read (null), still says a launch died loading:
         * the save is given up, since nobody knows how often it was tried.
         */
        public static LoadingMarker read(String text) {
            for (Slot slot : Slot.values()) {
                if (first(slot).text().equals(text)) {
                    return first(slot);
                }
            }
            return secondTry();
        }

        /** The marker as its file holds it: {@code game}, {@code game-again}, {@code bak1} or {@code bak2}. */
        public String text() {
            return slot.toString().toLowerCase(Locale.ROOT) + (again ? AGAIN : "");
        }

        Slot slot() {
            return slot;
        }

        /** Whether the launch after the one that died tries the same file again. */
        boolean deservesAnotherTry() {
            return slot == Slot.GAME && !again;
        }
    }
}
