package io.github.rameshkumark24.bazaarboss.tools.content;

import io.github.rameshkumark24.bazaarboss.logic.content.Voice;

/**
 * One row of content/strings.csv (TRD §4.4): a line's ID, its text in each voice, its longest allowed length
 * once filled in, and a note for the writer. A note that starts with "Spoken" marks what a character says,
 * which may exclaim and may use the words menus may not (DESIGN §7, PRD §9).
 */
public final class StringRow {

    /** The note's first word for a line a character says. */
    static final String SPOKEN = "Spoken";

    final int line;
    final String id;
    final String en;
    final String tanglish;
    final String hinglish;
    /** The longest the line may be once filled in, in characters; -1 when the cell isn't a number. */
    final int maxLen;
    final String note;

    StringRow(int line, String id, String en, String tanglish, String hinglish, int maxLen, String note) {
        this.line = line;
        this.id = id;
        this.en = en;
        this.tanglish = tanglish;
        this.hinglish = hinglish;
        this.maxLen = maxLen;
        this.note = note;
    }

    public String id() {
        return id;
    }

    /** The text in this voice; empty when the cell is. */
    public String text(Voice voice) {
        switch (voice) {
            case TANGLISH:
                return tanglish;
            case HINGLISH:
                return hinglish;
            default:
                return en;
        }
    }

    boolean spoken() {
        return note.startsWith(SPOKEN);
    }

    /** The family: the ID up to its first underscore, as "reason" in reason_opening.m. */
    String family() {
        return Families.of(id);
    }

    /** The ID without .m or .f. */
    String base() {
        return isVariant() ? id.substring(0, id.length() - 2) : id;
    }

    /** Whether it's one gender's variant of a line about a customer (CL-1). */
    boolean isVariant() {
        return id.endsWith(".m") || id.endsWith(".f");
    }

    String where() {
        return "strings.csv line " + line + ", " + id;
    }

    String where(Voice voice) {
        return where() + " (" + voice.id() + ")";
    }
}
