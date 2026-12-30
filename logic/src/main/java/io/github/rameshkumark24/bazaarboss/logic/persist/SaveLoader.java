package io.github.rameshkumark24.bazaarboss.logic.persist;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.RivalState;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.day.DayState;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFiles.LoadingMarker;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFiles.Slot;
import io.github.rameshkumark24.bazaarboss.logic.records.RegularMemory;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The launch's load (TRD §4.10): the save, then {@code bak1}, then {@code bak2}. The loading marker names each
 * file before it's tried. A launch that finds it follows one that died loading: it tries the save once more, and gives
 * up on it the second time, or on a backup the first ({@link LoadingMarker}; SV-6, K36).
 *
 * <p>What can be fixed is repaired before the invariants are checked (SV-3). A newer file at any step blocks, with
 * nothing moved (SV-7). Files that failed go to {@code broken/} only once a later one loads, or all have failed:
 * kept for a report, never loaded again. An unreadable file becomes an outcome, never a crash. A bug in the reader
 * isn't caught here: it would otherwise pass for a damaged save, and a player's game would be thrown away for it
 * (LLD §4.2); the marker is what saves the launches after it.
 */
public final class SaveLoader {

    private final SaveCodec codec = new SaveCodec();

    public LoadOutcome load(SaveFiles files, ContentPack pack, int thisVersionCode) {
        LoadingMarker died = files.interruptedLoad();
        if (died == null && !anyExists(files)) {
            return LoadOutcome.firstLaunch();
        }
        List<Slot> failed = new ArrayList<>();
        Problems problems = new Problems();
        for (Slot slot : Slot.values()) {
            boolean again = died != null && slot == died.slot() && died.deservesAnotherTry();
            if (died != null && slot.ordinal() <= died.slot().ordinal() && !again) {
                if (files.exists(slot)) {
                    failed.add(slot);
                    problems.add(slot, slot == died.slot() ? "the last launch died while loading it"
                            : "failed before the last launch died");
                }
                continue;
            }
            if (!files.exists(slot)) {
                problems.add(slot, "missing");
                continue;
            }
            LoadOutcome attempt = attempt(files, slot, again, pack, thisVersionCode, problems);
            if (attempt.kind() == LoadOutcome.Kind.NEWER_SAVE) {
                return attempt;
            }
            if (attempt.hasGame()) {
                setAside(files, failed, problems);
                if (slot == Slot.GAME) {
                    return attempt;
                }
                problems.addNote(attempt.problem());
                return LoadOutcome.restored(attempt.state(), slot, files.writtenAtMs(slot), problems.toString());
            }
            failed.add(slot);
            problems.add(slot, attempt.problem());
        }
        setAside(files, failed, problems);
        return LoadOutcome.unreadable(problems.toString());
    }

    /** One file: LOADED, REPAIRED, NEWER_SAVE or UNREADABLE, each with what it found. */
    private LoadOutcome attempt(SaveFiles files, Slot slot, boolean again, ContentPack pack, int thisVersionCode,
            Problems problems) {
        try {
            files.beginLoad(again ? LoadingMarker.secondTry() : LoadingMarker.first(slot));
        } catch (IOException e) {
            // A full disk mustn't stop the load: only SV-6's guard against a crash while loading is lost.
            problems.addNote("couldn't write the loading marker: " + e.getMessage());
        }
        byte[] document;
        try {
            document = files.read(slot);
        } catch (IOException e) {
            return LoadOutcome.unreadable("couldn't read it: " + e.getMessage());
        }
        try {
            SaveCodec.Versions versions = codec.versions(document);
            if (versions.formatVersion() > SaveFormat.CURRENT || versions.writtenBy() > thisVersionCode
                    || versions.contentVersion() > pack.contentVersion()) {
                return LoadOutcome.newerSave(name(slot) + ": format " + versions.formatVersion() + ", written by "
                        + versions.writtenBy() + ", content " + versions.contentVersion());
            }
            GameState state = codec.decode(document);
            String unknown = unknownContent(state, pack);
            if (unknown != null) {
                return LoadOutcome.newerSave(name(slot) + ": " + unknown);
            }
            Repairs repairs = Repairs.of(state, state.player().tier().displaySlots(pack.tuning().stall()));
            Invariants.check(repairs.state(), pack.tuning().stall());
            return repairs.any() ? LoadOutcome.repaired(repairs.state(), repairs.notes())
                    : LoadOutcome.loaded(repairs.state());
        } catch (SaveFormatException e) {
            return LoadOutcome.unreadable(e.getMessage());
        }
    }

    private static boolean anyExists(SaveFiles files) {
        for (Slot slot : Slot.values()) {
            if (files.exists(slot)) {
                return true;
            }
        }
        return false;
    }

    /** The files that failed, into broken/; one that won't move is noted, and the next commit replaces it. */
    private static void setAside(SaveFiles files, List<Slot> failed, Problems problems) {
        for (Slot slot : failed) {
            try {
                files.moveToBroken(slot);
            } catch (IOException e) {
                problems.addNote("couldn't move " + name(slot) + " into broken/: " + e.getMessage());
            }
        }
    }

    /** The file's name in a report: game, bak1 or bak2. */
    static String name(Slot slot) {
        return slot == Slot.GAME ? "game" : slot.toString().toLowerCase(java.util.Locale.ROOT);
    }

    /** Content the save names but this pack doesn't have: it came from newer content (TRD §4.10, step 4). */
    private static String unknownContent(GameState state, ContentPack pack) {
        String today = unknownToday(state.day(), pack);
        if (today != null) {
            return today;
        }
        for (OwnedItem item : state.godown().items()) {
            if (!pack.hasItem(item.itemDefId())) {
                return "unknown item " + item.itemDefId();
            }
        }
        DealRecord best = state.records().bestDealEver();
        if (best != null && !pack.hasItem(best.itemDefId())) {
            return "unknown item " + best.itemDefId() + ", in the best deal ever";
        }
        String comeBack = unknownComeBack(state, pack);
        if (comeBack != null) {
            return comeBack;
        }
        String teaserId = state.records().pendingTeaserId();
        return teaserId != null && pack.teaser(teaserId) == null ? "unknown teaser " + teaserId : null;
    }

    /** The same, for the day under way: its customers, the morning's auction, its deals and its kanakku. */
    private static String unknownToday(DayState day, ContentPack pack) {
        for (Visit visit : day.visits()) {
            if (!pack.hasCustomerType(visit.customerTypeId())) {
                return "unknown customer type " + visit.customerTypeId();
            }
            if (visit.brings() != null && !pack.hasItem(visit.brings().itemDefId())) {
                return "unknown item " + visit.brings().itemDefId();
            }
            if (visit.regularId() != null && pack.regular(visit.regularId()) == null) {
                return "unknown regular " + visit.regularId();
            }
        }
        Auction auction = day.auction();
        if (auction != null) {
            for (OfferedItem item : auction.lot().items()) {
                if (!pack.hasItem(item.itemDefId())) {
                    return "unknown item " + item.itemDefId() + ", in this morning's lot";
                }
            }
            for (RivalState rival : auction.rivals()) {
                if (!pack.hasRival(rival.rivalDefId())) {
                    return "unknown rival " + rival.rivalDefId();
                }
            }
        }
        for (String typeId : day.toCome()) {
            if (!pack.hasCustomerType(typeId)) {
                return "unknown customer type " + typeId + ", still to come today";
            }
        }
        for (DealRecord deal : day.deals()) {
            if (!pack.hasItem(deal.itemDefId())) {
                return "unknown item " + deal.itemDefId();
            }
        }
        if (day.kanakku() != null) {
            for (DealRecord deal : day.kanakku().deals()) {
                if (!pack.hasItem(deal.itemDefId())) {
                    return "unknown item " + deal.itemDefId() + ", in the kanakku";
                }
            }
        }
        return null;
    }

    /** The same, for what waits for a player's return: the starter lot, and the regulars' last deals (Phase 20a). */
    private static String unknownComeBack(GameState state, ContentPack pack) {
        if (state.day().starterLot() != null) {
            for (OfferedItem item : state.day().starterLot().items()) {
                if (!pack.hasItem(item.itemDefId())) {
                    return "unknown item " + item.itemDefId() + ", in the starter lot";
                }
            }
        }
        for (Map.Entry<String, RegularMemory> regular : state.records().regulars().entrySet()) {
            if (pack.regular(regular.getKey()) == null) {
                return "unknown regular " + regular.getKey();
            }
            if (!pack.hasItem(regular.getValue().itemDefId())) {
                return "unknown item " + regular.getValue().itemDefId() + ", in a regular's last deal";
            }
        }
        return null;
    }

    /** What went wrong with each file, in order, for the "lost progress" report. */
    private static final class Problems {
        private final StringBuilder text = new StringBuilder();

        void add(Slot slot, String problem) {
            addNote(name(slot) + ": " + problem);
        }

        void addNote(String note) {
            if (note == null || note.isEmpty()) {
                return;
            }
            if (text.length() > 0) {
                text.append("; ");
            }
            text.append(note);
        }

        @Override
        public String toString() {
            return text.toString();
        }
    }
}
