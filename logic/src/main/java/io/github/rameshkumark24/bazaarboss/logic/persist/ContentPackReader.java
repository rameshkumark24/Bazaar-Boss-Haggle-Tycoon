package io.github.rameshkumark24.bazaarboss.logic.persist;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.SlicePack;

/**
 * Where the game gets its content (TRD §4.4). In the slice the pack is written by hand, in code; Phase 8 reads
 * assets/content/pack.json here instead, with the same explicit keys as the save.
 */
public final class ContentPackReader {

    private ContentPackReader() {
    }

    /** The vertical slice's pack (Phase 6). */
    public static ContentPack slice() {
        return SlicePack.create();
    }
}
