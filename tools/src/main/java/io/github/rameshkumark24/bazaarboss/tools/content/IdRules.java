package io.github.rameshkumark24.bazaarboss.tools.content;

import io.github.rameshkumark24.bazaarboss.logic.content.CategoryDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ClueDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.RegularDef;
import io.github.rameshkumark24.bazaarboss.logic.content.RivalDef;
import io.github.rameshkumark24.bazaarboss.logic.content.SpecialDef;
import io.github.rameshkumark24.bazaarboss.logic.content.TeaserDef;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Line IDs are permanent (TRD §4.2): each is well formed, used once, in a family the validator knows, and
 * every ID the code or the pack asks for has its row. An ID that has shipped never goes away (§6, BR-4).
 */
final class IdRules {

    /** A family, then words, joined by underscores; {@code .m} or {@code .f} for one gender's variant (CL-1). */
    private static final Pattern LINE_ID = Pattern.compile("[a-z][a-z0-9]*(_[a-z0-9]+)+(\\.[mf])?");

    private IdRules() {
    }

    static void checkRows(List<StringRow> rows, Problems problems) {
        Set<String> seen = new HashSet<>();
        for (StringRow row : rows) {
            if (!LINE_ID.matcher(row.id).matches() || !ContentPack.isValidId(row.base())) {
                problems.error(row.where(), "isn’t a line ID. One is lowercase words joined by _, up to 40"
                        + " characters, such as reason_opening, with .m or .f on the end for a line about a customer.");
                continue;
            }
            if (!seen.add(row.id)) {
                problems.error(row.where(), "is the second row with this ID. Each ID is used once.");
            }
            if (!Families.KNOWN.contains(row.family())) {
                problems.error(row.where(), "starts with “" + row.family() + "_”, a family the validator doesn’t know."
                        + " The known ones are " + String.join(", ", Families.KNOWN) + ". A new family is added to"
                        + " tools’ Families first, saying whether it’s voiced and whether it’s about the customer.");
            }
        }
    }

    /**
     * The line IDs the pack names and the code hands out, each with who asks for it. A line in a family about
     * the customer is asked for as a pair, since the screen adds the customer's .m or .f.
     */
    static Map<String, String> wanted(ContentPack pack, List<String> codeLineIds) {
        Map<String, String> wanted = new LinkedHashMap<>();
        for (String id : codeLineIds) {
            wanted.put(id, "logic’s LineId");
        }
        if (pack != null) {
            for (CategoryDef category : pack.categories()) {
                wanted.put(category.nameLineId(), "items.json, category " + category.id());
            }
            for (ItemDef item : pack.items()) {
                wanted.put(item.nameLineId(), "items.json, item " + item.id());
            }
            for (ClueDef clue : pack.clues()) {
                wanted.put(clue.genuineLineId(), "items.json, clue " + clue.id());
                wanted.put(clue.fakeLineId(), "items.json, clue " + clue.id());
            }
            for (PersonalityDef personality : pack.personalities()) {
                for (List<String> set : personality.lineSets().values()) {
                    for (String lineId : set) {
                        wanted.put(lineId, "customers.json, personality " + personality.id());
                    }
                }
            }
            for (CustomerTypeDef type : pack.customerTypes()) {
                wanted.put(type.nameLineId(), "customers.json, customer type " + type.id());
                if (type.verdictBuyLineId() != null) {
                    wanted.put(type.verdictBuyLineId(), "customers.json, customer type " + type.id());
                }
                if (type.verdictSellLineId() != null) {
                    wanted.put(type.verdictSellLineId(), "customers.json, customer type " + type.id());
                }
            }
            for (RivalDef rival : pack.rivals()) {
                wanted.put(rival.nameLineId(), "rivals.json, rival " + rival.id());
                for (List<String> set : rival.lineSets().values()) {
                    for (String lineId : set) {
                        wanted.put(lineId, "rivals.json, rival " + rival.id());
                    }
                }
            }
            for (TeaserDef teaser : pack.teasers()) {
                wanted.put(teaser.lineId(), "teasers.json, teaser " + teaser.id());
            }
            for (SpecialDef special : pack.specials()) {
                wanted.put(special.lineId(), "specials.json, special " + special.id());
            }
            for (RegularDef regular : pack.regulars()) {
                wanted.put(regular.nameLineId(), "customers.json, regular " + regular.id());
            }
        }
        return wanted;
    }

    static void checkReferences(List<StringRow> rows, Map<String, String> wanted, Problems problems) {
        Set<String> ids = ids(rows);
        for (Map.Entry<String, String> entry : wanted.entrySet()) {
            String id = entry.getKey();
            if (Families.ABOUT_CUSTOMER.contains(Families.of(id))) {
                for (String variant : new String[] {id + ".m", id + ".f"}) {
                    if (!ids.contains(variant)) {
                        problems.error(entry.getValue(), "asks for the line " + id + ", but strings.csv has no "
                                + variant + " row. A line about a customer is a .m and a .f row (CL-1).");
                    }
                }
            } else if (!ids.contains(id)) {
                problems.error(entry.getValue(), "asks for the line " + id + ", which strings.csv doesn’t have.");
            }
        }
    }

    /** Every ID in content/ids-ever-shipped.txt is still here: a save that holds one must load (BR-4). */
    static void checkShipped(List<String> shipped, List<StringRow> rows, ContentPack pack, Problems problems) {
        if (shipped.isEmpty() || pack == null) {
            return;
        }
        Set<String> present = ids(rows);
        for (CategoryDef category : pack.categories()) {
            present.add(category.id());
        }
        for (ItemDef item : pack.items()) {
            present.add(item.id());
        }
        for (ClueDef clue : pack.clues()) {
            present.add(clue.id());
        }
        for (PersonalityDef personality : pack.personalities()) {
            present.add(personality.id());
        }
        for (CustomerTypeDef type : pack.customerTypes()) {
            present.add(type.id());
        }
        for (String id : shipped) {
            if (!present.contains(id)) {
                problems.error("ids-ever-shipped.txt, " + id, "has shipped and is gone from content. A save that"
                        + " holds it couldn’t load (BR-4): put it back. Retire it by leaving it unused, never by"
                        + " removing it.");
            }
        }
    }

    static Set<String> ids(List<StringRow> rows) {
        Set<String> ids = new HashSet<>();
        for (StringRow row : rows) {
            ids.add(row.id);
        }
        return ids;
    }
}
