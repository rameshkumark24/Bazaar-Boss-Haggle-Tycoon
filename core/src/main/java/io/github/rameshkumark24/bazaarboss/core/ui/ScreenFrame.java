package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import io.github.rameshkumark24.bazaarboss.core.platform.Insets;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveProblem;

/**
 * A screen's frame (DESIGN §6; LLD §5): the top bar; a bar under it, if the screen has one (the stall's goal);
 * the middle, which scrolls when it doesn't fit (XL text on a small phone), and never sideways, so a line too
 * long wraps at the screen's edge (DV-2); and the bottom panel, which reaches the screen's edges with its
 * controls inside them. Everything sits inside the safe insets, so nothing clips. The haggle, the stall and
 * Inspect each laid this out themselves until Phase 15a, when Inspect made the third copy. A screen fills the
 * top bar and the panel and gives the middle; what they show is its own. The frame also keeps the save's error
 * banner, which every screen puts at the top of its middle (SV-5; DESIGN §2.7, row 10).
 */
public abstract class ScreenFrame extends WidgetGroup {

    protected final Styles styles;
    /** The top bar: Pause, back or the gear on the left; the cash or the title. */
    private static final float NOWHERE = -1;

    protected final Table top = new Table();
    /** The middle, scrolled up and down only. */
    protected final ScrollPane scroll;
    /** The bottom panel: its padding takes the insets, so its fill reaches the screen's edges. */
    protected final Panel panel;
    /** The bar under the top one, outside the scroll, or null. */
    private WidgetGroup under;
    private Insets insets = Insets.NONE;
    /** Where the middle goes back to once its new content has laid out, or {@link #NOWHERE}. */
    private float kept = NOWHERE;
    /** The save's problem the banner shows, or null while saving works. */
    private SaveProblem saveShown;
    private Banner saveBanner;
    /** The banner's row in a {@link #column}, or null: the screen puts the banner in its middle itself. */
    private Cell<Actor> bannerRow;

    protected ScreenFrame(Styles styles) {
        this.styles = styles;
        setFillParent(true);
        scroll = new Middle();
        scroll.setScrollingDisabled(true, false);
        scroll.setOverscroll(false, true);
        scroll.setupOverscroll(Space.S32, 30, 200);
        panel = new Panel(styles, true);
        addActor(top);
        addActor(scroll);
        addActor(panel);
    }

    /** The gear: Settings over this screen (F16 AC1). It rests with the screen's other controls. */
    protected final GameButton gear(Runnable onSettings) {
        return GameButton.icon(styles, Icons.SETTINGS, Strings.text(UiLine.SETTINGS)).onTap(onSettings);
    }

    /** The top bar most screens have: the buttons on the left (Pause, or the gear), the coin and the cash right. */
    protected final Purse cashBar(GameButton... left) {
        Purse purse = new Purse(styles);
        for (GameButton button : left) {
            top.add(button).left().spaceRight(Space.GAP);
        }
        top.add().expandX();
        top.add(purse).right();
        return purse;
    }

    /** A middle that runs down from its top, its first row kept for the save's error banner. Called before it's filled. */
    protected final void column(Table middle) {
        middle.top().left();
        bannerRow = middle.add((Actor) null).growX();
        middle.row();
    }

    /** What scrolls between the top bar (or the bar under it) and the panel. */
    protected final void middle(Actor middle) {
        scroll.setActor(middle);
    }

    /** A bar under the top one that stays put while the middle scrolls: the stall's goal. */
    protected final void underTop(WidgetGroup bar) {
        under = bar;
        addActorAfter(top, bar);
    }

    /** The bars and cutout, in screen pixels (DV-3; TD-35). */
    public void setInsets(Insets next) {
        if (!next.equals(insets)) {
            insets = next;
            invalidate();
        }
    }

    /**
     * The save's health, as the game has it after the writer's answer: true when its problem changed, and the
     * screen shows {@link #saveBanner()} at the top of its middle. A new banner says whether storage is full or the
     * save failed, and the middle is scrolled to its top: below a scrolled-down middle, it would appear out of
     * sight.
     */
    protected final boolean saveHealthChanged(SaveHealth health) {
        SaveProblem problem = health.isOk() ? null : health.problem();
        if (problem == saveShown) {
            return false;
        }
        saveShown = problem;
        saveBanner = problem == null ? null : new Banner(styles, Banner.Kind.ERROR,
                Strings.text(problem == SaveProblem.STORAGE_FULL ? UiLine.STORAGE_FULL : UiLine.SAVE_FAILED));
        if (saveBanner != null) {
            scrollToTop();
        }
        return true;
    }

    /** The save's error banner, or null while saving works. */
    protected final Banner saveBanner() {
        return saveBanner;
    }

    /**
     * The save's health, after the writer's answer: its banner comes to a {@link #column}'s first row, or leaves it. A
     * screen that lays its middle out another way, or has more to change, says so itself.
     */
    public void saveHealth(SaveHealth health) {
        if (saveHealthChanged(health)) {
            showSaveBanner();
        }
    }

    /** The save's error banner in the {@link #column}'s first row, or, while saving works, no row at all. */
    protected final void showSaveBanner() {
        if (saveBanner == null) {
            bannerRow.clearActor();
            bannerRow.padBottom(0);
        } else {
            bannerRow.setActor(saveBanner);
            bannerRow.padBottom(Space.BETWEEN);
        }
        invalidateHierarchy();
    }

    /** Whether the last save worked: Pause and "Leave the game?" say so. */
    protected final boolean saved() {
        return saveShown == null;
    }

    /** The middle at its top at once, not eased there: a new customer, or a banner put there, is in sight. */
    protected final void scrollToTop() {
        kept = NOWHERE;
        toTop(scroll);
    }

    /** At its top, and stopped there: a fling still going carried a banner back out of sight. */
    static void toTop(ScrollPane middle) {
        middle.fling(0, 0, 0);
        middle.setScrollY(0);
        middle.updateVisualScroll();
    }

    /**
     * The middle where it is now, through the layout of content just rebuilt. A wrapped line is one line high until
     * it knows its width, so a middle scrolled to its end was pulled up by the lines still to come.
     */
    protected final void keepScroll() {
        kept = scroll.getScrollY();
    }

    @Override
    public void validate() {
        super.validate();
        if (!needsLayout()) {
            kept = NOWHERE;
        }
    }

    @Override
    public final void layout() {
        float d = styles.density;
        float width = getWidth();
        // On a tablet or an unfolded phone, everything but the panel's fill stays in one column (DESIGN §2.6).
        float beside = Space.beside(width - (insets.left + insets.right) / d);
        float left = insets.left / d + beside;
        float right = insets.right / d + beside;
        float topInset = insets.top / d;
        float bottom = insets.bottom / d;
        float inner = width - left - right - 2 * Space.SIDE;
        fit(ScreenFit.tight(getHeight() - topInset - bottom, styles.textSize), ScreenFit.narrow(inner, styles.textSize));
        panel.padLeft(left + Space.PANEL).padRight(right + Space.PANEL).padBottom(bottom + Space.PANEL);
        // A screen with nothing to put in its panel hides it, and the middle runs down to the bar's inset.
        float panelHeight = panel.isVisible() ? heightAt(panel, width) : bottom;
        panel.setBounds(0, 0, width, panelHeight);
        float topHeight = top.getPrefHeight();
        top.setBounds(left + Space.SIDE, getHeight() - topInset - topHeight, inner, topHeight);
        float scrollTop = top.getY() - Space.S8;
        if (under != null) {
            float underHeight = heightAt(under, inner);
            under.setBounds(left + Space.SIDE, scrollTop - underHeight, inner, underHeight);
            scrollTop = under.getY() - Space.S8;
        }
        // What doesn't fit between the bars and the panel scrolls: it reflows, and never clips (DESIGN §6).
        scroll.setBounds(left + Space.SIDE, panelHeight, inner, Math.max(0, scrollTop - panelHeight));
        // Laid out here, inside this group's own validate, so wrapped lines settle in the same frame.
        top.validate();
        if (under != null) {
            under.validate();
        }
        scroll.validate();
        if (kept != NOWHERE) {
            scroll.setScrollY(kept);
            scroll.updateVisualScroll();
        }
        panel.validate();
        laidOut();
    }

    /**
     * Before the frame measures anything: a screen with a tighter layout for a short one switches to it here (Phase
     * 23a). Called at every layout, so a screen that's as it was already does nothing. Nothing by default.
     *
     * @param tight the screen is too short for the ordinary layout at this text size ({@link ScreenFit})
     * @param narrow it's too narrow for a price tag beside a name
     */
    protected void fit(boolean tight, boolean narrow) {
    }

    /**
     * After the frame has laid out, in the same validate: the haggle's "Earlier offers" (DV-2) and the slider kept
     * from the back gesture. Nothing by default.
     */
    protected void laidOut() {
    }

    /**
     * What scrolls is cut off at the bars and the panel, but not at its own sides: the paper behind a line, and a price
     * tag's shadow, reach into the margin beside it, which is as empty as the wall (Phase 30h).
     */
    private static final class Middle extends ScrollPane {
        Middle() {
            super(null);
        }

        @Override
        public boolean clipBegin(float x, float y, float width, float height) {
            return super.clipBegin(x - Space.SIDE, y, width + 2 * Space.SIDE, height);
        }
    }

    /** Its height at this width, with any wrapped line laid out at that width first. */
    private static float heightAt(WidgetGroup group, float width) {
        group.setWidth(width);
        group.invalidate();
        group.validate();
        group.invalidate();
        return group.getPrefHeight();
    }
}
