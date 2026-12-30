package io.github.rameshkumark24.bazaarboss.core.report;

import io.github.rameshkumark24.bazaarboss.core.platform.AppVersions;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;

/**
 * A report's words (PRD F19; TRD §5.3), built field by field and never from the save (TRD §4.7, flag 4): the reason,
 * the versions, and only what else the player has seen and chosen. No IDs, no phone model. In English, for us. The
 * player's own line comes last, because Gmail opens at the end of a message.
 */
public final class Report {

    /** Why the player writes: only what this version can go wrong at (F19 AC1). Ads and purchases bring their own. */
    public enum Reason {
        BUG("a bug", UiLine.REASON_BUG),
        LOST_PROGRESS("lost progress", UiLine.REASON_LOST),
        LINE("a line that offends", UiLine.REASON_LINE);

        private final String words;
        final String lineId;

        Reason(String words, String lineId) {
            this.words = words;
            this.lineId = lineId;
        }
    }

    private final Reason reason;
    private final AppVersions versions;
    private final int saveFormat;
    private String line;
    private String found;
    private String crashNote;

    Report(Reason reason, AppVersions versions, int saveFormat) {
        this.reason = reason;
        this.versions = versions;
        this.saveFormat = saveFormat;
    }

    /** Report this line (F19 AC4): the line's ID and its words, as the player saw them. */
    Report line(String lineId, String words) {
        line = lineId + " \"" + words + "\"";
        return this;
    }

    /** What the loader found wrong at this launch, or null: said only when progress was lost (LLD §4.3). */
    Report found(String problem) {
        found = problem;
        return this;
    }

    /** The newest crash note, once the player has ticked it (F19 AC3), or null. */
    Report crashNote(String note) {
        crashNote = note;
        return this;
    }

    String subject() {
        return "Bazaar Boss: " + reason.words;
    }

    /** The whole message, exactly as the player reads it and as the email app gets it. */
    String body() {
        StringBuilder body = new StringBuilder("Reason: ").append(reason.words).append('\n');
        if (line != null) {
            body.append("Line: ").append(line).append('\n');
        }
        body.append("App ").append(versions.shown()).append('\n')
                .append("Save format ").append(saveFormat).append('\n')
                .append(versions.system).append('\n');
        if (reason == Reason.LOST_PROGRESS && found != null) {
            body.append("The load found: ").append(found).append('\n');
        }
        if (crashNote != null) {
            body.append("\nCrash note:\n").append(crashNote.trim()).append('\n');
        }
        return body.append("\nWhat happened: ").toString();
    }
}
