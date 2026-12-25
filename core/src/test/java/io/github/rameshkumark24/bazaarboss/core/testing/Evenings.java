package io.github.rameshkumark24.bazaarboss.core.testing;

import io.github.rameshkumark24.bazaarboss.core.persist.FileSaveFiles;
import io.github.rameshkumark24.bazaarboss.core.persist.SaveFolder;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.persist.LoadOutcome;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveLoader;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveSink;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.zip.CRC32;

/** Real games at a day's end, their kanakku open (Phase 19). */
public final class Evenings {

    private Evenings() {
    }

    /** Day 1 closed after its first customer: their price taken if the cash allows. */
    public static Game first(SaveSink sink) {
        Game game = Game.newGame(Content.pack(), Clocks.SLICE_DAY, sink, 42L, 1);
        if (!game.haggle().accept(game.turn()).isOk()) {
            throw new AssertionError("seed 42's first customer should be affordable");
        }
        game.haggle().continueToNext(game.turn());
        game.stall().closeForTheDay(game.turn());
        return game;
    }

    /** The same evening with its goal bar full, through a save on disk: the upgrade is there. */
    public static Game withTheBarFull(File dir, SaveSink sink) {
        return resumed(dir, barFull(), sink);
    }

    /** That evening's save. */
    static byte[] barFull() {
        byte[][] last = new byte[1][];
        first((seq, document) -> last[0] = document);
        String document = new String(last[0], StandardCharsets.UTF_8);
        String json = document.substring(document.indexOf('\n') + 1);
        String full = json.replaceFirst("\"goalProgress\":\\d+", "\"goalProgress\":8000");
        return withHeader(full);
    }

    /**
     * Day 1's evening at the stall, the kanakku read, with nothing in the godown and this much cash: broke under ₹500
     * (F11; Phase 20). Closing the kanakku is this game's first commit.
     */
    public static Game broke(File dir, long cash, SaveSink sink) {
        byte[][] last = new byte[1][];
        first((seq, document) -> last[0] = document);
        String document = new String(last[0], StandardCharsets.UTF_8);
        String json = document.substring(document.indexOf('\n') + 1)
                .replaceFirst("\"cash\":\\d+", "\"cash\":" + cash)
                .replaceFirst("\"godown\":\\[.*?\\],\"day\"", "\"godown\":[],\"day\"");
        Game game = resumed(dir, withHeader(json), sink);
        if (!game.day().close(game.turn()).isOk() || game.stall().current().lowCash() == null) {
            throw new AssertionError("₹" + cash + " and nothing to sell should be broke, back at the stall");
        }
        return game;
    }

    /** The game this save holds, loaded as a launch loads it. */
    public static Game resumed(File dir, byte[] save, SaveSink sink) {
        SaveFolder folder = new SaveFolder(dir);
        FileSaveFiles files = new FileSaveFiles(folder);
        try {
            Files.createDirectories(folder.game().toPath().getParent());
            Files.write(folder.game().toPath(), save);
            LoadOutcome loaded = new SaveLoader().load(files, Content.pack(), 1);
            // As the first frame does (SV-6): a marker left behind would send the next load to a backup.
            files.endLoad();
            return Game.resume(loaded, Content.pack(), sink, 1);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** This save's JSON as a whole document: the header a loader checks, then the JSON. */
    static byte[] withHeader(String json) {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        CRC32 crc = new CRC32();
        crc.update(body, 0, body.length);
        return (String.format("BBSAVE %08x %d\n", crc.getValue(), body.length) + json).getBytes(StandardCharsets.UTF_8);
    }
}
