package io.github.rameshkumark24.bazaarboss.devtools;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import io.github.rameshkumark24.bazaarboss.core.app.DevContext;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.game.Replay;
import java.util.ArrayList;
import java.util.List;

/**
 * The golden replays on the phone (LLD §7.5, slice 6): each one devtools carries, played in memory through
 * {@code logic.game.Replay} on the replays' own day and version, every hash it reaches beside the file's, which
 * the JVM's ReplayTest checks. Each hash goes to the log too, for adb to read.
 */
final class ReplayScreen extends DevScreen {

    private static final String FOLDER = "replays/";

    ReplayScreen(DevContext game) {
        super(game, "Golden replays");
        FileHandle index = Gdx.files.classpath(FOLDER + "index.txt");
        if (!index.exists()) {
            body.add(wrapped("This build carries no replays.", Type.BODY, Palette.TEXT)).growX().left().row();
            return;
        }
        List<Replay> replays = new ArrayList<>();
        for (String name : index.readString("UTF-8").split("\n")) {
            if (!name.trim().isEmpty()) {
                replays.add(Replay.parse(name.trim(), Gdx.files.classpath(FOLDER + name.trim()).readString("UTF-8")));
            }
        }
        List<List<Replay.Check>> played = new ArrayList<>();
        int hashes = 0;
        int differ = 0;
        for (Replay replay : replays) {
            List<Replay.Check> checks = replay.playInMemory(game.pack());
            played.add(checks);
            for (Replay.Check check : checks) {
                hashes++;
                differ += check.matches() ? 0 : 1;
                Gdx.app.log("BazaarBoss", "replay " + check.where + ": " + check.actual
                        + (check.matches() ? "" : ", but the file says " + check.expected));
            }
        }
        body.add(wrapped(differ == 0
                ? "All " + hashes + " hashes are the files', which the JVM's ReplayTest checks."
                : differ + " of " + hashes + " hashes differ from the files'.", Type.LABEL, Palette.TEXT))
                .growX().left().row();
        for (int r = 0; r < replays.size(); r++) {
            body.add(wrapped(replays.get(r).name + ", seed " + replays.get(r).seed, Type.LABEL, Palette.TEXT))
                    .growX().left().padTop(Space.S16).row();
            for (Replay.Check check : played.get(r)) {
                String line = check.where.substring(check.where.indexOf("line")) + ": " + check.actual
                        + (check.matches() ? "" : ", but the file says " + check.expected);
                body.add(wrapped(line, Type.BODY, check.matches() ? Palette.TEXT_MUTED : Palette.TEXT)).growX()
                        .left().padTop(Space.S4).row();
            }
        }
    }
}
