package io.github.rameshkumark24.bazaarboss.core.report;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;

/**
 * Report this line (PRD F19 AC4): one long press, heard over every screen and card, so none needs its own. It answers
 * only where the finger is on a label that shows a voiced line ({@link DfLabel#voiced}); a button, a row's tap and the
 * dev menu's long press carry on elsewhere. The press never ends as a tap on whatever holds the line.
 */
public final class LineReports extends ActorGestureListener {

    /** Hears which line, and its words as the player saw them. */
    public interface Report {
        void line(String lineId, String words);
    }

    /** Android's own long press, about: libGDX's 1.1 s feels like nothing is there. */
    static final float LONG_PRESS_S = 0.5f;
    private static final float TAP_SQUARE_DP = 20;
    private static final float TAP_COUNT_S = 0.4f;

    private final Report report;

    public LineReports(Report report) {
        super(TAP_SQUARE_DP, TAP_COUNT_S, LONG_PRESS_S, Integer.MAX_VALUE);
        this.report = report;
    }

    /** @param over what this listens on: all the screens and their cards */
    @Override
    public boolean longPress(Actor over, float x, float y) {
        DfLabel label = lineAt(over, x, y);
        if (label == null) {
            return false;
        }
        String lineId = label.lineId();
        String words = unquoted(label.getText().toString());
        // Whatever the line sits in, a voice's tile or the special's row, mustn't take the finger's lift for a tap.
        over.getStage().cancelTouchFocus();
        report.line(lineId, words);
        return true;
    }

    /**
     * The voiced line under this point, or null. First what a tap there would reach, so nothing under a card's scrim
     * answers; then the label inside it, touchable or not: a special that can't come yet takes no taps.
     */
    private static DfLabel lineAt(Actor over, float x, float y) {
        Actor reached = over.hit(x, y, true);
        if (reached == null) {
            return null;
        }
        Vector2 point = reached.stageToLocalCoordinates(over.localToStageCoordinates(new Vector2(x, y)));
        Actor inside = reached.hit(point.x, point.y, false);
        return inside instanceof DfLabel && ((DfLabel) inside).lineId() != null ? (DfLabel) inside : null;
    }

    /** What a character says is drawn in quotes, after their name where no face shows it; the line has neither. */
    static String unquoted(String shown) {
        int open = shown.indexOf('“');
        boolean said = shown.endsWith("”") && (open == 0 || open > 1 && shown.startsWith(": ", open - 2));
        return said ? shown.substring(open + 1, shown.length() - 1) : shown;
    }
}
