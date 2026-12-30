package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;

/**
 * DESIGN §2.7's item drawing (component 14; Phase 15): an item from the item kit, by its art kit, this many dp
 * square. A drawing not yet made is drawn off the frame and fades in, as a new customer's face does; one already
 * drawn is simply there. The screen always puts the item's name beside it: the drawing never stands alone.
 */
public final class ItemPicture extends WidgetGroup {

    /** On the haggle and Inspect (DESIGN §2.7, 14). */
    public static final float LARGE = 72;
    /** The large drawing shown smaller where the screen is short, as the face is (Phase 23a; DESIGN §6). */
    public static final float SMALL = MoodFace.SMALL;
    /** In a list row (DESIGN §2.7, 11 and 14). */
    public static final float ROW = 40;
    /** The gunny bag on the Reveal and in an empty godown (DESIGN §4; Phase 18). */
    public static final float SACK = 96;

    private final Styles styles;
    private final PlatformServices platform;
    /** The size its texture is drawn at. */
    private final float size;
    /** And the size it's shown at. */
    private float shownSize;
    private String kit;
    private Image shown;

    public ItemPicture(Styles styles, PlatformServices platform, float size) {
        this.styles = styles;
        this.platform = platform;
        this.size = size;
        this.shownSize = size;
        setTouchable(Touchable.disabled);
    }

    /** The same drawing smaller, where the screen is short (K35). */
    public void setShownSize(float size) {
        shownSize = size;
        if (shown != null) {
            shown.setSize(size, size);
        }
        invalidateHierarchy();
    }

    /** Shows the item drawn by this art kit. */
    public ItemPicture show(String artKit) {
        if (artKit.equals(kit)) {
            return this;
        }
        kit = artKit;
        if (shown != null) {
            shown.remove();
            shown = null;
        }
        TextureRegion drawn = styles.items.item(artKit, size, platform::post, item -> arrived(artKit, item));
        if (drawn != null) {
            put(drawn, false);
        }
        return this;
    }

    /** Whether the drawing shows yet: false while the art worker is still making it. */
    public boolean isDrawn() {
        return shown != null;
    }

    @Override
    public float getPrefWidth() {
        return shownSize;
    }

    @Override
    public float getPrefHeight() {
        return shownSize;
    }

    private void arrived(String artKit, TextureRegion item) {
        if (artKit.equals(kit) && shown == null) {
            put(item, true);
        }
    }

    private void put(TextureRegion item, boolean fade) {
        Image image = new Image(new TextureRegionDrawable(item));
        image.setSize(shownSize, shownSize);
        if (fade) {
            image.getColor().a = 0;
            image.addAction(Actions.fadeIn(styles.motion.fade(Motion.FACE_CROSSFADE)));
        }
        addActor(image);
        shown = image;
    }
}
