package io.github.rameshkumark24.bazaarboss.core.settings;

import io.github.rameshkumark24.bazaarboss.core.persist.Settings;
import io.github.rameshkumark24.bazaarboss.core.platform.AppVersions;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What v1's Settings lists (PRD F16), in its order: the voice, sound, vibration, Deepu the genie (Phase 30d) and the text
 * size, each with its value now (Phase 22); the privacy policy and the terms, each opened in the browser (Phase 7); Credits & licences; the app's
 * version and the save's (F16 AC4); Share my stats (F18; Phase 21); Report a problem (F19) and Start over (F17; Phase 25). Text and
 * addresses only, so it's tested with no GL.
 */
public final class SettingsRows {

    /** The policy's permanent address (TRD §5.4, §6.1): baked into every build, so never moved. */
    public static final String PRIVACY_URL = "https://rameshkumark24.github.io/bazaar-boss/privacy/";
    /** The terms' permanent address (TRD §5.4, §6.1). */
    public static final String TERMS_URL = "https://rameshkumark24.github.io/bazaar-boss/terms/";

    /** What a tap on a row does. */
    public enum Tap {
        /** Nothing: the row only shows a value. */
        NONE,
        /** The voices, to choose one. */
        VOICE,
        /** Sound goes on or off, at once. */
        SOUND,
        /** And so does vibration. */
        VIBRATION,
        /** And so does Deepu, the genie (F22). */
        GENIE,
        /** The text sizes, to choose one. */
        TEXT_SIZE,
        /** Its page opens in the browser. */
        PAGE,
        /** Credits & licences opens over Settings. */
        CREDITS,
        /** The stats show, to read before they're shared. */
        STATS,
        /** The reasons to report show (F19). */
        REPORT,
        /** The first of two questions shows (F17). */
        START_OVER
    }

    /** One row: its title and caption, what a tap on it does, and the page it opens, or null. */
    public static final class Row {
        public final String title;
        public final String caption;
        public final Tap tap;
        public final String url;

        Row(String title, String caption, Tap tap, String url) {
            this.title = title;
            this.caption = caption;
            this.tap = tap;
            this.url = url;
        }
    }

    private SettingsRows() {
    }

    /**
     * The rows, in order, for this build and this save format.
     *
     * @param size the text size in use: the player's, or Android's font size's until they choose one
     */
    public static List<Row> of(Settings now, TextSize size, AppVersions versions, int saveFormat) {
        List<Row> rows = new ArrayList<>();
        rows.add(new Row(Strings.text(UiLine.VOICE), choice(now.voice().id()), Tap.VOICE, null));
        rows.add(new Row(Strings.text(UiLine.SOUND),
                Strings.text(now.soundOn() ? UiLine.SOUND_ON : UiLine.TURNED_OFF), Tap.SOUND, null));
        rows.add(new Row(Strings.text(UiLine.VIBRATION),
                Strings.text(now.vibrationOn() ? UiLine.VIBRATION_ON : UiLine.TURNED_OFF), Tap.VIBRATION, null));
        rows.add(new Row(Strings.text(UiLine.GENIE),
                Strings.text(now.genieOn() ? UiLine.GENIE_ON : UiLine.TURNED_OFF), Tap.GENIE, null));
        rows.add(new Row(Strings.text(UiLine.TEXT_SIZE), choice(size.id), Tap.TEXT_SIZE, null));
        rows.add(new Row(Strings.text(UiLine.PRIVACY_POLICY), Strings.text(UiLine.OPENS_IN_BROWSER), Tap.PAGE,
                PRIVACY_URL));
        rows.add(new Row(Strings.text(UiLine.TERMS), Strings.text(UiLine.OPENS_IN_BROWSER), Tap.PAGE, TERMS_URL));
        rows.add(new Row(Strings.text(UiLine.CREDITS), Strings.text(UiLine.CREDITS_ABOUT), Tap.CREDITS, null));
        rows.add(new Row(Strings.text(UiLine.APP_VERSION), versions.shown(), Tap.NONE, null));
        rows.add(new Row(Strings.text(UiLine.SAVE_VERSION), String.valueOf(saveFormat), Tap.NONE, null));
        rows.add(new Row(Strings.text(UiLine.SHARE_STATS), Strings.text(UiLine.SHARE_STATS_ABOUT), Tap.STATS, null));
        rows.add(new Row(Strings.text(UiLine.REPORT), Strings.text(UiLine.REPORT_ABOUT), Tap.REPORT, null));
        rows.add(new Row(Strings.text(UiLine.START_OVER), Strings.text(UiLine.START_OVER_ABOUT), Tap.START_OVER,
                null));
        return Collections.unmodifiableList(rows);
    }

    /** "Tanglish. Tap to change." */
    private static String choice(String choiceId) {
        return Strings.fill(Strings.text(UiLine.TAP_TO_CHANGE), "choice", Strings.choice(choiceId));
    }
}
