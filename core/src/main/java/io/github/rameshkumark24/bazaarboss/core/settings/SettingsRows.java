package io.github.rameshkumark24.bazaarboss.core.settings;

import io.github.rameshkumark24.bazaarboss.core.platform.AppVersions;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What v1's Settings lists (PRD F16; Phase 7): the privacy policy and the terms, each opened in the browser,
 * then the app's version and the save's (F16 AC4), and Share my stats (F18; Phase 21). Text and addresses only, so
 * it's tested with no GL. The rest of Settings (voice, sound, text size) is Phase 22's, and its reports and Start
 * over Phase 25's.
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
        /** Its page opens in the browser. */
        PAGE,
        /** The stats show, to read before they're shared. */
        STATS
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

    /** The rows, in order, for this build and this save format. */
    public static List<Row> of(AppVersions versions, int saveFormat) {
        List<Row> rows = new ArrayList<>();
        rows.add(new Row(Strings.text(UiLine.PRIVACY_POLICY), Strings.text(UiLine.OPENS_IN_BROWSER), Tap.PAGE,
                PRIVACY_URL));
        rows.add(new Row(Strings.text(UiLine.TERMS), Strings.text(UiLine.OPENS_IN_BROWSER), Tap.PAGE, TERMS_URL));
        rows.add(new Row(Strings.text(UiLine.APP_VERSION), versions.shown(), Tap.NONE, null));
        rows.add(new Row(Strings.text(UiLine.SAVE_VERSION), String.valueOf(saveFormat), Tap.NONE, null));
        rows.add(new Row(Strings.text(UiLine.SHARE_STATS), Strings.text(UiLine.SHARE_STATS_ABOUT), Tap.STATS, null));
        return Collections.unmodifiableList(rows);
    }
}
