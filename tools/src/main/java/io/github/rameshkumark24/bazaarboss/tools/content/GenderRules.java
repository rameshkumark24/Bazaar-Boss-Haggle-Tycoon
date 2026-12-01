package io.github.rameshkumark24.bazaarboss.tools.content;

import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * CL-1: a line about a customer can't be written once for both genders. Hinglish verbs agree with the
 * customer ("de deta", "de deti"), as do Tanglish endings and English pronouns ("He’d have taken ₹380").
 * So such a line is a pair of rows, {@code <id>.m} and {@code <id>.f} (the owner's choice, 2026-12-01), and
 * the game picks the row by the customer type's gender. A line is about a customer when its family says so,
 * or when its English says he or she.
 */
final class GenderRules {

    static final Set<String> HE = new HashSet<>(Arrays.asList("he", "him", "his", "himself", "he's", "he'd", "he'll"));
    static final Set<String> SHE = new HashSet<>(Arrays.asList("she", "her", "hers", "herself", "she's", "she'd",
            "she'll"));

    private GenderRules() {
    }

    static void check(List<StringRow> rows, Problems problems) {
        Map<String, StringRow> byId = new HashMap<>();
        for (StringRow row : rows) {
            byId.put(row.id, row);
        }
        for (StringRow row : rows) {
            List<String> words = Words.of(row.en);
            if (!row.isVariant()) {
                if (Families.ABOUT_CUSTOMER.contains(row.family())) {
                    problems.error(row.where(), "is about the customer, so it’s two rows instead: " + row.id + ".m and "
                            + row.id + ".f (CL-1).");
                } else if (says(words, HE) != null || says(words, SHE) != null) {
                    String pronoun = says(words, HE) != null ? says(words, HE) : says(words, SHE);
                    problems.error(row.where(), "says “" + pronoun + "”, so it’s about someone: a line about a customer"
                            + " is two rows, " + row.id + ".m and " + row.id + ".f (CL-1).");
                }
                if (byId.containsKey(row.id + ".m") || byId.containsKey(row.id + ".f")) {
                    problems.error(row.where(), "is also written as a .m and .f pair. Keep only the pair.");
                }
                continue;
            }
            boolean male = row.id.endsWith(".m");
            String twinId = row.base() + (male ? ".f" : ".m");
            StringRow twin = byId.get(twinId);
            if (twin == null) {
                problems.error(row.where(), "has no " + twinId + " row. A line about a customer needs both (CL-1).");
            } else if (male && !Placeholders.namesOrEmpty(row.en).equals(Placeholders.namesOrEmpty(twin.en))) {
                problems.error(row.where(Voice.ENGLISH), "fills in " + Placeholders.braced(Placeholders.namesOrEmpty(row.en))
                        + " but " + twinId + " fills in " + Placeholders.braced(Placeholders.namesOrEmpty(twin.en))
                        + ". The pair takes the same ones.");
            }
            String wrong = says(words, male ? SHE : HE);
            if (wrong != null) {
                problems.error(row.where(Voice.ENGLISH), "says “" + wrong + "” in the " + (male ? "man’s" : "woman’s")
                        + " row (CL-1).");
            }
        }
    }

    /** The first of these words the line uses, or null. */
    private static String says(List<String> words, Set<String> pronouns) {
        for (String word : words) {
            if (pronouns.contains(word)) {
                return word;
            }
        }
        return null;
    }
}
