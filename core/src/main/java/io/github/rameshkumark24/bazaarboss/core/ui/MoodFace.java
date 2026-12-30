package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import io.github.rameshkumark24.bazaarboss.core.art.FaceKit;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.ui.style.FaceTextures;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;

/**
 * DESIGN §2.7's face (component 5): the customer's own, from the face kit, in their mood. A new customer's faces
 * are drawn off the frame (TRD §4.10): the last customer's face fades out at once, and theirs fades in when it's
 * drawn. A change of mood is a crossfade, 150 ms, or 100 ms with animations off (DESIGN §4). The screen always
 * puts the mood word beside it: mood is never the face alone (F2).
 */
public final class MoodFace extends WidgetGroup {

    /** The face's size, as on the waitlist sketch. */
    public static final float SIZE = 96;
    /** Where the screen is short (Phase 23a; DESIGN §6). */
    public static final float SMALL = 56;

    private final Styles styles;
    private final PlatformServices platform;
    /** Whose faces: the styles' one customer, or a rival's own at the auction (Phase 17). */
    private final FaceTextures faces;
    private float size = SIZE;
    private FaceKit.Mood mood;
    /** The face on screen, and its image; null while a new customer's faces are drawn. */
    private TextureRegion showing;
    private Image shown;

    public MoodFace(Styles styles, PlatformServices platform) {
        this(styles, platform, styles.faces);
    }

    /** A face drawn from these textures: a rival's at the auction, beside the other rival's (Phase 17). */
    public MoodFace(Styles styles, PlatformServices platform, FaceTextures faces) {
        this.styles = styles;
        this.platform = platform;
        this.faces = faces;
        setTouchable(Touchable.disabled);
    }

    /** Shows this customer, by their visit's seed and gender, in the mood this mood word's line ID names. */
    public void show(long seed, boolean woman, String moodWordId) {
        mood = moodOf(moodWordId);
        TextureRegion[] drawn = faces.faces(seed, woman, SIZE, platform::post, this::arrived);
        // A face already on screen crossfades; the first one, as the screen is built again, is simply there.
        fadeTo(drawn == null ? null : drawn[mood.ordinal()], shown != null);
    }

    /** The same drawing smaller, where the screen is short (K14, K25). */
    public void setFaceSize(float size) {
        this.size = size;
        for (Actor image : getChildren()) {
            image.setSize(size, size);
        }
        invalidateHierarchy();
    }

    @Override
    public float getPrefWidth() {
        return size;
    }

    @Override
    public float getPrefHeight() {
        return size;
    }

    /** Their faces are drawn: the mood shown by then fades in. */
    private void arrived(TextureRegion[] faces) {
        fadeTo(faces[mood.ordinal()], true);
    }

    private void fadeTo(TextureRegion face, boolean fade) {
        if (face == showing) {
            return;
        }
        float seconds = styles.motion.fade(Motion.FACE_CROSSFADE);
        if (shown != null) {
            shown.addAction(Actions.sequence(Actions.fadeOut(seconds), Actions.removeActor()));
            shown = null;
        }
        showing = face;
        if (face == null) {
            return;
        }
        Image image = new Image(new TextureRegionDrawable(face));
        image.setSize(size, size);
        if (fade) {
            image.getColor().a = 0;
            image.addAction(Actions.fadeIn(seconds));
        }
        addActor(image);
        shown = image;
    }

    /** The face for a mood word's line ID: the dev tools' faces follow the game's. */
    public static FaceKit.Mood moodOf(String moodWordId) {
        if (LineId.MOOD_PLEASED.equals(moodWordId)) {
            return FaceKit.Mood.PLEASED;
        }
        if (LineId.MOOD_HOPEFUL.equals(moodWordId)) {
            return FaceKit.Mood.HOPEFUL;
        }
        if (LineId.MOOD_FIRM.equals(moodWordId)) {
            return FaceKit.Mood.FIRM;
        }
        if (LineId.MOOD_ANNOYED.equals(moodWordId)) {
            return FaceKit.Mood.ANNOYED;
        }
        if (LineId.MOOD_HURT.equals(moodWordId)) {
            return FaceKit.Mood.HURT;
        }
        throw new IllegalArgumentException("no face for the mood word " + moodWordId);
    }
}
