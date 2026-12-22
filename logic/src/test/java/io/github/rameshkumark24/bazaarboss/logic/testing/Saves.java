package io.github.rameshkumark24.bazaarboss.logic.testing;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.persist.LoadOutcome;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveCodec;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFiles;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveLoader;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.zip.CRC32;

/** Helpers for tests that play the slice and read its saves. */
public final class Saves {

    public static final int VERSION_CODE = 1;

    private Saves() {
    }

    public static ContentPack pack() {
        return Packs.slice();
    }

    /** A new slice game on the fixed day, committing into the sink. */
    public static Game newGame(long seed, RecordingSink sink) {
        return Game.newGame(pack(), FakeClock.sliceDay(), sink, seed, VERSION_CODE);
    }

    /** What a launch would load from this document. */
    public static LoadOutcome load(byte[] document) {
        return new SaveLoader().load(new MemorySaveFiles().put(SaveFiles.Slot.GAME, document), pack(), VERSION_CODE);
    }

    /** A restart: the game as the next launch would resume it from this document. */
    public static Game resume(byte[] document, RecordingSink sink) {
        return Game.resume(load(document), pack(), sink, VERSION_CODE);
    }

    /** The same save, with brass lamps bought until the godown holds this many. */
    public static byte[] withStockOf(byte[] document, int items) {
        GameState state = load(document).state();
        long id = state.nextId();
        while (state.godown().items().size() < items) {
            // Past the counter: the load's repairs raise it above every id in use.
            state.godown().add(OwnedItem.bought(id++, new OfferedItem(Packs.BRASS_LAMP, 3, null,
                    Collections.<String>emptyList()), 400, 1));
        }
        return new SaveCodec().encode(state);
    }

    /** The JSON line of a save. */
    public static String json(byte[] document) {
        String text = new String(document, StandardCharsets.UTF_8);
        return text.substring(text.indexOf('\n') + 1);
    }

    /** A save holding this JSON, with a correct header: for edits that only the JSON checks should catch. */
    public static byte[] withJson(String json) {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        CRC32 crc = new CRC32();
        crc.update(body, 0, body.length);
        String hex = Long.toHexString(crc.getValue());
        String header = "BBSAVE " + "00000000".substring(hex.length()) + hex + " " + body.length + "\n";
        return (header + json).getBytes(StandardCharsets.UTF_8);
    }
}
