package io.github.rameshkumark24.bazaarboss.tools.content;

import io.github.rameshkumark24.bazaarboss.logic.content.ClueDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.RegularDef;
import io.github.rameshkumark24.bazaarboss.logic.content.RivalDef;
import io.github.rameshkumark24.bazaarboss.logic.content.TeaserDef;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * content/ids-ever-shipped.txt: every ID that has gone out in a release and that a saved game can hold (TRD §6.1;
 * EDGE-CASES BR-4). Such an ID is permanent: remove it, and a save that names it can't load. {@code bundleRelease}
 * adds to the file before every release, and the validator fails when one of its IDs is gone.
 *
 * <p>An entry is a kind and an ID, since an item and a special may share a name. What a save never names isn't
 * listed, so it may still go: categories, personalities, Today's specials, and every line of dialogue (an offer
 * keeps its moment, such as reason_opening, not the words that were said).
 */
public final class ShippedIds {

    static final String FILE = "ids-ever-shipped.txt";

    /**
     * The families of logic's LineId that a save names: an offer's moment, why the reputation moved, an owed Lesson,
     * and the hints already seen.
     */
    static final Set<String> SAVED_LINES = new LinkedHashSet<>(Arrays.asList("reason", "reputation", "lesson", "hint"));

    private static final String HEADER = "# Every ID that has gone out in a release and that a saved game can hold"
            + " (TRD §6.1; EDGE-CASES BR-4).\n"
            + "# ./gradlew :tools:recordShippedIds adds to this file, and every bundleRelease runs it first.\n"
            + "# Never remove a line: a player's save may hold the ID. Retire an ID by leaving it unused.\n";

    private ShippedIds() {
    }

    /** What a save from this build could name, each as "kind id". */
    static SortedSet<String> savable(ContentPack pack, List<String> codeLineIds) {
        SortedSet<String> ids = new TreeSet<>();
        for (ItemDef item : pack.items()) {
            ids.add("item " + item.id());
        }
        for (ClueDef clue : pack.clues()) {
            ids.add("clue " + clue.id());
        }
        for (CustomerTypeDef type : pack.customerTypes()) {
            ids.add("customer " + type.id());
        }
        for (RegularDef regular : pack.regulars()) {
            ids.add("regular " + regular.id());
        }
        for (RivalDef rival : pack.rivals()) {
            ids.add("rival " + rival.id());
        }
        for (TeaserDef teaser : pack.teasers()) {
            ids.add("teaser " + teaser.id());
        }
        for (String lineId : codeLineIds) {
            if (SAVED_LINES.contains(Families.of(lineId))) {
                ids.add("line " + lineId);
            }
        }
        return ids;
    }

    /** Every ID in the file is still here. */
    static void check(List<String> shipped, ContentPack pack, List<String> codeLineIds, Problems problems) {
        if (shipped.isEmpty() || pack == null) {
            return;
        }
        Set<String> present = savable(pack, codeLineIds);
        for (String entry : shipped) {
            if (!present.contains(entry)) {
                problems.error(FILE + ", " + entry, "has shipped and is gone. A save that holds it couldn’t load"
                        + " (BR-4): put it back. Retire it by leaving it unused, never by removing it.");
            }
        }
    }

    /**
     * The file's text with every ID this build could save: what it already has, in order, and the new ones. The same
     * text, when nothing is new.
     */
    public static String updated(ContentSources sources, ContentPack pack) {
        SortedSet<String> ids = new TreeSet<>(TextFiles.entries(sources.idsEverShipped));
        if (!ids.addAll(savable(pack, sources.codeLineIds)) && sources.idsEverShipped != null) {
            return sources.idsEverShipped;
        }
        return HEADER + String.join("\n", ids) + "\n";
    }
}
