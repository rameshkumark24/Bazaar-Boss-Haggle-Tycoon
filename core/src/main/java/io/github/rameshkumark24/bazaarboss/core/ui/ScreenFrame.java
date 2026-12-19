package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import io.github.rameshkumark24.bazaarboss.core.platform.Insets;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;

/**
 * A screen's frame (DESIGN §6; LLD §5): the top bar; a bar under it, if the screen has one (the stall's goal);
 * the middle, which scrolls when it doesn't fit (XL text on a small phone), and never sideways, so a line too
 * long wraps at the screen's edge (DV-2); and the bottom panel, which reaches the screen's edges with its
 * controls inside them. Everything sits inside the safe insets, so nothing clips. The haggle, the stall and
 * Inspect each laid this out themselves until Phase 15a, when Inspect made the third copy. A screen fills the
 * top bar and the panel and gives the middle; what they show is its own.
 */
public abstract class ScreenFrame extends WidgetGroup {

    protected final Styles styles;
    /** The top bar: Pause, back or the gear on the left; the cash or the title. */
    protected final Table top = new Table();
    /** The middle, scrolled up and down only. */
    protected final ScrollPane scroll;
    /** The bottom panel: its padding takes the insets, so its fill reaches the screen's edges. */
    protected final Panel panel;
    /** The bar under the top one, outside the scroll, or null. */
    private WidgetGroup under;
    private Insets insets = Insets.NONE;

    protected ScreenFrame(Styles styles) {
        this.styles = styles;
        setFillParent(true);
        scroll = new ScrollPane(null);
        scroll.setScrollingDisabled(true, false);
        scroll.setOverscroll(false, true);
        scroll.setupOverscroll(Space.S32, 30, 200);
        panel = new Panel(styles, true);
        addActor(top);
        addActor(scroll);
        addActor(panel);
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

    /** The middle at its top at once, not eased there: a new customer, or a banner put there, is in sight. */
    protected final void scrollToTop() {
        scroll.setScrollY(0);
        scroll.updateVisualScroll();
    }

    @Override
    public final void layout() {
        float d = styles.density;
        float left = insets.left / d;
        float right = insets.right / d;
        float topInset = insets.top / d;
        float bottom = insets.bottom / d;
        float width = getWidth();
        float inner = width - left - right - 2 * Space.SIDE;
        panel.padLeft(left + Space.PANEL).padRight(right + Space.PANEL).padBottom(bottom + Space.PANEL);
        float panelHeight = heightAt(panel, width);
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
        panel.validate();
        laidOut();
    }

    /**
     * After the frame has laid out, in the same validate: the haggle's "Earlier offers" (DV-2) and the slider kept
     * from the back gesture. Nothing by default.
     */
    protected void laidOut() {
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
