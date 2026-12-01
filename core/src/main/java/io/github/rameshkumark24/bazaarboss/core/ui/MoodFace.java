package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import io.github.rameshkumark24.bazaarboss.core.art.FaceArt;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;

/**
 * DESIGN §2.7's face, as Phase 6's placeholder (shapes from the waitlist sketch). Its expression changes as a
 * 150 ms crossfade. The screen always puts the mood word beside it: mood is never the face alone (F2).
 */
public final class MoodFace extends WidgetGroup {

    /** The face's size, as on the waitlist sketch. */
    public static final float SIZE = 96;

    private final Styles styles;
    private FaceArt.Mood mood;
    private Image shown;

    public MoodFace(Styles styles) {
        this.styles = styles;
        setTouchable(Touchable.disabled);
    }

    /** Shows the mood named by this mood word's line ID. */
    public void setMood(String moodWordId) {
        FaceArt.Mood next = moodOf(moodWordId);
        if (next == mood) {
            return;
        }
        Image face = new Image(new TextureRegionDrawable(styles.drawables.face(next, SIZE)));
        face.setSize(SIZE, SIZE);
        if (shown != null) {
            Image leaving = shown;
            leaving.addAction(Actions.sequence(Actions.fadeOut(Motion.FACE_CROSSFADE), Actions.removeActor()));
            face.getColor().a = 0;
            face.addAction(Actions.fadeIn(Motion.FACE_CROSSFADE));
        }
        addActor(face);
        shown = face;
        mood = next;
    }

    @Override
    public float getPrefWidth() {
        return SIZE;
    }

    @Override
    public float getPrefHeight() {
        return SIZE;
    }

    static FaceArt.Mood moodOf(String moodWordId) {
        if (LineId.MOOD_PLEASED.equals(moodWordId)) {
            return FaceArt.Mood.PLEASED;
        }
        if (LineId.MOOD_HOPEFUL.equals(moodWordId)) {
            return FaceArt.Mood.HOPEFUL;
        }
        if (LineId.MOOD_FIRM.equals(moodWordId)) {
            return FaceArt.Mood.FIRM;
        }
        if (LineId.MOOD_ANNOYED.equals(moodWordId)) {
            return FaceArt.Mood.ANNOYED;
        }
        if (LineId.MOOD_HURT.equals(moodWordId)) {
            return FaceArt.Mood.HURT;
        }
        throw new IllegalArgumentException("no face for the mood word " + moodWordId);
    }
}
