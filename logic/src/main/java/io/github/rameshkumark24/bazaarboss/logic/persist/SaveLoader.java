package io.github.rameshkumark24.bazaarboss.logic.persist;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import java.io.IOException;

/**
 * The launch's load (TRD §4.10): the game file and the first launch. What can be fixed is repaired before the
 * invariants are checked (SV-3); the backups and the loading marker come with the rest of Phase 13. A newer save is never touched; an unreadable one becomes an outcome,
 * never a crash. A bug in the reader isn't caught here: it would otherwise pass for a damaged save, and a
 * player's game would be thrown away for it (LLD §4.2).
 */
public final class SaveLoader {

    private final SaveCodec codec = new SaveCodec();

    public LoadOutcome load(SaveFiles files, ContentPack pack, int thisVersionCode) {
        if (!files.exists(SaveFiles.Slot.GAME)) {
            return LoadOutcome.firstLaunch();
        }
        byte[] document;
        try {
            document = files.read(SaveFiles.Slot.GAME);
        } catch (IOException e) {
            return LoadOutcome.unreadable("couldn't read game.json: " + e.getMessage());
        }
        try {
            SaveCodec.Versions versions = codec.versions(document);
            if (versions.formatVersion() > SaveFormat.CURRENT || versions.writtenBy() > thisVersionCode
                    || versions.contentVersion() > pack.contentVersion()) {
                return LoadOutcome.newerSave("format " + versions.formatVersion() + ", written by "
                        + versions.writtenBy() + ", content " + versions.contentVersion());
            }
            GameState state = codec.decode(document);
            String unknown = unknownContent(state, pack);
            if (unknown != null) {
                return LoadOutcome.newerSave(unknown);
            }
            Repairs repairs = Repairs.of(state);
            Invariants.check(repairs.state());
            return repairs.any() ? LoadOutcome.repaired(repairs.state(), repairs.notes())
                    : LoadOutcome.loaded(repairs.state());
        } catch (SaveFormatException e) {
            return LoadOutcome.unreadable(e.getMessage());
        }
    }

    /** Content the save names but this pack doesn't have: it came from newer content (TRD §4.10, step 4). */
    private static String unknownContent(GameState state, ContentPack pack) {
        for (Visit visit : state.day().visits()) {
            if (!pack.hasCustomerType(visit.customerTypeId())) {
                return "unknown customer type " + visit.customerTypeId();
            }
            if (visit.brings() != null && !pack.hasItem(visit.brings().itemDefId())) {
                return "unknown item " + visit.brings().itemDefId();
            }
        }
        for (DealRecord deal : state.day().deals()) {
            if (!pack.hasItem(deal.itemDefId())) {
                return "unknown item " + deal.itemDefId();
            }
        }
        for (OwnedItem item : state.godown().items()) {
            if (!pack.hasItem(item.itemDefId())) {
                return "unknown item " + item.itemDefId();
            }
        }
        return null;
    }
}
